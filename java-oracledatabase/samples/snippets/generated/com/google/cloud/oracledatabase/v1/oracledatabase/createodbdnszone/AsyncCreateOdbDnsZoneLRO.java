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

package com.google.cloud.oracledatabase.v1.samples;

// [START oracledatabase_v1_generated_OracleDatabase_CreateOdbDnsZone_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.oracledatabase.v1.CreateOdbDnsZoneRequest;
import com.google.cloud.oracledatabase.v1.OdbDnsZone;
import com.google.cloud.oracledatabase.v1.OdbNetworkName;
import com.google.cloud.oracledatabase.v1.OperationMetadata;
import com.google.cloud.oracledatabase.v1.OracleDatabaseClient;

public class AsyncCreateOdbDnsZoneLRO {

  public static void main(String[] args) throws Exception {
    asyncCreateOdbDnsZoneLRO();
  }

  public static void asyncCreateOdbDnsZoneLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (OracleDatabaseClient oracleDatabaseClient = OracleDatabaseClient.create()) {
      CreateOdbDnsZoneRequest request =
          CreateOdbDnsZoneRequest.newBuilder()
              .setParent(OdbNetworkName.of("[PROJECT]", "[LOCATION]", "[ODB_NETWORK]").toString())
              .setOdbDnsZoneId("odbDnsZoneId1807291843")
              .setOdbDnsZone(OdbDnsZone.newBuilder().build())
              .setRequestId("requestId693933066")
              .build();
      OperationFuture<OdbDnsZone, OperationMetadata> future =
          oracleDatabaseClient.createOdbDnsZoneOperationCallable().futureCall(request);
      // Do something.
      OdbDnsZone response = future.get();
    }
  }
}
// [END oracledatabase_v1_generated_OracleDatabase_CreateOdbDnsZone_LRO_async]
