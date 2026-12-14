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

// [START dataplex_v1_generated_DataScanService_CancelDataScanJob_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.dataplex.v1.CancelDataScanJobRequest;
import com.google.cloud.dataplex.v1.CancelDataScanJobResponse;
import com.google.cloud.dataplex.v1.DataScanJobName;
import com.google.cloud.dataplex.v1.DataScanServiceClient;

public class AsyncCancelDataScanJob {

  public static void main(String[] args) throws Exception {
    asyncCancelDataScanJob();
  }

  public static void asyncCancelDataScanJob() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DataScanServiceClient dataScanServiceClient = DataScanServiceClient.create()) {
      CancelDataScanJobRequest request =
          CancelDataScanJobRequest.newBuilder()
              .setName(
                  DataScanJobName.of("[PROJECT]", "[LOCATION]", "[DATASCAN]", "[JOB]").toString())
              .build();
      ApiFuture<CancelDataScanJobResponse> future =
          dataScanServiceClient.cancelDataScanJobCallable().futureCall(request);
      // Do something.
      CancelDataScanJobResponse response = future.get();
    }
  }
}
// [END dataplex_v1_generated_DataScanService_CancelDataScanJob_async]
