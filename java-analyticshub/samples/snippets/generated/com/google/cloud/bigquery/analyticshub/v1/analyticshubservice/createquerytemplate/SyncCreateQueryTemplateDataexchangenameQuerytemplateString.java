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

package com.google.cloud.bigquery.analyticshub.v1.samples;

// [START analyticshub_v1_generated_AnalyticsHubService_CreateQueryTemplate_DataexchangenameQuerytemplateString_sync]
import com.google.cloud.bigquery.analyticshub.v1.AnalyticsHubServiceClient;
import com.google.cloud.bigquery.analyticshub.v1.DataExchangeName;
import com.google.cloud.bigquery.analyticshub.v1.QueryTemplate;

public class SyncCreateQueryTemplateDataexchangenameQuerytemplateString {

  public static void main(String[] args) throws Exception {
    syncCreateQueryTemplateDataexchangenameQuerytemplateString();
  }

  public static void syncCreateQueryTemplateDataexchangenameQuerytemplateString() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (AnalyticsHubServiceClient analyticsHubServiceClient = AnalyticsHubServiceClient.create()) {
      DataExchangeName parent = DataExchangeName.of("[PROJECT]", "[LOCATION]", "[DATA_EXCHANGE]");
      QueryTemplate queryTemplate = QueryTemplate.newBuilder().build();
      String queryTemplateId = "queryTemplateId-1884800483";
      QueryTemplate response =
          analyticsHubServiceClient.createQueryTemplate(parent, queryTemplate, queryTemplateId);
    }
  }
}
// [END analyticshub_v1_generated_AnalyticsHubService_CreateQueryTemplate_DataexchangenameQuerytemplateString_sync]
