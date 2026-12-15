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

package com.google.cloud.support.v2beta.samples;

// [START cloudsupport_v2beta_generated_CaseService_SearchCases_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.support.v2beta.Case;
import com.google.cloud.support.v2beta.CaseServiceClient;
import com.google.cloud.support.v2beta.SearchCasesRequest;

public class AsyncSearchCases {

  public static void main(String[] args) throws Exception {
    asyncSearchCases();
  }

  public static void asyncSearchCases() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (CaseServiceClient caseServiceClient = CaseServiceClient.create()) {
      SearchCasesRequest request =
          SearchCasesRequest.newBuilder()
              .setParent("parent-995424086")
              .setQuery("query107944136")
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .build();
      ApiFuture<Case> future = caseServiceClient.searchCasesPagedCallable().futureCall(request);
      // Do something.
      for (Case element : future.get().iterateAll()) {
        // doThingsWith(element);
      }
    }
  }
}
// [END cloudsupport_v2beta_generated_CaseService_SearchCases_async]
