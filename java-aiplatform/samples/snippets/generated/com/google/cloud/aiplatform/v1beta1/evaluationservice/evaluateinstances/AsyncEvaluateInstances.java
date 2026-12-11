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

// [START aiplatform_v1beta1_generated_EvaluationService_EvaluateInstances_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.aiplatform.v1beta1.AutoraterConfig;
import com.google.cloud.aiplatform.v1beta1.EvaluateInstancesRequest;
import com.google.cloud.aiplatform.v1beta1.EvaluateInstancesResponse;
import com.google.cloud.aiplatform.v1beta1.EvaluationInstance;
import com.google.cloud.aiplatform.v1beta1.EvaluationServiceClient;
import com.google.cloud.aiplatform.v1beta1.LocationName;
import com.google.cloud.aiplatform.v1beta1.Metric;
import com.google.cloud.aiplatform.v1beta1.MetricSource;
import java.util.ArrayList;

public class AsyncEvaluateInstances {

  public static void main(String[] args) throws Exception {
    asyncEvaluateInstances();
  }

  public static void asyncEvaluateInstances() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (EvaluationServiceClient evaluationServiceClient = EvaluationServiceClient.create()) {
      EvaluateInstancesRequest request =
          EvaluateInstancesRequest.newBuilder()
              .setLocation(LocationName.of("[PROJECT]", "[LOCATION]").toString())
              .addAllMetrics(new ArrayList<Metric>())
              .addAllMetricSources(new ArrayList<MetricSource>())
              .setInstance(EvaluationInstance.newBuilder().build())
              .setAutoraterConfig(AutoraterConfig.newBuilder().build())
              .build();
      ApiFuture<EvaluateInstancesResponse> future =
          evaluationServiceClient.evaluateInstancesCallable().futureCall(request);
      // Do something.
      EvaluateInstancesResponse response = future.get();
    }
  }
}
// [END aiplatform_v1beta1_generated_EvaluationService_EvaluateInstances_async]
