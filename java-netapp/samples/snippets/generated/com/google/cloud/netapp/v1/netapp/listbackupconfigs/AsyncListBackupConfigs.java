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

package com.google.cloud.netapp.v1.samples;

// [START netapp_v1_generated_NetApp_ListBackupConfigs_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.netapp.v1.ListBackupConfigsRequest;
import com.google.cloud.netapp.v1.NetAppClient;
import com.google.cloud.netapp.v1.StoragePoolName;
import com.google.cloud.netapp.v1.VolumeBackupConfig;

public class AsyncListBackupConfigs {

  public static void main(String[] args) throws Exception {
    asyncListBackupConfigs();
  }

  public static void asyncListBackupConfigs() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (NetAppClient netAppClient = NetAppClient.create()) {
      ListBackupConfigsRequest request =
          ListBackupConfigsRequest.newBuilder()
              .setParent(StoragePoolName.of("[PROJECT]", "[LOCATION]", "[STORAGE_POOL]").toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setOrderBy("orderBy-1207110587")
              .setFilter("filter-1274492040")
              .build();
      ApiFuture<VolumeBackupConfig> future =
          netAppClient.listBackupConfigsPagedCallable().futureCall(request);
      // Do something.
      for (VolumeBackupConfig element : future.get().iterateAll()) {
        // doThingsWith(element);
      }
    }
  }
}
// [END netapp_v1_generated_NetApp_ListBackupConfigs_async]
