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

package com.google.cloud.edgecontainer.v1.samples;

// [START edgecontainer_v1_generated_EdgeContainer_UpgradeCluster_ClusternameStringUpgradeclusterrequestschedule_sync]
import com.google.cloud.edgecontainer.v1.Cluster;
import com.google.cloud.edgecontainer.v1.ClusterName;
import com.google.cloud.edgecontainer.v1.EdgeContainerClient;
import com.google.cloud.edgecontainer.v1.UpgradeClusterRequest;

public class SyncUpgradeClusterClusternameStringUpgradeclusterrequestschedule {

  public static void main(String[] args) throws Exception {
    syncUpgradeClusterClusternameStringUpgradeclusterrequestschedule();
  }

  public static void syncUpgradeClusterClusternameStringUpgradeclusterrequestschedule()
      throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (EdgeContainerClient edgeContainerClient = EdgeContainerClient.create()) {
      ClusterName name = ClusterName.of("[PROJECT]", "[LOCATION]", "[CLUSTER]");
      String targetVersion = "targetVersion-1639412217";
      UpgradeClusterRequest.Schedule schedule = UpgradeClusterRequest.Schedule.forNumber(0);
      Cluster response =
          edgeContainerClient.upgradeClusterAsync(name, targetVersion, schedule).get();
    }
  }
}
// [END edgecontainer_v1_generated_EdgeContainer_UpgradeCluster_ClusternameStringUpgradeclusterrequestschedule_sync]
