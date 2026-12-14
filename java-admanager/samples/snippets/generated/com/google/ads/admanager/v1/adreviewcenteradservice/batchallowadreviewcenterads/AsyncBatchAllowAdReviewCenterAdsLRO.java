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

// [START admanager_v1_generated_AdReviewCenterAdService_BatchAllowAdReviewCenterAds_LRO_async]
import com.google.ads.admanager.v1.AdReviewCenterAdServiceClient;
import com.google.ads.admanager.v1.BatchAdReviewCenterAdsOperationMetadata;
import com.google.ads.admanager.v1.BatchAllowAdReviewCenterAdsRequest;
import com.google.ads.admanager.v1.BatchAllowAdReviewCenterAdsResponse;
import com.google.ads.admanager.v1.WebPropertyName;
import com.google.api.gax.longrunning.OperationFuture;
import java.util.ArrayList;

public class AsyncBatchAllowAdReviewCenterAdsLRO {

  public static void main(String[] args) throws Exception {
    asyncBatchAllowAdReviewCenterAdsLRO();
  }

  public static void asyncBatchAllowAdReviewCenterAdsLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
        AdReviewCenterAdServiceClient.create()) {
      BatchAllowAdReviewCenterAdsRequest request =
          BatchAllowAdReviewCenterAdsRequest.newBuilder()
              .setParent(WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]").toString())
              .addAllNames(new ArrayList<String>())
              .build();
      OperationFuture<BatchAllowAdReviewCenterAdsResponse, BatchAdReviewCenterAdsOperationMetadata>
          future =
              adReviewCenterAdServiceClient
                  .batchAllowAdReviewCenterAdsOperationCallable()
                  .futureCall(request);
      // Do something.
      BatchAllowAdReviewCenterAdsResponse response = future.get();
    }
  }
}
// [END admanager_v1_generated_AdReviewCenterAdService_BatchAllowAdReviewCenterAds_LRO_async]
