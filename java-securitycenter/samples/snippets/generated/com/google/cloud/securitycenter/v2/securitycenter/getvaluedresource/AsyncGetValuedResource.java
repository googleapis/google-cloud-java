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

package com.google.cloud.securitycenter.v2.samples;

// [START securitycenter_v2_generated_SecurityCenter_GetValuedResource_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.securitycenter.v2.GetValuedResourceRequest;
import com.google.cloud.securitycenter.v2.SecurityCenterClient;
import com.google.cloud.securitycenter.v2.ValuedResource;
import com.google.cloud.securitycenter.v2.ValuedResourceName;

public class AsyncGetValuedResource {

  public static void main(String[] args) throws Exception {
    asyncGetValuedResource();
  }

  public static void asyncGetValuedResource() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (SecurityCenterClient securityCenterClient = SecurityCenterClient.create()) {
      GetValuedResourceRequest request =
          GetValuedResourceRequest.newBuilder()
              .setName(
                  ValuedResourceName.ofOrganizationSimulationValuedResourceName(
                          "[ORGANIZATION]", "[SIMULATION]", "[VALUED_RESOURCE]")
                      .toString())
              .build();
      ApiFuture<ValuedResource> future =
          securityCenterClient.getValuedResourceCallable().futureCall(request);
      // Do something.
      ValuedResource response = future.get();
    }
  }
}
// [END securitycenter_v2_generated_SecurityCenter_GetValuedResource_async]
