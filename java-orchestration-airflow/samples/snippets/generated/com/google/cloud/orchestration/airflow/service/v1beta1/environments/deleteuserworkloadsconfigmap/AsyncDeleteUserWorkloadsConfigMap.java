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

package com.google.cloud.orchestration.airflow.service.v1beta1.samples;

// [START composer_v1beta1_generated_Environments_DeleteUserWorkloadsConfigMap_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.orchestration.airflow.service.v1beta1.DeleteUserWorkloadsConfigMapRequest;
import com.google.cloud.orchestration.airflow.service.v1beta1.EnvironmentsClient;
import com.google.cloud.orchestration.airflow.service.v1beta1.UserWorkloadsConfigMapName;
import com.google.protobuf.Empty;

public class AsyncDeleteUserWorkloadsConfigMap {

  public static void main(String[] args) throws Exception {
    asyncDeleteUserWorkloadsConfigMap();
  }

  public static void asyncDeleteUserWorkloadsConfigMap() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (EnvironmentsClient environmentsClient = EnvironmentsClient.create()) {
      DeleteUserWorkloadsConfigMapRequest request =
          DeleteUserWorkloadsConfigMapRequest.newBuilder()
              .setName(
                  UserWorkloadsConfigMapName.of(
                          "[PROJECT]", "[LOCATION]", "[ENVIRONMENT]", "[USER_WORKLOADS_CONFIG_MAP]")
                      .toString())
              .build();
      ApiFuture<Empty> future =
          environmentsClient.deleteUserWorkloadsConfigMapCallable().futureCall(request);
      // Do something.
      future.get();
    }
  }
}
// [END composer_v1beta1_generated_Environments_DeleteUserWorkloadsConfigMap_async]
