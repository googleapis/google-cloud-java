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
 * A client to Cloud Commerce Consumer Procurement API
 *
 * <p>The interfaces provided are listed below, along with usage samples.
 *
 * <p>======================= LicenseManagementServiceClient =======================
 *
 * <p>Service Description: Service for managing licenses.
 *
 * <p>Sample for LicenseManagementServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (LicenseManagementServiceClient licenseManagementServiceClient =
 *     LicenseManagementServiceClient.create()) {
 *   String name = "name3373707";
 *   LicensePool response = licenseManagementServiceClient.getLicensePool(name);
 * }
 * }</pre>
 *
 * <p>======================= ConsumerProcurementServiceClient =======================
 *
 * <p>Service Description: ConsumerProcurementService allows customers to make purchases of products
 * served by the Cloud Commerce platform.
 *
 * <p>When purchases are made, the
 * [ConsumerProcurementService][google.cloud.commerce.consumer.procurement.v1.ConsumerProcurementService]
 * programs the appropriate backends, including both Google's own infrastructure, as well as
 * third-party systems, and to enable billing setup for charging for the procured item.
 *
 * <p>Sample for ConsumerProcurementServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ConsumerProcurementServiceClient consumerProcurementServiceClient =
 *     ConsumerProcurementServiceClient.create()) {
 *   String name = "name3373707";
 *   Order response = consumerProcurementServiceClient.getOrder(name);
 * }
 * }</pre>
 */
@Generated("by gapic-generator-java")
package com.google.cloud.commerce.consumer.procurement.v1;

import javax.annotation.Generated;
