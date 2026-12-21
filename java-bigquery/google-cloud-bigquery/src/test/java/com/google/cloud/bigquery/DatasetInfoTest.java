/*
 * Copyright 2015 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.bigquery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class DatasetInfoTest {

  private static final List<Acl> ACCESS_RULES =
      ImmutableList.of(
          Acl.of(Acl.Group.ofAllAuthenticatedUsers(), Acl.Role.READER),
          Acl.of(new Acl.View(TableId.of("dataset", "table"))),
          Acl.of(new Acl.Routine(RoutineId.of("dataset", "routine"))));
  private static final List<Acl> ACCESS_RULES_COMPLETE =
      ImmutableList.of(
          Acl.of(Acl.Group.ofAllAuthenticatedUsers(), Acl.Role.READER),
          Acl.of(new Acl.View(TableId.of("project", "dataset", "table"))),
          Acl.of(new Acl.Routine(RoutineId.of("project", "dataset", "routine"))));
  private static final List<Acl> ACCESS_RULES_IAM_MEMBER =
      ImmutableList.of(Acl.of(new Acl.IamMember("allUsers"), Acl.Role.READER));
  private static final Map<String, String> LABELS =
      ImmutableMap.of(
          "example-label1", "example-value1",
          "example-label2", "example-value2");
  private static final Long CREATION_TIME = System.currentTimeMillis();
  private static final Long DEFAULT_TABLE_EXPIRATION = CREATION_TIME + 100;
  private static final Long DEFAULT_PARTITION__EXPIRATION = CREATION_TIME + 86400;
  private static final String DESCRIPTION = "description";
  private static final String ETAG = "0xFF00";
  private static final String FRIENDLY_NAME = "friendlyDataset";
  private static final String GENERATED_ID = "P/D:1";
  private static final Long LAST_MODIFIED = CREATION_TIME + 50;
  private static final String LOCATION = "";
  private static final String SELF_LINK = "http://bigquery/p/d";
  private static final DatasetId DATASET_ID = DatasetId.of("dataset");
  private static final DatasetId DATASET_ID_COMPLETE = DatasetId.of("project", "dataset");
  private static final EncryptionConfiguration DATASET_ENCRYPTION_CONFIGURATION =
      EncryptionConfiguration.newBuilder().setKmsKeyName("KMS_KEY_1").build();
  private static final String STORAGE_BILLING_MODEL = "LOGICAL";
  private static final Long MAX_TIME_TRAVEL_HOURS_5_DAYS = 120L;
  private static final Long MAX_TIME_TRAVEL_HOURS_7_DAYS = 168L;
  private static final Map<String, String> RESOURCE_TAGS =
      ImmutableMap.of(
          "example-key1", "example-value1",
          "example-key2", "example-value2");
  private static final Boolean IS_CASE_INSENSITIVE = true;

  private static final ExternalDatasetReference EXTERNAL_DATASET_REFERENCE =
      ExternalDatasetReference.newBuilder()
          .setExternalSource("source")
          .setConnection("connection")
          .build();
  private static final DatasetInfo DATASET_INFO =
      DatasetInfo.newBuilder(DATASET_ID)
          .setAcl(ACCESS_RULES)
          .setCreationTime(CREATION_TIME)
          .setDefaultTableLifetime(DEFAULT_TABLE_EXPIRATION)
          .setDescription(DESCRIPTION)
          .setEtag(ETAG)
          .setFriendlyName(FRIENDLY_NAME)
          .setGeneratedId(GENERATED_ID)
          .setLastModified(LAST_MODIFIED)
          .setLocation(LOCATION)
          .setSelfLink(SELF_LINK)
          .setLabels(LABELS)
          .setDefaultEncryptionConfiguration(DATASET_ENCRYPTION_CONFIGURATION)
          .setDefaultPartitionExpirationMs(DEFAULT_PARTITION__EXPIRATION)
          .setStorageBillingModel(STORAGE_BILLING_MODEL)
          .setMaxTimeTravelHours(MAX_TIME_TRAVEL_HOURS_7_DAYS)
          .setResourceTags(RESOURCE_TAGS)
          .setIsCaseInsensitive(IS_CASE_INSENSITIVE)
          .build();
  private static final DatasetInfo DATASET_INFO_COMPLETE =
      DATASET_INFO.toBuilder()
          .setDatasetId(DATASET_ID_COMPLETE)
          .setAcl(ACCESS_RULES_COMPLETE)
          .build();
  private static final DatasetInfo DATASET_INFO_COMPLETE_WITH_IAM_MEMBER =
      DATASET_INFO.toBuilder().setAcl(ACCESS_RULES_IAM_MEMBER).build();
  private static final DatasetInfo DATASET_INFO_COMPLETE_WITH_EXTERNAL_DATASET_REFERENCE =
      DATASET_INFO.toBuilder().setExternalDatasetReference(EXTERNAL_DATASET_REFERENCE).build();
  private static final DatasetInfo DATASET_INFO_WITH_MAX_TIME_TRAVEL_5_DAYS =
      DATASET_INFO.toBuilder().setMaxTimeTravelHours(MAX_TIME_TRAVEL_HOURS_5_DAYS).build();

  @Test
  void testToBuilder() {
    compareDatasets(DATASET_INFO, DATASET_INFO.toBuilder().build());
    compareDatasets(
        DATASET_INFO_COMPLETE_WITH_IAM_MEMBER,
        DATASET_INFO_COMPLETE_WITH_IAM_MEMBER.toBuilder().build());
    DatasetInfo datasetInfo =
        DATASET_INFO.toBuilder()
            .setDatasetId(DatasetId.of("dataset2"))
            .setDescription("description2")
            .build();
    assertEquals(DatasetId.of("dataset2"), datasetInfo.getDatasetId());
    assertEquals("description2", datasetInfo.getDescription());
    datasetInfo =
        datasetInfo.toBuilder().setDatasetId(DATASET_ID).setDescription("description").build();
    compareDatasets(DATASET_INFO, datasetInfo);
  }

  @Test
  void testToBuilderIncomplete() {
    DatasetInfo datasetInfo = DatasetInfo.newBuilder(DATASET_ID).build();
    assertEquals(datasetInfo, datasetInfo.toBuilder().build());
  }

  @Test
  void testToBuilderWithExternalDatasetReference() {
    compareDatasets(
        DATASET_INFO_COMPLETE_WITH_EXTERNAL_DATASET_REFERENCE,
        DATASET_INFO_COMPLETE_WITH_EXTERNAL_DATASET_REFERENCE.toBuilder().build());

    ExternalDatasetReference externalDatasetReference =
        ExternalDatasetReference.newBuilder()
            .setExternalSource("source2")
            .setConnection("connection2")
            .build();
    DatasetInfo datasetInfo =
        DATASET_INFO_COMPLETE_WITH_EXTERNAL_DATASET_REFERENCE.toBuilder()
            .setExternalDatasetReference(externalDatasetReference)
            .build();
    assertEquals(externalDatasetReference, datasetInfo.getExternalDatasetReference());
    datasetInfo =
        datasetInfo.toBuilder().setExternalDatasetReference(EXTERNAL_DATASET_REFERENCE).build();
    compareDatasets(DATASET_INFO_COMPLETE_WITH_EXTERNAL_DATASET_REFERENCE, datasetInfo);
  }

  @Test
  void testBuilder() {
    assertNull(DATASET_INFO.getDatasetId().getProject());
    assertEquals(DATASET_ID, DATASET_INFO.getDatasetId());
    assertEquals(ACCESS_RULES, DATASET_INFO.getAcl());
    assertEquals(CREATION_TIME, DATASET_INFO.getCreationTime());
    assertEquals(DEFAULT_TABLE_EXPIRATION, DATASET_INFO.getDefaultTableLifetime());
    assertEquals(DESCRIPTION, DATASET_INFO.getDescription());
    assertEquals(ETAG, DATASET_INFO.getEtag());
    assertEquals(FRIENDLY_NAME, DATASET_INFO.getFriendlyName());
    assertEquals(GENERATED_ID, DATASET_INFO.getGeneratedId());
    assertEquals(LAST_MODIFIED, DATASET_INFO.getLastModified());
    assertEquals(LOCATION, DATASET_INFO.getLocation());
    assertEquals(SELF_LINK, DATASET_INFO.getSelfLink());
    assertEquals(
        DATASET_ENCRYPTION_CONFIGURATION, DATASET_INFO.getDefaultEncryptionConfiguration());
    assertEquals(DEFAULT_PARTITION__EXPIRATION, DATASET_INFO.getDefaultPartitionExpirationMs());
    assertEquals(DATASET_ID_COMPLETE, DATASET_INFO_COMPLETE.getDatasetId());
    assertEquals(ACCESS_RULES_COMPLETE, DATASET_INFO_COMPLETE.getAcl());
    assertEquals(CREATION_TIME, DATASET_INFO_COMPLETE.getCreationTime());
    assertEquals(DEFAULT_TABLE_EXPIRATION, DATASET_INFO_COMPLETE.getDefaultTableLifetime());
    assertEquals(DESCRIPTION, DATASET_INFO_COMPLETE.getDescription());
    assertEquals(ETAG, DATASET_INFO_COMPLETE.getEtag());
    assertEquals(FRIENDLY_NAME, DATASET_INFO_COMPLETE.getFriendlyName());
    assertEquals(GENERATED_ID, DATASET_INFO_COMPLETE.getGeneratedId());
    assertEquals(LAST_MODIFIED, DATASET_INFO_COMPLETE.getLastModified());
    assertEquals(LOCATION, DATASET_INFO_COMPLETE.getLocation());
    assertEquals(SELF_LINK, DATASET_INFO_COMPLETE.getSelfLink());
    assertEquals(LABELS, DATASET_INFO_COMPLETE.getLabels());
    assertEquals(
        EXTERNAL_DATASET_REFERENCE,
        DATASET_INFO_COMPLETE_WITH_EXTERNAL_DATASET_REFERENCE.getExternalDatasetReference());
    assertEquals(STORAGE_BILLING_MODEL, DATASET_INFO_COMPLETE.getStorageBillingModel());
    assertEquals(MAX_TIME_TRAVEL_HOURS_7_DAYS, DATASET_INFO.getMaxTimeTravelHours());
    assertEquals(
        MAX_TIME_TRAVEL_HOURS_5_DAYS,
        DATASET_INFO_WITH_MAX_TIME_TRAVEL_5_DAYS.getMaxTimeTravelHours());
    assertEquals(RESOURCE_TAGS, DATASET_INFO.getResourceTags());
    assertEquals(IS_CASE_INSENSITIVE, DATASET_INFO.getIsCaseInsensitive());
  }

  @Test
  void testOf() {
    DatasetInfo datasetInfo = DatasetInfo.of(DATASET_ID.getDataset());
    assertEquals(DATASET_ID, datasetInfo.getDatasetId());
    assertNull(datasetInfo.getAcl());
    assertNull(datasetInfo.getCreationTime());
    assertNull(datasetInfo.getDefaultTableLifetime());
    assertNull(datasetInfo.getDescription());
    assertNull(datasetInfo.getEtag());
    assertNull(datasetInfo.getFriendlyName());
    assertNull(datasetInfo.getGeneratedId());
    assertNull(datasetInfo.getLastModified());
    assertNull(datasetInfo.getLocation());
    assertNull(datasetInfo.getSelfLink());
    assertNull(datasetInfo.getDefaultEncryptionConfiguration());
    assertNull(datasetInfo.getDefaultPartitionExpirationMs());
    assertTrue(datasetInfo.getLabels().isEmpty());
    assertNull(datasetInfo.getExternalDatasetReference());
    assertNull(datasetInfo.getStorageBillingModel());
    assertNull(datasetInfo.getMaxTimeTravelHours());
    assertNull(datasetInfo.getIsCaseInsensitive());

    datasetInfo = DatasetInfo.of(DATASET_ID);
    assertEquals(DATASET_ID, datasetInfo.getDatasetId());
    assertNull(datasetInfo.getAcl());
    assertNull(datasetInfo.getCreationTime());
    assertNull(datasetInfo.getDefaultTableLifetime());
    assertNull(datasetInfo.getDescription());
    assertNull(datasetInfo.getEtag());
    assertNull(datasetInfo.getFriendlyName());
    assertNull(datasetInfo.getGeneratedId());
    assertNull(datasetInfo.getLastModified());
    assertNull(datasetInfo.getLocation());
    assertNull(datasetInfo.getSelfLink());
    assertNull(datasetInfo.getDefaultEncryptionConfiguration());
    assertNull(datasetInfo.getDefaultPartitionExpirationMs());
    assertTrue(datasetInfo.getLabels().isEmpty());
    assertNull(datasetInfo.getExternalDatasetReference());
    assertNull(datasetInfo.getStorageBillingModel());
    assertNull(datasetInfo.getMaxTimeTravelHours());
    assertNull(datasetInfo.getIsCaseInsensitive());
  }

  @Test
  void testToPbAndFromPb() {
    compareDatasets(DATASET_INFO_COMPLETE, DatasetInfo.fromPb(DATASET_INFO_COMPLETE.toPb()));
    compareDatasets(
        DATASET_INFO_COMPLETE_WITH_EXTERNAL_DATASET_REFERENCE,
        DatasetInfo.fromPb(DATASET_INFO_COMPLETE_WITH_EXTERNAL_DATASET_REFERENCE.toPb()));
    DatasetInfo datasetInfo = DatasetInfo.newBuilder("project", "dataset").build();
    compareDatasets(datasetInfo, DatasetInfo.fromPb(datasetInfo.toPb()));
  }

  @Test
  void testSetProjectId() {
    assertEquals(DATASET_INFO_COMPLETE, DATASET_INFO.setProjectId("project"));
  }

  @Test
  void testSetMaxTimeTravelHours() {
    assertNotEquals(
        DATASET_INFO_WITH_MAX_TIME_TRAVEL_5_DAYS.getMaxTimeTravelHours(),
        DATASET_INFO.getMaxTimeTravelHours());
    assertEquals(
        DATASET_INFO_WITH_MAX_TIME_TRAVEL_5_DAYS,
        DATASET_INFO.toBuilder().setMaxTimeTravelHours(MAX_TIME_TRAVEL_HOURS_5_DAYS).build());
  }

  @Test
  void testIsCaseInsensitiveNull() {
    DatasetInfo unset = DATASET_INFO.toBuilder().setIsCaseInsensitive(null).build();
    assertNull(unset.getIsCaseInsensitive());
    assertNull(unset.toPb().getIsCaseInsensitive());
    assertNotEquals(DATASET_INFO, unset);
    assertNotEquals(unset, DATASET_INFO.toBuilder().setIsCaseInsensitive(false).build());
  }

  @Test
  void testIsCaseInsensitiveFalse() {
    DatasetInfo caseSensitive = DATASET_INFO.toBuilder().setIsCaseInsensitive(false).build();
    assertFalse(caseSensitive.getIsCaseInsensitive());
    assertNotEquals(DATASET_INFO, caseSensitive);
    compareDatasets(caseSensitive, DatasetInfo.fromPb(caseSensitive.toPb()));
    assertTrue(caseSensitive.toString().contains("isCaseInsensitive=false"));
  }

  private void compareDatasets(DatasetInfo expected, DatasetInfo value) {
    assertEquals(expected, value);
    assertEquals(expected.getDatasetId(), value.getDatasetId());
    assertEquals(expected.getDescription(), value.getDescription());
    assertEquals(expected.getEtag(), value.getEtag());
    assertEquals(expected.getFriendlyName(), value.getFriendlyName());
    assertEquals(expected.getGeneratedId(), value.getGeneratedId());
    assertEquals(expected.getLocation(), value.getLocation());
    assertEquals(expected.getSelfLink(), value.getSelfLink());
    assertEquals(expected.getAcl(), value.getAcl());
    assertEquals(expected.getCreationTime(), value.getCreationTime());
    assertEquals(expected.getDefaultTableLifetime(), value.getDefaultTableLifetime());
    assertEquals(expected.getLastModified(), value.getLastModified());
    assertEquals(expected.getLabels(), value.getLabels());
    assertEquals(
        expected.getDefaultEncryptionConfiguration(), value.getDefaultEncryptionConfiguration());
    assertEquals(
        expected.getDefaultPartitionExpirationMs(), value.getDefaultPartitionExpirationMs());
    assertEquals(expected.getExternalDatasetReference(), value.getExternalDatasetReference());
    assertEquals(expected.getStorageBillingModel(), value.getStorageBillingModel());
    assertEquals(expected.getMaxTimeTravelHours(), value.getMaxTimeTravelHours());
    assertEquals(expected.getResourceTags(), value.getResourceTags());
    assertEquals(expected.getIsCaseInsensitive(), value.getIsCaseInsensitive());
  }
}
