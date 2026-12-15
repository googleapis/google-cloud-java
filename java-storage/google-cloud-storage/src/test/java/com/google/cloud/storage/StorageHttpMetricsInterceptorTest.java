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
import com.google.cloud.NoCredentials;
import com.google.cloud.WriteChannel;
import com.google.cloud.http.HttpTransportOptions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.HistogramPointData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.io.IOException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public final class StorageHttpMetricsInterceptorTest {

  private InMemoryMetricReader reader;
  private SdkMeterProvider meterProvider;
  private TestApiClock clock;
  private HttpStorageOptions httpOptions;
  private StorageClientMetrics metrics;

  @Before
  public void setUp() {
    reader = InMemoryMetricReader.create();
    meterProvider = SdkMeterProvider.builder().registerMetricReader(reader).build();
    clock = TestApiClock.of(1_000_000_000L, ns -> ns);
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
      {"GET", "https://storage.googleapis.com//download/storage/v1/b/my-b/o/my-obj", null, true},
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
                clock.advance(50_000_000L);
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
    HistogramPointData point = points.get(0);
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
  public void initialize_statusCodes_recordsDurationAndAttributes() throws IOException {
    ImmutableMap<Integer, String> cases =
        ImmutableMap.of(
            200,
            StorageErrorTypeMapper.STATUS_OK,
            308,
            StorageErrorTypeMapper.STATUS_OK,
            503,
            StorageErrorTypeMapper.STATUS_UNAVAILABLE);
    int expectedCount = 0;
    for (Map.Entry<Integer, String> entry : cases.entrySet()) {
      int statusCode = entry.getKey();
      String expectedErrorType = entry.getValue();
      executeStatusRequest(statusCode);
      expectedCount++;
      List<HistogramPointData> points = durationPoints();
      assertWithMessage("status %s", statusCode).that(points).hasSize(expectedCount);
      HistogramPointData point = findPointByStatus(points, statusCode);
      assertWithMessage("status %s", statusCode).that(point.getCount()).isEqualTo(1L);
      assertWithMessage("status %s", statusCode).that(point.getSum()).isWithin(1e-6).of(0.25);
      assertWithMessage("status %s", statusCode)
          .that(point.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
          .isEqualTo(expectedErrorType);
    }
    assertThat(ttfbPoints()).isEmpty();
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
    assertPoint(points, 404L, 1L, 0.08, StorageErrorTypeMapper.STATUS_NOT_FOUND);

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
        createTransport(
            (method, url) -> {
              if (firstAttempt.compareAndSet(true, false)) {
                clock.advance(100_000_000L);
                throw new IOException("Connection reset by peer");
              }
              clock.advance(200_000_000L);
              return new MockLowLevelHttpResponse().setStatusCode(200);
            });

    HttpRequest req =
        transport
            .createRequestFactory(interceptor)
            .buildGetRequest(
                new GenericUrl(
                    "https://storage.googleapis.com/download/storage/v1/b/my-b/o/my-obj?alt=media"));
    req.execute();

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(2);
    assertPoint(points, 0L, 1L, 0.10, StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
    assertPoint(points, 200L, 1L, 0.20, StorageErrorTypeMapper.STATUS_OK);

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
                    clock.advance(200_000_000L);
                    return true;
                  }
                  return false;
                });
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(refreshDelegate, metrics, clock);

    HttpTransport transport =
        createTransport(
            (method, url) -> {
              if (firstAttempt.compareAndSet(true, false)) {
                clock.advance(90_000_000L);
                return new MockLowLevelHttpResponse().setStatusCode(401);
              }
              clock.advance(180_000_000L);
              return new MockLowLevelHttpResponse().setStatusCode(200);
            });

    HttpRequest req =
        transport
            .createRequestFactory(interceptor)
            .buildGetRequest(
                new GenericUrl(
                    "https://storage.googleapis.com/download/storage/v1/b/my-b/o/my-obj?alt=media"));
    req.execute();

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(2);
    assertPoint(points, 401L, 1L, 0.09, "UNAUTHENTICATED");
    assertPoint(points, 200L, 1L, 0.18, StorageErrorTypeMapper.STATUS_OK);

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
        createTransport(
            (method, url) -> {
              clock.advance(100_000_000L);
              String partStatusLine =
                  firstBatch.compareAndSet(true, false)
                      ? "HTTP/1.1 401 Unauthorized"
                      : "HTTP/1.1 200 OK";
              String body =
                  "--batch_boundary\r\n"
                      + "Content-Type: application/http\r\n\r\n"
                      + partStatusLine
                      + "\r\n\r\n--batch_boundary--\r\n";
              return new MockLowLevelHttpResponse()
                  .setStatusCode(200)
                  .setContentType("multipart/mixed; boundary=batch_boundary")
                  .setContent(body);
            });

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
    assertPoint(
        points, 200L, 2L, 0.20, StorageErrorTypeMapper.STATUS_OK, "POST", "/batch/storage/v1");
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
              clock.advance(150_000_000L);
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
        createTransport(
            (method, url) -> {
              if (attempt.getAndIncrement() < 2) {
                clock.advance(90_000_000L);
                return new MockLowLevelHttpResponse().setStatusCode(401);
              }
              clock.advance(180_000_000L);
              return new MockLowLevelHttpResponse().setStatusCode(200);
            });

    HttpRequest req =
        transport
            .createRequestFactory(interceptor)
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));
    req.execute();

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(2);
    assertPoint(points, 401L, 2L, 0.18, "UNAUTHENTICATED");
    assertPoint(points, 200L, 1L, 0.18, StorageErrorTypeMapper.STATUS_OK);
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
    assertPoint(points, 200L, 1L, 0.12, StorageErrorTypeMapper.STATUS_OK);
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
    assertPoint(points, 401L, 1L, 0.07, "UNAUTHENTICATED");
  }

  @Test
  public void initialize_401FailedRefresh_excludesRefreshLatencyFromDuration() throws IOException {
    HttpRequestInitializer failedRefreshDelegate =
        request ->
            request.setUnsuccessfulResponseHandler(
                (req, response, supportsRetry) -> {
                  clock.advance(200_000_000L);
                  return false;
                });
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(failedRefreshDelegate, metrics, clock);
    HttpTransport transport = createAdvancingTransport(401, 90_000_000L);
    HttpRequest req =
        transport
            .createRequestFactory(interceptor)
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));
    req.setThrowExceptionOnExecuteError(false);
    req.execute();

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(1);
    assertPoint(points, 401L, 1L, 0.09, "UNAUTHENTICATED");
  }

  @Test
  public void initialize_noDelegateHandlerRedirectThen200_recordsBothAttempts() throws IOException {
    AtomicBoolean firstAttempt = new AtomicBoolean(true);
    HttpRequestInitializer interceptor = httpOptions.decorateWithMetrics(null);
    HttpTransport transport =
        createTransport(
            (method, url) -> {
              if (firstAttempt.compareAndSet(true, false)) {
                clock.advance(80_000_000L);
                return new MockLowLevelHttpResponse()
                    .setStatusCode(302)
                    .addHeader(
                        "Location", "https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj");
              }
              clock.advance(160_000_000L);
              return new MockLowLevelHttpResponse().setStatusCode(200);
            });

    transport
        .createRequestFactory(interceptor)
        .buildGetRequest(
            new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj"))
        .execute();

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(2);
    assertPoint(points, 302L, 1L, 0.08, StorageErrorTypeMapper.STATUS_OK);
    assertPoint(points, 200L, 1L, 0.16, StorageErrorTypeMapper.STATUS_OK);
  }

  @Test
  public void initialize_outerUnsuccessfulResponseHandlerWrapsInterceptor_doesNotCycle()
      throws IOException {
    AtomicInteger attempt = new AtomicInteger(0);
    HttpRequestInitializer interceptor =
        httpOptions.decorateWithMetrics(
            request ->
                request.setUnsuccessfulResponseHandler(
                    (req, response, supportsRetry) -> response.getStatusCode() == 503));
    // Mimics google-api-client's MediaUploadErrorHandler, which wraps the request's existing
    // unsuccessful-response handler after initialize().
    HttpRequestInitializer outerWrappingInitializer =
        request -> {
          interceptor.initialize(request);
          HttpUnsuccessfulResponseHandler inner = request.getUnsuccessfulResponseHandler();
          request.setUnsuccessfulResponseHandler(inner::handleResponse);
        };

    HttpTransport transport =
        createTransport(
            (method, url) -> {
              if (attempt.getAndIncrement() < 2) {
                clock.advance(90_000_000L);
                return new MockLowLevelHttpResponse().setStatusCode(503);
              }
              clock.advance(180_000_000L);
              return new MockLowLevelHttpResponse().setStatusCode(200);
            });

    transport
        .createRequestFactory(outerWrappingInitializer)
        .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"))
        .execute();

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(2);
    assertPoint(points, 503L, 2L, 0.18, StorageErrorTypeMapper.STATUS_UNAVAILABLE);
    assertPoint(points, 200L, 1L, 0.18, StorageErrorTypeMapper.STATUS_OK);
  }

  @Test
  public void httpStorageRpc_signedUrlUpload_recordsHttpClientRequestDuration() throws Exception {
    HttpTransport transport =
        createTransport(
            (method, url) -> {
              if ("POST".equals(method)) {
                clock.advance(60_000_000L);
                return new MockLowLevelHttpResponse()
                    .setStatusCode(201)
                    .addHeader(
                        "Location", "https://my-bucket.storage.googleapis.com/my-obj?upload_id=u");
              }
              clock.advance(140_000_000L);
              return new MockLowLevelHttpResponse()
                  .setStatusCode(200)
                  .addHeader("Content-Type", "application/json; charset=UTF-8")
                  .setContent("{\"bucket\":\"my-bucket\",\"name\":\"my-obj\",\"size\":\"5\"}");
            });

    URL signedUrl =
        new URL(
            "https://my-bucket.storage.googleapis.com/my-obj?X-Goog-Algorithm=GOOG4-RSA-SHA256"
                + "&X-Goog-Credential=c&X-Goog-Date=20260101T000000Z&X-Goog-Expires=60"
                + "&X-Goog-SignedHeaders=host&X-Goog-Signature=sig");
    try (Storage storage = createHttpStorage(transport);
        WriteChannel writer = storage.writer(signedUrl)) {
      writer.write(ByteBuffer.wrap(new byte[5]));
    }

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(2);
    assertPoint(points, 201L, 1L, 0.06, StorageErrorTypeMapper.STATUS_OK, "POST", "/{object}");
    assertPoint(points, 200L, 1L, 0.14, StorageErrorTypeMapper.STATUS_OK, "PUT", "/{object}");
  }

  @Test
  public void httpStorageRpc_unaryRequest_recordsHttpClientRequestDuration() throws Exception {
    HttpTransport transport =
        createTransport(
            (method, url) -> {
              clock.advance(110_000_000L);
              return new MockLowLevelHttpResponse()
                  .setStatusCode(200)
                  .setContentType("application/json")
                  .setContent(
                      "{\"kind\":\"storage#object\",\"name\":\"my-obj\",\"bucket\":\"my-b\"}");
            });

    try (Storage storage = createHttpStorage(transport)) {
      assertThat(storage.get(BlobId.of("my-b", "my-obj"))).isNotNull();
    }

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(1);
    assertPoint(
        points,
        200L,
        1L,
        0.11,
        StorageErrorTypeMapper.STATUS_OK,
        "GET",
        "/storage/v1/b/{bucket}/o/{object}");
  }

  @Test
  public void httpStorageRpc_batchRequest_recordsBatchDuration() throws Exception {
    HttpTransport transport =
        createTransport(
            (method, url) -> {
              clock.advance(130_000_000L);
              String body =
                  "--batch_boundary\r\n"
                      + "Content-Type: application/http\r\nContent-ID: <response-1>\r\n\r\n"
                      + "HTTP/1.1 204 No Content\r\n\r\n"
                      + "--batch_boundary\r\n"
                      + "Content-Type: application/http\r\nContent-ID: <response-2>\r\n\r\n"
                      + "HTTP/1.1 204 No Content\r\n\r\n"
                      + "--batch_boundary--\r\n";
              return new MockLowLevelHttpResponse()
                  .setStatusCode(200)
                  .setContentType("multipart/mixed; boundary=batch_boundary")
                  .setContent(body);
            });

    try (Storage storage = createHttpStorage(transport)) {
      List<Boolean> deleted =
          storage.delete(BlobId.of("my-b", "obj-1"), BlobId.of("my-b", "obj-2"));
      assertThat(deleted).containsExactly(true, true);
    }

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(1);
    assertPoint(
        points, 200L, 1L, 0.13, StorageErrorTypeMapper.STATUS_OK, "POST", "/batch/storage/v1");
  }

  @Test
  public void httpStorageRpc_readAllBytes_recordsTtfb() throws Exception {
    HttpTransport transport =
        createTransport(
            (method, url) -> {
              clock.advance(110_000_000L);
              return new MockLowLevelHttpResponse()
                  .setStatusCode(200)
                  .setContentType("application/octet-stream")
                  .setContent("hello");
            });

    try (Storage storage = createHttpStorage(transport)) {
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
  public void decorateWithMetrics_whenMetricsDisabled_returnsInputUnchanged() {
    HttpStorageOptions disabledOptions =
        StorageOptions.http()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setEnableOtelMetrics(false)
            .build();
    HttpRequestInitializer init = request -> {};
    assertThat(disabledOptions.decorateWithMetrics(init)).isSameInstanceAs(init);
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

  private Storage createHttpStorage(HttpTransport transport) {
    return StorageOptions.http()
        .setProjectId("test-project")
        .setCredentials(NoCredentials.getInstance())
        .setTransportOptions(
            HttpTransportOptions.newBuilder().setHttpTransportFactory(() -> transport).build())
        .setClock(clock)
        .setEnableOtelMetrics(true)
        .setMeterProvider(meterProvider)
        .build()
        .getService();
  }

  private void executeStatusRequest(int statusCode) throws IOException {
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
  }

  private static HistogramPointData assertPoint(
      List<HistogramPointData> points,
      long statusCode,
      long expectedCount,
      double expectedSum,
      String expectedErrorType) {
    HistogramPointData point = findPointByStatus(points, statusCode);
    assertThat(point.getCount()).isEqualTo(expectedCount);
    assertThat(point.getSum()).isWithin(1e-6).of(expectedSum);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(expectedErrorType);
    return point;
  }

  private static void assertPoint(
      List<HistogramPointData> points,
      long statusCode,
      long expectedCount,
      double expectedSum,
      String expectedErrorType,
      String expectedMethod,
      String expectedUrlTemplate) {
    HistogramPointData point =
        assertPoint(points, statusCode, expectedCount, expectedSum, expectedErrorType);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_HTTP_REQUEST_METHOD))
        .isEqualTo(expectedMethod);
    assertThat(point.getAttributes().get(StorageClientMetrics.KEY_URL_TEMPLATE))
        .isEqualTo(expectedUrlTemplate);
  }

  private HttpTransport createAdvancingTransport(int statusCode, long advanceNanos) {
    return createTransport(
        (method, url) -> {
          clock.advance(advanceNanos);
          return new MockLowLevelHttpResponse().setStatusCode(statusCode);
        });
  }

  @FunctionalInterface
  private interface RequestResponder {
    LowLevelHttpResponse respond(String method, String url) throws IOException;
  }

  private HttpTransport createTransport(RequestResponder responder) {
    return new MockHttpTransport() {
      @Override
      public LowLevelHttpRequest buildRequest(String method, String url) {
        return new MockLowLevelHttpRequest() {
          @Override
          public LowLevelHttpResponse execute() throws IOException {
            return responder.respond(method, url);
          }
        };
      }
    };
  }
}
