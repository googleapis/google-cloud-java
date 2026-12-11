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

package com.google.cloud.confidentialcomputing.v1.samples;

// [START confidentialcomputing_v1_generated_ConfidentialComputing_VerifyConfidentialSpace_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.confidentialcomputing.v1.ChallengeName;
import com.google.cloud.confidentialcomputing.v1.ConfidentialComputingClient;
import com.google.cloud.confidentialcomputing.v1.GceShieldedIdentity;
import com.google.cloud.confidentialcomputing.v1.GcpCredentials;
import com.google.cloud.confidentialcomputing.v1.NvidiaAttestation;
import com.google.cloud.confidentialcomputing.v1.SignedEntity;
import com.google.cloud.confidentialcomputing.v1.VerifyConfidentialSpaceRequest;
import com.google.cloud.confidentialcomputing.v1.VerifyConfidentialSpaceResponse;
import java.util.ArrayList;

public class AsyncVerifyConfidentialSpace {

  public static void main(String[] args) throws Exception {
    asyncVerifyConfidentialSpace();
  }

  public static void asyncVerifyConfidentialSpace() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (ConfidentialComputingClient confidentialComputingClient =
        ConfidentialComputingClient.create()) {
      VerifyConfidentialSpaceRequest request =
          VerifyConfidentialSpaceRequest.newBuilder()
              .setChallenge(ChallengeName.of("[PROJECT]", "[LOCATION]", "[UUID]").toString())
              .setGcpCredentials(GcpCredentials.newBuilder().build())
              .addAllSignedEntities(new ArrayList<SignedEntity>())
              .setGceShieldedIdentity(GceShieldedIdentity.newBuilder().build())
              .setOptions(
                  VerifyConfidentialSpaceRequest.ConfidentialSpaceOptions.newBuilder().build())
              .setNvidiaAttestation(NvidiaAttestation.newBuilder().build())
              .build();
      ApiFuture<VerifyConfidentialSpaceResponse> future =
          confidentialComputingClient.verifyConfidentialSpaceCallable().futureCall(request);
      // Do something.
      VerifyConfidentialSpaceResponse response = future.get();
    }
  }
}
// [END confidentialcomputing_v1_generated_ConfidentialComputing_VerifyConfidentialSpace_async]
