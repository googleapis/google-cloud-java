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

// [START geminidataanalytics_v1beta_generated_DataAgentService_SetAgentOpsObservability_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.geminidataanalytics.v1beta.DataAgentServiceClient;
import com.google.cloud.geminidataanalytics.v1beta.LocationName;
import com.google.cloud.geminidataanalytics.v1beta.SetAgentOpsObservabilityMetadata;
import com.google.cloud.geminidataanalytics.v1beta.SetAgentOpsObservabilityRequest;
import com.google.cloud.geminidataanalytics.v1beta.SetAgentOpsObservabilityResponse;
import com.google.protobuf.FieldMask;

public class AsyncSetAgentOpsObservabilityLRO {

  public static void main(String[] args) throws Exception {
    asyncSetAgentOpsObservabilityLRO();
  }

  public static void asyncSetAgentOpsObservabilityLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DataAgentServiceClient dataAgentServiceClient = DataAgentServiceClient.create()) {
      SetAgentOpsObservabilityRequest request =
          SetAgentOpsObservabilityRequest.newBuilder()
              .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
              .setTelemetryEnabled(true)
              .setDataSourceType("dataSourceType-1241406145")
              .setBqaaEnabled(true)
              .setUpdateMask(FieldMask.newBuilder().build())
              .build();
      OperationFuture<SetAgentOpsObservabilityResponse, SetAgentOpsObservabilityMetadata> future =
          dataAgentServiceClient.setAgentOpsObservabilityOperationCallable().futureCall(request);
      // Do something.
      SetAgentOpsObservabilityResponse response = future.get();
    }
  }
}
// [END geminidataanalytics_v1beta_generated_DataAgentService_SetAgentOpsObservability_LRO_async]
