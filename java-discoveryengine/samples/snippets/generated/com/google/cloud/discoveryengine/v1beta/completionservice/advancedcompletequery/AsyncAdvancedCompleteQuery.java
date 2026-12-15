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

package com.google.cloud.discoveryengine.v1beta.samples;

// [START discoveryengine_v1beta_generated_CompletionService_AdvancedCompleteQuery_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.discoveryengine.v1beta.AdvancedCompleteQueryRequest;
import com.google.cloud.discoveryengine.v1beta.AdvancedCompleteQueryResponse;
import com.google.cloud.discoveryengine.v1beta.CompletionConfigName;
import com.google.cloud.discoveryengine.v1beta.CompletionServiceClient;
import com.google.cloud.discoveryengine.v1beta.UserInfo;
import java.util.ArrayList;

public class AsyncAdvancedCompleteQuery {

  public static void main(String[] args) throws Exception {
    asyncAdvancedCompleteQuery();
  }

  public static void asyncAdvancedCompleteQuery() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (CompletionServiceClient completionServiceClient = CompletionServiceClient.create()) {
      AdvancedCompleteQueryRequest request =
          AdvancedCompleteQueryRequest.newBuilder()
              .setCompletionConfig(
                  CompletionConfigName.ofProjectLocationDataStoreName(
                          "[PROJECT]", "[LOCATION]", "[DATA_STORE]")
                      .toString())
              .setQuery("query107944136")
              .setQueryModel("queryModel-184930495")
              .setUserPseudoId("userPseudoId-1155274652")
              .setUserInfo(UserInfo.newBuilder().build())
              .setIncludeTailSuggestions(true)
              .setBoostSpec(AdvancedCompleteQueryRequest.BoostSpec.newBuilder().build())
              .addAllSuggestionTypes(new ArrayList<AdvancedCompleteQueryRequest.SuggestionType>())
              .addAllSuggestionTypeSpecs(
                  new ArrayList<AdvancedCompleteQueryRequest.SuggestionTypeSpec>())
              .addAllExperimentIds(new ArrayList<String>())
              .build();
      ApiFuture<AdvancedCompleteQueryResponse> future =
          completionServiceClient.advancedCompleteQueryCallable().futureCall(request);
      // Do something.
      AdvancedCompleteQueryResponse response = future.get();
    }
  }
}
// [END discoveryengine_v1beta_generated_CompletionService_AdvancedCompleteQuery_async]
