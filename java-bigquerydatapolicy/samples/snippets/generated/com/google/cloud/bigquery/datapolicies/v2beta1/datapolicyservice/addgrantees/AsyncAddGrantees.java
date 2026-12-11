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

package com.google.cloud.bigquery.datapolicies.v2beta1.samples;

// [START bigquerydatapolicy_v2beta1_generated_DataPolicyService_AddGrantees_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.bigquery.datapolicies.v2beta1.AddGranteesRequest;
import com.google.cloud.bigquery.datapolicies.v2beta1.DataPolicy;
import com.google.cloud.bigquery.datapolicies.v2beta1.DataPolicyName;
import com.google.cloud.bigquery.datapolicies.v2beta1.DataPolicyServiceClient;
import java.util.ArrayList;

public class AsyncAddGrantees {

  public static void main(String[] args) throws Exception {
    asyncAddGrantees();
  }

  public static void asyncAddGrantees() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DataPolicyServiceClient dataPolicyServiceClient = DataPolicyServiceClient.create()) {
      AddGranteesRequest request =
          AddGranteesRequest.newBuilder()
              .setDataPolicy(
                  DataPolicyName.of("[PROJECT]", "[LOCATION]", "[DATA_POLICY]").toString())
              .addAllGrantees(new ArrayList<String>())
              .build();
      ApiFuture<DataPolicy> future =
          dataPolicyServiceClient.addGranteesCallable().futureCall(request);
      // Do something.
      DataPolicy response = future.get();
    }
  }
}
// [END bigquerydatapolicy_v2beta1_generated_DataPolicyService_AddGrantees_async]
