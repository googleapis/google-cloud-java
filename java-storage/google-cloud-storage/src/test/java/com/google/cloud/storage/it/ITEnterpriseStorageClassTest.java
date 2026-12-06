/*
 * Copyright 2026 Google LLC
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

package com.google.cloud.storage.it;

import static com.google.cloud.storage.TestUtils.xxd;
import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;
import static org.junit.Assert.assertThrows;
import static org.junit.Assume.assumeTrue;

import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Bucket;
import com.google.cloud.storage.BucketInfo;
import com.google.cloud.storage.BucketInfo.Autoclass;
import com.google.cloud.storage.BucketInfo.LifecycleRule;
import com.google.cloud.storage.BucketInfo.LifecycleRule.DeleteLifecycleAction;
import com.google.cloud.storage.BucketInfo.LifecycleRule.LifecycleAction;
import com.google.cloud.storage.BucketInfo.LifecycleRule.LifecycleCondition;
import com.google.cloud.storage.BucketInfo.LifecycleRule.SetStorageClassLifecycleAction;
import com.google.cloud.storage.DataGenerator;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.Storage.BlobTargetOption;
import com.google.cloud.storage.StorageClass;
import com.google.cloud.storage.StorageException;
import com.google.cloud.storage.TransportCompatibility.Transport;
import com.google.cloud.storage.it.runner.StorageITRunner;
import com.google.cloud.storage.it.runner.annotations.Backend;
import com.google.cloud.storage.it.runner.annotations.CrossRun;
import com.google.cloud.storage.it.runner.annotations.Inject;
import com.google.cloud.storage.it.runner.registry.Generator;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * End-to-end integration tests for GCS Enterprise storage classes ({@link
 * StorageClass#STANDARD_ENTERPRISE}, {@link StorageClass#LR_STANDARD_ENTERPRISE}, and {@link
 * StorageClass#STANDARD_FLEXBACKUP_ENTERPRISE}) across both HTTP (JSON) and gRPC transports.
 *
 * <p>Requires a project allowlisted for Enterprise storage classes and opt-in activation via the
 * {@code GOOGLE_CLOUD_JAVA_TEST_ENTERPRISE} system property or environment variable set to {@code
 * true}.
 */
@RunWith(StorageITRunner.class)
@CrossRun(
    transports = {Transport.HTTP, Transport.GRPC},
    backends = {Backend.PROD})
public final class ITEnterpriseStorageClassTest {

  private static final String ENABLE_ENV = "GOOGLE_CLOUD_JAVA_TEST_ENTERPRISE";
  private static final boolean ENABLE_ENTERPRISE_TESTS =
      Arrays.asList(System.getProperty(ENABLE_ENV), System.getenv(ENABLE_ENV)).contains("true");
  private static final String US_CENTRAL1 = "us-central1";
  private static final String US_MULTI_REGION = "us";
  private static final ImmutableMap<StorageClass, String> ENTERPRISE_STORAGE_CLASSES =
      ImmutableMap.of(
          StorageClass.STANDARD_ENTERPRISE, US_CENTRAL1,
          StorageClass.LR_STANDARD_ENTERPRISE, US_CENTRAL1,
          StorageClass.STANDARD_FLEXBACKUP_ENTERPRISE, US_MULTI_REGION);
  private static final ChecksummedTestContent PAYLOAD =
      ChecksummedTestContent.of(DataGenerator.base64Characters().genBytes(256));

  @Inject public Storage storage;
  @Inject public Generator generator;

  @Before
  public void setUp() {
    assumeTrue(
        "Skipping Enterprise storage class integration tests; set "
            + ENABLE_ENV
            + "=true on an allowlisted project to enable.",
        ENABLE_ENTERPRISE_TESTS);
  }

  @Test
  public void createBucketAndUploadObject_enterpriseStorageClasses() throws Exception {
    for (Map.Entry<StorageClass, String> entry : ENTERPRISE_STORAGE_CLASSES.entrySet()) {
      StorageClass storageClass = entry.getKey();
      String location = entry.getValue();
      String bucketName = generator.randomBucketName();
      BucketInfo bucketInfo =
          BucketInfo.newBuilder(bucketName)
              .setLocation(location)
              .setStorageClass(storageClass)
              .build();

      try (TemporaryBucket tempBucket =
          TemporaryBucket.newBuilder().setBucketInfo(bucketInfo).setStorage(storage).build()) {
        assertWithMessage("created bucket storage class for %s", storageClass)
            .that(tempBucket.getBucket().getStorageClass())
            .isEqualTo(storageClass);
        assertWithMessage("fetched bucket storage class for %s", storageClass)
            .that(storage.get(bucketName).getStorageClass())
            .isEqualTo(storageClass);

        String objectName = generator.randomObjectName();
        Blob uploaded =
            storage.create(
                BlobInfo.newBuilder(bucketName, objectName).build(),
                PAYLOAD.getBytes(),
                BlobTargetOption.doesNotExist());
        assertWithMessage("uploaded blob storage class for %s", storageClass)
            .that(uploaded.getStorageClass())
            .isEqualTo(storageClass);
        assertWithMessage("fetched blob storage class for %s", storageClass)
            .that(storage.get(uploaded.getBlobId()).getStorageClass())
            .isEqualTo(storageClass);
        assertWithMessage("readback payload for %s", storageClass)
            .that(xxd(storage.readAllBytes(uploaded.getBlobId())))
            .isEqualTo(xxd(PAYLOAD.getBytes()));
      }
    }
  }

  @Test
  public void configureLifecycleRulesWithEnterpriseStorageClasses() throws Exception {
    String bucketName = generator.randomBucketName();
    ImmutableList<LifecycleRule> rules =
        ImmutableList.of(
            new LifecycleRule(
                LifecycleAction.newSetStorageClassAction(StorageClass.STANDARD_ENTERPRISE),
                LifecycleCondition.newBuilder()
                    .setAge(10)
                    .setMatchesStorageClass(ImmutableList.of(StorageClass.STANDARD))
                    .build()),
            new LifecycleRule(
                LifecycleAction.newSetStorageClassAction(StorageClass.LR_STANDARD_ENTERPRISE),
                LifecycleCondition.newBuilder()
                    .setAge(20)
                    .setMatchesStorageClass(
                        ImmutableList.of(StorageClass.STANDARD, StorageClass.STANDARD_ENTERPRISE))
                    .build()),
            new LifecycleRule(
                LifecycleAction.newDeleteAction(),
                LifecycleCondition.newBuilder()
                    .setAge(30)
                    .setMatchesStorageClass(
                        ImmutableList.of(
                            StorageClass.STANDARD_ENTERPRISE, StorageClass.LR_STANDARD_ENTERPRISE))
                    .build()));

    BucketInfo bucketInfo =
        BucketInfo.newBuilder(bucketName)
            .setLocation(US_CENTRAL1)
            .setStorageClass(StorageClass.STANDARD_ENTERPRISE)
            .setLifecycleRules(rules)
            .build();

    try (TemporaryBucket tempBucket =
        TemporaryBucket.newBuilder().setBucketInfo(bucketInfo).setStorage(storage).build()) {
      List<? extends LifecycleRule> remoteRules = tempBucket.getBucket().getLifecycleRules();
      assertThat(remoteRules).hasSize(3);

      LifecycleRule rule0 = remoteRules.get(0);
      assertThat(rule0.getAction().getActionType()).isEqualTo(SetStorageClassLifecycleAction.TYPE);
      assertThat(((SetStorageClassLifecycleAction) rule0.getAction()).getStorageClass())
          .isEqualTo(StorageClass.STANDARD_ENTERPRISE);
      assertThat(rule0.getCondition().getMatchesStorageClass())
          .containsExactly(StorageClass.STANDARD);

      LifecycleRule rule1 = remoteRules.get(1);
      assertThat(rule1.getAction().getActionType()).isEqualTo(SetStorageClassLifecycleAction.TYPE);
      assertThat(((SetStorageClassLifecycleAction) rule1.getAction()).getStorageClass())
          .isEqualTo(StorageClass.LR_STANDARD_ENTERPRISE);
      assertThat(rule1.getCondition().getMatchesStorageClass())
          .containsExactly(StorageClass.STANDARD, StorageClass.STANDARD_ENTERPRISE);

      LifecycleRule rule2 = remoteRules.get(2);
      assertThat(rule2.getAction().getActionType()).isEqualTo(DeleteLifecycleAction.TYPE);
      assertThat(rule2.getCondition().getMatchesStorageClass())
          .containsExactly(StorageClass.STANDARD_ENTERPRISE, StorageClass.LR_STANDARD_ENTERPRISE);
    }
  }

  @Test
  public void autoclassWithEnterpriseStorageClass_rejected() {
    String bucketName = generator.randomBucketName();
    BucketInfo bucketInfo =
        BucketInfo.newBuilder(bucketName)
            .setLocation(US_CENTRAL1)
            .setStorageClass(StorageClass.STANDARD_ENTERPRISE)
            .setAutoclass(Autoclass.newBuilder().setEnabled(true).build())
            .build();

    StorageException ex =
        assertThrows(
            StorageException.class,
            () -> {
              Bucket created = storage.create(bucketInfo);
              BucketCleaner.doCleanup(created.getName(), storage);
            });
    assertThat(ex.getCode()).isEqualTo(400);
  }
}
