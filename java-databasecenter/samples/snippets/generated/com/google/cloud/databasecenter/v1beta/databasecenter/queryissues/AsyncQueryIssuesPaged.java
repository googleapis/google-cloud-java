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

// [START databasecenter_v1beta_generated_DatabaseCenter_QueryIssues_Paged_async]
import com.google.cloud.databasecenter.v1beta.DatabaseCenterClient;
import com.google.cloud.databasecenter.v1beta.DatabaseResourceIssue;
import com.google.cloud.databasecenter.v1beta.QueryIssuesRequest;
import com.google.cloud.databasecenter.v1beta.QueryIssuesResponse;
import com.google.cloud.databasecenter.v1beta.SignalProductsFilters;
import com.google.common.base.Strings;
import java.util.ArrayList;

public class AsyncQueryIssuesPaged {

  public static void main(String[] args) throws Exception {
    asyncQueryIssuesPaged();
  }

  public static void asyncQueryIssuesPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DatabaseCenterClient databaseCenterClient = DatabaseCenterClient.create()) {
      QueryIssuesRequest request =
          QueryIssuesRequest.newBuilder()
              .setParent("parent-995424086")
              .setFilter("filter-1274492040")
              .addAllSignalProductsFilters(new ArrayList<SignalProductsFilters>())
              .setOrderBy("orderBy-1207110587")
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      while (true) {
        QueryIssuesResponse response = databaseCenterClient.queryIssuesCallable().call(request);
        for (DatabaseResourceIssue element : response.getResourceIssuesList()) {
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
// [END databasecenter_v1beta_generated_DatabaseCenter_QueryIssues_Paged_async]
