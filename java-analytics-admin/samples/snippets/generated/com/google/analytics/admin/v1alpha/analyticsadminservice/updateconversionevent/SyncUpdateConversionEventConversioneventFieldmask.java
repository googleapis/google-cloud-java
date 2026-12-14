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

package com.google.analytics.admin.v1alpha.samples;

// [START analyticsadmin_v1alpha_generated_AnalyticsAdminService_UpdateConversionEvent_ConversioneventFieldmask_sync]
import com.google.analytics.admin.v1alpha.AnalyticsAdminServiceClient;
import com.google.analytics.admin.v1alpha.ConversionEvent;
import com.google.protobuf.FieldMask;

public class SyncUpdateConversionEventConversioneventFieldmask {

  public static void main(String[] args) throws Exception {
    syncUpdateConversionEventConversioneventFieldmask();
  }

  public static void syncUpdateConversionEventConversioneventFieldmask() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (AnalyticsAdminServiceClient analyticsAdminServiceClient =
        AnalyticsAdminServiceClient.create()) {
      ConversionEvent conversionEvent = ConversionEvent.newBuilder().build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      ConversionEvent response =
          analyticsAdminServiceClient.updateConversionEvent(conversionEvent, updateMask);
    }
  }
}
// [END analyticsadmin_v1alpha_generated_AnalyticsAdminService_UpdateConversionEvent_ConversioneventFieldmask_sync]
