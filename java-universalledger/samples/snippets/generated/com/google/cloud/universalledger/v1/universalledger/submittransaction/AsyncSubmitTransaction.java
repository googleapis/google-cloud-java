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

package com.google.cloud.universalledger.v1.samples;

// [START universalledger_v1_generated_UniversalLedger_SubmitTransaction_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.universalledger.v1.SubmitTransactionRequest;
import com.google.cloud.universalledger.v1.SubmitTransactionResponse;
import com.google.cloud.universalledger.v1.UniversalLedgerClient;
import com.google.protobuf.ByteString;

public class AsyncSubmitTransaction {

  public static void main(String[] args) throws Exception {
    asyncSubmitTransaction();
  }

  public static void asyncSubmitTransaction() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (UniversalLedgerClient universalLedgerClient = UniversalLedgerClient.create()) {
      SubmitTransactionRequest request =
          SubmitTransactionRequest.newBuilder()
              .setEndpoint("endpoint1741102485")
              .setSerializedSignedTransaction(ByteString.EMPTY)
              .build();
      ApiFuture<SubmitTransactionResponse> future =
          universalLedgerClient.submitTransactionCallable().futureCall(request);
      // Do something.
      SubmitTransactionResponse response = future.get();
    }
  }
}
// [END universalledger_v1_generated_UniversalLedger_SubmitTransaction_async]
