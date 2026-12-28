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

// [START databasecenter_v1beta_generated_DatabaseCenter_QueryDatabaseResourceGroups_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.databasecenter.v1beta.DatabaseCenterClient;
import com.google.cloud.databasecenter.v1beta.DatabaseResourceGroup;
import com.google.cloud.databasecenter.v1beta.QueryDatabaseResourceGroupsRequest;
import com.google.cloud.databasecenter.v1beta.SignalFilter;
import com.google.cloud.databasecenter.v1beta.SignalTypeGroup;
import java.util.ArrayList;

public class AsyncQueryDatabaseResourceGroups {

  public static void main(String[] args) throws Exception {
    asyncQueryDatabaseResourceGroups();
  }

  public static void asyncQueryDatabaseResourceGroups() throws Exception {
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
      ApiFuture<DatabaseResourceGroup> future =
          databaseCenterClient.queryDatabaseResourceGroupsPagedCallable().futureCall(request);
      // Do something.
      for (DatabaseResourceGroup element : future.get().iterateAll()) {
        // doThingsWith(element);
      }
    }
  }
}
// [END databasecenter_v1beta_generated_DatabaseCenter_QueryDatabaseResourceGroups_async]
