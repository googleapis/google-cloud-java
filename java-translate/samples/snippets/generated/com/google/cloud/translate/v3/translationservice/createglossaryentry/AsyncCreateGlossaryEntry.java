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

package com.google.cloud.translate.v3.samples;

// [START translate_v3_generated_TranslationService_CreateGlossaryEntry_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.translate.v3.CreateGlossaryEntryRequest;
import com.google.cloud.translate.v3.GlossaryEntry;
import com.google.cloud.translate.v3.GlossaryName;
import com.google.cloud.translate.v3.TranslationServiceClient;

public class AsyncCreateGlossaryEntry {

  public static void main(String[] args) throws Exception {
    asyncCreateGlossaryEntry();
  }

  public static void asyncCreateGlossaryEntry() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (TranslationServiceClient translationServiceClient = TranslationServiceClient.create()) {
      CreateGlossaryEntryRequest request =
          CreateGlossaryEntryRequest.newBuilder()
              .setParent(GlossaryName.of("[PROJECT]", "[LOCATION]", "[GLOSSARY]").toString())
              .setGlossaryEntry(GlossaryEntry.newBuilder().build())
              .build();
      ApiFuture<GlossaryEntry> future =
          translationServiceClient.createGlossaryEntryCallable().futureCall(request);
      // Do something.
      GlossaryEntry response = future.get();
    }
  }
}
// [END translate_v3_generated_TranslationService_CreateGlossaryEntry_async]
