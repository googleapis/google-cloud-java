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

package com.google.cloud.video.livestream.v1.samples;

// [START livestream_v1_generated_LivestreamService_CreateClip_ChannelnameClipString_sync]
import com.google.cloud.video.livestream.v1.ChannelName;
import com.google.cloud.video.livestream.v1.Clip;
import com.google.cloud.video.livestream.v1.LivestreamServiceClient;

public class SyncCreateClipChannelnameClipString {

  public static void main(String[] args) throws Exception {
    syncCreateClipChannelnameClipString();
  }

  public static void syncCreateClipChannelnameClipString() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (LivestreamServiceClient livestreamServiceClient = LivestreamServiceClient.create()) {
      ChannelName parent = ChannelName.of("[PROJECT]", "[LOCATION]", "[CHANNEL]");
      Clip clip = Clip.newBuilder().build();
      String clipId = "clipId-1357703029";
      Clip response = livestreamServiceClient.createClipAsync(parent, clip, clipId).get();
    }
  }
}
// [END livestream_v1_generated_LivestreamService_CreateClip_ChannelnameClipString_sync]
