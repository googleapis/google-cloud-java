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
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.assertThrows;

import com.google.api.core.ApiClock;
import com.google.auth.ServiceAccountSigner;
import com.google.cloud.NoCredentials;
import com.google.cloud.storage.Storage.SignUrlOption;
import com.google.cloud.storage.Storage.UriScheme;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ObjectArrays;
import java.net.URI;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Before;
import org.junit.Test;

public final class StorageImplSignUrlTest {

  private static final long FIXED_TIMESTAMP_MILLIS = 1_700_000_000_000L;
  private static final String SIGNER_ACCOUNT = "signer@test-proj.iam.gserviceaccount.com";
  private static final String BUCKET_NAME = "my-bucket";
  private static final String BLOB_NAME = "my-obj.txt";
  private static final String CONTENT_TYPE = "text/plain";
  private static final String CONTENT_MD5 = "1B2M2Y8AsgTpgAmY7PhCfg==";
  private static final BlobInfo BLOB_INFO = BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).build();

  private static final ApiClock FIXED_CLOCK =
      new ApiClock() {
        @Override
        public long nanoTime() {
          return TimeUnit.MILLISECONDS.toNanos(FIXED_TIMESTAMP_MILLIS);
        }

        @Override
        public long millisTime() {
          return FIXED_TIMESTAMP_MILLIS;
        }
      };

  private AtomicReference<String> lastSignedPayload;
  private ServiceAccountSigner recordingSigner;
  private Storage storage;

  @Before
  public void setUp() {
    lastSignedPayload = new AtomicReference<>();
    recordingSigner =
        new ServiceAccountSigner() {
          @Override
          public String getAccount() {
            return SIGNER_ACCOUNT;
          }

          @Override
          public byte[] sign(byte[] toSign) {
            lastSignedPayload.set(new String(toSign, UTF_8));
            return new byte[] {0x12, 0x34, 0x56};
          }
        };
    storage =
        StorageOptions.http()
            .setProjectId("test-proj")
            .setCredentials(NoCredentials.getInstance())
            .setClock(FIXED_CLOCK)
            .build()
            .getService();
  }

  @Test
  public void defaultSignUrlMatchesExplicitV4AcrossStylesAndOptions() {
    Map<String, SignUrlOption[]> optionSets =
        ImmutableMap.<String, SignUrlOption[]>builder()
            .put("default", new SignUrlOption[0])
            .put("withPathStyle", new SignUrlOption[] {SignUrlOption.withPathStyle()})
            .put(
                "withVirtualHostedStyle",
                new SignUrlOption[] {SignUrlOption.withVirtualHostedStyle()})
            .put(
                "withHostName",
                new SignUrlOption[] {SignUrlOption.withHostName("https://custom.example.com")})
            .put(
                "withBucketBoundHostname",
                new SignUrlOption[] {
                  SignUrlOption.withBucketBoundHostname("cdn.example.com", UriScheme.HTTPS)
                })
            .put(
                "withExtHeaders",
                new SignUrlOption[] {
                  SignUrlOption.withExtHeaders(ImmutableMap.of("x-goog-meta-key", "value"))
                })
            .put("withExtHeaders(null)", new SignUrlOption[] {SignUrlOption.withExtHeaders(null)})
            .put(
                "withQueryParams",
                new SignUrlOption[] {
                  SignUrlOption.withQueryParams(ImmutableMap.of("generation", "12345"))
                })
            .build();

    for (Map.Entry<String, SignUrlOption[]> entry : optionSets.entrySet()) {
      String caseName = entry.getKey();
      SignUrlOption[] defaultOpts =
          ObjectArrays.concat(SignUrlOption.signWith(recordingSigner), entry.getValue());
      URL defaultUrl = storage.signUrl(BLOB_INFO, 15, TimeUnit.MINUTES, defaultOpts);

      Map<String, String> queryParams = parseQueryParams(defaultUrl);
      assertWithMessage("case: %s", caseName)
          .that(queryParams)
          .containsEntry("X-Goog-Algorithm", "GOOG4-RSA-SHA256");
      assertWithMessage("case: %s", caseName).that(queryParams).containsKey("X-Goog-Credential");
      assertWithMessage("case: %s", caseName).that(queryParams).containsKey("X-Goog-Date");
      assertWithMessage("case: %s", caseName)
          .that(queryParams)
          .containsEntry("X-Goog-Expires", "900");
      assertWithMessage("case: %s", caseName).that(queryParams).containsKey("X-Goog-SignedHeaders");
      assertWithMessage("case: %s", caseName)
          .that(queryParams)
          .containsEntry("X-Goog-Signature", "123456");
      assertWithMessage("case: %s", caseName).that(queryParams).doesNotContainKey("GoogleAccessId");
      assertWithMessage("case: %s", caseName).that(queryParams).doesNotContainKey("Expires");
      assertWithMessage("case: %s", caseName).that(queryParams).doesNotContainKey("Signature");

      SignUrlOption[] explicitV4Opts =
          ObjectArrays.concat(SignUrlOption.withV4Signature(), defaultOpts);
      URL explicitV4Url = storage.signUrl(BLOB_INFO, 15, TimeUnit.MINUTES, explicitV4Opts);
      assertWithMessage("case: %s", caseName)
          .that(defaultUrl.toString())
          .isEqualTo(explicitV4Url.toString());
    }
  }

  @Test
  public void defaultSignUrlEnforcesSevenDayMaxExpiration() {
    URL maxValidUrl =
        storage.signUrl(BLOB_INFO, 7, TimeUnit.DAYS, SignUrlOption.signWith(recordingSigner));
    assertThat(maxValidUrl.getQuery()).contains("X-Goog-Expires=604800");

    IllegalArgumentException overByOneSecond =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                storage.signUrl(
                    BLOB_INFO, 604_801, TimeUnit.SECONDS, SignUrlOption.signWith(recordingSigner)));
    assertThat(overByOneSecond).hasMessageThat().contains("7 days");

    IllegalArgumentException eightDays =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                storage.signUrl(
                    BLOB_INFO, 8, TimeUnit.DAYS, SignUrlOption.signWith(recordingSigner)));
    assertThat(eightDays).hasMessageThat().contains("7 days");
  }

  @Test
  public void defaultSignUrlWithContentTypeSignsContentTypeHeader() {
    BlobInfo blobWithContentType =
        BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).setContentType(CONTENT_TYPE).build();

    URL defaultUrl =
        storage.signUrl(
            blobWithContentType,
            15,
            TimeUnit.MINUTES,
            SignUrlOption.withContentType(),
            SignUrlOption.signWith(recordingSigner));
    String defaultPayload = lastSignedPayload.get();

    URL explicitExtHeaderUrl =
        storage.signUrl(
            blobWithContentType,
            15,
            TimeUnit.MINUTES,
            SignUrlOption.withV4Signature(),
            SignUrlOption.withExtHeaders(ImmutableMap.of("content-type", CONTENT_TYPE)),
            SignUrlOption.signWith(recordingSigner));
    String explicitExtHeaderPayload = lastSignedPayload.get();

    assertThat(defaultUrl.getQuery()).contains("X-Goog-SignedHeaders=content-type%3Bhost");
    assertThat(defaultUrl.toString()).isEqualTo(explicitExtHeaderUrl.toString());
    assertThat(defaultPayload).isEqualTo(explicitExtHeaderPayload);

    IllegalArgumentException missingContentType =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                storage.signUrl(
                    BLOB_INFO,
                    15,
                    TimeUnit.MINUTES,
                    SignUrlOption.withContentType(),
                    SignUrlOption.signWith(recordingSigner)));
    assertThat(missingContentType).hasMessageThat().contains("content-type");

    for (String headerName : ImmutableList.of("Content-Type", "content-type")) {
      URL userOverrideUrl =
          storage.signUrl(
              blobWithContentType,
              15,
              TimeUnit.MINUTES,
              SignUrlOption.withContentType(),
              SignUrlOption.withExtHeaders(ImmutableMap.of(headerName, "application/json")),
              SignUrlOption.signWith(recordingSigner));
      String userOverridePayload = lastSignedPayload.get();

      URL expectedOverrideUrl =
          storage.signUrl(
              blobWithContentType,
              15,
              TimeUnit.MINUTES,
              SignUrlOption.withV4Signature(),
              SignUrlOption.withExtHeaders(ImmutableMap.of(headerName, "application/json")),
              SignUrlOption.signWith(recordingSigner));
      String expectedOverridePayload = lastSignedPayload.get();

      assertWithMessage("header: %s", headerName)
          .that(userOverrideUrl.toString())
          .isEqualTo(expectedOverrideUrl.toString());
      assertWithMessage("header: %s", headerName)
          .that(userOverridePayload)
          .isEqualTo(expectedOverridePayload);
    }
  }

  @Test
  public void defaultSignUrlWithMd5SignsContentMd5Header() {
    BlobInfo blobWithMd5 = BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME).setMd5(CONTENT_MD5).build();

    URL defaultUrl =
        storage.signUrl(
            blobWithMd5,
            15,
            TimeUnit.MINUTES,
            SignUrlOption.withMd5(),
            SignUrlOption.signWith(recordingSigner));
    String defaultPayload = lastSignedPayload.get();

    URL explicitExtHeaderUrl =
        storage.signUrl(
            blobWithMd5,
            15,
            TimeUnit.MINUTES,
            SignUrlOption.withV4Signature(),
            SignUrlOption.withExtHeaders(ImmutableMap.of("content-md5", CONTENT_MD5)),
            SignUrlOption.signWith(recordingSigner));
    String explicitExtHeaderPayload = lastSignedPayload.get();

    assertThat(defaultUrl.getQuery()).contains("X-Goog-SignedHeaders=content-md5%3Bhost");
    assertThat(defaultUrl.toString()).isEqualTo(explicitExtHeaderUrl.toString());
    assertThat(defaultPayload).isEqualTo(explicitExtHeaderPayload);

    IllegalArgumentException missingMd5 =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                storage.signUrl(
                    BLOB_INFO,
                    15,
                    TimeUnit.MINUTES,
                    SignUrlOption.withMd5(),
                    SignUrlOption.signWith(recordingSigner)));
    assertThat(missingMd5).hasMessageThat().contains("md5");

    for (String headerName : ImmutableList.of("Content-MD5", "content-md5")) {
      URL userOverrideUrl =
          storage.signUrl(
              blobWithMd5,
              15,
              TimeUnit.MINUTES,
              SignUrlOption.withMd5(),
              SignUrlOption.withExtHeaders(ImmutableMap.of(headerName, "customMd5==")),
              SignUrlOption.signWith(recordingSigner));
      String userOverridePayload = lastSignedPayload.get();

      URL expectedOverrideUrl =
          storage.signUrl(
              blobWithMd5,
              15,
              TimeUnit.MINUTES,
              SignUrlOption.withV4Signature(),
              SignUrlOption.withExtHeaders(ImmutableMap.of(headerName, "customMd5==")),
              SignUrlOption.signWith(recordingSigner));
      String expectedOverridePayload = lastSignedPayload.get();

      assertWithMessage("header: %s", headerName)
          .that(userOverrideUrl.toString())
          .isEqualTo(expectedOverrideUrl.toString());
      assertWithMessage("header: %s", headerName)
          .that(userOverridePayload)
          .isEqualTo(expectedOverridePayload);
    }
  }

  @Test
  public void defaultSignUrlWithContentTypeAndMd5SignsBothHeaders() {
    BlobInfo blobWithBoth =
        BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME)
            .setContentType(CONTENT_TYPE)
            .setMd5(CONTENT_MD5)
            .build();

    URL combinedUrl =
        storage.signUrl(
            blobWithBoth,
            15,
            TimeUnit.MINUTES,
            SignUrlOption.withContentType(),
            SignUrlOption.withMd5(),
            SignUrlOption.signWith(recordingSigner));
    String combinedPayload = lastSignedPayload.get();

    URL explicitExtHeadersUrl =
        storage.signUrl(
            blobWithBoth,
            15,
            TimeUnit.MINUTES,
            SignUrlOption.withV4Signature(),
            SignUrlOption.withExtHeaders(
                ImmutableMap.of("content-md5", CONTENT_MD5, "content-type", CONTENT_TYPE)),
            SignUrlOption.signWith(recordingSigner));
    String explicitExtHeadersPayload = lastSignedPayload.get();

    assertThat(combinedUrl.getQuery())
        .contains("X-Goog-SignedHeaders=content-md5%3Bcontent-type%3Bhost");
    assertThat(combinedUrl.toString()).isEqualTo(explicitExtHeadersUrl.toString());
    assertThat(combinedPayload).isEqualTo(explicitExtHeadersPayload);
  }

  @Test
  public void defaultSignUrlWithVirtualHostedStylePreservesMixedCaseHostHeader() {
    URL url =
        storage.signUrl(
            BLOB_INFO,
            15,
            TimeUnit.MINUTES,
            SignUrlOption.withVirtualHostedStyle(),
            SignUrlOption.withExtHeaders(ImmutableMap.of("Host", "custom.example.com")),
            SignUrlOption.signWith(recordingSigner));
    String actualPayload = lastSignedPayload.get();

    String expectedPayload =
        new SignatureInfo.Builder(HttpMethod.GET, 900, URI.create("/" + BLOB_NAME))
            .setSignatureVersion(SignUrlOption.SignatureVersion.V4)
            .setAccountEmail(SIGNER_ACCOUNT)
            .setTimestamp(FIXED_TIMESTAMP_MILLIS)
            .setCanonicalizedExtensionHeaders(ImmutableMap.of("host", "custom.example.com"))
            .build()
            .constructUnsignedPayload();

    assertThat(url.getQuery()).contains("X-Goog-SignedHeaders=host&");
    assertThat(actualPayload).isEqualTo(expectedPayload);
  }

  @Test
  public void explicitV2SignaturePreservesV2Behavior() {
    BlobInfo blobWithHeaders =
        BlobInfo.newBuilder(BUCKET_NAME, BLOB_NAME)
            .setContentType(CONTENT_TYPE)
            .setMd5(CONTENT_MD5)
            .build();

    URL v2Url =
        storage.signUrl(
            blobWithHeaders,
            14,
            TimeUnit.DAYS,
            SignUrlOption.withV2Signature(),
            SignUrlOption.withContentType(),
            SignUrlOption.withMd5(),
            SignUrlOption.signWith(recordingSigner));
    String v2Payload = lastSignedPayload.get();

    long expectedExpires =
        TimeUnit.MILLISECONDS.toSeconds(FIXED_TIMESTAMP_MILLIS + TimeUnit.DAYS.toMillis(14));
    assertThat(v2Url.getQuery()).contains("GoogleAccessId=" + SIGNER_ACCOUNT);
    assertThat(v2Url.getQuery()).contains("Expires=" + expectedExpires);
    assertThat(v2Url.getQuery()).contains("Signature=");
    assertThat(v2Url.getQuery()).doesNotContain("X-Goog-Algorithm=");
    assertThat(v2Payload)
        .isEqualTo(
            "GET\n"
                + CONTENT_MD5
                + "\n"
                + CONTENT_TYPE
                + "\n"
                + expectedExpires
                + "\n/"
                + BUCKET_NAME
                + "/"
                + BLOB_NAME);

    // Virtual-hosted-style V2 with empty blob name preserves trailing slash on canonical resource.
    BlobInfo emptyNameBlob = BlobInfo.newBuilder(BUCKET_NAME, "").build();
    storage.signUrl(
        emptyNameBlob,
        15,
        TimeUnit.MINUTES,
        SignUrlOption.withV2Signature(),
        SignUrlOption.withVirtualHostedStyle(),
        SignUrlOption.signWith(recordingSigner));
    long shortExpires =
        TimeUnit.MILLISECONDS.toSeconds(FIXED_TIMESTAMP_MILLIS + TimeUnit.MINUTES.toMillis(15));
    assertThat(lastSignedPayload.get())
        .isEqualTo("GET\n\n\n" + shortExpires + "\n/" + BUCKET_NAME + "/");
  }

  private static Map<String, String> parseQueryParams(URL url) {
    return Splitter.on('&').withKeyValueSeparator('=').split(url.getQuery());
  }
}
