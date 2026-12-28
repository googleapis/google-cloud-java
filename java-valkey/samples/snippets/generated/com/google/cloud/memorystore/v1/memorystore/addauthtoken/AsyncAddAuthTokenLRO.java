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

package com.google.cloud.memorystore.v1.samples;

// [START memorystore_v1_generated_Memorystore_AddAuthToken_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.memorystore.v1.AddAuthTokenRequest;
import com.google.cloud.memorystore.v1.AuthToken;
import com.google.cloud.memorystore.v1.MemorystoreClient;
import com.google.cloud.memorystore.v1.OperationMetadata;
import com.google.cloud.memorystore.v1.TokenAuthUser;
import com.google.cloud.memorystore.v1.TokenAuthUserName;

public class AsyncAddAuthTokenLRO {

  public static void main(String[] args) throws Exception {
    asyncAddAuthTokenLRO();
  }

  public static void asyncAddAuthTokenLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (MemorystoreClient memorystoreClient = MemorystoreClient.create()) {
      AddAuthTokenRequest request =
          AddAuthTokenRequest.newBuilder()
              .setTokenAuthUser(
                  TokenAuthUserName.of("[PROJECT]", "[LOCATION]", "[INSTANCE]", "[TOKEN_AUTH_USER]")
                      .toString())
              .setAuthToken(AuthToken.newBuilder().build())
              .build();
      OperationFuture<TokenAuthUser, OperationMetadata> future =
          memorystoreClient.addAuthTokenOperationCallable().futureCall(request);
      // Do something.
      TokenAuthUser response = future.get();
    }
  }
}
// [END memorystore_v1_generated_Memorystore_AddAuthToken_LRO_async]
