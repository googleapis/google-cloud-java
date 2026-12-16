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

package com.google.cloud.storage;

import static com.google.cloud.storage.Utils.ifNonNull;
import static java.util.Objects.requireNonNull;

import com.google.api.client.http.HttpHeaders;
import com.google.api.client.http.HttpResponse;
import com.google.api.client.http.HttpResponseException;
import com.google.api.core.SettableApiFuture;
import com.google.api.gax.retrying.BasicResultRetryAlgorithm;
import com.google.api.gax.retrying.ResultRetryAlgorithm;
import com.google.api.services.storage.Storage;
import com.google.api.services.storage.Storage.Objects;
import com.google.api.services.storage.Storage.Objects.Get;
import com.google.api.services.storage.model.StorageObject;
import com.google.cloud.BaseServiceException;
import com.google.cloud.storage.Conversions.Decoder;
import com.google.cloud.storage.Retrying.Retrier;
import com.google.cloud.storage.UnbufferedReadableByteChannelSession.UnbufferedReadableByteChannel;
import com.google.cloud.storage.spi.v1.StorageRpc;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.MoreObjects;
import com.google.common.collect.ImmutableMap;
import com.google.common.hash.HashFunction;
import com.google.common.hash.Hashing;
import com.google.common.hash.HashingInputStream;
import com.google.common.io.BaseEncoding;
import com.google.common.primitives.Ints;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.ScatteringByteChannel;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.concurrent.Immutable;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

@SuppressWarnings("UnstableApiUsage")
class ApiaryUnbufferedReadableByteChannel implements UnbufferedReadableByteChannel {

  private final ApiaryReadRequest apiaryReadRequest;
  private final Storage storage;
  private final SettableApiFuture<StorageObject> result;
  private final ResultRetryAlgorithm<?> resultRetryAlgorithm;
  private final Retrier retrier;
  private final Hasher hasher;

  private long position;
  private ScatteringByteChannel sbc;
  private boolean open;
  private boolean returnEOF;
  // True while the open stream's attempt is unrecorded; single-threaded like sbc and open.
  private boolean streamAttemptPending;
  private long totalBytesReadFromNetwork;

  // returned X-Goog-Generation header value
  private Long xGoogGeneration;

  private HashingInputStream hashingInputStream;
  private String expectedCrc32cBase64;

  ApiaryUnbufferedReadableByteChannel(
      ApiaryReadRequest apiaryReadRequest,
      Storage storage,
      SettableApiFuture<StorageObject> result,
      Retrier retrier,
      ResultRetryAlgorithm<?> resultRetryAlgorithm,
      Hasher hasher) {
    this.apiaryReadRequest = apiaryReadRequest;
    this.storage = storage;
    this.result = result;
    this.retrier = retrier;
    this.hasher = hasher;
    this.resultRetryAlgorithm =
        new BasicResultRetryAlgorithm<Object>() {
          @Override
          public boolean shouldRetry(Throwable previousThrowable, Object previousResponse) {
            boolean shouldRetry = resultRetryAlgorithm.shouldRetry(previousThrowable, null);
            if (previousThrowable != null && !shouldRetry) {
              result.setException(previousThrowable);
            }
            return shouldRetry;
          }
        };
    this.open = true;
    this.returnEOF = false;
    this.position = apiaryReadRequest.getByteRangeSpec().beginOffset();
  }

  @Override
  public long read(ByteBuffer[] dsts, int offset, int length) throws IOException {
    if (returnEOF) {
      close();
      return -1;
    } else if (!open) {
      throw new ClosedChannelException();
    }
    long totalRead = 0;
    do {
      if (sbc == null) {
        sbc =
            retrier.runDeferredAttemptSuccess(resultRetryAlgorithm, this::open, Decoder.identity());
        streamAttemptPending = true;
      }

      long totalRemaining = Buffers.totalRemaining(dsts, offset, length);
      markMetricsActivity();
      try {
        // According to the contract of Retrying#run it's possible for sbc to be null even after
        // invocation. However, the function we provide is guaranteed to return non-null or throw
        // an exception. So we suppress the warning from intellij here.
        //noinspection ConstantConditions
        long read = sbc.read(dsts, offset, length);
        if (read == -1) {
          returnEOF = true;
          if (hashingInputStream != null && expectedCrc32cBase64 != null) {
            int calculatedCrc32c = hashingInputStream.hash().asInt();
            byte[] decoded = BaseEncoding.base64().decode(expectedCrc32cBase64);
            int expectedVal = Ints.fromByteArray(decoded);

            Crc32cValue<?> expected = Crc32cValue.of(expectedVal, 0);
            Crc32cValue.Crc32cLengthKnown actual = Crc32cValue.of(calculatedCrc32c, 0);

            hasher.validate(expected, actual);
          }
          recordStreamAttemptSuccess();
        } else {
          totalRead += read;
          totalBytesReadFromNetwork += read;
        }
        return totalRead;
      } catch (Exception t) {
        if (resultRetryAlgorithm.shouldRetry(t, null)) {
          // if our retry algorithm COULD allow a retry, continue the loop and allow trying to
          // open the stream again.
          recordMidStreamFailure(t, /* retried= */ true);
          sbc = null;
        } else if (t instanceof IOException) {
          IOException ioE = (IOException) t;
          if (resultRetryAlgorithm.shouldRetry(StorageException.translate(ioE), null)) {
            recordMidStreamFailure(ioE, /* retried= */ true);
            sbc = null;
          } else {
            recordMidStreamFailure(ioE, /* retried= */ false);
            throw ioE;
          }
        } else {
          BaseServiceException coalesced = StorageException.coalesce(t);
          recordMidStreamFailure(coalesced, /* retried= */ false);
          throw new IOException(coalesced);
        }
      } finally {
        long totalRemainingAfter = Buffers.totalRemaining(dsts, offset, length);
        long delta = totalRemaining - totalRemainingAfter;
        if (delta > 0) {
          position += delta;
          totalRead += delta;
        }
      }
    } while (true);
  }

  @Override
  public boolean isOpen() {
    return open;
  }

  @Override
  public void close() throws IOException {
    try {
      long requestedLength = apiaryReadRequest.getByteRangeSpec().length();
      if (requestedLength >= 0
          && requestedLength < ByteRangeSpec.EFFECTIVE_INFINITY
          && totalBytesReadFromNetwork > requestedLength) {
        java.util.logging.Logger.getLogger(ApiaryUnbufferedReadableByteChannel.class.getName())
            .warning(
                String.format(
                    "storage: received %d more bytes than requested from GCS for bucket '%s',"
                        + " object '%s'",
                    totalBytesReadFromNetwork - requestedLength,
                    apiaryReadRequest.getObject().getBucket(),
                    apiaryReadRequest.getObject().getName()));
      }
    } finally {
      open = false;
      try {
        if (sbc != null) {
          sbc.close();
        }
      } catch (Throwable e) {
        recordMidStreamFailure(e, /* retried= */ false);
        throw e;
      }
      recordStreamAttemptSuccess();
    }
  }

  private void markMetricsActivity() {
    StorageMetricsContext metricsContext = retrier.getMetricsContext();
    if (metricsContext != null) {
      metricsContext.markActivity();
    }
  }

  private void recordMidStreamFailure(Throwable error, boolean retried) {
    StorageMetricsContext metricsContext = takePendingStreamAttempt();
    if (metricsContext != null) {
      metricsContext.recordMidStreamFailure(error, retried);
    }
  }

  private void recordStreamAttemptSuccess() {
    StorageMetricsContext metricsContext = takePendingStreamAttempt();
    if (metricsContext != null) {
      metricsContext.recordAttemptSuccess();
    }
  }

  /** Returns the metrics context if the open stream's attempt is not yet recorded, at most once. */
  private @Nullable StorageMetricsContext takePendingStreamAttempt() {
    boolean pending = streamAttemptPending;
    streamAttemptPending = false;
    return pending ? retrier.getMetricsContext() : null;
  }

  private void setXGoogGeneration(long xGoogGeneration) {
    this.xGoogGeneration = xGoogGeneration;
  }

  private ScatteringByteChannel open() {
    try {
      ApiaryReadRequest request = apiaryReadRequest.withNewBeginOffset(position);
      Get get = createGetRequest(request, storage.objects(), xGoogGeneration);

      HttpResponse media = get.executeMedia();
      InputStream content = media.getContent();
      StorageMetricsContext metricsContext = retrier.getMetricsContext();
      if (content != null && metricsContext != null) {
        content = metricsContext.wrapActivityTracking(content);
      }

      Map<String, String> hashes = ChecksumResponseParser.extractHashesFromHeader(media);
      this.expectedCrc32cBase64 = hashes.get("crc32c");

      if (xGoogGeneration == null) {
        HttpHeaders responseHeaders = media.getHeaders();

        String xGoogGenHeader = getHeaderValue(responseHeaders, "x-goog-generation");
        if (xGoogGenHeader != null) {
          StorageObject clone = apiaryReadRequest.getObject().clone();
          ifNonNull(xGoogGenHeader, Long::valueOf, clone::setGeneration);
          // store xGoogGeneration ourselves incase we need to retry
          ifNonNull(xGoogGenHeader, Long::valueOf, this::setXGoogGeneration);
          ifNonNull(
              getHeaderValue(responseHeaders, "x-goog-metageneration"),
              Long::valueOf,
              clone::setMetageneration);
          ifNonNull(
              getHeaderValue(responseHeaders, "x-goog-storage-class"), clone::setStorageClass);
          ifNonNull(
              getHeaderValue(responseHeaders, "x-goog-stored-content-length"),
              BigInteger::new,
              clone::setSize);
          ifNonNull(
              getHeaderValue(responseHeaders, "content-disposition"), clone::setContentDisposition);
          ifNonNull(getHeaderValue(responseHeaders, "content-type"), clone::setContentType);
          ifNonNull(getHeaderValue(responseHeaders, "etag"), clone::setEtag);

          String encoding = getHeaderValue(responseHeaders, "x-goog-stored-content-encoding");
          if (encoding != null && !encoding.equalsIgnoreCase("identity")) {
            clone.setContentEncoding(encoding);
          }
          if (!result.isDone()) {
            result.set(clone);
          }
        }
      }

      boolean isHasherEnabled = !(hasher instanceof Hasher.NoOpHasher);
      boolean shouldValidate =
          isHasherEnabled && HttpStorageRpcHasherHelper.INSTANCE.shouldValidate(media);
      if (shouldValidate && expectedCrc32cBase64 != null) {
        this.hashingInputStream = new HashingInputStream(Hashing.crc32c(), content);
        content = this.hashingInputStream;
      } else {
        // e.g. a resumed (partial) read: don't validate a partial hash against the full object
        this.hashingInputStream = null;
      }

      ReadableByteChannel rbc = Channels.newChannel(content);
      return StorageByteChannels.readable().asScatteringByteChannel(rbc);
    } catch (HttpResponseException e) {
      if (xGoogGeneration != null) {
        int statusCode = e.getStatusCode();
        if (statusCode == 404) {
          throw new StorageException(404, "Failure while trying to resume download", e);
        }
      } else if (e.getStatusCode() == 416) {
        returnEOF = true;
      }
      throw StorageException.translate(e);
    } catch (IOException e) {
      throw StorageException.translate(e);
    } catch (Throwable t) {
      throw StorageException.coalesce(t);
    }
  }

  @VisibleForTesting
  static Get createGetRequest(
      ApiaryReadRequest apiaryReadRequest, Objects objects, Long xGoogGeneration)
      throws IOException {
    StorageObject from = apiaryReadRequest.getObject();
    Map<StorageRpc.Option, ?> options = apiaryReadRequest.getOptions();
    Get get = objects.get(from.getBucket(), from.getName());
    if (from.getGeneration() != null) {
      get.setGeneration(from.getGeneration());
    } else if (xGoogGeneration != null) {
      get.setGeneration(xGoogGeneration);
    }
    ifNonNull(
        options.get(StorageRpc.Option.IF_GENERATION_MATCH),
        ApiaryUnbufferedReadableByteChannel::cast,
        get::setIfGenerationMatch);
    ifNonNull(
        options.get(StorageRpc.Option.IF_GENERATION_NOT_MATCH),
        ApiaryUnbufferedReadableByteChannel::cast,
        get::setIfGenerationNotMatch);
    ifNonNull(
        options.get(StorageRpc.Option.IF_METAGENERATION_MATCH),
        ApiaryUnbufferedReadableByteChannel::cast,
        get::setIfMetagenerationMatch);
    ifNonNull(
        options.get(StorageRpc.Option.IF_METAGENERATION_NOT_MATCH),
        ApiaryUnbufferedReadableByteChannel::cast,
        get::setIfMetagenerationNotMatch);
    ifNonNull(
        options.get(StorageRpc.Option.USER_PROJECT),
        ApiaryUnbufferedReadableByteChannel::cast,
        get::setUserProject);
    HttpHeaders headers = get.getRequestHeaders();
    ifNonNull(
        options.get(StorageRpc.Option.CUSTOMER_SUPPLIED_KEY),
        ApiaryUnbufferedReadableByteChannel::cast,
        (String key) -> {
          BaseEncoding base64 = BaseEncoding.base64();
          HashFunction hashFunction = Hashing.sha256();
          headers.set("x-goog-encryption-algorithm", "AES256");
          headers.set("x-goog-encryption-key", key);
          headers.set(
              "x-goog-encryption-key-sha256",
              base64.encode(hashFunction.hashBytes(base64.decode(key)).asBytes()));
        });
    ifNonNull(
        options.get(StorageRpc.Option.EXTRA_HEADERS),
        ApiaryUnbufferedReadableByteChannel::cast,
        (ImmutableMap<String, String> extraHeaders) -> {
          for (Entry<String, String> e : extraHeaders.entrySet()) {
            headers.set(e.getKey(), e.getValue());
          }
        });

    // gzip handling is performed upstream of here. Ensure we always get the raw input stream from
    // the request
    get.setReturnRawInputStream(true);
    String range = apiaryReadRequest.getByteRangeSpec().getHttpRangeHeader();
    if (range != null) {
      get.getRequestHeaders().setRange(range);
    }
    get.getMediaHttpDownloader().setDirectDownloadEnabled(true);

    return get;
  }

  @SuppressWarnings("unchecked")
  private static <T> T cast(Object o) {
    return (T) o;
  }

  @Nullable
  @SuppressWarnings("unchecked")
  private static String getHeaderValue(@NonNull HttpHeaders headers, @NonNull String headerName) {
    Object o = headers.get(headerName);
    if (o == null) {
      return null;
    } else if (o instanceof List) {
      List<String> list = (List<String>) o;
      if (list.isEmpty()) {
        return null;
      } else {
        return Utils.headerNameToLowerCase(list.get(0).trim());
      }
    } else if (o instanceof String) {
      return (String) o;
    } else {
      throw new IllegalStateException(
          String.format(
              Locale.US,
              "Unexpected header type '%s' for header %s",
              o.getClass().getName(),
              headerName));
    }
  }

  @Immutable
  static final class ApiaryReadRequest implements Serializable {
    private static final long serialVersionUID = -4059435314115374448L;
    @NonNull private transient StorageObject object;
    @NonNull private final Map<StorageRpc.Option, ?> options;
    @NonNull private final ByteRangeSpec byteRangeSpec;

    private volatile String objectJson;

    ApiaryReadRequest(
        @NonNull StorageObject object,
        @NonNull Map<StorageRpc.Option, ?> options,
        @NonNull ByteRangeSpec byteRangeSpec) {
      this.object = requireNonNull(object, "object must be non null");
      this.options = requireNonNull(options, "options must be non null");
      this.byteRangeSpec = requireNonNull(byteRangeSpec, "byteRangeSpec must be non null");
    }

    @NonNull StorageObject getObject() {
      return object;
    }

    @NonNull Map<StorageRpc.Option, ?> getOptions() {
      return options;
    }

    @NonNull ByteRangeSpec getByteRangeSpec() {
      return byteRangeSpec;
    }

    ApiaryReadRequest withNewBeginOffset(long beginOffset) {
      if (beginOffset > 0 && beginOffset != byteRangeSpec.beginOffset()) {
        return new ApiaryReadRequest(
            object, options, byteRangeSpec.withNewBeginOffset(beginOffset));
      } else {
        return this;
      }
    }

    @Override
    public boolean equals(Object o) {
      if (this == o) {
        return true;
      }
      if (!(o instanceof ApiaryReadRequest)) {
        return false;
      }
      ApiaryReadRequest that = (ApiaryReadRequest) o;
      return java.util.Objects.equals(object, that.object)
          && java.util.Objects.equals(options, that.options)
          && java.util.Objects.equals(byteRangeSpec, that.byteRangeSpec);
    }

    @Override
    public int hashCode() {
      return java.util.Objects.hash(object, options, byteRangeSpec);
    }

    @Override
    public String toString() {
      return MoreObjects.toStringHelper(this)
          .add("byteRangeSpec", byteRangeSpec)
          .add("options", options)
          .add("object", getObjectJson())
          .toString();
    }

    private String getObjectJson() {
      if (objectJson == null) {
        synchronized (this) {
          if (objectJson == null) {
            objectJson = JsonUtils.objectToJson(object);
          }
        }
      }
      return objectJson;
    }

    private void writeObject(ObjectOutputStream out) throws IOException {
      String ignore = getObjectJson();
      out.defaultWriteObject();
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
      in.defaultReadObject();
      this.object = JsonUtils.jsonToObject(this.objectJson, StorageObject.class);
    }
  }
}
