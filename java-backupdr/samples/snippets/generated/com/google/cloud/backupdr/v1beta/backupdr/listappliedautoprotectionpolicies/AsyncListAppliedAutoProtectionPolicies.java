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

// [START backupdr_v1beta_generated_BackupDR_ListAppliedAutoProtectionPolicies_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.backupdr.v1beta.AppliedAutoProtectionPolicy;
import com.google.cloud.backupdr.v1beta.BackupDRClient;
import com.google.cloud.backupdr.v1beta.ListAppliedAutoProtectionPoliciesRequest;
import com.google.cloud.backupdr.v1beta.LocationName;

public class AsyncListAppliedAutoProtectionPolicies {

  public static void main(String[] args) throws Exception {
    asyncListAppliedAutoProtectionPolicies();
  }

  public static void asyncListAppliedAutoProtectionPolicies() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (BackupDRClient backupDRClient = BackupDRClient.create()) {
      ListAppliedAutoProtectionPoliciesRequest request =
          ListAppliedAutoProtectionPoliciesRequest.newBuilder()
              .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setFilter("filter-1274492040")
              .setOrderBy("orderBy-1207110587")
              .build();
      ApiFuture<AppliedAutoProtectionPolicy> future =
          backupDRClient.listAppliedAutoProtectionPoliciesPagedCallable().futureCall(request);
      // Do something.
      for (AppliedAutoProtectionPolicy element : future.get().iterateAll()) {
        // doThingsWith(element);
      }
    }
  }
}
// [END backupdr_v1beta_generated_BackupDR_ListAppliedAutoProtectionPolicies_async]
