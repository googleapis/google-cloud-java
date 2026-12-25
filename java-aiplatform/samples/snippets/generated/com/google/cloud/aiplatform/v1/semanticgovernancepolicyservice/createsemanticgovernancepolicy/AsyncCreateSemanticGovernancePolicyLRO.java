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

package com.google.cloud.aiplatform.v1.samples;

// [START aiplatform_v1_generated_SemanticGovernancePolicyService_CreateSemanticGovernancePolicy_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyOperationMetadata;
import com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyRequest;
import com.google.cloud.aiplatform.v1.LocationName;
import com.google.cloud.aiplatform.v1.SemanticGovernancePolicy;
import com.google.cloud.aiplatform.v1.SemanticGovernancePolicyServiceClient;

public class AsyncCreateSemanticGovernancePolicyLRO {

  public static void main(String[] args) throws Exception {
    asyncCreateSemanticGovernancePolicyLRO();
  }

  public static void asyncCreateSemanticGovernancePolicyLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (SemanticGovernancePolicyServiceClient semanticGovernancePolicyServiceClient =
        SemanticGovernancePolicyServiceClient.create()) {
      CreateSemanticGovernancePolicyRequest request =
          CreateSemanticGovernancePolicyRequest.newBuilder()
              .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
              .setSemanticGovernancePolicy(SemanticGovernancePolicy.newBuilder().build())
              .setSemanticGovernancePolicyId("semanticGovernancePolicyId1855395413")
              .setIgnoreConflicts(true)
              .build();
      OperationFuture<SemanticGovernancePolicy, CreateSemanticGovernancePolicyOperationMetadata>
          future =
              semanticGovernancePolicyServiceClient
                  .createSemanticGovernancePolicyOperationCallable()
                  .futureCall(request);
      // Do something.
      SemanticGovernancePolicy response = future.get();
    }
  }
}
// [END aiplatform_v1_generated_SemanticGovernancePolicyService_CreateSemanticGovernancePolicy_LRO_async]
