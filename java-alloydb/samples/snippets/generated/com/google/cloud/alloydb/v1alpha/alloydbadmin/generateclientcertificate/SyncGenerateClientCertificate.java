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

package com.google.cloud.alloydb.v1alpha.samples;

// [START alloydb_v1alpha_generated_AlloyDBAdmin_GenerateClientCertificate_sync]
import com.google.cloud.alloydb.v1alpha.AlloyDBAdminClient;
import com.google.cloud.alloydb.v1alpha.ClusterName;
import com.google.cloud.alloydb.v1alpha.GenerateClientCertificateRequest;
import com.google.cloud.alloydb.v1alpha.GenerateClientCertificateResponse;
import com.google.protobuf.Duration;

public class SyncGenerateClientCertificate {

  public static void main(String[] args) throws Exception {
    syncGenerateClientCertificate();
  }

  public static void syncGenerateClientCertificate() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (AlloyDBAdminClient alloyDBAdminClient = AlloyDBAdminClient.create()) {
      GenerateClientCertificateRequest request =
          GenerateClientCertificateRequest.newBuilder()
              .setParent(ClusterName.of("[PROJECT]", "[LOCATION]", "[CLUSTER]").toString())
              .setRequestId("requestId693933066")
              .setPemCsr("pemCsr-991911478")
              .setCertDuration(Duration.newBuilder().build())
              .setPublicKey("publicKey1446899510")
              .setUseMetadataExchange(true)
              .build();
      GenerateClientCertificateResponse response =
          alloyDBAdminClient.generateClientCertificate(request);
    }
  }
}
// [END alloydb_v1alpha_generated_AlloyDBAdmin_GenerateClientCertificate_sync]
