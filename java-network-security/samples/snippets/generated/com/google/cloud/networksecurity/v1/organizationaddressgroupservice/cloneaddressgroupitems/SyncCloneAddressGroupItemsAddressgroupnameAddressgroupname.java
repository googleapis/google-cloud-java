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

package com.google.cloud.networksecurity.v1.samples;

// [START networksecurity_v1_generated_OrganizationAddressGroupService_CloneAddressGroupItems_AddressgroupnameAddressgroupname_sync]
import com.google.cloud.networksecurity.v1.AddressGroup;
import com.google.cloud.networksecurity.v1.AddressGroupName;
import com.google.cloud.networksecurity.v1.OrganizationAddressGroupServiceClient;

public class SyncCloneAddressGroupItemsAddressgroupnameAddressgroupname {

  public static void main(String[] args) throws Exception {
    syncCloneAddressGroupItemsAddressgroupnameAddressgroupname();
  }

  public static void syncCloneAddressGroupItemsAddressgroupnameAddressgroupname() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (OrganizationAddressGroupServiceClient organizationAddressGroupServiceClient =
        OrganizationAddressGroupServiceClient.create()) {
      AddressGroupName addressGroup =
          AddressGroupName.ofOrganizationLocationAddressGroupName(
              "[ORGANIZATION]", "[LOCATION]", "[ADDRESS_GROUP]");
      AddressGroupName sourceAddressGroup =
          AddressGroupName.ofOrganizationLocationAddressGroupName(
              "[ORGANIZATION]", "[LOCATION]", "[ADDRESS_GROUP]");
      AddressGroup response =
          organizationAddressGroupServiceClient
              .cloneAddressGroupItemsAsync(addressGroup, sourceAddressGroup)
              .get();
    }
  }
}
// [END networksecurity_v1_generated_OrganizationAddressGroupService_CloneAddressGroupItems_AddressgroupnameAddressgroupname_sync]
