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

package com.google.cloud.run.v2.samples;

// [START run_v2_generated_Builds_SubmitBuild_async]
import com.google.api.LaunchStage;
import com.google.api.core.ApiFuture;
import com.google.cloud.run.v2.BuildWorkerPoolName;
import com.google.cloud.run.v2.BuildsClient;
import com.google.cloud.run.v2.SubmitBuildRequest;
import com.google.cloud.run.v2.SubmitBuildResponse;
import java.util.ArrayList;

public class AsyncSubmitBuild {

  public static void main(String[] args) throws Exception {
    asyncSubmitBuild();
  }

  public static void asyncSubmitBuild() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (BuildsClient buildsClient = BuildsClient.create()) {
      SubmitBuildRequest request =
          SubmitBuildRequest.newBuilder()
              .setParent("parent-995424086")
              .setImageUri("imageUri-859610607")
              .setServiceAccount("serviceAccount1079137720")
              .setWorkerPool(
                  BuildWorkerPoolName.of("[PROJECT]", "[LOCATION]", "[WORKER_POOL]").toString())
              .addAllTags(new ArrayList<String>())
              .setMachineType("machineType-218117087")
              .setReleaseTrack(LaunchStage.forNumber(0))
              .setClient("client-1357712437")
              .build();
      ApiFuture<SubmitBuildResponse> future =
          buildsClient.submitBuildCallable().futureCall(request);
      // Do something.
      SubmitBuildResponse response = future.get();
    }
  }
}
// [END run_v2_generated_Builds_SubmitBuild_async]
