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

package com.google.cloud.networkconnectivity.v1.samples;

// [START networkconnectivity_v1_generated_CrossNetworkAutomationService_CreateServiceConnectionToken_LocationnameServiceconnectiontokenString_sync]
import com.google.cloud.networkconnectivity.v1.CrossNetworkAutomationServiceClient;
import com.google.cloud.networkconnectivity.v1.LocationName;
import com.google.cloud.networkconnectivity.v1.ServiceConnectionToken;

public class SyncCreateServiceConnectionTokenLocationnameServiceconnectiontokenString {

  public static void main(String[] args) throws Exception {
    syncCreateServiceConnectionTokenLocationnameServiceconnectiontokenString();
  }

  public static void syncCreateServiceConnectionTokenLocationnameServiceconnectiontokenString()
      throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (CrossNetworkAutomationServiceClient crossNetworkAutomationServiceClient =
        CrossNetworkAutomationServiceClient.create()) {
      LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
      ServiceConnectionToken serviceConnectionToken = ServiceConnectionToken.newBuilder().build();
      String serviceConnectionTokenId = "serviceConnectionTokenId-1526102527";
      ServiceConnectionToken response =
          crossNetworkAutomationServiceClient
              .createServiceConnectionTokenAsync(
                  parent, serviceConnectionToken, serviceConnectionTokenId)
              .get();
    }
  }
}
// [END networkconnectivity_v1_generated_CrossNetworkAutomationService_CreateServiceConnectionToken_LocationnameServiceconnectiontokenString_sync]
