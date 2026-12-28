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

package com.google.cloud.dataplex.v1.samples;

// [START dataplex_v1_generated_CmekService_UpdateEncryptionConfig_EncryptionconfigFieldmask_sync]
import com.google.cloud.dataplex.v1.CmekServiceClient;
import com.google.cloud.dataplex.v1.EncryptionConfig;
import com.google.protobuf.FieldMask;

public class SyncUpdateEncryptionConfigEncryptionconfigFieldmask {

  public static void main(String[] args) throws Exception {
    syncUpdateEncryptionConfigEncryptionconfigFieldmask();
  }

  public static void syncUpdateEncryptionConfigEncryptionconfigFieldmask() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (CmekServiceClient cmekServiceClient = CmekServiceClient.create()) {
      EncryptionConfig encryptionConfig = EncryptionConfig.newBuilder().build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      EncryptionConfig response =
          cmekServiceClient.updateEncryptionConfigAsync(encryptionConfig, updateMask).get();
    }
  }
}
// [END dataplex_v1_generated_CmekService_UpdateEncryptionConfig_EncryptionconfigFieldmask_sync]
