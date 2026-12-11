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

package com.google.cloud.aiplatform.v1beta1.samples;

// [START aiplatform_v1beta1_generated_FeatureRegistryService_CreateFeatureMonitor_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.aiplatform.v1beta1.CreateFeatureMonitorOperationMetadata;
import com.google.cloud.aiplatform.v1beta1.CreateFeatureMonitorRequest;
import com.google.cloud.aiplatform.v1beta1.FeatureGroupName;
import com.google.cloud.aiplatform.v1beta1.FeatureMonitor;
import com.google.cloud.aiplatform.v1beta1.FeatureRegistryServiceClient;

public class AsyncCreateFeatureMonitorLRO {

  public static void main(String[] args) throws Exception {
    asyncCreateFeatureMonitorLRO();
  }

  public static void asyncCreateFeatureMonitorLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (FeatureRegistryServiceClient featureRegistryServiceClient =
        FeatureRegistryServiceClient.create()) {
      CreateFeatureMonitorRequest request =
          CreateFeatureMonitorRequest.newBuilder()
              .setParent(
                  FeatureGroupName.of("[PROJECT]", "[LOCATION]", "[FEATURE_GROUP]").toString())
              .setFeatureMonitor(FeatureMonitor.newBuilder().build())
              .setFeatureMonitorId("featureMonitorId1191342527")
              .build();
      OperationFuture<FeatureMonitor, CreateFeatureMonitorOperationMetadata> future =
          featureRegistryServiceClient.createFeatureMonitorOperationCallable().futureCall(request);
      // Do something.
      FeatureMonitor response = future.get();
    }
  }
}
// [END aiplatform_v1beta1_generated_FeatureRegistryService_CreateFeatureMonitor_LRO_async]
