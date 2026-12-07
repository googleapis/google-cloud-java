/*
 * Copyright 2024 Google LLC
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

import static com.google.cloud.spanner.connection.AbstractStatementParser.ASTERISK;
import static com.google.cloud.spanner.connection.AbstractStatementParser.BACKSLASH;
import static com.google.cloud.spanner.connection.AbstractStatementParser.DASH;
import static com.google.cloud.spanner.connection.AbstractStatementParser.HYPHEN;
import static com.google.cloud.spanner.connection.AbstractStatementParser.SLASH;

import com.google.cloud.spanner.Dialect;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Preconditions;
import java.util.Objects;

/** A very simple token-based parser for extracting relevant information from SQL strings. */
class SimpleParser {
  /**
   * An immutable result from a parse action indicating whether the parse action was successful, and
   * if so, what the value was.
   */
  static class Result {
    static final Result NOT_FOUND = new Result(null, false);

    static Result found(String value) {
      return new Result(Preconditions.checkNotNull(value), false);
    }

    static Result found(String value, boolean inParenthesis) {
      return new Result(Preconditions.checkNotNull(value), inParenthesis);
    }

    private final String value;

    private final boolean inParenthesis;

    private Result(String value, boolean inParenthesis) {
      this.value = value;
      this.inParenthesis = inParenthesis;
    }

    @Override
    public int hashCode() {
      return Objects.hashCode(this.value);
    }

    @Override
    public boolean equals(Object o) {
      if (!(o instanceof Result)) {
        return false;
      }
      return Objects.equals(this.value, ((Result) o).value)
          && Objects.equals(this.inParenthesis, ((Result) o).inParenthesis);
    }

    @Override
    public String toString() {
      if (isValid()) {
        return this.value;
      }
      return "NOT FOUND";
    }

    boolean isValid() {
      return this.value != null;
    }

    String getValue() {
      return this.value;
    }

    boolean isInParenthesis() {
      return this.inParenthesis;
    }
  }

  // TODO: Replace this with a direct reference to the dialect, and move the isXYZSupported methods
  //       from the AbstractStatementParser class to the Dialect class.
  private final AbstractStatementParser statementParser;

  private final String sql;

  // TODO: Use this length field instead of repeatedly calling sql.length()
  private final int length;

  private final boolean treatHintCommentsAsTokens;

  private int pos;

  /** Constructs a simple parser for the given SQL string and dialect. */
  SimpleParser(Dialect dialect, String sql) {
    this(dialect, sql, 0, /* treatHintCommentsAsTokens= */ false);
  }

  /**
   * Constructs a simple parser for the given SQL string and dialect. <code>
   * treatHintCommentsAsTokens</code> indicates whether comments that start with '/*@' should be
   * treated as tokens or not. This option may only be enabled if the dialect is PostgreSQL.
   */
  SimpleParser(Dialect dialect, String sql, int pos, boolean treatHintCommentsAsTokens) {
    Preconditions.checkArgument(
        !(treatHintCommentsAsTokens && dialect != Dialect.POSTGRESQL),
        "treatHintCommentsAsTokens can only be enabled for PostgreSQL");
    this.sql = sql;
    this.length = sql.length();
    this.pos = pos;
    this.statementParser = AbstractStatementParser.getInstance(dialect);
    this.treatHintCommentsAsTokens = treatHintCommentsAsTokens;
  }

  Dialect getDialect() {
    return this.statementParser.getDialect();
  }

  String getSql() {
    return this.sql;
  }

  int getPos() {
    return this.pos;
  }

  void skipHint() {
    if (getDialect() == Dialect.GOOGLE_STANDARD_SQL && eatTokens('@', '{')) {
      while (pos < length && !eatToken('}')) {
        pos = statementParser.skip(sql, pos, /* result= */ null);
      }
    } else if (getDialect() == Dialect.POSTGRESQL
        && eatPrefix("/*@", /* stopAtHintComment= */ true)) {
      // Spanner PostgreSQL lexes '/*@' as a hint-start token in INITIAL state, so skip hint
      // contents using standard SQL token/literal scanning until contiguous '*/'.
      while (pos < length && !eatPrefix("*/", /* stopAtHintComment= */ true)) {
        pos = statementParser.skip(sql, pos, /* result= */ null);
      }
    }
  }

  Result eatNextKeyword() {
    skipHint();
    boolean inParenthesis = false;
    while (pos < length && eatToken('(')) {
      inParenthesis = true;
    }
    return eatKeyword(inParenthesis);
  }

  /** Returns true if this parser has more tokens. Advances the position to the first next token. */
  boolean hasMoreTokens() {
    skipWhitespaces();
    return pos < sql.length();
  }

  /** Eats and returns the keyword at the current position. */
  Result eatKeyword() {
    return eatKeyword(false);
  }

  /**
   * Eats and returns the keyword at the current position and returns a result that indicates that
   * the keyword is inside one or more parentheses.
   */
  Result eatKeyword(boolean inParenthesis) {
    if (!hasMoreTokens()) {
      return Result.NOT_FOUND;
    }
    if (!Character.isLetter(sql.charAt(pos))) {
      return Result.NOT_FOUND;
    }
    int startPos = pos;
    while (pos < length && Character.isLetter(sql.charAt(pos))) {
      pos++;
    }
    return Result.found(sql.substring(startPos, pos), inParenthesis);
  }

  /**
   * Eats and returns the identifier at the current position. This implementation does not support
   * quoted identifiers.
   */
  Result eatIdentifier() {
    // TODO: Implement support for quoted identifiers.
    // TODO: Implement support for identifiers with multiple parts (e.g. my_schema.my_table).
    if (!hasMoreTokens()) {
      return Result.NOT_FOUND;
    }
    if (!isValidIdentifierFirstChar(sql.charAt(pos))) {
      return Result.NOT_FOUND;
    }
    int startPos = pos;
    while (pos < sql.length() && isValidIdentifierChar(sql.charAt(pos))) {
      pos++;
    }
    return Result.found(sql.substring(startPos, pos));
  }

  /**
   * Eats a single-quoted string and returns the raw substring between the enclosing single quotes.
   *
   * <p>Respects dialect-specific quote escaping ({@code \'} and {@code \\} when {@link
   * AbstractStatementParser#supportsBackslashEscape()} is true; {@code ''} when {@link
   * AbstractStatementParser#supportsEscapeQuoteWithQuote()} is true) so literal boundaries match
   * {@link AbstractStatementParser#skipQuoted}. Raw escape characters are preserved in the returned
   * value.
   */
  Result eatSingleQuotedString() {
    if (!eatToken('\'')) {
      return Result.NOT_FOUND;
    }
    int startPos = pos;
    while (pos < this.length) {
      char c = sql.charAt(pos);
      if (c == '\n' || c == '\r') {
        return Result.NOT_FOUND;
      }
      if (c == '\'') {
        if (statementParser.supportsEscapeQuoteWithQuote()
            && pos + 1 < this.length
            && sql.charAt(pos + 1) == '\'') {
          pos += 2;
          continue;
        }
        return Result.found(sql.substring(startPos, pos++));
      }
      if (statementParser.supportsBackslashEscape()
          && c == BACKSLASH
          && pos + 1 < this.length
          && (sql.charAt(pos + 1) == '\'' || sql.charAt(pos + 1) == BACKSLASH)) {
        pos += 2;
        continue;
      }
      pos++;
    }
    return Result.NOT_FOUND;
  }

  boolean peekTokens(char... tokens) {
    return internalEatTokens(/* updatePos= */ false, tokens);
  }

  /**
   * Returns true if the next contiguous characters after whitespace/comments match {@code prefix},
   * without advancing the parser position.
   */
  boolean peekPrefix(String prefix) {
    int currentPos = pos;
    skipWhitespaces();
    boolean matched = sql.startsWith(prefix, pos);
    pos = currentPos;
    return matched;
  }

  /**
   * Returns true and advances past {@code prefix} if the next contiguous characters after
   * whitespace/comments match {@code prefix}; otherwise leaves the parser position unchanged.
   */
  boolean eatPrefix(String prefix) {
    return eatPrefix(prefix, this.treatHintCommentsAsTokens);
  }

  private boolean eatPrefix(String prefix, boolean stopAtHintComment) {
    int currentPos = pos;
    skipWhitespaces(stopAtHintComment);
    if (sql.startsWith(prefix, pos)) {
      pos += prefix.length();
      return true;
    }
    pos = currentPos;
    return false;
  }

  /**
   * Returns true if the next tokens in the SQL string are equal to the given tokens, and advances
   * the position of the parser to after the tokens. The position is not changed if the next tokens
   * are not equal to the list of tokens.
   */
  boolean eatTokens(char... tokens) {
    return internalEatTokens(/* updatePos= */ true, tokens);
  }

  /**
   * Returns true if the next tokens in the SQL string are equal to the given tokens, and advances
   * the position of the parser to after the tokens if updatePos is true. The position is not
   * changed if the next tokens are not equal to the list of tokens, or if updatePos is false.
   */
  private boolean internalEatTokens(boolean updatePos, char... tokens) {
    int currentPos = pos;
    for (char token : tokens) {
      if (!eatToken(token)) {
        pos = currentPos;
        return false;
      }
    }
    if (!updatePos) {
      pos = currentPos;
    }
    return true;
  }

  /**
   * Returns true if the next token is equal to the given character, but does not advance the
   * position of the parser.
   */
  boolean peekToken(char token) {
    int currentPos = pos;
    boolean res = eatToken(token);
    pos = currentPos;
    return res;
  }

  /**
   * Returns true and advances the position of the parser if the next token is equal to the given
   * character.
   */
  boolean eatToken(char token) {
    skipWhitespaces();
    if (pos < sql.length() && sql.charAt(pos) == token) {
      pos++;
      return true;
    }
    return false;
  }

  boolean eatKeyword(String... keywords) {
    return eat(true, true, keywords);
  }

  boolean eat(boolean skipWhitespaceBefore, boolean requireWhitespaceAfter, String... keywords) {
    boolean result = true;
    for (String keyword : keywords) {
      result &= internalEat(keyword, skipWhitespaceBefore, requireWhitespaceAfter, true);
    }
    return result;
  }

  private boolean internalEat(
      String keyword,
      boolean skipWhitespaceBefore,
      boolean requireWhitespaceAfter,
      boolean updatePos) {
    int originalPos = pos;
    if (skipWhitespaceBefore) {
      skipWhitespaces();
    }
    if (pos + keyword.length() > sql.length()) {
      if (!updatePos) {
        pos = originalPos;
      }
      return false;
    }
    if (sql.substring(pos, pos + keyword.length()).equalsIgnoreCase(keyword)
        && (!requireWhitespaceAfter || isValidEndOfKeyword(pos + keyword.length()))) {
      if (updatePos) {
        pos = pos + keyword.length();
      } else {
        pos = originalPos;
      }
      return true;
    }
    if (!updatePos) {
      pos = originalPos;
    }
    return false;
  }

  private boolean isValidEndOfKeyword(int index) {
    if (sql.length() == index) {
      return true;
    }
    return !isValidIdentifierChar(sql.charAt(index));
  }

  /**
   * Returns true if the given character is valid as the first character of an identifier. That
   * means that it can be used as the first character of an unquoted identifier.
   */
  static boolean isValidIdentifierFirstChar(char c) {
    return Character.isLetter(c) || c == '_';
  }

  /**
   * Returns true if the given character is a valid identifier character. That means that it can be
   * used in an unquoted identifiers.
   */
  static boolean isValidIdentifierChar(char c) {
    return isValidIdentifierFirstChar(c) || Character.isDigit(c) || c == '$';
  }

  /**
   * Skips all whitespaces, including comments, from the current position and advances the parser to
   * the next actual token.
   */
  @VisibleForTesting
  void skipWhitespaces() {
    skipWhitespaces(this.treatHintCommentsAsTokens);
  }

  private void skipWhitespaces(boolean stopAtHintComment) {
    while (pos < sql.length()) {
      if (sql.charAt(pos) == HYPHEN && sql.length() > (pos + 1) && sql.charAt(pos + 1) == HYPHEN) {
        skipSingleLineComment(/* prefixLength= */ 2);
      } else if (statementParser.supportsHashSingleLineComments() && sql.charAt(pos) == DASH) {
        skipSingleLineComment(/* prefixLength= */ 1);
      } else if (sql.charAt(pos) == SLASH
          && sql.length() > (pos + 1)
          && sql.charAt(pos + 1) == ASTERISK) {
        if (stopAtHintComment && sql.startsWith("/*@", pos)) {
          break;
        }
        skipMultiLineComment();
      } else if (Character.isWhitespace(sql.charAt(pos))) {
        pos++;
      } else {
        break;
      }
    }
  }

  /**
   * Skips through a single-line comment from the current position. The single-line comment is
   * started by a prefix with the given length (e.g. either '#' or '--').
   */
  @VisibleForTesting
  boolean skipSingleLineComment(int prefixLength) {
    for (int i = pos + prefixLength; i < this.length; i++) {
      char c = sql.charAt(i);
      if (c == '\n') {
        pos = i + 1;
        return true;
      }
      if (c == '\r') {
        pos = (i + 1 < this.length && sql.charAt(i + 1) == '\n') ? i + 2 : i + 1;
        return true;
      }
    }
    pos = this.length;
    return true;
  }

  /** Skips through a multi-line comment from the current position. */
  @VisibleForTesting
  boolean skipMultiLineComment() {
    int level = 1;
    pos += 2;
    while (pos < this.length) {
      if (statementParser.supportsNestedComments()
          && sql.charAt(pos) == SLASH
          && this.length > (pos + 1)
          && sql.charAt(pos + 1) == ASTERISK) {
        level++;
        // Advance past both characters of '/*' so '/*/*/' cannot reuse '*' as '*/'.
        pos += 2;
        continue;
      }
      if (sql.charAt(pos) == ASTERISK && this.length > (pos + 1) && sql.charAt(pos + 1) == SLASH) {
        level--;
        // Advance past both characters of '*/' so '*/*' cannot reuse '/' as '/*'.
        pos += 2;
        if (level == 0) {
          return true;
        }
        continue;
      }
      pos++;
    }
    pos = this.length;
    return false;
  }
}
