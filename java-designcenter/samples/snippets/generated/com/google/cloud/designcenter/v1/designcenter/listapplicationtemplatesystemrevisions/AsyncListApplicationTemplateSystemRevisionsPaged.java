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

// [START designcenter_v1_generated_DesignCenter_ListApplicationTemplateSystemRevisions_Paged_async]
import com.google.cloud.designcenter.v1.ApplicationTemplateName;
import com.google.cloud.designcenter.v1.ApplicationTemplateSystemRevision;
import com.google.cloud.designcenter.v1.DesignCenterClient;
import com.google.cloud.designcenter.v1.ListApplicationTemplateSystemRevisionsRequest;
import com.google.cloud.designcenter.v1.ListApplicationTemplateSystemRevisionsResponse;
import com.google.common.base.Strings;

public class AsyncListApplicationTemplateSystemRevisionsPaged {

  public static void main(String[] args) throws Exception {
    asyncListApplicationTemplateSystemRevisionsPaged();
  }

  public static void asyncListApplicationTemplateSystemRevisionsPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DesignCenterClient designCenterClient = DesignCenterClient.create()) {
      ListApplicationTemplateSystemRevisionsRequest request =
          ListApplicationTemplateSystemRevisionsRequest.newBuilder()
              .setParent(
                  ApplicationTemplateName.of(
                          "[PROJECT]", "[LOCATION]", "[SPACE]", "[APPLICATION_TEMPLATE]")
                      .toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setFilter("filter-1274492040")
              .build();
      while (true) {
        ListApplicationTemplateSystemRevisionsResponse response =
            designCenterClient.listApplicationTemplateSystemRevisionsCallable().call(request);
        for (ApplicationTemplateSystemRevision element :
            response.getApplicationTemplateSystemRevisionsList()) {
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
// [END designcenter_v1_generated_DesignCenter_ListApplicationTemplateSystemRevisions_Paged_async]
