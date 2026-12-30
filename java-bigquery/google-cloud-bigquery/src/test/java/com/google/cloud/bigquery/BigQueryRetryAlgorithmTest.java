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

package com.google.cloud.bigquery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.api.client.googleapis.json.GoogleJsonError;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.http.HttpHeaders;
import com.google.api.client.http.HttpResponseException;
import com.google.api.core.NanoClock;
import com.google.api.gax.retrying.BasicResultRetryAlgorithm;
import com.google.api.gax.retrying.ExponentialRetryAlgorithm;
import com.google.api.gax.retrying.ResultRetryAlgorithm;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.retrying.TimedAttemptSettings;
import com.google.api.services.bigquery.model.ErrorProto;
import com.google.api.services.bigquery.model.Job;
import com.google.api.services.bigquery.model.JobStatus;
import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

@Isolated("Temporarily overrides JVM default Locale in Turkish-locale test")
class BigQueryRetryAlgorithmTest {

  private static final ResultRetryAlgorithm<Object> NEVER_RETRY_RESULT_ALGORITHM =
      new BasicResultRetryAlgorithm<Object>() {
        @Override
        public boolean shouldRetry(Throwable previousThrowable, Object previousResponse) {
          return false;
        }
      };

  private static final RetrySettings RETRY_SETTINGS =
      RetrySettings.newBuilder()
          .setMaxAttempts(3)
          .setInitialRetryDelayDuration(Duration.ofMillis(1))
          .setMaxRetryDelayDuration(Duration.ofMillis(1))
          .setRetryDelayMultiplier(1.0)
          .setTotalTimeoutDuration(Duration.ofSeconds(5))
          .build();

  private static BigQueryRetryAlgorithm<Object> newAlgorithm(BigQueryRetryConfig retryConfig) {
    return new BigQueryRetryAlgorithm<>(
        NEVER_RETRY_RESULT_ALGORITHM,
        new ExponentialRetryAlgorithm(RETRY_SETTINGS, NanoClock.getDefaultClock()),
        retryConfig);
  }

  private static GoogleJsonResponseException newMultilineRateLimitException() {
    String content =
        "{\n"
            + "  \"code\": 403,\n"
            + "  \"errors\": [\n"
            + "    {\n"
            + "      \"domain\": \"usageLimits\",\n"
            + "      \"message\": \"Your project exceeded the rate limit for concurrent"
            + " queries.\",\n"
            + "      \"reason\": \"rateLimitExceeded\"\n"
            + "    }\n"
            + "  ],\n"
            + "  \"message\": \"Your project exceeded the rate limit for concurrent queries.\"\n"
            + "}";
    HttpResponseException.Builder httpBuilder =
        new HttpResponseException.Builder(403, "Forbidden", new HttpHeaders())
            .setMessage(
                "403 Forbidden\nPOST https://bigquery.googleapis.com/bigquery/v2/projects/p/jobs\n"
                    + content)
            .setContent(content);
    GoogleJsonError details = new GoogleJsonError();
    details.setCode(403);
    details.setMessage("Your project exceeded the rate limit for concurrent queries.");
    return new GoogleJsonResponseException(httpBuilder, details);
  }

  @Test
  void matchRegEx_matchesMultilineErrorMessagesWithUnixAndWindowsNewlines() {
    String unixMultiline =
        "403 Forbidden\n"
            + "POST https://bigquery.googleapis.com/bigquery/v2/projects/p/jobs\n"
            + "{\n"
            + "  \"message\": \"Project EXCEEDED the RATE LIMIT for this table\"\n"
            + "}";
    String windowsMultiline =
        "403 Forbidden\r\n"
            + "POST https://bigquery.googleapis.com/bigquery/v2/projects/p/jobs\r\n"
            + "Your project exceeded the rate limit";

    assertTrue(
        BigQueryRetryAlgorithm.matchRegEx(
            BigQueryErrorMessages.RetryRegExPatterns.RATE_LIMIT_EXCEEDED_REGEX, unixMultiline));
    assertTrue(
        BigQueryRetryAlgorithm.matchRegEx(
            BigQueryErrorMessages.RetryRegExPatterns.RATE_LIMIT_EXCEEDED_REGEX, windowsMultiline));
  }

  @Test
  void matchRegEx_preservesUppercaseRegexEscapes() {
    assertTrue(BigQueryRetryAlgorithm.matchRegEx(".*error\\D+rate.*", "error: rate"));
    assertFalse(BigQueryRetryAlgorithm.matchRegEx(".*error\\D+rate.*", "error123rate"));

    assertTrue(BigQueryRetryAlgorithm.matchRegEx(".*rate\\S+limit.*", "rate-limit"));
    assertFalse(BigQueryRetryAlgorithm.matchRegEx(".*rate\\S+limit.*", "rate   limit"));

    assertTrue(BigQueryRetryAlgorithm.matchRegEx(".*rate\\W+limit.*", "rate: limit"));
    assertFalse(BigQueryRetryAlgorithm.matchRegEx(".*rate\\W+limit.*", "rate_limit"));

    assertTrue(BigQueryRetryAlgorithm.matchRegEx("\\A403.*rate limit.*\\Z", "403\nrate limit"));
    assertTrue(BigQueryRetryAlgorithm.matchRegEx(".*code \\p{Digit}{3}.*", "HTTP\ncode 403 error"));
  }

  @Test
  void matchRegEx_isCaseInsensitiveForAsciiAndUnicode() {
    assertTrue(BigQueryRetryAlgorithm.matchRegEx(".*RATE LIMIT.*", "exceeded rate limit"));
    assertTrue(BigQueryRetryAlgorithm.matchRegEx(".*ÜBER.*", "quota über limit"));
  }

  @Test
  void matchRegEx_requiresFullStringMatch() {
    assertFalse(BigQueryRetryAlgorithm.matchRegEx("rate limit", "Exceeded rate limit error"));
  }

  @Test
  void matchRegEx_allowsInlineFlagOptOut() {
    assertTrue(BigQueryRetryAlgorithm.matchRegEx("(?-i).*EXACT.*", "prefix EXACT suffix"));
    assertFalse(BigQueryRetryAlgorithm.matchRegEx("(?-i).*EXACT.*", "prefix exact suffix"));
    assertFalse(BigQueryRetryAlgorithm.matchRegEx("(?-s).*rate limit.*", "403\nrate limit"));
  }

  @Test
  void matchRegEx_throwsOnNullInputs() {
    assertThrows(NullPointerException.class, () -> BigQueryRetryAlgorithm.matchRegEx(null, "msg"));
    assertThrows(NullPointerException.class, () -> BigQueryRetryAlgorithm.matchRegEx(".*", null));
  }

  @Test
  void shouldRetry_matchesMultilineThrowableAgainstRateLimitRegEx() {
    BigQueryRetryConfig config =
        BigQueryRetryConfig.newBuilder()
            .retryOnRegEx(BigQueryErrorMessages.RetryRegExPatterns.RATE_LIMIT_EXCEEDED_REGEX)
            .build();
    BigQueryRetryAlgorithm<Object> algorithm = newAlgorithm(config);
    GoogleJsonResponseException exception = newMultilineRateLimitException();
    TimedAttemptSettings firstAttempt = algorithm.createFirstAttempt(null);

    TimedAttemptSettings nextAttempt =
        algorithm.createNextAttempt(null, exception, null, firstAttempt);
    assertNotNull(nextAttempt);
    assertTrue(algorithm.shouldRetry(null, exception, null, nextAttempt));
  }

  @Test
  void shouldRetry_matchesMultilineJobErrorResponseAgainstRegEx() {
    BigQueryRetryConfig config =
        BigQueryRetryConfig.newBuilder()
            .retryOnRegEx(BigQueryErrorMessages.RetryRegExPatterns.RATE_LIMIT_EXCEEDED_REGEX)
            .build();
    BigQueryRetryAlgorithm<Object> algorithm = newAlgorithm(config);
    Job jobResponse =
        new Job()
            .setStatus(
                new JobStatus()
                    .setErrorResult(
                        new ErrorProto()
                            .setMessage("Job failed:\nProject exceeded the rate limit")));
    TimedAttemptSettings firstAttempt = algorithm.createFirstAttempt(null);

    TimedAttemptSettings nextAttempt =
        algorithm.createNextAttempt(null, null, jobResponse, firstAttempt);
    assertNotNull(nextAttempt);
    assertTrue(algorithm.shouldRetry(null, null, jobResponse, nextAttempt));
  }

  @Test
  void shouldRetry_preservesOriginalCaseForInlineCaseSensitiveRegEx() {
    BigQueryRetryConfig config =
        BigQueryRetryConfig.newBuilder().retryOnRegEx("(?-i).*RATE_LIMIT.*").build();
    BigQueryRetryAlgorithm<Object> algorithm = newAlgorithm(config);
    TimedAttemptSettings firstAttempt = algorithm.createFirstAttempt(null);

    RuntimeException matching = new RuntimeException("line1\nRATE_LIMIT\nline3");
    TimedAttemptSettings nextAttempt =
        algorithm.createNextAttempt(null, matching, null, firstAttempt);
    assertNotNull(nextAttempt);
    assertTrue(algorithm.shouldRetry(null, matching, null, nextAttempt));

    RuntimeException nonMatching = new RuntimeException("line1\nrate_limit\nline3");
    assertNull(algorithm.createNextAttempt(null, nonMatching, null, firstAttempt));
    assertFalse(algorithm.shouldRetry(null, nonMatching, null, firstAttempt));
  }

  @Test
  void shouldRetry_handlesSubstringAndRegExUnderTurkishLocale() {
    Locale previousDefault = Locale.getDefault();
    Locale.setDefault(Locale.forLanguageTag("tr-TR"));
    try {
      BigQueryRetryConfig substringConfig =
          BigQueryRetryConfig.newBuilder()
              .retryOnMessage(BigQueryErrorMessages.RATE_LIMIT_EXCEEDED_MSG)
              .build();
      BigQueryRetryAlgorithm<Object> substringAlgorithm = newAlgorithm(substringConfig);
      RuntimeException uppercaseMsg = new RuntimeException("EXCEEDED RATE LIMITS: table");
      TimedAttemptSettings firstAttempt = substringAlgorithm.createFirstAttempt(null);
      TimedAttemptSettings nextAttempt =
          substringAlgorithm.createNextAttempt(null, uppercaseMsg, null, firstAttempt);
      assertNotNull(nextAttempt);
      assertTrue(substringAlgorithm.shouldRetry(null, uppercaseMsg, null, nextAttempt));

      BigQueryRetryConfig regexConfig =
          BigQueryRetryConfig.newBuilder()
              .retryOnRegEx(BigQueryErrorMessages.RetryRegExPatterns.RATE_LIMIT_EXCEEDED_REGEX)
              .build();
      BigQueryRetryAlgorithm<Object> regexAlgorithm = newAlgorithm(regexConfig);
      RuntimeException multilineUppercase =
          new RuntimeException("403 FORBIDDEN\nEXCEEDED THE RATE LIMIT");
      TimedAttemptSettings regexNext =
          regexAlgorithm.createNextAttempt(null, multilineUppercase, null, firstAttempt);
      assertNotNull(regexNext);
      assertTrue(regexAlgorithm.shouldRetry(null, multilineUppercase, null, regexNext));
    } finally {
      Locale.setDefault(previousDefault);
    }
  }

  @Test
  void runWithRetries_retriesMultilineGoogleJsonResponseExceptionMatchingRegEx() {
    BigQueryRetryConfig config =
        BigQueryRetryConfig.newBuilder()
            .retryOnRegEx(BigQueryErrorMessages.RetryRegExPatterns.RATE_LIMIT_EXCEEDED_REGEX)
            .build();
    AtomicInteger attempts = new AtomicInteger(0);

    String result =
        BigQueryRetryHelper.runWithRetries(
            () -> {
              if (attempts.incrementAndGet() == 1) {
                throw newMultilineRateLimitException();
              }
              return "ok";
            },
            RETRY_SETTINGS,
            NEVER_RETRY_RESULT_ALGORITHM,
            NanoClock.getDefaultClock(),
            config,
            false,
            null);

    assertEquals("ok", result);
    assertEquals(2, attempts.get());
  }
}
