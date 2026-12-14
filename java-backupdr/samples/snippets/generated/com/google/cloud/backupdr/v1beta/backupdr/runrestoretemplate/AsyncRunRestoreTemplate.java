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

package com.google.cloud.backupdr.v1beta.samples;

// [START backupdr_v1beta_generated_BackupDR_RunRestoreTemplate_async]
import com.google.api.core.ApiFuture;
import com.google.cloud.backupdr.v1beta.BackupDRClient;
import com.google.cloud.backupdr.v1beta.BackupName;
import com.google.cloud.backupdr.v1beta.RestoreTemplateName;
import com.google.cloud.backupdr.v1beta.RunRestoreTemplateRequest;
import com.google.longrunning.Operation;

public class AsyncRunRestoreTemplate {

  public static void main(String[] args) throws Exception {
    asyncRunRestoreTemplate();
  }

  public static void asyncRunRestoreTemplate() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (BackupDRClient backupDRClient = BackupDRClient.create()) {
      RunRestoreTemplateRequest request =
          RunRestoreTemplateRequest.newBuilder()
              .setName(
                  RestoreTemplateName.of("[PROJECT]", "[LOCATION]", "[RESTORE_TEMPLATE]")
                      .toString())
              .setBackup(
                  BackupName.of(
                          "[PROJECT]", "[LOCATION]", "[BACKUPVAULT]", "[DATASOURCE]", "[BACKUP]")
                      .toString())
              .setRequestId("requestId693933066")
              .build();
      ApiFuture<Operation> future = backupDRClient.runRestoreTemplateCallable().futureCall(request);
      // Do something.
      Operation response = future.get();
    }
  }
}
// [END backupdr_v1beta_generated_BackupDR_RunRestoreTemplate_async]
