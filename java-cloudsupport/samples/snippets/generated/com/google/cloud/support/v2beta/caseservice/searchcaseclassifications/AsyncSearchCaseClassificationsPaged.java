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

// [START cloudsupport_v2beta_generated_CaseService_SearchCaseClassifications_Paged_async]
import com.google.cloud.support.v2beta.CaseClassification;
import com.google.cloud.support.v2beta.CaseServiceClient;
import com.google.cloud.support.v2beta.Product;
import com.google.cloud.support.v2beta.SearchCaseClassificationsRequest;
import com.google.cloud.support.v2beta.SearchCaseClassificationsResponse;
import com.google.common.base.Strings;

public class AsyncSearchCaseClassificationsPaged {

  public static void main(String[] args) throws Exception {
    asyncSearchCaseClassificationsPaged();
  }

  public static void asyncSearchCaseClassificationsPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (CaseServiceClient caseServiceClient = CaseServiceClient.create()) {
      SearchCaseClassificationsRequest request =
          SearchCaseClassificationsRequest.newBuilder()
              .setQuery("query107944136")
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setProduct(Product.newBuilder().build())
              .build();
      while (true) {
        SearchCaseClassificationsResponse response =
            caseServiceClient.searchCaseClassificationsCallable().call(request);
        for (CaseClassification element : response.getCaseClassificationsList()) {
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
// [END cloudsupport_v2beta_generated_CaseService_SearchCaseClassifications_Paged_async]
