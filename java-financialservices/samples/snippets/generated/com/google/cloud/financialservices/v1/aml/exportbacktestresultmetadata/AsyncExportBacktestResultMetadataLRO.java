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

package com.google.cloud.financialservices.v1.samples;

// [START financialservices_v1_generated_AML_ExportBacktestResultMetadata_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.financialservices.v1.AMLClient;
import com.google.cloud.financialservices.v1.BacktestResultName;
import com.google.cloud.financialservices.v1.BigQueryDestination;
import com.google.cloud.financialservices.v1.ExportBacktestResultMetadataRequest;
import com.google.cloud.financialservices.v1.ExportBacktestResultMetadataResponse;
import com.google.cloud.financialservices.v1.OperationMetadata;

public class AsyncExportBacktestResultMetadataLRO {

  public static void main(String[] args) throws Exception {
    asyncExportBacktestResultMetadataLRO();
  }

  public static void asyncExportBacktestResultMetadataLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (AMLClient aMLClient = AMLClient.create()) {
      ExportBacktestResultMetadataRequest request =
          ExportBacktestResultMetadataRequest.newBuilder()
              .setBacktestResult(
                  BacktestResultName.of(
                          "[PROJECT_NUM]", "[LOCATION]", "[INSTANCE]", "[BACKTEST_RESULT]")
                      .toString())
              .setStructuredMetadataDestination(BigQueryDestination.newBuilder().build())
              .build();
      OperationFuture<ExportBacktestResultMetadataResponse, OperationMetadata> future =
          aMLClient.exportBacktestResultMetadataOperationCallable().futureCall(request);
      // Do something.
      ExportBacktestResultMetadataResponse response = future.get();
    }
  }
}
// [END financialservices_v1_generated_AML_ExportBacktestResultMetadata_LRO_async]
