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

package com.google.cloud.ces.v1beta.samples;

// [START ces_v1beta_generated_EvaluationService_DeleteScheduledEvaluationRun_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.ces.v1beta.DeleteScheduledEvaluationRunRequest;
import com.google.cloud.ces.v1beta.EvaluationServiceClient;
import com.google.cloud.ces.v1beta.ScheduledEvaluationRunName;
import com.google.protobuf.Empty;

public class AsyncDeleteScheduledEvaluationRun {

  public static void main(String[] args) throws Exception {
    asyncDeleteScheduledEvaluationRun();
  }

  public static void asyncDeleteScheduledEvaluationRun() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (EvaluationServiceClient evaluationServiceClient = EvaluationServiceClient.create()) {
      DeleteScheduledEvaluationRunRequest request =
          DeleteScheduledEvaluationRunRequest.newBuilder()
              .setName(
                  ScheduledEvaluationRunName.of(
                          "[PROJECT]", "[LOCATION]", "[APP]", "[SCHEDULED_EVALUATION_RUN]")
                      .toString())
              .setEtag("etag3123477")
              .build();
      ApiFuture<Empty> future =
          evaluationServiceClient.deleteScheduledEvaluationRunCallable().futureCall(request);
      // Do something.
      future.get();
    }
  }
}
// [END ces_v1beta_generated_EvaluationService_DeleteScheduledEvaluationRun_async]
