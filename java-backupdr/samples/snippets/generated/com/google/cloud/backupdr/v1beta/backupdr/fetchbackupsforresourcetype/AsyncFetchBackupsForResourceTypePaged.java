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

package com.google.cloud.backupdr.v1beta.samples;

// [START backupdr_v1beta_generated_BackupDR_FetchBackupsForResourceType_Paged_async]
import com.google.cloud.backupdr.v1beta.Backup;
import com.google.cloud.backupdr.v1beta.BackupDRClient;
import com.google.cloud.backupdr.v1beta.BackupView;
import com.google.cloud.backupdr.v1beta.DataSourceName;
import com.google.cloud.backupdr.v1beta.FetchBackupsForResourceTypeRequest;
import com.google.cloud.backupdr.v1beta.FetchBackupsForResourceTypeResponse;
import com.google.common.base.Strings;

public class AsyncFetchBackupsForResourceTypePaged {

  public static void main(String[] args) throws Exception {
    asyncFetchBackupsForResourceTypePaged();
  }

  public static void asyncFetchBackupsForResourceTypePaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (BackupDRClient backupDRClient = BackupDRClient.create()) {
      FetchBackupsForResourceTypeRequest request =
          FetchBackupsForResourceTypeRequest.newBuilder()
              .setParent(
                  DataSourceName.of("[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]")
                      .toString())
              .setResourceType("resourceType-384364440")
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setFilter("filter-1274492040")
              .setOrderBy("orderBy-1207110587")
              .setView(BackupView.forNumber(0))
              .build();
      while (true) {
        FetchBackupsForResourceTypeResponse response =
            backupDRClient.fetchBackupsForResourceTypeCallable().call(request);
        for (Backup element : response.getBackupsList()) {
          // doThingsWith(element);
        }
        String nextPageToken = response.getNextPageToken();
        if (!Strings.isNullOrEmpty(nextPageToken)) {
          request = request.toBuilder().setPageToken(nextPageToken).build();
        } else {
          break;
        }
      }
    }
  }
}
// [END backupdr_v1beta_generated_BackupDR_FetchBackupsForResourceType_Paged_async]
