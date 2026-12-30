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

import static java.util.Objects.requireNonNull;

import com.google.api.client.googleapis.MethodOverride;
import com.google.api.client.http.EmptyContent;
import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpContent;
import com.google.api.client.http.HttpEncoding;
import com.google.api.client.http.HttpExecuteInterceptor;
import com.google.api.client.http.HttpIOExceptionHandler;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.http.HttpResponse;
import com.google.api.client.http.HttpResponseInterceptor;
import com.google.api.client.http.HttpStatusCodes;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.HttpUnsuccessfulResponseHandler;
import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.util.StreamingContent;
import com.google.api.core.ApiClock;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Throwables;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import io.opentelemetry.context.Context;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * {@link HttpRequestInitializer} that records {@code http.client.request.duration}, {@code
 * gcp.storage.client.ttfb}, and internal-retry metrics for outgoing HTTP requests.
 *
 * <p>Note: {@code google-http-client} invokes {@link HttpResponseInterceptor#interceptResponse}
 * inside {@link HttpRequest#execute()} when the HTTP response headers arrive, so download durations
 * recorded here end at response headers and exclude streaming body transfer (recording at body
 * close is tracked separately). End-to-end download duration including body transfer is captured by
 * {@code gcp.client.request.duration}. For {@code BatchRequest}s, {@code BatchInterceptor} executes
 * part interceptors after the batch execute interceptor, so batch POST duration and TTFB include
 * per-part execute-interceptor work.
 *
 * <p>{@code gcp.storage.client.ttfb} is recorded here across all HTTP operations and response
 * status codes when response headers arrive, resolving {@code gcp.storage.operation} via {@link
 * StorageMetricsContext#fromContext(Context)} on {@code Context.current()} when active or falling
 * back to route-based resolution. For media uploads and XML multipart part uploads with non-empty
 * or encoded bodies (excluding resumable session-open POSTs), TTFB is measured from when writing
 * (and encoding, if present) the request body completes, and is skipped if the body write does not
 * complete.
 *
 * <p>When {@code google-http-client} retries a request internally (an {@code IOException} or a
 * handled {@code 4xx}/{@code 5xx} response such as a {@code 401} credential refresh), the failed
 * attempt is recorded on {@code gcp.storage.client.retries}, and on {@code
 * gcp.storage.client.attempts} and {@code gcp.storage.client.errors} when a {@link
 * StorageMetricsContext} is active. Handled {@code 3xx} redirects are not counted as retries.
 *
 * <p>When debug metrics are enabled, {@code gcp.storage.client.request.active} is tracked at the
 * {@link HttpTransport} layer: it increments before request execution and decrements once when the
 * request fails, the response is not a 2xx, the response has no body ({@code 204}, {@code HEAD}, or
 * {@code Content-Length: 0}), or the 2xx body stream reaches EOF, closes, disconnects, or errors.
 *
 * <p>{@code gcp.storage.client.server.unreached} is recorded when an HTTP response arrives without
 * GFE reachability headers (pre-server transport/auth failures are recorded by {@link
 * StorageMetricsContext}).
 */
@NullMarked
final class StorageHttpMetricsInterceptor implements HttpRequestInitializer {

  @VisibleForTesting static final String HEADER_UPLOADER_UPLOAD_ID = "X-GUploader-UploadID";
  @VisibleForTesting static final String HEADER_GFE_SERVICE_TIME = "X-Goog-Gfe-Service-Time";
  private static final long STATUS_CODE_NO_RESPONSE = 0L;
  private static final long NO_PENDING_RETRY = -1L;
  private static final ImmutableSet<String> OBJECT_SUB_RESOURCES =
      ImmutableSet.of("acl", "compose", "restore");

  private static final ImmutableMap<String, String> ROUTE_OPERATIONS =
      ImmutableMap.<String, String>builder()
          .put("POST /batch/storage/v1", "Batch")
          .put("POST /storage/v1/b", "CreateBucket")
          .put("GET /storage/v1/b", "ListBuckets")
          .put("GET /storage/v1/b/{bucket}", "GetBucket")
          .put("PATCH /storage/v1/b/{bucket}", "UpdateBucket")
          .put("DELETE /storage/v1/b/{bucket}", "DeleteBucket")
          .put("POST /storage/v1/b/{bucket}/lockRetentionPolicy", "LockBucketRetentionPolicy")
          .put("GET /storage/v1/b/{bucket}/iam", "GetIamPolicy")
          .put("PUT /storage/v1/b/{bucket}/iam", "SetIamPolicy")
          .put("GET /storage/v1/b/{bucket}/iam/testPermissions", "TestIamPermissions")
          .put("POST /storage/v1/b/{bucket}/acl", "CreateBucketACL")
          .put("GET /storage/v1/b/{bucket}/acl", "ListBucketACLs")
          .put("GET /storage/v1/b/{bucket}/acl/{entity}", "GetBucketACL")
          .put("PATCH /storage/v1/b/{bucket}/acl/{entity}", "UpdateBucketACL")
          .put("DELETE /storage/v1/b/{bucket}/acl/{entity}", "DeleteBucketACL")
          .put("POST /storage/v1/b/{bucket}/defaultObjectAcl", "CreateDefaultObjectACL")
          .put("GET /storage/v1/b/{bucket}/defaultObjectAcl", "ListDefaultObjectACLs")
          .put("GET /storage/v1/b/{bucket}/defaultObjectAcl/{entity}", "GetDefaultObjectACL")
          .put("PATCH /storage/v1/b/{bucket}/defaultObjectAcl/{entity}", "UpdateDefaultObjectACL")
          .put("DELETE /storage/v1/b/{bucket}/defaultObjectAcl/{entity}", "DeleteDefaultObjectACL")
          .put("POST /storage/v1/b/{bucket}/notificationConfigs", "CreateNotification")
          .put("GET /storage/v1/b/{bucket}/notificationConfigs", "ListNotifications")
          .put("GET /storage/v1/b/{bucket}/notificationConfigs/{notification}", "GetNotification")
          .put(
              "DELETE /storage/v1/b/{bucket}/notificationConfigs/{notification}",
              "DeleteNotification")
          .put("POST /storage/v1/b/{bucket}/o", "WriteObject")
          .put("GET /storage/v1/b/{bucket}/o", "ListObjects")
          .put("GET /storage/v1/b/{bucket}/o/{object}", "GetObject")
          .put("PATCH /storage/v1/b/{bucket}/o/{object}", "UpdateObject")
          .put("DELETE /storage/v1/b/{bucket}/o/{object}", "DeleteObject")
          .put("POST /storage/v1/b/{bucket}/o/{object}/compose", "ComposeObject")
          .put("POST /storage/v1/b/{bucket}/o/{object}/restore", "RestoreObject")
          .put(
              "POST /storage/v1/b/{bucket}/o/{object}/rewriteTo/b/{bucket}/o/{object}",
              "RewriteObject")
          .put("POST /storage/v1/b/{bucket}/o/{object}/moveTo/o/{object}", "MoveObject")
          .put("POST /storage/v1/b/{bucket}/o/{object}/acl", "CreateObjectACL")
          .put("GET /storage/v1/b/{bucket}/o/{object}/acl", "ListObjectACLs")
          .put("GET /storage/v1/b/{bucket}/o/{object}/acl/{entity}", "GetObjectACL")
          .put("PATCH /storage/v1/b/{bucket}/o/{object}/acl/{entity}", "UpdateObjectACL")
          .put("DELETE /storage/v1/b/{bucket}/o/{object}/acl/{entity}", "DeleteObjectACL")
          .put("POST /storage/v1/projects/{project}/hmacKeys", "CreateHMACKey")
          .put("GET /storage/v1/projects/{project}/hmacKeys", "ListHMACKeys")
          .put("GET /storage/v1/projects/{project}/hmacKeys/{access_id}", "GetHMACKey")
          .put("PUT /storage/v1/projects/{project}/hmacKeys/{access_id}", "UpdateHMACKey")
          .put("DELETE /storage/v1/projects/{project}/hmacKeys/{access_id}", "DeleteHMACKey")
          .put("GET /storage/v1/projects/{project}/serviceAccount", "GetServiceAccount")
          .build();

  @Nullable private final HttpRequestInitializer delegate;
  private final StorageClientMetrics metrics;
  private final ApiClock clock;

  StorageHttpMetricsInterceptor(
      @Nullable HttpRequestInitializer delegate, StorageClientMetrics metrics, ApiClock clock) {
    this.delegate = delegate;
    this.metrics = requireNonNull(metrics, "metrics cannot be null");
    this.clock = StorageClientMetrics.monotonicClock(requireNonNull(clock, "clock cannot be null"));
  }

  @Override
  public void initialize(HttpRequest request) throws IOException {
    StorageMetricsContext initCtx = StorageMetricsContext.fromContext(Context.current());
    if (initCtx != null) {
      initCtx.resetHttpResponseReceived();
    }
    if (delegate != null) {
      delegate.initialize(request);
    }

    HttpExecuteInterceptor existingExec = request.getInterceptor();
    HttpResponseInterceptor existingResp = request.getResponseInterceptor();
    HttpUnsuccessfulResponseHandler existingUnsuccessfulHandler =
        request.getUnsuccessfulResponseHandler();
    HttpIOExceptionHandler existingIoHandler = request.getIOExceptionHandler();

    AtomicLong startTimeNanos = new AtomicLong();
    AtomicLong ttfbStartNanos = new AtomicLong();
    AtomicBoolean bodyWritePending = new AtomicBoolean(false);
    AtomicBoolean recorded = new AtomicBoolean(true);
    // HTTP status of a failed attempt that google-http-client is about to retry
    // (STATUS_CODE_NO_RESPONSE for an IOException), recorded once the next attempt starts.
    AtomicLong pendingRetryStatusCode = new AtomicLong(NO_PENDING_RETRY);

    request.setInterceptor(
        req -> {
          long priorStatusCode = pendingRetryStatusCode.getAndSet(NO_PENDING_RETRY);
          if (priorStatusCode != NO_PENDING_RETRY) {
            recordInternalRetry(req, priorStatusCode);
          }
          StorageMetricsContext ctx = StorageMetricsContext.fromContext(Context.current());
          if (ctx != null) {
            ctx.resetHttpResponseReceived();
          }
          if (existingExec != null) {
            existingExec.intercept(req);
          }
          boolean trackBodyWrite = shouldTrackBodyWrite(req);
          bodyWritePending.set(trackBodyWrite);
          HttpContent content = req.getContent();
          HttpEncoding encoding = req.getEncoding();
          // HttpRequest.execute() writes the content only through the encoding when one is set, so
          // track exactly one of them, and unwrap stale wrappers when the request is not tracked.
          boolean trackContent = trackBodyWrite && encoding == null;
          boolean trackEncoding = trackBodyWrite && encoding != null;
          if (trackContent && !(content instanceof BodyWriteTrackingContent)) {
            req.setContent(
                new BodyWriteTrackingContent(content, ttfbStartNanos, bodyWritePending, clock));
          } else if (!trackContent && content instanceof BodyWriteTrackingContent) {
            req.setContent(((BodyWriteTrackingContent) content).delegate);
          }
          if (trackEncoding && !(encoding instanceof BodyWriteTrackingEncoding)) {
            req.setEncoding(
                new BodyWriteTrackingEncoding(encoding, ttfbStartNanos, bodyWritePending, clock));
          } else if (!trackEncoding && encoding instanceof BodyWriteTrackingEncoding) {
            req.setEncoding(((BodyWriteTrackingEncoding) encoding).delegate);
          }
          long nowNanos = clock.nanoTime();
          startTimeNanos.set(nowNanos);
          ttfbStartNanos.set(nowNanos);
          recorded.set(false);
        });

    request.setUnsuccessfulResponseHandler(
        new HttpUnsuccessfulResponseHandler() {
          @Nullable
          private HttpUnsuccessfulResponseHandler delegateHandler = existingUnsuccessfulHandler;

          @Override
          public boolean handleResponse(
              HttpRequest req, HttpResponse response, boolean supportsRetry) throws IOException {
            long endNanos = clock.nanoTime();
            HttpUnsuccessfulResponseHandler before = req.getUnsuccessfulResponseHandler();
            boolean handled = false;
            try {
              handled =
                  delegateHandler != null
                      && delegateHandler.handleResponse(req, response, supportsRetry);
              return handled;
            } finally {
              // HttpCredentialsAdapter re-runs initialize(req) after a token refresh, which
              // replaces this handler; adopt the new delegate and re-install this wrapper. Skip
              // when an outer handler (e.g. MediaUploadErrorHandler) wraps us, to avoid a cycle.
              HttpUnsuccessfulResponseHandler current = req.getUnsuccessfulResponseHandler();
              if (current != before && current != this && current != null) {
                delegateHandler = current;
                req.setUnsuccessfulResponseHandler(this);
              }
              boolean ownResponse = response.getRequest() == req;
              if (handled && supportsRetry && ownResponse && response.getStatusCode() >= 400) {
                pendingRetryStatusCode.set(response.getStatusCode());
              }
              if (ownResponse && recorded.compareAndSet(false, true)) {
                recordResponse(
                    req,
                    bodyWritePending.get(),
                    startTimeNanos.get(),
                    ttfbStartNanos.get(),
                    endNanos,
                    response);
              }
            }
          }
        });

    request.setResponseInterceptor(
        response -> {
          long endNanos = clock.nanoTime();
          Throwable primary = null;
          try {
            if (existingResp != null) {
              existingResp.interceptResponse(response);
            }
          } catch (Throwable t) {
            primary = t;
            throw t;
          } finally {
            try {
              if (recorded.compareAndSet(false, true)) {
                recordResponse(
                    request,
                    bodyWritePending.get(),
                    startTimeNanos.get(),
                    ttfbStartNanos.get(),
                    endNanos,
                    response);
              }
            } catch (RuntimeException | Error e) {
              if (primary == null) {
                primary = e;
                throw e;
              }
              primary.addSuppressed(e);
            } finally {
              // google-http-client does not disconnect when a response interceptor throws, so close
              // the 2xx body here to balance request.active.
              if (primary != null
                  && response.getTransport() instanceof ActiveRequestHttpTransport
                  && response.isSuccessStatusCode()) {
                try {
                  response.disconnect();
                } catch (Throwable suppressed) {
                  primary.addSuppressed(suppressed);
                }
              }
            }
          }
        });

    // HttpIOExceptionHandler does not receive the thrown IOException instance from
    // google-http-client and also fires on SocketTimeoutException read timeouts, so
    // server.unreached is NOT recorded here; HTTP pre-server IOExceptions (DNS_FAILURE,
    // TLS_FAILURE, CONNECTION_ERROR, AUTHENTICATION_ERROR) are recorded with the actual
    // exception in StorageMetricsContext#recordAttemptFailure.
    request.setIOExceptionHandler(
        (req, supportsRetry) -> {
          if (recorded.compareAndSet(false, true)) {
            long startNanos = startTimeNanos.get();
            double durationSeconds = (clock.nanoTime() - startNanos) / 1_000_000_000.0;
            metrics.recordHttpRequestDuration(
                durationSeconds,
                req.getRequestMethod(),
                STATUS_CODE_NO_RESPONSE,
                extractUrlTemplate(req.getUrl()),
                StorageErrorTypeMapper.STATUS_CONNECTION_ERROR);
          }
          boolean handled =
              existingIoHandler != null && existingIoHandler.handleIOException(req, supportsRetry);
          if (handled && supportsRetry) {
            pendingRetryStatusCode.set(STATUS_CODE_NO_RESPONSE);
          }
          return handled;
        });
  }

  private void recordInternalRetry(HttpRequest request, long priorStatusCode) {
    String errorType =
        priorStatusCode == STATUS_CODE_NO_RESPONSE
            ? StorageErrorTypeMapper.STATUS_CONNECTION_ERROR
            : StorageErrorTypeMapper.mapHttpResponseCode((int) priorStatusCode);
    Context otelContext = Context.current();
    StorageMetricsContext ctx = StorageMetricsContext.fromContext(otelContext);
    if (ctx != null) {
      // Retrying only sees the final outcome of HttpRequest.execute(), so the failed attempt that
      // google-http-client retried internally is recorded here.
      ctx.recordAttemptFailure(errorType, priorStatusCode);
    }
    metrics.recordRetry(
        otelContext,
        resolveOperationName(request, extractUrlTemplate(request.getUrl()), ctx),
        StorageClientMetrics.NETWORK_PATH_CLOUDPATH,
        errorType);
  }

  /**
   * Callers read {@code skipTtfb} from {@code bodyWritePending} before {@code ttfbStartNanos},
   * pairing with the body-write wrappers writing {@code ttfbStartNanos} before clearing {@code
   * bodyWritePending}.
   */
  private void recordResponse(
      HttpRequest request,
      boolean skipTtfb,
      long startNanos,
      long ttfbStartNanos,
      long endNanos,
      HttpResponse response) {
    int statusCode = response.getStatusCode();
    double durationSeconds = (endNanos - startNanos) / 1_000_000_000.0;
    String urlTemplate = extractUrlTemplate(request.getUrl());
    String errorType =
        statusCode >= 400
            ? StorageErrorTypeMapper.mapHttpResponseCode(statusCode)
            : StorageErrorTypeMapper.STATUS_OK;
    metrics.recordHttpRequestDuration(
        durationSeconds, request.getRequestMethod(), statusCode, urlTemplate, errorType);
    Context otelContext = Context.current();
    StorageMetricsContext ctx = StorageMetricsContext.fromContext(otelContext);
    if (ctx != null) {
      ctx.markHttpResponseReceived();
    }
    String operationName = resolveOperationName(request, urlTemplate, ctx);
    if (!skipTtfb) {
      double ttfbSeconds = Math.max(0L, endNanos - ttfbStartNanos) / 1_000_000_000.0;
      metrics.recordTtfb(
          otelContext, operationName, ttfbSeconds, StorageClientMetrics.NETWORK_PATH_CLOUDPATH);
    }
    boolean reached =
        hasNonEmptyHeader(response, HEADER_UPLOADER_UPLOAD_ID)
            || hasNonEmptyHeader(response, HEADER_GFE_SERVICE_TIME);
    if (!reached) {
      metrics.recordServerUnreached(
          otelContext, operationName, StorageClientMetrics.NETWORK_PATH_CLOUDPATH, errorType);
    }
  }

  static HttpTransport decorateTransport(HttpTransport transport, StorageClientMetrics metrics) {
    return canDelegateHttpTransport()
        ? new ActiveRequestHttpTransport(transport, metrics)
        : transport;
  }

  /** Returns whether {@link #invokeBuildRequest} can delegate to another {@link HttpTransport}. */
  static boolean canDelegateHttpTransport() {
    return ActiveRequestHttpTransport.BUILD_REQUEST != null;
  }

  /**
   * Invokes the protected {@code transport.buildRequest(method, url)}; callers must first check
   * {@link #canDelegateHttpTransport()}.
   */
  static LowLevelHttpRequest invokeBuildRequest(HttpTransport transport, String method, String url)
      throws IOException {
    try {
      return (LowLevelHttpRequest)
          requireNonNull(ActiveRequestHttpTransport.BUILD_REQUEST).invoke(transport, method, url);
    } catch (ReflectiveOperationException e) {
      Throwable cause = e.getCause();
      if (cause != null) {
        Throwables.throwIfInstanceOf(cause, IOException.class);
        Throwables.throwIfUnchecked(cause);
      }
      throw new IOException(cause != null ? cause : e);
    }
  }

  @VisibleForTesting
  static String resolveOperationName(
      HttpRequest request, String urlTemplate, @Nullable StorageMetricsContext ctx) {
    if (ctx != null) {
      return ctx.getOperationName();
    }
    return resolveOperationName(effectiveMethod(request), request.getUrl(), urlTemplate);
  }

  private static String resolveOperationName(
      String effectiveMethod, GenericUrl url, String urlTemplate) {
    if (isMediaDownloadRequest(effectiveMethod, url)) {
      return "ReadObject";
    }
    if (isMediaUploadRequest(effectiveMethod, url)) {
      return "WriteObject";
    }
    return ROUTE_OPERATIONS.getOrDefault(
        effectiveMethod.toUpperCase(Locale.ROOT) + " " + urlTemplate,
        StorageErrorTypeMapper.STATUS_UNKNOWN);
  }

  private static final class BodyWriteTrackingContent implements HttpContent {
    private final HttpContent delegate;
    private final AtomicLong ttfbStartNanos;
    private final AtomicBoolean bodyWritePending;
    private final ApiClock clock;

    BodyWriteTrackingContent(
        HttpContent delegate,
        AtomicLong ttfbStartNanos,
        AtomicBoolean bodyWritePending,
        ApiClock clock) {
      this.delegate = delegate;
      this.ttfbStartNanos = ttfbStartNanos;
      this.bodyWritePending = bodyWritePending;
      this.clock = clock;
    }

    @Override
    public long getLength() throws IOException {
      return delegate.getLength();
    }

    @Override
    public @Nullable String getType() {
      return delegate.getType();
    }

    @Override
    public boolean retrySupported() {
      return delegate.retrySupported();
    }

    @Override
    public void writeTo(OutputStream out) throws IOException {
      delegate.writeTo(out);
      ttfbStartNanos.set(clock.nanoTime());
      bodyWritePending.set(false);
    }
  }

  private static final class BodyWriteTrackingEncoding implements HttpEncoding {
    private final HttpEncoding delegate;
    private final AtomicLong ttfbStartNanos;
    private final AtomicBoolean bodyWritePending;
    private final ApiClock clock;

    BodyWriteTrackingEncoding(
        HttpEncoding delegate,
        AtomicLong ttfbStartNanos,
        AtomicBoolean bodyWritePending,
        ApiClock clock) {
      this.delegate = delegate;
      this.ttfbStartNanos = ttfbStartNanos;
      this.bodyWritePending = bodyWritePending;
      this.clock = clock;
    }

    @Override
    public @Nullable String getName() {
      return delegate.getName();
    }

    @Override
    public void encode(StreamingContent content, OutputStream out) throws IOException {
      delegate.encode(content, out);
      ttfbStartNanos.set(clock.nanoTime());
      bodyWritePending.set(false);
    }
  }

  private static String normalizedRawPath(String path) {
    while (path.startsWith("//")) {
      path = path.substring(1);
    }
    return path;
  }

  @VisibleForTesting
  static boolean isMediaDownloadRequest(HttpRequest request) {
    return isMediaDownloadRequest(effectiveMethod(request), request.getUrl());
  }

  private static boolean isMediaDownloadRequest(String effectiveMethod, GenericUrl url) {
    if (!"GET".equalsIgnoreCase(effectiveMethod)) {
      return false;
    }
    String rawPath = url.getRawPath();
    return (rawPath != null && normalizedRawPath(rawPath).startsWith("/download/storage/v1/"))
        || "media".equals(url.getFirst("alt"));
  }

  @VisibleForTesting
  static boolean isMediaUploadRequest(HttpRequest request) {
    return isMediaUploadRequest(effectiveMethod(request), request.getUrl());
  }

  private static boolean isMediaUploadRequest(String effectiveMethod, GenericUrl url) {
    if (!"POST".equalsIgnoreCase(effectiveMethod) && !"PUT".equalsIgnoreCase(effectiveMethod)) {
      return false;
    }
    String rawPath = url.getRawPath();
    return (rawPath != null && normalizedRawPath(rawPath).startsWith("/upload/storage/v1/"))
        || url.getFirst("uploadType") != null
        || url.getFirst("upload_id") != null;
  }

  @VisibleForTesting
  static boolean shouldTrackBodyWrite(HttpRequest request) {
    HttpContent content = request.getContent();
    if (content == null || content instanceof EmptyContent) {
      return false;
    }
    GenericUrl url = request.getUrl();
    boolean xmlUploadPart =
        "PUT".equalsIgnoreCase(request.getRequestMethod())
            && url.getFirst("uploadId") != null
            && url.getFirst("partNumber") != null;
    if (!xmlUploadPart && !isMediaUploadRequest(request)) {
      return false;
    }
    if ("POST".equalsIgnoreCase(effectiveMethod(request))
        && "resumable".equals(url.getFirst("uploadType"))
        && url.getFirst("upload_id") == null) {
      return false;
    }
    if (request.getEncoding() != null) {
      return true;
    }
    try {
      return content.getLength() != 0L;
    } catch (IOException e) {
      return true;
    }
  }

  @VisibleForTesting
  static String extractUrlTemplate(GenericUrl url) {
    String rawPath = url.getRawPath();
    if (rawPath == null || rawPath.isEmpty()) {
      return "/";
    }
    String host = url.getHost();
    if (host != null && host.endsWith(".storage.googleapis.com")) {
      // Virtual-hosted-style URLs (e.g., signed URLs), matching Go's computeURLTemplate.
      return "/".equals(rawPath) ? "/" : "/{object}";
    }
    String path = normalizedRawPath(rawPath);
    if (path.length() > 1 && path.endsWith("/")) {
      path = path.substring(0, path.length() - 1);
    }
    if (path.startsWith("/upload/storage/v1/b/")) {
      return "/upload/storage/v1/b/{bucket}/o";
    }
    if (path.startsWith("/download/storage/v1/b/")) {
      return "/download/storage/v1/b/{bucket}/o/{object}";
    }
    if (path.startsWith("/batch/storage/v1")) {
      return "/batch/storage/v1";
    }
    if (path.startsWith("/storage/v1/")) {
      return extractV1UrlTemplate(path.substring("/storage/v1/".length()));
    }
    String trimmed = path.startsWith("/") ? path.substring(1) : path;
    if (trimmed.isEmpty()) {
      return "/";
    }
    String[] parts = trimmed.split("/", 2);
    return parts.length == 1 ? "/{bucket}" : "/{bucket}/{object}";
  }

  private static String effectiveMethod(HttpRequest request) {
    String method = request.getRequestMethod();
    if ("POST".equalsIgnoreCase(method)) {
      String override = request.getHeaders().getFirstHeaderStringValue(MethodOverride.HEADER);
      if (override != null) {
        return override;
      }
    }
    return method;
  }

  private static String extractV1UrlTemplate(String rest) {
    if ("b".equals(rest)) {
      return "/storage/v1/b";
    }
    String[] segments = rest.split("/");
    if (segments.length >= 2 && "b".equals(segments[0])) {
      if (segments.length == 2) {
        return "/storage/v1/b/{bucket}";
      }
      if ("o".equals(segments[2])) {
        return extractObjectUrlTemplate(segments);
      }
      if ("iam".equals(segments[2]) && segments.length > 3) {
        return "/storage/v1/b/{bucket}/iam/" + segments[3];
      }
      if (segments.length >= 4) {
        if ("acl".equals(segments[2]) || "defaultObjectAcl".equals(segments[2])) {
          return "/storage/v1/b/{bucket}/" + segments[2] + "/{entity}";
        }
        if ("notificationConfigs".equals(segments[2])) {
          return "/storage/v1/b/{bucket}/notificationConfigs/{notification}";
        }
      }
      return "/storage/v1/b/{bucket}/" + segments[2];
    }
    if (segments.length >= 2 && "projects".equals(segments[0])) {
      segments[1] = "{project}";
      if (segments.length >= 4 && "hmacKeys".equals(segments[2])) {
        segments[3] = "{access_id}";
      }
      return "/storage/v1/" + String.join("/", segments);
    }
    return "/storage/v1";
  }

  private static String extractObjectUrlTemplate(String[] segments) {
    if (segments.length == 3) {
      return "/storage/v1/b/{bucket}/o";
    }
    if (segments.length == 4) {
      return "/storage/v1/b/{bucket}/o/{object}";
    }
    String action = segments[4];
    if ("rewriteTo".equals(action)
        && segments.length >= 9
        && "b".equals(segments[5])
        && "o".equals(segments[7])) {
      return "/storage/v1/b/{bucket}/o/{object}/rewriteTo/b/{bucket}/o/{object}";
    }
    if ("moveTo".equals(action) && segments.length >= 7 && "o".equals(segments[5])) {
      return "/storage/v1/b/{bucket}/o/{object}/moveTo/o/{object}";
    }
    if ("acl".equals(action) && segments.length >= 6) {
      return "/storage/v1/b/{bucket}/o/{object}/acl/{entity}";
    }
    if (OBJECT_SUB_RESOURCES.contains(action)) {
      return "/storage/v1/b/{bucket}/o/{object}/" + action;
    }
    return "/storage/v1/b/{bucket}/o/{object}";
  }

  private static boolean hasNonEmptyHeader(HttpResponse response, String headerName) {
    String value = response.getHeaders().getFirstHeaderStringValue(headerName);
    return value != null && !value.isEmpty();
  }

  private static boolean hasReachabilityHeader(LowLevelHttpResponse response) throws IOException {
    int count = response.getHeaderCount();
    for (int i = 0; i < count; i++) {
      String name = response.getHeaderName(i);
      if (HEADER_UPLOADER_UPLOAD_ID.equalsIgnoreCase(name)
          || HEADER_GFE_SERVICE_TIME.equalsIgnoreCase(name)) {
        String value = response.getHeaderValue(i);
        if (value != null && !value.isEmpty()) {
          return true;
        }
      }
    }
    return false;
  }

  private static final class ActiveRequestHttpTransport extends HttpTransport {
    private static final @Nullable Method BUILD_REQUEST = initBuildRequestMethod();
    private final HttpTransport delegate;
    private final StorageClientMetrics metrics;

    ActiveRequestHttpTransport(HttpTransport delegate, StorageClientMetrics metrics) {
      this.delegate = requireNonNull(delegate, "delegate cannot be null");
      this.metrics = requireNonNull(metrics, "metrics cannot be null");
    }

    // HttpTransport.buildRequest is protected and HttpRequest/HttpResponse are final, so a
    // delegating transport must call it reflectively (registered in reflect-config.json).
    private static @Nullable Method initBuildRequestMethod() {
      try {
        Method m =
            HttpTransport.class.getDeclaredMethod("buildRequest", String.class, String.class);
        m.setAccessible(true);
        return m;
      } catch (ReflectiveOperationException | RuntimeException e) {
        // request.active is best-effort; never break client construction.
        Logger.getLogger(StorageHttpMetricsInterceptor.class.getName())
            .log(
                Level.WARNING,
                "Unable to access HttpTransport.buildRequest; HTTP"
                    + " gcp.storage.client.request.active will not be recorded.",
                e);
        return null;
      }
    }

    @Override
    public boolean supportsMethod(String method) throws IOException {
      return delegate.supportsMethod(method);
    }

    @Override
    public boolean isMtls() {
      return delegate.isMtls();
    }

    @Override
    public void shutdown() throws IOException {
      delegate.shutdown();
    }

    @Override
    public boolean isShutdown() {
      return delegate.isShutdown();
    }

    @Override
    protected LowLevelHttpRequest buildRequest(String method, String url) throws IOException {
      return new TrackingRequest(invokeBuildRequest(delegate, method, url), method, url);
    }

    private final class TrackingRequest extends LowLevelHttpRequest {
      private final LowLevelHttpRequest delegateRequest;
      private final String method;
      private final String url;
      @Nullable private String methodOverride;
      private final AtomicBoolean released = new AtomicBoolean(false);
      private volatile Context otelContext = Context.root();
      private volatile String operationName = "";

      TrackingRequest(LowLevelHttpRequest delegateRequest, String method, String url) {
        this.delegateRequest = delegateRequest;
        this.method = method;
        this.url = url;
      }

      @Override
      public void addHeader(String name, String value) throws IOException {
        if (methodOverride == null
            && "POST".equalsIgnoreCase(method)
            && MethodOverride.HEADER.equalsIgnoreCase(name)) {
          methodOverride = value;
        }
        delegateRequest.addHeader(name, value);
      }

      @Override
      public void setTimeout(int connectTimeout, int readTimeout) throws IOException {
        delegateRequest.setTimeout(connectTimeout, readTimeout);
      }

      @Override
      public void setWriteTimeout(int writeTimeout) throws IOException {
        delegateRequest.setWriteTimeout(writeTimeout);
      }

      void release() {
        if (released.compareAndSet(false, true)) {
          metrics.recordRequestActive(otelContext, operationName, -1L);
        }
      }

      void releaseSuppressing(Throwable primary) {
        try {
          release();
        } catch (Throwable suppressed) {
          primary.addSuppressed(suppressed);
        }
      }

      @Override
      public @Nullable LowLevelHttpResponse execute() throws IOException {
        delegateRequest.setContentType(getContentType());
        delegateRequest.setContentEncoding(getContentEncoding());
        delegateRequest.setContentLength(getContentLength());
        delegateRequest.setStreamingContent(getStreamingContent());
        otelContext = Context.current();
        StorageMetricsContext ctx = StorageMetricsContext.fromContext(otelContext);
        if (ctx != null) {
          operationName = ctx.getOperationName();
        } else {
          String effectiveMethod = methodOverride != null ? methodOverride : method;
          GenericUrl genericUrl = new GenericUrl(url);
          operationName =
              resolveOperationName(effectiveMethod, genericUrl, extractUrlTemplate(genericUrl));
        }
        metrics.recordRequestActive(otelContext, operationName, 1L);
        LowLevelHttpResponse response = null;
        try {
          response = delegateRequest.execute();
          // Only 2xx responses with a body hand off the release to the body stream; body framing
          // follows the wire method, so HEAD is checked against method rather than methodOverride.
          if (response != null) {
            int statusCode = response.getStatusCode();
            if (HttpStatusCodes.isSuccess(statusCode)
                && statusCode != HttpStatusCodes.STATUS_CODE_NO_CONTENT
                && !"HEAD".equalsIgnoreCase(method)) {
              long contentLength = response.getContentLength();
              InputStream content = contentLength != 0L ? response.getContent() : null;
              if (content != null) {
                return new TrackingResponse(
                    response,
                    statusCode,
                    contentLength,
                    new TrackingInputStream(content, this),
                    this);
              }
            }
          }
          release();
          return response;
        } catch (Throwable t) {
          if (response != null) {
            if (ctx != null) {
              try {
                if (hasReachabilityHeader(response)) {
                  ctx.markHttpResponseReceived();
                }
              } catch (Throwable suppressed) {
                t.addSuppressed(suppressed);
              }
            }
            try {
              response.disconnect();
            } catch (Throwable suppressed) {
              t.addSuppressed(suppressed);
            }
          }
          releaseSuppressing(t);
          throw t;
        }
      }
    }

    private static final class TrackingResponse extends LowLevelHttpResponse {
      private final LowLevelHttpResponse delegate;
      private final int statusCode;
      private final long contentLength;
      private final InputStream content;
      private final TrackingRequest tracker;

      TrackingResponse(
          LowLevelHttpResponse delegate,
          int statusCode,
          long contentLength,
          InputStream content,
          TrackingRequest tracker) {
        this.delegate = delegate;
        this.statusCode = statusCode;
        this.contentLength = contentLength;
        this.content = content;
        this.tracker = tracker;
      }

      @Override
      public InputStream getContent() {
        return content;
      }

      @Override
      public @Nullable String getContentEncoding() throws IOException {
        return delegate.getContentEncoding();
      }

      @Override
      public long getContentLength() {
        return contentLength;
      }

      @Override
      public @Nullable String getContentType() throws IOException {
        return delegate.getContentType();
      }

      @Override
      public @Nullable String getStatusLine() throws IOException {
        return delegate.getStatusLine();
      }

      @Override
      public int getStatusCode() {
        return statusCode;
      }

      @Override
      public @Nullable String getReasonPhrase() throws IOException {
        return delegate.getReasonPhrase();
      }

      @Override
      public int getHeaderCount() throws IOException {
        return delegate.getHeaderCount();
      }

      @Override
      public String getHeaderName(int index) throws IOException {
        return delegate.getHeaderName(index);
      }

      @Override
      public @Nullable String getHeaderValue(int index) throws IOException {
        return delegate.getHeaderValue(index);
      }

      @Override
      public void disconnect() throws IOException {
        try {
          delegate.disconnect();
        } catch (Throwable t) {
          tracker.releaseSuppressing(t);
          throw t;
        }
        tracker.release();
      }
    }

    private static final class TrackingInputStream extends FilterInputStream {
      private final TrackingRequest tracker;

      TrackingInputStream(InputStream in, TrackingRequest tracker) {
        super(in);
        this.tracker = tracker;
      }

      private int finishRead(int n) {
        if (n == -1) {
          tracker.release();
        }
        return n;
      }

      @Override
      public int read() throws IOException {
        try {
          return finishRead(in.read());
        } catch (Throwable t) {
          tracker.releaseSuppressing(t);
          throw t;
        }
      }

      @Override
      public int read(byte[] b, int off, int len) throws IOException {
        try {
          return finishRead(in.read(b, off, len));
        } catch (Throwable t) {
          tracker.releaseSuppressing(t);
          throw t;
        }
      }

      @Override
      public long skip(long n) throws IOException {
        try {
          return in.skip(n);
        } catch (Throwable t) {
          tracker.releaseSuppressing(t);
          throw t;
        }
      }

      @Override
      public void close() throws IOException {
        try {
          super.close();
        } catch (Throwable t) {
          tracker.releaseSuppressing(t);
          throw t;
        }
        tracker.release();
      }
    }
  }
}
