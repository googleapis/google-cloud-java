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

package com.google.cloud.dialogflow.cx.v3beta1.samples;

// [START dialogflow_v3beta1_generated_SessionEntityTypes_ListSessionEntityTypes_Paged_async]
import com.google.cloud.dialogflow.cx.v3beta1.ListSessionEntityTypesRequest;
import com.google.cloud.dialogflow.cx.v3beta1.ListSessionEntityTypesResponse;
import com.google.cloud.dialogflow.cx.v3beta1.SessionEntityType;
import com.google.cloud.dialogflow.cx.v3beta1.SessionEntityTypesClient;
import com.google.cloud.dialogflow.cx.v3beta1.SessionName;
import com.google.common.base.Strings;

public class AsyncListSessionEntityTypesPaged {

  public static void main(String[] args) throws Exception {
    asyncListSessionEntityTypesPaged();
  }

  public static void asyncListSessionEntityTypesPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (SessionEntityTypesClient sessionEntityTypesClient = SessionEntityTypesClient.create()) {
      ListSessionEntityTypesRequest request =
          ListSessionEntityTypesRequest.newBuilder()
              .setParent(
                  SessionName.ofProjectLocationAgentSessionName(
                          "[PROJECT]", "[LOCATION]", "[AGENT]", "[SESSION]")
                      .toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      while (true) {
        ListSessionEntityTypesResponse response =
            sessionEntityTypesClient.listSessionEntityTypesCallable().call(request);
        for (SessionEntityType element : response.getSessionEntityTypesList()) {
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
// [END dialogflow_v3beta1_generated_SessionEntityTypes_ListSessionEntityTypes_Paged_async]
