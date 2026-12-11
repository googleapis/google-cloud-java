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

package com.google.cloud.dataproc.v1.samples;

// [START dataproc_v1_generated_SessionController_SearchSessionSparkApplicationStages_Paged_async]
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesRequest;
import com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesResponse;
import com.google.cloud.dataproc.v1.SessionControllerClient;
import com.google.cloud.dataproc.v1.SessionName;
import com.google.cloud.dataproc.v1.SparkApplicationName;
import com.google.cloud.dataproc.v1.StageData;
import com.google.cloud.dataproc.v1.StageStatus;
import com.google.common.base.Strings;
import com.google.protobuf.FieldMask;
import java.util.ArrayList;

public class AsyncSearchSessionSparkApplicationStagesPaged {

  public static void main(String[] args) throws Exception {
    asyncSearchSessionSparkApplicationStagesPaged();
  }

  public static void asyncSearchSessionSparkApplicationStagesPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
      SearchSessionSparkApplicationStagesRequest request =
          SearchSessionSparkApplicationStagesRequest.newBuilder()
              .setName(
                  SparkApplicationName.ofProjectLocationSessionApplicationName(
                          "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
                      .toString())
              .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
              .setStageStatus(StageStatus.forNumber(0))
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setSummaryMetricsMask(FieldMask.newBuilder().build())
              .addAllStageIds(new ArrayList<Long>())
              .build();
      while (true) {
        SearchSessionSparkApplicationStagesResponse response =
            sessionControllerClient.searchSessionSparkApplicationStagesCallable().call(request);
        for (StageData element : response.getSparkApplicationStagesList()) {
          // doThingsWith(element);
        }
        String nextPageToken = response.getNextPageToken();
        if (!Strings.isNullOrEmpty(nextPageToken)) {
          request = request.toBuilder().setPageToken(nextPageToken).build();
        } else {
          break;
        }
      }
    }
  }
}
// [END dataproc_v1_generated_SessionController_SearchSessionSparkApplicationStages_Paged_async]
