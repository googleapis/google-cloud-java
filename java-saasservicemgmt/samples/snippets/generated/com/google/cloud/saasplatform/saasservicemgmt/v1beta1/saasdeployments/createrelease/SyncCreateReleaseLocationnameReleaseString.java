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

// [START saasservicemgmt_v1beta1_generated_SaasDeployments_CreateRelease_LocationnameReleaseString_sync]
import com.google.cloud.saasplatform.saasservicemgmt.v1beta1.LocationName;
import com.google.cloud.saasplatform.saasservicemgmt.v1beta1.Release;
import com.google.cloud.saasplatform.saasservicemgmt.v1beta1.SaasDeploymentsClient;

public class SyncCreateReleaseLocationnameReleaseString {

  public static void main(String[] args) throws Exception {
    syncCreateReleaseLocationnameReleaseString();
  }

  public static void syncCreateReleaseLocationnameReleaseString() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (SaasDeploymentsClient saasDeploymentsClient = SaasDeploymentsClient.create()) {
      LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
      Release release = Release.newBuilder().build();
      String releaseId = "releaseId89607042";
      Release response = saasDeploymentsClient.createRelease(parent, release, releaseId);
    }
  }
}
// [END saasservicemgmt_v1beta1_generated_SaasDeployments_CreateRelease_LocationnameReleaseString_sync]
