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

package com.google.cloud.baremetalsolution.v2.samples;

// [START baremetalsolution_v2_generated_BareMetalSolution_RestoreVolumeSnapshot_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.baremetalsolution.v2.BareMetalSolutionClient;
import com.google.cloud.baremetalsolution.v2.OperationMetadata;
import com.google.cloud.baremetalsolution.v2.RestoreVolumeSnapshotRequest;
import com.google.cloud.baremetalsolution.v2.VolumeSnapshot;
import com.google.cloud.baremetalsolution.v2.VolumeSnapshotName;

public class AsyncRestoreVolumeSnapshotLRO {

  public static void main(String[] args) throws Exception {
    asyncRestoreVolumeSnapshotLRO();
  }

  public static void asyncRestoreVolumeSnapshotLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (BareMetalSolutionClient bareMetalSolutionClient = BareMetalSolutionClient.create()) {
      RestoreVolumeSnapshotRequest request =
          RestoreVolumeSnapshotRequest.newBuilder()
              .setVolumeSnapshot(
                  VolumeSnapshotName.of("[PROJECT]", "[LOCATION]", "[VOLUME]", "[SNAPSHOT]")
                      .toString())
              .build();
      OperationFuture<VolumeSnapshot, OperationMetadata> future =
          bareMetalSolutionClient.restoreVolumeSnapshotOperationCallable().futureCall(request);
      // Do something.
      VolumeSnapshot response = future.get();
    }
  }
}
// [END baremetalsolution_v2_generated_BareMetalSolution_RestoreVolumeSnapshot_LRO_async]
