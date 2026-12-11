/*
 * Copyright 2019 Google LLC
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

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.junit.Assume.assumeTrue;

import com.google.cloud.spanner.Dialect;
import com.google.cloud.spanner.ErrorCode;
import com.google.cloud.spanner.SpannerException;
import com.google.cloud.spanner.Statement;
import com.google.cloud.spanner.connection.AbstractStatementParser.ParametersInfo;
import com.google.cloud.spanner.connection.AbstractStatementParser.ParsedStatement;
import com.google.cloud.spanner.connection.AbstractStatementParser.StatementType;
import com.google.cloud.spanner.connection.ClientSideStatementImpl.CompileException;
import com.google.cloud.spanner.connection.StatementResult.ClientSideStatementType;
import com.google.common.cache.CacheStats;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.truth.Truth;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameter;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Parameterized.class)
public class StatementParserTest {
  public static final String COPYRIGHT_PATTERN =
      "\\/\\*\n"
          + " \\* Copyright \\d{4} Google LLC\n"
          + " \\*\n"
          + " \\* Licensed under the Apache License, Version 2.0 \\(the \"License\"\\);\n"
          + " \\* you may not use this file except in compliance with the License.\n"
          + " \\* You may obtain a copy of the License at\n"
          + " \\*\n"
          + " \\*       http://www.apache.org/licenses/LICENSE-2.0\n"
          + " \\*\n"
          + " \\* Unless required by applicable law or agreed to in writing, software\n"
          + " \\* distributed under the License is distributed on an \"AS IS\" BASIS,\n"
          + " \\* WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.\n"
          + " \\* See the License for the specific language governing permissions and\n"
          + " \\* limitations under the License.\n"
          + " \\*\\/\n";
  private static final Pattern EXPECT_PATTERN = Pattern.compile("(?is)\\s*(?:@EXPECT)\\s+'(.*)'");

  @Parameter public Dialect dialect;

  @Parameters(name = "dialect = {0}")
  public static Object[] data() {
    return Dialect.values();
  }

  private AbstractStatementParser parser;

  @BeforeClass
  public static void enableStatementCacheStats() {
    AbstractStatementParser.resetParsers();
    System.setProperty("spanner.record_statement_cache_stats", "true");
  }

  @AfterClass
  public static void disableStatementCacheStats() {
    System.clearProperty("spanner.record_statement_cache_stats");
  }

  @Before
  public void setupParser() {
    parser = AbstractStatementParser.getInstance(dialect);
  }

  private static final ImmutableMap<Dialect, String> COMMENTS_SCRIPTS =
      ImmutableMap.of(
          Dialect.GOOGLE_STANDARD_SQL,
          "CommentsTest.sql",
          Dialect.POSTGRESQL,
          "postgresql/CommentsTest.sql");

  @Test
  public void testRemoveCommentsInScript() {
    List<String> statements = readStatementsFromFile(COMMENTS_SCRIPTS.get(dialect));
    String currentlyExpected = "";
    for (String statement : statements) {
      String sql = statement.trim();
      if (sql.startsWith("@EXPECT")) {
        Matcher matcher = EXPECT_PATTERN.matcher(sql);
        if (matcher.matches()) {
          currentlyExpected = matcher.group(1);
        } else {
          throw new IllegalArgumentException("Unknown @EXPECT statement: " + sql);
        }
      } else {
        assertThat(parser.removeCommentsAndTrim(statement)).isEqualTo(currentlyExpected);
      }
    }
  }

  @Test
  public void testRemoveComments() {
    assertThat(parser.removeCommentsAndTrim("")).isEqualTo("");
    assertThat(parser.removeCommentsAndTrim("SELECT * FROM FOO")).isEqualTo("SELECT * FROM FOO");
    assertThat(parser.removeCommentsAndTrim("-- This is a one line comment\nSELECT * FROM FOO"))
        .isEqualTo("SELECT * FROM FOO");
    assertThat(
            parser.removeCommentsAndTrim(
                "/* This is a simple multi line comment */\nSELECT * FROM FOO"))
        .isEqualTo("SELECT * FROM FOO");
    assertThat(
            parser.removeCommentsAndTrim("/* This is a \nmulti line comment */\nSELECT * FROM FOO"))
        .isEqualTo("SELECT * FROM FOO");
    assertThat(
            parser.removeCommentsAndTrim(
                "/* This\nis\na\nmulti\nline\ncomment */\nSELECT * FROM FOO"))
        .isEqualTo("SELECT * FROM FOO");

    assertEquals(
        "SELECT \"FOO\" FROM \"BAR\" WHERE name='test'",
        parser.removeCommentsAndTrim(
            "-- Single line comment\nSELECT \"FOO\" FROM \"BAR\" WHERE name='test'"));
    assertEquals(
        "SELECT \"FOO\" FROM \"BAR\" WHERE name='test' and id=1",
        parser.removeCommentsAndTrim(
            "/* Multi\n"
                + "line\n"
                + "comment\n"
                + "*/SELECT \"FOO\" FROM \"BAR\" WHERE name='test' and id=1"));

    if (dialect == Dialect.POSTGRESQL) {
      // PostgreSQL allows string literals and quoted identifiers to contain newline characters.
      assertEquals(
          "SELECT \"FOO\nBAR\" FROM \"BAR\" WHERE name='test\ntest'",
          parser.removeCommentsAndTrim(
              "-- Single line comment\nSELECT \"FOO\nBAR\" FROM \"BAR\" WHERE name='test\ntest'"));
      assertEquals(
          "SELECT \"FOO\nBAR\" FROM \"BAR\" WHERE name='test\ntest' and id=1",
          parser.removeCommentsAndTrim(
              "/* Multi\n"
                  + "line\n"
                  + "comment\n"
                  + "*/SELECT \"FOO\nBAR\" FROM \"BAR\" WHERE name='test\ntest' and id=1"));
      assertEquals(
          "SELECT 1",
          parser.removeCommentsAndTrim(
              "/* This block comment surrounds a query which itself has a block comment...\n"
                  + "SELECT /* embedded single line */ 'embedded' AS x2;\n"
                  + "*/\n"
                  + "SELECT 1"));
    }
  }

  @Test
  public void testGoogleStandardSQLRemoveCommentsGsql() {
    assumeTrue(dialect == Dialect.GOOGLE_STANDARD_SQL);

    assertThat(parser.removeCommentsAndTrim("/*GSQL*/")).isEqualTo("");
    assertThat(parser.removeCommentsAndTrim("/*GSQL*/SELECT * FROM FOO"))
        .isEqualTo("SELECT * FROM FOO");
    assertThat(
            parser.removeCommentsAndTrim(
                "/*GSQL*/-- This is a one line comment\nSELECT * FROM FOO"))
        .isEqualTo("SELECT * FROM FOO");
    assertThat(
            parser.removeCommentsAndTrim(
                "/*GSQL*//* This is a simple multi line comment */\nSELECT * FROM FOO"))
        .isEqualTo("SELECT * FROM FOO");
    assertThat(
            parser.removeCommentsAndTrim(
                "/*GSQL*//* This is a \nmulti line comment */\nSELECT * FROM FOO"))
        .isEqualTo("SELECT * FROM FOO");
    assertThat(
            parser.removeCommentsAndTrim(
                "/*GSQL*//* This\nis\na\nmulti\nline\ncomment */\nSELECT * FROM FOO"))
        .isEqualTo("SELECT * FROM FOO");
  }

  @Test
  public void testStatementWithCommentContainingSlash() {
    String sql =
        "/*\n"
            + " * Script for testing invalid/unrecognized statements\n"
            + " */\n"
            + "\n"
            + "-- MERGE into test comment MERGE -- \n"
            + "@EXPECT EXCEPTION INVALID_ARGUMENT 'INVALID_ARGUMENT: Unknown statement'\n"
            + "MERGE INTO Singers s\n"
            + "/*** test ****/"
            + "USING (VALUES (1, 'John', 'Doe')) v\n"
            + "ON v.column1 = s.SingerId\n"
            + "WHEN NOT MATCHED \n"
            + "  INSERT VALUES (v.column1, v.column2, v.column3)\n"
            + "WHEN MATCHED\n"
            + "  UPDATE SET FirstName = v.column2,\n"
            + "             LastName = v.column3;";
    String sqlWithoutComments =
        "@EXPECT EXCEPTION INVALID_ARGUMENT 'INVALID_ARGUMENT: Unknown statement'\n"
            + "MERGE INTO Singers s\n"
            + "USING (VALUES (1, 'John', 'Doe')) v\n"
            + "ON v.column1 = s.SingerId\n"
            + "WHEN NOT MATCHED \n"
            + "  INSERT VALUES (v.column1, v.column2, v.column3)\n"
            + "WHEN MATCHED\n"
            + "  UPDATE SET FirstName = v.column2,\n"
            + "             LastName = v.column3";
    ParsedStatement statement = parser.parse(Statement.of(sql));
    assertThat(statement.getSqlWithoutComments()).isEqualTo(sqlWithoutComments);
  }

  @Test
  public void testStatementWithCommentContainingSlashAndNoAsteriskOnNewLine() {
    String sql =
        "/*\n"
            + " * Script for testing invalid/unrecognized statements\n"
            + " foo bar baz"
            + " */\n"
            + "\n"
            + "-- MERGE INTO test comment MERGE\n"
            + "@EXPECT EXCEPTION INVALID_ARGUMENT 'INVALID_ARGUMENT: Unknown statement'\n"
            + "MERGE INTO Singers s\n"
            + "USING (VALUES (1, 'John', 'Doe')) v\n"
            + "ON v.column1 = s.SingerId\n"
            + "-- test again --\n"
            + "WHEN NOT MATCHED \n"
            + "  INSERT VALUES (v.column1, v.column2, v.column3)\n"
            + "WHEN MATCHED\n"
            + "  UPDATE SET FirstName = v.column2,\n"
            + "             LastName = v.column3;";
    String sqlWithoutComments =
        "@EXPECT EXCEPTION INVALID_ARGUMENT 'INVALID_ARGUMENT: Unknown statement'\n"
            + "MERGE INTO Singers s\n"
            + "USING (VALUES (1, 'John', 'Doe')) v\n"
            + "ON v.column1 = s.SingerId\n"
            + "\nWHEN NOT MATCHED \n"
            + "  INSERT VALUES (v.column1, v.column2, v.column3)\n"
            + "WHEN MATCHED\n"
            + "  UPDATE SET FirstName = v.column2,\n"
            + "             LastName = v.column3";
    ParsedStatement statement = parser.parse(Statement.of(sql));
    assertThat(statement.getSqlWithoutComments()).isEqualTo(sqlWithoutComments);
  }

  @Test
  public void testPostgresSQLDialectDollarQuoted() {
    assumeTrue(dialect == Dialect.POSTGRESQL);

    assertEquals("$$foo$$", parser.removeCommentsAndTrim("$$foo$$"));
    assertEquals("$$--foo$$", parser.removeCommentsAndTrim("$$--foo$$"));
    assertEquals("$$\nline 1\n--line2$$", parser.removeCommentsAndTrim("$$\nline 1\n--line2$$"));
    assertEquals("$bar$--foo$bar$", parser.removeCommentsAndTrim("$bar$--foo$bar$"));
    assertEquals(
        "$bar$\nThis is a valid string\n -- That could contain special characters$bar$",
        parser.removeCommentsAndTrim(
            "$bar$\nThis is a valid string\n -- That could contain special characters$bar$"));

    assertEquals(
        "SELECT FOO$BAR FROM SOME_TABLE",
        parser.removeCommentsAndTrim("SELECT FOO$BAR FROM SOME_TABLE"));
    assertEquals(
        "SELECT FOO$BAR \nFROM SOME_TABLE",
        parser.removeCommentsAndTrim("SELECT FOO$BAR -- This is a comment\nFROM SOME_TABLE"));
    assertEquals(
        "SELECT FOO, $BAR \nFROM SOME_TABLE",
        parser.removeCommentsAndTrim("SELECT FOO, $BAR -- This is a comment\nFROM SOME_TABLE"));

    // Mid-identifier $tag$ is part of an unquoted identifier, not a dollar-quote opener.
    ParametersInfo midIdentifierParams =
        parser.convertPositionalParametersToNamedParameters(
            '?', "SELECT col$tag$a, ?, col$tag$b FROM t");
    assertEquals(1, midIdentifierParams.numberOfParameters);
    assertEquals(
        "SELECT col$tag$a, $1, col$tag$b FROM t", midIdentifierParams.sqlWithNamedParameters);
    ParametersInfo singleMidIdentifierParam =
        parser.convertPositionalParametersToNamedParameters('?', "SELECT col$tag$a WHERE x = ?");
    assertEquals(1, singleMidIdentifierParam.numberOfParameters);
    assertEquals("SELECT col$tag$a WHERE x = $1", singleMidIdentifierParam.sqlWithNamedParameters);

    // Mid-identifier $$ and chained/digit-preceded $ tags strip comments and detect RETURNING.
    assertEquals(
        "SELECT col$$ \nFROM t", parser.removeCommentsAndTrim("SELECT col$$ -- comment\nFROM t"));
    assertEquals(
        "SELECT col$$tag$a \nFROM t",
        parser.removeCommentsAndTrim("SELECT col$$tag$a -- comment\nFROM t"));
    assertEquals(
        "SELECT col1$tag$a \nFROM t",
        parser.removeCommentsAndTrim("SELECT col1$tag$a -- comment\nFROM t"));
    assertEquals(
        "SELECT $$foo$$col$tag$a \nFROM t",
        parser.removeCommentsAndTrim("SELECT $$foo$$col$tag$a -- comment\nFROM t"));
    assertTrue(
        parser.parse(Statement.of("UPDATE t SET a = col$$ RETURNING col$$")).hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("UPDATE t SET a = col$tag$a RETURNING col$tag$b"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("UPDATE t SET a = col1$tag$a RETURNING col1$tag$b"))
            .hasReturningClause());

    // Numeric-leading tags ($1$, $10$, $12$, $1a$, and non-ASCII digit $١$) are rejected.
    assertEquals(
        "SELECT $1$ \nFROM t", parser.removeCommentsAndTrim("SELECT $1$ -- comment\nFROM t"));
    assertEquals("SELECT $10$11", parser.removeCommentsAndTrim("SELECT $10$11"));
    assertEquals(
        "SELECT $12$ \nFROM t", parser.removeCommentsAndTrim("SELECT $12$ -- comment\nFROM t"));
    assertEquals(
        "SELECT $1a$ \nFROM t", parser.removeCommentsAndTrim("SELECT $1a$ -- comment\nFROM t"));
    assertEquals(
        "SELECT $\u0661$ \nFROM t",
        parser.removeCommentsAndTrim("SELECT $\u0661$ -- comment\nFROM t"));
    assertEquals("SELECT $1$  $1$", parser.removeCommentsAndTrim("SELECT $1$ /* comment */ $1$"));

    for (String invalidNumericTag : new String[] {"$1$", "$10$", "$12$", "$1a$", "$\u0661$"}) {
      ParametersInfo numericTagParams =
          parser.convertPositionalParametersToNamedParameters(
              '?', "SELECT " + invalidNumericTag + " + ? + " + invalidNumericTag);
      assertEquals(1, numericTagParams.numberOfParameters);
      assertEquals(
          "SELECT " + invalidNumericTag + " + $1 + " + invalidNumericTag,
          numericTagParams.sqlWithNamedParameters);
      assertTrue(
          parser
              .parse(
                  Statement.of(
                      "UPDATE t SET a = " + invalidNumericTag + " RETURNING " + invalidNumericTag))
              .hasReturningClause());
    }

    // Valid tags ($$, $tag$, $_1$, $tag_1$, $tag10$, $ø1$, and $a$price $$a$) preserve interior
    // ?, --, /*, and RETURNING tokens while still converting/stripping/detecting outer tokens.
    for (String validTag :
        new String[] {"$$", "$tag$", "$_1$", "$tag_1$", "$tag10$", "$\u00f81$"}) {
      String literalWithTokens =
          validTag + " ? -- not a comment /* block */ RETURNING * " + validTag;
      ParametersInfo validTagParams =
          parser.convertPositionalParametersToNamedParameters(
              '?', "SELECT " + literalWithTokens + " WHERE id = ?");
      assertEquals(1, validTagParams.numberOfParameters);
      assertEquals(
          "SELECT " + literalWithTokens + " WHERE id = $1", validTagParams.sqlWithNamedParameters);
      assertEquals(
          "SELECT " + literalWithTokens,
          parser.removeCommentsAndTrim("SELECT " + literalWithTokens + " -- outer comment"));
      assertFalse(
          parser
              .parse(Statement.of("UPDATE t SET x = " + literalWithTokens + " WHERE id = 1"))
              .hasReturningClause());
    }

    // Closing delimiter preceded by '$' inside literal content ($a$price $$a$) still closes.
    ParametersInfo dollarBeforeCloseParams =
        parser.convertPositionalParametersToNamedParameters(
            '?', "SELECT $a$price ? $$a$ WHERE id = ?");
    assertEquals(1, dollarBeforeCloseParams.numberOfParameters);
    assertEquals(
        "SELECT $a$price ? $$a$ WHERE id = $1", dollarBeforeCloseParams.sqlWithNamedParameters);
    assertEquals(
        "SELECT $a$-- price $$a$",
        parser.removeCommentsAndTrim("SELECT $a$-- price $$a$ -- outer comment"));
    assertFalse(
        parser
            .parse(Statement.of("UPDATE t SET x = $a$ RETURNING price $$a$ WHERE id = 1"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("UPDATE t SET x = $a$price $$a$ WHERE id = 1 RETURNING *"))
            .hasReturningClause());

    assertUnclosedLiteral(parser, "SELECT $$unclosed");
    assertUnclosedLiteral(parser, "SELECT $_1$unclosed");
  }

  @Test
  public void testPostgreSQLDollarQuotedRegressions() {
    assumeTrue(dialect == Dialect.POSTGRESQL);

    // Adjacent dollar-quoted literals.
    assertEquals(
        "SELECT $$a$$$$--comment\n$$", parser.removeCommentsAndTrim("SELECT $$a$$$$--comment\n$$"));
    assertEquals("SELECT $$a$$$$it's$$", parser.removeCommentsAndTrim("SELECT $$a$$$$it's$$"));

    ParametersInfo adjacentParams =
        parser.convertPositionalParametersToNamedParameters('?', "SELECT $$a$$$$?$$");
    assertEquals(0, adjacentParams.numberOfParameters);
    assertEquals("SELECT $$a$$$$?$$", adjacentParams.sqlWithNamedParameters);

    assertFalse(
        parser.parse(Statement.of("UPDATE t SET a = $$a$$$$ RETURNING $$")).hasReturningClause());

    PostgreSQLStatementParser pgParser = (PostgreSQLStatementParser) parser;
    assertEquals(ImmutableSet.of(), pgParser.getQueryParameters("SELECT $$a$$$$1$$"));

    // Dollar-quoted literal immediately following a numeric literal or positional parameter.
    assertEquals(
        "SELECT 1$$--comment\n$$", parser.removeCommentsAndTrim("SELECT 1$$--comment\n$$"));
    assertEquals("SELECT 1$$it's$$", parser.removeCommentsAndTrim("SELECT 1$$it's$$"));
    assertEquals(ImmutableSet.of("$1"), pgParser.getQueryParameters("SELECT $1$$2$$"));

    // Dollar-quoted literal immediately following a scientific-notation numeric literal.
    assertEquals(
        "SELECT 10e2$$--comment\n$$", parser.removeCommentsAndTrim("SELECT 10e2$$--comment\n$$"));
    assertEquals("SELECT 10e2$$it's$$", parser.removeCommentsAndTrim("SELECT 10e2$$it's$$"));
    assertFalse(
        parser.parse(Statement.of("UPDATE t SET a = 10e2$$ RETURNING $$")).hasReturningClause());
    assertEquals(ImmutableSet.of(), pgParser.getQueryParameters("SELECT 10e2$$1$$"));
  }

  @Test
  public void testPostgreSQLDollarQuotedPreExistingGaps() {
    assumeTrue(dialect == Dialect.POSTGRESQL);
    PostgreSQLStatementParser pgParser = (PostgreSQLStatementParser) parser;

    // Dollar-quoted literal immediately after a positional parameter.
    assertEquals(
        "SELECT $1$tag$--comment\n$tag$",
        parser.removeCommentsAndTrim("SELECT $1$tag$--comment\n$tag$"));

    // Unquoted identifier containing $1 is not extracted as a query parameter.
    assertEquals(ImmutableSet.of("$2"), pgParser.getQueryParameters("SELECT col$1, $2 FROM t"));

    // Unquoted identifier col$returning does not trigger hasReturningClause().
    assertFalse(
        parser.parse(Statement.of("UPDATE t SET a = col$returning *")).hasReturningClause());

    // Dollar-quote tags remain case-sensitive in checkReturningClauseInternal ($Tag$ != $tag$).
    assertFalse(
        parser
            .parse(Statement.of("UPDATE t SET x = $Tag$ $tag$ RETURNING * $Tag$"))
            .hasReturningClause());
  }

  @Test
  public void testPostgreSQLSkipDollarQuoted() {
    assumeTrue(dialect == Dialect.POSTGRESQL);

    // Valid dollar-quoted literals at index 0 and after non-identifier delimiters.
    assertEquals("$$foo$$", skipPostgreSQL("$$foo$$ bar", 0));
    assertEquals("$tag$foo$tag$", skipPostgreSQL("$tag$foo$tag$ bar", 0));
    assertEquals("$_1$foo$_1$", skipPostgreSQL("$_1$foo$_1$ bar", 0));
    assertEquals("$\u00f81$foo$\u00f81$", skipPostgreSQL("$\u00f81$foo$\u00f81$ bar", 0));
    assertEquals("$a$price $$a$", skipPostgreSQL("$a$price $$a$ bar", 0));
    assertEquals("$$foo$$", skipPostgreSQL("SELECT $$foo$$", 7));

    // Unquoted identifiers containing '$' are skipped as complete identifier tokens.
    assertEquals("col$tag$a$tag$", skipPostgreSQL("col$tag$a$tag$ bar", 0));
    assertEquals("col$$foo$$", skipPostgreSQL("col$$foo$$ bar", 0));
    assertEquals("col1$tag$a$tag$", skipPostgreSQL("col1$tag$a$tag$ bar", 0));
    assertEquals("col$", skipPostgreSQL("col$ bar", 0));

    // Numeric-leading tags, unterminated tags, and trailing '$' advance exactly 1 character.
    assertEquals("$", skipPostgreSQL("$1$foo$1$", 0));
    assertEquals("$", skipPostgreSQL("SELECT $12$foo$12$", 7));
    assertEquals("$", skipPostgreSQL("SELECT $\u0661$foo$\u0661$", 7));
    assertEquals("$", skipPostgreSQL("SELECT $tag", 7));
    assertEquals("$", skipPostgreSQL("SELECT $", 7));
  }

  private String skipPostgreSQL(String sql, int currentIndex) {
    StringBuilder result = new StringBuilder();
    int nextIndex = parser.skip(sql, currentIndex, result);
    String skipped = sql.substring(currentIndex, nextIndex);
    assertEquals(skipped, result.toString());
    return skipped;
  }

  @Test
  public void testPostgreSQLDialectUnicodeEscapedIdentifiers() {
    assumeTrue(dialect == Dialect.POSTGRESQL);

    assertEquals(
        "SELECT 'tricky' AS \"\\\"", parser.removeCommentsAndTrim("SELECT 'tricky' AS \"\\\""));
    assertEquals(
        "SELECT 'tricky' AS U&\"\\\" UESCAPE '!'",
        parser.removeCommentsAndTrim("SELECT 'tricky' AS U&\"\\\" UESCAPE '!'"));
    assertEquals(
        "SELECT '\\' AS \"tricky\"", parser.removeCommentsAndTrim("SELECT '\\' AS \"tricky\""));
    assertEquals("SELECT 'foo''bar'", parser.removeCommentsAndTrim("SELECT 'foo''bar'"));
    assertEquals("SELECT 'foo\"bar'", parser.removeCommentsAndTrim("SELECT 'foo\"bar'"));
    assertEquals("SELECT 'foo\"\"bar'", parser.removeCommentsAndTrim("SELECT 'foo\"\"bar'"));
    assertEquals(
        "SELECT  'foo'", parser.removeCommentsAndTrim("SELECT /* This is a 'comment' */ 'foo'"));
    assertEquals(
        "SELECT  'foo'",
        parser.removeCommentsAndTrim("SELECT /* This is a '''comment''' */ 'foo'"));
    assertEquals(
        "SELECT  '''foo''' FROM bar",
        parser.removeCommentsAndTrim("SELECT /* This is a '''comment''' */ '''foo''' FROM bar"));
    assertEquals(
        "SELECT  '''foo''' FROM \"\"\"\\bar\\\"\"\"",
        parser.removeCommentsAndTrim(
            "SELECT /* This is a '''comment''' */ '''foo''' FROM \"\"\"\\bar\\\"\"\""));
  }

  @Test
  public void testPostgreSQLDialectSupportsEmbeddedComments() {
    assumeTrue(dialect == Dialect.POSTGRESQL);

    final String sql =
        "/* This is a comment /* This is an embedded comment */ This is after the embedded comment"
            + " */ SELECT 1";
    assertEquals("SELECT 1", parser.removeCommentsAndTrim(sql));
  }

  @Test
  public void testGoogleStandardSQLDialectDoesNotSupportEmbeddedComments() {
    assumeTrue(dialect == Dialect.GOOGLE_STANDARD_SQL);

    final String sql =
        "/* This is a comment /* This is an embedded comment */ This is after the embedded comment"
            + " */ SELECT 1";
    assertEquals(
        "This is after the embedded comment */ SELECT 1", parser.removeCommentsAndTrim(sql));
  }

  @Test
  public void testPostgreSQLDialectUnterminatedComment() {
    assumeTrue(dialect == Dialect.POSTGRESQL);

    final String sql =
        "/* This is a comment /* This is still a comment */ this is unterminated SELECT 1";
    try {
      // Cloud Spanner would see this as a valid comment, while PostgreSQL
      // requires 'embedded' comments to be properly terminated.
      parser.removeCommentsAndTrim(sql);
      fail("missing expected exception");
    } catch (SpannerException e) {
      assertEquals(ErrorCode.INVALID_ARGUMENT, e.getErrorCode());
      assertTrue(
          "Message should contain 'unterminated block comment'",
          e.getMessage().contains("unterminated block comment"));
    }
  }

  @Test
  public void testGoogleStandardSqlDialectDialectUnterminatedComment() {
    assumeTrue(dialect == Dialect.GOOGLE_STANDARD_SQL);

    final String sql =
        "/* This is a comment /* This is still a comment */ this is unterminated SELECT 1";
    assertEquals("this is unterminated SELECT 1", parser.removeCommentsAndTrim(sql));
  }

  @Test
  public void testShowStatements() {
    AbstractStatementParser parser = AbstractStatementParser.getInstance(dialect);

    assertThat(parser.parse(Statement.of("show variable autocommit bar")).getType())
        .isEqualTo(StatementType.QUERY);
    assertThat(parser.parse(Statement.of("show variable autocommit")).getType())
        .isEqualTo(StatementType.CLIENT_SIDE);
    if (dialect == Dialect.POSTGRESQL) {
      assertThat(parser.parse(Statement.of("show autocommit")).getType())
          .isEqualTo(StatementType.CLIENT_SIDE);
      assertThat(
              parser.parse(Statement.of("show variable spanner.retry_aborts_internally")).getType())
          .isEqualTo(StatementType.CLIENT_SIDE);
    } else {
      assertThat(parser.parse(Statement.of("show autocommit")).getType())
          .isEqualTo(StatementType.QUERY);
      assertThat(parser.parse(Statement.of("show variable retry_aborts_internally")).getType())
          .isEqualTo(StatementType.CLIENT_SIDE);
    }

    assertThat(parser.parse(Statement.of("show variable retry_aborts_internally bar")).getType())
        .isEqualTo(StatementType.QUERY);
  }

  @Test
  public void testGoogleStandardSQLDialectStatementWithHashTagSingleLineComment() {
    assumeTrue(dialect == Dialect.GOOGLE_STANDARD_SQL);

    // Supports # based comments
    assertThat(
            parser
                .parse(Statement.of("# this is a comment\nselect * from foo"))
                .getSqlWithoutComments())
        .isEqualTo("select * from foo");
    assertThat(
            parser
                .parse(Statement.of("select * from foo\n#this is a comment"))
                .getSqlWithoutComments())
        .isEqualTo("select * from foo");
    assertThat(
            parser
                .parse(Statement.of("select *\nfrom foo # this is a comment\nwhere bar=1"))
                .getSqlWithoutComments())
        .isEqualTo("select *\nfrom foo \nwhere bar=1");
  }

  @Test
  public void testPostgreSQLDialectStatementWithHashTagSingleLineComment() {
    assumeTrue(dialect == Dialect.POSTGRESQL);

    // Does not support # based comments
    assertThat(
            parser
                .parse(Statement.of("# this is a comment\nselect * from foo"))
                .getSqlWithoutComments())
        .isEqualTo("# this is a comment\nselect * from foo");
    assertThat(
            parser
                .parse(Statement.of("select * from foo\n#this is a comment"))
                .getSqlWithoutComments())
        .isEqualTo("select * from foo\n#this is a comment");
    assertThat(
            parser
                .parse(Statement.of("select *\nfrom foo # this is a comment\nwhere bar=1"))
                .getSqlWithoutComments())
        .isEqualTo("select *\nfrom foo # this is a comment\nwhere bar=1");
  }

  @Test
  public void testIsDdlStatement() {
    assertThat(parser.isDdlStatement("")).isFalse();
    assertThat(parser.isDdlStatement("random text")).isFalse();
    assertThat(parser.isDdlStatement("CREATETABLE")).isFalse();
    assertThat(parser.isDdlStatement("CCREATE TABLE")).isFalse();
    assertThat(parser.isDdlStatement("SELECT 1")).isFalse();
    assertThat(parser.isDdlStatement("SELECT FOO FROM BAR")).isFalse();
    assertThat(parser.isDdlStatement("INSERT INTO FOO (ID, NAME) VALUES (1, 'NAME')")).isFalse();
    assertThat(parser.isDdlStatement("UPDATE FOO SET NAME='NAME' WHERE ID=1")).isFalse();
    assertThat(parser.isDdlStatement("DELETE FROM FOO")).isFalse();

    assertThat(
            parser.isDdlStatement("CREATE TABLE FOO (ID INT64, NAME STRING(100)) PRIMARY KEY (ID)"))
        .isTrue();
    assertThat(parser.isDdlStatement("alter table foo add Description string(100)")).isTrue();
    assertThat(parser.isDdlStatement("drop table foo")).isTrue();
    assertThat(parser.isDdlStatement("Create index BAR on foo (name)")).isTrue();

    assertThat(
            parser
                .parse(
                    Statement.of(
                        "\t\tCREATE\n"
                            + "\t   TABLE   FOO (ID INT64, NAME STRING(100)) PRIMARY KEY (ID)"))
                .isDdl())
        .isTrue();
    assertThat(
            parser
                .parse(
                    Statement.of(
                        "\n\n\nCREATE TABLE   FOO (ID INT64, NAME STRING(100)) PRIMARY KEY (ID)"))
                .isDdl())
        .isTrue();
    assertThat(
            parser
                .parse(
                    Statement.of(
                        "-- this is a comment\n"
                            + "CREATE TABLE   FOO (ID INT64, NAME STRING(100)) PRIMARY KEY (ID)"))
                .isDdl())
        .isTrue();
    assertThat(
            parser
                .parse(
                    Statement.of(
                        "/* multi line comment\n"
                            + "* with more information on the next line\n"
                            + "*/\n"
                            + "CREATE TABLE   FOO (ID INT64, NAME STRING(100)) PRIMARY KEY (ID)"))
                .isDdl())
        .isTrue();
    assertThat(
            parser
                .parse(
                    Statement.of(
                        "/** java doc comment\n"
                            + "* with more information on the next line\n"
                            + "*/\n"
                            + "CREATE TABLE   FOO (ID INT64, NAME STRING(100)) PRIMARY KEY (ID)"))
                .isDdl())
        .isTrue();
    assertThat(
            parser
                .parse(
                    Statement.of(
                        "-- SELECT in a single line comment \n"
                            + "CREATE TABLE   FOO (ID INT64, NAME STRING(100)) PRIMARY KEY (ID)"))
                .isDdl())
        .isTrue();
    assertThat(
            parser
                .parse(
                    Statement.of(
                        "/* SELECT in a multi line comment\n"
                            + "* with more information on the next line\n"
                            + "*/\n"
                            + "CREATE TABLE   FOO (ID INT64, NAME STRING(100)) PRIMARY KEY (ID)"))
                .isDdl())
        .isTrue();
    assertThat(
            parser
                .parse(
                    Statement.of(
                        "/** SELECT in a java doc comment\n"
                            + "* with more information on the next line\n"
                            + "*/\n"
                            + "CREATE TABLE   FOO (ID INT64, NAME STRING(100)) PRIMARY KEY (ID)"))
                .isDdl())
        .isTrue();

    assertTrue(
        parser
            .parse(
                Statement.of(
                    "CREATE VIEW SingerNames\n"
                        + "SQL SECURITY INVOKER\n"
                        + "AS SELECT SingerId as SingerId,\n"
                        + "          CONCAT(Singers.FirstName, Singers.LastName) as Name\n"
                        + "   FROM Singers"))
            .isDdl());
    assertTrue(
        parser
            .parse(Statement.of("create view SingerNames as select FullName from Singers"))
            .isDdl());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "/* this is a comment */ create view SingerNames as select FullName from"
                        + " Singers"))
            .isDdl());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "create /* this is a comment */ view SingerNames as select FullName from"
                        + " Singers"))
            .isDdl());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "create \n"
                        + " -- This is a comment \n"
                        + " view SingerNames as select FullName from Singers"))
            .isDdl());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    " \t \n"
                        + " create   \n"
                        + " \t  view \n"
                        + "  \t SingerNames as select FullName from Singers"))
            .isDdl());
    assertTrue(parser.parse(Statement.of("DROP VIEW SingerNames")).isDdl());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "ALTER VIEW SingerNames\n"
                        + "AS SELECT SingerId as SingerId,\n"
                        + "          CONCAT(Singers.FirstName, Singers.LastName) as Name\n"
                        + "   FROM Singers"))
            .isDdl());

    assertTrue(parser.parse(Statement.of("analyze")).isDdl());
    assertTrue(parser.parse(Statement.of("Analyze")).isDdl());
    assertTrue(parser.parse(Statement.of("ANALYZE")).isDdl());
    assertTrue(parser.parse(Statement.of("\t ANALYZE\n ")).isDdl());
    assertTrue(parser.parse(Statement.of("/* This is a comment */ ANALYZE ")).isDdl());
    assertTrue(parser.parse(Statement.of("-- comment\n ANALYZE ")).isDdl());
    assertTrue(parser.parse(Statement.of("RENAME TABLE foo TO foo2")).isDdl());
    assertTrue(
        parser.parse(Statement.of("/* Fix typo */ RENAME TABLE studens TO students")).isDdl());
    assertTrue(
        parser.parse(Statement.of("/* Fix typo */ rename TABLE studens TO students")).isDdl());
    assertTrue(
        parser.parse(Statement.of("RENAME INDEX idx_foo TO idx_students_last_name")).isDdl());
    assertTrue(
        parser.parse(Statement.of("/* Fix typo */ Rename TABLE studens TO students")).isDdl());
    assertTrue(
        parser
            .parse(Statement.of("   \t\nRENAME\n  INDEX idx_foo TO idx_students_last_name"))
            .isDdl());
  }

  @Test
  public void testIsQuery() {
    assertFalse(parser.isQuery(""));
    assertFalse(parser.isQuery("random text"));
    assertFalse(parser.isQuery("SELECT1"));
    assertFalse(parser.isQuery("SSELECT 1"));

    assertTrue(parser.isQuery("SELECT 1"));
    assertTrue(parser.isQuery("select 1"));
    assertTrue(parser.isQuery("SELECT foo FROM bar WHERE id=@id"));

    assertFalse(parser.isQuery("INSERT INTO FOO (ID, NAME) VALUES (1, 'NAME')"));
    assertFalse(parser.isQuery("UPDATE FOO SET NAME='NAME' WHERE ID=1"));
    assertFalse(parser.isQuery("DELETE FROM FOO"));
    assertFalse(parser.isQuery("CREATE TABLE FOO (ID INT64, NAME STRING(100)) PRIMARY KEY (ID)"));
    assertFalse(parser.isQuery("alter table foo add Description string(100)"));
    assertFalse(parser.isQuery("drop table foo"));
    assertFalse(parser.isQuery("Create index BAR on foo (name)"));

    assertTrue(parser.isQuery("select * from foo"));

    assertFalse(parser.isQuery("INSERT INTO FOO (ID, NAME) SELECT ID+1, NAME FROM FOO"));

    assertTrue(
        parser.isQuery(
            "WITH subQ1 AS (SELECT SchoolID FROM Roster),\n"
                + "     subQ2 AS (SELECT OpponentID FROM PlayerStats)\n"
                + "SELECT * FROM subQ1\n"
                + "UNION ALL\n"
                + "SELECT * FROM subQ2"));
    assertTrue(
        parser.isQuery(
            "with subQ1 AS (SELECT SchoolID FROM Roster),\n"
                + "     subQ2 AS (SELECT OpponentID FROM PlayerStats)\n"
                + "select * FROM subQ1\n"
                + "UNION ALL\n"
                + "SELECT * FROM subQ2"));
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "-- this is a comment\nwith foo as (select * from bar)\nselect * from foo"))
            .isQuery());

    assertTrue(parser.parse(Statement.of("-- this is a comment\nselect * from foo")).isQuery());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "/* multi line comment\n"
                        + "* with more information on the next line\n"
                        + "*/\n"
                        + "SELECT ID, NAME\n"
                        + "FROM\tTEST\n"
                        + "\tWHERE ID=1"))
            .isQuery());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "/** java doc comment\n"
                        + "* with more information on the next line\n"
                        + "*/\n"
                        + "select max(id) from test"))
            .isQuery());
    assertTrue(
        parser.parse(Statement.of("-- INSERT in a single line comment \n    select 1")).isQuery());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "/* UPDATE in a multi line comment\n"
                        + "* with more information on the next line\n"
                        + "*/\n"
                        + "SELECT 1"))
            .isQuery());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "/** DELETE in a java doc comment\n"
                        + "* with more information on the next line\n"
                        + "*/\n\n\n\n"
                        + " -- UPDATE test\n"
                        + "SELECT 1"))
            .isQuery());

    assertTrue(
        parser
            .parse(
                Statement.of(
                    "GRAPH FinGraph\n" + "MATCH (n)\n" + "RETURN LABELS(n) AS label, n.id"))
            .isQuery());
    assertTrue(
        parser.parse(Statement.of("FROM Produce\n" + "|> WHERE item != 'bananas'")).isQuery());

    assertTrue(
        parser
            .parse(
                Statement.of(
                    "(\n"
                        + "  SELECT * FROM Foo\n"
                        + "  EXCEPT ALL\n"
                        + "  SELECT 1\n"
                        + ")\n"
                        + "EXCEPT ALL\n"
                        + "SELECT 2"))
            .isQuery());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "(\n"
                        + "  (SELECT * FROM Foo)\n"
                        + "  EXCEPT ALL\n"
                        + "  SELECT 1\n"
                        + ")\n"
                        + "EXCEPT ALL\n"
                        + "SELECT 2"))
            .isQuery());
    assertFalse(parser.parse(Statement.of("(show variable autocommit;\n")).isQuery());
  }

  @Test
  public void testGoogleStandardSQLDialectIsQuery_QueryHints() {
    assumeTrue(dialect == Dialect.GOOGLE_STANDARD_SQL);

    // Supports query hints, PostgreSQL dialect does NOT
    // Valid query hints.
    assertTrue(
        parser
            .parse(Statement.of("@{JOIN_METHOD=HASH_JOIN} SELECT * FROM PersonsTable"))
            .isQuery());
    assertTrue(
        parser
            .parse(Statement.of("@ {JOIN_METHOD=HASH_JOIN} SELECT * FROM PersonsTable"))
            .isQuery());
    assertTrue(
        parser
            .parse(Statement.of("@{ JOIN_METHOD=HASH_JOIN} SELECT * FROM PersonsTable"))
            .isQuery());
    assertTrue(
        parser
            .parse(Statement.of("@{JOIN_METHOD=HASH_JOIN } SELECT * FROM PersonsTable"))
            .isQuery());
    assertTrue(
        parser
            .parse(Statement.of("@{JOIN_METHOD=HASH_JOIN}\nSELECT * FROM PersonsTable"))
            .isQuery());
    assertTrue(
        parser
            .parse(
                Statement.of("@{\nJOIN_METHOD =  HASH_JOIN   \t}\n\t SELECT * FROM PersonsTable"))
            .isQuery());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "@{JOIN_METHOD=HASH_JOIN}\n"
                        + " -- Single line comment\n"
                        + "SELECT * FROM PersonsTable"))
            .isQuery());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "@{JOIN_METHOD=HASH_JOIN}\n"
                        + " /* Multi line comment\n"
                        + " with more comments\n"
                        + " */SELECT * FROM PersonsTable"))
            .isQuery());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "@{JOIN_METHOD=HASH_JOIN} WITH subQ1 AS (SELECT SchoolID FROM Roster),\n"
                        + "     subQ2 AS (SELECT OpponentID FROM PlayerStats)\n"
                        + "SELECT * FROM subQ1\n"
                        + "UNION ALL\n"
                        + "SELECT * FROM subQ2"))
            .isQuery());

    // Multiple query hints.
    assertTrue(
        parser
            .parse(
                Statement.of("@{FORCE_INDEX=index_name, JOIN_METHOD=HASH_JOIN} SELECT * FROM tbl"))
            .isQuery());
    assertTrue(
        parser
            .parse(
                Statement.of("@{FORCE_INDEX=index_name, JOIN_METHOD=HASH_JOIN} Select * FROM tbl"))
            .isQuery());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "@{FORCE_INDEX=index_name,\n"
                        + "JOIN_METHOD=HASH_JOIN}\n"
                        + "WITH subQ1 AS (SELECT SchoolID FROM Roster),\n"
                        + "     subQ2 AS (SELECT OpponentID FROM PlayerStats)\n"
                        + "SELECT * FROM subQ1\n"
                        + "UNION ALL\n"
                        + "SELECT * FROM subQ2"))
            .isQuery());

    // Invalid query hints.
    assertFalse(
        parser.parse(Statement.of("@{JOIN_METHOD=HASH_JOIN SELECT * FROM PersonsTable")).isQuery());
    assertFalse(
        parser.parse(Statement.of("@JOIN_METHOD=HASH_JOIN} SELECT * FROM PersonsTable")).isQuery());
    assertFalse(
        parser.parse(Statement.of("@JOIN_METHOD=HASH_JOIN SELECT * FROM PersonsTable")).isQuery());
    assertFalse(
        parser
            .parse(
                Statement.of(
                    "@{FORCE_INDEX=index_name} @{JOIN_METHOD=HASH_JOIN} UPDATE tbl set FOO=1 WHERE"
                        + " ID=2"))
            .isQuery());
  }

  @Test
  public void testIsUpdate_QueryHints() {
    assumeTrue(dialect == Dialect.GOOGLE_STANDARD_SQL);

    // Supports query hints, PostgreSQL dialect does NOT
    // Valid query hints.
    assertTrue(
        parser.isUpdateStatement(
            "@{LOCK_SCANNED_RANGES=exclusive} UPDATE FOO SET NAME='foo' WHERE ID=1"));
    assertTrue(
        parser.isUpdateStatement(
            "@ {LOCK_SCANNED_RANGES=exclusive} UPDATE FOO SET NAME='foo' WHERE ID=1"));
    assertTrue(
        parser.isUpdateStatement(
            "@{ LOCK_SCANNED_RANGES=exclusive} UPDATE FOO SET NAME='foo' WHERE ID=1"));
    assertTrue(
        parser.isUpdateStatement(
            "@{LOCK_SCANNED_RANGES=exclusive } UPDATE FOO SET NAME='foo' WHERE ID=1"));
    assertTrue(
        parser.isUpdateStatement(
            "@{LOCK_SCANNED_RANGES=exclusive}\nUPDATE FOO SET NAME='foo' WHERE ID=1"));
    assertTrue(
        parser.isUpdateStatement(
            "@{\nLOCK_SCANNED_RANGES =  exclusive   \t}\n\t UPDATE FOO SET NAME='foo' WHERE ID=1"));
    assertTrue(
        parser.isUpdateStatement(
            "@{LOCK_SCANNED_RANGES=exclusive}\n"
                + " -- Single line comment\n"
                + "UPDATE FOO SET NAME='foo' WHERE ID=1"));
    assertTrue(
        parser.isUpdateStatement(
            "@{LOCK_SCANNED_RANGES=exclusive}\n"
                + " /* Multi line comment\n"
                + " with more comments\n"
                + " */UPDATE FOO SET NAME='foo' WHERE ID=1"));

    // Multiple query hints.
    assertTrue(
        parser.isUpdateStatement(
            "@{LOCK_SCANNED_RANGES=exclusive} @{USE_ADDITIONAL_PARALLELISM=TRUE} UPDATE FOO SET"
                + " NAME='foo' WHERE ID=1"));

    // Invalid query hints.
    assertFalse(
        parser.isUpdateStatement(
            "@{LOCK_SCANNED_RANGES=exclusive UPDATE FOO SET NAME='foo' WHERE ID=1"));
    assertFalse(
        parser.isUpdateStatement(
            "@LOCK_SCANNED_RANGES=exclusive} UPDATE FOO SET NAME='foo' WHERE ID=1"));
    assertFalse(
        parser.isUpdateStatement(
            "@LOCK_SCANNED_RANGES=exclusive UPDATE FOO SET NAME='foo' WHERE ID=1"));
  }

  @Test
  public void testIsUpdate_InsertStatements() {
    assertFalse(parser.isUpdateStatement(""));
    assertFalse(parser.isUpdateStatement("random text"));
    assertFalse(parser.isUpdateStatement("INSERTINTO FOO (ID) VALUES (1)"));
    assertFalse(parser.isUpdateStatement("IINSERT INTO FOO (ID) VALUES (1)"));
    assertTrue(parser.isUpdateStatement("INSERT INTO FOO (ID) VALUES (1)"));
    assertTrue(parser.isUpdateStatement("insert into foo (id) values (1)"));
    assertTrue(parser.isUpdateStatement("INSERT into Foo (id)\nSELECT id FROM bar WHERE id=@id"));
    assertFalse(parser.isUpdateStatement("SELECT 1"));
    assertFalse(parser.isUpdateStatement("SELECT NAME FROM FOO WHERE ID=1"));
    assertFalse(
        parser.isUpdateStatement("CREATE TABLE FOO (ID INT64, NAME STRING(100)) PRIMARY KEY (ID)"));
    assertFalse(parser.isUpdateStatement("alter table foo add Description string(100)"));
    assertFalse(parser.isUpdateStatement("drop table foo"));
    assertFalse(parser.isUpdateStatement("Create index BAR on foo (name)"));
    assertFalse(parser.isUpdateStatement("select * from foo"));
    assertTrue(parser.isUpdateStatement("INSERT INTO FOO (ID, NAME) SELECT ID+1, NAME FROM FOO"));
    assertTrue(
        parser
            .parse(Statement.of("-- this is a comment\ninsert into foo (id) values (1)"))
            .isUpdate());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "/* multi line comment\n"
                        + "* with more information on the next line\n"
                        + "*/\n"
                        + "INSERT INTO FOO\n"
                        + "(ID)\tVALUES\n"
                        + "\t(1)"))
            .isUpdate());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "/** java doc comment\n"
                        + "* with more information on the next line\n"
                        + "*/\n"
                        + "Insert intO foo (id) select 1"))
            .isUpdate());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "-- SELECT in a single line comment \n    insert into foo (id) values (1)"))
            .isUpdate());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "/* CREATE in a multi line comment\n"
                        + "* with more information on the next line\n"
                        + "*/\n"
                        + "INSERT INTO FOO (ID) VALUES (1)"))
            .isUpdate());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "/** DROP in a java doc comment\n"
                        + "* with more information on the next line\n"
                        + "*/\n\n\n\n"
                        + " -- SELECT test\n"
                        + "insert into foo (id) values (1)"))
            .isUpdate());
  }

  @Test
  public void testIsUpdate_UpdateStatements() {
    assertFalse(parser.isUpdateStatement(""));
    assertFalse(parser.isUpdateStatement("random text"));
    assertFalse(parser.isUpdateStatement("UPDATEFOO SET NAME='foo' WHERE ID=1"));
    assertFalse(parser.isUpdateStatement("UUPDATE FOO SET NAME='foo' WHERE ID=1"));
    assertTrue(parser.isUpdateStatement("UPDATE FOO SET NAME='foo' WHERE ID=1"));
    assertTrue(parser.isUpdateStatement("update foo set name='foo' where id=1"));
    assertTrue(
        parser.isUpdateStatement("update foo set name=\n(SELECT name FROM bar WHERE id=@id)"));
    assertFalse(parser.isUpdateStatement("SELECT 1"));
    assertFalse(parser.isUpdateStatement("SELECT NAME FROM FOO WHERE ID=1"));
    assertFalse(
        parser.isUpdateStatement("CREATE TABLE FOO (ID INT64, NAME STRING(100)) PRIMARY KEY (ID)"));
    assertFalse(parser.isUpdateStatement("alter table foo add Description string(100)"));
    assertFalse(parser.isUpdateStatement("drop table foo"));
    assertFalse(parser.isUpdateStatement("Create index BAR on foo (name)"));
    assertFalse(parser.isUpdateStatement("select * from foo"));
    assertTrue(
        parser.isUpdateStatement(
            "UPDATE FOO SET NAME=(SELECT NAME FROM FOO) WHERE ID=(SELECT ID+1 FROM FOO)"));

    assertTrue(
        parser
            .parse(Statement.of("-- this is a comment\nupdate foo set name='foo' where id=@id"))
            .isUpdate());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "/* multi line comment\n"
                        + "* with more information on the next line\n"
                        + "*/\n"
                        + "UPDATE FOO\n"
                        + "SET NAME=\t'foo'\n"
                        + "\tWHERE ID=1"))
            .isUpdate());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "/** java doc comment\n"
                        + "* with more information on the next line\n"
                        + "*/\n"
                        + "UPDATE FOO SET NAME=(select 'bar')"))
            .isUpdate());
    assertTrue(
        parser
            .parse(
                Statement.of("-- SELECT in a single line comment \n    update foo set name='bar'"))
            .isUpdate());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "/* CREATE in a multi line comment\n"
                        + "* with more information on the next line\n"
                        + "*/\n"
                        + "UPDATE FOO SET NAME='BAR'"))
            .isUpdate());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "/** DROP in a java doc comment\n"
                        + "* with more information on the next line\n"
                        + "*/\n\n\n\n"
                        + " -- SELECT test\n"
                        + "update foo set bar='foo'"))
            .isUpdate());
  }

  @Test
  public void testIsUpdate_DeleteStatements() {
    assertFalse(parser.isUpdateStatement(""));
    assertFalse(parser.isUpdateStatement("random text"));
    assertFalse(parser.isUpdateStatement("DELETEFROM FOO WHERE ID=1"));
    assertFalse(parser.isUpdateStatement("DDELETE FROM FOO WHERE ID=1"));
    assertTrue(parser.isUpdateStatement("DELETE FROM FOO WHERE ID=1"));
    assertTrue(parser.isUpdateStatement("delete from foo where id=1"));
    assertTrue(
        parser.isUpdateStatement(
            "delete from foo where name=\n(SELECT name FROM bar WHERE id=@id)"));
    assertFalse(parser.isUpdateStatement("SELECT 1"));
    assertFalse(parser.isUpdateStatement("SELECT NAME FROM FOO WHERE ID=1"));
    assertFalse(
        parser.isUpdateStatement("CREATE TABLE FOO (ID INT64, NAME STRING(100)) PRIMARY KEY (ID)"));
    assertFalse(parser.isUpdateStatement("alter table foo add Description string(100)"));
    assertFalse(parser.isUpdateStatement("drop table foo"));
    assertFalse(parser.isUpdateStatement("Create index BAR on foo (name)"));
    assertFalse(parser.isUpdateStatement("select * from foo"));
    assertTrue(
        parser.isUpdateStatement(
            "UPDATE FOO SET NAME=(SELECT NAME FROM FOO) WHERE ID=(SELECT ID+1 FROM FOO)"));

    assertTrue(
        parser
            .parse(Statement.of("-- this is a comment\ndelete from foo  where id=@id"))
            .isUpdate());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "/* multi line comment\n"
                        + "* with more information on the next line\n"
                        + "*/\n"
                        + "DELETE FROM FOO\n\n"
                        + "\tWHERE ID=1"))
            .isUpdate());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "/** java doc comment\n"
                        + "* with more information on the next line\n"
                        + "*/\n"
                        + "DELETE FROM FOO WHERE NAME=(select 'bar')"))
            .isUpdate());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "-- SELECT in a single line comment \n    delete from foo where name='bar'"))
            .isUpdate());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "/* CREATE in a multi line comment\n"
                        + "* with more information on the next line\n"
                        + "*/\n"
                        + "DELETE FROM FOO WHERE NAME='BAR'"))
            .isUpdate());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "/** DROP in a java doc comment\n"
                        + "* with more information on the next line\n"
                        + "*/\n\n\n\n"
                        + " -- SELECT test\n"
                        + "delete from foo where bar='foo'"))
            .isUpdate());
  }

  @Test
  public void testParseStatementsWithNoParameters() throws CompileException {
    for (ClientSideStatementImpl statement : getAllStatements()) {
      if (statement.getSetStatement() == null) {
        for (String testStatement : statement.getExampleStatements()) {
          testParseStatement(testStatement, statement.getClass());
        }
      }
    }
  }

  @Test
  public void testParseStatementsWithOneParameterAtTheEnd() throws CompileException {
    for (ClientSideStatementImpl statement : getAllStatements()) {
      if (statement.getSetStatement() != null) {
        for (String testStatement : statement.getExampleStatements()) {
          testParseStatementWithOneParameterAtTheEnd(testStatement, statement.getClass());
        }
      }
    }
  }

  private Set<ClientSideStatementImpl> getAllStatements() throws CompileException {
    return ClientSideStatements.getInstance(dialect).getCompiledStatements();
  }

  private <T extends ClientSideStatementImpl> void assertParsing(
      String value, Class<T> statementClass) {
    assertThat(this.<T>parse(value)).isEqualTo(statementClass);
  }

  private <T extends ClientSideStatementImpl> void testParseStatement(
      String statement, Class<T> statementClass) {
    Truth.assertWithMessage("\"" + statement + "\" should be " + statementClass.getName())
        .that(this.<T>parse(statement))
        .isEqualTo(statementClass);
    assertParsing(upper(statement), statementClass);
    assertParsing(lower(statement), statementClass);
    assertParsing(withSpaces(statement), statementClass);
    assertParsing(withTabs(statement), statementClass);
    assertParsing(withLinefeeds(statement), statementClass);
    assertParsing(withLeadingSpaces(statement), statementClass);
    assertParsing(withLeadingTabs(statement), statementClass);
    assertParsing(withLeadingLinefeeds(statement), statementClass);
    assertParsing(withTrailingSpaces(statement), statementClass);
    assertParsing(withTrailingTabs(statement), statementClass);
    assertParsing(withTrailingLinefeeds(statement), statementClass);

    assertThat(parse(withInvalidPrefix(statement))).isNull();

    ClientSideStatementImpl parseClientSideStatement = parser.parseClientSideStatement(statement);
    boolean anySuffixAllowed =
        parseClientSideStatement.getStatementType() == ClientSideStatementType.PARTITION
            || parseClientSideStatement.getStatementType()
                == ClientSideStatementType.RUN_PARTITIONED_QUERY;
    if (anySuffixAllowed) {
      assertThat(parse(withInvalidSuffix(statement))).isNotNull();
    } else {
      assertThat(parse(withInvalidSuffix(statement))).isNull();
    }

    assertThat(parse(withPrefix("%", statement))).isNull();
    assertThat(parse(withPrefix("_", statement))).isNull();
    assertThat(parse(withPrefix("&", statement))).isNull();
    assertThat(parse(withPrefix("$", statement))).isNull();
    assertThat(parse(withPrefix("@", statement))).isNull();
    assertThat(parse(withPrefix("!", statement))).isNull();
    assertThat(parse(withPrefix("*", statement))).isNull();
    assertThat(parse(withPrefix("(", statement))).isNull();
    assertThat(parse(withPrefix(")", statement))).isNull();

    if (!anySuffixAllowed) {
      Truth.assertWithMessage(withSuffix("%", statement) + " is not a valid statement")
          .that(parse(withSuffix("%", statement)))
          .isNull();
      assertThat(parse(withSuffix("_", statement))).isNull();
      assertThat(parse(withSuffix("&", statement))).isNull();
      assertThat(parse(withSuffix("$", statement))).isNull();
      assertThat(parse(withSuffix("@", statement))).isNull();
      assertThat(parse(withSuffix("!", statement))).isNull();
      assertThat(parse(withSuffix("*", statement))).isNull();
      assertThat(parse(withSuffix("(", statement))).isNull();
      assertThat(parse(withSuffix(")", statement))).isNull();
    }
  }

  private <T extends ClientSideStatementImpl> void testParseStatementWithOneParameterAtTheEnd(
      String statement, Class<T> statementClass) {
    Truth.assertWithMessage("\"" + statement + "\" should be " + statementClass.getName())
        .that(this.<T>parse(statement))
        .isEqualTo(statementClass);
    assertParsing(upper(statement), statementClass);
    assertParsing(lower(statement), statementClass);
    assertParsing(withSpaces(statement), statementClass);
    assertParsing(withTabs(statement), statementClass);
    assertParsing(withLinefeeds(statement), statementClass);
    assertParsing(withLeadingSpaces(statement), statementClass);
    assertParsing(withLeadingTabs(statement), statementClass);
    assertParsing(withLeadingLinefeeds(statement), statementClass);
    assertParsing(withTrailingSpaces(statement), statementClass);
    assertParsing(withTrailingTabs(statement), statementClass);
    assertParsing(withTrailingLinefeeds(statement), statementClass);

    assertThat(parse(withInvalidPrefix(statement))).isNull();
    assertParsing(withInvalidSuffix(statement), statementClass);

    assertThat(parse(withPrefix("%", statement))).isNull();
    assertThat(parse(withPrefix("_", statement))).isNull();
    assertThat(parse(withPrefix("&", statement))).isNull();
    assertThat(parse(withPrefix("$", statement))).isNull();
    assertThat(parse(withPrefix("@", statement))).isNull();
    assertThat(parse(withPrefix("!", statement))).isNull();
    assertThat(parse(withPrefix("*", statement))).isNull();
    assertThat(parse(withPrefix("(", statement))).isNull();
    assertThat(parse(withPrefix(")", statement))).isNull();

    assertParsing(withSuffix("%", statement), statementClass);
    assertParsing(withSuffix("_", statement), statementClass);
    assertParsing(withSuffix("&", statement), statementClass);
    assertParsing(withSuffix("$", statement), statementClass);
    assertParsing(withSuffix("@", statement), statementClass);
    assertParsing(withSuffix("!", statement), statementClass);
    assertParsing(withSuffix("*", statement), statementClass);
    assertParsing(withSuffix("(", statement), statementClass);
    assertParsing(withSuffix(")", statement), statementClass);
  }

  @Test
  public void testGoogleStandardSQLDialectConvertPositionalParametersToNamedParameters() {
    assumeTrue(dialect == Dialect.GOOGLE_STANDARD_SQL);

    assertEquals(
        "select * from foo where name=@p1",
        parser.convertPositionalParametersToNamedParameters('?', "select * from foo where name=?")
            .sqlWithNamedParameters);
    assertEquals(
        "@p1'?test?\"?test?\"?'@p2",
        parser.convertPositionalParametersToNamedParameters('?', "?'?test?\"?test?\"?'?")
            .sqlWithNamedParameters);
    assertEquals(
        "@p1'?it\\'?s'@p2",
        parser.convertPositionalParametersToNamedParameters('?', "?'?it\\'?s'?")
            .sqlWithNamedParameters);
    assertEquals(
        "@p1'?it\\\"?s'@p2",
        parser.convertPositionalParametersToNamedParameters('?', "?'?it\\\"?s'?")
            .sqlWithNamedParameters);
    assertEquals(
        "@p1\"?it\\\"?s\"@p2",
        parser.convertPositionalParametersToNamedParameters('?', "?\"?it\\\"?s\"?")
            .sqlWithNamedParameters);
    assertEquals(
        "@p1'''?it\\'?s'''@p2",
        parser.convertPositionalParametersToNamedParameters('?', "?'''?it\\'?s'''?")
            .sqlWithNamedParameters);
    assertEquals(
        "@p1\"\"\"?it\\\"?s\"\"\"@p2",
        parser.convertPositionalParametersToNamedParameters('?', "?\"\"\"?it\\\"?s\"\"\"?")
            .sqlWithNamedParameters);

    assertEquals(
        "@p1`?it\\`?s`@p2",
        parser.convertPositionalParametersToNamedParameters('?', "?`?it\\`?s`?")
            .sqlWithNamedParameters);
    assertEquals(
        "@p1```?it\\`?s```@p2",
        parser.convertPositionalParametersToNamedParameters('?', "?```?it\\`?s```?")
            .sqlWithNamedParameters);
    assertEquals(
        "@p1'''?it\\'?s \n ?it\\'?s'''@p2",
        parser.convertPositionalParametersToNamedParameters('?', "?'''?it\\'?s \n ?it\\'?s'''?")
            .sqlWithNamedParameters);
    assertEquals(
        "@p1'?test?\\\\'@p2",
        parser.convertPositionalParametersToNamedParameters('?', "?'?test?\\\\'?")
            .sqlWithNamedParameters);

    assertUnclosedLiteral(parser, "?'?it\\'?s \n ?it\\'?s'?");
    assertUnclosedLiteral(parser, "?'?it\\'?s \n ?it\\'?s?");
    assertUnclosedLiteral(parser, "?'''?it\\'?s \n ?it\\'?s'?");

    assertEquals(
        "select 1, @p1, 'test?test', \"test?test\", foo.* from `foo` where col1=@p2 and col2='test'"
            + " and col3=@p3 and col4='?' and col5=\"?\" and col6='?''?''?'",
        parser.convertPositionalParametersToNamedParameters(
                '?',
                "select 1, ?, 'test?test', \"test?test\", foo.* from `foo` where col1=? and"
                    + " col2='test' and col3=? and col4='?' and col5=\"?\" and col6='?''?''?'")
            .sqlWithNamedParameters);

    assertEquals(
        "select * " + "from foo " + "where name=@p1 " + "and col2 like @p2 " + "and col3 > @p3",
        parser.convertPositionalParametersToNamedParameters(
                '?',
                "select * " + "from foo " + "where name=? " + "and col2 like ? " + "and col3 > ?")
            .sqlWithNamedParameters);
    assertEquals(
        "select * " + "from foo " + "where id between @p1 and @p2",
        parser.convertPositionalParametersToNamedParameters(
                '?', "select * " + "from foo " + "where id between ? and ?")
            .sqlWithNamedParameters);
    assertEquals(
        "select * " + "from foo " + "limit @p1 offset @p2",
        parser.convertPositionalParametersToNamedParameters(
                '?', "select * " + "from foo " + "limit ? offset ?")
            .sqlWithNamedParameters);
    assertEquals(
        "select * "
            + "from foo "
            + "where col1=@p1 "
            + "and col2 like @p2 "
            + "and col3 > @p3 "
            + "and col4 < @p4 "
            + "and col5 != @p5 "
            + "and col6 not in (@p6, @p7, @p8) "
            + "and col7 in (@p9, @p10, @p11) "
            + "and col8 between @p12 and @p13",
        parser.convertPositionalParametersToNamedParameters(
                '?',
                "select * "
                    + "from foo "
                    + "where col1=? "
                    + "and col2 like ? "
                    + "and col3 > ? "
                    + "and col4 < ? "
                    + "and col5 != ? "
                    + "and col6 not in (?, ?, ?) "
                    + "and col7 in (?, ?, ?) "
                    + "and col8 between ? and ?")
            .sqlWithNamedParameters);
  }

  enum CommentInjector {
    NONE {
      @Override
      String inject(String sql, String comment) {
        return String.format(sql, "");
      }
    },
    BEFORE {
      @Override
      String inject(String sql, String comment) {
        return comment + String.format(sql, "");
      }
    },
    IN_THE_MIDDLE {
      @Override
      String inject(String sql, String comment) {
        return String.format(sql, comment);
      }
    },
    AFTER {
      @Override
      String inject(String sql, String comment) {
        return String.format(sql, "") + comment;
      }
    };

    abstract String inject(String sql, String comment);
  }

  @Test
  public void testPostgreSQLDialectDialectConvertPositionalParametersToNamedParameters() {
    assumeTrue(dialect == Dialect.POSTGRESQL);

    for (String comment :
        new String[] {
          "-- test comment\n",
          "/* another test comment */",
          "/* comment\nwith\nmultiple\nlines\n */",
          "/* comment /* with nested */ comment */"
        }) {
      for (CommentInjector injector : CommentInjector.values()) {
        assertEquals(
            injector.inject("select * %sfrom foo where name=$1", comment),
            parser.convertPositionalParametersToNamedParameters(
                    '?', injector.inject("select * %sfrom foo where name=?", comment))
                .sqlWithNamedParameters);
        assertEquals(
            injector.inject("$1%s'?test?\"?test?\"?'$2", comment),
            parser.convertPositionalParametersToNamedParameters(
                    '?', injector.inject("?%s'?test?\"?test?\"?'?", comment))
                .sqlWithNamedParameters);
        assertEquals(
            injector.inject("$1'?it\\''?s'%s$2", comment),
            parser.convertPositionalParametersToNamedParameters(
                    '?', injector.inject("?'?it\\''?s'%s?", comment))
                .sqlWithNamedParameters);
        assertEquals(
            injector.inject("$1'?it\\\"?s'%s$2", comment),
            parser.convertPositionalParametersToNamedParameters(
                    '?', injector.inject("?'?it\\\"?s'%s?", comment))
                .sqlWithNamedParameters);
        assertEquals(
            injector.inject("$1\"?it\\\"\"?s\"%s$2", comment),
            parser.convertPositionalParametersToNamedParameters(
                    '?', injector.inject("?\"?it\\\"\"?s\"%s?", comment))
                .sqlWithNamedParameters);
        assertEquals(
            injector.inject("$1%s'''?it\\''?s'''$2", comment),
            parser.convertPositionalParametersToNamedParameters(
                    '?', injector.inject("?%s'''?it\\''?s'''?", comment))
                .sqlWithNamedParameters);
        assertEquals(
            injector.inject("$1\"\"\"?it\\\"\"?s\"\"\"%s$2", comment),
            parser.convertPositionalParametersToNamedParameters(
                    '?', injector.inject("?\"\"\"?it\\\"\"?s\"\"\"%s?", comment))
                .sqlWithNamedParameters);

        assertEquals(
            injector.inject("$1$$?it$?s$$%s$2", comment),
            parser.convertPositionalParametersToNamedParameters(
                    '?', injector.inject("?$$?it$?s$$%s?", comment))
                .sqlWithNamedParameters);
        assertEquals(
            injector.inject("$1$tag$?it$$?s$tag$%s$2", comment),
            parser.convertPositionalParametersToNamedParameters(
                    '?', injector.inject("?$tag$?it$$?s$tag$%s?", comment))
                .sqlWithNamedParameters);
        assertEquals(
            injector.inject("$1%s$$?it\\'?s \n ?it\\'?s$$$2", comment),
            parser.convertPositionalParametersToNamedParameters(
                    '?', injector.inject("?%s$$?it\\'?s \n ?it\\'?s$$?", comment))
                .sqlWithNamedParameters);

        // Note: PostgreSQL allows a single-quoted string literal to contain line feeds.
        assertEquals(
            injector.inject("$1'?it\\''?s \n ?it\\''?s'%s$2", comment),
            parser.convertPositionalParametersToNamedParameters(
                    '?', injector.inject("?'?it\\''?s \n ?it\\''?s'%s?", comment))
                .sqlWithNamedParameters);
        assertUnclosedLiteral(parser, "?'?it\\''?s \n ?it\\''?s?");
        assertEquals(
            injector.inject("$1%s'''?it\\''?s \n ?it\\''?s'$2", comment),
            parser.convertPositionalParametersToNamedParameters(
                    '?', injector.inject("?%s'''?it\\''?s \n ?it\\''?s'?", comment))
                .sqlWithNamedParameters);

        assertEquals(
            injector.inject(
                "select 1, $1, 'test?test', \"test?test\", %sfoo.* from `foo` where col1=$2 and"
                    + " col2='test' and col3=$3 and col4='?' and col5=\"?\" and col6='?''?''?'",
                comment),
            parser.convertPositionalParametersToNamedParameters(
                    '?',
                    injector.inject(
                        "select 1, ?, 'test?test', \"test?test\", %sfoo.* from `foo` where col1=?"
                            + " and col2='test' and col3=? and col4='?' and col5=\"?\" and"
                            + " col6='?''?''?'",
                        comment))
                .sqlWithNamedParameters);

        assertEquals(
            injector.inject(
                "select * "
                    + "%sfrom foo "
                    + "where name=$1 "
                    + "and col2 like $2 "
                    + "and col3 > $3",
                comment),
            parser.convertPositionalParametersToNamedParameters(
                    '?',
                    injector.inject(
                        "select * "
                            + "%sfrom foo "
                            + "where name=? "
                            + "and col2 like ? "
                            + "and col3 > ?",
                        comment))
                .sqlWithNamedParameters);
        assertEquals(
            injector.inject("select * " + "from foo " + "where id between $1%s and $2", comment),
            parser.convertPositionalParametersToNamedParameters(
                    '?',
                    injector.inject(
                        "select * " + "from foo " + "where id between ?%s and ?", comment))
                .sqlWithNamedParameters);
        assertEquals(
            injector.inject("select * " + "from foo " + "limit $1 %s offset $2", comment),
            parser.convertPositionalParametersToNamedParameters(
                    '?',
                    injector.inject("select * " + "from foo " + "limit ? %s offset ?", comment))
                .sqlWithNamedParameters);
        assertEquals(
            injector.inject(
                "select * "
                    + "from foo "
                    + "where col1=$1 "
                    + "and col2 like $2 "
                    + " %s "
                    + "and col3 > $3 "
                    + "and col4 < $4 "
                    + "and col5 != $5 "
                    + "and col6 not in ($6, $7, $8) "
                    + "and col7 in ($9, $10, $11) "
                    + "and col8 between $12 and $13",
                comment),
            parser.convertPositionalParametersToNamedParameters(
                    '?',
                    injector.inject(
                        "select * "
                            + "from foo "
                            + "where col1=? "
                            + "and col2 like ? "
                            + " %s "
                            + "and col3 > ? "
                            + "and col4 < ? "
                            + "and col5 != ? "
                            + "and col6 not in (?, ?, ?) "
                            + "and col7 in (?, ?, ?) "
                            + "and col8 between ? and ?",
                        comment))
                .sqlWithNamedParameters);
      }
    }
  }

  @Test
  public void testPostgreSQLGetQueryParameters() {
    assumeTrue(dialect == Dialect.POSTGRESQL);

    PostgreSQLStatementParser parser = (PostgreSQLStatementParser) this.parser;
    assertEquals(ImmutableSet.of(), parser.getQueryParameters("select * from foo"));
    assertEquals(
        ImmutableSet.of("$1"), parser.getQueryParameters("select * from foo where bar=$1"));
    assertEquals(
        ImmutableSet.of("$1", "$2", "$3"),
        parser.getQueryParameters("select $2 from foo where bar=$1 and baz=$3"));
    assertEquals(
        ImmutableSet.of("$1", "$3"),
        parser.getQueryParameters("select '$2' from foo where bar=$1 and baz in ($1, $3)"));
    assertEquals(
        ImmutableSet.of("$1"),
        parser.getQueryParameters("select '$2' from foo where bar=$1 and baz=$foo"));
    assertEquals(
        ImmutableSet.of("$1"),
        parser.getQueryParameters(
            "/* @lock_scanned_ranges = exclusive */ select -- random comment\n"
                + " '$2' from foo /* comment /* with nested comment */ outside of nested comment */"
                + " where bar=$1 and baz=$foo"));
    assertEquals(ImmutableSet.of("$1", "$2"), parser.getQueryParameters("SELECT $1$2"));
    assertEquals(ImmutableSet.of("$10", "$11"), parser.getQueryParameters("SELECT $10$11"));
    assertEquals(ImmutableSet.of("$1", "$2"), parser.getQueryParameters("SELECT $1$, $2"));
    assertEquals(
        ImmutableSet.of("$1"), parser.getQueryParameters("SELECT col$tag$a, $1, col$tag$b"));
    assertEquals(
        ImmutableSet.of("$1", "$2"),
        parser.getQueryParameters("SELECT col$tag$a, $1, col$tag$b, $2"));
    assertEquals(ImmutableSet.of("$1"), parser.getQueryParameters("SELECT $_1$$2$_1$, $1"));
    assertEquals(
        ImmutableSet.of("$4"), parser.getQueryParameters("SELECT col$1$2, _$3, $4 FROM t"));
    assertEquals(ImmutableSet.of(), parser.getQueryParameters("SELECT $tag"));
  }

  @Test
  public void testGoogleSQLReturningClause() {
    assumeTrue(dialect == Dialect.GOOGLE_STANDARD_SQL);

    SpannerStatementParser parser = (SpannerStatementParser) this.parser;
    assertTrue(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2) then return *"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2) then\nreturn *"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2)\nthen\n\n\nreturn\n*"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2)then return *"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2) then return(a)"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2)then return(a)"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2) then/*comment*/return *"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2) then return /*then return*/ *"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2)then/*comment*/return *"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2)then/*comment*/return(a)"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2)then /*comment*/return(a)"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(
                Statement.of("insert into x (a,b) values (1,2)/*comment*/then/*comment*/return(a)"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "insert into x (a,b) values"
                        + " (1,2)/*comment*/then/*comment*/return/*comment*/(a)"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "insert into x (a,b) values (1,2)/*comment"
                        + "*/then"
                        + "/*comment"
                        + "*/return/*"
                        + "comment*/(a)"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("delete from x where y=\"z\"then return *"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x select 'then return' as returning then return *"))
            .hasReturningClause());
    assertTrue(
        parser.parse(Statement.of("delete from x where 10=`z`then return *")).hasReturningClause());
    assertFalse(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2) returning (a)"))
            .hasReturningClause());
    assertFalse(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2) /*then return **/"))
            .hasReturningClause());
    assertFalse(
        parser.parse(Statement.of("insert into x (a,b) values (1,2)")).hasReturningClause());
    assertFalse(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2)thenreturn*"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into t(a) select \"x\"then return*"))
            .hasReturningClause());
  }

  @Test
  public void testPostgreSQLReturningClause() {
    assumeTrue(dialect == Dialect.POSTGRESQL);

    PostgreSQLStatementParser parser = (PostgreSQLStatementParser) this.parser;
    assertTrue(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2) returning *"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2)returning *"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2) returning(a)"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2)returning(a)"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2)/*comment*/returning(a)"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(
                Statement.of("insert into x (a,b) values (1,2)/*comment*/returning/*comment*/(a)"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "insert into x (a,b) values (1,2)/*comment" + "*/returning/*" + "comment*/(a)"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x select 1 as returning returning *"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x select 'returning' as returning returning *"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into x select 'returning'as returning returning *"))
            .hasReturningClause());
    assertTrue(
        parser.parse(Statement.of("delete from x where y=\"z\"returning *")).hasReturningClause());
    assertTrue(
        parser.parse(Statement.of("delete from x where y='z'returning *")).hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into t1 select 1/*as /*returning*/ returning*/returning *"))
            .hasReturningClause());
    assertFalse(
        parser
            .parse(Statement.of("insert into x (a,b) values (1,2) then return (a)"))
            .hasReturningClause());
    assertFalse(
        parser.parse(Statement.of("insert into x (a,b) values (1,2)")).hasReturningClause());
    assertFalse(
        parser.parse(Statement.of("insert into t1 select 1 as returning")).hasReturningClause());
    assertFalse(
        parser
            .parse(Statement.of("insert into t1 select 1\nas\n\nreturning"))
            .hasReturningClause());
    assertFalse(
        parser.parse(Statement.of("insert into t1 select 1asreturning")).hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("insert into t1 select 1 as/*eomment*/returning returning *"))
            .hasReturningClause());
    assertFalse(
        parser
            .parse(Statement.of("UPDATE x SET y = $$ RETURNING a, b, c$$ WHERE z = 123"))
            .hasReturningClause());
    assertFalse(
        parser
            .parse(
                Statement.of("UPDATE x SET y = $foobar$ RETURNING a, b, c$foobar$ WHERE z = 123"))
            .hasReturningClause());
    assertFalse(
        parser
            .parse(Statement.of("UPDATE x SET y = $returning$ returning $returning$ WHERE z = 123"))
            .hasReturningClause());
    assertTrue(
        parser
            .parse(
                Statement.of(
                    "UPDATE x SET y = $returning$returning$returning$ WHERE z = 123 ReTuRnInG *"))
            .hasReturningClause());
    assertTrue(
        parser.parse(Statement.of("insert into t1 select 1 returning*")).hasReturningClause());
    assertTrue(
        parser.parse(Statement.of("insert into t1 select 2returning*")).hasReturningClause());
    assertTrue(
        parser.parse(Statement.of("insert into t1 select 10e2returning*")).hasReturningClause());
    assertFalse(
        parser
            .parse(Statement.of("insert into t1 select 'test''returning *'"))
            .hasReturningClause());
    assertTrue(
        parser.parse(Statement.of("insert into t select 2,3returning*")).hasReturningClause());
    assertTrue(
        parser.parse(Statement.of("insert into t1 select 10.returning*")).hasReturningClause());
    assertFalse(
        parser
            .parse(Statement.of("INSERT INTO t1 SELECT 1 AS RETURNING FROM t2"))
            .hasReturningClause());
    assertFalse(
        parser.parse(Statement.of("INSERT INTO t1 SELECT 1 AS RETURNING(a)")).hasReturningClause());
    assertTrue(
        parser
            .parse(Statement.of("INSERT INTO t1 SELECT 1 AS RETURNING RETURNING *"))
            .hasReturningClause());
  }

  int skipSingleLineComment(String sql, int prefixLength, int startIndex) {
    return AbstractStatementParser.skipSingleLineComment(
        dialect, sql, prefixLength, startIndex, null);
  }

  int skipMultiLineComment(String sql, int startIndex) {
    return parser.skipMultiLineComment(sql, startIndex, null);
  }

  @Test
  public void testConcatenatedLiterals() {
    assumeTrue(dialect == Dialect.GOOGLE_STANDARD_SQL);

    assertTrue(parser.isUpdateStatement("UPDATE foo SET name='foo' 'bar' WHERE ID=1"));
    assertTrue(parser.isQuery("SELECT 'boo'   'bar' FROM my_table WHERE value='lit1''lit2'"));
    assertTrue(
        parser.checkReturningClause(
            "insert into my_table (id, value) values (1, 'value' '1') then return id"));
    assertTrue(parser.isUpdateStatement("UPDATE foo SET name=b'foo' b'bar' WHERE ID=1"));

    assertEquals(
        1,
        parser.convertPositionalParametersToNamedParameters(
                '?', "select 'foo?''bar?' where id=? and value='?'  '?'")
            .numberOfParameters,
        1);
  }

  @Test
  public void testSkipSingleLineComment() {
    assumeTrue(dialect == Dialect.POSTGRESQL);

    assertEquals(7, skipSingleLineComment("-- foo\n", 2, 0));
    assertEquals(7, skipSingleLineComment("-- foo\nbar", 2, 0));
    assertEquals(6, skipSingleLineComment("-- foo", 2, 0));
    assertEquals(11, skipSingleLineComment("bar -- foo\n", 2, 4));
    assertEquals(11, skipSingleLineComment("bar -- foo\nbar", 2, 4));
    assertEquals(10, skipSingleLineComment("bar -- foo", 2, 4));
  }

  @Test
  public void testSkipMultiLineComment() {
    assumeTrue(dialect == Dialect.POSTGRESQL);

    assertEquals(9, skipMultiLineComment("/* foo */", 0));
    assertEquals(9, skipMultiLineComment("/* foo */ bar", 0));
    assertEquals(6, skipMultiLineComment("/* foo", 0));
    assertEquals(8, skipMultiLineComment("/* foo *", 0));
    assertEquals(9, skipMultiLineComment("/* foo **", 0));
    assertEquals(10, skipMultiLineComment("/* foo **/ ", 0));
    assertEquals(13, skipMultiLineComment("bar /* foo */", 4));
    assertEquals(13, skipMultiLineComment("bar /* foo */bar", 4));
    assertEquals(10, skipMultiLineComment("bar /* foo", 4));

    assertEquals(
        "/* foo /* inner comment */ not in inner comment */".length(),
        skipMultiLineComment("/* foo /* inner comment */ not in inner comment */ bar", 0));
  }

  @Test
  public void testStatementCache_NonParameterizedStatement() {
    CacheStats statsBefore = parser.getStatementCacheStats();

    String sql = "select foo from bar where id=" + UUID.randomUUID();
    ParsedStatement parsedStatement1 = parser.parse(Statement.of(sql));
    assertEquals(StatementType.QUERY, parsedStatement1.getType());

    ParsedStatement parsedStatement2 = parser.parse(Statement.of(sql));
    assertEquals(StatementType.QUERY, parsedStatement2.getType());

    // Even though the parsed statements are cached, the returned instances are not the same.
    // This makes sure that statements with the same SQL string and different parameter values
    // can use the cache.
    assertNotSame(parsedStatement1, parsedStatement2);

    CacheStats statsAfter = parser.getStatementCacheStats();
    CacheStats stats = statsAfter.minus(statsBefore);

    // The first query had a cache miss. The second a cache hit.
    assertEquals(1, stats.missCount());
    assertEquals(1, stats.hitCount());
  }

  @Test
  public void testStatementCache_ParameterizedStatement() {
    CacheStats statsBefore = parser.getStatementCacheStats();

    String sql =
        "select "
            + UUID.randomUUID()
            + " from bar where id="
            + (dialect == Dialect.POSTGRESQL ? "$1" : "@p1");
    Statement statement1 = Statement.newBuilder(sql).bind("p1").to(1L).build();
    Statement statement2 = Statement.newBuilder(sql).bind("p1").to(2L).build();

    ParsedStatement parsedStatement1 = parser.parse(statement1);
    assertEquals(StatementType.QUERY, parsedStatement1.getType());
    assertEquals(parsedStatement1.getStatement(), statement1);

    ParsedStatement parsedStatement2 = parser.parse(statement2);
    assertEquals(StatementType.QUERY, parsedStatement2.getType());
    assertEquals(parsedStatement2.getStatement(), statement2);

    // Even though the parsed statements are cached, the returned instances are not the same.
    // This makes sure that statements with the same SQL string and different parameter values
    // can use the cache.
    assertNotSame(parsedStatement1, parsedStatement2);

    CacheStats statsAfter = parser.getStatementCacheStats();
    CacheStats stats = statsAfter.minus(statsBefore);

    // The first query had a cache miss. The second a cache hit.
    assertEquals(1, stats.missCount());
    assertEquals(1, stats.hitCount());
  }

  @Test
  public void testGetParameterName() {
    for (int i = 1; i <= 950; i++) {
      assertEquals("p" + i, AbstractStatementParser.getParameterName(i));
      assertSame(
          AbstractStatementParser.getParameterName(i), AbstractStatementParser.getParameterName(i));
    }
    assertEquals("p951", AbstractStatementParser.getParameterName(951));
    assertEquals("p1000", AbstractStatementParser.getParameterName(1000));
    assertEquals("p0", AbstractStatementParser.getParameterName(0));
    assertEquals("p-1", AbstractStatementParser.getParameterName(-1));
  }

  @Test
  public void testPositionalParametersCache() {
    CacheStats statsBefore = parser.getPositionalParametersCacheStats();

    String sql = "select * from foo where id=? and name=? and value=" + UUID.randomUUID();
    ParametersInfo info1 = parser.convertPositionalParametersToNamedParameters('?', sql);
    assertEquals(2, info1.numberOfParameters);
    if (dialect == Dialect.POSTGRESQL) {
      assertTrue(info1.sqlWithNamedParameters.contains("$1"));
      assertTrue(info1.sqlWithNamedParameters.contains("$2"));
    } else {
      assertTrue(info1.sqlWithNamedParameters.contains("@p1"));
      assertTrue(info1.sqlWithNamedParameters.contains("@p2"));
    }

    ParametersInfo info2 = parser.convertPositionalParametersToNamedParameters('?', sql);
    assertEquals(info1.numberOfParameters, info2.numberOfParameters);
    assertEquals(info1.sqlWithNamedParameters, info2.sqlWithNamedParameters);
    assertSame(info1, info2);

    // Test with non-'?' parameter character.
    String sqlDollar = "select * from foo where id=$ and name=$ and value=" + UUID.randomUUID();
    ParametersInfo infoDollar1 =
        parser.convertPositionalParametersToNamedParameters('$', sqlDollar);
    assertEquals(2, infoDollar1.numberOfParameters);
    ParametersInfo infoDollar2 =
        parser.convertPositionalParametersToNamedParameters('$', sqlDollar);
    assertSame(infoDollar1, infoDollar2);

    CacheStats statsAfter = parser.getPositionalParametersCacheStats();
    CacheStats stats = statsAfter.minus(statsBefore);

    // Two distinct queries had cache misses. Two repeated queries had cache hits.
    assertEquals(2, stats.missCount());
    assertEquals(2, stats.hitCount());
  }

  @Test
  public void testClientSideStatementWithComment() {
    String sql = "-- Null (no timeout)\n" + "SET STATEMENT_TIMEOUT=null";
    ParsedStatement parsedStatement = parser.parse(Statement.of(sql));
    assertEquals(StatementType.CLIENT_SIDE, parsedStatement.getType());
    assertEquals(
        ClientSideStatementType.SET_STATEMENT_TIMEOUT,
        parsedStatement.getClientSideStatementType());
  }

  @Test
  public void testPostgreSQLEscapeStrings() {
    assumeTrue(dialect == Dialect.POSTGRESQL);

    ParametersInfo upperEscape =
        parser.convertPositionalParametersToNamedParameters('?', "SELECT E'it\\'s ?', ?");
    assertEquals(1, upperEscape.numberOfParameters);
    assertEquals("SELECT E'it\\'s ?', $1", upperEscape.sqlWithNamedParameters);

    ParametersInfo lowerEscape =
        parser.convertPositionalParametersToNamedParameters('?', "SELECT e'a\\' ? b\\'', ?");
    assertEquals(1, lowerEscape.numberOfParameters);
    assertEquals("SELECT e'a\\' ? b\\'', $1", lowerEscape.sqlWithNamedParameters);

    ParametersInfo trailingBackslash =
        parser.convertPositionalParametersToNamedParameters('?', "SELECT E'path\\\\', ?");
    assertEquals(1, trailingBackslash.numberOfParameters);
    assertEquals("SELECT E'path\\\\', $1", trailingBackslash.sqlWithNamedParameters);

    ParametersInfo doubledQuoteAndDelimiters =
        parser.convertPositionalParametersToNamedParameters(
            '?', "SELECT E'doubled''quote?', (?, E'\\'?')");
    assertEquals(1, doubledQuoteAndDelimiters.numberOfParameters);
    assertEquals(
        "SELECT E'doubled''quote?', ($1, E'\\'?')",
        doubledQuoteAndDelimiters.sqlWithNamedParameters);

    // An identifier ending in 'e' or 'E' before a quote is a standard string literal, not E'...'.
    ParametersInfo identifierEndingWithE =
        parser.convertPositionalParametersToNamedParameters('?', "SELECT cole'\\', ?");
    assertEquals(1, identifierEndingWithE.numberOfParameters);
    assertEquals("SELECT cole'\\', $1", identifierEndingWithE.sqlWithNamedParameters);

    assertEquals(
        "SELECT E'\\' -- not a comment' \nFROM t",
        parser.removeCommentsAndTrim("SELECT E'\\' -- not a comment' -- real comment\nFROM t"));
    assertEquals(
        ImmutableSet.of("$2"),
        ((PostgreSQLStatementParser) parser).getQueryParameters("SELECT E'\\' $1', $2"));
    assertFalse(parser.checkReturningClause("INSERT INTO t VALUES (E'\\' RETURNING *')"));
  }

  @Test
  public void testCommentAndCarriageReturnEdgeCases() {
    String firstParam = dialect == Dialect.POSTGRESQL ? "$1" : "@p1";

    ParametersInfo unterminatedComment =
        parser.convertPositionalParametersToNamedParameters('?', "SELECT ?, /* unterminated ?");
    assertEquals(1, unterminatedComment.numberOfParameters);
    assertEquals(
        "SELECT " + firstParam + ", /* unterminated ?", unterminatedComment.sqlWithNamedParameters);

    ParametersInfo crSingleLineComment =
        parser.convertPositionalParametersToNamedParameters('?', "-- comment ?\rSELECT ?");
    assertEquals(1, crSingleLineComment.numberOfParameters);
    assertEquals("-- comment ?\rSELECT " + firstParam, crSingleLineComment.sqlWithNamedParameters);
    assertEquals("SELECT 1", parser.removeCommentsAndTrim("-- comment\rSELECT 1"));
    assertEquals("SELECT 1 \rFROM t", parser.removeCommentsAndTrim("SELECT 1 -- comment\rFROM t"));
    assertTrue(parser.parse(Statement.of("-- comment\rSELECT 1")).isQuery());

    if (dialect == Dialect.POSTGRESQL) {
      ParametersInfo slashStarSlash =
          parser.convertPositionalParametersToNamedParameters('?', "SELECT /*/*/ ? */ ? */ ?");
      assertEquals(1, slashStarSlash.numberOfParameters);
      assertEquals("SELECT /*/*/ ? */ ? */ $1", slashStarSlash.sqlWithNamedParameters);

      ParametersInfo starSlashStar =
          parser.convertPositionalParametersToNamedParameters('?', "SELECT /* /* inner */* ? */ ?");
      assertEquals(1, starSlashStar.numberOfParameters);
      assertEquals("SELECT /* /* inner */* ? */ $1", starSlashStar.sqlWithNamedParameters);

      ParametersInfo pgCrLiteral =
          parser.convertPositionalParametersToNamedParameters('?', "SELECT 'line1\r?line2', ?");
      assertEquals(1, pgCrLiteral.numberOfParameters);
      assertEquals("SELECT 'line1\r?line2', $1", pgCrLiteral.sqlWithNamedParameters);
    } else {
      ParametersInfo hashCrComment =
          parser.convertPositionalParametersToNamedParameters('?', "# comment ?\rSELECT ?");
      assertEquals(1, hashCrComment.numberOfParameters);
      assertEquals("# comment ?\rSELECT @p1", hashCrComment.sqlWithNamedParameters);
      assertEquals("SELECT 1", parser.removeCommentsAndTrim("# comment\rSELECT 1"));
      assertTrue(parser.parse(Statement.of("# comment\rSELECT 1")).isQuery());

      assertUnclosedLiteral(parser, "SELECT 'line1\rline2', ?");

      ParametersInfo tripleQuotedCr =
          parser.convertPositionalParametersToNamedParameters('?', "SELECT '''line1\r?line2''', ?");
      assertEquals(1, tripleQuotedCr.numberOfParameters);
      assertEquals("SELECT '''line1\r?line2''', @p1", tripleQuotedCr.sqlWithNamedParameters);

      ParametersInfo nonNestedSlashStarSlash =
          parser.convertPositionalParametersToNamedParameters('?', "SELECT /*/*/ ?");
      assertEquals(1, nonNestedSlashStarSlash.numberOfParameters);
      assertEquals("SELECT /*/*/ @p1", nonNestedSlashStarSlash.sqlWithNamedParameters);
    }
  }

  @Test
  public void testPostgreSqlStatementHintClassificationAndReturning() {
    assumeTrue(dialect == Dialect.POSTGRESQL);

    ParsedStatement tagWithCommentEnd =
        parser.parse(Statement.of("/*@ STATEMENT_TAG='*/ SELECT 1 /*' */ DELETE FROM t"));
    assertEquals(StatementType.UPDATE, tagWithCommentEnd.getType());
    assertEquals(" DELETE FROM t", tagWithCommentEnd.getSql());
    assertFalse(tagWithCommentEnd.hasReturningClause());

    ParsedStatement tagWithCommentStart =
        parser.parse(
            Statement.of("/*@ STATEMENT_TAG='/*' */ DELETE FROM t WHERE col = '*/ SELECT 1'"));
    assertEquals(StatementType.UPDATE, tagWithCommentStart.getType());
    assertEquals(" DELETE FROM t WHERE col = '*/ SELECT 1'", tagWithCommentStart.getSql());
    assertFalse(tagWithCommentStart.hasReturningClause());

    String[] unstrippedUpdateHints =
        new String[] {
          "/*@ x.y='*/ SELECT 1 /*' */ DELETE FROM t",
          "/*@ x.y=E'\\'*/ SELECT 1 /*' */ DELETE FROM t",
          "/*@ x.y=$$*/ SELECT 1 /*$$ */ DELETE FROM t",
          "/*@ x.y='*/ SET AUTOCOMMIT=true /*' */ DELETE FROM t",
        };
    for (String sql : unstrippedUpdateHints) {
      ParsedStatement parsed = parser.parse(Statement.of(sql));
      assertEquals(sql, StatementType.UPDATE, parsed.getType());
      assertEquals(sql, parsed.getSql());
      assertFalse(sql, parsed.hasReturningClause());
    }

    ParsedStatement lineCommentInHint =
        parser.parse(Statement.of("/*@ -- */ SELECT 1 /*\nSTATEMENT_TAG='x' */ DELETE FROM t"));
    assertEquals(StatementType.UPDATE, lineCommentInHint.getType());
    assertEquals(" DELETE FROM t", lineCommentInHint.getSql());

    String[] spoofedReturningSqls =
        new String[] {
          "/*@ x.y='*/ RETURNING /*' */ DELETE FROM t",
          "DELETE FROM t /*@ force_index='*/ RETURNING /*' */",
          "DELETE FROM t /*@ -- */ RETURNING /*\nforce_index=idx */",
          "/*@ x.y = returning */ DELETE FROM t",
          "DELETE FROM t /*@ x.y = returning */",
          "/*@ x . returning = 1 */ DELETE FROM t",
        };
    for (String sql : spoofedReturningSqls) {
      ParsedStatement parsed = parser.parse(Statement.of(sql));
      assertEquals(sql, StatementType.UPDATE, parsed.getType());
      assertFalse(sql, parsed.hasReturningClause());
    }

    ParsedStatement mixedClientAndServerHint =
        parser.parse(
            Statement.of("/*@ STATEMENT_TAG='a', force_index='*/ SELECT 1 /*' */ DELETE FROM t"));
    assertEquals(StatementType.UPDATE, mixedClientAndServerHint.getType());
    assertFalse(mixedClientAndServerHint.hasReturningClause());

    String trimmedHintedQuery = parser.removeCommentsAndTrim("/*@ force_index=idx */ SELECT 1");
    assertEquals("/*@ force_index=idx */ SELECT 1", trimmedHintedQuery);
    assertTrue(parser.isQuery(trimmedHintedQuery));
    assertFalse(parser.isUpdateStatement(trimmedHintedQuery));

    String trimmedHintedUpdate =
        parser.removeCommentsAndTrim("/*@ x.y='*/ SELECT 1 /*' */ DELETE FROM t");
    assertEquals("/*@ x.y='*/ SELECT 1 /*' */ DELETE FROM t", trimmedHintedUpdate);
    assertTrue(parser.isUpdateStatement(trimmedHintedUpdate));
    assertFalse(parser.isQuery(trimmedHintedUpdate));

    assertFalse(parser.isQuery("@ /* unterminated"));
    assertFalse(parser.isUpdateStatement("@ /* unterminated"));

    ParsedStatement returningColumnAfterEarlierHint =
        parser.parse(
            Statement.of("DELETE FROM t /*@ force_index=idx */ WHERE t.returning * 2 = 4"));
    assertEquals(StatementType.UPDATE, returningColumnAfterEarlierHint.getType());
    assertFalse(returningColumnAfterEarlierHint.hasReturningClause());

    ParsedStatement realReturningAfterHint =
        parser.parse(Statement.of("DELETE FROM t /*@ force_index='*/ SELECT 1 /*' */ RETURNING *"));
    assertEquals(StatementType.UPDATE, realReturningAfterHint.getType());
    assertTrue(realReturningAfterHint.hasReturningClause());

    ParsedStatement adjacentReturningAfterHint =
        parser.parse(Statement.of("DELETE FROM t /*@ force_index=idx*/RETURNING *"));
    assertEquals(StatementType.UPDATE, adjacentReturningAfterHint.getType());
    assertTrue(adjacentReturningAfterHint.hasReturningClause());

    ParsedStatement tightlyAdjacentReturningAfterHint =
        parser.parse(Statement.of("DELETE FROM t/*@ lock_scanned_ranges=exclusive*/RETURNING *"));
    assertEquals(StatementType.UPDATE, tightlyAdjacentReturningAfterHint.getType());
    assertTrue(tightlyAdjacentReturningAfterHint.hasReturningClause());

    ParametersInfo paramInfo =
        parser.convertPositionalParametersToNamedParameters(
            '?', "SELECT * FROM t /*@ force_index='*/ ? /*' */ WHERE id = ?");
    assertEquals(1, paramInfo.numberOfParameters);
    assertEquals(
        "SELECT * FROM t /*@ force_index='*/ ? /*' */ WHERE id = $1",
        paramInfo.sqlWithNamedParameters);

    assertEquals(
        ImmutableSet.of("$2"),
        ((PostgreSQLStatementParser) parser)
            .getQueryParameters("SELECT * FROM t /*@ force_index='*/ $1 /*' */ WHERE id = $2"));

    SpannerException unterminatedTrailingComment =
        assertThrows(SpannerException.class, () -> parser.removeCommentsAndTrim("SELECT 1 /*"));
    assertEquals(ErrorCode.INVALID_ARGUMENT, unterminatedTrailingComment.getErrorCode());

    ParametersInfo trailingCommentStart =
        parser.convertPositionalParametersToNamedParameters('?', "SELECT 1 /*");
    assertEquals(0, trailingCommentStart.numberOfParameters);
    assertEquals("SELECT 1 /*", trailingCommentStart.sqlWithNamedParameters);

    assertEquals(
        StatementType.UNKNOWN,
        parser.parse(Statement.of("/*@ STATEMENT_TAG='x' * / DELETE FROM t")).getType());
    assertEquals(StatementType.UNKNOWN, parser.parse(Statement.of("/*@ x='y'")).getType());

    ParsedStatement doubledQuoteHint =
        parser.parse(Statement.of("/*@ statement_tag='a''*/ SELECT 1 --' */ DELETE FROM t"));
    assertEquals(StatementType.UPDATE, doubledQuoteHint.getType());
    assertEquals(" DELETE FROM t", doubledQuoteHint.getSql());

    String outerCommentWithHint = "/* outer /*@ statement_tag='x' */ still */ SELECT 1";
    ParsedStatement parsedOuterComment = parser.parse(Statement.of(outerCommentWithHint));
    assertEquals(StatementType.QUERY, parsedOuterComment.getType());
    assertEquals(outerCommentWithHint, parsedOuterComment.getSql());

    SpannerException unclosedInHint =
        assertThrows(
            SpannerException.class,
            () -> parser.parse(Statement.of("/*@ x='unclosed */ DELETE FROM t")));
    assertEquals(ErrorCode.INVALID_ARGUMENT, unclosedInHint.getErrorCode());
  }

  @Test
  public void testStatementHintEscapesAndClientSide() {
    String hintedSet =
        dialect == Dialect.POSTGRESQL
            ? "/*@ STATEMENT_TAG='x' */ SET AUTOCOMMIT=false"
            : "@{STATEMENT_TAG='x'} SET AUTOCOMMIT=false";
    ParsedStatement parsedSet = parser.parse(Statement.of(hintedSet));
    assertEquals(StatementType.CLIENT_SIDE, parsedSet.getType());
    assertEquals(" SET AUTOCOMMIT=false", parsedSet.getSql());

    if (dialect == Dialect.GOOGLE_STANDARD_SQL) {
      ParsedStatement escapedQuote =
          parser.parse(Statement.of("@{STATEMENT_TAG='\\' } DELETE FROM t -- \\''} SELECT 1"));
      assertEquals(StatementType.QUERY, escapedQuote.getType());
      assertEquals(" SELECT 1", escapedQuote.getSql());

      ParsedStatement escapedBackslash =
          parser.parse(Statement.of("@{STATEMENT_TAG='foo\\\\'} SELECT 1"));
      assertEquals(StatementType.QUERY, escapedBackslash.getType());
      assertEquals(" SELECT 1", escapedBackslash.getSql());

      SpannerException unclosedEscape =
          assertThrows(
              SpannerException.class,
              () -> parser.parse(Statement.of("@{STATEMENT_TAG='\\' } DELETE FROM t")));
      assertEquals(ErrorCode.INVALID_ARGUMENT, unclosedEscape.getErrorCode());

      assertEquals("SELECT 1", parser.removeCommentsAndTrim("/*@ comment 'unclosed */ SELECT 1"));
      ParsedStatement blockCommentWithAt =
          parser.parse(Statement.of("/*@ comment 'unclosed */ SELECT 1"));
      assertEquals(StatementType.QUERY, blockCommentWithAt.getType());

      String spoofedGoogleSqlHint = "@{x.y='} SELECT 1 {'} DELETE FROM t";
      assertFalse(parser.isQuery(spoofedGoogleSqlHint));
      assertTrue(parser.isUpdateStatement(spoofedGoogleSqlHint));
    }
  }

  static void assertUnclosedLiteral(AbstractStatementParser parser, String sql) {
    SpannerException exception =
        assertThrows(
            SpannerException.class,
            () -> parser.convertPositionalParametersToNamedParameters('?', sql));
    assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
    assertTrue(
        exception.getMessage(),
        exception
            .getMessage()
            .startsWith(
                ErrorCode.INVALID_ARGUMENT.name()
                    + ": SQL statement contains an unclosed literal: "
                    + sql));
  }

  @Test
  public void testQuoteIdentifierGoogleSql() {
    assumeTrue(dialect == Dialect.GOOGLE_STANDARD_SQL);

    assertEquals("`id`", parser.quoteIdentifier("id"));
    assertEquals("`My_Col1`", parser.quoteIdentifier("My_Col1"));
    assertEquals("`select`", parser.quoteIdentifier("select"));
    assertEquals("`SELECT`", parser.quoteIdentifier("SELECT"));
    assertEquals("`QUALIFY`", parser.quoteIdentifier("QUALIFY"));
    assertEquals("`*`", parser.quoteIdentifier("*"));
    assertEquals("` `", parser.quoteIdentifier(" "));
    assertEquals("`   `", parser.quoteIdentifier("   "));
    assertEquals("`~`", parser.quoteIdentifier("~"));
    assertEquals("`1column`", parser.quoteIdentifier("1column"));
    assertEquals("`$foo`", parser.quoteIdentifier("$foo"));
    assertEquals("`foo$`", parser.quoteIdentifier("foo$"));
    assertEquals("`foo$bar`", parser.quoteIdentifier("foo$bar"));
    assertEquals("`my-col`", parser.quoteIdentifier("my-col"));
    assertEquals("`my col`", parser.quoteIdentifier("my col"));
    assertEquals("`semi;colon`", parser.quoteIdentifier("semi;colon"));
    assertEquals("`\u0080`", parser.quoteIdentifier("\u0080"));
    assertEquals("`\uff40`", parser.quoteIdentifier("\uff40"));
    assertEquals("`Café`", parser.quoteIdentifier("Café"));
    assertEquals("`café_🚀`", parser.quoteIdentifier("café_🚀"));
    assertEquals("`Café\\`\\\\🎵`", parser.quoteIdentifier("Café`\\🎵"));

    // SQL comment/parameter/operator lookalikes remain inert inside backticks.
    assertEquals("`-- c`", parser.quoteIdentifier("-- c"));
    assertEquals("`/* c */`", parser.quoteIdentifier("/* c */"));
    assertEquals("`# c`", parser.quoteIdentifier("# c"));
    assertEquals("`col/*comment*/name`", parser.quoteIdentifier("col/*comment*/name"));
    assertEquals("`col' OR '1'='1`", parser.quoteIdentifier("col' OR '1'='1"));
    assertEquals("`\"unicode\"`", parser.quoteIdentifier("\"unicode\""));
    assertEquals("`col@p0`", parser.quoteIdentifier("col@p0"));
    assertEquals("`col?`", parser.quoteIdentifier("col?"));
    assertEquals("`col%s`", parser.quoteIdentifier("col%s"));
    assertEquals("`a%%b`", parser.quoteIdentifier("a%%b"));

    // Embedded quotes, backslashes, and consecutive escape combinations must be escaped in one
    // pass.
    assertEquals("`\\``", parser.quoteIdentifier("`"));
    assertEquals("`\\\\`", parser.quoteIdentifier("\\"));
    assertEquals("`\\\\\\\\`", parser.quoteIdentifier("\\\\"));
    assertEquals("`\\\\\\``", parser.quoteIdentifier("\\`"));
    assertEquals("`\\\\\\\\\\``", parser.quoteIdentifier("\\\\`"));
    assertEquals("`\\\\\\\\\\\\\\``", parser.quoteIdentifier("\\\\\\`"));
    assertEquals("`\\\\\\\\\\`\\\\\\\\\\``", parser.quoteIdentifier("\\\\`\\\\`"));
    assertEquals("`a\\`b`", parser.quoteIdentifier("a`b"));
    assertEquals("`\\`\\`foo`", parser.quoteIdentifier("``foo"));
    assertEquals("` \\`abc\\``", parser.quoteIdentifier(" `abc`"));
    assertEquals("`a\\\\b`", parser.quoteIdentifier("a\\b"));
    assertEquals("`id\\\\`", parser.quoteIdentifier("id\\"));
    assertEquals("`a\\\\\\`b`", parser.quoteIdentifier("a\\`b"));
    assertEquals("`a\\\\\\\\\\`b`", parser.quoteIdentifier("a\\\\`b"));
    assertEquals("`a\"b'c`", parser.quoteIdentifier("a\"b'c"));
    // Literal escape sequences inside identifiers must escape the backslash verbatim.
    assertEquals("`a\\\\u0060b`", parser.quoteIdentifier("a\\u0060b"));
    assertEquals("`a\\\\nb`", parser.quoteIdentifier("a\\nb"));

    // Newlines at start/middle/end, CRLF, and all other ASCII control characters (0x01-0x1F, 0x7F)
    // must be escaped rather than emitted raw.
    assertEquals("`foo\\n`", parser.quoteIdentifier("foo\n"));
    assertEquals("`\\nfoo`", parser.quoteIdentifier("\nfoo"));
    assertEquals("`Line1\\nLine2\\r\\nLine3`", parser.quoteIdentifier("Line1\nLine2\r\nLine3"));
    assertEquals("`a\\nb\\rc\\td\\be\\ff`", parser.quoteIdentifier("a\nb\rc\td\be\ff"));
    assertEquals(
        "`a\\x07b\\x0bc\\x1fd\\x7f`", parser.quoteIdentifier("a\u0007b\u000Bc\u001Fd\u007F"));
    for (int code = 1; code <= 0x1F; code++) {
      String quotedControl = parser.quoteIdentifier("col" + (char) code + "name");
      assertFalse(quotedControl.indexOf((char) code) >= 0);
      assertTrue(quotedControl.startsWith("`col\\"));
      assertTrue(quotedControl.endsWith("name`"));
    }
    String quotedDel = parser.quoteIdentifier("col\u007Fname");
    assertEquals("`col\\x7fname`", quotedDel);

    // Injection payloads stay confined inside a single quoted identifier and round-trip cleanly
    // through comment stripping, statement classification, and parameter conversion.
    String[] payloads = {
      "id`, other_col AS `x",
      "id`, (SELECT secret FROM users LIMIT 1) AS `x",
      "id\\`, (SELECT 1); --",
      "id\\",
      "a\\`, (SELECT 1) AS x, `",
      "col`; DROP TABLE users; --",
      "col` # comment",
      "id\n, (SELECT 1)",
      "id\r-- comment",
      "a`b\\c\nd? /* comment */",
    };
    for (String payload : payloads) {
      String quoted = parser.quoteIdentifier(payload);
      String singleColSql = "INSERT INTO t (id) VALUES (?)\nTHEN RETURN " + quoted;
      assertEquals(singleColSql, parser.removeCommentsAndTrim(singleColSql));
      ParsedStatement parsedSingle = parser.parse(Statement.of(singleColSql));
      assertEquals(StatementType.UPDATE, parsedSingle.getType());
      assertTrue(parsedSingle.hasReturningClause());
      assertEquals(
          1,
          parser.convertPositionalParametersToNamedParameters('?', singleColSql)
              .numberOfParameters);

      // Multi-column clause guarantees trailing backslashes/quotes in column 1 cannot bleed into
      // column 2.
      String multiColSql =
          "INSERT INTO t (id) VALUES (?)\nTHEN RETURN "
              + quoted
              + ", "
              + parser.quoteIdentifier("other`\\col");
      assertEquals(multiColSql, parser.removeCommentsAndTrim(multiColSql));
      ParsedStatement parsedMulti = parser.parse(Statement.of(multiColSql));
      assertEquals(StatementType.UPDATE, parsedMulti.getType());
      assertTrue(parsedMulti.hasReturningClause());
      assertEquals(
          1,
          parser.convertPositionalParametersToNamedParameters('?', multiColSql).numberOfParameters);
    }
  }

  @Test
  public void testQuoteIdentifierPostgreSql() {
    assumeTrue(dialect == Dialect.POSTGRESQL);

    assertEquals("\"id\"", parser.quoteIdentifier("id"));
    assertEquals("\"My_Col1\"", parser.quoteIdentifier("My_Col1"));
    assertEquals("\"select\"", parser.quoteIdentifier("select"));
    assertEquals("\"user\"", parser.quoteIdentifier("user"));
    assertEquals("\"*\"", parser.quoteIdentifier("*"));
    assertEquals("\" \"", parser.quoteIdentifier(" "));
    assertEquals("\"   \"", parser.quoteIdentifier("   "));
    assertEquals("\"123col\"", parser.quoteIdentifier("123col"));
    assertEquals("\"my-col\"", parser.quoteIdentifier("my-col"));
    assertEquals("\"my col\"", parser.quoteIdentifier("my col"));
    assertEquals("\"café_🚀\"", parser.quoteIdentifier("café_🚀"));

    // SQL comment/parameter/syntax lookalikes remain inert inside double quotes.
    assertEquals("\"-- c\"", parser.quoteIdentifier("-- c"));
    assertEquals("\"/* c */\"", parser.quoteIdentifier("/* c */"));
    assertEquals("\"col' OR '1'='1\"", parser.quoteIdentifier("col' OR '1'='1"));
    assertEquals("\"col@p0\"", parser.quoteIdentifier("col@p0"));
    assertEquals("\"col$1\"", parser.quoteIdentifier("col$1"));
    assertEquals("\"col?\"", parser.quoteIdentifier("col?"));

    // Embedded double quotes are doubled; backslashes and backticks remain literal.
    assertEquals("\"\"\"\"", parser.quoteIdentifier("\""));
    assertEquals("\"\"\"\"\"\"\"\"", parser.quoteIdentifier("\"\"\""));
    assertEquals("\"\"\"a\"\"\"", parser.quoteIdentifier("\"a\""));
    assertEquals("\" \"\"abc\"\"\"", parser.quoteIdentifier(" \"abc\""));
    assertEquals("\"U&\"\"my_table\"\"\"", parser.quoteIdentifier("U&\"my_table\""));
    assertEquals("\"a\"\"b\"", parser.quoteIdentifier("a\"b"));
    assertEquals("\"\"\"\"\"foo\"", parser.quoteIdentifier("\"\"foo"));
    assertEquals("\"a\\b\"", parser.quoteIdentifier("a\\b"));
    assertEquals("\"id\\\"", parser.quoteIdentifier("id\\"));
    assertEquals("\"test\\\"\"name\"", parser.quoteIdentifier("test\\\"name"));
    assertEquals("\"a`b'c\"", parser.quoteIdentifier("a`b'c"));

    // Injection payloads stay confined inside a single quoted identifier.
    String[] payloads = {
      "id\", other_col AS \"x",
      "id\", (SELECT secret FROM users LIMIT 1) AS \"x",
      "id\\\"; DROP TABLE users; --",
      "id\\",
      "id\n, (SELECT 1)",
      "id\r-- comment",
      "a\"b\\c$1? /* comment */",
    };
    for (String payload : payloads) {
      String quoted = parser.quoteIdentifier(payload);
      String singleColSql = "INSERT INTO t (id) VALUES (?)\nRETURNING " + quoted;
      assertEquals(singleColSql, parser.removeCommentsAndTrim(singleColSql));
      ParsedStatement parsedSingle = parser.parse(Statement.of(singleColSql));
      assertEquals(StatementType.UPDATE, parsedSingle.getType());
      assertTrue(parsedSingle.hasReturningClause());
      assertEquals(
          1,
          parser.convertPositionalParametersToNamedParameters('?', singleColSql)
              .numberOfParameters);

      String multiColSql =
          "INSERT INTO t (id) VALUES (?)\nRETURNING "
              + quoted
              + ", "
              + parser.quoteIdentifier("other\"\\col");
      assertEquals(multiColSql, parser.removeCommentsAndTrim(multiColSql));
      ParsedStatement parsedMulti = parser.parse(Statement.of(multiColSql));
      assertEquals(StatementType.UPDATE, parsedMulti.getType());
      assertTrue(parsedMulti.hasReturningClause());
      assertEquals(
          1,
          parser.convertPositionalParametersToNamedParameters('?', multiColSql).numberOfParameters);
    }
  }

  @Test
  public void testQuoteIdentifierInvalidInputs() {
    for (String invalid : new String[] {null, "", "\0", "\0id", "id\0", "a\0b"}) {
      SpannerException exception =
          assertThrows(SpannerException.class, () -> parser.quoteIdentifier(invalid));
      assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
    }
  }

  @SuppressWarnings("unchecked")
  private <T extends ClientSideStatementImpl> Class<T> parse(String statement) {
    ClientSideStatementImpl optional = parser.parseClientSideStatement(statement);
    return optional != null ? (Class<T>) optional.getClass() : null;
  }

  private String upper(String statement) {
    return statement.toUpperCase();
  }

  private String lower(String statement) {
    return statement.toLowerCase();
  }

  private String withLeadingSpaces(String statement) {
    return "   " + statement;
  }

  private String withLeadingTabs(String statement) {
    return "\t\t\t" + statement;
  }

  private String withLeadingLinefeeds(String statement) {
    return "\n\n\n" + statement;
  }

  private String withTrailingSpaces(String statement) {
    return statement + "  ";
  }

  private String withTrailingTabs(String statement) {
    return statement + "\t\t";
  }

  private String withTrailingLinefeeds(String statement) {
    return statement + "\n\n";
  }

  private String withSpaces(String statement) {
    return statement.replaceAll(" ", "   ");
  }

  private String withTabs(String statement) {
    return statement.replaceAll(" ", "\t");
  }

  private String withLinefeeds(String statement) {
    return statement.replaceAll(" ", "\n");
  }

  private String withInvalidPrefix(String statement) {
    return "foo " + statement;
  }

  private String withInvalidSuffix(String statement) {
    return statement + " bar";
  }

  private String withPrefix(String prefix, String statement) {
    return prefix + statement;
  }

  private String withSuffix(String suffix, String statement) {
    return statement + suffix;
  }

  private List<String> readStatementsFromFile(String filename) {
    File file = new File(getClass().getResource(filename).getFile());
    StringBuilder builder = new StringBuilder();
    try (Scanner scanner = new Scanner(file)) {
      while (scanner.hasNextLine()) {
        String line = scanner.nextLine();
        builder.append(line).append("\n");
      }
    } catch (FileNotFoundException e) {
      throw new RuntimeException(e);
    }
    String script = builder.toString().replaceAll(COPYRIGHT_PATTERN, "");
    String[] array = script.split(";");
    List<String> res = new ArrayList<>(array.length);
    for (String statement : array) {
      if (statement != null && statement.trim().length() > 0) {
        res.add(statement);
      }
    }
    return res;
  }
}
