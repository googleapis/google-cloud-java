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

// [START dialogflow_v3beta1_generated_TransitionRouteGroups_GetTransitionRouteGroup_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.dialogflow.cx.v3beta1.GetTransitionRouteGroupRequest;
import com.google.cloud.dialogflow.cx.v3beta1.TransitionRouteGroup;
import com.google.cloud.dialogflow.cx.v3beta1.TransitionRouteGroupName;
import com.google.cloud.dialogflow.cx.v3beta1.TransitionRouteGroupsClient;

public class AsyncGetTransitionRouteGroup {

  public static void main(String[] args) throws Exception {
    asyncGetTransitionRouteGroup();
  }

  public static void asyncGetTransitionRouteGroup() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (TransitionRouteGroupsClient transitionRouteGroupsClient =
        TransitionRouteGroupsClient.create()) {
      GetTransitionRouteGroupRequest request =
          GetTransitionRouteGroupRequest.newBuilder()
              .setName(
                  TransitionRouteGroupName.ofProjectLocationAgentFlowTransitionRouteGroupName(
                          "[PROJECT]",
                          "[LOCATION]",
                          "[AGENT]",
                          "[FLOW]",
                          "[TRANSITION_ROUTE_GROUP]")
                      .toString())
              .setLanguageCode("languageCode-2092349083")
              .build();
      ApiFuture<TransitionRouteGroup> future =
          transitionRouteGroupsClient.getTransitionRouteGroupCallable().futureCall(request);
      // Do something.
      TransitionRouteGroup response = future.get();
    }
  }
}
// [END dialogflow_v3beta1_generated_TransitionRouteGroups_GetTransitionRouteGroup_async]
