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

package com.google.cloud.retail.v2alpha.samples;

// [START retail_v2alpha_generated_MerchantCenterAccountLinkService_DeleteMerchantCenterAccountLink_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.retail.v2alpha.DeleteMerchantCenterAccountLinkRequest;
import com.google.cloud.retail.v2alpha.MerchantCenterAccountLinkName;
import com.google.cloud.retail.v2alpha.MerchantCenterAccountLinkServiceClient;
import com.google.protobuf.Empty;

public class AsyncDeleteMerchantCenterAccountLink {

  public static void main(String[] args) throws Exception {
    asyncDeleteMerchantCenterAccountLink();
  }

  public static void asyncDeleteMerchantCenterAccountLink() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (MerchantCenterAccountLinkServiceClient merchantCenterAccountLinkServiceClient =
        MerchantCenterAccountLinkServiceClient.create()) {
      DeleteMerchantCenterAccountLinkRequest request =
          DeleteMerchantCenterAccountLinkRequest.newBuilder()
              .setName(
                  MerchantCenterAccountLinkName.of(
                          "[PROJECT]", "[LOCATION]", "[CATALOG]", "[MERCHANT_CENTER_ACCOUNT_LINK]")
                      .toString())
              .build();
      ApiFuture<Empty> future =
          merchantCenterAccountLinkServiceClient
              .deleteMerchantCenterAccountLinkCallable()
              .futureCall(request);
      // Do something.
      future.get();
    }
  }
}
// [END retail_v2alpha_generated_MerchantCenterAccountLinkService_DeleteMerchantCenterAccountLink_async]
