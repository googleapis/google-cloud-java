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

import static com.google.cloud.datastore.DatastoreUtils.isDefaultHost;
import static com.google.cloud.datastore.DatastoreUtils.isEmulator;
import static com.google.cloud.datastore.DatastoreUtils.isLocalHost;
import static com.google.cloud.datastore.DatastoreUtils.removeScheme;
import static com.google.common.truth.Truth.assertThat;

import com.google.cloud.NoCredentials;
import com.google.cloud.datastore.v1.DatastoreSettings;
import com.google.datastore.v1.client.DatastoreFactory;
import org.junit.Test;

public class DatastoreUtilsTest {

  @Test
  public void testIsEmulator() {
    DatastoreOptions noCredsRemoteHost =
        DatastoreOptions.newBuilder()
            .setProjectId("test-project")
            .setCredentials(NoCredentials.getInstance())
            .setHost("10.10.10.10:8081")
            .build();
    assertThat(isEmulator(noCredsRemoteHost)).isTrue();
  }

  @Test
  public void testIsDefaultHost() {
    assertThat(isDefaultHost(null)).isFalse();
    assertThat(isDefaultHost("")).isFalse();
    assertThat(isDefaultHost(DatastoreUtils.DEFAULT_GRPC_DATASTORE_ENDPOINT)).isTrue();
    assertThat(isDefaultHost(DatastoreFactory.DEFAULT_HOST)).isTrue();
    assertThat(isDefaultHost("https://datastore.googleapis.com:443")).isTrue();
    assertThat(isDefaultHost("DATASTORE.GOOGLEAPIS.COM:443")).isTrue();
    assertThat(isDefaultHost("datastore.googleapis.com")).isTrue();
    assertThat(isDefaultHost("datastore.googleapis.com:8443")).isFalse();
    assertThat(isDefaultHost("custom-datastore.example.com:443")).isFalse();
    assertThat(isDefaultHost("http://localhost:8081")).isFalse();
  }

  @Test
  public void testIsLocalHost() {
    assertThat(isLocalHost(null)).isFalse();
    assertThat(isLocalHost("")).isFalse();
    assertThat(isLocalHost("http://")).isFalse();
    assertThat(isLocalHost("/path")).isFalse();
    assertThat(isLocalHost("http://localhost:9090")).isTrue();
    assertThat(isLocalHost("https://localhost:9090")).isTrue();
    assertThat(isLocalHost("127.0.0.1:8081")).isTrue();
    assertThat(isLocalHost("0.0.0.0:8081")).isTrue();
    assertThat(isLocalHost("http://[::1]:8081")).isTrue();
    assertThat(isLocalHost("10.10.10.10:9090")).isFalse();
    assertThat(isLocalHost(DatastoreSettings.getDefaultEndpoint())).isFalse();
    assertThat(isLocalHost(DatastoreFactory.DEFAULT_HOST)).isFalse();
    assertThat(isLocalHost("unresolvable.invalid:443")).isFalse();
    assertThat(isLocalHost(":::invalid")).isFalse();
  }

  @Test
  public void testRemoveScheme() {
    assertThat(removeScheme("http://localhost:9090")).isEqualTo("localhost:9090");
    assertThat(removeScheme("https://localhost:9090")).isEqualTo("localhost:9090");
    assertThat(removeScheme("https://localhost:9090")).isEqualTo("localhost:9090");
    assertThat(removeScheme("Https://localhost:9090")).isEqualTo("localhost:9090");
  }
}
