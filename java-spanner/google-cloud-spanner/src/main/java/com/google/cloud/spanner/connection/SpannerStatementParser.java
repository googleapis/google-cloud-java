/*
 * Copyright 2022 Google LLC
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

import com.google.api.core.InternalApi;
import com.google.cloud.spanner.Dialect;
import com.google.cloud.spanner.ErrorCode;
import com.google.cloud.spanner.SpannerExceptionFactory;
import com.google.cloud.spanner.connection.ClientSideStatementImpl.CompileException;
import com.google.common.base.Preconditions;
import java.util.Collections;
import java.util.regex.Pattern;

@InternalApi
public class SpannerStatementParser extends AbstractStatementParser {

  private static final Pattern THEN_RETURN_PATTERN =
      Pattern.compile("[ `')\"]then return[ *`'(\"]");
  private static final String THEN_STRING = "then";
  private static final String RETURN_STRING = "return";

  public SpannerStatementParser() throws CompileException {
    super(
        Collections.unmodifiableSet(
            ClientSideStatements.getInstance(Dialect.GOOGLE_STANDARD_SQL).getCompiledStatements()));
  }

  @Override
  Dialect getDialect() {
    return Dialect.GOOGLE_STANDARD_SQL;
  }

  @Override
  boolean supportsNestedComments() {
    return false;
  }

  @Override
  boolean supportsDollarQuotedStrings() {
    return false;
  }

  @Override
  boolean supportsBacktickQuote() {
    return true;
  }

  @Override
  boolean supportsTripleQuotedStrings() {
    return true;
  }

  @Override
  boolean supportsEscapeQuoteWithQuote() {
    return false;
  }

  @Override
  boolean supportsBackslashEscape() {
    return true;
  }

  @Override
  boolean supportsEscapeStringConstants() {
    return false;
  }

  @Override
  boolean supportsHashSingleLineComments() {
    return true;
  }

  @Override
  boolean supportsLineFeedInQuotedString() {
    return false;
  }

  @Override
  boolean supportsCommentStyleHints() {
    return false;
  }

  @Override
  boolean startsWithStatementHint(String sql) {
    return sql.startsWith("@");
  }

  @Override
  String getQueryParameterPrefix() {
    return "@p";
  }

  /**
   * Removes comments from and trims the given sql statement. Spanner supports three types of
   * comments:
   *
   * <ul>
   *   <li>Single line comments starting with '--'
   *   <li>Single line comments starting with '#'
   *   <li>Multi line comments between '/&#42;' and '&#42;/'
   * </ul>
   *
   * Reference: https://cloud.google.com/spanner/docs/lexical#comments
   *
   * @param sql The sql statement to remove comments from and to trim.
   * @return the sql statement without the comments and leading and trailing spaces.
   */
  @InternalApi
  @Override
  String removeCommentsAndTrimInternal(String sql) {
    Preconditions.checkNotNull(sql);
    boolean isInQuoted = false;
    boolean isInSingleLineComment = false;
    boolean isInMultiLineComment = false;
    char startQuote = 0;
    boolean lastCharWasEscapeChar = false;
    boolean isTripleQuoted = false;
    boolean whitespaceBeforeOrAfterMultiLineComment = false;
    int multiLineCommentStartIdx = -1;
    StringBuilder res = new StringBuilder(sql.length());
    int index = 0;
    while (index < sql.length()) {
      char c = sql.charAt(index);
      if (isInQuoted) {
        if ((c == '\n' || c == '\r') && !isTripleQuoted) {
          throw SpannerExceptionFactory.newSpannerException(
              ErrorCode.INVALID_ARGUMENT, "SQL statement contains an unclosed literal: " + sql);
        } else if (c == startQuote) {
          if (lastCharWasEscapeChar) {
            // TODO: Is this correct inside of a triple-quoted string?
            lastCharWasEscapeChar = false;
          } else if (isTripleQuoted) {
            if (sql.length() > index + 2
                && sql.charAt(index + 1) == startQuote
                && sql.charAt(index + 2) == startQuote) {
              isInQuoted = false;
              startQuote = 0;
              isTripleQuoted = false;
              res.append(c).append(c);
              index += 2;
            }
          } else {
            isInQuoted = false;
            startQuote = 0;
          }
        } else if (c == '\\') {
          lastCharWasEscapeChar = !lastCharWasEscapeChar;
        } else {
          lastCharWasEscapeChar = false;
        }
        res.append(c);
      } else {
        // We are not in a quoted string.
        if (isInSingleLineComment) {
          if (c == '\n' || c == '\r') {
            isInSingleLineComment = false;
            // Include the line break in the result.
            res.append(c);
          }
        } else if (isInMultiLineComment) {
          if (sql.length() > index + 1 && c == ASTERISK && sql.charAt(index + 1) == SLASH) {
            isInMultiLineComment = false;
            if (!whitespaceBeforeOrAfterMultiLineComment && (sql.length() > index + 2)) {
              whitespaceBeforeOrAfterMultiLineComment =
                  Character.isWhitespace(sql.charAt(index + 2));
            }
            // If the multiline comment does not have any whitespace before or after it, and it is
            // neither at the start nor at the end of SQL string, append an extra space.
            if (!whitespaceBeforeOrAfterMultiLineComment
                && (multiLineCommentStartIdx != 0)
                && (index != sql.length() - 2)) {
              res.append(' ');
            }
            index++;
          }
        } else {
          if (c == DASH
              || (sql.length() > index + 1 && c == HYPHEN && sql.charAt(index + 1) == HYPHEN)) {
            // This is a single line comment.
            isInSingleLineComment = true;
          } else if (sql.length() > index + 1 && c == SLASH && sql.charAt(index + 1) == ASTERISK) {
            isInMultiLineComment = true;
            if (index >= 1) {
              whitespaceBeforeOrAfterMultiLineComment =
                  Character.isWhitespace(sql.charAt(index - 1));
            }
            multiLineCommentStartIdx = index;
            index++;
          } else {
            if (c == SINGLE_QUOTE || c == DOUBLE_QUOTE || c == BACKTICK_QUOTE) {
              isInQuoted = true;
              startQuote = c;
              // Check whether it is a triple-quote.
              if (sql.length() > index + 2
                  && sql.charAt(index + 1) == startQuote
                  && sql.charAt(index + 2) == startQuote) {
                isTripleQuoted = true;
                res.append(c).append(c);
                index += 2;
              }
            }
            res.append(c);
          }
        }
      }
      index++;
    }
    if (isInQuoted) {
      throw SpannerExceptionFactory.newSpannerException(
          ErrorCode.INVALID_ARGUMENT, "SQL statement contains an unclosed literal: " + sql);
    }
    if (res.length() > 0 && res.charAt(res.length() - 1) == ';') {
      res.deleteCharAt(res.length() - 1);
    }
    return res.toString().trim();
  }

  private boolean isReturning(String sql, int index) {
    return (index >= 1)
        && (index + 12 <= sql.length())
        && THEN_RETURN_PATTERN.matcher(sql.substring(index - 1, index + 12)).matches();
  }

  @InternalApi
  @Override
  protected boolean checkReturningClauseInternal(String rawSql) {
    Preconditions.checkNotNull(rawSql);
    String sql = rawSql.toLowerCase();
    // Do a pre-check to check if the SQL string definitely does not have a returning clause.
    // If this check fails, do a more involved check to check for a returning clause.
    if (!(sql.contains(THEN_STRING) && sql.contains(RETURN_STRING))) {
      return false;
    }
    sql = sql.replaceAll("\\s+", " ");
    final char SINGLE_QUOTE = '\'';
    final char DOUBLE_QUOTE = '"';
    final char BACKTICK_QUOTE = '`';
    boolean isInQuoted = false;
    char startQuote = 0;
    boolean lastCharWasEscapeChar = false;
    boolean isTripleQuoted = false;
    for (int index = 0; index < sql.length(); index++) {
      char c = sql.charAt(index);
      if (isInQuoted) {
        if (c == startQuote) {
          if (lastCharWasEscapeChar) {
            lastCharWasEscapeChar = false;
          } else if (isTripleQuoted) {
            if (sql.length() > index + 2
                && sql.charAt(index + 1) == startQuote
                && sql.charAt(index + 2) == startQuote) {
              isInQuoted = false;
              startQuote = 0;
              isTripleQuoted = false;
            }
          } else {
            isInQuoted = false;
            startQuote = 0;
          }
        } else if (c == '\\') {
          lastCharWasEscapeChar = !lastCharWasEscapeChar;
        } else {
          lastCharWasEscapeChar = false;
        }
      } else {
        if (isReturning(sql, index)) {
          return true;
        } else {
          if (c == SINGLE_QUOTE || c == DOUBLE_QUOTE || c == BACKTICK_QUOTE) {
            isInQuoted = true;
            startQuote = c;
            // check whether it is a triple-quote
            if (sql.length() > index + 2
                && sql.charAt(index + 1) == startQuote
                && sql.charAt(index + 2) == startQuote) {
              isTripleQuoted = true;
            }
          }
        }
      }
    }
    return false;
  }

  @Override
  String quoteIdentifierInternal(String identifier) {
    int length = identifier.length();
    int firstEscapeIndex = -1;
    for (int index = 0; index < length; index++) {
      char character = identifier.charAt(index);
      if (needsGoogleSqlIdentifierEscape(character)) {
        firstEscapeIndex = index;
        break;
      }
    }
    if (firstEscapeIndex == -1) {
      return "`" + identifier + "`";
    }
    StringBuilder quoted = new StringBuilder(length + 8);
    quoted.append(BACKTICK_QUOTE);
    quoted.append(identifier, 0, firstEscapeIndex);
    for (int index = firstEscapeIndex; index < length; index++) {
      char character = identifier.charAt(index);
      switch (character) {
        case BACKSLASH:
          quoted.append("\\\\");
          break;
        case BACKTICK_QUOTE:
          quoted.append("\\`");
          break;
        case '\b':
          quoted.append("\\b");
          break;
        case '\f':
          quoted.append("\\f");
          break;
        case '\n':
          quoted.append("\\n");
          break;
        case '\r':
          quoted.append("\\r");
          break;
        case '\t':
          quoted.append("\\t");
          break;
        default:
          if (isAsciiControlChar(character)) {
            quoted.append("\\x");
            if (character < 0x10) {
              quoted.append('0');
            }
            quoted.append(Integer.toHexString(character));
          } else {
            quoted.append(character);
          }
          break;
      }
    }
    quoted.append(BACKTICK_QUOTE);
    return quoted.toString();
  }

  private static boolean needsGoogleSqlIdentifierEscape(char character) {
    return character == BACKSLASH || character == BACKTICK_QUOTE || isAsciiControlChar(character);
  }

  private static boolean isAsciiControlChar(char character) {
    return character < ' ' || character == 0x7F;
  }
}
