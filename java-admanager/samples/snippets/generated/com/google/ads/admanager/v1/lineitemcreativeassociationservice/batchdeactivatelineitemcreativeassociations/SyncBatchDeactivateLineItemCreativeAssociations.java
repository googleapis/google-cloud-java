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

// [START admanager_v1_generated_LineItemCreativeAssociationService_BatchDeactivateLineItemCreativeAssociations_sync]
import com.google.ads.admanager.v1.BatchDeactivateLineItemCreativeAssociationsRequest;
import com.google.ads.admanager.v1.BatchDeactivateLineItemCreativeAssociationsResponse;
import com.google.ads.admanager.v1.LineItemCreativeAssociationServiceClient;
import com.google.ads.admanager.v1.LineItemName;
import java.util.ArrayList;

public class SyncBatchDeactivateLineItemCreativeAssociations {

  public static void main(String[] args) throws Exception {
    syncBatchDeactivateLineItemCreativeAssociations();
  }

  public static void syncBatchDeactivateLineItemCreativeAssociations() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (LineItemCreativeAssociationServiceClient lineItemCreativeAssociationServiceClient =
        LineItemCreativeAssociationServiceClient.create()) {
      BatchDeactivateLineItemCreativeAssociationsRequest request =
          BatchDeactivateLineItemCreativeAssociationsRequest.newBuilder()
              .setParent(LineItemName.of("[NETWORK_CODE]", "[LINE_ITEM]").toString())
              .addAllNames(new ArrayList<String>())
              .build();
      BatchDeactivateLineItemCreativeAssociationsResponse response =
          lineItemCreativeAssociationServiceClient.batchDeactivateLineItemCreativeAssociations(
              request);
    }
  }
}
// [END admanager_v1_generated_LineItemCreativeAssociationService_BatchDeactivateLineItemCreativeAssociations_sync]
