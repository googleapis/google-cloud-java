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

package com.google.cloud.clouddms.v1.samples;

// [START datamigration_v1_generated_DataMigrationService_ConvertConversionWorkspace_LRO_async]
import com.google.api.gax.longrunning.OperationFuture;
import com.google.cloud.clouddms.v1.ConversionWorkspace;
import com.google.cloud.clouddms.v1.ConversionWorkspaceName;
import com.google.cloud.clouddms.v1.ConvertConversionWorkspaceRequest;
import com.google.cloud.clouddms.v1.DataMigrationServiceClient;
import com.google.cloud.clouddms.v1.OperationMetadata;

public class AsyncConvertConversionWorkspaceLRO {

  public static void main(String[] args) throws Exception {
    asyncConvertConversionWorkspaceLRO();
  }

  public static void asyncConvertConversionWorkspaceLRO() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (DataMigrationServiceClient dataMigrationServiceClient =
        DataMigrationServiceClient.create()) {
      ConvertConversionWorkspaceRequest request =
          ConvertConversionWorkspaceRequest.newBuilder()
              .setName(
                  ConversionWorkspaceName.of("[PROJECT]", "[LOCATION]", "[CONVERSION_WORKSPACE]")
                      .toString())
              .setAutoCommit(true)
              .setFilter("filter-1274492040")
              .setConvertFullPath(true)
              .build();
      OperationFuture<ConversionWorkspace, OperationMetadata> future =
          dataMigrationServiceClient
              .convertConversionWorkspaceOperationCallable()
              .futureCall(request);
      // Do something.
      ConversionWorkspace response = future.get();
    }
  }
}
// [END datamigration_v1_generated_DataMigrationService_ConvertConversionWorkspace_LRO_async]
