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

package com.google.cloud.observability.v1.samples;

// [START observability_v1_generated_Observability_CreateBucket_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.observability.v1.Bucket;
import com.google.cloud.observability.v1.CreateBucketRequest;
import com.google.cloud.observability.v1.LocationName;
import com.google.cloud.observability.v1.ObservabilityClient;
import com.google.cloud.observability.v1.OperationMetadata;

public class AsyncCreateBucketLRO {

  public static void main(String[] args) throws Exception {
    asyncCreateBucketLRO();
  }

  public static void asyncCreateBucketLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (ObservabilityClient observabilityClient = ObservabilityClient.create()) {
      CreateBucketRequest request =
          CreateBucketRequest.newBuilder()
              .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
              .setBucketId("bucketId-1603305307")
              .setBucket(Bucket.newBuilder().build())
              .build();
      OperationFuture<Bucket, OperationMetadata> future =
          observabilityClient.createBucketOperationCallable().futureCall(request);
      // Do something.
      Bucket response = future.get();
    }
  }
}
// [END observability_v1_generated_Observability_CreateBucket_LRO_async]
