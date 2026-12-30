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

// [START aiplatform_v1beta1_generated_FeatureOnlineStoreService_StreamingFetchFeatureValues_async]
import com.google.api.gax.rpc.BidiStream;
import com.google.cloud.aiplatform.v1beta1.FeatureOnlineStoreServiceClient;
import com.google.cloud.aiplatform.v1beta1.FeatureViewDataFormat;
import com.google.cloud.aiplatform.v1beta1.FeatureViewDataKey;
import com.google.cloud.aiplatform.v1beta1.FeatureViewName;
import com.google.cloud.aiplatform.v1beta1.StreamingFetchFeatureValuesRequest;
import com.google.cloud.aiplatform.v1beta1.StreamingFetchFeatureValuesResponse;
import java.util.ArrayList;

public class AsyncStreamingFetchFeatureValues {

  public static void main(String[] args) throws Exception {
    asyncStreamingFetchFeatureValues();
  }

  public static void asyncStreamingFetchFeatureValues() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (FeatureOnlineStoreServiceClient featureOnlineStoreServiceClient =
        FeatureOnlineStoreServiceClient.create()) {
      BidiStream<StreamingFetchFeatureValuesRequest, StreamingFetchFeatureValuesResponse>
          bidiStream = featureOnlineStoreServiceClient.streamingFetchFeatureValuesCallable().call();
      StreamingFetchFeatureValuesRequest request =
          StreamingFetchFeatureValuesRequest.newBuilder()
              .setFeatureView(
                  FeatureViewName.of(
                          "[PROJECT]", "[LOCATION]", "[FEATURE_ONLINE_STORE]", "[FEATURE_VIEW]")
                      .toString())
              .addAllDataKeys(new ArrayList<FeatureViewDataKey>())
              .setDataFormat(FeatureViewDataFormat.forNumber(0))
              .build();
      bidiStream.send(request);
      for (StreamingFetchFeatureValuesResponse response : bidiStream) {
        // Do something when a response is received.
      }
    }
  }
}
// [END aiplatform_v1beta1_generated_FeatureOnlineStoreService_StreamingFetchFeatureValues_async]
