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

// [START admanager_v1_generated_AdProductService_BatchUpdateAdProducts_NetworknameListupdateadproductrequest_sync]
import com.google.ads.admanager.v1.AdProductServiceClient;
import com.google.ads.admanager.v1.BatchUpdateAdProductsResponse;
import com.google.ads.admanager.v1.NetworkName;
import com.google.ads.admanager.v1.UpdateAdProductRequest;
import java.util.ArrayList;
import java.util.List;

public class SyncBatchUpdateAdProductsNetworknameListupdateadproductrequest {

  public static void main(String[] args) throws Exception {
    syncBatchUpdateAdProductsNetworknameListupdateadproductrequest();
  }

  public static void syncBatchUpdateAdProductsNetworknameListupdateadproductrequest()
      throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
      NetworkName parent = NetworkName.of("[NETWORK_CODE]");
      List<UpdateAdProductRequest> requests = new ArrayList<>();
      BatchUpdateAdProductsResponse response =
          adProductServiceClient.batchUpdateAdProducts(parent, requests);
    }
  }
}
// [END admanager_v1_generated_AdProductService_BatchUpdateAdProducts_NetworknameListupdateadproductrequest_sync]
