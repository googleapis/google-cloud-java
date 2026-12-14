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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.google.cloud.spanner.connection.ConnectionUriParser.ParsedUriProperties;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class ConnectionUriParserTest {

  private static final String BASE_URI = "cloudspanner:/projects/p/instances/i/databases/d";

  private static void assertSanitized(String expected, String input) {
    String actual = ConnectionUriParser.sanitizeUri(input);
    assertEquals("Unexpected sanitized URI for input: " + input, expected, actual);
    assertNotNull(actual);
    // Repeated sanitization must be idempotent and allocate nothing on the second call.
    assertSame(
        "Expected idempotent sanitization for: " + actual,
        actual,
        ConnectionUriParser.sanitizeUri(actual));
  }

  @Test
  public void testSanitizeUriUnchangedFastPath() {
    assertNull(ConnectionUriParser.sanitizeUri(null));
    assertSame("", ConnectionUriParser.sanitizeUri(""));
    assertSame(BASE_URI, ConnectionUriParser.sanitizeUri(BASE_URI));

    for (String unchangedUri :
        new String[] {
          "?",
          ";",
          ";;;???",
          BASE_URI + "?",
          BASE_URI + ";",
          BASE_URI + "?autocommit=true;readonly=false",
          BASE_URI + "?autocommit=true;;readonly=false;",
          BASE_URI
              + "?credentials=/opt/app#2/key.json"
              + ";clientCertificate=/etc/certs/client.crt"
              + ";clientKey=/etc/certs/client.key"
              + ";caCertificate=/etc/certs/ca.crt",
          BASE_URI + "?oauthToken=REDACTED;password=REDACTED;encodedCredentials=REDACTED",
          BASE_URI + "?userAgent=app&oauthToken=REDACTED",
          BASE_URI + "?userAgent=app#",
          BASE_URI + "?userAgent=app#1;autocommit=false",
          BASE_URI + "?userAgent=a&b#frag",
          "cloudspanner:/projects/password-proj/instances/oauthToken-inst/databases/credentials-db",
          BASE_URI + "?optimizerVersion=password=not-a-secret;userAgent=a&b",
          "cloudspanner://localhost:9010/projects/p/instances/i/databases/d?autocommit=true",
        }) {
      assertSame(
          "Expected URI to be returned without allocation: " + unchangedUri,
          unchangedUri,
          ConnectionUriParser.sanitizeUri(unchangedUri));
    }
  }

  @Test
  public void testSanitizeUriRedactsInlineSecretsAndPreservesFilePaths() {
    // Only inline secret parameters -> keys retained with REDACTED values.
    assertSanitized(BASE_URI + "?oauthToken=REDACTED", BASE_URI + "?oauthToken=secret");
    assertSanitized(BASE_URI + ";oauthToken=REDACTED", BASE_URI + ";oauthToken=secret");
    assertSanitized(BASE_URI + "?password=REDACTED", BASE_URI + "?password=secret;");
    assertSanitized(
        BASE_URI
            + "?OAUTHTOKEN=REDACTED;oauthToken=REDACTED;Password=REDACTED"
            + ";encodedCredentials=REDACTED",
        BASE_URI + "?OAUTHTOKEN=tok1;oauthToken=tok2;Password=pw1;encodedCredentials=enc1");

    // Near-match values must still be replaced (not mistaken for REDACTED).
    assertSanitized(BASE_URI + "?oauthToken=REDACTED", BASE_URI + "?oauthToken=REDACTED2");
    assertSanitized(BASE_URI + "?oauthToken=REDACTED", BASE_URI + "?oauthToken=redacted");
    assertSanitized(BASE_URI + "?oauthToken=REDACTED", BASE_URI + "?oauthToken=REDACTEX");

    // Inline secret first, middle, or end -> delimiters and non-sensitive parameters preserved.
    assertSanitized(
        BASE_URI + "?oauthToken=REDACTED;autocommit=false",
        BASE_URI + "?oauthToken=secret;autocommit=false");
    assertSanitized(
        BASE_URI + ";oauthToken=REDACTED;autocommit=false",
        BASE_URI + ";oauthToken=secret;autocommit=false");
    assertSanitized(
        BASE_URI + "?oauthToken=REDACTED;password=REDACTED;autocommit=false;readonly=true",
        BASE_URI + "?oauthToken=secret;password=pw;autocommit=false;readonly=true");
    assertSanitized(
        BASE_URI + "?password=REDACTED;autocommit=false",
        BASE_URI + "?;password=secret;autocommit=false");
    assertSanitized(
        BASE_URI + "?password=REDACTED;autocommit=false",
        BASE_URI + "?password=secret?autocommit=false");
    assertSanitized(
        BASE_URI + "?autocommit=false;oauthToken=REDACTED;readonly=true",
        BASE_URI + "?autocommit=false;oauthToken=secret;readonly=true");
    assertSanitized(
        BASE_URI + "?autocommit=false;oauthToken=REDACTED",
        BASE_URI + "?autocommit=false;oauthToken=secret");
    assertSanitized(
        BASE_URI + "?autocommit=false;oauthToken=REDACTED",
        BASE_URI + "?autocommit=false;oauthToken=secret;");
    assertSanitized(
        BASE_URI + "?autocommit=true;password=REDACTED;readonly=true",
        BASE_URI + "?autocommit=true;;password=secret;;readonly=true;");
    assertSanitized(
        BASE_URI + "?autocommit=true;;readonly=false;password=REDACTED",
        BASE_URI + "?autocommit=true;;readonly=false;password=secret");
    assertSanitized(
        BASE_URI + "?oauthToken=REDACTED;password=REDACTED",
        BASE_URI + "?oauthToken=REDACTED;password=secret");

    // Empty inline secret values, repeated '=', and whitespace-padded keys.
    assertSanitized(
        BASE_URI + "?autocommit=true;password=REDACTED", BASE_URI + "?autocommit=true;password=");
    assertSanitized(
        BASE_URI + "?password=REDACTED;autocommit=true",
        BASE_URI + "?password=a=b=c;autocommit=true");
    assertSanitized(
        BASE_URI + "? password=REDACTED;autocommit=false;\t\u2003oauthToken =REDACTED",
        BASE_URI + "? password=secret;autocommit=false;\t\u2003oauthToken =secret2");
    assertSanitized(
        BASE_URI + "?\u00A0oauthToken=REDACTED;autocommit=true",
        BASE_URI + "?\u00A0oauthToken=secret;autocommit=true");

    // Non-sensitive mis-delimited properties are not redacted by sanitizeUri().
    assertSame(
        BASE_URI + "?userAgent=app&readonly=true",
        ConnectionUriParser.sanitizeUri(BASE_URI + "?userAgent=app&readonly=true"));

    // Sensitive value containing '#' does not swallow subsequent valid parameters.
    assertSanitized(
        BASE_URI + "?password=REDACTED;autocommit=true",
        BASE_URI + "?password=my#pass;autocommit=true");

    // Inline secrets are redacted while file-path properties remain intact.
    assertSanitized(
        BASE_URI
            + "?autocommit=false"
            + ";password=REDACTED"
            + ";oauthToken=REDACTED"
            + ";encodedCredentials=REDACTED"
            + ";credentials=/a/b"
            + ";clientCertificate=/c/d"
            + ";clientKey=/e/f"
            + ";caCertificate=/g/h",
        BASE_URI
            + "?autocommit=false"
            + ";password=p"
            + ";oauthToken=t"
            + ";encodedCredentials=e"
            + ";credentials=/a/b"
            + ";clientCertificate=/c/d"
            + ";clientKey=/e/f"
            + ";caCertificate=/g/h");
  }

  @Test
  public void testSanitizeUriHandlesMalformedSegmentsAndMisDelimitedSecrets() {
    // Malformed valueless segments, blank keys, and keys containing '#' or '&' are omitted
    // (no expansion).
    assertSanitized(
        BASE_URI + "?password=REDACTED;lenient=true", BASE_URI + "?password=ab;cd;lenient=true");
    assertSanitized(BASE_URI + "?password=REDACTED", BASE_URI + "?password=ab?cd");
    assertSanitized(BASE_URI, BASE_URI + "?=raw-secret");
    assertSanitized(BASE_URI, BASE_URI + "?   =raw-secret");
    assertSanitized(BASE_URI, BASE_URI + "?\u2003=raw-secret");
    assertSanitized(BASE_URI, BASE_URI + "?password");
    assertSanitized(BASE_URI + "?oauthToken=REDACTED", BASE_URI + "?flag;oauthToken=secret");
    assertSanitized(BASE_URI + ";autocommit=true", BASE_URI + ";flag;autocommit=true");
    assertSanitized(
        BASE_URI + "?autocommit=true;readonly=false",
        BASE_URI + "?autocommit=true;   =a#frag;readonly=false");
    assertSanitized(BASE_URI + "?autocommit=true", BASE_URI + "?foo#bar=secret;autocommit=true");
    assertSanitized(
        BASE_URI + "?autocommit=true", BASE_URI + "?foo#oauthToken=secret;autocommit=true");
    assertSanitized(
        BASE_URI + "?autocommit=true",
        BASE_URI + "?foo#secret-frag&oauthToken=tok;autocommit=true");
    assertSanitized(
        BASE_URI + "?autocommit=true;readonly=false",
        BASE_URI + "?autocommit=true;malformed#frag;readonly=false");
    assertSanitized(BASE_URI, BASE_URI + "?foo&notSensitive=val");
    assertSanitized(BASE_URI, BASE_URI + "?foo&oauthToken=secret");
    assertSanitized(BASE_URI, BASE_URI + "?foo&bar&oauthToken=secret");
    assertSanitized(
        BASE_URI + "?autocommit=true", BASE_URI + "?foo&oauthToken=secret;autocommit=true");
    assertSanitized(
        BASE_URI + "?lenient=true;password=REDACTED",
        BASE_URI + "?lenient=true;password=ab;SECRET_TAIL&foo=bar");
    assertSanitized(
        BASE_URI + "?lenient=true;password=REDACTED",
        BASE_URI + "?lenient=true;password=ab;SECRET_TAIL&oauthToken=tok");

    // Mis-delimited '&' and '#' inline sensitive parameters are redacted.
    assertSanitized(
        BASE_URI + "?autocommit=false&oauthToken=REDACTED",
        BASE_URI + "?autocommit=false&oauthToken=secret");
    assertSanitized(
        BASE_URI + "?userAgent=app&oauthToken=REDACTED", BASE_URI + "?userAgent=app&oauthToken=");
    assertSanitized(
        BASE_URI + "?userAgent=app&password=REDACTED", BASE_URI + "?userAgent=app&password=p1&p2");
    assertSanitized(
        BASE_URI + "?autocommit=false&userAgent=app&oauthToken=REDACTED",
        BASE_URI + "?autocommit=false&userAgent=app&oauthToken=secret");
    assertSanitized(
        BASE_URI + "?userAgent=&oauthToken=REDACTED", BASE_URI + "?userAgent=&oauthToken=secret");
    assertSanitized(
        BASE_URI + "?autocommit=true;userAgent=app&oauthToken=REDACTED;readonly=false",
        BASE_URI + "?autocommit=true;userAgent=app&oauthToken=secret;readonly=false");
    assertSanitized(
        BASE_URI + "?autocommit=a=b&oauthToken=REDACTED",
        BASE_URI + "?autocommit=a=b&oauthToken=secret");
    assertSanitized(
        BASE_URI + "?userAgent=app#oauthToken=REDACTED",
        BASE_URI + "?userAgent=app#oauthToken=secret");
    assertSanitized(
        BASE_URI + "?userAgent=app#oauthToken=REDACTED",
        BASE_URI + "?userAgent=app#oauthToken=REDACTED&more=secret");
    assertSanitized(
        BASE_URI + "?userAgent=app#&oauthToken=REDACTED",
        BASE_URI + "?userAgent=app#&oauthToken=secret");
    assertSanitized(
        BASE_URI + "?autocommit=true;userAgent=app&oauthToken=REDACTED;readonly=false",
        BASE_URI + "?autocommit=true;userAgent=app&oauthToken=secret#frag;readonly=false");
    assertSanitized(
        BASE_URI + "?userAgent=app&=oauthToken=REDACTED",
        BASE_URI + "?userAgent=app&=oauthToken=secret");
    assertSanitized(
        BASE_URI + "?userAgent=app& =oauthToken=REDACTED",
        BASE_URI + "?userAgent=app& =oauthToken=secret");
    assertSanitized(
        BASE_URI + "?userAgent=app&readonly=true&oauthToken=REDACTED",
        BASE_URI + "?userAgent=app&readonly=true&oauthToken=secret");
  }

  @Test
  public void testSanitizeUriAdversarialLargeInputsBoundedTimeAndMemory() {
    // 100 KB oversized key: rejected in O(1) per sensitive check without allocating key copies.
    StringBuilder hugeKeyUri = new StringBuilder(100_100);
    hugeKeyUri.append(BASE_URI).append('?');
    for (int index = 0; index < 100_000; index++) {
      hugeKeyUri.append('A');
    }
    hugeKeyUri.append("=1");
    String hugeKey = hugeKeyUri.toString();
    assertSame(hugeKey, ConnectionUriParser.sanitizeUri(hugeKey));

    // 50,000 tiny malformed segments (";a"): collapses cleanly to BASE_URI with zero expansion.
    StringBuilder malformedFlood = new StringBuilder(100_100);
    malformedFlood.append(BASE_URI).append('?');
    for (int index = 0; index < 50_000; index++) {
      malformedFlood.append("a;");
    }
    assertSanitized(BASE_URI, malformedFlood.toString());

    // 25,000 '&'-glued non-sensitive sub-keys ending in a sensitive sub-key.
    StringBuilder ampFlood = new StringBuilder(120_000);
    ampFlood.append(BASE_URI).append("?userAgent=app");
    for (int index = 0; index < 25_000; index++) {
      ampFlood.append("&k=v");
    }
    String expectedPrefix = ampFlood.toString();
    ampFlood.append("&oauthToken=super-secret-tail");
    String sanitizedAmp = ConnectionUriParser.sanitizeUri(ampFlood.toString());
    assertEquals(expectedPrefix + "&oauthToken=REDACTED", sanitizedAmp);
    assertFalse(sanitizedAmp.contains("super-secret-tail"));
    assertTrue(sanitizedAmp.length() <= ampFlood.length());
    assertSame(sanitizedAmp, ConnectionUriParser.sanitizeUri(sanitizedAmp));
    assertTrue(ConnectionUriParser.containsMisDelimitedProperty(ampFlood.toString()));
    assertFalse(ConnectionUriParser.containsMisDelimitedProperty(expectedPrefix));
  }

  @Test
  public void testParseUriProperties() {
    assertSame(ParsedUriProperties.EMPTY, ConnectionUriParser.parseUriProperties(null));
    assertSame(ParsedUriProperties.EMPTY, ConnectionUriParser.parseUriProperties(""));
    assertSame(ParsedUriProperties.EMPTY, ConnectionUriParser.parseUriProperties(BASE_URI));
    assertSame(ParsedUriProperties.EMPTY, ConnectionUriParser.parseUriProperties(BASE_URI + "?"));
    assertSame(ParsedUriProperties.EMPTY, ConnectionUriParser.parseUriProperties(BASE_URI + ";"));

    ParsedUriProperties parsed =
        ConnectionUriParser.parseUriProperties(
            BASE_URI + "?AutoCommit=false;;autocommit=true;readonly=true;malformed;=emptyKey;");
    assertEquals(5, parsed.getTokens().size());
    // First occurrence wins for property values (case-insensitive).
    assertEquals("false", parsed.getValue("autocommit"));
    assertEquals("false", parsed.getValue("AUTOCOMMIT"));
    assertEquals("true", parsed.getValue("readonly"));
    assertNull(parsed.getValue("unknown"));
    assertNull(parsed.getTokens().get(3).getValue());
    assertNull(parsed.getTokens().get(4).getValue());

    // ASCII-only case folding prevents Unicode Kelvin sign (U+212A) from aliasing ASCII 'k'.
    ParsedUriProperties kelvinParsed =
        ConnectionUriParser.parseUriProperties(BASE_URI + "?oauthTo\u212Aen=secret");
    assertNull(kelvinParsed.getValue("oauthToken"));
  }

  @Test
  public void testContainsMisDelimitedProperty() {
    // Non-matching values (including literal '?' and ';', which are only split at URI level).
    assertFalse(ConnectionUriParser.containsMisDelimitedProperty(null));
    assertFalse(ConnectionUriParser.containsMisDelimitedProperty(""));
    assertFalse(ConnectionUriParser.containsMisDelimitedProperty("readonly=true"));
    assertFalse(ConnectionUriParser.containsMisDelimitedProperty("/tmp/app#2/ca.crt"));
    assertFalse(ConnectionUriParser.containsMisDelimitedProperty("app&notAProperty=val#frag"));
    assertFalse(ConnectionUriParser.containsMisDelimitedProperty("app#readonly"));
    assertFalse(ConnectionUriParser.containsMisDelimitedProperty("app&=secret"));
    assertFalse(
        ConnectionUriParser.containsMisDelimitedProperty("/tmp/ca.crt?encodedCredentials=x"));
    assertFalse(ConnectionUriParser.containsMisDelimitedProperty("/tmp/ca.crt;oauthToken=secret"));

    // Mis-delimited sensitive and non-sensitive properties inside a value.
    assertTrue(ConnectionUriParser.containsMisDelimitedProperty("app&oauthToken=secret"));
    assertTrue(ConnectionUriParser.containsMisDelimitedProperty("app&=oauthToken=secret"));
    assertTrue(ConnectionUriParser.containsMisDelimitedProperty("app& =oauthToken=secret"));
    assertTrue(ConnectionUriParser.containsMisDelimitedProperty("app& OAuthToken =secret"));
    assertTrue(ConnectionUriParser.containsMisDelimitedProperty("app#password=secret"));
    assertTrue(ConnectionUriParser.containsMisDelimitedProperty("app&foo=bar&readonly="));
    assertTrue(
        ConnectionUriParser.containsMisDelimitedProperty("app&credentials=/etc/keys/sa.json"));

    // Token-level checks covering valueless/leading-'=', malformed-delimiter, and padded keys.
    assertFalse(ConnectionUriParser.hasMisDelimitedPropertyToken("autocommit", "true"));
    assertFalse(ConnectionUriParser.hasMisDelimitedPropertyToken("foo&other", "bar"));
    assertFalse(ConnectionUriParser.hasMisDelimitedPropertyToken("auto commit", "true"));
    assertFalse(ConnectionUriParser.hasMisDelimitedPropertyToken("flag", null));
    assertFalse(ConnectionUriParser.hasMisDelimitedPropertyToken("", null));
    assertFalse(ConnectionUriParser.hasMisDelimitedPropertyToken("===", null));
    assertFalse(ConnectionUriParser.hasMisDelimitedPropertyToken("=unknown=val", null));
    assertFalse(ConnectionUriParser.hasMisDelimitedPropertyToken(" ", "raw-secret"));
    assertFalse(ConnectionUriParser.hasMisDelimitedPropertyToken(" unknown ", "val"));
    assertTrue(ConnectionUriParser.hasMisDelimitedPropertyToken("&oauthToken", "secret"));
    assertTrue(ConnectionUriParser.hasMisDelimitedPropertyToken("#password", "secret"));
    assertTrue(ConnectionUriParser.hasMisDelimitedPropertyToken("& ", "oauthToken=secret"));
    assertTrue(ConnectionUriParser.hasMisDelimitedPropertyToken("flag&readonly", "true"));
    assertTrue(ConnectionUriParser.hasMisDelimitedPropertyToken("flag& ", " =readonly=true"));
    assertTrue(ConnectionUriParser.hasMisDelimitedPropertyToken("=val&oauthToken=secret", null));
    assertTrue(ConnectionUriParser.hasMisDelimitedPropertyToken("= =oauthToken=secret", null));
    assertTrue(ConnectionUriParser.hasMisDelimitedPropertyToken(" ", " =readonly=true"));
    assertTrue(ConnectionUriParser.hasMisDelimitedPropertyToken(" ", "val&readonly=true"));
    assertTrue(ConnectionUriParser.hasMisDelimitedPropertyToken("\u00A0", "readonly=true"));
    assertTrue(ConnectionUriParser.hasMisDelimitedPropertyToken(" oauthToken", "secret"));
    assertTrue(ConnectionUriParser.hasMisDelimitedPropertyToken("readonly\u00A0", "true"));
    assertTrue(ConnectionUriParser.hasMisDelimitedPropertyToken("\u2003password\t", "secret"));
  }

  @Test
  public void testContainsWhitespaceOrControlChar() {
    assertFalse(ConnectionUriParser.containsWhitespaceOrControlChar(null));
    assertFalse(ConnectionUriParser.containsWhitespaceOrControlChar(""));
    assertFalse(ConnectionUriParser.containsWhitespaceOrControlChar("autocommit"));
    assertTrue(ConnectionUriParser.containsWhitespaceOrControlChar("auto commit"));
    assertTrue(ConnectionUriParser.containsWhitespaceOrControlChar("\t"));
    assertTrue(ConnectionUriParser.containsWhitespaceOrControlChar("a\r\nb"));
    assertTrue(ConnectionUriParser.containsWhitespaceOrControlChar("\u00A0foo"));
    assertTrue(ConnectionUriParser.containsWhitespaceOrControlChar("\u2003foo"));
    assertTrue(ConnectionUriParser.containsWhitespaceOrControlChar("foo\u001Bbar"));
    assertTrue(ConnectionUriParser.containsWhitespaceOrControlChar("foo\u0000bar"));
    assertTrue(ConnectionUriParser.containsWhitespaceOrControlChar("foo\u0085bar"));
  }
}
