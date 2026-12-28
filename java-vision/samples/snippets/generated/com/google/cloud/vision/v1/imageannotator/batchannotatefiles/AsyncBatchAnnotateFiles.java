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

// [START vision_v1_generated_ImageAnnotator_BatchAnnotateFiles_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.vision.v1.AnnotateFileRequest;
import com.google.cloud.vision.v1.BatchAnnotateFilesRequest;
import com.google.cloud.vision.v1.BatchAnnotateFilesResponse;
import com.google.cloud.vision.v1.ImageAnnotatorClient;
import java.util.ArrayList;
import java.util.HashMap;

public class AsyncBatchAnnotateFiles {

  public static void main(String[] args) throws Exception {
    asyncBatchAnnotateFiles();
  }

  public static void asyncBatchAnnotateFiles() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (ImageAnnotatorClient imageAnnotatorClient = ImageAnnotatorClient.create()) {
      BatchAnnotateFilesRequest request =
          BatchAnnotateFilesRequest.newBuilder()
              .addAllRequests(new ArrayList<AnnotateFileRequest>())
              .setParent("parent-995424086")
              .putAllLabels(new HashMap<String, String>())
              .build();
      ApiFuture<BatchAnnotateFilesResponse> future =
          imageAnnotatorClient.batchAnnotateFilesCallable().futureCall(request);
      // Do something.
      BatchAnnotateFilesResponse response = future.get();
    }
  }
}
// [END vision_v1_generated_ImageAnnotator_BatchAnnotateFiles_async]
