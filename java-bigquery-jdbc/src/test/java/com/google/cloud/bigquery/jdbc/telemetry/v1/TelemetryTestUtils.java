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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.api.client.http.HttpTransport;
import java.util.List;

/** Test-only access to {@link TelemetryManager}'s package-private lifecycle state. */
public final class TelemetryTestUtils {
  private TelemetryTestUtils() {}

  /** Initializes {@link TelemetryManager} with a mock transport that appends payloads. */
  public static void initCapturingPayloads(List<TelemetryPayload> captured) {
    TelemetryConfiguration config = TelemetryConfiguration.builder().setEnabled(true).build();
    ClearcutTransport transport = mock(ClearcutTransport.class);
    when(transport.send(any()))
        .thenAnswer(
            invocation -> {
              captured.add(invocation.getArgument(0));
              return new TransportResult(true, -1);
            });
    TelemetryManager.resetGlobalDisableForTest();
    TelemetryManager.init(config, transport);
  }

  /**
   * Returns the {@link HttpTransport} currently held by the active {@link TelemetryManager}, or
   * {@code null} if telemetry is not initialized.
   */
  public static HttpTransport getActiveHttpTransport() {
    TelemetryManager manager = TelemetryManager.getActiveInstanceForTest();
    if (manager == null) {
      return null;
    }
    TelemetryBatcher batcher = manager.getBatcher();
    if (batcher == null || batcher.getTransport() == null) {
      return null;
    }
    return batcher.getTransport().getHttpTransport();
  }

  /**
   * Sends a payload through the active {@link TelemetryManager}'s {@link HttpTransport} to a test
   * endpoint URL without closing the transport.
   *
   * @return {@code true} if the Clearcut upload returned a 2xx response
   */
  public static boolean sendWithActiveTransport(String endpointUrl, TelemetryPayload payload) {
    HttpTransport activeTransport = getActiveHttpTransport();
    if (activeTransport == null) {
      return false;
    }
    TelemetryConfiguration config =
        TelemetryConfiguration.builder().setEnabled(true).setEndpointUrl(endpointUrl).build();
    ClearcutTransport transport = new ClearcutTransport(activeTransport, config);
    return transport.send(payload).isSuccess();
  }

  /** Flushes buffered metrics synchronously without closing the active instance. */
  public static void flushWithoutClosing() {
    TelemetryManager.flushActiveForTest();
  }

  /** Flushes and closes the shared instance so captured payloads are delivered. */
  public static void flush() {
    TelemetryManager.closeInstance();
  }

  /** Closes the shared instance without flushing and clears the global opt-out kill switch. */
  public static void reset() {
    TelemetryManager.disableGlobally(null);
    TelemetryManager.resetGlobalDisableForTest();
  }
}
