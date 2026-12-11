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

package com.google.cloud.visionai.v1.samples;

// [START visionai_v1_generated_AppPlatform_UpdateApplicationStreamInput_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.visionai.v1.AppPlatformClient;
import com.google.cloud.visionai.v1.ApplicationName;
import com.google.cloud.visionai.v1.ApplicationStreamInput;
import com.google.cloud.visionai.v1.UpdateApplicationStreamInputRequest;
import com.google.longrunning.Operation;
import java.util.ArrayList;

public class AsyncUpdateApplicationStreamInput {

  public static void main(String[] args) throws Exception {
    asyncUpdateApplicationStreamInput();
  }

  public static void asyncUpdateApplicationStreamInput() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (AppPlatformClient appPlatformClient = AppPlatformClient.create()) {
      UpdateApplicationStreamInputRequest request =
          UpdateApplicationStreamInputRequest.newBuilder()
              .setName(ApplicationName.of("[PROJECT]", "[LOCATION]", "[APPLICATION]").toString())
              .addAllApplicationStreamInputs(new ArrayList<ApplicationStreamInput>())
              .setRequestId("requestId693933066")
              .setAllowMissing(true)
              .build();
      ApiFuture<Operation> future =
          appPlatformClient.updateApplicationStreamInputCallable().futureCall(request);
      // Do something.
      Operation response = future.get();
    }
  }
}
// [END visionai_v1_generated_AppPlatform_UpdateApplicationStreamInput_async]
