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

package com.google.devicesandservices.health.v4beta.samples;

// [START health_v4beta_generated_DataSubscriptionService_CreateSubscriber_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.devicesandservices.health.v4beta.CreateSubscriberMetadata;
import com.google.devicesandservices.health.v4beta.CreateSubscriberPayload;
import com.google.devicesandservices.health.v4beta.CreateSubscriberRequest;
import com.google.devicesandservices.health.v4beta.DataSubscriptionServiceClient;
import com.google.devicesandservices.health.v4beta.ProjectName;
import com.google.devicesandservices.health.v4beta.Subscriber;

public class AsyncCreateSubscriberLRO {

  public static void main(String[] args) throws Exception {
    asyncCreateSubscriberLRO();
  }

  public static void asyncCreateSubscriberLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DataSubscriptionServiceClient dataSubscriptionServiceClient =
        DataSubscriptionServiceClient.create()) {
      CreateSubscriberRequest request =
          CreateSubscriberRequest.newBuilder()
              .setParent(ProjectName.of("[PROJECT]").toString())
              .setSubscriber(CreateSubscriberPayload.newBuilder().build())
              .setSubscriberId("subscriberId327834531")
              .build();
      OperationFuture<Subscriber, CreateSubscriberMetadata> future =
          dataSubscriptionServiceClient.createSubscriberOperationCallable().futureCall(request);
      // Do something.
      Subscriber response = future.get();
    }
  }
}
// [END health_v4beta_generated_DataSubscriptionService_CreateSubscriber_LRO_async]
