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

package com.google.cloud.commerceproducer.v1beta.samples;

// [START commerceproducer_v1beta_generated_CommerceTransaction_CreatePrivateOfferDocument_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.commerceproducer.v1beta.CommerceTransactionClient;
import com.google.cloud.commerceproducer.v1beta.CreatePrivateOfferDocumentRequest;
import com.google.cloud.commerceproducer.v1beta.PrivateOfferDocument;
import com.google.cloud.commerceproducer.v1beta.PrivateOfferName;

public class AsyncCreatePrivateOfferDocument {

  public static void main(String[] args) throws Exception {
    asyncCreatePrivateOfferDocument();
  }

  public static void asyncCreatePrivateOfferDocument() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (CommerceTransactionClient commerceTransactionClient = CommerceTransactionClient.create()) {
      CreatePrivateOfferDocumentRequest request =
          CreatePrivateOfferDocumentRequest.newBuilder()
              .setParent(
                  PrivateOfferName.of("[PROJECT]", "[LOCATION]", "[PRIVATE_OFFER]").toString())
              .setPrivateOfferDocument(PrivateOfferDocument.newBuilder().build())
              .build();
      ApiFuture<PrivateOfferDocument> future =
          commerceTransactionClient.createPrivateOfferDocumentCallable().futureCall(request);
      // Do something.
      PrivateOfferDocument response = future.get();
    }
  }
}
// [END commerceproducer_v1beta_generated_CommerceTransaction_CreatePrivateOfferDocument_async]
