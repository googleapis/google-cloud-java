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

package com.google.cloud.storage;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;
import static org.junit.Assert.assertThrows;

import com.google.api.client.googleapis.batch.BatchCallback;
import com.google.api.client.googleapis.batch.BatchRequest;
import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpHeaders;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpRequestFactory;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.http.HttpResponse;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.HttpUnsuccessfulResponseHandler;
import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.core.ApiClock;
import com.google.api.core.NanoClock;
import com.google.cloud.NoCredentials;
import com.google.cloud.http.HttpTransportOptions;
import com.google.common.collect.ImmutableList;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.HistogramPointData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public final class StorageHttpMetricsInterceptorTest {

  private InMemoryMetricReader reader;
  private SdkMeterProvider meterProvider;
  private FakeClock clock;
  private HttpStorageOptions httpOptions;
  private StorageClientMetrics metrics;

  @Before
  public void setUp() {
    reader = InMemoryMetricReader.create();
    meterProvider = SdkMeterProvider.builder().registerMetricReader(reader).build();
    clock = new FakeClock();
    httpOptions =
        StorageOptions.http()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setClock(clock)
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider)
            .build();
    metrics = httpOptions.getStorageClientMetrics();
  }

  @After
  public void tearDown() {
    if (meterProvider != null) {
      meterProvider.close();
    }
  }

  @Test
  public void extractUrlTemplate_cases() {
    String[][] cases = {
      {"https://storage.googleapis.com", "/"},
      {"https://storage.googleapis.com/", "/"},
      {
        "https://storage.googleapis.com/upload/storage/v1/b/my-b/o",
        "/upload/storage/v1/b/{bucket}/o"
      },
      {
        "https://storage.googleapis.com/download/storage/v1/b/my-b/o/my-obj",
        "/download/storage/v1/b/{bucket}/o/{object}"
      },
      {"https://storage.googleapis.com/batch/storage/v1", "/batch/storage/v1"},
      {"https://storage.googleapis.com//batch/storage/v1", "/batch/storage/v1"},
      {"https://storage.googleapis.com/storage/v1/b", "/storage/v1/b"},
      {"https://storage.googleapis.com/storage/v1/b/my-b", "/storage/v1/b/{bucket}"},
      {"https://storage.googleapis.com/storage/v1/b/my-b/o", "/storage/v1/b/{bucket}/o"},
      {
        "https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj",
        "/storage/v1/b/{bucket}/o/{object}"
      },
      {
        "https://storage.googleapis.com/storage/v1/b/my-b/o/dir/sub/file.txt",
        "/storage/v1/b/{bucket}/o/{object}"
      },
      {
        "https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj/compose",
        "/storage/v1/b/{bucket}/o/{object}/compose"
      },
      {
        "https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj/restore",
        "/storage/v1/b/{bucket}/o/{object}/restore"
      },
      {
        "https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj/acl",
        "/storage/v1/b/{bucket}/o/{object}/acl"
      },
      {
        "https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj/acl/allUsers",
        "/storage/v1/b/{bucket}/o/{object}/acl/{entity}"
      },
      {
        "https://storage.googleapis.com/storage/v1/b/b1/o/o1/rewriteTo/b/b2/o/o2",
        "/storage/v1/b/{bucket}/o/{object}/rewriteTo/b/{bucket}/o/{object}"
      },
      {
        "https://storage.googleapis.com/storage/v1/b/b1/o/o1/moveTo/o/o2",
        "/storage/v1/b/{bucket}/o/{object}/moveTo/o/{object}"
      },
      {"https://storage.googleapis.com/storage/v1/b/b1/acl", "/storage/v1/b/{bucket}/acl"},
      {
        "https://storage.googleapis.com/storage/v1/b/b1/acl/allUsers",
        "/storage/v1/b/{bucket}/acl/{entity}"
      },
      {
        "https://storage.googleapis.com/storage/v1/b/b1/defaultObjectAcl",
        "/storage/v1/b/{bucket}/defaultObjectAcl"
      },
      {
        "https://storage.googleapis.com/storage/v1/b/b1/defaultObjectAcl/allUsers",
        "/storage/v1/b/{bucket}/defaultObjectAcl/{entity}"
      },
      {
        "https://storage.googleapis.com/storage/v1/b/b1/notificationConfigs",
        "/storage/v1/b/{bucket}/notificationConfigs"
      },
      {
        "https://storage.googleapis.com/storage/v1/b/b1/notificationConfigs/notif1",
        "/storage/v1/b/{bucket}/notificationConfigs/{notification}"
      },
      {"https://storage.googleapis.com/storage/v1/b/b1/iam", "/storage/v1/b/{bucket}/iam"},
      {
        "https://storage.googleapis.com/storage/v1/b/b1/iam/testPermissions",
        "/storage/v1/b/{bucket}/iam/testPermissions"
      },
      {
        "https://storage.googleapis.com/storage/v1/projects/my-p/hmacKeys/key1",
        "/storage/v1/projects/{project}/hmacKeys/{access_id}"
      },
      {
        "https://storage.googleapis.com/storage/v1/projects/my-p/serviceAccount",
        "/storage/v1/projects/{project}/serviceAccount"
      },
      {"https://storage.googleapis.com/my-b", "/{bucket}"},
      {"https://storage.googleapis.com/my-b/my-obj", "/{bucket}/{object}"},
      {"https://my-bucket.storage.googleapis.com/", "/"},
      {"https://my-bucket.storage.googleapis.com/my-obj", "/{object}"},
      {"https://my-bucket.storage.googleapis.com/dir/my-obj", "/{object}"},
    };

    for (String[] testCase : cases) {
      String url = testCase[0];
      String expectedTemplate = testCase[1];
      assertWithMessage(url)
          .that(StorageHttpMetricsInterceptor.extractUrlTemplate(new GenericUrl(url)))
          .isEqualTo(expectedTemplate);
    }
  }

  @Test
  public void isMediaDownloadRequest_cases() throws IOException {
    HttpRequestFactory factory = new MockHttpTransport().createRequestFactory();
    Object[][] cases = {
      {"GET", "https://storage.googleapis.com/download/storage/v1/b/my-b/o/my-obj", null, true},
      {"GET", "https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj?alt=media", null, true},
      {"POST", "https://storage.googleapis.com/download/storage/v1/b/my-b/o/my-obj", "GET", true},
      {
        "POST", "https://storage.googleapis.com/download/storage/v1/b/my-b/o/my-obj", "PATCH", false
      },
      {"GET", "https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj?alt=json", null, false},
      {"GET", "https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj", null, false},
      {"GET", "https://storage.googleapis.com", null, false},
      {"POST", "https://storage.googleapis.com/download/storage/v1/b/my-b/o/my-obj", null, false},
    };

    for (Object[] testCase : cases) {
      String method = (String) testCase[0];
      String url = (String) testCase[1];
      String methodOverride = (String) testCase[2];
      boolean expected = (boolean) testCase[3];
      HttpRequest request = factory.buildRequest(method, new GenericUrl(url), null);
      if (methodOverride != null) {
        request.getHeaders().set("X-HTTP-Method-Override", methodOverride);
      }
      assertWithMessage("%s %s (override=%s)", method, url, methodOverride)
          .that(StorageHttpMetricsInterceptor.isMediaDownloadRequest(request))
          .isEqualTo(expected);
    }
  }

  @Test
  public void initialize_chainsDelegateExecuteAndResponseInterceptors() throws IOException {
    AtomicBoolean delegateCalled = new AtomicBoolean(false);
    AtomicBoolean execCalled = new AtomicBoolean(false);
    AtomicBoolean respCalled = new AtomicBoolean(false);
    HttpRequestInitializer delegate =
        request -> {
          delegateCalled.set(true);
          request.setInterceptor(req -> execCalled.set(true));
          request.setResponseInterceptor(
              resp -> {
                clock.advanceNanos(50_000_000L);
                respCalled.set(true);
              });
        };
    HttpRequestInitializer interceptor = httpOptions.decorateWithMetrics(delegate);
    HttpTransport transport = createAdvancingTransport(200, 250_000_000L);
    transport
        .createRequestFactory(interceptor)
        .buildGetRequest(
            new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj"))
        .execute();

    assertThat(delegateCalled.get()).isTrue();
    assertThat(execCalled.get()).isTrue();
    assertThat(respCalled.get()).isTrue();
    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(1);
    assertThat(points.get(0).getSum()).isWithin(1e-6).of(0.25);
  }

  @Test
  public void initialize_200Ok_recordsDurationAndFullAttributes() throws IOException {
    HistogramPointData point = executeStatusRequest(200);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isWithin(1e-6).of(0.25);

    Attributes attrs = point.getAttributes();
    assertThat(attrs.get(StorageClientMetrics.KEY_GCP_CLIENT_SERVICE))
        .isEqualTo(StorageClientMetrics.SERVICE_STORAGE);
    assertThat(attrs.get(StorageClientMetrics.KEY_GCP_CLIENT_VERSION))
        .isEqualTo(StorageOptions.version());
    assertThat(attrs.get(StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT))
        .isEqualTo(StorageClientMetrics.ARTIFACT_STORAGE);
    assertThat(attrs.get(StorageClientMetrics.KEY_RPC_SYSTEM_NAME)).isEqualTo("http");
    assertThat(attrs.get(StorageClientMetrics.KEY_HTTP_REQUEST_METHOD)).isEqualTo("GET");
    assertThat(attrs.get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE)).isEqualTo(200L);
    assertThat(attrs.get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_CLOUDPATH);
    assertThat(attrs.get(StorageClientMetrics.KEY_URL_TEMPLATE))
        .isEqualTo("/storage/v1/b/{bucket}/o/{object}");
    assertThat(attrs.get(StorageClientMetrics.KEY_SERVER_ADDRESS))
        .isEqualTo("storage.googleapis.com");
    assertThat(attrs.get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_OK);
    assertThat(ttfbPoints()).isEmpty();
  }

  @Test
  public void initialize_308ResumeIncomplete_recordsDurationWithErrorTypeOk() throws IOException {
    HistogramPointData point = executeStatusRequest(308);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isWithin(1e-6).of(0.25);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(308L);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_OK);
    assertThat(ttfbPoints()).isEmpty();
  }

  @Test
  public void initialize_503ServiceUnavailable_recordsDurationWithErrorTypeUnavailable()
      throws IOException {
    HistogramPointData point = executeStatusRequest(503);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isWithin(1e-6).of(0.25);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(503L);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_UNAVAILABLE);
    assertThat(ttfbPoints()).isEmpty();
  }

  private HistogramPointData executeStatusRequest(int statusCode) throws IOException {
    HttpRequestInitializer interceptor = httpOptions.decorateWithMetrics(null);
    HttpTransport transport = createAdvancingTransport(statusCode, 250_000_000L);
    HttpRequest request =
        transport
            .createRequestFactory(interceptor)
            .buildGetRequest(
                new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj"));
    if (statusCode != 200) {
      request.setThrowExceptionOnExecuteError(false);
    }
    request.execute();

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(1);
    return points.get(0);
  }

  @Test
  public void initialize_mediaDownload200_recordsTtfbAndAttributes() throws IOException {
    HttpRequestInitializer interceptor = httpOptions.decorateWithMetrics(null);
    HttpTransport transport = createAdvancingTransport(200, 250_000_000L);
    transport
        .createRequestFactory(interceptor)
        .buildGetRequest(
            new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj?alt=media"))
        .execute();

    List<HistogramPointData> ttfb = ttfbPoints();
    assertThat(ttfb).hasSize(1);
    HistogramPointData ttfbPoint = ttfb.get(0);
    assertThat(ttfbPoint.getCount()).isEqualTo(1L);
    assertThat(ttfbPoint.getSum()).isWithin(1e-6).of(0.25);
    assertThat(ttfbPoint.getAttributes())
        .isEqualTo(
            Attributes.builder()
                .put(
                    StorageClientMetrics.KEY_GCP_CLIENT_SERVICE,
                    StorageClientMetrics.SERVICE_STORAGE)
                .put(StorageClientMetrics.KEY_GCP_CLIENT_VERSION, StorageOptions.version())
                .put(
                    StorageClientMetrics.KEY_GCP_CLIENT_ARTIFACT,
                    StorageClientMetrics.ARTIFACT_STORAGE)
                .put(StorageClientMetrics.KEY_RPC_SYSTEM_NAME, "http")
                .put(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION, "ReadObject")
                .put(
                    StorageClientMetrics.KEY_NETWORK_PATH,
                    StorageClientMetrics.NETWORK_PATH_CLOUDPATH)
                .put(StorageClientMetrics.KEY_SERVER_ADDRESS, "storage.googleapis.com")
                .build());
  }

  @Test
  public void initialize_postToDownloadUrl_doesNotRecordTtfb() throws IOException {
    HttpRequestInitializer interceptor = httpOptions.decorateWithMetrics(null);
    HttpTransport transport = createAdvancingTransport(200, 120_000_000L);
    transport
        .createRequestFactory(interceptor)
        .buildPostRequest(
            new GenericUrl("https://storage.googleapis.com/download/storage/v1/b/my-b/o/my-obj"),
            null)
        .execute();

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(1);
    assertThat(points.get(0).getAttributes().get(StorageClientMetrics.KEY_HTTP_REQUEST_METHOD))
        .isEqualTo("POST");
    assertThat(ttfbPoints()).isEmpty();
  }

  @Test
  public void initialize_methodOverrideGetToDownloadUrl_recordsTtfb() throws IOException {
    HttpRequestInitializer interceptor = httpOptions.decorateWithMetrics(null);
    HttpTransport transport = createAdvancingTransport(200, 120_000_000L);
    HttpRequest request =
        transport
            .createRequestFactory(interceptor)
            .buildPostRequest(
                new GenericUrl(
                    "https://storage.googleapis.com/download/storage/v1/b/my-b/o/my-obj"),
                null);
    request.getHeaders().set("X-HTTP-Method-Override", "GET");
    request.execute();

    List<HistogramPointData> ttfb = ttfbPoints();
    assertThat(ttfb).hasSize(1);
    HistogramPointData ttfbPoint = ttfb.get(0);
    assertThat(ttfbPoint.getCount()).isEqualTo(1L);
    assertThat(ttfbPoint.getSum()).isWithin(1e-6).of(0.12);
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("ReadObject");
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_SERVER_ADDRESS))
        .isEqualTo("storage.googleapis.com");
  }

  @Test
  public void initialize_clockSkew_clampsDurationToZero() throws IOException {
    HttpRequestInitializer interceptor = httpOptions.decorateWithMetrics(null);
    HttpTransport transport = createAdvancingTransport(200, -250_000_000L);
    HttpRequest request =
        transport
            .createRequestFactory(interceptor)
            .buildGetRequest(
                new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj"));
    request.execute();

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(1);
    assertThat(points.get(0).getCount()).isEqualTo(1L);
    assertThat(points.get(0).getSum()).isEqualTo(0.0);
  }

  @Test
  public void initialize_mediaDownloadClockSkew_clampsTtfbToZero() throws IOException {
    HttpRequestInitializer interceptor = httpOptions.decorateWithMetrics(null);
    HttpTransport transport = createAdvancingTransport(200, -250_000_000L);
    transport
        .createRequestFactory(interceptor)
        .buildGetRequest(
            new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj?alt=media"))
        .execute();

    List<HistogramPointData> ttfb = ttfbPoints();
    assertThat(ttfb).hasSize(1);
    assertThat(ttfb.get(0).getCount()).isEqualTo(1L);
    assertThat(ttfb.get(0).getSum()).isEqualTo(0.0);
  }

  @Test
  public void decorateWithMetrics_defaultClock_usesMonotonicNanoClock() {
    HttpStorageOptions defaultClockOptions =
        StorageOptions.http()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider)
            .build();
    HttpRequestInitializer decorated = defaultClockOptions.decorateWithMetrics(null);
    assertThat(decorated).isInstanceOf(StorageHttpMetricsInterceptor.class);
    assertThat(((StorageHttpMetricsInterceptor) decorated).getClock())
        .isSameInstanceAs(NanoClock.getDefaultClock());
  }

  @Test
  public void initialize_unsuccessfulResponseHandlerReturnsFalseOn404_recordsOnce()
      throws IOException {
    AtomicBoolean handlerCalled = new AtomicBoolean(false);
    HttpRequestInitializer delegate =
        request ->
            request.setUnsuccessfulResponseHandler(
                (req, response, supportsRetry) -> {
                  handlerCalled.set(true);
                  return false;
                });
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(delegate, metrics, clock);

    HttpTransport transport = createAdvancingTransport(404, 80_000_000L);
    HttpRequest request =
        transport
            .createRequestFactory(interceptor)
            .buildGetRequest(
                new GenericUrl(
                    "https://storage.googleapis.com/download/storage/v1/b/my-b/o/missing-obj?alt=media"));
    request.setThrowExceptionOnExecuteError(false);
    request.execute();

    assertThat(handlerCalled.get()).isTrue();

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(1);
    HistogramPointData point = points.get(0);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isWithin(1e-6).of(0.08);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(404L);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_NOT_FOUND);

    List<HistogramPointData> ttfb = ttfbPoints();
    assertThat(ttfb).hasSize(1);
    HistogramPointData ttfbPoint = ttfb.get(0);
    assertThat(ttfbPoint.getCount()).isEqualTo(1L);
    assertThat(ttfbPoint.getSum()).isWithin(1e-6).of(0.08);
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("ReadObject");
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_SERVER_ADDRESS))
        .isEqualTo("storage.googleapis.com");
  }

  @Test
  public void initialize_ioExceptionThenRetrySucceeds_recordsTwoPoints() throws IOException {
    AtomicBoolean firstAttempt = new AtomicBoolean(true);
    HttpRequestInitializer retryDelegate =
        request -> request.setIOExceptionHandler((req, supportsRetry) -> true);
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(retryDelegate, metrics, clock);

    HttpTransport transport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest() {
              @Override
              public LowLevelHttpResponse execute() throws IOException {
                if (firstAttempt.compareAndSet(true, false)) {
                  clock.advanceNanos(100_000_000L);
                  throw new IOException("Connection reset by peer");
                }
                clock.advanceNanos(200_000_000L);
                MockLowLevelHttpResponse response = new MockLowLevelHttpResponse();
                response.setStatusCode(200);
                return response;
              }
            };
          }
        };

    HttpRequest req =
        transport
            .createRequestFactory(interceptor)
            .buildGetRequest(
                new GenericUrl(
                    "https://storage.googleapis.com/download/storage/v1/b/my-b/o/my-obj?alt=media"));
    req.execute();

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(2);

    HistogramPointData errorPoint = findPointByStatus(points, 0L);
    assertThat(errorPoint.getSum()).isWithin(1e-6).of(0.10);
    assertThat(errorPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);

    HistogramPointData okPoint = findPointByStatus(points, 200L);
    assertThat(okPoint.getSum()).isWithin(1e-6).of(0.20);
    assertThat(okPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_OK);

    List<HistogramPointData> ttfb = ttfbPoints();
    assertThat(ttfb).hasSize(1);
    HistogramPointData ttfbPoint = ttfb.get(0);
    assertThat(ttfbPoint.getCount()).isEqualTo(1L);
    assertThat(ttfbPoint.getSum()).isWithin(1e-6).of(0.20);
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("ReadObject");
  }

  @Test
  public void initialize_401RefreshRetryThen200_recordsBothAttempts() throws IOException {
    AtomicBoolean firstAttempt = new AtomicBoolean(true);
    HttpRequestInitializer refreshDelegate =
        request ->
            request.setUnsuccessfulResponseHandler(
                (req, response, supportsRetry) -> {
                  if (response.getStatusCode() == 401) {
                    // Simulate token refresh latency inside the UnsuccessfulResponseHandler;
                    // the 401 request duration and TTFB must be captured before this handler runs.
                    clock.advanceNanos(200_000_000L);
                    return true;
                  }
                  return false;
                });
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(refreshDelegate, metrics, clock);

    HttpTransport transport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest() {
              @Override
              public LowLevelHttpResponse execute() {
                MockLowLevelHttpResponse response = new MockLowLevelHttpResponse();
                if (firstAttempt.compareAndSet(true, false)) {
                  clock.advanceNanos(90_000_000L);
                  response.setStatusCode(401);
                } else {
                  clock.advanceNanos(180_000_000L);
                  response.setStatusCode(200);
                }
                return response;
              }
            };
          }
        };

    HttpRequest req =
        transport
            .createRequestFactory(interceptor)
            .buildGetRequest(
                new GenericUrl(
                    "https://storage.googleapis.com/download/storage/v1/b/my-b/o/my-obj?alt=media"));
    req.execute();

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(2);

    HistogramPointData unauthorizedPoint = findPointByStatus(points, 401L);
    assertThat(unauthorizedPoint.getSum()).isWithin(1e-6).of(0.09);
    assertThat(unauthorizedPoint.getAttributes().get(StorageClientMetrics.KEY_URL_TEMPLATE))
        .isEqualTo("/download/storage/v1/b/{bucket}/o/{object}");
    assertThat(unauthorizedPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo("UNAUTHENTICATED");

    HistogramPointData okPoint = findPointByStatus(points, 200L);
    assertThat(okPoint.getSum()).isWithin(1e-6).of(0.18);
    assertThat(okPoint.getAttributes().get(StorageClientMetrics.KEY_URL_TEMPLATE))
        .isEqualTo("/download/storage/v1/b/{bucket}/o/{object}");
    assertThat(okPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_OK);

    List<HistogramPointData> ttfb = ttfbPoints();
    assertThat(ttfb).hasSize(1);
    HistogramPointData ttfbPoint = ttfb.get(0);
    assertThat(ttfbPoint.getCount()).isEqualTo(2L);
    assertThat(ttfbPoint.getSum()).isWithin(1e-6).of(0.27);
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("ReadObject");
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_SERVER_ADDRESS))
        .isEqualTo("storage.googleapis.com");
  }

  @Test
  public void initialize_batchPart401_doesNotRecordPartDuration() throws IOException {
    AtomicBoolean refreshHandlerCalled = new AtomicBoolean(false);
    AtomicBoolean partSucceeded = new AtomicBoolean(false);
    AtomicBoolean firstBatch = new AtomicBoolean(true);

    HttpRequestInitializer refreshDelegate =
        request ->
            request.setUnsuccessfulResponseHandler(
                (req, response, supportsRetry) -> {
                  if (response.getStatusCode() == 401) {
                    refreshHandlerCalled.set(true);
                    return true;
                  }
                  return false;
                });
    StorageHttpMetricsInterceptor partInterceptor =
        new StorageHttpMetricsInterceptor(refreshDelegate, metrics, clock);
    StorageHttpMetricsInterceptor batchInterceptor =
        new StorageHttpMetricsInterceptor(null, metrics, clock);

    HttpTransport transport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest() {
              @Override
              public LowLevelHttpResponse execute() {
                clock.advanceNanos(100_000_000L);
                String partStatusLine =
                    firstBatch.compareAndSet(true, false)
                        ? "HTTP/1.1 401 Unauthorized"
                        : "HTTP/1.1 200 OK";
                String body =
                    "--batch_boundary\r\n"
                        + "Content-Type: application/http\r\n"
                        + "\r\n"
                        + partStatusLine
                        + "\r\n"
                        + "\r\n"
                        + "--batch_boundary--\r\n";
                MockLowLevelHttpResponse response = new MockLowLevelHttpResponse();
                response.setStatusCode(200);
                response.setContentType("multipart/mixed; boundary=batch_boundary");
                response.setContent(body);
                return response;
              }
            };
          }
        };

    HttpRequest partRequest =
        transport
            .createRequestFactory(partInterceptor)
            .buildGetRequest(
                new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj"));

    BatchRequest batchRequest = new BatchRequest(transport, batchInterceptor);
    batchRequest.setBatchUrl(new GenericUrl("https://storage.googleapis.com/batch/storage/v1"));
    batchRequest.setSleeper(millis -> {});
    batchRequest.queue(
        partRequest,
        Void.class,
        Void.class,
        new BatchCallback<Void, Void>() {
          @Override
          public void onSuccess(Void t, HttpHeaders responseHeaders) {
            partSucceeded.set(true);
          }

          @Override
          public void onFailure(Void e, HttpHeaders responseHeaders) {
            throw new AssertionError("Expected retried batch part to succeed");
          }
        });

    batchRequest.execute();

    assertThat(refreshHandlerCalled.get()).isTrue();
    assertThat(partSucceeded.get()).isTrue();

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(1);
    HistogramPointData point = points.get(0);
    assertThat(point.getCount()).isEqualTo(2L);
    assertThat(point.getSum()).isWithin(1e-6).of(0.20);
    Attributes attrs = point.getAttributes();
    assertThat(attrs.get(StorageClientMetrics.KEY_URL_TEMPLATE)).isEqualTo("/batch/storage/v1");
    assertThat(attrs.get(StorageClientMetrics.KEY_HTTP_REQUEST_METHOD)).isEqualTo("POST");
    assertThat(attrs.get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE)).isEqualTo(200L);
    assertThat(attrs.get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_OK);
    assertThat(ttfbPoints()).isEmpty();
  }

  @Test
  public void initialize_consecutive401WithReinstallingHandler_recordsAllAttempts()
      throws IOException {
    AtomicInteger attempt = new AtomicInteger(0);
    // Mimics HttpCredentialsAdapter.handleResponse re-running initialize(req) and overwriting
    // request's unsuccessfulResponseHandler with itself after refreshing credentials.
    HttpUnsuccessfulResponseHandler reinstallingHandler =
        new HttpUnsuccessfulResponseHandler() {
          @Override
          public boolean handleResponse(
              HttpRequest req, HttpResponse response, boolean supportsRetry) {
            if (response.getStatusCode() == 401) {
              clock.advanceNanos(150_000_000L);
              req.setUnsuccessfulResponseHandler(this);
              return true;
            }
            return false;
          }
        };
    HttpRequestInitializer refreshDelegate =
        request -> request.setUnsuccessfulResponseHandler(reinstallingHandler);
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(refreshDelegate, metrics, clock);

    HttpTransport transport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest() {
              @Override
              public LowLevelHttpResponse execute() {
                MockLowLevelHttpResponse response = new MockLowLevelHttpResponse();
                int idx = attempt.getAndIncrement();
                if (idx < 2) {
                  clock.advanceNanos(90_000_000L);
                  response.setStatusCode(401);
                } else {
                  clock.advanceNanos(180_000_000L);
                  response.setStatusCode(200);
                }
                return response;
              }
            };
          }
        };

    HttpRequest req =
        transport
            .createRequestFactory(interceptor)
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));
    req.execute();

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(2);

    HistogramPointData unauthorizedPoint = findPointByStatus(points, 401L);
    assertThat(unauthorizedPoint.getCount()).isEqualTo(2L);
    assertThat(unauthorizedPoint.getSum()).isWithin(1e-6).of(0.18);
    assertThat(unauthorizedPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo("UNAUTHENTICATED");

    HistogramPointData okPoint = findPointByStatus(points, 200L);
    assertThat(okPoint.getCount()).isEqualTo(1L);
    assertThat(okPoint.getSum()).isWithin(1e-6).of(0.18);
    assertThat(okPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(StorageErrorTypeMapper.STATUS_OK);
  }

  @Test
  public void initialize_responseInterceptorThrows_stillRecordsDuration() throws IOException {
    HttpRequestInitializer throwingDelegate =
        request ->
            request.setResponseInterceptor(
                resp -> {
                  throw new IOException("delegate response interceptor failed");
                });
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(throwingDelegate, metrics, clock);
    HttpTransport transport = createAdvancingTransport(200, 120_000_000L);
    HttpRequest req =
        transport
            .createRequestFactory(interceptor)
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));

    assertThrows(IOException.class, req::execute);

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(1);
    assertThat(points.get(0).getCount()).isEqualTo(1L);
    assertThat(points.get(0).getSum()).isWithin(1e-6).of(0.12);
    assertThat(
            points.get(0).getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(200L);
  }

  @Test
  public void initialize_unsuccessfulResponseHandlerThrows_stillRecordsDuration()
      throws IOException {
    HttpRequestInitializer throwingDelegate =
        request ->
            request.setUnsuccessfulResponseHandler(
                (req, response, supportsRetry) -> {
                  throw new IOException("refresh failed");
                });
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(throwingDelegate, metrics, clock);
    HttpTransport transport = createAdvancingTransport(401, 70_000_000L);
    HttpRequest req =
        transport
            .createRequestFactory(interceptor)
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));

    assertThrows(IOException.class, req::execute);

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(1);
    assertThat(points.get(0).getCount()).isEqualTo(1L);
    assertThat(points.get(0).getSum()).isWithin(1e-6).of(0.07);
    assertThat(
            points.get(0).getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(401L);
    assertThat(points.get(0).getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo("UNAUTHENTICATED");
  }

  @Test
  public void httpStorageRpc_unaryRequest_recordsHttpClientRequestDuration() throws Exception {
    MockHttpTransport transport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest() {
              @Override
              public LowLevelHttpResponse execute() {
                clock.advanceNanos(110_000_000L);
                MockLowLevelHttpResponse response = new MockLowLevelHttpResponse();
                response.setStatusCode(200);
                response.setContentType("application/json");
                response.setContent(
                    "{\"kind\":\"storage#object\",\"name\":\"my-obj\",\"bucket\":\"my-b\"}");
                return response;
              }
            };
          }
        };

    try (Storage storage =
        StorageOptions.http()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setTransportOptions(
                HttpTransportOptions.newBuilder().setHttpTransportFactory(() -> transport).build())
            .setClock(clock)
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider)
            .build()
            .getService()) {
      assertThat(storage.get(BlobId.of("my-b", "my-obj"))).isNotNull();
    }

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(1);
    HistogramPointData point = points.get(0);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isWithin(1e-6).of(0.11);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_HTTP_REQUEST_METHOD))
        .isEqualTo("GET");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_URL_TEMPLATE))
        .isEqualTo("/storage/v1/b/{bucket}/o/{object}");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(200L);
  }

  @Test
  public void httpStorageRpc_batchRequest_recordsBatchDuration() throws Exception {
    MockHttpTransport transport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest() {
              @Override
              public LowLevelHttpResponse execute() {
                clock.advanceNanos(130_000_000L);
                String body =
                    "--batch_boundary\r\n"
                        + "Content-Type: application/http\r\n"
                        + "Content-ID: <response-1>\r\n"
                        + "\r\n"
                        + "HTTP/1.1 204 No Content\r\n"
                        + "\r\n"
                        + "--batch_boundary\r\n"
                        + "Content-Type: application/http\r\n"
                        + "Content-ID: <response-2>\r\n"
                        + "\r\n"
                        + "HTTP/1.1 204 No Content\r\n"
                        + "\r\n"
                        + "--batch_boundary--\r\n";
                MockLowLevelHttpResponse response = new MockLowLevelHttpResponse();
                response.setStatusCode(200);
                response.setContentType("multipart/mixed; boundary=batch_boundary");
                response.setContent(body);
                return response;
              }
            };
          }
        };

    try (Storage storage =
        StorageOptions.http()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setTransportOptions(
                HttpTransportOptions.newBuilder().setHttpTransportFactory(() -> transport).build())
            .setClock(clock)
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider)
            .build()
            .getService()) {
      List<Boolean> deleted =
          storage.delete(BlobId.of("my-b", "obj-1"), BlobId.of("my-b", "obj-2"));
      assertThat(deleted).containsExactly(true, true);
    }

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(1);
    HistogramPointData point = points.get(0);
    assertThat(point.getCount()).isEqualTo(1L);
    assertThat(point.getSum()).isWithin(1e-6).of(0.13);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_HTTP_REQUEST_METHOD))
        .isEqualTo("POST");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_URL_TEMPLATE))
        .isEqualTo("/batch/storage/v1");
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(200L);
  }

  @Test
  public void httpStorageRpc_readAllBytes_recordsTtfb() throws Exception {
    MockHttpTransport transport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest() {
              @Override
              public LowLevelHttpResponse execute() {
                clock.advanceNanos(110_000_000L);
                MockLowLevelHttpResponse response = new MockLowLevelHttpResponse();
                response.setStatusCode(200);
                response.setContentType("application/octet-stream");
                response.setContent("hello");
                return response;
              }
            };
          }
        };

    try (Storage storage =
        StorageOptions.http()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setTransportOptions(
                HttpTransportOptions.newBuilder().setHttpTransportFactory(() -> transport).build())
            .setClock(clock)
            .setEnableOtelMetrics(true)
            .setMeterProvider(meterProvider)
            .build()
            .getService()) {
      assertThat(storage.readAllBytes(BlobId.of("my-b", "my-obj")))
          .isEqualTo("hello".getBytes(StandardCharsets.UTF_8));
    }

    List<HistogramPointData> ttfb = ttfbPoints();
    assertThat(ttfb).hasSize(1);
    HistogramPointData ttfbPoint = ttfb.get(0);
    assertThat(ttfbPoint.getCount()).isEqualTo(1L);
    assertThat(ttfbPoint.getSum()).isWithin(1e-6).of(0.11);
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo("ReadObject");
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_RPC_SYSTEM_NAME))
        .isEqualTo("http");
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_NETWORK_PATH))
        .isEqualTo(StorageClientMetrics.NETWORK_PATH_CLOUDPATH);
  }

  @Test
  public void decorateWithMetrics_whenMetricsDisabled_returnsSameInitializer() {
    HttpStorageOptions disabledOptions =
        StorageOptions.http()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setEnableOtelMetrics(false)
            .build();
    HttpRequestInitializer init = request -> {};
    assertThat(disabledOptions.decorateWithMetrics(init)).isSameInstanceAs(init);
  }

  @Test
  public void decorateWithMetrics_whenMetricsDisabledAndNull_returnsNull() {
    HttpStorageOptions disabledOptions =
        StorageOptions.http()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setEnableOtelMetrics(false)
            .build();
    assertThat(disabledOptions.decorateWithMetrics(null)).isNull();
  }

  private List<HistogramPointData> durationPoints() {
    return histogramPoints(StorageClientMetrics.METRIC_HTTP_CLIENT_REQUEST_DURATION);
  }

  private List<HistogramPointData> ttfbPoints() {
    return histogramPoints(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_TTFB);
  }

  private List<HistogramPointData> histogramPoints(String metricName) {
    return reader.collectAllMetrics().stream()
        .filter(m -> m.getName().equals(metricName))
        .findFirst()
        .map(m -> ImmutableList.copyOf(m.getHistogramData().getPoints()))
        .orElse(ImmutableList.of());
  }

  private static HistogramPointData findPointByStatus(
      List<HistogramPointData> points, long statusCode) {
    return points.stream()
        .filter(
            p ->
                Objects.equals(
                    p.getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE),
                    statusCode))
        .findFirst()
        .orElseThrow(() -> new AssertionError("No point for status " + statusCode));
  }

  private HttpTransport createAdvancingTransport(int statusCode, long advanceNanos) {
    return new MockHttpTransport() {
      @Override
      public LowLevelHttpRequest buildRequest(String method, String url) {
        return new MockLowLevelHttpRequest() {
          @Override
          public LowLevelHttpResponse execute() {
            clock.advanceNanos(advanceNanos);
            MockLowLevelHttpResponse response = new MockLowLevelHttpResponse();
            response.setStatusCode(statusCode);
            return response;
          }
        };
      }
    };
  }

  private static final class FakeClock implements ApiClock {
    private final AtomicLong nanos = new AtomicLong(1_000_000_000L);

    @Override
    public long nanoTime() {
      return nanos.get();
    }

    @Override
    public long millisTime() {
      return nanos.get() / 1_000_000L;
    }

    void advanceNanos(long amount) {
      nanos.addAndGet(amount);
    }
  }
}
