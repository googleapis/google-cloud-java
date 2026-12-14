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

package com.google.cloud.container.v1beta1.samples;

// [START container_v1beta1_generated_ClusterManager_FetchNodePoolUpgradeInfo_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.container.v1beta1.ClusterManagerClient;
import com.google.container.v1beta1.FetchNodePoolUpgradeInfoRequest;
import com.google.container.v1beta1.NodePoolUpgradeInfo;

public class AsyncFetchNodePoolUpgradeInfo {

  public static void main(String[] args) throws Exception {
    asyncFetchNodePoolUpgradeInfo();
  }

  public static void asyncFetchNodePoolUpgradeInfo() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (ClusterManagerClient clusterManagerClient = ClusterManagerClient.create()) {
      FetchNodePoolUpgradeInfoRequest request =
          FetchNodePoolUpgradeInfoRequest.newBuilder()
              .setName("name3373707")
              .setVersion("version351608024")
              .build();
      ApiFuture<NodePoolUpgradeInfo> future =
          clusterManagerClient.fetchNodePoolUpgradeInfoCallable().futureCall(request);
      // Do something.
      NodePoolUpgradeInfo response = future.get();
    }
  }
}
// [END container_v1beta1_generated_ClusterManager_FetchNodePoolUpgradeInfo_async]
