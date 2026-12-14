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

package com.google.cloud.geminidataanalytics.v1beta.samples;

// [START geminidataanalytics_v1beta_generated_DataChatService_QueryData_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.geminidataanalytics.v1beta.DataChatServiceClient;
import com.google.cloud.geminidataanalytics.v1beta.GenerationOptions;
import com.google.cloud.geminidataanalytics.v1beta.LocationName;
import com.google.cloud.geminidataanalytics.v1beta.QueryDataContext;
import com.google.cloud.geminidataanalytics.v1beta.QueryDataRequest;
import com.google.cloud.geminidataanalytics.v1beta.QueryDataResponse;

public class AsyncQueryData {

  public static void main(String[] args) throws Exception {
    asyncQueryData();
  }

  public static void asyncQueryData() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DataChatServiceClient dataChatServiceClient = DataChatServiceClient.create()) {
      QueryDataRequest request =
          QueryDataRequest.newBuilder()
              .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
              .setPrompt("prompt-979805852")
              .setContext(QueryDataContext.newBuilder().build())
              .setGenerationOptions(GenerationOptions.newBuilder().build())
              .build();
      ApiFuture<QueryDataResponse> future =
          dataChatServiceClient.queryDataCallable().futureCall(request);
      // Do something.
      QueryDataResponse response = future.get();
    }
  }
}
// [END geminidataanalytics_v1beta_generated_DataChatService_QueryData_async]
