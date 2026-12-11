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

// [START aiplatform_v1beta1_generated_ModelGardenService_CheckPublisherModelEulaAcceptance_ProjectnamePublishermodelname_sync]
import com.google.cloud.aiplatform.v1beta1.ModelGardenServiceClient;
import com.google.cloud.aiplatform.v1beta1.ProjectName;
import com.google.cloud.aiplatform.v1beta1.PublisherModelEulaAcceptance;
import com.google.cloud.aiplatform.v1beta1.PublisherModelName;

public class SyncCheckPublisherModelEulaAcceptanceProjectnamePublishermodelname {

  public static void main(String[] args) throws Exception {
    syncCheckPublisherModelEulaAcceptanceProjectnamePublishermodelname();
  }

  public static void syncCheckPublisherModelEulaAcceptanceProjectnamePublishermodelname()
      throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (ModelGardenServiceClient modelGardenServiceClient = ModelGardenServiceClient.create()) {
      ProjectName parent = ProjectName.of("[PROJECT]");
      PublisherModelName publisherModel = PublisherModelName.of("[PUBLISHER]", "[MODEL]");
      PublisherModelEulaAcceptance response =
          modelGardenServiceClient.checkPublisherModelEulaAcceptance(parent, publisherModel);
    }
  }
}
// [END aiplatform_v1beta1_generated_ModelGardenService_CheckPublisherModelEulaAcceptance_ProjectnamePublishermodelname_sync]
