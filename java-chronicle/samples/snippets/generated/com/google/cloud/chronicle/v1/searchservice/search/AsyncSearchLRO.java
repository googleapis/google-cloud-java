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

// [START chronicle_v1_generated_SearchService_Search_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.chronicle.v1.DataAccessScope;
import com.google.cloud.chronicle.v1.InstanceName;
import com.google.cloud.chronicle.v1.QueryDialect;
import com.google.cloud.chronicle.v1.SearchOperationMetadata;
import com.google.cloud.chronicle.v1.SearchRequest;
import com.google.cloud.chronicle.v1.SearchServiceClient;
import com.google.cloud.chronicle.v1.SearchSession;
import com.google.cloud.chronicle.v1.SimulatedDataVisibility;
import com.google.type.Interval;

public class AsyncSearchLRO {

  public static void main(String[] args) throws Exception {
    asyncSearchLRO();
  }

  public static void asyncSearchLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (SearchServiceClient searchServiceClient = SearchServiceClient.create()) {
      SearchRequest request =
          SearchRequest.newBuilder()
              .setParent(InstanceName.of("[PROJECT]", "[LOCATION]", "[INSTANCE]").toString())
              .setQuery("query107944136")
              .setTimeRange(Interval.newBuilder().build())
              .setDialect(QueryDialect.forNumber(0))
              .setDraftDataAccessScope(DataAccessScope.newBuilder().build())
              .setResultLimit(522988825)
              .setSimulatedDataVisibility(SimulatedDataVisibility.forNumber(0))
              .build();
      OperationFuture<SearchSession, SearchOperationMetadata> future =
          searchServiceClient.searchOperationCallable().futureCall(request);
      // Do something.
      SearchSession response = future.get();
    }
  }
}
// [END chronicle_v1_generated_SearchService_Search_LRO_async]
