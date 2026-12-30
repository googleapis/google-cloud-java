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

package com.google.cloud.modelarmor.v1beta.samples;

// [START modelarmor_v1beta_generated_ModelArmor_StreamSanitizeUserPrompt_async]
import com.google.api.gax.rpc.BidiStream;
import com.google.cloud.modelarmor.v1beta.DataItem;
import com.google.cloud.modelarmor.v1beta.ModelArmorClient;
import com.google.cloud.modelarmor.v1beta.MultiLanguageDetectionMetadata;
import com.google.cloud.modelarmor.v1beta.SanitizeUserPromptRequest;
import com.google.cloud.modelarmor.v1beta.SanitizeUserPromptResponse;
import com.google.cloud.modelarmor.v1beta.StreamingMode;
import com.google.cloud.modelarmor.v1beta.TemplateName;

public class AsyncStreamSanitizeUserPrompt {

  public static void main(String[] args) throws Exception {
    asyncStreamSanitizeUserPrompt();
  }

  public static void asyncStreamSanitizeUserPrompt() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (ModelArmorClient modelArmorClient = ModelArmorClient.create()) {
      BidiStream<SanitizeUserPromptRequest, SanitizeUserPromptResponse> bidiStream =
          modelArmorClient.streamSanitizeUserPromptCallable().call();
      SanitizeUserPromptRequest request =
          SanitizeUserPromptRequest.newBuilder()
              .setName(TemplateName.of("[PROJECT]", "[LOCATION]", "[TEMPLATE]").toString())
              .setUserPromptData(DataItem.newBuilder().build())
              .setMultiLanguageDetectionMetadata(
                  MultiLanguageDetectionMetadata.newBuilder().build())
              .setStreamingMode(StreamingMode.forNumber(0))
              .build();
      bidiStream.send(request);
      for (SanitizeUserPromptResponse response : bidiStream) {
        // Do something when a response is received.
      }
    }
  }
}
// [END modelarmor_v1beta_generated_ModelArmor_StreamSanitizeUserPrompt_async]
