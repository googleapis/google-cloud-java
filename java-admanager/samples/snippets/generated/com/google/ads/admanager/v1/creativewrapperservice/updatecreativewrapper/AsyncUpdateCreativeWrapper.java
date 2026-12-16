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

// [START admanager_v1_generated_CreativeWrapperService_UpdateCreativeWrapper_async]
import com.google.ads.admanager.v1.CreativeWrapper;
import com.google.ads.admanager.v1.CreativeWrapperServiceClient;
import com.google.ads.admanager.v1.UpdateCreativeWrapperRequest;
import com.google.api.core.ApiFuture;
import com.google.protobuf.FieldMask;

public class AsyncUpdateCreativeWrapper {

  public static void main(String[] args) throws Exception {
    asyncUpdateCreativeWrapper();
  }

  public static void asyncUpdateCreativeWrapper() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (CreativeWrapperServiceClient creativeWrapperServiceClient =
        CreativeWrapperServiceClient.create()) {
      UpdateCreativeWrapperRequest request =
          UpdateCreativeWrapperRequest.newBuilder()
              .setCreativeWrapper(CreativeWrapper.newBuilder().build())
              .setUpdateMask(FieldMask.newBuilder().build())
              .build();
      ApiFuture<CreativeWrapper> future =
          creativeWrapperServiceClient.updateCreativeWrapperCallable().futureCall(request);
      // Do something.
      CreativeWrapper response = future.get();
    }
  }
}
// [END admanager_v1_generated_CreativeWrapperService_UpdateCreativeWrapper_async]
