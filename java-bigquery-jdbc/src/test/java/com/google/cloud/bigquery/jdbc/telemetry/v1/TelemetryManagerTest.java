/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.bigquery.jdbc.telemetry.v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.cloud.bigquery.JobStatistics.QueryStatistics;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TelemetryManagerTest {

  @BeforeEach
  @AfterEach
  public void cleanUp() {
    TelemetryTestUtils.reset();
  }

  @Test
  public void testGetInstance_returnsSameSingletonInstance() {
    TelemetryManager manager1 = TelemetryManager.getInstance();
    TelemetryManager manager2 = TelemetryManager.getInstance();

    assertNotNull(manager1);
    assertSame(manager1, manager2);
    assertTrue(TelemetryManager.isInitialized());
    assertNotNull(manager1.getBatcher());
  }

  @Test
  public void testInit_withDisabledConfig_doesNotInitializeInstance() {
    TelemetryConfiguration config = TelemetryConfiguration.builder().setEnabled(false).build();
    ClearcutTransport transport = new ClearcutTransport(config);

    TelemetryManager.init(config, transport);

    assertFalse(TelemetryManager.isInitialized());
  }

  @Test
  public void testInit_withEnabledConfig_initializesCustomInstance() {
    TelemetryConfiguration config = TelemetryConfiguration.builder().setEnabled(true).build();
    ClearcutTransport transport = new ClearcutTransport(config);

    TelemetryManager.init(config, transport);

    assertTrue(TelemetryManager.isInitialized());
    assertNotNull(TelemetryManager.getInstance().getBatcher());
  }

  @Test
  public void testCloseInstance_resetsSingletonState() {
    TelemetryManager.getInstance();
    assertTrue(TelemetryManager.isInitialized());

    TelemetryManager.closeInstance();
    assertFalse(TelemetryManager.isInitialized());
  }

  @Test
  public void testRunSafely_executesRunnableSuccessfully() {
    AtomicBoolean executed = new AtomicBoolean(false);

    TelemetryManager.runSafely(() -> executed.set(true));

    assertTrue(executed.get());
  }

  @Test
  public void testRunSafely_swallowsExceptionsWithoutThrowing() {
    AtomicBoolean lineAfterException = new AtomicBoolean(false);

    TelemetryManager.runSafely(
        () -> {
          throw new RuntimeException("Simulated telemetry exception");
        });
    lineAfterException.set(true);

    assertTrue(lineAfterException.get());
  }

  @Test
  public void testRunSafely_handlesNullActionGracefully() {
    TelemetryManager.runSafely(null);
    // Verifies no NullPointerException is thrown
  }

  @Test
  public void testToStatementType() {
    assertEquals(
        StatementType.STATEMENT_TYPE_SELECT,
        TelemetryManager.toStatementType(QueryStatistics.StatementType.SELECT));
    assertEquals(
        StatementType.STATEMENT_TYPE_INSERT,
        TelemetryManager.toStatementType(QueryStatistics.StatementType.INSERT));
    assertEquals(
        StatementType.STATEMENT_TYPE_UPDATE,
        TelemetryManager.toStatementType(QueryStatistics.StatementType.UPDATE));
    assertEquals(
        StatementType.STATEMENT_TYPE_DELETE,
        TelemetryManager.toStatementType(QueryStatistics.StatementType.DELETE));
    assertEquals(
        StatementType.STATEMENT_TYPE_MERGE,
        TelemetryManager.toStatementType(QueryStatistics.StatementType.MERGE));
    assertEquals(
        StatementType.STATEMENT_TYPE_CREATE_TABLE,
        TelemetryManager.toStatementType(QueryStatistics.StatementType.CREATE_TABLE));
    assertEquals(
        StatementType.STATEMENT_TYPE_CREATE_MODEL,
        TelemetryManager.toStatementType(QueryStatistics.StatementType.CREATE_MODEL));
    assertEquals(
        StatementType.STATEMENT_TYPE_CREATE_VIEW,
        TelemetryManager.toStatementType(QueryStatistics.StatementType.CREATE_VIEW));
    assertEquals(
        StatementType.STATEMENT_TYPE_DROP_TABLE,
        TelemetryManager.toStatementType(QueryStatistics.StatementType.DROP_TABLE));
    assertEquals(
        StatementType.STATEMENT_TYPE_DROP_VIEW,
        TelemetryManager.toStatementType(QueryStatistics.StatementType.DROP_VIEW));
    assertEquals(
        StatementType.STATEMENT_TYPE_ALTER_TABLE,
        TelemetryManager.toStatementType(QueryStatistics.StatementType.ALTER_TABLE));
    assertEquals(
        StatementType.STATEMENT_TYPE_ALTER_VIEW,
        TelemetryManager.toStatementType(QueryStatistics.StatementType.ALTER_VIEW));
    assertEquals(
        StatementType.STATEMENT_TYPE_SCRIPT,
        TelemetryManager.toStatementType(QueryStatistics.StatementType.SCRIPT));

    assertEquals(StatementType.STATEMENT_TYPE_UNSPECIFIED, TelemetryManager.toStatementType(null));
  }

  @Test
  public void testToAuthenticationType() {
    assertEquals(
        AuthenticationType.AUTHENTICATION_TYPE_SERVICE_ACCOUNT,
        TelemetryManager.toAuthenticationType(0));
    assertEquals(
        AuthenticationType.AUTHENTICATION_TYPE_USER_AUTHENTICATION,
        TelemetryManager.toAuthenticationType(1));
    assertEquals(
        AuthenticationType.AUTHENTICATION_TYPE_TOKEN, TelemetryManager.toAuthenticationType(2));
    assertEquals(
        AuthenticationType.AUTHENTICATION_TYPE_APPLICATION_DEFAULT_CREDENTIALS,
        TelemetryManager.toAuthenticationType(3));
    assertEquals(
        AuthenticationType.AUTHENTICATION_TYPE_EXTERNAL, TelemetryManager.toAuthenticationType(4));

    assertEquals(
        AuthenticationType.AUTHENTICATION_TYPE_CUSTOM, TelemetryManager.toAuthenticationType(5));
    assertEquals(
        AuthenticationType.AUTHENTICATION_TYPE_CUSTOM, TelemetryManager.toAuthenticationType(100));
  }

  @Test
  public void testOptOutConfiguration() {
    Properties props = new Properties();

    // Default is true
    assertTrue(TelemetryConfiguration.builder().resolveProperties(props).build().isEnabled());

    // Disabled via lowercase
    props.setProperty("EnableDiagnosticTelemetry", "false");
    assertFalse(TelemetryConfiguration.builder().resolveProperties(props).build().isEnabled());

    // Disabled via uppercase and "0"
    props.clear();
    props.setProperty("EnableDiagnosticTelemetry", "0");
    assertFalse(TelemetryConfiguration.builder().resolveProperties(props).build().isEnabled());

    // Enabled via "1"
    props.clear();
    props.setProperty("EnableDiagnosticTelemetry", "1");
    assertTrue(TelemetryConfiguration.builder().resolveProperties(props).build().isEnabled());
  }

  @Test
  public void testGlobalKillSwitch() {
    // Turn it on
    Properties props1 = new Properties();
    props1.setProperty("EnableDiagnosticTelemetry", "1");
    TelemetryManager mgr1 = TelemetryManager.getInstance(props1);
    assertNotNull(mgr1);

    // Any connection passes '0', it gets permanently killed
    Properties props2 = new Properties();
    props2.setProperty("EnableDiagnosticTelemetry", "0");
    TelemetryManager mgr2 = TelemetryManager.getInstance(props2);

    // The manager should be null and killed globally
    assertNull(mgr2);
    assertNull(TelemetryManager.getInstance());
    assertNull(TelemetryManager.getInstance(props1));
  }

  @Test
  public void testGetInstance_populatesDriverEnvironment() {
    TelemetryManager manager = TelemetryManager.getInstance();

    DriverEnvironment environment = manager.getBatcher().getConfig().getDriverEnvironment();
    assertNotNull(environment);
    assertEquals(DriverEnvironmentDetector.DRIVER_NAME, environment.getDriverName());
    assertEquals(DriverEnvironmentDetector.CLIENT_LANGUAGE, environment.getClientLanguage());
    assertFalse(environment.getTelemetryTag().isEmpty());
  }

  @Test
  public void testExtractSqlState() {
    assertEquals(
        "42000", TelemetryManager.extractSqlState(new SQLException("bad syntax", "42000")));
    assertEquals("HY000", TelemetryManager.extractSqlState(new SQLException("general", "HY000")));
  }

  @Test
  public void testExtractSqlState_walksCauseChain() {
    SQLException root = new SQLException("overflow", "22003");
    Throwable wrapped = new RuntimeException(new IllegalStateException(root));
    assertEquals("22003", TelemetryManager.extractSqlState(wrapped));
  }

  @Test
  public void testExtractXdbcCode_noSqlStateReturnsEmptyString() {
    assertEquals("", TelemetryManager.extractSqlState(null));
    assertEquals("", TelemetryManager.extractSqlState(new RuntimeException("no state")));
    assertEquals("", TelemetryManager.extractSqlState(new SQLException("none", (String) null)));
  }

  @Test
  public void testGetInstance_nullPropertiesRespectsSystemPropertyOptOut() {
    String key = "BIGQUERY_JDBC_TELEMETRY_ENABLED";
    String previous = System.getProperty(key);
    System.setProperty(key, "false");
    try {
      assertNull(TelemetryManager.getInstance());
      assertFalse(TelemetryManager.isInitialized());
    } finally {
      if (previous == null) {
        System.clearProperty(key);
      } else {
        System.setProperty(key, previous);
      }
    }
  }

  @Test
  public void testOptOut_dropsPendingEventsWithoutFlushing() {
    AtomicInteger requestCount = new AtomicInteger(0);
    MockHttpTransport countingTransport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            requestCount.incrementAndGet();
            return new MockLowLevelHttpRequest(url);
          }
        };
    TelemetryConfiguration config = TelemetryConfiguration.builder().setEnabled(true).build();
    TelemetryManager.init(config, new ClearcutTransport(countingTransport, config));
    TelemetryManager.recordConnectionAttempt(
        Status.STATUS_SUCCESS, 0, AuthenticationType.AUTHENTICATION_TYPE_TOKEN);

    Properties optOut = new Properties();
    optOut.setProperty("EnableDiagnosticTelemetry", "0");
    assertNull(TelemetryManager.getInstance(optOut));

    assertFalse(TelemetryManager.isInitialized());
    assertTrue(TelemetryManager.isGloballyDisabled());
    assertEquals(0, requestCount.get());
    assertNull(TelemetryManager.getInstance());
  }

  @Test
  public void testInitializeForConnection_respectsTypedBooleanAndDisableGlobally() {
    TelemetryManager active = TelemetryManager.initializeForConnection(Boolean.TRUE);
    assertNotNull(active);
    assertSame(active, TelemetryManager.initializeForConnection(null));
    assertFalse(TelemetryManager.isGloballyDisabled());

    assertNull(TelemetryManager.initializeForConnection(Boolean.FALSE));
    assertFalse(TelemetryManager.isInitialized());
    assertTrue(TelemetryManager.isGloballyDisabled());
    assertNull(TelemetryManager.initializeForConnection(Boolean.TRUE));
  }

  @Test
  public void testCheckEnabledOrDisable_respectsPrecedenceAndDoesNotInitialize() {
    String key = "BIGQUERY_JDBC_TELEMETRY_ENABLED";
    String previous = System.getProperty(key);
    try {
      System.clearProperty(key);
      assertTrue(TelemetryManager.checkEnabledOrDisable(null));
      assertFalse(TelemetryManager.isInitialized());
      assertFalse(TelemetryManager.isGloballyDisabled());

      // System property true overrides connection-level false
      System.setProperty(key, "true");
      assertTrue(TelemetryManager.checkEnabledOrDisable(Boolean.FALSE));
      assertFalse(TelemetryManager.isInitialized());
      assertFalse(TelemetryManager.isGloballyDisabled());

      // System property false disables globally even when connection-level override is true
      System.setProperty(key, "false");
      assertFalse(TelemetryManager.checkEnabledOrDisable(Boolean.TRUE));
      assertTrue(TelemetryManager.isGloballyDisabled());
    } finally {
      if (previous == null) {
        System.clearProperty(key);
      } else {
        System.setProperty(key, previous);
      }
    }
  }
}
