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

package com.google.cloud.storageinsights.v1.samples;

// [START storageinsights_v1_generated_StorageInsights_UpdateReportConfig_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.storageinsights.v1.ReportConfig;
import com.google.cloud.storageinsights.v1.StorageInsightsClient;
import com.google.cloud.storageinsights.v1.UpdateReportConfigRequest;
import com.google.protobuf.FieldMask;

public class AsyncUpdateReportConfig {

  public static void main(String[] args) throws Exception {
    asyncUpdateReportConfig();
  }

  public static void asyncUpdateReportConfig() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (StorageInsightsClient storageInsightsClient = StorageInsightsClient.create()) {
      UpdateReportConfigRequest request =
          UpdateReportConfigRequest.newBuilder()
              .setUpdateMask(FieldMask.newBuilder().build())
              .setReportConfig(ReportConfig.newBuilder().build())
              .setRequestId("requestId693933066")
              .build();
      ApiFuture<ReportConfig> future =
          storageInsightsClient.updateReportConfigCallable().futureCall(request);
      // Do something.
      ReportConfig response = future.get();
    }
  }
}
// [END storageinsights_v1_generated_StorageInsights_UpdateReportConfig_async]
