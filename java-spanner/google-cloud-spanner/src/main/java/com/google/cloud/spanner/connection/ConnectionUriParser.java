/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.spanner.connection;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Ascii;
import com.google.common.base.Strings;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Package-private lexer and sanitizer for Cloud Spanner connection URI properties.
 *
 * <p>All methods use single-pass linear character scans without regular expressions, guaranteeing
 * linear time complexity and bounded output size.
 */
@NullMarked
final class ConnectionUriParser {

  static final String REDACTED_VALUE = "REDACTED";

  private static final int SEGMENT_KEEP = -1;
  private static final int SEGMENT_OMIT = -2;

  private ConnectionUriParser() {}

  /** Holds the raw property tokens and case-folded first values parsed from a connection URI. */
  static final class ParsedUriProperties {
    static final ParsedUriProperties EMPTY =
        new ParsedUriProperties(Collections.emptyList(), Collections.emptyMap());

    private final List<Map.Entry<String, @Nullable String>> tokens;
    private final Map<String, String> propertyValues;

    private ParsedUriProperties(
        List<Map.Entry<String, @Nullable String>> tokens, Map<String, String> propertyValues) {
      this.tokens = tokens;
      this.propertyValues = propertyValues;
    }

    List<Map.Entry<String, @Nullable String>> getTokens() {
      return tokens;
    }

    Map<String, String> getPropertyValues() {
      return propertyValues;
    }

    @Nullable String getValue(String property) {
      return propertyValues.get(Ascii.toLowerCase(property));
    }
  }

  /** Parses all property tokens and first-occurrence values from the given connection URI. */
  static ParsedUriProperties parseUriProperties(@Nullable String uri) {
    if (Strings.isNullOrEmpty(uri)) {
      return ParsedUriProperties.EMPTY;
    }
    int startIndex = findNextPropertyDelimiterIndex(uri, 0);
    if (startIndex < 0 || startIndex + 1 >= uri.length()) {
      return ParsedUriProperties.EMPTY;
    }
    List<Map.Entry<String, @Nullable String>> tokens = new ArrayList<>();
    Map<String, String> values = new LinkedHashMap<>();
    int index = startIndex + 1;
    int length = uri.length();
    while (index < length) {
      int end = findNextPropertyDelimiterIndex(uri, index);
      if (end < 0) {
        end = length;
      }
      if (end > index) {
        parsePropertyToken(uri.substring(index, end), tokens, values);
      }
      index = end + 1;
    }
    return new ParsedUriProperties(
        Collections.unmodifiableList(tokens), Collections.unmodifiableMap(values));
  }

  private static void parsePropertyToken(
      String token, List<Map.Entry<String, @Nullable String>> tokens, Map<String, String> values) {
    int equalsIndex = token.indexOf('=');
    if (equalsIndex <= 0) {
      // Malformed token (no '=' or empty key): surface as an invalid token during validation.
      tokens.add(new SimpleImmutableEntry<>(token, null));
      return;
    }
    String rawName = token.substring(0, equalsIndex);
    String rawValue = token.substring(equalsIndex + 1);
    tokens.add(new SimpleImmutableEntry<>(rawName, rawValue));
    values.putIfAbsent(Ascii.toLowerCase(rawName), rawValue);
  }

  /**
   * Returns a sanitized copy of {@code uri} with inline secret parameter values (such as {@code
   * oauthToken}, {@code encodedCredentials}, and {@code password}) and mis-delimited inline secrets
   * replaced with {@value #REDACTED_VALUE}, and malformed valueless, blank-key, or
   * delimiter-containing-key segments omitted.
   *
   * <p>Inline secret parameters are redacted to {@value #REDACTED_VALUE} rather than removed so
   * that passing the returned URI to open a new connection fails instead of silently falling back
   * to Application Default Credentials or other ambient credentials. File-path properties (such as
   * {@code credentials}, {@code clientCertificate}, {@code clientKey}, and {@code caCertificate})
   * are non-sensitive and remain intact.
   *
   * <p>Returns {@code uri} unchanged without allocating a {@link StringBuilder} when no
   * sanitization is required. Repeated invocations are idempotent.
   */
  static @Nullable String sanitizeUri(@Nullable String uri) {
    if (Strings.isNullOrEmpty(uri)) {
      return uri;
    }
    int firstDelimiterIndex = findNextPropertyDelimiterIndex(uri, 0);
    if (firstDelimiterIndex < 0) {
      return uri;
    }
    return sanitizeQueryParameters(uri, firstDelimiterIndex);
  }

  private static String sanitizeQueryParameters(String uri, int firstDelimiterIndex) {
    int length = uri.length();
    int survivingSegmentCount = 0;
    int lastSurvivingEnd = firstDelimiterIndex;
    int segmentStart = firstDelimiterIndex + 1;
    while (segmentStart < length) {
      int segmentEnd = findSegmentEnd(uri, segmentStart);
      if (segmentEnd > segmentStart) {
        int redactionStart = findSegmentRedactionStart(uri, segmentStart, segmentEnd);
        if (!isSegmentUnchanged(uri, redactionStart, segmentEnd)) {
          return rewriteQueryParameters(
              uri, firstDelimiterIndex, lastSurvivingEnd, survivingSegmentCount, segmentStart);
        }
        lastSurvivingEnd = segmentEnd;
        survivingSegmentCount++;
      }
      segmentStart = segmentEnd + 1;
    }
    return uri;
  }

  /**
   * Builds a sanitized copy of {@code uri} starting at {@code firstModifiedSegmentStart}. The
   * already-verified unmodified prefix {@code uri[0..unmodifiedPrefixEnd)} is copied verbatim, and
   * all remaining segments are omitted, kept, or redacted as needed.
   */
  private static String rewriteQueryParameters(
      String uri,
      int firstDelimiterIndex,
      int unmodifiedPrefixEnd,
      int survivingSegmentCount,
      int firstModifiedSegmentStart) {
    StringBuilder sanitized = new StringBuilder(uri.length());
    sanitized.append(uri, 0, unmodifiedPrefixEnd);
    char queryDelimiter = uri.charAt(firstDelimiterIndex);
    int length = uri.length();
    int segmentStart = firstModifiedSegmentStart;
    while (segmentStart < length) {
      int segmentEnd = findSegmentEnd(uri, segmentStart);
      if (segmentEnd > segmentStart) {
        survivingSegmentCount =
            appendSanitizedSegment(
                sanitized, uri, segmentStart, segmentEnd, queryDelimiter, survivingSegmentCount);
      }
      segmentStart = segmentEnd + 1;
    }
    return sanitized.toString();
  }

  private static int appendSanitizedSegment(
      StringBuilder sanitized,
      String uri,
      int segmentStart,
      int segmentEnd,
      char queryDelimiter,
      int survivingSegmentCount) {
    int redactionStart = findSegmentRedactionStart(uri, segmentStart, segmentEnd);
    if (redactionStart == SEGMENT_OMIT) {
      return survivingSegmentCount;
    }
    sanitized.append(survivingSegmentCount == 0 ? queryDelimiter : ';');
    if (redactionStart == SEGMENT_KEEP) {
      sanitized.append(uri, segmentStart, segmentEnd);
    } else {
      sanitized.append(uri, segmentStart, redactionStart).append(REDACTED_VALUE);
    }
    return survivingSegmentCount + 1;
  }

  /**
   * Classifies query segment {@code uri[segmentStart..segmentEnd)}: returns {@link #SEGMENT_OMIT}
   * for malformed valueless, blank-key, or delimiter-containing-key segments, {@link #SEGMENT_KEEP}
   * when no redaction is needed, or an index in {@code [segmentStart, segmentEnd]} from which the
   * remainder of the segment should be replaced with {@link #REDACTED_VALUE}.
   */
  private static int findSegmentRedactionStart(String uri, int segmentStart, int segmentEnd) {
    int equalsIndex = indexOfChar(uri, '=', segmentStart, segmentEnd);
    if (equalsIndex < 0
        || isBlankRange(uri, segmentStart, equalsIndex)
        || hasMalformedKeyDelimiter(uri, segmentStart, equalsIndex)) {
      return SEGMENT_OMIT;
    }
    if (ConnectionProperties.isSensitiveProperty(uri, segmentStart, equalsIndex)) {
      return equalsIndex + 1;
    }
    return findMisDelimitedPropertyValueStart(
        uri, equalsIndex + 1, segmentEnd, /* sensitiveOnly= */ true);
  }

  private static boolean isSegmentUnchanged(String uri, int redactionStart, int segmentEnd) {
    return redactionStart == SEGMENT_KEEP
        || (redactionStart >= 0 && isAlreadyRedacted(uri, redactionStart, segmentEnd));
  }

  /**
   * Returns {@code true} only when the exact slice {@code uri[startIndex..endIndex)} about to be
   * replaced is already literally equal to {@value #REDACTED_VALUE}. Values that merely contain
   * {@value #REDACTED_VALUE} (or differ in case/length) return {@code false} and are still
   * replaced.
   */
  private static boolean isAlreadyRedacted(String uri, int startIndex, int endIndex) {
    return endIndex - startIndex == REDACTED_VALUE.length()
        && uri.regionMatches(startIndex, REDACTED_VALUE, 0, REDACTED_VALUE.length());
  }

  private static int findSegmentEnd(String uri, int segmentStart) {
    int segmentEnd = findNextPropertyDelimiterIndex(uri, segmentStart);
    return segmentEnd < 0 ? uri.length() : segmentEnd;
  }

  private static int findNextPropertyDelimiterIndex(String uri, int fromIndex) {
    for (int index = fromIndex; index < uri.length(); index++) {
      char currentChar = uri.charAt(index);
      if (currentChar == '?' || currentChar == ';') {
        return index;
      }
    }
    return -1;
  }

  private static int indexOfChar(String text, char target, int startIndex, int endIndex) {
    for (int index = startIndex; index < endIndex; index++) {
      if (text.charAt(index) == target) {
        return index;
      }
    }
    return -1;
  }

  static boolean isWhitespace(char currentChar) {
    return Character.isWhitespace(currentChar) || Character.isSpaceChar(currentChar);
  }

  static boolean containsWhitespaceOrControlChar(@Nullable String text) {
    if (text == null) {
      return false;
    }
    for (int index = 0; index < text.length(); index++) {
      char currentChar = text.charAt(index);
      if (isWhitespace(currentChar) || Character.isISOControl(currentChar)) {
        return true;
      }
    }
    return false;
  }

  private static boolean isBlankRange(String text, int startIndex, int endIndex) {
    for (int index = startIndex; index < endIndex; index++) {
      if (!isWhitespace(text.charAt(index))) {
        return false;
      }
    }
    return true;
  }

  private static boolean hasMalformedKeyDelimiter(String uri, int keyStart, int keyEnd) {
    for (int index = keyStart; index < keyEnd; index++) {
      char currentChar = uri.charAt(index);
      if (currentChar == '#' || currentChar == '&') {
        return true;
      }
    }
    return false;
  }

  /**
   * Returns {@code true} if a raw URI token appears to contain a known connection property that was
   * accidentally glued on with {@code '&'} or {@code '#'} instead of {@code ';'} (in the value, in
   * a malformed key such as {@code &oauthToken=secret} or {@code flag&readonly=true}, or in a
   * valueless/leading-{@code =} segment such as {@code =oauthToken=secret} or {@code
   * =val&readonly=true}), or has a whitespace-padded known key (such as {@code " oauthToken"} or
   * {@code "\u00A0credentials"}).
   */
  static boolean hasMisDelimitedPropertyToken(String rawName, @Nullable String rawValue) {
    if (rawValue == null) {
      // parsePropertyToken only produces a null value when there is no '=' at all (which cannot
      // contain a '<property>=' assignment) or when the token starts with '='.
      if (rawName.isEmpty() || rawName.charAt(0) != '=') {
        return false;
      }
      return containsMisDelimitedProperty(rawName)
          || findPropertyAssignmentValueStart(
                  rawName, 1, rawName.length(), /* sensitiveOnly= */ false)
              != SEGMENT_KEEP;
    }
    if (containsMisDelimitedProperty(rawValue)) {
      return true;
    }
    int keyStart = lastIndexOfMalformedKeyDelimiter(rawName) + 1;
    if (isBlankRange(rawName, keyStart, rawName.length())) {
      return findPropertyAssignmentValueStart(
              rawValue, 0, rawValue.length(), /* sensitiveOnly= */ false)
          != SEGMENT_KEEP;
    }
    if (keyStart > 0) {
      return ConnectionProperties.isKnownProperty(rawName, keyStart, rawName.length());
    }
    return isWhitespacePaddedKnownKey(rawName);
  }

  private static int lastIndexOfMalformedKeyDelimiter(String rawName) {
    for (int index = rawName.length() - 1; index >= 0; index--) {
      char currentChar = rawName.charAt(index);
      if (currentChar == '&' || currentChar == '#') {
        return index;
      }
    }
    return -1;
  }

  private static boolean isWhitespacePaddedKnownKey(String rawName) {
    int length = rawName.length();
    if (!isWhitespace(rawName.charAt(0)) && !isWhitespace(rawName.charAt(length - 1))) {
      return false;
    }
    return ConnectionProperties.isKnownProperty(rawName, 0, length);
  }

  /**
   * Returns {@code true} if a URI property value appears to have a known connection property
   * accidentally appended with {@code '&'} or {@code '#'} instead of {@code ';'} (for example,
   * {@code &oauthToken=...}, {@code #password=...}, or {@code &readonly=true}).
   */
  @VisibleForTesting
  static boolean containsMisDelimitedProperty(@Nullable String value) {
    return value != null
        && findMisDelimitedPropertyValueStart(value, 0, value.length(), /* sensitiveOnly= */ false)
            != SEGMENT_KEEP;
  }

  /**
   * Scans a property value range for a mis-delimited parameter (such as {@code &oauthToken=...} or
   * {@code #readonly=true}) and returns the index immediately after {@code '='}, or {@link
   * #SEGMENT_KEEP} if none is found.
   */
  private static int findMisDelimitedPropertyValueStart(
      String uri, int valueStart, int valueEnd, boolean sensitiveOnly) {
    int index = valueStart;
    while (index < valueEnd) {
      char currentChar = uri.charAt(index);
      if (currentChar == '&' || currentChar == '#') {
        int subStart = index + 1;
        int subEnd = subStart;
        while (subEnd < valueEnd && uri.charAt(subEnd) != '&' && uri.charAt(subEnd) != '#') {
          subEnd++;
        }
        int valueStartIndex =
            findPropertyAssignmentValueStart(uri, subStart, subEnd, sensitiveOnly);
        if (valueStartIndex != SEGMENT_KEEP) {
          return valueStartIndex;
        }
        index = subEnd;
      } else {
        index++;
      }
    }
    return SEGMENT_KEEP;
  }

  private static int findPropertyAssignmentValueStart(
      String text, int startIndex, int endIndex, boolean sensitiveOnly) {
    int keyStart = startIndex;
    while (keyStart < endIndex
        && (text.charAt(keyStart) == '=' || isWhitespace(text.charAt(keyStart)))) {
      keyStart++;
    }
    int equalsIndex = indexOfChar(text, '=', keyStart, endIndex);
    if (equalsIndex > keyStart && matchesProperty(text, keyStart, equalsIndex, sensitiveOnly)) {
      return equalsIndex + 1;
    }
    return SEGMENT_KEEP;
  }

  private static boolean matchesProperty(
      String text, int startIndex, int endIndex, boolean sensitiveOnly) {
    return sensitiveOnly
        ? ConnectionProperties.isSensitiveProperty(text, startIndex, endIndex)
        : ConnectionProperties.isKnownProperty(text, startIndex, endIndex);
  }
}
