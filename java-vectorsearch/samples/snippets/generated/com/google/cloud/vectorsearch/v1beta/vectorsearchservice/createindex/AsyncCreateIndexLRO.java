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

// [START vectorsearch_v1beta_generated_VectorSearchService_CreateIndex_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.vectorsearch.v1beta.CollectionName;
import com.google.cloud.vectorsearch.v1beta.CreateIndexRequest;
import com.google.cloud.vectorsearch.v1beta.Index;
import com.google.cloud.vectorsearch.v1beta.OperationMetadata;
import com.google.cloud.vectorsearch.v1beta.VectorSearchServiceClient;

public class AsyncCreateIndexLRO {

  public static void main(String[] args) throws Exception {
    asyncCreateIndexLRO();
  }

  public static void asyncCreateIndexLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (VectorSearchServiceClient vectorSearchServiceClient = VectorSearchServiceClient.create()) {
      CreateIndexRequest request =
          CreateIndexRequest.newBuilder()
              .setParent(CollectionName.of("[PROJECT]", "[LOCATION]", "[COLLECTION]").toString())
              .setIndexId("indexId1943291277")
              .setIndex(Index.newBuilder().build())
              .setRequestId("requestId693933066")
              .build();
      OperationFuture<Index, OperationMetadata> future =
          vectorSearchServiceClient.createIndexOperationCallable().futureCall(request);
      // Do something.
      Index response = future.get();
    }
  }
}
// [END vectorsearch_v1beta_generated_VectorSearchService_CreateIndex_LRO_async]
