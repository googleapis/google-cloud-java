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

package com.google.devicesandservices.health.v4beta.samples;

// [START health_v4beta_generated_DataPointsService_DailyRollUpDataPoints_async]
import com.google.api.core.ApiFuture;
import com.google.devicesandservices.health.v4beta.CivilTimeInterval;
import com.google.devicesandservices.health.v4beta.DailyRollUpDataPointsRequest;
import com.google.devicesandservices.health.v4beta.DailyRollupDataPoint;
import com.google.devicesandservices.health.v4beta.DataPointsServiceClient;
import com.google.devicesandservices.health.v4beta.DataTypeName;

public class AsyncDailyRollUpDataPoints {

  public static void main(String[] args) throws Exception {
    asyncDailyRollUpDataPoints();
  }

  public static void asyncDailyRollUpDataPoints() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DataPointsServiceClient dataPointsServiceClient = DataPointsServiceClient.create()) {
      DailyRollUpDataPointsRequest request =
          DailyRollUpDataPointsRequest.newBuilder()
              .setParent(DataTypeName.of("[USER]", "[DATA_TYPE]").toString())
              .setRange(CivilTimeInterval.newBuilder().build())
              .setWindowSizeDays(1064520774)
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setDataSourceFamily("dataSourceFamily586548265")
              .build();
      ApiFuture<DailyRollupDataPoint> future =
          dataPointsServiceClient.dailyRollUpDataPointsPagedCallable().futureCall(request);
      // Do something.
      for (DailyRollupDataPoint element : future.get().iterateAll()) {
        // doThingsWith(element);
      }
    }
  }
}
// [END health_v4beta_generated_DataPointsService_DailyRollUpDataPoints_async]
