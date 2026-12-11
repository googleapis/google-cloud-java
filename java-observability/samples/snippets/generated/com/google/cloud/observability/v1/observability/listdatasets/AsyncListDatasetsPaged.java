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

package com.google.cloud.observability.v1.samples;

// [START observability_v1_generated_Observability_ListDatasets_Paged_async]
import com.google.cloud.observability.v1.BucketName;
import com.google.cloud.observability.v1.Dataset;
import com.google.cloud.observability.v1.ListDatasetsRequest;
import com.google.cloud.observability.v1.ListDatasetsResponse;
import com.google.cloud.observability.v1.ObservabilityClient;
import com.google.common.base.Strings;

public class AsyncListDatasetsPaged {

  public static void main(String[] args) throws Exception {
    asyncListDatasetsPaged();
  }

  public static void asyncListDatasetsPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (ObservabilityClient observabilityClient = ObservabilityClient.create()) {
      ListDatasetsRequest request =
          ListDatasetsRequest.newBuilder()
              .setParent(BucketName.of("[PROJECT]", "[LOCATION]", "[BUCKET]").toString())
              .setPageSize(883849137)
              .setPageToken("pageToken873572522")
              .setShowDeleted(true)
              .build();
      while (true) {
        ListDatasetsResponse response = observabilityClient.listDatasetsCallable().call(request);
        for (Dataset element : response.getDatasetsList()) {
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
// [END observability_v1_generated_Observability_ListDatasets_Paged_async]
