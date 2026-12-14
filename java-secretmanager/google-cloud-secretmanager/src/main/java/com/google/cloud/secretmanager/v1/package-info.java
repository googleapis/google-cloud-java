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

/**
 * A client to Secret Manager API
 *
 * <p>The interfaces provided are listed below, along with usage samples.
 *
 * <p>======================= SecretOperationsServiceClient =======================
 *
 * <p>Service Description: Secret Operations Service
 *
 * <p>Manages backups of secrets. Implements a REST model with the following objects:
 *
 * <ul>
 *   <li>[Backup][google.cloud.secretmanager.v1.Backup]
 * </ul>
 *
 * <p>Note: `SecretOperationsService` is a regional service and must be called using regional
 * endpoints (`secretmanager.{location}.rep.googleapis.com`).
 *
 * <p>Sample for SecretOperationsServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (SecretOperationsServiceClient secretOperationsServiceClient =
 *     SecretOperationsServiceClient.create()) {
 *   BackupName name = BackupName.of("[PROJECT]", "[LOCATION]", "[BACKUP]");
 *   Backup response = secretOperationsServiceClient.getBackup(name);
 * }
 * }</pre>
 *
 * <p>======================= SecretManagerServiceClient =======================
 *
 * <p>Service Description: Secret Manager Service
 *
 * <p>Manages secrets and operations using those secrets. Implements a REST model with the following
 * objects:
 *
 * <ul>
 *   <li>[Secret][google.cloud.secretmanager.v1.Secret]
 *   <li>[SecretVersion][google.cloud.secretmanager.v1.SecretVersion]
 * </ul>
 *
 * <p>Sample for SecretManagerServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (SecretManagerServiceClient secretManagerServiceClient =
 *     SecretManagerServiceClient.create()) {
 *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
 *   String secretId = "secretId945974251";
 *   Secret secret = Secret.newBuilder().build();
 *   Secret response = secretManagerServiceClient.createSecret(parent, secretId, secret);
 * }
 * }</pre>
 */
@Generated("by gapic-generator-java")
package com.google.cloud.secretmanager.v1;

import javax.annotation.Generated;
