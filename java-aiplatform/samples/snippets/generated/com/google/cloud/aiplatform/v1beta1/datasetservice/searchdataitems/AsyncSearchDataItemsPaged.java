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

package com.google.cloud.aiplatform.v1beta1.samples;

// [START aiplatform_v1beta1_generated_DatasetService_SearchDataItems_Paged_async]
import com.google.cloud.aiplatform.v1beta1.DataItemView;
import com.google.cloud.aiplatform.v1beta1.DatasetName;
import com.google.cloud.aiplatform.v1beta1.DatasetServiceClient;
import com.google.cloud.aiplatform.v1beta1.SavedQueryName;
import com.google.cloud.aiplatform.v1beta1.SearchDataItemsRequest;
import com.google.cloud.aiplatform.v1beta1.SearchDataItemsResponse;
import com.google.common.base.Strings;
import com.google.protobuf.FieldMask;
import java.util.ArrayList;

public class AsyncSearchDataItemsPaged {

  public static void main(String[] args) throws Exception {
    asyncSearchDataItemsPaged();
  }

  public static void asyncSearchDataItemsPaged() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DatasetServiceClient datasetServiceClient = DatasetServiceClient.create()) {
      SearchDataItemsRequest request =
          SearchDataItemsRequest.newBuilder()
              .setDataset(DatasetName.of("[PROJECT]", "[LOCATION]", "[DATASET]").toString())
              .setSavedQuery(
                  SavedQueryName.of("[PROJECT]", "[LOCATION]", "[DATASET]", "[SAVED_QUERY]")
                      .toString())
              .setDataLabelingJob("dataLabelingJob951814757")
              .setDataItemFilter("dataItemFilter1487804341")
              .setAnnotationsFilter("annotationsFilter-583841860")
              .addAllAnnotationFilters(new ArrayList<String>())
              .setFieldMask(FieldMask.newBuilder().build())
              .setAnnotationsLimit(134561504)
              .setPageSize(883849137)
              .setOrderBy("orderBy-1207110587")
              .setPageToken("pageToken873572522")
              .build();
      while (true) {
        SearchDataItemsResponse response =
            datasetServiceClient.searchDataItemsCallable().call(request);
        for (DataItemView element : response.getDataItemViewsList()) {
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
// [END aiplatform_v1beta1_generated_DatasetService_SearchDataItems_Paged_async]
