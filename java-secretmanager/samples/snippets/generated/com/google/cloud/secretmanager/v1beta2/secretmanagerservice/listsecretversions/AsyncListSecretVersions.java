/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.secretmanager.v1beta2.samples;

// [START secretmanager_v1beta2_generated_SecretManagerService_ListSecretVersions_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.secretmanager.v1beta2.ListSecretVersionsRequest;
import com.google.cloud.secretmanager.v1beta2.SecretManagerServiceClient;
import com.google.cloud.secretmanager.v1beta2.SecretName;
import com.google.cloud.secretmanager.v1beta2.SecretVersion;

public class AsyncListSecretVersions {

  public static void main(String[] args) throws Exception {
    asyncListSecretVersions();
  }

  public static void asyncListSecretVersions() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (SecretManagerServiceClient secretManagerServiceClient =
        SecretManagerServiceClient.create()) {
      ListSecretVersionsRequest request =
          ListSecretVersionsRequest.newBuilder()
              .setParent(SecretName.ofProjectSecretName("[PROJECT]", "[SECRET]").toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setFilter("filter-1274492040")
              .build();
      ApiFuture<SecretVersion> future =
          secretManagerServiceClient.listSecretVersionsPagedCallable().futureCall(request);
      // Do something.
      for (SecretVersion element : future.get().iterateAll()) {
        // doThingsWith(element);
      }
    }
  }
}
// [END secretmanager_v1beta2_generated_SecretManagerService_ListSecretVersions_async]
