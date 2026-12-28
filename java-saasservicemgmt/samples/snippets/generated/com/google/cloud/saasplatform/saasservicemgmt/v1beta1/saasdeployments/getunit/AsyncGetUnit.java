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

// [START saasservicemgmt_v1beta1_generated_SaasDeployments_GetUnit_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.saasplatform.saasservicemgmt.v1beta1.GetUnitRequest;
import com.google.cloud.saasplatform.saasservicemgmt.v1beta1.SaasDeploymentsClient;
import com.google.cloud.saasplatform.saasservicemgmt.v1beta1.Unit;
import com.google.cloud.saasplatform.saasservicemgmt.v1beta1.UnitName;

public class AsyncGetUnit {

  public static void main(String[] args) throws Exception {
    asyncGetUnit();
  }

  public static void asyncGetUnit() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (SaasDeploymentsClient saasDeploymentsClient = SaasDeploymentsClient.create()) {
      GetUnitRequest request =
          GetUnitRequest.newBuilder()
              .setName(UnitName.of("[PROJECT]", "[LOCATION]", "[UNIT]").toString())
              .build();
      ApiFuture<Unit> future = saasDeploymentsClient.getUnitCallable().futureCall(request);
      // Do something.
      Unit response = future.get();
    }
  }
}
// [END saasservicemgmt_v1beta1_generated_SaasDeployments_GetUnit_async]
