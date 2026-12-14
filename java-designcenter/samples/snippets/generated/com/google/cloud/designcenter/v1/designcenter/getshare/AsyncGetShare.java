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

// [START designcenter_v1_generated_DesignCenter_GetShare_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.designcenter.v1.DesignCenterClient;
import com.google.cloud.designcenter.v1.GetShareRequest;
import com.google.cloud.designcenter.v1.Share;
import com.google.cloud.designcenter.v1.ShareName;

public class AsyncGetShare {

  public static void main(String[] args) throws Exception {
    asyncGetShare();
  }

  public static void asyncGetShare() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DesignCenterClient designCenterClient = DesignCenterClient.create()) {
      GetShareRequest request =
          GetShareRequest.newBuilder()
              .setName(
                  ShareName.of("[PROJECT]", "[LOCATION]", "[SPACE]", "[CATALOG]", "[SHARE]")
                      .toString())
              .build();
      ApiFuture<Share> future = designCenterClient.getShareCallable().futureCall(request);
      // Do something.
      Share response = future.get();
    }
  }
}
// [END designcenter_v1_generated_DesignCenter_GetShare_async]
