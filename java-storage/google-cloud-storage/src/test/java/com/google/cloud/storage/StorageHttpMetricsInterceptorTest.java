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

import com.google.api.client.googleapis.MethodOverride;
import com.google.api.client.googleapis.batch.BatchCallback;
import com.google.api.client.googleapis.batch.BatchRequest;
import com.google.api.client.http.ByteArrayContent;
import com.google.api.client.http.EmptyContent;
import com.google.api.client.http.GZipEncoding;
import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpContent;
import com.google.api.client.http.HttpEncoding;
import com.google.api.client.http.HttpHeaders;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpRequestFactory;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.http.HttpResponse;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.HttpUnsuccessfulResponseHandler;
import com.google.api.client.http.InputStreamContent;
import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.client.util.StreamingContent;
import com.google.api.services.storage.model.StorageObject;
import com.google.cloud.NoCredentials;
import com.google.cloud.ReadChannel;
import com.google.cloud.ServiceOptions;
import com.google.cloud.WriteChannel;
import com.google.cloud.http.HttpTransportOptions;
import com.google.cloud.storage.multipartupload.model.UploadPartRequest;
import com.google.cloud.storage.spi.v1.StorageRpc;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.io.ByteStreams;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.metrics.DoubleHistogram;
import io.opentelemetry.api.metrics.DoubleHistogramBuilder;
import io.opentelemetry.api.metrics.Meter;
import io.opentelemetry.api.metrics.MeterBuilder;
import io.opentelemetry.api.metrics.MeterProvider;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.TraceFlags;
import io.opentelemetry.api.trace.TraceState;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import io.opentelemetry.sdk.metrics.SdkMeterProvider;
import io.opentelemetry.sdk.metrics.data.DoubleExemplarData;
import io.opentelemetry.sdk.metrics.data.HistogramPointData;
import io.opentelemetry.sdk.metrics.data.LongPointData;
import io.opentelemetry.sdk.metrics.data.MetricData;
import io.opentelemetry.sdk.testing.exporter.InMemoryMetricReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.zip.GZIPInputStream;
import javax.net.ssl.SSLException;
import org.jspecify.annotations.Nullable;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

public final class StorageHttpMetricsInterceptorTest {

  private static final String DOWNLOAD_URL =
      "https://storage.googleapis.com/download/storage/v1/b/my-b/o/my-obj";
  private static final String OBJECT_URL =
      "https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj";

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
    assertMediaDownloadRequest("GET", DOWNLOAD_URL, null, true);
    assertMediaDownloadRequest(
        "GET", "https://storage.googleapis.com//download/storage/v1/b/my-b/o/my-obj", null, true);
    assertMediaDownloadRequest("GET", OBJECT_URL + "?alt=media", null, true);
    assertMediaDownloadRequest("POST", DOWNLOAD_URL, "GET", true);
    assertMediaDownloadRequest(
        "POST", "https://storage.googleapis.com//download/storage/v1/b/my-b/o/my-obj", "GET", true);
    assertMediaDownloadRequest("POST", DOWNLOAD_URL, "PATCH", false);
    assertMediaDownloadRequest("GET", OBJECT_URL + "?alt=json", null, false);
    assertMediaDownloadRequest("GET", OBJECT_URL, null, false);
    assertMediaDownloadRequest("GET", "https://storage.googleapis.com", null, false);
    assertMediaDownloadRequest("POST", DOWNLOAD_URL, null, false);
    assertMediaDownloadRequest("PUT", DOWNLOAD_URL, "GET", false);
  }

  @Test
  public void isMediaUploadRequest_cases() throws IOException {
    HttpRequestFactory factory = new MockHttpTransport().createRequestFactory();
    assertMediaUpload(factory, "POST", "/upload/storage/v1/b/my-b/o?uploadType=multipart", true);
    assertMediaUpload(factory, "POST", "/upload/storage/v1/b/my-b/o?uploadType=resumable", true);
    assertMediaUpload(
        factory, "PUT", "/upload/storage/v1/b/my-b/o?uploadType=resumable&upload_id=u1", true);
    assertMediaUpload(factory, "POST", "/my-b/my-obj?uploadType=resumable", true);
    assertMediaUpload(factory, "POST", "//upload/storage/v1/b/my-b/o", true);
    assertMediaUpload(factory, "PUT", "/my-b/my-obj?upload_id=u1", true);
    assertMediaUpload(factory, "PUT", "/my-b/my-obj?partNumber=1&uploadId=u1", false);
    assertMediaUpload(factory, "POST", "/storage/v1/b/my-b/o", false);
    assertMediaUpload(factory, "GET", "/upload/storage/v1/b/my-b/o", false);
    assertMediaUpload(factory, "DELETE", "/storage/v1/b/my-b/o/my-obj", false);
  }

  @Test
  public void shouldTrackBodyWrite_cases() throws IOException {
    HttpRequestFactory factory = new MockHttpTransport().createRequestFactory();
    String uploadUrl = "https://storage.googleapis.com/upload/storage/v1/b/my-b/o";
    String objectUrl = "https://storage.googleapis.com/my-b/my-obj";
    HttpContent nonEmpty = new ByteArrayContent("text/plain", new byte[] {1, 2, 3});
    HttpContent zeroBytes = new ByteArrayContent("application/octet-stream", new byte[0]);
    HttpContent unknownLen = new InputStreamContent(null, new ByteArrayInputStream(new byte[4]));
    AtomicInteger lengthCalls = new AtomicInteger();
    HttpContent throwingLength =
        new HttpContent() {
          @Override
          public long getLength() throws IOException {
            lengthCalls.incrementAndGet();
            throw new IOException("length unavailable");
          }

          @Override
          public @Nullable String getType() {
            return "application/octet-stream";
          }

          @Override
          public boolean retrySupported() {
            return false;
          }

          @Override
          public void writeTo(OutputStream out) {}
        };

    assertTrackBodyWrite(factory, "POST", uploadUrl + "?uploadType=multipart", nonEmpty, true);
    assertTrackBodyWrite(factory, "POST", uploadUrl + "?uploadType=resumable", nonEmpty, false);
    assertTrackBodyWrite(factory, "PUT", objectUrl + "?upload_id=u1", zeroBytes, false);
    assertTrackBodyWrite(
        factory, "PUT", uploadUrl + "?uploadType=resumable&upload_id=u1", nonEmpty, true);
    assertTrackBodyWrite(factory, "PUT", objectUrl + "?upload_id=u1", new EmptyContent(), false);
    assertTrackBodyWrite(
        factory, "PUT", objectUrl + "?upload_id=u1", RewindableContent.empty(), false);
    assertTrackBodyWrite(factory, "PUT", objectUrl + "?upload_id=u1", unknownLen, true);
    assertTrackBodyWrite(factory, "PUT", objectUrl + "?upload_id=u1", throwingLength, true);
    assertTrackBodyWrite(factory, "PUT", objectUrl + "?upload_id=u1", null, false);
    assertTrackBodyWrite(factory, "PUT", objectUrl + "?partNumber=1&uploadId=u1", nonEmpty, true);
    assertTrackBodyWrite(factory, "PUT", objectUrl + "?uploadId=u1", nonEmpty, false);
    assertTrackBodyWrite(factory, "PUT", objectUrl + "?partNumber=1", nonEmpty, false);
    assertTrackBodyWrite(factory, "POST", objectUrl + "?uploadId=u1", nonEmpty, false);
    // Encoded bodies skip getLength(), matching HttpRequest.execute().
    int lengthCallsBeforeEncoded = lengthCalls.get();
    HttpRequest encoded =
        factory
            .buildPutRequest(new GenericUrl(objectUrl + "?upload_id=u1"), throwingLength)
            .setEncoding(new GZipEncoding());
    assertThat(StorageHttpMetricsInterceptor.shouldTrackBodyWrite(encoded)).isTrue();
    assertThat(lengthCalls.get()).isEqualTo(lengthCallsBeforeEncoded);
    assertTrackBodyWrite(
        factory,
        "POST",
        "https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj/compose",
        nonEmpty,
        false);
  }

  @Test
  public void resolveOperationName_cases() throws IOException {
    HttpRequestFactory factory = new MockHttpTransport().createRequestFactory();
    assertOp(factory, "GET", "/download/storage/v1/b/my-b/o/my-obj", "ReadObject");
    assertOp(factory, "GET", "/storage/v1/b/my-b/o/my-obj?alt=media", "ReadObject");
    assertOp(factory, "POST", "/upload/storage/v1/b/my-b/o?uploadType=multipart", "WriteObject");
    assertOp(
        factory,
        "PUT",
        "/upload/storage/v1/b/my-b/o?uploadType=resumable&upload_id=u1",
        "WriteObject");
    assertOp(
        factory, "PUT", "https://my-b.storage.googleapis.com/my-obj?upload_id=u1", "WriteObject");
    assertOp(factory, "POST", "/batch/storage/v1", "Batch");
    assertOp(factory, "POST", "/storage/v1/b", "CreateBucket");
    assertOp(factory, "GET", "/storage/v1/b", "ListBuckets");
    assertOp(factory, "GET", "/storage/v1/b/my-b", "GetBucket");
    assertOp(factory, "PATCH", "/storage/v1/b/my-b", "UpdateBucket");
    assertOp(factory, "DELETE", "/storage/v1/b/my-b", "DeleteBucket");
    assertOp(
        factory, "POST", "/storage/v1/b/my-b/lockRetentionPolicy", "LockBucketRetentionPolicy");
    assertOp(factory, "GET", "/storage/v1/b/my-b/iam", "GetIamPolicy");
    assertOp(factory, "PUT", "/storage/v1/b/my-b/iam", "SetIamPolicy");
    assertOp(factory, "GET", "/storage/v1/b/my-b/iam/testPermissions", "TestIamPermissions");
    assertOp(factory, "POST", "/storage/v1/b/my-b/acl", "CreateBucketACL");
    assertOp(factory, "GET", "/storage/v1/b/my-b/acl", "ListBucketACLs");
    assertOp(factory, "GET", "/storage/v1/b/my-b/acl/allUsers", "GetBucketACL");
    assertOp(factory, "PATCH", "/storage/v1/b/my-b/acl/allUsers", "UpdateBucketACL");
    assertOp(factory, "DELETE", "/storage/v1/b/my-b/acl/allUsers", "DeleteBucketACL");
    assertOp(factory, "POST", "/storage/v1/b/my-b/defaultObjectAcl", "CreateDefaultObjectACL");
    assertOp(factory, "GET", "/storage/v1/b/my-b/defaultObjectAcl", "ListDefaultObjectACLs");
    assertOp(factory, "GET", "/storage/v1/b/my-b/defaultObjectAcl/allUsers", "GetDefaultObjectACL");
    assertOp(
        factory, "PATCH", "/storage/v1/b/my-b/defaultObjectAcl/allUsers", "UpdateDefaultObjectACL");
    assertOp(
        factory,
        "DELETE",
        "/storage/v1/b/my-b/defaultObjectAcl/allUsers",
        "DeleteDefaultObjectACL");
    assertOp(factory, "POST", "/storage/v1/b/my-b/notificationConfigs", "CreateNotification");
    assertOp(factory, "GET", "/storage/v1/b/my-b/notificationConfigs", "ListNotifications");
    assertOp(factory, "GET", "/storage/v1/b/my-b/notificationConfigs/n1", "GetNotification");
    assertOp(factory, "DELETE", "/storage/v1/b/my-b/notificationConfigs/n1", "DeleteNotification");
    assertOp(factory, "POST", "/storage/v1/b/my-b/o", "WriteObject");
    assertOp(factory, "GET", "/storage/v1/b/my-b/o", "ListObjects");
    assertOp(factory, "GET", "/storage/v1/b/my-b/o/my-obj", "GetObject");
    assertOp(factory, "PATCH", "/storage/v1/b/my-b/o/my-obj", "UpdateObject");
    assertOp(factory, "DELETE", "/storage/v1/b/my-b/o/my-obj", "DeleteObject");
    assertOp(factory, "POST", "/storage/v1/b/my-b/o/my-obj/compose", "ComposeObject");
    assertOp(factory, "POST", "/storage/v1/b/my-b/o/my-obj/restore", "RestoreObject");
    assertOp(factory, "POST", "/storage/v1/b/b1/o/o1/rewriteTo/b/b2/o/o2", "RewriteObject");
    assertOp(factory, "POST", "/storage/v1/b/b1/o/o1/moveTo/o/o2", "MoveObject");
    assertOp(factory, "POST", "/storage/v1/b/my-b/o/my-obj/acl", "CreateObjectACL");
    assertOp(factory, "GET", "/storage/v1/b/my-b/o/my-obj/acl", "ListObjectACLs");
    assertOp(factory, "GET", "/storage/v1/b/my-b/o/my-obj/acl/allUsers", "GetObjectACL");
    assertOp(factory, "PATCH", "/storage/v1/b/my-b/o/my-obj/acl/allUsers", "UpdateObjectACL");
    assertOp(factory, "DELETE", "/storage/v1/b/my-b/o/my-obj/acl/allUsers", "DeleteObjectACL");
    assertOp(factory, "POST", "/storage/v1/projects/my-p/hmacKeys", "CreateHMACKey");
    assertOp(factory, "GET", "/storage/v1/projects/my-p/hmacKeys", "ListHMACKeys");
    assertOp(factory, "GET", "/storage/v1/projects/my-p/hmacKeys/k1", "GetHMACKey");
    assertOp(factory, "PUT", "/storage/v1/projects/my-p/hmacKeys/k1", "UpdateHMACKey");
    assertOp(factory, "DELETE", "/storage/v1/projects/my-p/hmacKeys/k1", "DeleteHMACKey");
    assertOp(factory, "GET", "/storage/v1/projects/my-p/serviceAccount", "GetServiceAccount");
    assertOp(factory, "POST", "/my-b/my-obj?uploadType=resumable", "WriteObject");
    assertOp(factory, "GET", "/my-b/my-obj?uploadId=u1", StorageErrorTypeMapper.STATUS_UNKNOWN);
    assertOp(factory, "GET", "/", StorageErrorTypeMapper.STATUS_UNKNOWN);

    // Verify X-HTTP-Method-Override (applied by MethodOverride on NetHttpTransport for PATCH and
    // >2048-char GET URLs) resolves to the logical HTTP method rather than wire POST.
    String[][] overrideCases = {
      {"PATCH", "/storage/v1/b/my-b", "UpdateBucket"},
      {"PATCH", "/storage/v1/b/my-b/o/my-obj", "UpdateObject"},
      {"GET", "/storage/v1/b/my-b/o", "ListObjects"},
      {"GET", "/download/storage/v1/b/my-b/o/my-obj", "ReadObject"},
    };
    for (String[] testCase : overrideCases) {
      GenericUrl genericUrl = new GenericUrl("https://storage.googleapis.com" + testCase[1]);
      HttpRequest request = factory.buildPostRequest(genericUrl, null);
      request.getHeaders().set(MethodOverride.HEADER, testCase[0]);
      String urlTemplate = StorageHttpMetricsInterceptor.extractUrlTemplate(genericUrl);
      assertWithMessage("override=%s %s", testCase[0], testCase[1])
          .that(StorageHttpMetricsInterceptor.resolveOperationName(request, urlTemplate, null))
          .isEqualTo(testCase[2]);
    }

    GenericUrl bucketUrl = new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b");
    HttpRequest bucketGet = factory.buildGetRequest(bucketUrl);
    String bucketTemplate = StorageHttpMetricsInterceptor.extractUrlTemplate(bucketUrl);
    assertThat(
            StorageHttpMetricsInterceptor.resolveOperationName(
                bucketGet, bucketTemplate, StorageMetricsContext.create("UpdateBucket")))
        .isEqualTo("UpdateBucket");
    assertThat(StorageHttpMetricsInterceptor.resolveOperationName(bucketGet, bucketTemplate, null))
        .isEqualTo("GetBucket");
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

    assertTtfb("GetObject", 1L, 0.25);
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
    assertTtfb("GetObject", 3L, 0.75);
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

    HistogramPointData ttfbPoint = assertTtfb("ReadObject", 1L, 0.25);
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
  public void initialize_altMediaAddedAfterBuildGetRequest_recordsTtfb() throws IOException {
    HttpRequestInitializer interceptor = httpOptions.decorateWithMetrics(null);

    HttpTransport transport = createAdvancingTransport(200, 120_000_000L);
    HttpRequest request =
        transport
            .createRequestFactory(interceptor)
            .buildGetRequest(
                new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj"));
    request.getUrl().put("alt", "media");
    request.execute();

    HistogramPointData ttfbPoint = assertTtfb("ReadObject", 1L, 0.12);
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_SERVER_ADDRESS))
        .isEqualTo("storage.googleapis.com");
    assertThat(retriesPoints()).isEmpty();
  }

  @Test
  public void initialize_postToDownloadUrl_recordsTtfbWithUnknownOperation() throws IOException {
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
    assertTtfb(StorageErrorTypeMapper.STATUS_UNKNOWN, 1L, 0.12);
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
    request.getHeaders().set(MethodOverride.HEADER, "GET");
    request.execute();

    HistogramPointData ttfbPoint = assertTtfb("ReadObject", 1L, 0.12);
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

    HistogramPointData ttfbPoint = assertTtfb("ReadObject", 1L, 0.08);
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_SERVER_ADDRESS))
        .isEqualTo("storage.googleapis.com");
    // Re-executing the same request verifies the unhandled 404 did not queue a pending retry.
    request.execute();
    assertThat(retriesPoints()).isEmpty();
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
              MockLowLevelHttpResponse response = new MockLowLevelHttpResponse().setStatusCode(200);
              response.addHeader(StorageHttpMetricsInterceptor.HEADER_GFE_SERVICE_TIME, "1.0");
              return response;
            });

    HttpRequest req =
        transport
            .createRequestFactory(interceptor)
            .buildGetRequest(
                new GenericUrl(
                    "https://storage.googleapis.com/download/storage/v1/b/my-b/o/my-obj?alt=media"));
    try (Scope ignore = metrics.createContext("ReadObject").getOtelContext().makeCurrent()) {
      req.execute();
    }

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(2);
    assertPoint(points, 0L, 1L, 0.10, StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
    assertPoint(points, 200L, 1L, 0.20, StorageErrorTypeMapper.STATUS_OK);

    assertTtfb("ReadObject", 1L, 0.20);
    assertInternallyRetriedAttempt(
        "ReadObject", StorageErrorTypeMapper.STATUS_CONNECTION_ERROR, 0L, 1L);
    assertThat(findMetric(reader, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED))
        .isNull();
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
    try (Scope ignore = metrics.createContext("ReadObject").getOtelContext().makeCurrent()) {
      req.execute();
    }

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(2);
    assertPoint(points, 401L, 1L, 0.09, "UNAUTHENTICATED");
    assertPoint(points, 200L, 1L, 0.18, StorageErrorTypeMapper.STATUS_OK);

    HistogramPointData ttfbPoint = assertTtfb("ReadObject", 2L, 0.27);
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_SERVER_ADDRESS))
        .isEqualTo("storage.googleapis.com");
    assertInternallyRetriedAttempt("ReadObject", "UNAUTHENTICATED", 401L, 1L);
  }

  @Test
  public void initialize_internalRetryWithoutMetricsContext_recordsRouteBasedRetryOnly()
      throws IOException {
    AtomicBoolean firstAttempt = new AtomicBoolean(true);
    HttpRequestInitializer refreshDelegate =
        request ->
            request.setUnsuccessfulResponseHandler(
                (req, response, supportsRetry) -> response.getStatusCode() == 401);
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(refreshDelegate, metrics, clock);
    HttpTransport transport =
        createTransport(
            (method, url) ->
                new MockLowLevelHttpResponse()
                    .setStatusCode(firstAttempt.compareAndSet(true, false) ? 401 : 200));

    HttpRequest req =
        transport
            .createRequestFactory(interceptor)
            .buildGetRequest(
                new GenericUrl(
                    "https://storage.googleapis.com/download/storage/v1/b/my-b/o/my-obj?alt=media"));
    req.execute();

    assertRetryRecorded("ReadObject", "UNAUTHENTICATED", 1L);
    assertThat(longSumPoints(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS)).isEmpty();
    assertThat(longSumPoints(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS)).isEmpty();
  }

  @Test
  public void initialize_handled3xxThenRetry_doesNotRecordRetry() throws IOException {
    AtomicBoolean firstAttempt = new AtomicBoolean(true);
    HttpRequestInitializer delegate =
        request -> request.setUnsuccessfulResponseHandler((req, response, supportsRetry) -> true);
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(delegate, metrics, clock);
    HttpTransport transport =
        createTransport(
            (method, url) ->
                new MockLowLevelHttpResponse()
                    .setStatusCode(firstAttempt.compareAndSet(true, false) ? 308 : 200));
    HttpRequest req =
        transport
            .createRequestFactory(interceptor)
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));
    try (Scope ignore = metrics.createContext("GetBucket").getOtelContext().makeCurrent()) {
      req.execute();
    }

    assertThat(durationPoints()).hasSize(2);
    assertThat(retriesPoints()).isEmpty();
    assertThat(longSumPoints(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS)).isEmpty();
    assertThat(longSumPoints(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS)).isEmpty();
  }

  @Test
  public void initialize_handled401RetriesExhausted_doesNotRecordRetry() throws IOException {
    HttpRequestInitializer delegate =
        request -> request.setUnsuccessfulResponseHandler((req, response, supportsRetry) -> true);
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(delegate, metrics, clock);

    // 401 where handler returns true (like HttpCredentialsAdapter) but retries are exhausted.
    HttpTransport unauthorizedTransport = createAdvancingTransport(401, 50_000_000L);
    HttpRequest req401 =
        unauthorizedTransport
            .createRequestFactory(interceptor)
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));
    req401.setNumberOfRetries(0);
    req401.setThrowExceptionOnExecuteError(false);
    req401.execute();
    // Re-executing the same request verifies supportsRetry == false did not queue a pending retry.
    req401.execute();

    assertThat(durationPoints()).hasSize(1);
    assertThat(durationPoints().get(0).getCount()).isEqualTo(2L);
    assertThat(retriesPoints()).isEmpty();
  }

  @Test
  public void initialize_handledIoExceptionRetriesExhausted_doesNotRecordRetry()
      throws IOException {
    assertIoExceptionNotRetried(
        request -> request.setIOExceptionHandler((req, supportsRetry) -> true), 0);
  }

  @Test
  public void initialize_unhandledIoException_doesNotRecordRetry() throws IOException {
    assertIoExceptionNotRetried(null, 1);
  }

  @Test
  public void initialize_requestActive_401RetryTracksInFlightAndBalances() throws IOException {
    List<Long> observedInFlight = new ArrayList<>();
    AtomicBoolean firstAttempt = new AtomicBoolean(true);
    HttpRequestInitializer interceptor =
        debugOptions()
            .decorateWithMetrics(
                req ->
                    req.setUnsuccessfulResponseHandler(
                        (r, resp, retry) -> resp.getStatusCode() == 401));
    createDebugTransport(
            (m, u) -> {
              observedInFlight.add(singleRequestActiveValue());
              return new MockLowLevelHttpResponse()
                  .setStatusCode(firstAttempt.compareAndSet(true, false) ? 401 : 200);
            })
        .createRequestFactory(interceptor)
        .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"))
        .execute();

    assertThat(observedInFlight).containsExactly(1L, 1L);
    assertSingleRequestActive(0L, "GetBucket");
  }

  @Test
  public void initialize_requestActive_ioExceptionRetryBalances() throws IOException {
    AtomicBoolean failIoOnce = new AtomicBoolean(true);
    HttpRequestInitializer interceptor =
        debugOptions()
            .decorateWithMetrics(req -> req.setIOExceptionHandler((r, supportsRetry) -> true));
    createDebugTransport(
            (m, u) -> {
              if (failIoOnce.compareAndSet(true, false)) {
                throw new IOException("connection reset");
              }
              return new MockLowLevelHttpResponse().setStatusCode(200);
            })
        .createRequestFactory(interceptor)
        .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"))
        .execute();

    assertSingleRequestActive(0L, "GetBucket");
  }

  @Test
  public void transport_requestActive_runtimeExceptionBalances() throws IOException {
    HttpRequest failingReq =
        createDebugTransport(
                (m, u) -> {
                  throw new IllegalStateException("unexpected runtime failure");
                })
            .createRequestFactory()
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));
    IllegalStateException failure = assertThrows(IllegalStateException.class, failingReq::execute);
    assertThat(failure).hasMessageThat().contains("unexpected runtime failure");
    assertSingleRequestActive(0L, "GetBucket");
  }

  @Test
  public void transport_requestActive_responseInterceptorThrowsReleasesBody() throws IOException {
    HttpRequest req =
        createDebugTransport(
                (m, u) -> new MockLowLevelHttpResponse().setStatusCode(200).setContent("body"))
            .createRequestFactory(throwingResponseInterceptor(debugOptions()))
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));
    IOException failure = assertThrows(IOException.class, req::execute);
    assertThat(failure).hasMessageThat().contains("interceptor failed");
    assertSingleRequestActive(0L, "GetBucket");
  }

  @Test
  public void initialize_responseInterceptorThrowsWithDebugOff_doesNotDisconnect()
      throws IOException {
    MockLowLevelHttpResponse raw = new MockLowLevelHttpResponse().setStatusCode(200);
    HttpRequest req =
        createTransport((m, u) -> raw)
            .createRequestFactory(throwingResponseInterceptor(httpOptions))
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));
    IOException failure = assertThrows(IOException.class, req::execute);
    assertThat(failure).hasMessageThat().contains("interceptor failed");
    assertThat(raw.isDisconnected()).isFalse();
  }

  @Test
  public void transport_responseInterceptorThrowsOnErrorStatus_doesNotDisconnect()
      throws IOException {
    MockLowLevelHttpResponse raw =
        new MockLowLevelHttpResponse().setStatusCode(404).setContent("not found");
    HttpRequest req =
        createDebugTransport((m, u) -> raw)
            .createRequestFactory(throwingResponseInterceptor(debugOptions()))
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));
    req.setThrowExceptionOnExecuteError(false);
    IOException failure = assertThrows(IOException.class, req::execute);
    assertThat(failure).hasMessageThat().contains("interceptor failed");
    assertThat(raw.isDisconnected()).isFalse();
    assertSingleRequestActive(0L, "GetBucket");
  }

  @Test
  public void transport_requestActive_recordResponseThrows_disconnectsAndReleases()
      throws IOException {
    MockLowLevelHttpResponse raw =
        new MockLowLevelHttpResponse().setStatusCode(200).setContent("body");
    RuntimeException meterFailure = new RuntimeException("meter failure");
    HttpStorageOptions options = debugOptionsWithThrowingDuration(meterFailure);
    HttpRequest req =
        options
            .decorateTransportWithMetrics(createTransport((m, u) -> raw))
            .createRequestFactory(options.decorateWithMetrics(null))
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));

    RuntimeException thrown = assertThrows(RuntimeException.class, req::execute);

    assertThat(thrown).isSameInstanceAs(meterFailure);
    assertThat(thrown.getSuppressed()).isEmpty();
    assertThat(raw.isDisconnected()).isTrue();
    assertSingleRequestActive(0L, "GetBucket");
  }

  @Test
  public void
      transport_requestActive_responseInterceptorAndRecordResponseThrow_preservesPrimaryAndDisconnects()
          throws IOException {
    MockLowLevelHttpResponse raw =
        new MockLowLevelHttpResponse().setStatusCode(200).setContent("body");
    RuntimeException meterFailure = new RuntimeException("meter failure");
    HttpStorageOptions options = debugOptionsWithThrowingDuration(meterFailure);
    HttpRequest req =
        options
            .decorateTransportWithMetrics(createTransport((m, u) -> raw))
            .createRequestFactory(throwingResponseInterceptor(options))
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));

    IOException thrown = assertThrows(IOException.class, req::execute);

    assertThat(thrown).hasMessageThat().isEqualTo("interceptor failed");
    assertThat(thrown.getSuppressed()).asList().containsExactly(meterFailure);
    assertThat(raw.isDisconnected()).isTrue();
    assertSingleRequestActive(0L, "GetBucket");
  }

  @Test
  public void transport_requestActive_prefersMetricsContextOperation() throws IOException {
    try (Scope ignore = metrics.createContext("CustomOp").getOtelContext().makeCurrent()) {
      executeDebugRequest("GET", new MockLowLevelHttpResponse().setStatusCode(200));
    }
    assertSingleRequestActive(0L, "CustomOp");
  }

  @Test
  public void transport_requestActive_usesFirstMethodOverrideHeader() throws IOException {
    HttpRequest req =
        createDebugTransport((m, u) -> new MockLowLevelHttpResponse().setStatusCode(200))
            .createRequestFactory()
            .buildPostRequest(
                new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"), null);
    req.getHeaders().set(MethodOverride.HEADER, ImmutableList.of("PATCH", "DELETE"));
    req.execute();
    assertSingleRequestActive(0L, "UpdateBucket");
  }

  @Test
  public void transport_requestActive_ignoresMethodOverrideOnNonPost() throws IOException {
    HttpRequest req =
        createDebugTransport((m, u) -> new MockLowLevelHttpResponse().setStatusCode(200))
            .createRequestFactory()
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));
    req.getHeaders().set(MethodOverride.HEADER, "PATCH");
    req.execute();
    assertSingleRequestActive(0L, "GetBucket");
  }

  @Test
  public void transport_requestActive_readErrorReleases() throws IOException {
    InputStream content = executeDebugFailingMediaGet();
    assertFailureReleases(content::read, "reset");
  }

  @Test
  public void transport_requestActive_readArrayErrorReleases() throws IOException {
    InputStream content = executeDebugFailingMediaGet();
    assertFailureReleases(() -> content.read(new byte[4]), "reset");
  }

  @Test
  public void transport_requestActive_skipErrorReleases() throws IOException {
    InputStream content = executeDebugFailingMediaGet();
    assertFailureReleases(() -> content.skip(1), "reset");
  }

  @Test
  public void transport_requestActive_closeErrorReleases() throws IOException {
    InputStream content = executeDebugFailingMediaGet();
    assertFailureReleases(content::close, "reset");
  }

  @Test
  public void transport_requestActive_disconnectWhileActiveReleases() throws IOException {
    MockLowLevelHttpResponse raw = new MockLowLevelHttpResponse().setContent("body");
    LowLevelHttpResponse response = executeDebugLowLevelMediaGet(raw);
    assertSingleRequestActive(1L, "ReadObject");
    response.disconnect();
    assertThat(raw.isDisconnected()).isTrue();
    assertSingleRequestActive(0L, "ReadObject");
  }

  @Test
  public void transport_requestActive_disconnectErrorReleases() throws IOException {
    MockLowLevelHttpResponse raw =
        new MockLowLevelHttpResponse() {
          @Override
          public void disconnect() throws IOException {
            throw new IOException("disconnect failed");
          }
        }.setContent("body");
    LowLevelHttpResponse response = executeDebugLowLevelMediaGet(raw);
    assertFailureReleases(response::disconnect, "disconnect failed");
  }

  @Test
  public void transport_requestActive_forwardsUploadRequestToDelegate() throws IOException {
    RecordingLowLevelHttpRequest delegate = new RecordingLowLevelHttpRequest();
    HttpTransport transport =
        debugOptions()
            .decorateTransportWithMetrics(
                new MockHttpTransport.Builder().setLowLevelHttpRequest(delegate).build());
    LowLevelHttpRequest request =
        StorageHttpMetricsInterceptor.invokeBuildRequest(
            transport,
            "POST",
            "https://storage.googleapis.com/upload/storage/v1/b/my-b/o?uploadType=media&name=o");
    request.setContentType("text/plain");
    request.setContentEncoding("identity");
    request.setContentLength(5);
    request.setStreamingContent(
        new ByteArrayContent(null, "hello".getBytes(StandardCharsets.UTF_8)));
    request.addHeader("x-goog-custom", "custom-value");
    request.setTimeout(1_000, 2_000);
    request.setWriteTimeout(3_000);

    request.execute();

    assertThat(delegate.getContentType()).isEqualTo("text/plain");
    assertThat(delegate.getContentEncoding()).isEqualTo("identity");
    assertThat(delegate.getContentLength()).isEqualTo(5L);
    assertThat(delegate.getContentAsString()).isEqualTo("hello");
    assertThat(delegate.getFirstHeaderValue("x-goog-custom")).isEqualTo("custom-value");
    assertThat(delegate.connectTimeout).isEqualTo(1_000);
    assertThat(delegate.readTimeout).isEqualTo(2_000);
    assertThat(delegate.writeTimeout).isEqualTo(3_000);
    assertSingleRequestActive(0L, "WriteObject");
  }

  @Test
  public void endToEnd_uploadPartReleasesUnreadResponseBody() throws IOException {
    MultipartUploadHttpRequestManager manager =
        MultipartUploadHttpRequestManager.createFrom(
            httpOptionsWithTransport(
                createTransport(
                    (m, u) ->
                        new MockLowLevelHttpResponse()
                            .setStatusCode(200)
                            .addHeader("ETag", "\"etag\"")
                            .setContent("unread")),
                /* debug= */ true));
    UploadPartRequest request =
        UploadPartRequest.builder()
            .bucket("my-b")
            .key("my-obj")
            .uploadId("upload-id")
            .partNumber(1)
            .build();

    manager.sendUploadPartRequest(
        request, RewindableContent.of(ByteBuffer.wrap("hello".getBytes(StandardCharsets.UTF_8))));

    assertThat(singleRequestActiveValue()).isEqualTo(0L);
  }

  @Test
  public void endToEnd_openSignedUrlUnexpectedSuccess_releasesRequestActive() {
    assertUnexpectedSuccessReleases(
        200, rpc -> rpc.open("https://storage.googleapis.com/my-b/my-obj?X-Goog-Signature=sig"));
  }

  @Test
  public void endToEnd_openResumableUnexpectedSuccess_releasesRequestActive() {
    StorageObject object = new StorageObject().setBucket("my-b").setName("my-obj");
    assertUnexpectedSuccessReleases(201, rpc -> rpc.open(object, ImmutableMap.of()));
  }

  @Test
  public void endToEnd_queryCompletedResumableUploadUnexpectedSuccess_releasesRequestActive() {
    assertUnexpectedSuccessReleases(
        201,
        rpc ->
            rpc.queryCompletedResumableUpload(
                "https://storage.googleapis.com/upload/storage/v1/b/my-b/o?uploadType=resumable"
                    + "&upload_id=upload-id",
                5));
  }

  @Test
  public void transport_requestActive_errorStatusReleasesAtHeaders() throws IOException {
    HttpRequest req =
        createDebugTransport(
                (m, u) -> new MockLowLevelHttpResponse().setStatusCode(404).setContent("not found"))
            .createRequestFactory()
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));
    req.setThrowExceptionOnExecuteError(false);
    HttpResponse response = req.execute();
    assertSingleRequestActive(0L, "GetBucket");
    response.disconnect();
    assertSingleRequestActive(0L, "GetBucket");
  }

  @Test
  public void transport_requestActive_bodylessSuccessReleasesAtHeaders() throws IOException {
    // Content-Length: 0 with a non-null stream (as NetHttpResponse returns it), 204, and HEAD each
    // release at headers; 204 and HEAD carry content so only their own check prevents wrapping.
    executeDebugRequest("GET", new MockLowLevelHttpResponse().setStatusCode(200).setContent(""));
    executeDebugRequest("GET", new MockLowLevelHttpResponse().setStatusCode(204).setContent("x"));
    executeDebugRequest("HEAD", new MockLowLevelHttpResponse().setStatusCode(200).setContent("x"));

    List<LongPointData> points = requestActivePoints();
    assertThat(points).hasSize(2);
    for (LongPointData point : points) {
      assertThat(point.getValue()).isEqualTo(0L);
    }
  }

  @Test
  public void transport_requestActive_responseFailureDisconnectsAndReleases() throws IOException {
    MockLowLevelHttpResponse broken =
        new MockLowLevelHttpResponse() {
          @Override
          public InputStream getContent() throws IOException {
            throw new IOException("broken body");
          }
        };
    HttpRequest req =
        createDebugTransport((m, u) -> broken.setStatusCode(200))
            .createRequestFactory()
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));
    IOException failure = assertThrows(IOException.class, req::execute);
    assertThat(failure).hasMessageThat().isEqualTo("broken body");
    assertThat(broken.isDisconnected()).isTrue();
    assertSingleRequestActive(0L, "GetBucket");
  }

  @Test
  public void transport_requestActive_staysOneDuringBodyReadAndReturnsZeroOnClose()
      throws IOException {
    // Larger than BufferedInputStream's 8 KiB buffer so the body stays partially unread.
    HttpResponse response = executeDebugMediaGet(Strings.repeat("x", 16 * 1024));
    assertSingleRequestActive(1L, "ReadObject");

    InputStream content = response.getContent();
    assertThat(content.read(new byte[5])).isEqualTo(5);
    assertSingleRequestActive(1L, "ReadObject");

    content.close();
    assertSingleRequestActive(0L, "ReadObject");
  }

  @Test
  public void transport_requestActive_returnsZeroOnEofAndCloseIsSingleShot() throws IOException {
    HttpResponse response = executeDebugMediaGet("eof-payload");
    assertSingleRequestActive(1L, "ReadObject");
    InputStream content = response.getContent();
    assertThat(new String(ByteStreams.toByteArray(content), StandardCharsets.UTF_8))
        .isEqualTo("eof-payload");
    assertSingleRequestActive(0L, "ReadObject");
    content.close();
    response.disconnect();
    assertSingleRequestActive(0L, "ReadObject");
  }

  @Test
  public void endToEnd_mediaDownloadChannel_requestActiveStaysOneDuringRead() throws Exception {
    HttpTransport transport =
        createTransport(
            (m, u) ->
                new MockLowLevelHttpResponse()
                    .setStatusCode(200)
                    .setContent(Strings.repeat("x", 16 * 1024)));
    try (Storage storage = createHttpStorage(transport, /* debug= */ true);
        ReadChannel reader = storage.reader("my-b", "my-obj")) {
      assertThat(reader.read(ByteBuffer.allocate(7))).isEqualTo(7);
      assertSingleRequestActive(1L, "ReadObject");
    }
    assertSingleRequestActive(0L, "ReadObject");
  }

  @Test
  public void endToEnd_storageBatch_requestActiveDoesNotLeakPartPoints() throws Exception {
    String body =
        "--batch_boundary\r\nContent-Type: application/http\r\n\r\n"
            + "HTTP/1.1 200 OK\r\nContent-Type: application/json\r\n\r\n"
            + "{\"bucket\":\"my-b\",\"name\":\"obj-1\"}\r\n"
            + "--batch_boundary\r\nContent-Type: application/http\r\n\r\n"
            + "HTTP/1.1 204 No Content\r\n\r\n--batch_boundary--\r\n";
    HttpTransport batchTransport =
        createTransport(
            (m, u) ->
                new MockLowLevelHttpResponse()
                    .setStatusCode(200)
                    .setContentType("multipart/mixed; boundary=batch_boundary")
                    .setContent(body));
    try (Storage storage = createHttpStorage(batchTransport, /* debug= */ true)) {
      StorageBatch batch = storage.batch();
      StorageBatchResult<Blob> getResult = batch.get(BlobId.of("my-b", "obj-1"));
      StorageBatchResult<Boolean> deleteResult = batch.delete(BlobId.of("my-b", "obj-2"));
      batch.submit();

      assertThat(getResult.get().getName()).isEqualTo("obj-1");
      assertThat(deleteResult.get()).isTrue();
    }

    assertSingleRequestActive(0L, "Batch");
  }

  @Test
  public void initialize_serverUnreached_cases() throws IOException {
    assertServerUnreached(
        "reached via upload id",
        200,
        StorageHttpMetricsInterceptor.HEADER_UPLOADER_UPLOAD_ID,
        "u-123",
        null);
    assertServerUnreached(
        "reached via gfe service time",
        503,
        StorageHttpMetricsInterceptor.HEADER_GFE_SERVICE_TIME,
        "12.5",
        null);
    assertServerUnreached(
        "502 without markers", 502, null, null, StorageErrorTypeMapper.STATUS_UNAVAILABLE);
    assertServerUnreached(
        "200 OK without markers", 200, null, null, StorageErrorTypeMapper.STATUS_OK);
    assertServerUnreached(
        "504 proxy timeout without markers",
        504,
        null,
        null,
        StorageErrorTypeMapper.STATUS_DEADLINE_EXCEEDED);
    assertServerUnreached(
        "502 with empty upload id header",
        502,
        StorageHttpMetricsInterceptor.HEADER_UPLOADER_UPLOAD_ID,
        "",
        StorageErrorTypeMapper.STATUS_UNAVAILABLE);
  }

  @Test
  public void initialize_ioExceptionWithoutRetrier_doesNotRecordServerUnreached()
      throws IOException {
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(null, metrics, clock);
    for (IOException ioe :
        ImmutableList.of(
            new IOException("connection refused"), new SocketTimeoutException("read timed out"))) {
      HttpTransport transport =
          createTransport(
              (method, url) -> {
                throw ioe;
              });
      HttpRequest req =
          transport
              .createRequestFactory(interceptor)
              .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));
      assertThrows(IOException.class, req::execute);
    }
    assertPoint(durationPoints(), 0L, 2L, 0.0, StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
    assertThat(findMetric(reader, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED))
        .isNull();
  }

  @Test
  public void endToEnd_httpPreServerIoExceptions_recordsSpecificServerUnreachedErrorTypes()
      throws Exception {
    assertEndToEndPreServerUnreached(
        "dns failure",
        new UnknownHostException("storage.googleapis.com"),
        StorageErrorTypeMapper.STATUS_DNS_FAILURE,
        StorageErrorTypeMapper.STATUS_DNS_FAILURE);
    assertEndToEndPreServerUnreached(
        "tls failure",
        new SSLException("handshake failed"),
        StorageErrorTypeMapper.STATUS_TLS_FAILURE,
        StorageErrorTypeMapper.STATUS_TLS_FAILURE);
    assertEndToEndPreServerUnreached(
        "connection error",
        new ConnectException("connection refused"),
        StorageErrorTypeMapper.STATUS_CONNECTION_ERROR,
        StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
    assertEndToEndPreServerUnreached(
        "socket connect timeout",
        new SocketTimeoutException("connect timed out"),
        StorageErrorTypeMapper.STATUS_CONNECTION_ERROR,
        StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
  }

  @Test
  public void endToEnd_httpSocketTimeoutException_doesNotRecordServerUnreached() throws Exception {
    assertEndToEndPreServerUnreached(
        "socket read timeout",
        new SocketTimeoutException("Read timed out"),
        StorageErrorTypeMapper.STATUS_TIMEOUT,
        null);
  }

  @Test
  public void
      endToEnd_httpResponseWithMarkerFollowedByBodyIoException_doesNotRecordServerUnreached()
          throws Exception {
    HttpTransport transport =
        createTransport(
            (method, url) -> {
              MockLowLevelHttpResponse resp = new MockLowLevelHttpResponse().setStatusCode(200);
              resp.addHeader(StorageHttpMetricsInterceptor.HEADER_GFE_SERVICE_TIME, "5.0");
              resp.setContent(
                  new InputStream() {
                    @Override
                    public int read() throws IOException {
                      throw new IOException("Premature EOF");
                    }
                  });
              return resp;
            });

    try (Storage storage =
        httpOptions.toBuilder()
            .setTransportOptions(
                HttpTransportOptions.newBuilder().setHttpTransportFactory(() -> transport).build())
            .setRetrySettings(ServiceOptions.getNoRetrySettings())
            .build()
            .getService()) {
      assertThrows(StorageException.class, () -> storage.readAllBytes(BlobId.of("my-b", "my-obj")));
    }

    assertErrorRecorded(
        "body IOException after marker", reader, StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
    assertThat(findMetric(reader, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED))
        .isNull();
  }

  @Test
  public void endToEnd_debugMetrics_200AndGetContentThrows_serverUnreachedDependsOnMarkers()
      throws Exception {
    assertDebugGetContentFailure(
        "upload id marker",
        StorageHttpMetricsInterceptor.HEADER_UPLOADER_UPLOAD_ID,
        "u-123",
        false);
    assertDebugGetContentFailure(
        "lowercase gfe service time marker", "x-goog-gfe-service-time", "5.0", false);
    assertDebugGetContentFailure("no marker", null, null, true);
    assertDebugGetContentFailure(
        "empty upload id marker",
        StorageHttpMetricsInterceptor.HEADER_UPLOADER_UPLOAD_ID,
        "",
        true);
  }

  private void assertDebugGetContentFailure(
      String label,
      @Nullable String headerName,
      @Nullable String headerValue,
      boolean expectUnreached)
      throws Exception {
    InMemoryMetricReader caseReader = InMemoryMetricReader.create();
    try (SdkMeterProvider caseProvider =
        SdkMeterProvider.builder().registerMetricReader(caseReader).build()) {
      HttpTransport transport =
          createTransport(
              (method, url) -> {
                MockLowLevelHttpResponse resp =
                    new MockLowLevelHttpResponse() {
                      @Override
                      public InputStream getContent() throws IOException {
                        throw new IOException("broken body");
                      }
                    }.setStatusCode(200);
                if (headerName != null) {
                  resp.addHeader(headerName, headerValue);
                }
                return resp;
              });

      try (Storage storage =
          debugOptions().toBuilder()
              .setMeterProvider(caseProvider)
              .setTransportOptions(
                  HttpTransportOptions.newBuilder()
                      .setHttpTransportFactory(() -> transport)
                      .build())
              .setRetrySettings(ServiceOptions.getNoRetrySettings())
              .build()
              .getService()) {
        assertThrows(
            StorageException.class, () -> storage.readAllBytes(BlobId.of("my-b", "my-obj")));
      }

      assertErrorRecorded(label, caseReader, StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
      assertSingleRequestActive(caseReader, 0L, "ReadObject");
      if (expectUnreached) {
        assertServerUnreachedRecorded(
            label, caseReader, "ReadObject", StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
      } else {
        assertWithMessage(label)
            .that(
                findMetric(
                    caseReader, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED))
            .isNull();
      }
    }
  }

  @Test
  public void initialize_resetsHttpResponseReceivedBeforeDelegateInitialize() throws IOException {
    AtomicBoolean failDelegateInitialize = new AtomicBoolean(false);
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(
            request -> {
              if (failDelegateInitialize.get()) {
                throw new ConnectException("credential refresh failed");
              }
            },
            metrics,
            clock);
    HttpTransport transport =
        createTransport(
            (method, url) -> {
              MockLowLevelHttpResponse resp = new MockLowLevelHttpResponse().setStatusCode(200);
              resp.addHeader(StorageHttpMetricsInterceptor.HEADER_GFE_SERVICE_TIME, "1.0");
              return resp;
            });

    StorageMetricsContext ctx = metrics.createMultiStepContext("WriteObject");
    try (Scope ignore = ctx.getOtelContext().makeCurrent()) {
      transport
          .createRequestFactory(interceptor)
          .buildPutRequest(
              new GenericUrl("https://storage.googleapis.com/upload/storage/v1/b/my-b/o"), null)
          .execute();

      failDelegateInitialize.set(true);
      IOException failure =
          assertThrows(
              IOException.class,
              () ->
                  transport
                      .createRequestFactory(interceptor)
                      .buildPutRequest(
                          new GenericUrl(
                              "https://storage.googleapis.com/upload/storage/v1/b/my-b/o"),
                          null));
      ctx.recordAttemptFailure(StorageException.translate(failure));
    }

    assertServerUnreachedRecorded(
        "reset before delegate initialize",
        reader,
        "WriteObject",
        StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
  }

  @Test
  public void
      initialize_internalRetryAfterResponseThenPreConnectIoException_recordsServerUnreached()
          throws IOException {
    AtomicInteger attempt = new AtomicInteger(0);
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(
            request ->
                request.setUnsuccessfulResponseHandler(
                    (req, response, supportsRetry) -> response.getStatusCode() == 401),
            metrics,
            clock);
    HttpTransport transport =
        createTransport(
            (method, url) -> {
              if (attempt.incrementAndGet() == 1) {
                MockLowLevelHttpResponse resp = new MockLowLevelHttpResponse().setStatusCode(401);
                resp.addHeader(StorageHttpMetricsInterceptor.HEADER_GFE_SERVICE_TIME, "1.0");
                return resp;
              }
              throw new ConnectException("connection refused");
            });

    // Single HttpRequest.execute() calls initialize() once; only the execute interceptor resets
    // httpResponseReceived before the internal retry.
    StorageMetricsContext ctx = metrics.createContext("GetBucket");
    try (Scope ignore = ctx.getOtelContext().makeCurrent()) {
      HttpRequest req =
          transport
              .createRequestFactory(interceptor)
              .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));
      ConnectException failure = assertThrows(ConnectException.class, req::execute);
      ctx.recordAttemptFailure(StorageException.translate(failure));
    }

    assertThat(attempt.get()).isEqualTo(2);
    assertServerUnreachedRecorded(
        "internal retry then pre-connect IOException",
        reader,
        "GetBucket",
        StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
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
    assertTtfb("Batch", 2L, 0.20);
    assertThat(retriesPoints()).isEmpty();
  }

  @Test
  public void endToEnd_storageImplUnaryAndResumableWrite_recordsHttpTtfb() throws Exception {
    byte[] directPayload = "hello".getBytes(StandardCharsets.UTF_8);
    byte[] resumablePayload = new byte[300 * 1024];
    String uploadId =
        "https://storage.googleapis.com/upload/storage/v1/b/my-b/o?uploadType=resumable&upload_id=session-1";
    String traceId = "0123456789abcdef0123456789abcdef";
    String spanId = "0123456789abcdef";
    Context tracedContext =
        Context.root()
            .with(
                Span.wrap(
                    SpanContext.create(
                        traceId, spanId, TraceFlags.getSampled(), TraceState.getDefault())));

    HttpTransport transport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest(url) {
              @Override
              public LowLevelHttpResponse execute() throws IOException {
                if (getStreamingContent() != null) {
                  // Advance clock during body write to verify upload TTFB excludes body-write time.
                  AtomicBoolean bodyWriteClockAdvanced = new AtomicBoolean(false);
                  getStreamingContent()
                      .writeTo(
                          new OutputStream() {
                            @Override
                            public void write(int b) {
                              advanceOnce();
                            }

                            @Override
                            public void write(byte[] b, int off, int len) {
                              advanceOnce();
                            }

                            private void advanceOnce() {
                              if (bodyWriteClockAdvanced.compareAndSet(false, true)) {
                                clock.advance(TestApiClock.addExact(50_000_000L));
                              }
                            }
                          });
                }
                clock.advance(TestApiClock.addExact(100_000_000L));
                MockLowLevelHttpResponse resp = new MockLowLevelHttpResponse();
                if ("GET".equals(method) && url.contains("/storage/v1/b/my-b")) {
                  resp.setStatusCode(200);
                  resp.setContentType("application/json; charset=UTF-8");
                  resp.setContent("{\"name\":\"my-b\"}");
                } else if ("POST".equals(method) && url.contains("uploadType=multipart")) {
                  resp.setStatusCode(200);
                  resp.setContentType("application/json; charset=UTF-8");
                  resp.setContent(
                      "{\"bucket\":\"my-b\",\"name\":\"direct.txt\",\"size\":\""
                          + directPayload.length
                          + "\"}");
                } else if ("POST".equals(method) && url.contains("uploadType=resumable")) {
                  resp.setStatusCode(200);
                  resp.addHeader("Location", uploadId);
                } else if ("PUT".equals(method) && url.contains("upload_id=session-1")) {
                  String contentRange = getFirstHeaderValue("Content-Range");
                  if (contentRange != null && contentRange.endsWith("/*")) {
                    resp.setStatusCode(308);
                    resp.addHeader("Range", "bytes=0-262143");
                  } else {
                    resp.setStatusCode(200);
                    resp.setContentType("application/json; charset=UTF-8");
                    resp.addHeader("Content-Type", "application/json; charset=UTF-8");
                    resp.setContent(
                        "{\"bucket\":\"my-b\",\"name\":\"resumable.txt\",\"size\":\""
                            + resumablePayload.length
                            + "\"}");
                  }
                } else {
                  throw new AssertionError("Unexpected request: " + method + " " + url);
                }
                return resp;
              }
            };
          }
        };

    try (Storage storage =
        httpOptions.toBuilder()
            .setTransportOptions(
                HttpTransportOptions.newBuilder().setHttpTransportFactory(() -> transport).build())
            .setRetrySettings(ServiceOptions.getNoRetrySettings())
            .build()
            .getService()) {
      // 1. Unmodified BucketInfo.update executes GET /storage/v1/b/my-b with "UpdateBucket" context
      // and propagates the active trace exemplar through Retrying's OTel Context scope.
      try (Scope ignore = tracedContext.makeCurrent()) {
        Bucket updated = storage.update(BucketInfo.of("my-b"));
        assertThat(updated.getName()).isEqualTo("my-b");
      }

      // 2. Direct upload executes multipart POST.
      Blob created =
          storage.create(BlobInfo.newBuilder("my-b", "direct.txt").build(), directPayload);
      assertThat(created.getName()).isEqualTo("direct.txt");

      // 3. Resumable upload executes open POST + 256 KiB chunk PUT (308) + final PUT (200).
      try (WriteChannel writer =
          storage.writer(BlobInfo.newBuilder("my-b", "resumable.txt").build())) {
        writer.setChunkSize(256 * 1024);
        writer.write(ByteBuffer.wrap(resumablePayload));
      }

      List<HistogramPointData> ttfb = ttfbPoints();
      assertThat(ttfb).hasSize(2);

      HistogramPointData updateBucketTtfb = findTtfbPointByOperation(ttfb, "UpdateBucket");
      assertThat(updateBucketTtfb.getCount()).isEqualTo(1L);
      assertThat(updateBucketTtfb.getSum()).isWithin(1e-6).of(0.10);
      assertThat(updateBucketTtfb.getExemplars()).isNotEmpty();
      DoubleExemplarData exemplar = (DoubleExemplarData) updateBucketTtfb.getExemplars().get(0);
      assertThat(exemplar.getSpanContext().getTraceId()).isEqualTo(traceId);
      assertThat(exemplar.getSpanContext().getSpanId()).isEqualTo(spanId);

      HistogramPointData writeObjectTtfb = findTtfbPointByOperation(ttfb, "WriteObject");
      assertThat(writeObjectTtfb.getCount()).isEqualTo(4L);
      assertThat(writeObjectTtfb.getSum()).isWithin(1e-6).of(0.45);

      // http.client.request.duration includes the 0.05s body write per upload request.
      List<HistogramPointData> durations = durationPoints();
      assertPoint(durations, 308L, 1L, 0.15, StorageErrorTypeMapper.STATUS_OK);
      double totalDuration = durations.stream().mapToDouble(HistogramPointData::getSum).sum();
      assertThat(totalDuration).isWithin(1e-6).of(0.70);
    }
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
    try (Scope ignore = metrics.createContext("GetBucket").getOtelContext().makeCurrent()) {
      req.execute();
    }

    List<HistogramPointData> points = durationPoints();
    assertThat(points).hasSize(2);
    assertPoint(points, 401L, 2L, 0.18, "UNAUTHENTICATED");
    assertPoint(points, 200L, 1L, 0.18, StorageErrorTypeMapper.STATUS_OK);
    assertInternallyRetriedAttempt("GetBucket", "UNAUTHENTICATED", 401L, 2L);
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

    HistogramPointData ttfbPoint = assertTtfb("ReadObject", 1L, 0.11);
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
    HttpTransport transport = new MockHttpTransport();
    assertThat(disabledOptions.decorateWithMetrics(init)).isSameInstanceAs(init);
    assertThat(disabledOptions.decorateWithMetrics(null)).isNull();
    assertThat(disabledOptions.decorateTransportWithMetrics(transport)).isSameInstanceAs(transport);
    assertThat(httpOptions.decorateTransportWithMetrics(transport)).isSameInstanceAs(transport);
  }

  @Test
  public void initialize_mediaUpload_ttfbExcludesBodyWriteDuration() throws IOException {
    HttpRequestInitializer interceptor = httpOptions.decorateWithMetrics(null);
    byte[] payload = "upload-body".getBytes(StandardCharsets.UTF_8);

    // 0.30s client body write.
    HttpContent content = advancingContent(payload, () -> clock.advance(300_000_000L));
    HttpTransport transport = createAdvancingTransport(200, 120_000_000L);

    HttpRequest request =
        transport
            .createRequestFactory(interceptor)
            .buildPostRequest(
                new GenericUrl(
                    "https://storage.googleapis.com/upload/storage/v1/b/my-b/o?uploadType=media"),
                content);
    request.execute();

    // Verify BodyWriteTrackingContent wrapped the content and delegates metadata methods.
    assertThat(request.getContent()).isNotSameInstanceAs(content);
    assertThat(request.getContent().getLength()).isEqualTo(payload.length);
    assertThat(request.getContent().getType()).isEqualTo("application/octet-stream");
    assertThat(request.getContent().retrySupported()).isTrue();

    // http.client.request.duration includes body write + server wait (0.30 + 0.12 = 0.42s).
    List<HistogramPointData> durations = durationPoints();
    assertThat(durations).hasSize(1);
    assertPoint(durations, 200L, 1L, 0.42, StorageErrorTypeMapper.STATUS_OK);

    // gcp.storage.client.ttfb excludes body write (0.12s).
    assertTtfb("WriteObject", 1L, 0.12);
  }

  @Test
  public void initialize_mediaUploadRetry_resetsTtfbStartNanosAndAvoidsDoubleWrapping()
      throws IOException {
    AtomicReference<HttpContent> attempt1Content = new AtomicReference<>();
    HttpRequestInitializer retryDelegate =
        request ->
            request.setIOExceptionHandler(
                (req, supportsRetry) -> {
                  attempt1Content.set(req.getContent());
                  return true;
                });
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(retryDelegate, metrics, clock);

    AtomicInteger writeCount = new AtomicInteger(0);
    AtomicBoolean firstAttempt = new AtomicBoolean(true);
    byte[] payload = "retry-body".getBytes(StandardCharsets.UTF_8);

    HttpContent content =
        advancingContent(
            payload,
            () -> clock.advance(writeCount.incrementAndGet() == 1 ? 200_000_000L : 100_000_000L));

    HttpTransport transport =
        createDrainingTransport(
            (method, url) -> {
              if (firstAttempt.compareAndSet(true, false)) {
                clock.advance(50_000_000L); // total attempt 1 = 0.25s.
                throw new IOException("Connection reset");
              }
              clock.advance(80_000_000L); // attempt 2 server wait = 0.08s, total = 0.18s.
              return new MockLowLevelHttpResponse().setStatusCode(200);
            });

    HttpRequest request =
        transport
            .createRequestFactory(interceptor)
            .buildPutRequest(
                new GenericUrl(
                    "https://storage.googleapis.com/upload/storage/v1/b/my-b/o?uploadType=resumable&upload_id=u1"),
                content);
    request.execute();

    // Must not double-wrap on retry: same wrapper instance across attempts and written once each.
    assertThat(attempt1Content.get()).isNotNull();
    assertThat(attempt1Content.get()).isNotSameInstanceAs(content);
    assertThat(request.getContent()).isSameInstanceAs(attempt1Content.get());
    assertThat(writeCount.get()).isEqualTo(2);

    List<HistogramPointData> durations = durationPoints();
    assertThat(durations).hasSize(2);
    assertPoint(durations, 0L, 1L, 0.25, StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
    assertPoint(durations, 200L, 1L, 0.18, StorageErrorTypeMapper.STATUS_OK);

    assertTtfb("WriteObject", 1L, 0.08);
  }

  @Test
  public void initialize_mediaUploadRetryWithoutSecondBodyWrite_skipsTtfb() throws IOException {
    HttpRequestInitializer retryDelegate =
        request -> request.setIOExceptionHandler((req, supportsRetry) -> true);
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(retryDelegate, metrics, clock);

    AtomicBoolean firstAttempt = new AtomicBoolean(true);
    byte[] payload = "body".getBytes(StandardCharsets.UTF_8);

    HttpContent content = advancingContent(payload, () -> clock.advance(200_000_000L));

    HttpTransport transport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest() {
              @Override
              public LowLevelHttpResponse execute() throws IOException {
                if (firstAttempt.compareAndSet(true, false)) {
                  if (getStreamingContent() != null) {
                    getStreamingContent().writeTo(ByteStreams.nullOutputStream());
                  }
                  clock.advance(50_000_000L);
                  throw new IOException("Connection reset");
                }
                // Simulate retry response without writing body: bodyWritePending remains true,
                // so TTFB is skipped while duration still records both attempts.
                clock.advance(90_000_000L);
                return new MockLowLevelHttpResponse().setStatusCode(200);
              }
            };
          }
        };

    HttpRequest request =
        transport
            .createRequestFactory(interceptor)
            .buildPostRequest(
                new GenericUrl(
                    "https://storage.googleapis.com/upload/storage/v1/b/my-b/o?uploadType=media"),
                content);
    request.execute();

    List<HistogramPointData> durations = durationPoints();
    assertThat(durations).hasSize(2);
    assertPoint(durations, 0L, 1L, 0.25, StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
    assertPoint(durations, 200L, 1L, 0.09, StorageErrorTypeMapper.STATUS_OK);
    assertThat(ttfbPoints()).isEmpty();
  }

  @Test
  public void initialize_mediaUploadEarlyServerErrorDuringBodyWrite_skipsTtfb() throws IOException {
    HttpRequestInitializer interceptor = httpOptions.decorateWithMetrics(null);
    HttpContent failingContent =
        advancingContent(
            new byte[16],
            () -> {
              clock.advance(200_000_000L);
              throw new IOException("Broken pipe");
            });

    StorageMetricsContext ctx = metrics.createContext("WriteObject");
    try (Scope ignore = ctx.getOtelContext().makeCurrent()) {
      HttpRequest request =
          createEarlyResponseTransport(412, 50_000_000L)
              .createRequestFactory(interceptor)
              .buildPostRequest(
                  new GenericUrl(
                      "https://storage.googleapis.com/upload/storage/v1/b/my-b/o?uploadType=media"),
                  failingContent);
      request.setThrowExceptionOnExecuteError(false);
      request.execute();
      // The response was received, so the body-write IOException is not counted as unreached.
      ctx.recordAttemptFailure(new IOException("Broken pipe"));
    }

    List<HistogramPointData> durations = durationPoints();
    assertThat(durations).hasSize(1);
    assertPoint(durations, 412L, 1L, 0.25, "FAILED_PRECONDITION");
    assertThat(ttfbPoints()).isEmpty();
    assertServerUnreachedRecorded(
        "skipTtfb without server markers", reader, "WriteObject", "FAILED_PRECONDITION");
  }

  @Test
  public void initialize_mediaUploadEncodingFailsAfterContentWrite_skipsTtfb() throws IOException {
    HttpRequestInitializer interceptor = httpOptions.decorateWithMetrics(null);
    HttpContent content = advancingContent(new byte[16], () -> clock.advance(200_000_000L));
    HttpRequest request =
        createEarlyResponseTransport(412, 50_000_000L)
            .createRequestFactory(interceptor)
            .buildPostRequest(
                new GenericUrl(
                    "https://storage.googleapis.com/upload/storage/v1/b/my-b/o?uploadType=media"),
                content);
    request.setEncoding(
        new HttpEncoding() {
          @Override
          public String getName() {
            return "gzip";
          }

          @Override
          public void encode(StreamingContent c, OutputStream out) throws IOException {
            c.writeTo(out);
            throw new IOException("Broken pipe while flushing trailer");
          }
        });
    request.setThrowExceptionOnExecuteError(false);
    request.execute();

    List<HistogramPointData> durations = durationPoints();
    assertThat(durations).hasSize(1);
    assertPoint(durations, 412L, 1L, 0.25, "FAILED_PRECONDITION");
    assertThat(ttfbPoints()).isEmpty();
  }

  @Test
  public void initialize_nonUploadPostWithBody_doesNotWrapContentAndIncludesBodyWriteInTtfb()
      throws IOException {
    HttpRequestInitializer interceptor = httpOptions.decorateWithMetrics(null);
    byte[] payload = "{\"sourceObjects\":[]}".getBytes(StandardCharsets.UTF_8);
    HttpContent content = advancingContent(payload, () -> clock.advance(200_000_000L));
    HttpTransport transport = createAdvancingTransport(200, 120_000_000L);

    HttpRequest request =
        transport
            .createRequestFactory(interceptor)
            .buildPostRequest(
                new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj/compose"),
                content);
    request.execute();

    assertThat(request.getContent()).isSameInstanceAs(content);
    List<HistogramPointData> durations = durationPoints();
    assertThat(durations).hasSize(1);
    assertPoint(durations, 200L, 1L, 0.32, StorageErrorTypeMapper.STATUS_OK);
    assertTtfb("ComposeObject", 1L, 0.32);
  }

  @Test
  public void initialize_reusedRequest_unwrapsStaleBodyWriteWrappers() throws IOException {
    HttpRequestInitializer interceptor = httpOptions.decorateWithMetrics(null);
    // 0.20s body write and 0.10s server wait per execute.
    HttpContent content = advancingContent(new byte[16], () -> clock.advance(200_000_000L));
    HttpEncoding encoding = new GZipEncoding();
    HttpRequest request =
        createAdvancingTransport(200, 100_000_000L)
            .createRequestFactory(interceptor)
            .buildPutRequest(
                new GenericUrl("https://storage.googleapis.com/my-b/my-obj?upload_id=u1"), content);
    request.execute();
    assertThat(request.getContent()).isNotSameInstanceAs(content);

    // With an encoding set, only the encoding is tracked.
    request.setEncoding(encoding).execute();
    assertThat(request.getContent()).isSameInstanceAs(content);
    assertThat(request.getEncoding()).isNotSameInstanceAs(encoding);

    request
        .setRequestMethod("POST")
        .setUrl(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b/o/my-obj/compose"))
        .execute();
    assertThat(request.getEncoding()).isSameInstanceAs(encoding);

    List<HistogramPointData> ttfb = ttfbPoints();
    // Both upload attempts exclude the 0.20s body write.
    assertThat(findTtfbPointByOperation(ttfb, "WriteObject").getSum()).isWithin(1e-6).of(0.20);
    // No stale wrapper resets the TTFB start, so it includes the body write.
    assertThat(findTtfbPointByOperation(ttfb, "ComposeObject").getSum()).isWithin(1e-6).of(0.30);
  }

  @Test
  public void initialize_mediaUpload401RefreshRetry_excludesBodyWriteAndRefreshLatency()
      throws IOException {
    HttpRequestInitializer refreshDelegate =
        request ->
            request.setUnsuccessfulResponseHandler(
                (req, response, supportsRetry) -> {
                  if (response.getStatusCode() == 401) {
                    clock.advance(200_000_000L);
                    return true;
                  }
                  return false;
                });
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(refreshDelegate, metrics, clock);

    AtomicInteger writeCount = new AtomicInteger(0);
    AtomicBoolean firstAttempt = new AtomicBoolean(true);
    byte[] payload = "upload-401".getBytes(StandardCharsets.UTF_8);
    HttpContent content =
        advancingContent(
            payload,
            () -> clock.advance(writeCount.incrementAndGet() == 1 ? 200_000_000L : 100_000_000L));

    HttpTransport transport =
        createDrainingTransport(
            (method, url) -> {
              if (firstAttempt.compareAndSet(true, false)) {
                clock.advance(90_000_000L);
                return new MockLowLevelHttpResponse().setStatusCode(401);
              }
              clock.advance(180_000_000L);
              return new MockLowLevelHttpResponse().setStatusCode(200);
            });

    HttpRequest request =
        transport
            .createRequestFactory(interceptor)
            .buildPostRequest(
                new GenericUrl(
                    "https://storage.googleapis.com/upload/storage/v1/b/my-b/o?uploadType=media"),
                content);
    request.execute();

    assertThat(writeCount.get()).isEqualTo(2);
    List<HistogramPointData> durations = durationPoints();
    assertThat(durations).hasSize(2);
    assertPoint(durations, 401L, 1L, 0.29, "UNAUTHENTICATED");
    assertPoint(durations, 200L, 1L, 0.28, StorageErrorTypeMapper.STATUS_OK);
    assertTtfb("WriteObject", 2L, 0.27);
  }

  @Test
  public void initialize_mediaUploadWithGZipEncodingRetry_includesFlushAndAvoidsDoubleWrapping()
      throws IOException {
    AtomicReference<HttpContent> attempt1Content = new AtomicReference<>();
    AtomicReference<HttpEncoding> attempt1Encoding = new AtomicReference<>();
    HttpRequestInitializer retryDelegate =
        request ->
            request.setIOExceptionHandler(
                (req, supportsRetry) -> {
                  attempt1Content.set(req.getContent());
                  attempt1Encoding.set(req.getEncoding());
                  return true;
                });
    StorageHttpMetricsInterceptor interceptor =
        new StorageHttpMetricsInterceptor(retryDelegate, metrics, clock);

    AtomicInteger writeCount = new AtomicInteger(0);
    AtomicBoolean contentWriteFinished = new AtomicBoolean(false);
    AtomicBoolean firstAttempt = new AtomicBoolean(true);
    byte[] payload = "compressed-upload-body".getBytes(StandardCharsets.UTF_8);
    ByteArrayOutputStream capturedEncodedBytes = new ByteArrayOutputStream();

    HttpContent content =
        advancingContent(
            payload,
            () -> {
              clock.advance(writeCount.incrementAndGet() == 1 ? 200_000_000L : 100_000_000L);
              contentWriteFinished.set(true);
            });
    HttpEncoding gzipEncoding = new GZipEncoding();

    HttpTransport transport =
        new MockHttpTransport() {
          @Override
          public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest() {
              @Override
              public LowLevelHttpResponse execute() throws IOException {
                contentWriteFinished.set(false);
                capturedEncodedBytes.reset();
                if (getStreamingContent() != null) {
                  // Advance clock when GZipEncoding flushes the trailer after content.writeTo.
                  AtomicBoolean flushClockAdvanced = new AtomicBoolean(false);
                  OutputStream flushAdvancingOut =
                      new FilterOutputStream(capturedEncodedBytes) {
                        @Override
                        public void write(int b) throws IOException {
                          super.write(b);
                          advanceOnPostContentFlush();
                        }

                        @Override
                        public void write(byte[] b, int off, int len) throws IOException {
                          out.write(b, off, len);
                          advanceOnPostContentFlush();
                        }

                        private void advanceOnPostContentFlush() {
                          if (contentWriteFinished.get()
                              && flushClockAdvanced.compareAndSet(false, true)) {
                            clock.advance(TestApiClock.addExact(30_000_000L));
                          }
                        }
                      };
                  getStreamingContent().writeTo(flushAdvancingOut);
                }
                if (firstAttempt.compareAndSet(true, false)) {
                  clock.advance(50_000_000L);
                  throw new IOException("Connection reset");
                }
                clock.advance(80_000_000L);
                MockLowLevelHttpResponse response = new MockLowLevelHttpResponse();
                response.setStatusCode(200);
                return response;
              }
            };
          }
        };

    HttpRequest request =
        transport
            .createRequestFactory(interceptor)
            .buildPostRequest(
                new GenericUrl(
                    "https://storage.googleapis.com/upload/storage/v1/b/my-b/o?uploadType=media"),
                content);
    request.setEncoding(gzipEncoding);
    request.execute();

    // Only the encoding is wrapped, and it is not double-wrapped on retry.
    assertThat(attempt1Content.get()).isSameInstanceAs(content);
    assertThat(request.getContent()).isSameInstanceAs(content);
    assertThat(attempt1Encoding.get()).isNotNull();
    assertThat(attempt1Encoding.get()).isNotSameInstanceAs(gzipEncoding);
    assertThat(request.getEncoding()).isSameInstanceAs(attempt1Encoding.get());
    assertThat(request.getEncoding().getName()).isEqualTo("gzip");
    assertThat(writeCount.get()).isEqualTo(2);

    // Verify compressed bytes round-trip cleanly.
    byte[] decoded;
    try (GZIPInputStream gzipIn =
        new GZIPInputStream(new ByteArrayInputStream(capturedEncodedBytes.toByteArray()))) {
      decoded = ByteStreams.toByteArray(gzipIn);
    }
    assertThat(decoded).isEqualTo(payload);

    // Attempt 1: 0.20s write + 0.03s gzip flush + 0.05s server wait = 0.28s.
    // Attempt 2: 0.10s write + 0.03s gzip flush + 0.08s server wait = 0.21s.
    List<HistogramPointData> durations = durationPoints();
    assertThat(durations).hasSize(2);
    assertPoint(durations, 0L, 1L, 0.28, StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
    assertPoint(durations, 200L, 1L, 0.21, StorageErrorTypeMapper.STATUS_OK);

    // TTFB excludes both content write and GZipEncoding trailer flush (0.08s).
    assertTtfb("WriteObject", 1L, 0.08);
  }

  @Test
  public void initialize_mediaUploadWithNegativeAndZeroNanoTime_recordsExpectedTtfb()
      throws IOException {
    TestApiClock negativeClock = TestApiClock.of(-1_000_000_000L, ns -> ns);
    HttpRequestInitializer interceptor =
        new StorageHttpMetricsInterceptor(null, metrics, negativeClock);
    byte[] payload = "neg-nano".getBytes(StandardCharsets.UTF_8);

    // Content write advances clock to exactly 0L.
    HttpContent content = advancingContent(payload, () -> negativeClock.advance(1_000_000_000L));
    HttpTransport transport = createAdvancingTransport(200, 120_000_000L, negativeClock);

    HttpRequest request =
        transport
            .createRequestFactory(interceptor)
            .buildPostRequest(
                new GenericUrl(
                    "https://storage.googleapis.com/upload/storage/v1/b/my-b/o?uploadType=media"),
                content);
    request.execute();

    // Duration is from -1_000_000_000L to +120_000_000L = 1.12s.
    List<HistogramPointData> durations = durationPoints();
    assertThat(durations).hasSize(1);
    assertPoint(durations, 200L, 1L, 1.12, StorageErrorTypeMapper.STATUS_OK);

    // TTFB is from 0L (body write completion) to +120_000_000L = 0.12s.
    assertTtfb("WriteObject", 1L, 0.12);
  }

  @Test
  public void initialize_contextWrap_propagatesOperationNameToTtfb() throws Exception {
    HttpRequestInitializer interceptor = httpOptions.decorateWithMetrics(null);
    HttpTransport transport = createAdvancingTransport(200, 120_000_000L);
    StorageMetricsContext ctx = StorageMetricsContext.create("UpdateBucket");

    HttpRequest request =
        transport
            .createRequestFactory(interceptor)
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));
    ctx.getOtelContext()
        .wrap(
            () -> {
              request.execute();
              return null;
            })
        .call();

    assertTtfb("UpdateBucket", 1L, 0.12);
  }

  @FunctionalInterface
  private interface ThrowingRunnable {
    void run() throws IOException;
  }

  private HttpContent advancingContent(byte[] payload, ThrowingRunnable onWrite) {
    return new HttpContent() {
      @Override
      public long getLength() {
        return payload.length;
      }

      @Override
      public String getType() {
        return "application/octet-stream";
      }

      @Override
      public boolean retrySupported() {
        return true;
      }

      @Override
      public void writeTo(OutputStream out) throws IOException {
        onWrite.run();
        out.write(payload);
      }
    };
  }

  private static void assertMediaDownloadRequest(
      String method, String url, @Nullable String methodOverride, boolean expected)
      throws IOException {
    HttpRequest request =
        new MockHttpTransport()
            .createRequestFactory()
            .buildRequest(method, new GenericUrl(url), null);
    if (methodOverride != null) {
      request.getHeaders().set(MethodOverride.HEADER, methodOverride);
    }
    assertWithMessage("%s %s (override=%s)", method, url, methodOverride)
        .that(StorageHttpMetricsInterceptor.isMediaDownloadRequest(request))
        .isEqualTo(expected);
  }

  private HistogramPointData assertTtfb(String operation, long expectedCount, double expectedSum) {
    List<HistogramPointData> ttfb = ttfbPoints();
    assertThat(ttfb).hasSize(1);
    HistogramPointData ttfbPoint = ttfb.get(0);
    assertThat(ttfbPoint.getCount()).isEqualTo(expectedCount);
    assertThat(ttfbPoint.getSum()).isWithin(1e-6).of(expectedSum);
    assertThat(ttfbPoint.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo(operation);
    return ttfbPoint;
  }

  private List<HistogramPointData> durationPoints() {
    return histogramPoints(StorageClientMetrics.METRIC_HTTP_CLIENT_REQUEST_DURATION);
  }

  private List<HistogramPointData> ttfbPoints() {
    return histogramPoints(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_TTFB);
  }

  private void assertIoExceptionNotRetried(
      @Nullable HttpRequestInitializer delegate, int numberOfRetries) throws IOException {
    HttpTransport ioTransport =
        createTransport(
            (method, url) -> {
              clock.advance(50_000_000L);
              throw new IOException("connection reset");
            });
    HttpRequest req =
        ioTransport
            .createRequestFactory(new StorageHttpMetricsInterceptor(delegate, metrics, clock))
            .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));
    req.setNumberOfRetries(numberOfRetries);
    assertThrows(IOException.class, req::execute);
    // Re-executing the same request verifies the failed attempt did not queue a pending retry.
    assertThrows(IOException.class, req::execute);

    assertThat(durationPoints()).hasSize(1);
    assertThat(durationPoints().get(0).getCount()).isEqualTo(2L);
    assertThat(retriesPoints()).isEmpty();
  }

  private List<LongPointData> retriesPoints() {
    return longSumPoints(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_RETRIES);
  }

  private HttpStorageOptions debugOptions() {
    return httpOptions.toBuilder().setEnableOtelDebugMetrics(true).build();
  }

  private HttpStorageOptions debugOptionsWithThrowingDuration(RuntimeException meterFailure) {
    DoubleHistogram throwingHistogram = Mockito.mock(DoubleHistogram.class);
    Mockito.doThrow(meterFailure)
        .when(throwingHistogram)
        .record(Mockito.anyDouble(), Mockito.any(), Mockito.any(Context.class));
    DoubleHistogramBuilder histBuilder =
        Mockito.mock(DoubleHistogramBuilder.class, Mockito.RETURNS_SELF);
    Mockito.when(histBuilder.build()).thenReturn(throwingHistogram);
    Meter realMeter = meterProvider.get("test");
    Meter mockMeter = Mockito.mock(Meter.class, Mockito.RETURNS_DEEP_STUBS);
    Mockito.when(
            mockMeter.histogramBuilder(StorageClientMetrics.METRIC_HTTP_CLIENT_REQUEST_DURATION))
        .thenReturn(histBuilder);
    Mockito.when(
            mockMeter.upDownCounterBuilder(
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_ACTIVE))
        .thenReturn(
            realMeter.upDownCounterBuilder(
                StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_ACTIVE));
    MeterBuilder meterBuilder = Mockito.mock(MeterBuilder.class, Mockito.RETURNS_SELF);
    Mockito.when(meterBuilder.build()).thenReturn(mockMeter);
    MeterProvider mockProvider = Mockito.mock(MeterProvider.class);
    Mockito.when(mockProvider.meterBuilder(Mockito.anyString())).thenReturn(meterBuilder);
    return debugOptions().toBuilder().setMeterProvider(mockProvider).build();
  }

  private HttpTransport createDebugTransport(RequestResponder responder) {
    return debugOptions().decorateTransportWithMetrics(createTransport(responder));
  }

  private HttpResponse executeDebugMediaGet(String body) throws IOException {
    return createDebugTransport(
            (m, u) -> new MockLowLevelHttpResponse().setStatusCode(200).setContent(body))
        .createRequestFactory()
        .buildGetRequest(new GenericUrl(DOWNLOAD_URL + "?alt=media"))
        .execute();
  }

  /** Executes a raw-stream media GET whose body fails every read, skip, and close with "reset". */
  private InputStream executeDebugFailingMediaGet() throws IOException {
    InputStream failing =
        new InputStream() {
          @Override
          public int read() throws IOException {
            throw new IOException("reset");
          }

          @Override
          public long skip(long n) throws IOException {
            throw new IOException("reset");
          }

          @Override
          public void close() throws IOException {
            throw new IOException("reset");
          }
        };
    HttpRequest req =
        createDebugTransport(
                (m, u) -> new MockLowLevelHttpResponse().setStatusCode(200).setContent(failing))
            .createRequestFactory()
            .buildGetRequest(new GenericUrl(DOWNLOAD_URL + "?alt=media"));
    // Skip BufferedInputStream so single-byte read() reaches the tracking stream.
    req.setResponseReturnRawInputStream(true);
    return req.execute().getContent();
  }

  private LowLevelHttpResponse executeDebugLowLevelMediaGet(MockLowLevelHttpResponse response)
      throws IOException {
    return StorageHttpMetricsInterceptor.invokeBuildRequest(
            createDebugTransport((m, u) -> response.setStatusCode(200)),
            "GET",
            DOWNLOAD_URL + "?alt=media")
        .execute();
  }

  private void assertFailureReleases(ThrowingRunnable action, String expectedMessage) {
    assertSingleRequestActive(1L, "ReadObject");
    IOException failure = assertThrows(IOException.class, action::run);
    assertThat(failure).hasMessageThat().isEqualTo(expectedMessage);
    assertSingleRequestActive(0L, "ReadObject");
  }

  private void assertUnexpectedSuccessReleases(int statusCode, Consumer<StorageRpc> call) {
    StorageRpc rpc =
        httpOptionsWithTransport(
                createTransport(
                    (m, u) ->
                        new MockLowLevelHttpResponse()
                            .setStatusCode(statusCode)
                            .setContent("unexpected")),
                /* debug= */ true)
            .getStorageRpcV1();

    StorageException failure = assertThrows(StorageException.class, () -> call.accept(rpc));

    assertThat(failure.getCode()).isEqualTo(statusCode);
    assertSingleRequestActive(0L, "WriteObject");
  }

  private static HttpRequestInitializer throwingResponseInterceptor(HttpStorageOptions options) {
    return options.decorateWithMetrics(
        r ->
            r.setResponseInterceptor(
                resp -> {
                  throw new IOException("interceptor failed");
                }));
  }

  private void executeDebugRequest(String method, MockLowLevelHttpResponse response)
      throws IOException {
    createDebugTransport((m, u) -> response)
        .createRequestFactory()
        .buildRequest(
            method, new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"), null)
        .execute();
  }

  private long singleRequestActiveValue() {
    List<LongPointData> points = requestActivePoints();
    assertThat(points).hasSize(1);
    return points.get(0).getValue();
  }

  private List<LongPointData> requestActivePoints() {
    return longSumPoints(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_ACTIVE);
  }

  private static @Nullable MetricData findMetric(InMemoryMetricReader metricReader, String name) {
    return metricReader.collectAllMetrics().stream()
        .filter(m -> m.getName().equals(name))
        .findFirst()
        .orElse(null);
  }

  private void assertServerUnreached(
      String label,
      int statusCode,
      @Nullable String headerName,
      @Nullable String headerValue,
      @Nullable String expectedError)
      throws IOException {
    InMemoryMetricReader caseReader = InMemoryMetricReader.create();
    try (SdkMeterProvider caseProvider =
        SdkMeterProvider.builder().registerMetricReader(caseReader).build()) {
      StorageClientMetrics caseMetrics =
          httpOptions.toBuilder().setMeterProvider(caseProvider).build().getStorageClientMetrics();
      StorageHttpMetricsInterceptor interceptor =
          new StorageHttpMetricsInterceptor(null, caseMetrics, clock);
      HttpTransport transport =
          createTransport(
              (method, url) -> {
                MockLowLevelHttpResponse resp =
                    new MockLowLevelHttpResponse().setStatusCode(statusCode);
                if (headerName != null) {
                  resp.addHeader(headerName, headerValue);
                }
                return resp;
              });
      HttpRequest req =
          transport
              .createRequestFactory(interceptor)
              .buildGetRequest(new GenericUrl("https://storage.googleapis.com/storage/v1/b/my-b"));
      req.setThrowExceptionOnExecuteError(false);
      req.execute();

      MetricData duration =
          findMetric(caseReader, StorageClientMetrics.METRIC_HTTP_CLIENT_REQUEST_DURATION);
      assertWithMessage(label).that(duration).isNotNull();
      assertWithMessage(label).that(duration.getHistogramData().getPoints()).hasSize(1);
      assertServerUnreachedRecorded(label, caseReader, "GetBucket", expectedError);
    }
  }

  private void assertEndToEndPreServerUnreached(
      String label,
      IOException failure,
      String expectedErrorCounterType,
      @Nullable String expectedUnreachedErrorType)
      throws Exception {
    InMemoryMetricReader caseReader = InMemoryMetricReader.create();
    try (SdkMeterProvider caseProvider =
        SdkMeterProvider.builder().registerMetricReader(caseReader).build()) {
      HttpTransport transport =
          createTransport(
              (method, url) -> {
                throw failure;
              });

      try (Storage storage =
          httpOptions.toBuilder()
              .setMeterProvider(caseProvider)
              .setTransportOptions(
                  HttpTransportOptions.newBuilder()
                      .setHttpTransportFactory(() -> transport)
                      .build())
              .setRetrySettings(ServiceOptions.getNoRetrySettings())
              .build()
              .getService()) {
        assertThrows(StorageException.class, () -> storage.get(BlobId.of("my-b", "my-obj")));
      }

      assertErrorRecorded(label, caseReader, expectedErrorCounterType);
      assertServerUnreachedRecorded(label, caseReader, "GetObject", expectedUnreachedErrorType);
    }
  }

  private static void assertServerUnreachedRecorded(
      String label,
      InMemoryMetricReader targetReader,
      String expectedOperation,
      @Nullable String expectedErrorType) {
    MetricData unreached =
        findMetric(targetReader, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_SERVER_UNREACHED);
    if (expectedErrorType == null) {
      assertWithMessage(label).that(unreached).isNull();
      return;
    }
    assertWithMessage(label).that(unreached).isNotNull();
    assertWithMessage(label).that(unreached.getUnit()).isEqualTo("{request}");
    assertWithMessage(label).that(unreached.getLongSumData().getPoints()).hasSize(1);
    LongPointData point = unreached.getLongSumData().getPoints().iterator().next();
    assertWithMessage(label).that(point.getValue()).isEqualTo(1L);
    assertWithMessage(label)
        .that(point.getAttributes())
        .isEqualTo(
            StorageMetricsContextTest.expectedRetryAttributes(
                "http",
                StorageClientMetrics.NETWORK_PATH_CLOUDPATH,
                expectedOperation,
                expectedErrorType));
  }

  private static void assertErrorRecorded(
      String label, InMemoryMetricReader caseReader, String expectedErrorType) {
    MetricData errors =
        findMetric(caseReader, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS);
    assertWithMessage(label).that(errors).isNotNull();
    assertWithMessage(label).that(errors.getLongSumData().getPoints()).hasSize(1);
    LongPointData errorPoint = errors.getLongSumData().getPoints().iterator().next();
    assertWithMessage(label).that(errorPoint.getValue()).isEqualTo(1L);
    assertWithMessage(label)
        .that(errorPoint.getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(expectedErrorType);
  }

  private List<LongPointData> longSumPoints(String metricName) {
    return longSumPoints(reader, metricName);
  }

  private static List<LongPointData> longSumPoints(
      InMemoryMetricReader targetReader, String metricName) {
    return targetReader.collectAllMetrics().stream()
        .filter(m -> m.getName().equals(metricName))
        .findFirst()
        .map(m -> ImmutableList.copyOf(m.getLongSumData().getPoints()))
        .orElse(ImmutableList.of());
  }

  private void assertSingleRequestActive(long expectedValue, String expectedOperation) {
    assertSingleRequestActive(reader, expectedValue, expectedOperation);
  }

  private static void assertSingleRequestActive(
      InMemoryMetricReader targetReader, long expectedValue, String expectedOperation) {
    List<LongPointData> points =
        longSumPoints(targetReader, StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_REQUEST_ACTIVE);
    assertThat(points).hasSize(1);
    assertThat(points.get(0).getValue()).isEqualTo(expectedValue);
    assertThat(points.get(0).getAttributes())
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
                .put(StorageClientMetrics.KEY_SERVER_ADDRESS, "storage.googleapis.com")
                .put(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION, expectedOperation)
                .build());
  }

  private void assertRetryRecorded(String operationName, String errorType, long expectedCount) {
    List<LongPointData> retries = retriesPoints();
    assertThat(retries).hasSize(1);
    assertThat(retries.get(0).getValue()).isEqualTo(expectedCount);
    assertThat(retries.get(0).getAttributes())
        .isEqualTo(
            StorageMetricsContextTest.expectedRetryAttributes(
                "http", StorageClientMetrics.NETWORK_PATH_CLOUDPATH, operationName, errorType));
  }

  private void assertInternallyRetriedAttempt(
      String operationName, String errorType, long httpStatusCode, long expectedCount) {
    assertRetryRecorded(operationName, errorType, expectedCount);
    List<LongPointData> attempts =
        longSumPoints(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ATTEMPTS);
    assertThat(attempts).hasSize(1);
    assertThat(attempts.get(0).getValue()).isEqualTo(expectedCount);
    assertThat(attempts.get(0).getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(errorType);
    assertThat(attempts.get(0).getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION))
        .isEqualTo(operationName);
    assertThat(
            attempts.get(0).getAttributes().get(StorageClientMetrics.KEY_HTTP_RESPONSE_STATUS_CODE))
        .isEqualTo(httpStatusCode);
    List<LongPointData> errors =
        longSumPoints(StorageClientMetrics.METRIC_GCP_STORAGE_CLIENT_ERRORS);
    assertThat(errors).hasSize(1);
    assertThat(errors.get(0).getValue()).isEqualTo(expectedCount);
    assertThat(errors.get(0).getAttributes().get(StorageClientMetrics.KEY_ERROR_TYPE))
        .isEqualTo(errorType);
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

  private static HistogramPointData findTtfbPointByOperation(
      List<HistogramPointData> points, String operationName) {
    return points.stream()
        .filter(
            p ->
                Objects.equals(
                    p.getAttributes().get(StorageClientMetrics.KEY_GCP_STORAGE_OPERATION),
                    operationName))
        .findFirst()
        .orElseThrow(() -> new AssertionError("No TTFB point for operation " + operationName));
  }

  private Storage createHttpStorage(HttpTransport transport) {
    return createHttpStorage(transport, /* debug= */ false);
  }

  private Storage createHttpStorage(HttpTransport transport, boolean debug) {
    return httpOptionsWithTransport(transport, debug).getService();
  }

  private HttpStorageOptions httpOptionsWithTransport(HttpTransport transport, boolean debug) {
    return httpOptions.toBuilder()
        .setEnableOtelDebugMetrics(debug)
        .setTransportOptions(
            HttpTransportOptions.newBuilder().setHttpTransportFactory(() -> transport).build())
        .build();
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

  private static void assertMediaUpload(
      HttpRequestFactory factory, String method, String path, boolean expected) throws IOException {
    String url = "https://storage.googleapis.com" + path;
    HttpRequest request = factory.buildRequest(method, new GenericUrl(url), null);
    assertWithMessage("%s %s", method, url)
        .that(StorageHttpMetricsInterceptor.isMediaUploadRequest(request))
        .isEqualTo(expected);
  }

  private static void assertOp(
      HttpRequestFactory factory, String method, String pathOrUrl, String expectedOp)
      throws IOException {
    String url =
        pathOrUrl.startsWith("https://") ? pathOrUrl : "https://storage.googleapis.com" + pathOrUrl;
    GenericUrl genericUrl = new GenericUrl(url);
    HttpRequest request = factory.buildRequest(method, genericUrl, null);
    String urlTemplate = StorageHttpMetricsInterceptor.extractUrlTemplate(genericUrl);
    assertWithMessage("%s %s", method, url)
        .that(StorageHttpMetricsInterceptor.resolveOperationName(request, urlTemplate, null))
        .isEqualTo(expectedOp);
  }

  private static void assertTrackBodyWrite(
      HttpRequestFactory factory, String method, String url, HttpContent content, boolean expected)
      throws IOException {
    HttpRequest request = factory.buildRequest(method, new GenericUrl(url), content);
    assertWithMessage("%s %s content=%s", method, url, content)
        .that(StorageHttpMetricsInterceptor.shouldTrackBodyWrite(request))
        .isEqualTo(expected);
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
    return createAdvancingTransport(statusCode, advanceNanos, clock);
  }

  private HttpTransport createAdvancingTransport(
      int statusCode, long advanceNanos, TestApiClock targetClock) {
    return createDrainingTransport(
        (method, url) -> {
          targetClock.advance(TestApiClock.addExact(advanceNanos));
          return new MockLowLevelHttpResponse().setStatusCode(statusCode);
        });
  }

  private HttpTransport createDrainingTransport(RequestResponder responder) {
    return createTransport(responder, true);
  }

  private HttpTransport createEarlyResponseTransport(int statusCode, long advanceNanos) {
    return new MockHttpTransport() {
      @Override
      public LowLevelHttpRequest buildRequest(String method, String url) {
        return new MockLowLevelHttpRequest() {
          @Override
          public LowLevelHttpResponse execute() {
            try {
              if (getStreamingContent() != null) {
                getStreamingContent().writeTo(ByteStreams.nullOutputStream());
              }
            } catch (IOException ignored) {
              // Mimics NetHttpRequest returning an early server response after writeTo throws.
            }
            clock.advance(TestApiClock.addExact(advanceNanos));
            return new MockLowLevelHttpResponse().setStatusCode(statusCode);
          }
        };
      }
    };
  }

  @FunctionalInterface
  private interface RequestResponder {
    LowLevelHttpResponse respond(String method, String url) throws IOException;
  }

  private static final class RecordingLowLevelHttpRequest extends MockLowLevelHttpRequest {
    private int connectTimeout;
    private int readTimeout;
    private int writeTimeout;

    @Override
    public void setTimeout(int connectTimeout, int readTimeout) {
      this.connectTimeout = connectTimeout;
      this.readTimeout = readTimeout;
    }

    @Override
    public void setWriteTimeout(int writeTimeout) {
      this.writeTimeout = writeTimeout;
    }
  }

  private HttpTransport createTransport(RequestResponder responder) {
    return createTransport(responder, false);
  }

  private HttpTransport createTransport(RequestResponder responder, boolean drainContent) {
    return new MockHttpTransport() {
      @Override
      public LowLevelHttpRequest buildRequest(String method, String url) {
        return new MockLowLevelHttpRequest() {
          @Override
          public LowLevelHttpResponse execute() throws IOException {
            if (drainContent && getStreamingContent() != null) {
              getStreamingContent().writeTo(ByteStreams.nullOutputStream());
            }
            return responder.respond(method, url);
          }
        };
      }
    };
  }
}
