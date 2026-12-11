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

package com.google.cloud.auditmanager.v1.samples;

// [START auditmanager_v1_generated_AuditManager_ListResourceEnrollmentStatuses_Paged_async]
import com.google.cloud.auditmanager.v1.AuditManagerClient;
import com.google.cloud.auditmanager.v1.EnrollmentStatusScopeName;
import com.google.cloud.auditmanager.v1.ListResourceEnrollmentStatusesRequest;
import com.google.cloud.auditmanager.v1.ListResourceEnrollmentStatusesResponse;
import com.google.cloud.auditmanager.v1.ResourceEnrollmentStatus;
import com.google.common.base.Strings;

public class AsyncListResourceEnrollmentStatusesPaged {

  public static void main(String[] args) throws Exception {
    asyncListResourceEnrollmentStatusesPaged();
  }

  public static void asyncListResourceEnrollmentStatusesPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (AuditManagerClient auditManagerClient = AuditManagerClient.create()) {
      ListResourceEnrollmentStatusesRequest request =
          ListResourceEnrollmentStatusesRequest.newBuilder()
              .setParent(
                  EnrollmentStatusScopeName.ofOrganizationLocationName(
                          "[ORGANIZATION]", "[LOCATION]")
                      .toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      while (true) {
        ListResourceEnrollmentStatusesResponse response =
            auditManagerClient.listResourceEnrollmentStatusesCallable().call(request);
        for (ResourceEnrollmentStatus element : response.getResourceEnrollmentStatusesList()) {
          // doThingsWith(element);
        }
        String nextPageToken = response.getNextPageToken();
        if (!Strings.isNullOrEmpty(nextPageToken)) {
          request = request.toBuilder().setPageToken(nextPageToken).build();
        } else {
          break;
        }
      }
    }
  }
}
// [END auditmanager_v1_generated_AuditManager_ListResourceEnrollmentStatuses_Paged_async]
