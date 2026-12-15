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
 * A client to Google Ad Manager API
 *
 * <p>The interfaces provided are listed below, along with usage samples.
 *
 * <p>======================= AdCategoryServiceClient =======================
 *
 * <p>Service Description: Provides methods for reading `AdCategory` objects.
 *
 * <p>Sample for AdCategoryServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (AdCategoryServiceClient adCategoryServiceClient = AdCategoryServiceClient.create()) {
 *   AdCategoryName name = AdCategoryName.of("[NETWORK_CODE]", "[AD_CATEGORY]");
 *   AdCategory response = adCategoryServiceClient.getAdCategory(name);
 * }
 * }</pre>
 *
 * <p>======================= AdProductServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `AdProduct` objects.
 *
 * <p>Sample for AdProductServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (AdProductServiceClient adProductServiceClient = AdProductServiceClient.create()) {
 *   AdProductName name = AdProductName.of("[NETWORK_CODE]", "[AD_PRODUCT]");
 *   AdProduct response = adProductServiceClient.getAdProduct(name);
 * }
 * }</pre>
 *
 * <p>======================= AdReviewCenterAdServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `AdReviewCenterAd` objects.
 *
 * <p>Sample for AdReviewCenterAdServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (AdReviewCenterAdServiceClient adReviewCenterAdServiceClient =
 *     AdReviewCenterAdServiceClient.create()) {
 *   WebPropertyName parent = WebPropertyName.of("[NETWORK_CODE]", "[WEB_PROPERTY]");
 *   FetchAdReviewCenterCustomLabelsResponse response =
 *       adReviewCenterAdServiceClient.fetchAdReviewCenterCustomLabels(parent);
 * }
 * }</pre>
 *
 * <p>======================= AdRuleServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `AdRule` objects.
 *
 * <p>Sample for AdRuleServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (AdRuleServiceClient adRuleServiceClient = AdRuleServiceClient.create()) {
 *   AdRuleName name = AdRuleName.of("[NETWORK_CODE]", "[AD_RULE]");
 *   AdRule response = adRuleServiceClient.getAdRule(name);
 * }
 * }</pre>
 *
 * <p>======================= AdSpotServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `AdSpot` objects.
 *
 * <p>Sample for AdSpotServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (AdSpotServiceClient adSpotServiceClient = AdSpotServiceClient.create()) {
 *   AdSpotName name = AdSpotName.of("[NETWORK_CODE]", "[AD_SPOT]");
 *   AdSpot response = adSpotServiceClient.getAdSpot(name);
 * }
 * }</pre>
 *
 * <p>======================= AdUnitServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling AdUnit objects.
 *
 * <p>Sample for AdUnitServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (AdUnitServiceClient adUnitServiceClient = AdUnitServiceClient.create()) {
 *   AdUnitName name = AdUnitName.of("[NETWORK_CODE]", "[AD_UNIT]");
 *   AdUnit response = adUnitServiceClient.getAdUnit(name);
 * }
 * }</pre>
 *
 * <p>======================= ApplicationServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `Application` objects.
 *
 * <p>Sample for ApplicationServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ApplicationServiceClient applicationServiceClient = ApplicationServiceClient.create()) {
 *   ApplicationName name = ApplicationName.of("[NETWORK_CODE]", "[APPLICATION]");
 *   Application response = applicationServiceClient.getApplication(name);
 * }
 * }</pre>
 *
 * <p>======================= AudienceSegmentCategoryServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `AudienceSegmentCategory` objects.
 *
 * <p>Sample for AudienceSegmentCategoryServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (AudienceSegmentCategoryServiceClient audienceSegmentCategoryServiceClient =
 *     AudienceSegmentCategoryServiceClient.create()) {
 *   AudienceSegmentCategoryName name =
 *       AudienceSegmentCategoryName.of("[NETWORK_CODE]", "[AUDIENCE_SEGMENT_CATEGORY]");
 *   AudienceSegmentCategory response =
 *       audienceSegmentCategoryServiceClient.getAudienceSegmentCategory(name);
 * }
 * }</pre>
 *
 * <p>======================= AudienceSegmentServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `AudienceSegment` objects.
 *
 * <p>Sample for AudienceSegmentServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (AudienceSegmentServiceClient audienceSegmentServiceClient =
 *     AudienceSegmentServiceClient.create()) {
 *   AudienceSegmentName name = AudienceSegmentName.of("[NETWORK_CODE]", "[AUDIENCE_SEGMENT]");
 *   AudienceSegment response = audienceSegmentServiceClient.getAudienceSegment(name);
 * }
 * }</pre>
 *
 * <p>======================= BandwidthGroupServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `BandwidthGroup` objects.
 *
 * <p>Sample for BandwidthGroupServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (BandwidthGroupServiceClient bandwidthGroupServiceClient =
 *     BandwidthGroupServiceClient.create()) {
 *   BandwidthGroupName name = BandwidthGroupName.of("[NETWORK_CODE]", "[BANDWIDTH_GROUP]");
 *   BandwidthGroup response = bandwidthGroupServiceClient.getBandwidthGroup(name);
 * }
 * }</pre>
 *
 * <p>======================= BidderServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `Bidder` objects.
 *
 * <p>Sample for BidderServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (BidderServiceClient bidderServiceClient = BidderServiceClient.create()) {
 *   BidderName name = BidderName.of("[NETWORK_CODE]", "[BIDDER]");
 *   Bidder response = bidderServiceClient.getBidder(name);
 * }
 * }</pre>
 *
 * <p>======================= BreakTemplateServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `BreakTemplate` objects.
 *
 * <p>Sample for BreakTemplateServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (BreakTemplateServiceClient breakTemplateServiceClient =
 *     BreakTemplateServiceClient.create()) {
 *   BreakTemplateName name = BreakTemplateName.of("[NETWORK_CODE]", "[BREAK_TEMPLATE]");
 *   BreakTemplate response = breakTemplateServiceClient.getBreakTemplate(name);
 * }
 * }</pre>
 *
 * <p>======================= BrowserLanguageServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `BrowserLanguage` objects.
 *
 * <p>Sample for BrowserLanguageServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (BrowserLanguageServiceClient browserLanguageServiceClient =
 *     BrowserLanguageServiceClient.create()) {
 *   BrowserLanguageName name = BrowserLanguageName.of("[NETWORK_CODE]", "[BROWSER_LANGUAGE]");
 *   BrowserLanguage response = browserLanguageServiceClient.getBrowserLanguage(name);
 * }
 * }</pre>
 *
 * <p>======================= BrowserServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `Browser` objects.
 *
 * <p>Sample for BrowserServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (BrowserServiceClient browserServiceClient = BrowserServiceClient.create()) {
 *   BrowserName name = BrowserName.of("[NETWORK_CODE]", "[BROWSER]");
 *   Browser response = browserServiceClient.getBrowser(name);
 * }
 * }</pre>
 *
 * <p>======================= CdnConfigServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `CdnConfig` objects.
 *
 * <p>Sample for CdnConfigServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (CdnConfigServiceClient cdnConfigServiceClient = CdnConfigServiceClient.create()) {
 *   CdnConfigName name = CdnConfigName.of("[NETWORK_CODE]", "[CDN_CONFIG]");
 *   CdnConfig response = cdnConfigServiceClient.getCdnConfig(name);
 * }
 * }</pre>
 *
 * <p>======================= ChangeEventServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `ChangeEvent` objects.
 *
 * <p>Sample for ChangeEventServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ChangeEventServiceClient changeEventServiceClient = ChangeEventServiceClient.create()) {
 *   ChangeEventName name = ChangeEventName.of("[NETWORK_CODE]", "[CHANGE_EVENT]");
 *   ChangeEvent response = changeEventServiceClient.getChangeEvent(name);
 * }
 * }</pre>
 *
 * <p>======================= ChildPublisherServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling
 * [ChildPublisher][google.ads.admanager.v1.ChildPublisher] objects.
 *
 * <p>Sample for ChildPublisherServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ChildPublisherServiceClient childPublisherServiceClient =
 *     ChildPublisherServiceClient.create()) {
 *   ChildPublisherName name = ChildPublisherName.of("[NETWORK_CODE]", "[CHILD_PUBLISHER]");
 *   ChildPublisher response = childPublisherServiceClient.getChildPublisher(name);
 * }
 * }</pre>
 *
 * <p>======================= CmsMetadataKeyServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `CmsMetadataKey` objects.
 *
 * <p>Sample for CmsMetadataKeyServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (CmsMetadataKeyServiceClient cmsMetadataKeyServiceClient =
 *     CmsMetadataKeyServiceClient.create()) {
 *   CmsMetadataKeyName name = CmsMetadataKeyName.of("[NETWORK_CODE]", "[CMS_METADATA_KEY]");
 *   CmsMetadataKey response = cmsMetadataKeyServiceClient.getCmsMetadataKey(name);
 * }
 * }</pre>
 *
 * <p>======================= CmsMetadataValueServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `CmsMetadataValue` objects.
 *
 * <p>Sample for CmsMetadataValueServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (CmsMetadataValueServiceClient cmsMetadataValueServiceClient =
 *     CmsMetadataValueServiceClient.create()) {
 *   CmsMetadataValueName name = CmsMetadataValueName.of("[NETWORK_CODE]", "[CMS_METADATA_VALUE]");
 *   CmsMetadataValue response = cmsMetadataValueServiceClient.getCmsMetadataValue(name);
 * }
 * }</pre>
 *
 * <p>======================= CompanyServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling [Company][google.ads.admanager.v1.Company]
 * objects.
 *
 * <p>Sample for CompanyServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (CompanyServiceClient companyServiceClient = CompanyServiceClient.create()) {
 *   CompanyName name = CompanyName.of("[NETWORK_CODE]", "[COMPANY]");
 *   Company response = companyServiceClient.getCompany(name);
 * }
 * }</pre>
 *
 * <p>======================= ContactServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `Contact` objects.
 *
 * <p>Sample for ContactServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ContactServiceClient contactServiceClient = ContactServiceClient.create()) {
 *   ContactName name = ContactName.of("[NETWORK_CODE]", "[CONTACT]");
 *   Contact response = contactServiceClient.getContact(name);
 * }
 * }</pre>
 *
 * <p>======================= ContentBundleServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `ContentBundle` objects.
 *
 * <p>Sample for ContentBundleServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ContentBundleServiceClient contentBundleServiceClient =
 *     ContentBundleServiceClient.create()) {
 *   ContentBundleName name = ContentBundleName.of("[NETWORK_CODE]", "[CONTENT_BUNDLE]");
 *   ContentBundle response = contentBundleServiceClient.getContentBundle(name);
 * }
 * }</pre>
 *
 * <p>======================= ContentLabelServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `ContentLabel` objects.
 *
 * <p>Sample for ContentLabelServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ContentLabelServiceClient contentLabelServiceClient = ContentLabelServiceClient.create()) {
 *   ContentLabelName name = ContentLabelName.of("[NETWORK_CODE]", "[CONTENT_LABEL]");
 *   ContentLabel response = contentLabelServiceClient.getContentLabel(name);
 * }
 * }</pre>
 *
 * <p>======================= ContentServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `Content` objects.
 *
 * <p>Sample for ContentServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ContentServiceClient contentServiceClient = ContentServiceClient.create()) {
 *   ContentName name = ContentName.of("[NETWORK_CODE]", "[CONTENT]");
 *   Content response = contentServiceClient.getContent(name);
 * }
 * }</pre>
 *
 * <p>======================= CreativeServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `Creative` objects.
 *
 * <p>Sample for CreativeServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (CreativeServiceClient creativeServiceClient = CreativeServiceClient.create()) {
 *   CreativeName name = CreativeName.of("[NETWORK_CODE]", "[CREATIVE]");
 *   Creative response = creativeServiceClient.getCreative(name);
 * }
 * }</pre>
 *
 * <p>======================= CreativeSetServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `CreativeSet` objects.
 *
 * <p>Sample for CreativeSetServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (CreativeSetServiceClient creativeSetServiceClient = CreativeSetServiceClient.create()) {
 *   CreativeSetName name = CreativeSetName.of("[NETWORK_CODE]", "[CREATIVE_SET]");
 *   CreativeSet response = creativeSetServiceClient.getCreativeSet(name);
 * }
 * }</pre>
 *
 * <p>======================= CreativeTemplateServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `CreativeTemplate` objects.
 *
 * <p>Sample for CreativeTemplateServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (CreativeTemplateServiceClient creativeTemplateServiceClient =
 *     CreativeTemplateServiceClient.create()) {
 *   CreativeTemplateName name = CreativeTemplateName.of("[NETWORK_CODE]", "[CREATIVE_TEMPLATE]");
 *   CreativeTemplate response = creativeTemplateServiceClient.getCreativeTemplate(name);
 * }
 * }</pre>
 *
 * <p>======================= CreativeWrapperServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `CreativeWrapper` objects.
 *
 * <p>Sample for CreativeWrapperServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (CreativeWrapperServiceClient creativeWrapperServiceClient =
 *     CreativeWrapperServiceClient.create()) {
 *   CreativeWrapperName name = CreativeWrapperName.of("[NETWORK_CODE]", "[CREATIVE_WRAPPER]");
 *   CreativeWrapper response = creativeWrapperServiceClient.getCreativeWrapper(name);
 * }
 * }</pre>
 *
 * <p>======================= CustomFieldServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `CustomField` objects.
 *
 * <p>Sample for CustomFieldServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (CustomFieldServiceClient customFieldServiceClient = CustomFieldServiceClient.create()) {
 *   CustomFieldName name = CustomFieldName.of("[NETWORK_CODE]", "[CUSTOM_FIELD]");
 *   CustomField response = customFieldServiceClient.getCustomField(name);
 * }
 * }</pre>
 *
 * <p>======================= CustomTargetingKeyServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `CustomTargetingKey` objects.
 *
 * <p>Sample for CustomTargetingKeyServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (CustomTargetingKeyServiceClient customTargetingKeyServiceClient =
 *     CustomTargetingKeyServiceClient.create()) {
 *   CustomTargetingKeyName name =
 *       CustomTargetingKeyName.of("[NETWORK_CODE]", "[CUSTOM_TARGETING_KEY]");
 *   CustomTargetingKey response = customTargetingKeyServiceClient.getCustomTargetingKey(name);
 * }
 * }</pre>
 *
 * <p>======================= CustomTargetingValueServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `CustomTargetingValue` objects.
 *
 * <p>Sample for CustomTargetingValueServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (CustomTargetingValueServiceClient customTargetingValueServiceClient =
 *     CustomTargetingValueServiceClient.create()) {
 *   CustomTargetingValueName name =
 *       CustomTargetingValueName.of("[NETWORK_CODE]", "[CUSTOM_TARGETING_VALUE]");
 *   CustomTargetingValue response =
 *       customTargetingValueServiceClient.getCustomTargetingValue(name);
 * }
 * }</pre>
 *
 * <p>======================= DaiAuthenticationKeyServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `DaiAuthenticationKey` objects.
 *
 * <p>Sample for DaiAuthenticationKeyServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (DaiAuthenticationKeyServiceClient daiAuthenticationKeyServiceClient =
 *     DaiAuthenticationKeyServiceClient.create()) {
 *   DaiAuthenticationKeyName name =
 *       DaiAuthenticationKeyName.of("[NETWORK_CODE]", "[DAI_AUTHENTICATION_KEY]");
 *   DaiAuthenticationKey response =
 *       daiAuthenticationKeyServiceClient.getDaiAuthenticationKey(name);
 * }
 * }</pre>
 *
 * <p>======================= DaiEncodingProfileServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `DaiEncodingProfile` objects.
 *
 * <p>Sample for DaiEncodingProfileServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (DaiEncodingProfileServiceClient daiEncodingProfileServiceClient =
 *     DaiEncodingProfileServiceClient.create()) {
 *   DaiEncodingProfileName name =
 *       DaiEncodingProfileName.of("[NETWORK_CODE]", "[DAI_ENCODING_PROFILE]");
 *   DaiEncodingProfile response = daiEncodingProfileServiceClient.getDaiEncodingProfile(name);
 * }
 * }</pre>
 *
 * <p>======================= DaiSessionServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `DaiSession` objects.
 *
 * <p>Sample for DaiSessionServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (DaiSessionServiceClient daiSessionServiceClient = DaiSessionServiceClient.create()) {
 *   DaiSessionName name = DaiSessionName.of("[NETWORK_CODE]", "[DAI_SESSION]");
 *   DaiSession response = daiSessionServiceClient.getDaiSession(name);
 * }
 * }</pre>
 *
 * <p>======================= DeviceCapabilityServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `DeviceCapability` objects.
 *
 * <p>Sample for DeviceCapabilityServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (DeviceCapabilityServiceClient deviceCapabilityServiceClient =
 *     DeviceCapabilityServiceClient.create()) {
 *   DeviceCapabilityName name = DeviceCapabilityName.of("[NETWORK_CODE]", "[DEVICE_CAPABILITY]");
 *   DeviceCapability response = deviceCapabilityServiceClient.getDeviceCapability(name);
 * }
 * }</pre>
 *
 * <p>======================= DeviceCategoryServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `DeviceCategory` objects.
 *
 * <p>Sample for DeviceCategoryServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (DeviceCategoryServiceClient deviceCategoryServiceClient =
 *     DeviceCategoryServiceClient.create()) {
 *   DeviceCategoryName name = DeviceCategoryName.of("[NETWORK_CODE]", "[DEVICE_CATEGORY]");
 *   DeviceCategory response = deviceCategoryServiceClient.getDeviceCategory(name);
 * }
 * }</pre>
 *
 * <p>======================= DeviceManufacturerServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `DeviceManufacturer` objects.
 *
 * <p>Sample for DeviceManufacturerServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (DeviceManufacturerServiceClient deviceManufacturerServiceClient =
 *     DeviceManufacturerServiceClient.create()) {
 *   DeviceManufacturerName name =
 *       DeviceManufacturerName.of("[NETWORK_CODE]", "[DEVICE_MANUFACTURER]");
 *   DeviceManufacturer response = deviceManufacturerServiceClient.getDeviceManufacturer(name);
 * }
 * }</pre>
 *
 * <p>======================= EntitySignalsMappingServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `EntitySignalsMapping` objects.
 *
 * <p>Sample for EntitySignalsMappingServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (EntitySignalsMappingServiceClient entitySignalsMappingServiceClient =
 *     EntitySignalsMappingServiceClient.create()) {
 *   EntitySignalsMappingName name =
 *       EntitySignalsMappingName.of("[NETWORK_CODE]", "[ENTITY_SIGNALS_MAPPING]");
 *   EntitySignalsMapping response =
 *       entitySignalsMappingServiceClient.getEntitySignalsMapping(name);
 * }
 * }</pre>
 *
 * <p>======================= ExchangeAdvertiserServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `ExchangeAdvertiser` objects.
 *
 * <p>Sample for ExchangeAdvertiserServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ExchangeAdvertiserServiceClient exchangeAdvertiserServiceClient =
 *     ExchangeAdvertiserServiceClient.create()) {
 *   ExchangeAdvertiserName name =
 *       ExchangeAdvertiserName.of("[NETWORK_CODE]", "[EXCHANGE_ADVERTISER]");
 *   ExchangeAdvertiser response = exchangeAdvertiserServiceClient.getExchangeAdvertiser(name);
 * }
 * }</pre>
 *
 * <p>======================= ExchangeBrandServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `ExchangeBrand` objects.
 *
 * <p>Sample for ExchangeBrandServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ExchangeBrandServiceClient exchangeBrandServiceClient =
 *     ExchangeBrandServiceClient.create()) {
 *   ExchangeBrandName name = ExchangeBrandName.of("[NETWORK_CODE]", "[EXCHANGE_BRAND]");
 *   ExchangeBrand response = exchangeBrandServiceClient.getExchangeBrand(name);
 * }
 * }</pre>
 *
 * <p>======================= ForecastAdjustmentServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `ForecastAdjustment` objects.
 *
 * <p>Sample for ForecastAdjustmentServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ForecastAdjustmentServiceClient forecastAdjustmentServiceClient =
 *     ForecastAdjustmentServiceClient.create()) {
 *   ForecastAdjustmentName name =
 *       ForecastAdjustmentName.of("[NETWORK_CODE]", "[FORECAST_ADJUSTMENT]");
 *   ForecastAdjustment response = forecastAdjustmentServiceClient.getForecastAdjustment(name);
 * }
 * }</pre>
 *
 * <p>======================= ForecastServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling forecasting actions.
 *
 * <p>Sample for ForecastServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ForecastServiceClient forecastServiceClient = ForecastServiceClient.create()) {
 *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
 *   RunAvailabilityForecastResponse response =
 *       forecastServiceClient.runAvailabilityForecast(parent);
 * }
 * }</pre>
 *
 * <p>======================= GeoTargetServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `GeoTarget` objects.
 *
 * <p>Sample for GeoTargetServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (GeoTargetServiceClient geoTargetServiceClient = GeoTargetServiceClient.create()) {
 *   GeoTargetName name = GeoTargetName.of("[NETWORK_CODE]", "[GEO_TARGET]");
 *   GeoTarget response = geoTargetServiceClient.getGeoTarget(name);
 * }
 * }</pre>
 *
 * <p>======================= LabelServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `Label` objects.
 *
 * <p>Sample for LabelServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (LabelServiceClient labelServiceClient = LabelServiceClient.create()) {
 *   LabelName name = LabelName.of("[NETWORK_CODE]", "[LABEL]");
 *   Label response = labelServiceClient.getLabel(name);
 * }
 * }</pre>
 *
 * <p>======================= LineItemCreativeAssociationServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `LineItemCreativeAssociation` objects.
 *
 * <p>Sample for LineItemCreativeAssociationServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (LineItemCreativeAssociationServiceClient lineItemCreativeAssociationServiceClient =
 *     LineItemCreativeAssociationServiceClient.create()) {
 *   LineItemCreativeAssociationName name =
 *       LineItemCreativeAssociationName.of("[NETWORK_CODE]", "[LINE_ITEM]", "[CREATIVE]");
 *   LineItemCreativeAssociation response =
 *       lineItemCreativeAssociationServiceClient.getLineItemCreativeAssociation(name);
 * }
 * }</pre>
 *
 * <p>======================= LineItemServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `LineItem` objects.
 *
 * <p>Sample for LineItemServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (LineItemServiceClient lineItemServiceClient = LineItemServiceClient.create()) {
 *   LineItemName name = LineItemName.of("[NETWORK_CODE]", "[LINE_ITEM]");
 *   LineItem response = lineItemServiceClient.getLineItem(name);
 * }
 * }</pre>
 *
 * <p>======================= LineItemTemplateServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `LineItemTemplate` objects.
 *
 * <p>Sample for LineItemTemplateServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (LineItemTemplateServiceClient lineItemTemplateServiceClient =
 *     LineItemTemplateServiceClient.create()) {
 *   LineItemTemplateName name = LineItemTemplateName.of("[NETWORK_CODE]", "[LINE_ITEM_TEMPLATE]");
 *   LineItemTemplate response = lineItemTemplateServiceClient.getLineItemTemplate(name);
 * }
 * }</pre>
 *
 * <p>======================= LinkedDeviceServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `LinkedDevice` objects.
 *
 * <p>Sample for LinkedDeviceServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (LinkedDeviceServiceClient linkedDeviceServiceClient = LinkedDeviceServiceClient.create()) {
 *   LinkedDeviceName name = LinkedDeviceName.of("[NETWORK_CODE]", "[LINKED_DEVICE]");
 *   LinkedDevice response = linkedDeviceServiceClient.getLinkedDevice(name);
 * }
 * }</pre>
 *
 * <p>======================= LiveStreamServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `LiveStream` objects.
 *
 * <p>Sample for LiveStreamServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (LiveStreamServiceClient liveStreamServiceClient = LiveStreamServiceClient.create()) {
 *   LiveStreamName name = LiveStreamName.of("[NETWORK_CODE]", "[LIVE_STREAM]");
 *   LiveStream response = liveStreamServiceClient.getLiveStream(name);
 * }
 * }</pre>
 *
 * <p>======================= McmEarningsServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `McmEarnings` objects.
 *
 * <p>Sample for McmEarningsServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (McmEarningsServiceClient mcmEarningsServiceClient = McmEarningsServiceClient.create()) {
 *   NetworkName parent = NetworkName.of("[NETWORK_CODE]");
 *   for (McmEarnings element : mcmEarningsServiceClient.fetchMcmEarnings(parent).iterateAll()) {
 *     // doThingsWith(element);
 *   }
 * }
 * }</pre>
 *
 * <p>======================= MobileCarrierServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `MobileCarrier` objects.
 *
 * <p>Sample for MobileCarrierServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (MobileCarrierServiceClient mobileCarrierServiceClient =
 *     MobileCarrierServiceClient.create()) {
 *   MobileCarrierName name = MobileCarrierName.of("[NETWORK_CODE]", "[MOBILE_CARRIER]");
 *   MobileCarrier response = mobileCarrierServiceClient.getMobileCarrier(name);
 * }
 * }</pre>
 *
 * <p>======================= MobileDeviceServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `MobileDevice` objects.
 *
 * <p>Sample for MobileDeviceServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (MobileDeviceServiceClient mobileDeviceServiceClient = MobileDeviceServiceClient.create()) {
 *   MobileDeviceName name = MobileDeviceName.of("[NETWORK_CODE]", "[MOBILE_DEVICE]");
 *   MobileDevice response = mobileDeviceServiceClient.getMobileDevice(name);
 * }
 * }</pre>
 *
 * <p>======================= MobileDeviceSubmodelServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `MobileDeviceSubmodel` objects.
 *
 * <p>Sample for MobileDeviceSubmodelServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (MobileDeviceSubmodelServiceClient mobileDeviceSubmodelServiceClient =
 *     MobileDeviceSubmodelServiceClient.create()) {
 *   MobileDeviceSubmodelName name =
 *       MobileDeviceSubmodelName.of("[NETWORK_CODE]", "[MOBILE_DEVICE_SUBMODEL]");
 *   MobileDeviceSubmodel response =
 *       mobileDeviceSubmodelServiceClient.getMobileDeviceSubmodel(name);
 * }
 * }</pre>
 *
 * <p>======================= NativeStyleServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `NativeStyle` objects.
 *
 * <p>Sample for NativeStyleServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (NativeStyleServiceClient nativeStyleServiceClient = NativeStyleServiceClient.create()) {
 *   NativeStyleName name = NativeStyleName.of("[NETWORK_CODE]", "[NATIVE_STYLE]");
 *   NativeStyle response = nativeStyleServiceClient.getNativeStyle(name);
 * }
 * }</pre>
 *
 * <p>======================= NetworkServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `Network` objects.
 *
 * <p>Sample for NetworkServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (NetworkServiceClient networkServiceClient = NetworkServiceClient.create()) {
 *   NetworkName name = NetworkName.of("[NETWORK_CODE]");
 *   Network response = networkServiceClient.getNetwork(name);
 * }
 * }</pre>
 *
 * <p>======================= OperatingSystemServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `OperatingSystem` objects.
 *
 * <p>Sample for OperatingSystemServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (OperatingSystemServiceClient operatingSystemServiceClient =
 *     OperatingSystemServiceClient.create()) {
 *   OperatingSystemName name = OperatingSystemName.of("[NETWORK_CODE]", "[OPERATING_SYSTEM]");
 *   OperatingSystem response = operatingSystemServiceClient.getOperatingSystem(name);
 * }
 * }</pre>
 *
 * <p>======================= OperatingSystemVersionServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `OperatingSystemVersion` objects.
 *
 * <p>Sample for OperatingSystemVersionServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (OperatingSystemVersionServiceClient operatingSystemVersionServiceClient =
 *     OperatingSystemVersionServiceClient.create()) {
 *   OperatingSystemVersionName name =
 *       OperatingSystemVersionName.of("[NETWORK_CODE]", "[OPERATING_SYSTEM_VERSION]");
 *   OperatingSystemVersion response =
 *       operatingSystemVersionServiceClient.getOperatingSystemVersion(name);
 * }
 * }</pre>
 *
 * <p>======================= OrderServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `Order` objects.
 *
 * <p>Sample for OrderServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (OrderServiceClient orderServiceClient = OrderServiceClient.create()) {
 *   OrderName name = OrderName.of("[NETWORK_CODE]", "[ORDER]");
 *   Order response = orderServiceClient.getOrder(name);
 * }
 * }</pre>
 *
 * <p>======================= PartnerServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling [Partner][google.ads.admanager.v1.Partner]
 * objects.
 *
 * <p>Sample for PartnerServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (PartnerServiceClient partnerServiceClient = PartnerServiceClient.create()) {
 *   PartnerName name = PartnerName.of("[NETWORK_CODE]", "[PARTNER]");
 *   Partner response = partnerServiceClient.getPartner(name);
 * }
 * }</pre>
 *
 * <p>======================= PlacementServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `Placement` objects.
 *
 * <p>Sample for PlacementServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (PlacementServiceClient placementServiceClient = PlacementServiceClient.create()) {
 *   PlacementName name = PlacementName.of("[NETWORK_CODE]", "[PLACEMENT]");
 *   Placement response = placementServiceClient.getPlacement(name);
 * }
 * }</pre>
 *
 * <p>======================= PricingRuleServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `PricingRule` objects.
 *
 * <p>Sample for PricingRuleServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (PricingRuleServiceClient pricingRuleServiceClient = PricingRuleServiceClient.create()) {
 *   PricingRuleName name = PricingRuleName.of("[NETWORK_CODE]", "[PRICING_RULE]");
 *   PricingRule response = pricingRuleServiceClient.getPricingRule(name);
 * }
 * }</pre>
 *
 * <p>======================= PrivateAuctionDealServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `PrivateAuctionDeal` objects.
 *
 * <p>Sample for PrivateAuctionDealServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (PrivateAuctionDealServiceClient privateAuctionDealServiceClient =
 *     PrivateAuctionDealServiceClient.create()) {
 *   PrivateAuctionDealName name =
 *       PrivateAuctionDealName.of("[NETWORK_CODE]", "[PRIVATE_AUCTION_DEAL]");
 *   PrivateAuctionDeal response = privateAuctionDealServiceClient.getPrivateAuctionDeal(name);
 * }
 * }</pre>
 *
 * <p>======================= PrivateAuctionServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `PrivateAuction` objects.
 *
 * <p>Sample for PrivateAuctionServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (PrivateAuctionServiceClient privateAuctionServiceClient =
 *     PrivateAuctionServiceClient.create()) {
 *   PrivateAuctionName name = PrivateAuctionName.of("[NETWORK_CODE]", "[PRIVATE_AUCTION]");
 *   PrivateAuction response = privateAuctionServiceClient.getPrivateAuction(name);
 * }
 * }</pre>
 *
 * <p>======================= ProgrammaticBuyerServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `ProgrammaticBuyer` objects.
 *
 * <p>Sample for ProgrammaticBuyerServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ProgrammaticBuyerServiceClient programmaticBuyerServiceClient =
 *     ProgrammaticBuyerServiceClient.create()) {
 *   ProgrammaticBuyerName name =
 *       ProgrammaticBuyerName.of("[NETWORK_CODE]", "[PROGRAMMATIC_BUYER]");
 *   ProgrammaticBuyer response = programmaticBuyerServiceClient.getProgrammaticBuyer(name);
 * }
 * }</pre>
 *
 * <p>======================= ProposalLineItemServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `ProposalLineItem` objects.
 *
 * <p>Sample for ProposalLineItemServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ProposalLineItemServiceClient proposalLineItemServiceClient =
 *     ProposalLineItemServiceClient.create()) {
 *   ProposalLineItemName name = ProposalLineItemName.of("[NETWORK_CODE]", "[PROPOSAL_LINE_ITEM]");
 *   ProposalLineItem response = proposalLineItemServiceClient.getProposalLineItem(name);
 * }
 * }</pre>
 *
 * <p>======================= ProposalServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `Proposal` objects.
 *
 * <p>Sample for ProposalServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ProposalServiceClient proposalServiceClient = ProposalServiceClient.create()) {
 *   ProposalName name = ProposalName.of("[NETWORK_CODE]", "[PROPOSAL]");
 *   Proposal response = proposalServiceClient.getProposal(name);
 * }
 * }</pre>
 *
 * <p>======================= ReportServiceClient =======================
 *
 * <p>Service Description: Provides methods for interacting with reports.
 *
 * <p>Sample for ReportServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ReportServiceClient reportServiceClient = ReportServiceClient.create()) {
 *   ReportName name = ReportName.of("[NETWORK_CODE]", "[REPORT]");
 *   Report response = reportServiceClient.getReport(name);
 * }
 * }</pre>
 *
 * <p>======================= RichMediaAdsCompanyServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `RichMediaAdsCompany` objects.
 *
 * <p>Sample for RichMediaAdsCompanyServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (RichMediaAdsCompanyServiceClient richMediaAdsCompanyServiceClient =
 *     RichMediaAdsCompanyServiceClient.create()) {
 *   RichMediaAdsCompanyName name =
 *       RichMediaAdsCompanyName.of("[NETWORK_CODE]", "[RICH_MEDIA_ADS_COMPANY]");
 *   RichMediaAdsCompany response = richMediaAdsCompanyServiceClient.getRichMediaAdsCompany(name);
 * }
 * }</pre>
 *
 * <p>======================= RoleServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `Role` objects.
 *
 * <p>Sample for RoleServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (RoleServiceClient roleServiceClient = RoleServiceClient.create()) {
 *   RoleName name = RoleName.of("[NETWORK_CODE]", "[ROLE]");
 *   Role response = roleServiceClient.getRole(name);
 * }
 * }</pre>
 *
 * <p>======================= SiteServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `Site` objects.
 *
 * <p>Sample for SiteServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (SiteServiceClient siteServiceClient = SiteServiceClient.create()) {
 *   SiteName name = SiteName.of("[NETWORK_CODE]", "[SITE]");
 *   Site response = siteServiceClient.getSite(name);
 * }
 * }</pre>
 *
 * <p>======================= SlateServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `Slate` objects.
 *
 * <p>Sample for SlateServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (SlateServiceClient slateServiceClient = SlateServiceClient.create()) {
 *   SlateName name = SlateName.of("[NETWORK_CODE]", "[SLATE]");
 *   Slate response = slateServiceClient.getSlate(name);
 * }
 * }</pre>
 *
 * <p>======================= SuggestedAdUnitServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `SuggestedAdUnit` objects.
 *
 * <p>Sample for SuggestedAdUnitServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (SuggestedAdUnitServiceClient suggestedAdUnitServiceClient =
 *     SuggestedAdUnitServiceClient.create()) {
 *   SuggestedAdUnitName name = SuggestedAdUnitName.of("[NETWORK_CODE]", "[SUGGESTED_AD_UNIT]");
 *   SuggestedAdUnit response = suggestedAdUnitServiceClient.getSuggestedAdUnit(name);
 * }
 * }</pre>
 *
 * <p>======================= TargetingPresetServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `TargetingPreset` objects.
 *
 * <p>Sample for TargetingPresetServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (TargetingPresetServiceClient targetingPresetServiceClient =
 *     TargetingPresetServiceClient.create()) {
 *   TargetingPresetName name = TargetingPresetName.of("[NETWORK_CODE]", "[TARGETING_PRESET]");
 *   TargetingPreset response = targetingPresetServiceClient.getTargetingPreset(name);
 * }
 * }</pre>
 *
 * <p>======================= TaxonomyCategoryServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `TaxonomyCategory` objects.
 *
 * <p>Sample for TaxonomyCategoryServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (TaxonomyCategoryServiceClient taxonomyCategoryServiceClient =
 *     TaxonomyCategoryServiceClient.create()) {
 *   TaxonomyCategoryName name = TaxonomyCategoryName.of("[NETWORK_CODE]", "[TAXONOMY_CATEGORY]");
 *   TaxonomyCategory response = taxonomyCategoryServiceClient.getTaxonomyCategory(name);
 * }
 * }</pre>
 *
 * <p>======================= TeamServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `Team` objects.
 *
 * <p>Sample for TeamServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (TeamServiceClient teamServiceClient = TeamServiceClient.create()) {
 *   TeamName name = TeamName.of("[NETWORK_CODE]", "[TEAM]");
 *   Team response = teamServiceClient.getTeam(name);
 * }
 * }</pre>
 *
 * <p>======================= ThirdPartyCompanyServiceClient =======================
 *
 * <p>Service Description: Service to retrieve and list recognized third-party companies in Google
 * Ad Manager.
 *
 * <p>Sample for ThirdPartyCompanyServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ThirdPartyCompanyServiceClient thirdPartyCompanyServiceClient =
 *     ThirdPartyCompanyServiceClient.create()) {
 *   ThirdPartyCompanyName name =
 *       ThirdPartyCompanyName.of("[NETWORK_CODE]", "[THIRD_PARTY_COMPANY]");
 *   ThirdPartyCompany response = thirdPartyCompanyServiceClient.getThirdPartyCompany(name);
 * }
 * }</pre>
 *
 * <p>======================= TrafficForecastSegmentServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `TrafficForecastSegment` objects.
 *
 * <p>Sample for TrafficForecastSegmentServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (TrafficForecastSegmentServiceClient trafficForecastSegmentServiceClient =
 *     TrafficForecastSegmentServiceClient.create()) {
 *   TrafficForecastSegmentName name =
 *       TrafficForecastSegmentName.of("[NETWORK_CODE]", "[TRAFFIC_FORECAST_SEGMENT]");
 *   TrafficForecastSegment response =
 *       trafficForecastSegmentServiceClient.getTrafficForecastSegment(name);
 * }
 * }</pre>
 *
 * <p>======================= UserServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling User objects.
 *
 * <p>Sample for UserServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (UserServiceClient userServiceClient = UserServiceClient.create()) {
 *   UserName name = UserName.of("[NETWORK_CODE]", "[USER]");
 *   User response = userServiceClient.getUser(name);
 * }
 * }</pre>
 *
 * <p>======================= ViewabilityProviderServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling
 * [ViewabilityProvider][google.ads.admanager.v1.ViewabilityProvider] objects.
 *
 * <p>Sample for ViewabilityProviderServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (ViewabilityProviderServiceClient viewabilityProviderServiceClient =
 *     ViewabilityProviderServiceClient.create()) {
 *   ViewabilityProviderName name =
 *       ViewabilityProviderName.of("[NETWORK_CODE]", "[VIEWABILITY_PROVIDER]");
 *   ViewabilityProvider response = viewabilityProviderServiceClient.getViewabilityProvider(name);
 * }
 * }</pre>
 *
 * <p>======================= YieldGroupServiceClient =======================
 *
 * <p>Service Description: Provides methods for handling `YieldGroup` objects.
 *
 * <p>Sample for YieldGroupServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (YieldGroupServiceClient yieldGroupServiceClient = YieldGroupServiceClient.create()) {
 *   YieldGroupName name = YieldGroupName.of("[NETWORK_CODE]", "[YIELD_GROUP]");
 *   YieldGroup response = yieldGroupServiceClient.getYieldGroup(name);
 * }
 * }</pre>
 *
 * <p>======================= YieldPartnerServiceClient =======================
 *
 * <p>Service Description: Provides methods for retrieving yield partners.
 *
 * <p>Sample for YieldPartnerServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (YieldPartnerServiceClient yieldPartnerServiceClient = YieldPartnerServiceClient.create()) {
 *   YieldPartnerName name = YieldPartnerName.of("[NETWORK_CODE]", "[YIELD_PARTNER]");
 *   YieldPartner response = yieldPartnerServiceClient.getYieldPartner(name);
 * }
 * }</pre>
 */
@Generated("by gapic-generator-java")
package com.google.ads.admanager.v1;

import javax.annotation.Generated;
