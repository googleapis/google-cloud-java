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

package com.google.cloud.apihub.v1.samples;

// [START apihub_v1_generated_ApiHubPlugin_ManagePluginInstanceSourceData_PlugininstancenameManageplugininstancesourcedatarequestdatatypeManageplugininstancesourcedatarequestactionStringBytestring_sync]
import com.google.cloud.apihub.v1.ApiHubPluginClient;
import com.google.cloud.apihub.v1.ManagePluginInstanceSourceDataRequest;
import com.google.cloud.apihub.v1.ManagePluginInstanceSourceDataResponse;
import com.google.cloud.apihub.v1.PluginInstanceName;
import com.google.protobuf.ByteString;

public
class SyncManagePluginInstanceSourceDataPlugininstancenameManageplugininstancesourcedatarequestdatatypeManageplugininstancesourcedatarequestactionStringBytestring {

  public static void main(String[] args) throws Exception {
    syncManagePluginInstanceSourceDataPlugininstancenameManageplugininstancesourcedatarequestdatatypeManageplugininstancesourcedatarequestactionStringBytestring();
  }

  public static void
      syncManagePluginInstanceSourceDataPlugininstancenameManageplugininstancesourcedatarequestdatatypeManageplugininstancesourcedatarequestactionStringBytestring()
          throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (ApiHubPluginClient apiHubPluginClient = ApiHubPluginClient.create()) {
      PluginInstanceName name =
          PluginInstanceName.of("[PROJECT]", "[LOCATION]", "[PLUGIN]", "[INSTANCE]");
      ManagePluginInstanceSourceDataRequest.DataType dataType =
          ManagePluginInstanceSourceDataRequest.DataType.forNumber(0);
      ManagePluginInstanceSourceDataRequest.Action action =
          ManagePluginInstanceSourceDataRequest.Action.forNumber(0);
      String relativePath = "relativePath-70808303";
      ByteString data = ByteString.EMPTY;
      ManagePluginInstanceSourceDataResponse response =
          apiHubPluginClient.managePluginInstanceSourceData(
              name, dataType, action, relativePath, data);
    }
  }
}
// [END apihub_v1_generated_ApiHubPlugin_ManagePluginInstanceSourceData_PlugininstancenameManageplugininstancesourcedatarequestdatatypeManageplugininstancesourcedatarequestactionStringBytestring_sync]
