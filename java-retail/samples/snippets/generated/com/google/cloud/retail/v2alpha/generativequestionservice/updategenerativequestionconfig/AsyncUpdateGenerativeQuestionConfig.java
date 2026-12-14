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

// [START retail_v2alpha_generated_GenerativeQuestionService_UpdateGenerativeQuestionConfig_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.retail.v2alpha.GenerativeQuestionConfig;
import com.google.cloud.retail.v2alpha.GenerativeQuestionServiceClient;
import com.google.cloud.retail.v2alpha.UpdateGenerativeQuestionConfigRequest;
import com.google.protobuf.FieldMask;

public class AsyncUpdateGenerativeQuestionConfig {

  public static void main(String[] args) throws Exception {
    asyncUpdateGenerativeQuestionConfig();
  }

  public static void asyncUpdateGenerativeQuestionConfig() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (GenerativeQuestionServiceClient generativeQuestionServiceClient =
        GenerativeQuestionServiceClient.create()) {
      UpdateGenerativeQuestionConfigRequest request =
          UpdateGenerativeQuestionConfigRequest.newBuilder()
              .setGenerativeQuestionConfig(GenerativeQuestionConfig.newBuilder().build())
              .setUpdateMask(FieldMask.newBuilder().build())
              .build();
      ApiFuture<GenerativeQuestionConfig> future =
          generativeQuestionServiceClient
              .updateGenerativeQuestionConfigCallable()
              .futureCall(request);
      // Do something.
      GenerativeQuestionConfig response = future.get();
    }
  }
}
// [END retail_v2alpha_generated_GenerativeQuestionService_UpdateGenerativeQuestionConfig_async]
