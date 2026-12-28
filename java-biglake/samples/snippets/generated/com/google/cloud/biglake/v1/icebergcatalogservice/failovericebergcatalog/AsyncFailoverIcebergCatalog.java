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

package com.google.cloud.biglake.v1.samples;

// [START biglake_v1_generated_IcebergCatalogService_FailoverIcebergCatalog_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.biglake.v1.FailoverIcebergCatalogRequest;
import com.google.cloud.biglake.v1.FailoverIcebergCatalogResponse;
import com.google.cloud.biglake.v1.IcebergCatalogServiceClient;
import com.google.protobuf.Timestamp;

public class AsyncFailoverIcebergCatalog {

  public static void main(String[] args) throws Exception {
    asyncFailoverIcebergCatalog();
  }

  public static void asyncFailoverIcebergCatalog() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (IcebergCatalogServiceClient icebergCatalogServiceClient =
        IcebergCatalogServiceClient.create()) {
      FailoverIcebergCatalogRequest request =
          FailoverIcebergCatalogRequest.newBuilder()
              .setName("name3373707")
              .setPrimaryReplica("primaryReplica-389090218")
              .setValidateOnly(true)
              .setConditionalFailoverReplicationTime(Timestamp.newBuilder().build())
              .build();
      ApiFuture<FailoverIcebergCatalogResponse> future =
          icebergCatalogServiceClient.failoverIcebergCatalogCallable().futureCall(request);
      // Do something.
      FailoverIcebergCatalogResponse response = future.get();
    }
  }
}
// [END biglake_v1_generated_IcebergCatalogService_FailoverIcebergCatalog_async]
