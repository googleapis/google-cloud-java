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

package com.google.showcase.v1beta1.samples;

// [START localhost7469_v1beta1_generated_Identity_CreateUser_StringStringIntStringBooleanDouble_sync]
import com.google.showcase.v1beta1.IdentityClient;
import com.google.showcase.v1beta1.User;

public class SyncCreateUserStringStringIntStringBooleanDouble {

  public static void main(String[] args) throws Exception {
    syncCreateUserStringStringIntStringBooleanDouble();
  }

  public static void syncCreateUserStringStringIntStringBooleanDouble() throws Exception {
    // This snippet has been automatically generated and should be regarded as a code template only.
    // It will require modifications to work:
    // - It may require correct/in-range values for request initialization.
    // - It may require specifying regional endpoints when creating the service client as shown in
    // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
    try (IdentityClient identityClient = IdentityClient.create()) {
      String displayName = "displayName1714148973";
      String email = "email96619420";
      int age = 96511;
      String nickname = "nickname70690926";
      boolean enableNotifications = true;
      double heightFeet = -1032737338;
      User response =
          identityClient.createUser(
              displayName, email, age, nickname, enableNotifications, heightFeet);
    }
  }
}
// [END localhost7469_v1beta1_generated_Identity_CreateUser_StringStringIntStringBooleanDouble_sync]
