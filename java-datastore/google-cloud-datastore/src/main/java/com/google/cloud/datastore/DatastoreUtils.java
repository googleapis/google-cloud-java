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
import com.google.cloud.datastore.v1.DatastoreSettings;
import com.google.common.base.Strings;
import com.google.common.net.InetAddresses;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.UnknownHostException;

@InternalApi
public class DatastoreUtils {

  private static final String DEFAULT_DATASTORE_HOSTNAME = "datastore.googleapis.com";

  public static boolean isEmulator(DatastoreOptions datastoreOptions) {
    return isLocalHost(datastoreOptions.getHost())
        || NoCredentials.getInstance().equals(datastoreOptions.getCredentials());
  }

  /**
   * Returns {@code true} if {@code host} matches the default Datastore service host for either HTTP
   * ({@code https://datastore.googleapis.com}) or gRPC ({@code datastore.googleapis.com:443}).
   */
  public static boolean isDefaultHost(String host) {
    if (Strings.isNullOrEmpty(host)) {
      return false;
    }
    String normalized = removeScheme(host);
    return DEFAULT_DATASTORE_HOSTNAME.equals(normalized)
        || DatastoreSettings.getDefaultEndpoint().equals(normalized);
  }

  public static boolean isLocalHost(String host) {
    if (Strings.isNullOrEmpty(host)) {
      return false;
    }
    String hostWithoutScheme = removeScheme(host);
    if (Strings.isNullOrEmpty(hostWithoutScheme)) {
      return false;
    }
    try {
      String hostname = new URL("http://" + hostWithoutScheme).getHost();
      if (Strings.isNullOrEmpty(hostname) || DEFAULT_DATASTORE_HOSTNAME.equals(hostname)) {
        return false;
      }
      if ("localhost".equals(hostname)) {
        return true;
      }
      if (InetAddresses.isUriInetAddress(hostname)) {
        InetAddress hostAddr = InetAddresses.forUriString(hostname);
        return hostAddr.isAnyLocalAddress() || hostAddr.isLoopbackAddress();
      }
      InetAddress hostAddr = InetAddress.getByName(hostname);
      return hostAddr.isAnyLocalAddress() || hostAddr.isLoopbackAddress();
    } catch (UnknownHostException | MalformedURLException e) {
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
