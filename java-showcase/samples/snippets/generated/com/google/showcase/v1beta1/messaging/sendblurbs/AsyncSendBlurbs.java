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

package com.google.showcase.v1beta1.samples;

// [START localhost7469_v1beta1_generated_Messaging_SendBlurbs_async]
import com.google.api.gax.rpc.ApiStreamObserver;
import com.google.showcase.v1beta1.Blurb;
import com.google.showcase.v1beta1.CreateBlurbRequest;
import com.google.showcase.v1beta1.MessagingClient;
import com.google.showcase.v1beta1.ProfileName;
import com.google.showcase.v1beta1.SendBlurbsResponse;

public class AsyncSendBlurbs {

  public static void main(String[] args) throws Exception {
    asyncSendBlurbs();
  }

  public static void asyncSendBlurbs() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (MessagingClient messagingClient = MessagingClient.create()) {
      ApiStreamObserver<CreateBlurbRequest> responseObserver =
          new ApiStreamObserver<CreateBlurbRequest>() {
            @Override
            public void onNext(SendBlurbsResponse response) {
              // Do something when a response is received.
            }

            @Override
            public void onError(Throwable t) {
              // Add error-handling
            }

            @Override
            public void onCompleted() {
              // Do something when complete.
            }
          };
      ApiStreamObserver<CreateBlurbRequest> requestObserver =
          messagingClient.sendBlurbs().clientStreamingCall(responseObserver);
      CreateBlurbRequest request =
          CreateBlurbRequest.newBuilder()
              .setParent(ProfileName.of("[USER]").toString())
              .setBlurb(Blurb.newBuilder().build())
              .build();
      requestObserver.onNext(request);
    }
  }
}
// [END localhost7469_v1beta1_generated_Messaging_SendBlurbs_async]
