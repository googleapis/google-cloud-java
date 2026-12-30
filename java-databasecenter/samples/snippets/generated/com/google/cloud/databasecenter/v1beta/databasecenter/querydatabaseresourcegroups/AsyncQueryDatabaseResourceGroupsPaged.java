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

package com.google.cloud.databasecenter.v1beta.samples;

// [START databasecenter_v1beta_generated_DatabaseCenter_QueryDatabaseResourceGroups_Paged_async]
import com.google.cloud.databasecenter.v1beta.DatabaseCenterClient;
import com.google.cloud.databasecenter.v1beta.DatabaseResourceGroup;
import com.google.cloud.databasecenter.v1beta.QueryDatabaseResourceGroupsRequest;
import com.google.cloud.databasecenter.v1beta.QueryDatabaseResourceGroupsResponse;
import com.google.cloud.databasecenter.v1beta.SignalFilter;
import com.google.cloud.databasecenter.v1beta.SignalTypeGroup;
import com.google.common.base.Strings;
import java.util.ArrayList;

public class AsyncQueryDatabaseResourceGroupsPaged {

  public static void main(String[] args) throws Exception {
    asyncQueryDatabaseResourceGroupsPaged();
  }

  public static void asyncQueryDatabaseResourceGroupsPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DatabaseCenterClient databaseCenterClient = DatabaseCenterClient.create()) {
      QueryDatabaseResourceGroupsRequest request =
          QueryDatabaseResourceGroupsRequest.newBuilder()
              .setParent("parent-995424086")
              .setFilter("filter-1274492040")
              .addAllSignalTypeGroups(new ArrayList<SignalTypeGroup>())
              .addAllSignalFilters(new ArrayList<SignalFilter>())
              .setOrderBy("orderBy-1207110587")
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      while (true) {
        QueryDatabaseResourceGroupsResponse response =
            databaseCenterClient.queryDatabaseResourceGroupsCallable().call(request);
        for (DatabaseResourceGroup element : response.getResourceGroupsList()) {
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
// [END databasecenter_v1beta_generated_DatabaseCenter_QueryDatabaseResourceGroups_Paged_async]
