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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.api.client.http.HttpTransport;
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
    ClearcutTransport transport = new ClearcutTransport(new MockHttpTransport(), config);

    TelemetryManager.init(config, transport);

    assertFalse(TelemetryManager.isInitialized());
  }

  @Test
  public void testInit_withEnabledConfig_initializesCustomInstance() {
    TelemetryConfiguration config = TelemetryConfiguration.builder().setEnabled(true).build();
    ClearcutTransport transport = new ClearcutTransport(new MockHttpTransport(), config);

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
    TelemetryManager active = TelemetryManager.initializeForConnection(Boolean.TRUE, null, null);
    assertNotNull(active);
    assertSame(active, TelemetryManager.initializeForConnection(null, null, null));
    assertFalse(TelemetryManager.isGloballyDisabled());

    assertNull(TelemetryManager.initializeForConnection(Boolean.FALSE, null, null));
    assertFalse(TelemetryManager.isInitialized());
    assertTrue(TelemetryManager.isGloballyDisabled());
    assertNull(TelemetryManager.initializeForConnection(Boolean.TRUE, null, null));
  }

  @Test
  public void testInitializeForConnection_reusesMatchingProfileAndInvokesSupplierOnce()
      throws Exception {
    HttpTransport transport = mock(HttpTransport.class);
    AtomicInteger supplierCalls = new AtomicInteger(0);

    TelemetryManager first =
        TelemetryManager.initializeForConnection(
            Boolean.TRUE,
            "profile-a",
            () -> {
              supplierCalls.incrementAndGet();
              return transport;
            });
    TelemetryManager second =
        TelemetryManager.initializeForConnection(
            Boolean.TRUE,
            "profile-a",
            () -> {
              supplierCalls.incrementAndGet();
              return mock(HttpTransport.class);
            });

    assertNotNull(first);
    assertSame(first, second);
    assertEquals(1, supplierCalls.get());
    assertSame(transport, first.getBatcher().getTransport().getHttpTransport());

    TelemetryManager.closeInstance();
    verify(transport).shutdown();
  }

  @Test
  public void testInitializeForConnection_conflictingEstablishedProfileDisablesAndShutsDown()
      throws Exception {
    HttpTransport firstTransport = mock(HttpTransport.class);
    AtomicInteger secondSupplierCalls = new AtomicInteger(0);

    TelemetryManager first =
        TelemetryManager.initializeForConnection(Boolean.TRUE, "profile-a", () -> firstTransport);
    assertNotNull(first);

    TelemetryManager conflicting =
        TelemetryManager.initializeForConnection(
            Boolean.TRUE,
            "profile-b",
            () -> {
              secondSupplierCalls.incrementAndGet();
              return mock(HttpTransport.class);
            });

    assertNull(conflicting);
    assertFalse(TelemetryManager.isInitialized());
    assertTrue(TelemetryManager.isGloballyDisabled());
    assertEquals(0, secondSupplierCalls.get());
    verify(firstTransport).shutdown();
    assertNull(
        TelemetryManager.initializeForConnection(
            Boolean.TRUE, "profile-a", () -> mock(HttpTransport.class)));
  }

  @Test
  public void testInitializeForConnection_supplierOrSetupFailureCleansUpWithoutFallback()
      throws Exception {
    assertNull(
        TelemetryManager.initializeForConnection(
            Boolean.TRUE,
            "profile-throw",
            () -> {
              throw new RuntimeException("simulated TrustStore failure");
            }));
    assertFalse(TelemetryManager.isInitialized());

    assertNull(TelemetryManager.initializeForConnection(Boolean.TRUE, "profile-null", () -> null));
    assertFalse(TelemetryManager.isInitialized());

    // Post-supplier failure shuts down the newly created HttpTransport rather than leaking it
    HttpTransport brokenTransport = mock(HttpTransport.class);
    when(brokenTransport.createRequestFactory()).thenThrow(new RuntimeException("setup failure"));
    assertNull(
        TelemetryManager.initializeForConnection(
            Boolean.TRUE, "profile-broken", () -> brokenTransport));
    assertFalse(TelemetryManager.isInitialized());
    verify(brokenTransport).shutdown();
  }

  @Test
  public void testGetForFailedConnection_mismatchDoesNotDisableActiveAndProvisionalIsReplaced()
      throws Exception {
    // Active established manager is untouched by a failed connection with a different profile
    HttpTransport establishedTransport = mock(HttpTransport.class);
    TelemetryManager established =
        TelemetryManager.initializeForConnection(
            Boolean.TRUE, "profile-a", () -> establishedTransport);
    assertNotNull(established);

    assertNull(
        TelemetryManager.getForFailedConnection(
            Boolean.TRUE, "profile-b", () -> mock(HttpTransport.class)));
    assertTrue(TelemetryManager.isInitialized());
    assertFalse(TelemetryManager.isGloballyDisabled());
    verify(establishedTransport, never()).shutdown();

    // Matching profile on a failed connection reuses the active manager
    assertSame(
        established,
        TelemetryManager.getForFailedConnection(
            Boolean.TRUE, "profile-a", () -> mock(HttpTransport.class)));

    // Failed first connection creates a provisional manager that is replaced without disabling
    // when the first established connection uses a different profile
    TelemetryTestUtils.reset();
    HttpTransport provisionalTransport = mock(HttpTransport.class);
    TelemetryManager provisional =
        TelemetryManager.getForFailedConnection(
            Boolean.TRUE, "profile-failed-first", () -> provisionalTransport);
    assertNotNull(provisional);

    HttpTransport realTransport = mock(HttpTransport.class);
    TelemetryManager real =
        TelemetryManager.initializeForConnection(Boolean.TRUE, "profile-real", () -> realTransport);
    assertNotNull(real);
    assertFalse(TelemetryManager.isGloballyDisabled());
    assertSame(realTransport, real.getBatcher().getTransport().getHttpTransport());
    verify(provisionalTransport).shutdown();
  }

  @Test
  public void testGetForFailedConnection_matchingEstablishedConnectionPromotesProvisional()
      throws Exception {
    HttpTransport firstTransport = mock(HttpTransport.class);
    TelemetryManager provisional =
        TelemetryManager.getForFailedConnection(Boolean.TRUE, "profile-a", () -> firstTransport);
    assertNotNull(provisional);

    AtomicInteger secondSupplierCalls = new AtomicInteger(0);
    TelemetryManager promoted =
        TelemetryManager.initializeForConnection(
            Boolean.TRUE,
            "profile-a",
            () -> {
              secondSupplierCalls.incrementAndGet();
              return mock(HttpTransport.class);
            });
    assertSame(provisional, promoted);
    assertEquals(0, secondSupplierCalls.get());

    // Once promoted to established, a conflicting profile disables globally and shuts down t1
    AtomicInteger thirdSupplierCalls = new AtomicInteger(0);
    assertNull(
        TelemetryManager.initializeForConnection(
            Boolean.TRUE,
            "profile-b",
            () -> {
              thirdSupplierCalls.incrementAndGet();
              return mock(HttpTransport.class);
            }));
    assertFalse(TelemetryManager.isInitialized());
    assertTrue(TelemetryManager.isGloballyDisabled());
    assertEquals(0, thirdSupplierCalls.get());
    verify(firstTransport).shutdown();
  }

  @Test
  public void testGetInstance_createsProvisionalInstanceReplacedByProxiedConnection()
      throws Exception {
    TelemetryManager legacy = TelemetryManager.getInstance();
    assertNotNull(legacy);

    HttpTransport proxied = mock(HttpTransport.class);
    TelemetryManager established =
        TelemetryManager.initializeForConnection(Boolean.TRUE, "proxy-profile", () -> proxied);
    assertNotNull(established);
    assertFalse(TelemetryManager.isGloballyDisabled());
    assertSame(proxied, established.getBatcher().getTransport().getHttpTransport());
    verify(proxied, never()).shutdown();
  }

  @Test
  public void testGetInstance_legacyOverloadsPreserveActiveProxiedInstance() throws Exception {
    HttpTransport proxied = mock(HttpTransport.class);
    TelemetryManager active =
        TelemetryManager.initializeForConnection(Boolean.TRUE, "proxy-profile", () -> proxied);
    assertNotNull(active);

    assertSame(active, TelemetryManager.getInstance());
    assertSame(active, TelemetryManager.getInstance(new Properties()));
    assertTrue(TelemetryManager.isInitialized());
    verify(proxied, never()).shutdown();

    Properties optOut = new Properties();
    optOut.setProperty("EnableDiagnosticTelemetry", "0");
    assertNull(TelemetryManager.getInstance(optOut));
    assertTrue(TelemetryManager.isGloballyDisabled());
    verify(proxied).shutdown();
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
