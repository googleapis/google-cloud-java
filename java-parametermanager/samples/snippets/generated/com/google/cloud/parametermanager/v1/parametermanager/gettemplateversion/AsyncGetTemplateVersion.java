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

package com.google.cloud.parametermanager.v1.samples;

// [START parametermanager_v1_generated_ParameterManager_GetTemplateVersion_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.parametermanager.v1.GetTemplateVersionRequest;
import com.google.cloud.parametermanager.v1.ParameterManagerClient;
import com.google.cloud.parametermanager.v1.TemplateVersion;
import com.google.cloud.parametermanager.v1.TemplateVersionName;
import com.google.cloud.parametermanager.v1.View;

public class AsyncGetTemplateVersion {

  public static void main(String[] args) throws Exception {
    asyncGetTemplateVersion();
  }

  public static void asyncGetTemplateVersion() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (ParameterManagerClient parameterManagerClient = ParameterManagerClient.create()) {
      GetTemplateVersionRequest request =
          GetTemplateVersionRequest.newBuilder()
              .setName(
                  TemplateVersionName.of(
                          "[PROJECT]", "[LOCATION]", "[TEMPLATE]", "[TEMPLATE_VERSION]")
                      .toString())
              .setView(View.forNumber(0))
              .build();
      ApiFuture<TemplateVersion> future =
          parameterManagerClient.getTemplateVersionCallable().futureCall(request);
      // Do something.
      TemplateVersion response = future.get();
    }
  }
}
// [END parametermanager_v1_generated_ParameterManager_GetTemplateVersion_async]
