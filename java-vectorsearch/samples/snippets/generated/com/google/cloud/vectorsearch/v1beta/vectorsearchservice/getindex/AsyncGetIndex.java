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

package com.google.cloud.vectorsearch.v1beta.samples;

// [START vectorsearch_v1beta_generated_VectorSearchService_GetIndex_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.vectorsearch.v1beta.GetIndexRequest;
import com.google.cloud.vectorsearch.v1beta.Index;
import com.google.cloud.vectorsearch.v1beta.IndexName;
import com.google.cloud.vectorsearch.v1beta.VectorSearchServiceClient;

public class AsyncGetIndex {

  public static void main(String[] args) throws Exception {
    asyncGetIndex();
  }

  public static void asyncGetIndex() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (VectorSearchServiceClient vectorSearchServiceClient = VectorSearchServiceClient.create()) {
      GetIndexRequest request =
          GetIndexRequest.newBuilder()
              .setName(
                  IndexName.of("[PROJECT]", "[LOCATION]", "[COLLECTION]", "[INDEX]").toString())
              .build();
      ApiFuture<Index> future = vectorSearchServiceClient.getIndexCallable().futureCall(request);
      // Do something.
      Index response = future.get();
    }
  }
}
// [END vectorsearch_v1beta_generated_VectorSearchService_GetIndex_async]
