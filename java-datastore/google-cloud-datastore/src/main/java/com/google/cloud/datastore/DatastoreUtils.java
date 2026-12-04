/*
 * Copyright 2023 Google LLC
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

package com.google.cloud.datastore;

import com.google.api.core.InternalApi;
import com.google.cloud.NoCredentials;
import com.google.common.base.Strings;
import com.google.common.net.InetAddresses;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.UnknownHostException;

@InternalApi
public class DatastoreUtils {

  private static final String DEFAULT_DATASTORE_HOSTNAME = "datastore.googleapis.com";
  // Default gRPC endpoint kept as a constant to avoid depending on the obsolete
  // DatastoreStubSettings.getDefaultEndpoint().
  public static final String DEFAULT_GRPC_DATASTORE_ENDPOINT = DEFAULT_DATASTORE_HOSTNAME + ":443";

  public static boolean isEmulator(DatastoreOptions datastoreOptions) {
    // Short-circuit on NoCredentials before inspecting the host to avoid URL parsing or DNS
    // lookups when credentials already indicate an emulator.
    return NoCredentials.getInstance().equals(datastoreOptions.getCredentials())
        || isLocalHost(datastoreOptions.getHost());
  }

  /**
   * Returns {@code true} if {@code host} matches the default Datastore service host for either HTTP
   * ({@code https://datastore.googleapis.com}) or gRPC ({@code datastore.googleapis.com:443}).
   *
   * <p>Recognizing both transport defaults allows transport switches via {@code toBuilder()} and
   * custom universe-domain endpoint resolution to distinguish default hosts from explicit custom
   * host overrides.
   */
  public static boolean isDefaultHost(String host) {
    if (Strings.isNullOrEmpty(host)) {
      return false;
    }
    // removeScheme() lowercases the input before stripping http:// or https://.
    String normalized = removeScheme(host);
    return DEFAULT_DATASTORE_HOSTNAME.equals(normalized)
        || DEFAULT_GRPC_DATASTORE_ENDPOINT.equals(normalized);
  }

  public static boolean isLocalHost(String host) {
    if (Strings.isNullOrEmpty(host)) {
      return false;
    }
    try {
      String normalizedHost = "http://" + removeScheme(host);
      String hostname = new URL(normalizedHost).getHost();
      // Short-circuit the default Datastore host before DNS resolution so default clients in
      // air-gapped or non-default-universe networks never look up datastore.googleapis.com.
      if (Strings.isNullOrEmpty(hostname) || DEFAULT_DATASTORE_HOSTNAME.equals(hostname)) {
        return false;
      }
      // Avoid DNS lookups for literal "localhost" and numeric IPv4/IPv6 addresses (e.g., 127.0.0.1,
      // 0.0.0.0, [::1]).
      if ("localhost".equals(hostname)) {
        return true;
      }
      if (InetAddresses.isUriInetAddress(hostname)) {
        InetAddress hostAddr = InetAddresses.forUriString(hostname);
        return hostAddr.isAnyLocalAddress() || hostAddr.isLoopbackAddress();
      }
      // Fall back to DNS for custom local aliases (e.g., /etc/hosts entries mapped to loopback).
      InetAddress hostAddr = InetAddress.getByName(hostname);
      return hostAddr.isAnyLocalAddress() || hostAddr.isLoopbackAddress();
    } catch (UnknownHostException | MalformedURLException e) {
      // Unresolvable or malformed hosts are not local emulators; fail open to non-emulator mode
      // instead of crashing client initialization in air-gapped networks.
      return false;
    }
  }

  public static String removeScheme(String url) {
    if (url != null) {
      url = url.toLowerCase();
      if (url.startsWith("https://")) {
        return url.substring("https://".length());
      } else if (url.startsWith("http://")) {
        return url.substring("http://".length());
      }
    }
    return url;
  }
}
