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

package com.google.shopping.merchant.accounts.v1.samples;

// [START merchantapi_v1_generated_AccountServicesService_ListAccountServices_async]
import com.google.api.core.ApiFuture;
import com.google.shopping.merchant.accounts.v1.AccountName;
import com.google.shopping.merchant.accounts.v1.AccountService;
import com.google.shopping.merchant.accounts.v1.AccountServicesServiceClient;
import com.google.shopping.merchant.accounts.v1.ListAccountServicesRequest;

public class AsyncListAccountServices {

  public static void main(String[] args) throws Exception {
    asyncListAccountServices();
  }

  public static void asyncListAccountServices() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (AccountServicesServiceClient accountServicesServiceClient =
        AccountServicesServiceClient.create()) {
      ListAccountServicesRequest request =
          ListAccountServicesRequest.newBuilder()
              .setParent(AccountName.of("[ACCOUNT]").toString())
              .setPageToken("pageToken873572522")
              .setPageSize(883849137)
              .build();
      ApiFuture<AccountService> future =
          accountServicesServiceClient.listAccountServicesPagedCallable().futureCall(request);
      // Do something.
      for (AccountService element : future.get().iterateAll()) {
        // doThingsWith(element);
      }
    }
  }
}
// [END merchantapi_v1_generated_AccountServicesService_ListAccountServices_async]
