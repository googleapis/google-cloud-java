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

package com.google.cloud.chronicle.v1.samples;

// [START chronicle_v1_generated_FindingsRefinementService_ComputeAllFindingsRefinementActivities_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.chronicle.v1.ComputeAllFindingsRefinementActivitiesRequest;
import com.google.cloud.chronicle.v1.ComputeAllFindingsRefinementActivitiesResponse;
import com.google.cloud.chronicle.v1.FindingsRefinementServiceClient;
import com.google.cloud.chronicle.v1.InstanceName;
import com.google.type.Interval;

public class AsyncComputeAllFindingsRefinementActivities {

  public static void main(String[] args) throws Exception {
    asyncComputeAllFindingsRefinementActivities();
  }

  public static void asyncComputeAllFindingsRefinementActivities() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (FindingsRefinementServiceClient findingsRefinementServiceClient =
        FindingsRefinementServiceClient.create()) {
      ComputeAllFindingsRefinementActivitiesRequest request =
          ComputeAllFindingsRefinementActivitiesRequest.newBuilder()
              .setInstance(InstanceName.of("[PROJECT]", "[LOCATION]", "[INSTANCE]").toString())
              .setInterval(Interval.newBuilder().build())
              .build();
      ApiFuture<ComputeAllFindingsRefinementActivitiesResponse> future =
          findingsRefinementServiceClient
              .computeAllFindingsRefinementActivitiesCallable()
              .futureCall(request);
      // Do something.
      ComputeAllFindingsRefinementActivitiesResponse response = future.get();
    }
  }
}
// [END chronicle_v1_generated_FindingsRefinementService_ComputeAllFindingsRefinementActivities_async]
