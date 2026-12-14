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

/**
 * A client to Cloud Text-to-Speech API
 *
 * <p>The interfaces provided are listed below, along with usage samples.
 *
 * <p>======================= TextToSpeechClient =======================
 *
 * <p>Service Description: Service that implements Google Cloud Text-to-Speech API.
 *
 * <p>Sample for TextToSpeechClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (TextToSpeechClient textToSpeechClient = TextToSpeechClient.create()) {
 *   String languageCode = "languageCode-2092349083";
 *   ListVoicesResponse response = textToSpeechClient.listVoices(languageCode);
 * }
 * }</pre>
 *
 * <p>======================= TextToSpeechLongAudioSynthesizeClient =======================
 *
 * <p>Service Description: Service that implements Google Cloud Text-to-Speech API.
 *
 * <p>Sample for TextToSpeechLongAudioSynthesizeClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (TextToSpeechLongAudioSynthesizeClient textToSpeechLongAudioSynthesizeClient =
 *     TextToSpeechLongAudioSynthesizeClient.create()) {
 *   SynthesizeLongAudioRequest request =
 *       SynthesizeLongAudioRequest.newBuilder()
 *           .setParent("parent-995424086")
 *           .setInput(SynthesisInput.newBuilder().build())
 *           .setAudioConfig(AudioConfig.newBuilder().build())
 *           .setOutputGcsUri("outputGcsUri-489598154")
 *           .setVoice(VoiceSelectionParams.newBuilder().build())
 *           .build();
 *   SynthesizeLongAudioResponse response =
 *       textToSpeechLongAudioSynthesizeClient.synthesizeLongAudioAsync(request).get();
 * }
 * }</pre>
 */
@Generated("by gapic-generator-java")
package com.google.cloud.texttospeech.v1beta1;

import javax.annotation.Generated;
