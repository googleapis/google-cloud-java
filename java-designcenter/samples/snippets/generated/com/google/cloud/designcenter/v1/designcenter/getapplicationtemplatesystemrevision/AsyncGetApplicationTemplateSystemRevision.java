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

package com.google.cloud.designcenter.v1.samples;

// [START designcenter_v1_generated_DesignCenter_GetApplicationTemplateSystemRevision_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.designcenter.v1.ApplicationTemplateSystemRevision;
import com.google.cloud.designcenter.v1.ApplicationTemplateSystemRevisionName;
import com.google.cloud.designcenter.v1.DesignCenterClient;
import com.google.cloud.designcenter.v1.GetApplicationTemplateSystemRevisionRequest;

public class AsyncGetApplicationTemplateSystemRevision {

  public static void main(String[] args) throws Exception {
    asyncGetApplicationTemplateSystemRevision();
  }

  public static void asyncGetApplicationTemplateSystemRevision() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DesignCenterClient designCenterClient = DesignCenterClient.create()) {
      GetApplicationTemplateSystemRevisionRequest request =
          GetApplicationTemplateSystemRevisionRequest.newBuilder()
              .setName(
                  ApplicationTemplateSystemRevisionName.of(
                          "[PROJECT]",
                          "[LOCATION]",
                          "[SPACE]",
                          "[APPLICATION_TEMPLATE]",
                          "[SYSTEM_REVISION]")
                      .toString())
              .build();
      ApiFuture<ApplicationTemplateSystemRevision> future =
          designCenterClient.getApplicationTemplateSystemRevisionCallable().futureCall(request);
      // Do something.
      ApplicationTemplateSystemRevision response = future.get();
    }
  }
}
// [END designcenter_v1_generated_DesignCenter_GetApplicationTemplateSystemRevision_async]
