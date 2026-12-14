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

package com.google.cloud.saasplatform.saasservicemgmt.v1beta1.samples;

// [START saasservicemgmt_v1beta1_generated_SaasRollouts_GetRolloutKind_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.saasplatform.saasservicemgmt.v1beta1.GetRolloutKindRequest;
import com.google.cloud.saasplatform.saasservicemgmt.v1beta1.RolloutKind;
import com.google.cloud.saasplatform.saasservicemgmt.v1beta1.RolloutKindName;
import com.google.cloud.saasplatform.saasservicemgmt.v1beta1.SaasRolloutsClient;

public class AsyncGetRolloutKind {

  public static void main(String[] args) throws Exception {
    asyncGetRolloutKind();
  }

  public static void asyncGetRolloutKind() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (SaasRolloutsClient saasRolloutsClient = SaasRolloutsClient.create()) {
      GetRolloutKindRequest request =
          GetRolloutKindRequest.newBuilder()
              .setName(
                  RolloutKindName.of("[PROJECT]", "[LOCATION]", "[ROLLOUT_KIND_ID]").toString())
              .build();
      ApiFuture<RolloutKind> future =
          saasRolloutsClient.getRolloutKindCallable().futureCall(request);
      // Do something.
      RolloutKind response = future.get();
    }
  }
}
// [END saasservicemgmt_v1beta1_generated_SaasRollouts_GetRolloutKind_async]
