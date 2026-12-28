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

// [START aiplatform_v1beta1_generated_FeaturestoreService_ImportFeatureValues_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.aiplatform.v1beta1.EntityTypeName;
import com.google.cloud.aiplatform.v1beta1.FeaturestoreServiceClient;
import com.google.cloud.aiplatform.v1beta1.ImportFeatureValuesOperationMetadata;
import com.google.cloud.aiplatform.v1beta1.ImportFeatureValuesRequest;
import com.google.cloud.aiplatform.v1beta1.ImportFeatureValuesResponse;
import java.util.ArrayList;

public class AsyncImportFeatureValuesLRO {

  public static void main(String[] args) throws Exception {
    asyncImportFeatureValuesLRO();
  }

  public static void asyncImportFeatureValuesLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (FeaturestoreServiceClient featurestoreServiceClient = FeaturestoreServiceClient.create()) {
      ImportFeatureValuesRequest request =
          ImportFeatureValuesRequest.newBuilder()
              .setEntityType(
                  EntityTypeName.of("[PROJECT]", "[LOCATION]", "[FEATURESTORE]", "[ENTITY_TYPE]")
                      .toString())
              .setEntityIdField("entityIdField512670524")
              .addAllFeatureSpecs(new ArrayList<ImportFeatureValuesRequest.FeatureSpec>())
              .setDisableOnlineServing(true)
              .setWorkerCount(372044046)
              .setDisableIngestionAnalysis(true)
              .build();
      OperationFuture<ImportFeatureValuesResponse, ImportFeatureValuesOperationMetadata> future =
          featurestoreServiceClient.importFeatureValuesOperationCallable().futureCall(request);
      // Do something.
      ImportFeatureValuesResponse response = future.get();
    }
  }
}
// [END aiplatform_v1beta1_generated_FeaturestoreService_ImportFeatureValues_LRO_async]
