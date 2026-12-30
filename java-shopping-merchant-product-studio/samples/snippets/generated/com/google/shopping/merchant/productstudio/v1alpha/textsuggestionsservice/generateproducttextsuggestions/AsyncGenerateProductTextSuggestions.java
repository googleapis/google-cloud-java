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

package com.google.shopping.merchant.productstudio.v1alpha.samples;

// [START merchantapi_v1alpha_generated_TextSuggestionsService_GenerateProductTextSuggestions_async]
import com.google.api.core.ApiFuture;
import com.google.shopping.merchant.productstudio.v1alpha.GenerateProductTextSuggestionsRequest;
import com.google.shopping.merchant.productstudio.v1alpha.GenerateProductTextSuggestionsResponse;
import com.google.shopping.merchant.productstudio.v1alpha.OutputSpec;
import com.google.shopping.merchant.productstudio.v1alpha.ProductInfo;
import com.google.shopping.merchant.productstudio.v1alpha.TextSuggestionsServiceClient;
import com.google.shopping.merchant.productstudio.v1alpha.TitleExample;
import java.util.ArrayList;

public class AsyncGenerateProductTextSuggestions {

  public static void main(String[] args) throws Exception {
    asyncGenerateProductTextSuggestions();
  }

  public static void asyncGenerateProductTextSuggestions() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (TextSuggestionsServiceClient textSuggestionsServiceClient =
        TextSuggestionsServiceClient.create()) {
      GenerateProductTextSuggestionsRequest request =
          GenerateProductTextSuggestionsRequest.newBuilder()
              .setName("name3373707")
              .setProductInfo(ProductInfo.newBuilder().build())
              .setOutputSpec(OutputSpec.newBuilder().build())
              .addAllTitleExamples(new ArrayList<TitleExample>())
              .build();
      ApiFuture<GenerateProductTextSuggestionsResponse> future =
          textSuggestionsServiceClient.generateProductTextSuggestionsCallable().futureCall(request);
      // Do something.
      GenerateProductTextSuggestionsResponse response = future.get();
    }
  }
}
// [END merchantapi_v1alpha_generated_TextSuggestionsService_GenerateProductTextSuggestions_async]
