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

package com.google.cloud.vision.v1.samples;

// [START vision_v1_generated_ImageAnnotator_AsyncBatchAnnotateImages_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.vision.v1.AnnotateImageRequest;
import com.google.cloud.vision.v1.AsyncBatchAnnotateImagesRequest;
import com.google.cloud.vision.v1.AsyncBatchAnnotateImagesResponse;
import com.google.cloud.vision.v1.ImageAnnotatorClient;
import com.google.cloud.vision.v1.OperationMetadata;
import com.google.cloud.vision.v1.OutputConfig;
import java.util.ArrayList;
import java.util.HashMap;

public class AsyncAsyncBatchAnnotateImagesLRO {

  public static void main(String[] args) throws Exception {
    asyncAsyncBatchAnnotateImagesLRO();
  }

  public static void asyncAsyncBatchAnnotateImagesLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (ImageAnnotatorClient imageAnnotatorClient = ImageAnnotatorClient.create()) {
      AsyncBatchAnnotateImagesRequest request =
          AsyncBatchAnnotateImagesRequest.newBuilder()
              .addAllRequests(new ArrayList<AnnotateImageRequest>())
              .setOutputConfig(OutputConfig.newBuilder().build())
              .setParent("parent-995424086")
              .putAllLabels(new HashMap<String, String>())
              .build();
      OperationFuture<AsyncBatchAnnotateImagesResponse, OperationMetadata> future =
          imageAnnotatorClient.asyncBatchAnnotateImagesOperationCallable().futureCall(request);
      // Do something.
      AsyncBatchAnnotateImagesResponse response = future.get();
    }
  }
}
// [END vision_v1_generated_ImageAnnotator_AsyncBatchAnnotateImages_LRO_async]
