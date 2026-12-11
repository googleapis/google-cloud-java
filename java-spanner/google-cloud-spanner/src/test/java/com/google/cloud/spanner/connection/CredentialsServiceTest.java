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

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.spanner.ErrorCode;
import com.google.cloud.spanner.SpannerException;
import com.google.common.io.BaseEncoding;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

/** Tests for reading and parsing test key files and getting service accounts. */
@RunWith(JUnit4.class)
public class CredentialsServiceTest {
  private static final String FILE_TEST_PATH =
      CredentialsServiceTest.class.getResource("test-key.json").getPath();
  private static final String SA_APP_DEFAULT_FILE_TEST_PATH =
      CredentialsServiceTest.class.getResource("test-key-app-default.json").getPath();

  private static final String TEST_PROJECT_ID = "test-project";
  private static final String APP_DEFAULT_PROJECT_ID = "app-default-test-project";

  private final CredentialsService service =
      new CredentialsService() {

        @Override
        GoogleCredentials internalGetApplicationDefault() throws IOException {
          // Read application default credentials directly from a specific file instead of actually
          // fetching the default from the environment.
          return ServiceAccountCredentials.fromStream(
              // Calling `getResource().getPath()` on Windows returns a string that might start with
              // something like `/C:/...`. Paths.get() interprets the leading / as part of the path
              // and would be invalid. Use `new File().toPath()` to read from these files.
              Files.newInputStream(new File(SA_APP_DEFAULT_FILE_TEST_PATH).toPath()));
        }
      };

  @Test
  public void testCreateCredentialsDefault() {
    ServiceAccountCredentials credentials =
        (ServiceAccountCredentials) service.createCredentials(null);
    assertThat(credentials.getProjectId(), is(equalTo(APP_DEFAULT_PROJECT_ID)));
  }

  @Test
  public void testCreateCredentialsDefaultPreservesCauseOnIOException() {
    IOException expectedCause = new IOException("Application default credentials not found");
    CredentialsService failingDefaultService =
        new CredentialsService() {
          @Override
          GoogleCredentials internalGetApplicationDefault() throws IOException {
            throw expectedCause;
          }
        };
    SpannerException exception =
        assertThrows(SpannerException.class, () -> failingDefaultService.createCredentials(null));
    assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
    assertTrue(
        exception.getMessage(), exception.getMessage().contains("GOOGLE_APPLICATION_CREDENTIALS"));
    assertSame(expectedCause, exception.getCause());
  }

  @Test
  public void testCreateCredentialsFile() {
    ServiceAccountCredentials credentials =
        (ServiceAccountCredentials) service.createCredentials(FILE_TEST_PATH);
    assertThat(credentials.getProjectId(), is(equalTo(TEST_PROJECT_ID)));
  }

  @Test
  public void testCreateCredentialsInvalidFile() {
    SpannerException exception =
        assertThrows(
            SpannerException.class, () -> service.createCredentials("invalid_file_path.json"));
    assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
    assertTrue(
        exception.getMessage(),
        exception
            .getMessage()
            .contains("Invalid credentials path specified: invalid_file_path.json"));
    assertNotNull(exception.getCause());
    assertTrue(
        exception.getCause().getMessage(),
        exception.getCause().getMessage().contains("File does not exist"));
  }

  @Test
  public void testCreateCredentialsDelimitedInvalidFileDoesNotLeakSecret() {
    SpannerException exception =
        assertThrows(
            SpannerException.class,
            () -> service.createCredentials("/nonexistent/key.json&oauthToken=super-secret-token"));
    assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
    assertTrue(
        exception.getMessage(),
        exception.getMessage().contains("Invalid credentials path specified: File does not exist"));
    assertFalse(exception.getMessage(), exception.getMessage().contains("super-secret-token"));
    assertFalse(exception.getMessage(), exception.getMessage().contains("/nonexistent/key.json"));
    assertNull(exception.getCause());
  }

  @Test
  public void testCreateCredentialsEmptyPathThrowsIllegalArgument() {
    assertThrows(IllegalArgumentException.class, () -> service.createCredentials(""));
  }

  @Test
  public void testCreateCredentialsInvalidCloudStorage() {
    SpannerException exception =
        assertThrows(
            SpannerException.class, () -> service.createCredentials("gs://test-bucket/test-blob"));
    assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
    assertTrue(
        exception.getMessage(),
        exception
            .getMessage()
            .contains("Invalid credentials path specified: gs://test-bucket/test-blob"));
    assertNotNull(exception.getCause());
    assertEquals(CredentialsService.GCS_NOT_SUPPORTED_MSG, exception.getCause().getMessage());

    SpannerException delimitedException =
        assertThrows(
            SpannerException.class,
            () -> service.createCredentials("gs://test-bucket/blob&oauthToken=gcs-secret-token"));
    assertEquals(ErrorCode.INVALID_ARGUMENT, delimitedException.getErrorCode());
    assertFalse(
        delimitedException.getMessage(),
        delimitedException.getMessage().contains("gcs-secret-token"));
    assertNotNull(delimitedException.getCause());
    assertEquals(
        CredentialsService.GCS_NOT_SUPPORTED_MSG, delimitedException.getCause().getMessage());
  }

  @Test
  public void testCreateCredentialsMalformedJsonFileDoesNotLeakContents() throws IOException {
    Path tempFile = Files.createTempFile("credentials-path-", ".json");
    try {
      Files.write(
          tempFile, "{\"private_key\": \"SUPER_SECRET_RAW_KEY\"".getBytes(StandardCharsets.UTF_8));
      SpannerException exception =
          assertThrows(
              SpannerException.class,
              () -> service.createCredentials(tempFile.toAbsolutePath().toString()));
      assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
      assertNull(exception.getCause());
      assertTrue(
          exception.getMessage(),
          exception.getMessage().contains(tempFile.toAbsolutePath().toString()));
      assertFalse(exception.getMessage(), exception.getMessage().contains("SUPER_SECRET_RAW_KEY"));
    } finally {
      Files.deleteIfExists(tempFile);
    }

    Path delimitedTempFile = Files.createTempFile("key&oauthToken=secret-in-filename-", ".json");
    try {
      Files.write(
          delimitedTempFile,
          "{\"private_key\": \"SUPER_SECRET_RAW_KEY\"".getBytes(StandardCharsets.UTF_8));
      SpannerException exception =
          assertThrows(
              SpannerException.class,
              () -> service.createCredentials(delimitedTempFile.toAbsolutePath().toString()));
      assertEquals(ErrorCode.INVALID_ARGUMENT, exception.getErrorCode());
      assertNull(exception.getCause());
      assertFalse(exception.getMessage(), exception.getMessage().contains("secret-in-filename"));
      assertFalse(exception.getMessage(), exception.getMessage().contains("SUPER_SECRET_RAW_KEY"));
    } finally {
      Files.deleteIfExists(delimitedTempFile);
    }
  }

  @Test
  public void testDecodeCredentialsErrorsDoNotLeakSecretOrCause() {
    SpannerException invalidBase64Exception =
        assertThrows(
            SpannerException.class,
            () -> service.decodeCredentials("not-base64/SUPER_SECRET_RAW_TOKEN"));
    assertEquals(ErrorCode.INVALID_ARGUMENT, invalidBase64Exception.getErrorCode());
    assertNull(invalidBase64Exception.getCause());
    assertFalse(
        invalidBase64Exception.getMessage(),
        invalidBase64Exception.getMessage().contains("SUPER_SECRET_RAW_TOKEN"));

    String malformedJsonEncoded =
        BaseEncoding.base64Url()
            .encode(
                "{\"private_key\":\"SUPER_SECRET_PRIVATE_KEY\"".getBytes(StandardCharsets.UTF_8));
    SpannerException invalidJsonException =
        assertThrows(SpannerException.class, () -> service.decodeCredentials(malformedJsonEncoded));
    assertEquals(ErrorCode.INVALID_ARGUMENT, invalidJsonException.getErrorCode());
    assertNull(invalidJsonException.getCause());
    assertFalse(
        invalidJsonException.getMessage(),
        invalidJsonException.getMessage().contains("SUPER_SECRET_PRIVATE_KEY"));
    assertFalse(
        invalidJsonException.getMessage(),
        invalidJsonException.getMessage().contains(malformedJsonEncoded));
  }
}
