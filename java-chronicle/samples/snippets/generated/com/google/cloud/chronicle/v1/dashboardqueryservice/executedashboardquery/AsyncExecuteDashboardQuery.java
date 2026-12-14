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

package com.google.cloud.chronicle.v1.samples;

// [START chronicle_v1_generated_DashboardQueryService_ExecuteDashboardQuery_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.chronicle.v1.DashboardFilter;
import com.google.cloud.chronicle.v1.DashboardQuery;
import com.google.cloud.chronicle.v1.DashboardQueryServiceClient;
import com.google.cloud.chronicle.v1.ExecuteDashboardQueryRequest;
import com.google.cloud.chronicle.v1.ExecuteDashboardQueryResponse;
import com.google.cloud.chronicle.v1.InstanceName;
import java.util.ArrayList;

public class AsyncExecuteDashboardQuery {

  public static void main(String[] args) throws Exception {
    asyncExecuteDashboardQuery();
  }

  public static void asyncExecuteDashboardQuery() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DashboardQueryServiceClient dashboardQueryServiceClient =
        DashboardQueryServiceClient.create()) {
      ExecuteDashboardQueryRequest request =
          ExecuteDashboardQueryRequest.newBuilder()
              .setParent(InstanceName.of("[PROJECT]", "[LOCATION]", "[INSTANCE]").toString())
              .setQuery(DashboardQuery.newBuilder().build())
              .addAllFilters(new ArrayList<DashboardFilter>())
              .setClearCache(true)
              .setUsePreviousTimeRange(true)
              .build();
      ApiFuture<ExecuteDashboardQueryResponse> future =
          dashboardQueryServiceClient.executeDashboardQueryCallable().futureCall(request);
      // Do something.
      ExecuteDashboardQueryResponse response = future.get();
    }
  }
}
// [END chronicle_v1_generated_DashboardQueryService_ExecuteDashboardQuery_async]
