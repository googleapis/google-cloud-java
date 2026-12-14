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

package com.google.cloud.apihub.v1.samples;

// [START apihub_v1_generated_HostProjectRegistrationService_ListHostProjectRegistrations_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.apihub.v1.HostProjectRegistration;
import com.google.cloud.apihub.v1.HostProjectRegistrationServiceClient;
import com.google.cloud.apihub.v1.ListHostProjectRegistrationsRequest;
import com.google.cloud.apihub.v1.LocationName;

public class AsyncListHostProjectRegistrations {

  public static void main(String[] args) throws Exception {
    asyncListHostProjectRegistrations();
  }

  public static void asyncListHostProjectRegistrations() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (HostProjectRegistrationServiceClient hostProjectRegistrationServiceClient =
        HostProjectRegistrationServiceClient.create()) {
      ListHostProjectRegistrationsRequest request =
          ListHostProjectRegistrationsRequest.newBuilder()
              .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setFilter("filter-1274492040")
              .setOrderBy("orderBy-1207110587")
              .build();
      ApiFuture<HostProjectRegistration> future =
          hostProjectRegistrationServiceClient
              .listHostProjectRegistrationsPagedCallable()
              .futureCall(request);
      // Do something.
      for (HostProjectRegistration element : future.get().iterateAll()) {
        // doThingsWith(element);
      }
    }
  }
}
// [END apihub_v1_generated_HostProjectRegistrationService_ListHostProjectRegistrations_async]
