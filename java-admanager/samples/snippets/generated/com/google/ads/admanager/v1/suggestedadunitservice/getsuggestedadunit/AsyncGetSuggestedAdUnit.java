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

package com.google.ads.admanager.v1.samples;

// [START admanager_v1_generated_SuggestedAdUnitService_GetSuggestedAdUnit_async]
import com.google.ads.admanager.v1.GetSuggestedAdUnitRequest;
import com.google.ads.admanager.v1.SuggestedAdUnit;
import com.google.ads.admanager.v1.SuggestedAdUnitName;
import com.google.ads.admanager.v1.SuggestedAdUnitServiceClient;
import com.google.api.core.ApiFuture;

public class AsyncGetSuggestedAdUnit {

  public static void main(String[] args) throws Exception {
    asyncGetSuggestedAdUnit();
  }

  public static void asyncGetSuggestedAdUnit() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (SuggestedAdUnitServiceClient suggestedAdUnitServiceClient =
        SuggestedAdUnitServiceClient.create()) {
      GetSuggestedAdUnitRequest request =
          GetSuggestedAdUnitRequest.newBuilder()
              .setName(SuggestedAdUnitName.of("[NETWORK_CODE]", "[SUGGESTED_AD_UNIT]").toString())
              .build();
      ApiFuture<SuggestedAdUnit> future =
          suggestedAdUnitServiceClient.getSuggestedAdUnitCallable().futureCall(request);
      // Do something.
      SuggestedAdUnit response = future.get();
    }
  }
}
// [END admanager_v1_generated_SuggestedAdUnitService_GetSuggestedAdUnit_async]
