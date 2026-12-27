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

package com.google.cloud.storage.spi.v1;

import com.google.api.client.http.GenericUrl;
import com.google.cloud.storage.StorageException;
import org.checkerframework.checker.nullness.qual.Nullable;

/** Validates that a resumable upload session URI matches the expected request origin. */
final class ResumableSessionUriValidator {

  static final String INVALID_LOCATION_MESSAGE =
      "Resumable upload response contained an invalid Location header";

  private ResumableSessionUriValidator() {}

  static void validate(@Nullable String location, String expectedOrigin) {
    GenericUrl locationUrl = parseUrl(location);
    GenericUrl expectedUrl = parseUrl(expectedOrigin);
    if (!sameOrigin(locationUrl, expectedUrl)) {
      throw invalidLocationException();
    }
  }

  static void validateForSignedUrl(
      @Nullable String location, String signedUrl, String endpointOrigin) {
    GenericUrl locationUrl = parseUrl(location);
    GenericUrl signedUrlOrigin = parseUrl(signedUrl);
    if (sameOrigin(locationUrl, signedUrlOrigin)) {
      return;
    }
    boolean keepsSignedUrlScheme =
        !"https".equals(signedUrlOrigin.getScheme()) || "https".equals(locationUrl.getScheme());
    if (!keepsSignedUrlScheme || !sameOrigin(locationUrl, parseUrl(endpointOrigin))) {
      throw invalidLocationException();
    }
  }

  private static GenericUrl parseUrl(@Nullable String rawUrl) {
    if (rawUrl == null || rawUrl.trim().isEmpty()) {
      throw invalidLocationException();
    }
    try {
      GenericUrl url = new GenericUrl(rawUrl);
      String scheme = url.getScheme();
      String host = url.getHost();
      if ((!"http".equals(scheme) && !"https".equals(scheme))
          || host == null
          || host.trim().isEmpty()
          || url.getUserInfo() != null) {
        throw invalidLocationException();
      }
      return url;
    } catch (IllegalArgumentException e) {
      throw invalidLocationException();
    }
  }

  private static boolean sameOrigin(GenericUrl a, GenericUrl b) {
    return a.getScheme().equals(b.getScheme())
        && effectivePort(a) == effectivePort(b)
        && a.getHost().equalsIgnoreCase(b.getHost());
  }

  private static int effectivePort(GenericUrl url) {
    int port = url.getPort();
    if (port != -1) {
      return port;
    }
    return "https".equals(url.getScheme()) ? 443 : 80;
  }

  private static StorageException invalidLocationException() {
    return new StorageException(0, INVALID_LOCATION_MESSAGE, "invalid", null);
  }
}
