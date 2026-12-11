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

package com.google.cloud.designcenter.v1.samples;

// [START designcenter_v1_generated_DesignCenter_FetchSharedTemplateRevisionAssessmentReport_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.designcenter.v1.DesignCenterClient;
import com.google.cloud.designcenter.v1.FetchSharedTemplateRevisionAssessmentReportRequest;
import com.google.cloud.designcenter.v1.FetchSharedTemplateRevisionAssessmentReportResponse;
import com.google.cloud.designcenter.v1.SharedTemplateRevisionName;

public class AsyncFetchSharedTemplateRevisionAssessmentReport {

  public static void main(String[] args) throws Exception {
    asyncFetchSharedTemplateRevisionAssessmentReport();
  }

  public static void asyncFetchSharedTemplateRevisionAssessmentReport() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DesignCenterClient designCenterClient = DesignCenterClient.create()) {
      FetchSharedTemplateRevisionAssessmentReportRequest request =
          FetchSharedTemplateRevisionAssessmentReportRequest.newBuilder()
              .setName(
                  SharedTemplateRevisionName.of(
                          "[PROJECT]", "[LOCATION]", "[SPACE]", "[SHARED_TEMPLATE]", "[REVISION]")
                      .toString())
              .build();
      ApiFuture<FetchSharedTemplateRevisionAssessmentReportResponse> future =
          designCenterClient
              .fetchSharedTemplateRevisionAssessmentReportCallable()
              .futureCall(request);
      // Do something.
      FetchSharedTemplateRevisionAssessmentReportResponse response = future.get();
    }
  }
}
// [END designcenter_v1_generated_DesignCenter_FetchSharedTemplateRevisionAssessmentReport_async]
