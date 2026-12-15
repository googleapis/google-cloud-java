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
import static com.google.common.truth.Truth.assertWithMessage;
import static org.junit.Assume.assumeTrue;

import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.BucketInfo;
import com.google.cloud.storage.BucketInfo.LifecycleRule;
import com.google.cloud.storage.BucketInfo.LifecycleRule.DeleteLifecycleAction;
import com.google.cloud.storage.BucketInfo.LifecycleRule.LifecycleAction;
import com.google.cloud.storage.BucketInfo.LifecycleRule.LifecycleCondition;
import com.google.cloud.storage.BucketInfo.LifecycleRule.SetStorageClassLifecycleAction;
import com.google.cloud.storage.DataGenerator;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.Storage.BlobTargetOption;
import com.google.cloud.storage.StorageClass;
import com.google.cloud.storage.TransportCompatibility.Transport;
import com.google.cloud.storage.it.ITEnterpriseStorageClassTest.EnterpriseStorageClassProvider;
import com.google.cloud.storage.it.runner.StorageITRunner;
import com.google.cloud.storage.it.runner.annotations.Backend;
import com.google.cloud.storage.it.runner.annotations.CrossRun;
import com.google.cloud.storage.it.runner.annotations.Inject;
import com.google.cloud.storage.it.runner.annotations.Parameterized;
import com.google.cloud.storage.it.runner.annotations.Parameterized.Parameter;
import com.google.cloud.storage.it.runner.annotations.Parameterized.ParametersProvider;
import com.google.cloud.storage.it.runner.registry.Generator;
import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * End-to-end integration tests for GCS Enterprise storage classes ({@link
 * StorageClass#STANDARD_ENTERPRISE}, {@link StorageClass#LR_STANDARD_ENTERPRISE}, and {@link
 * StorageClass#STANDARD_FLEXBACKUP_ENTERPRISE}) across both HTTP (JSON) and gRPC transports.
 *
 * <p>Requires a project allowlisted for Enterprise storage classes and opt-in activation via the
 * {@code STORAGE_IT_ENTERPRISE_ENABLE} system property or environment variable set to {@code true}.
 */
@RunWith(StorageITRunner.class)
@CrossRun(
    transports = {Transport.HTTP, Transport.GRPC},
    backends = {Backend.PROD})
@Parameterized(EnterpriseStorageClassProvider.class)
public final class ITEnterpriseStorageClassTest {

  // TODO(b/580921995): Wire into CI once the CI project is allowlisted for Enterprise storage
  // classes.
  private static final String ENABLE_ENV = "STORAGE_IT_ENTERPRISE_ENABLE";
  private static final boolean STORAGE_IT_ENTERPRISE_ENABLE =
      Arrays.asList(System.getProperty(ENABLE_ENV), System.getenv(ENABLE_ENV)).contains("true");
  private static final String US_CENTRAL1 = "us-central1";
  private static final String US_MULTI_REGION = "us";
  private static final ImmutableList<LifecycleRule> ENTERPRISE_LIFECYCLE_RULES =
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
  private static final ChecksummedTestContent PAYLOAD =
      ChecksummedTestContent.of(DataGenerator.base64Characters().genBytes(256));

  @Inject public Storage storage;
  @Inject public Generator generator;
  @Parameter public EnterpriseStorageClassCase testCase;

  public static final class EnterpriseStorageClassCase {
    private final StorageClass storageClass;
    private final String location;

    private EnterpriseStorageClassCase(StorageClass storageClass, String location) {
      this.storageClass = storageClass;
      this.location = location;
    }

    @Override
    public String toString() {
      return storageClass.toString();
    }
  }

  public static final class EnterpriseStorageClassProvider implements ParametersProvider {
    @Override
    public ImmutableList<EnterpriseStorageClassCase> parameters() {
      return ImmutableList.of(
          new EnterpriseStorageClassCase(StorageClass.STANDARD_ENTERPRISE, US_CENTRAL1),
          new EnterpriseStorageClassCase(StorageClass.LR_STANDARD_ENTERPRISE, US_CENTRAL1),
          new EnterpriseStorageClassCase(
              StorageClass.STANDARD_FLEXBACKUP_ENTERPRISE, US_MULTI_REGION));
    }
  }

  @Before
  public void setUp() {
    assumeTrue(
        "Skipping Enterprise storage class integration tests; set "
            + ENABLE_ENV
            + "=true on an allowlisted project to enable.",
        STORAGE_IT_ENTERPRISE_ENABLE);
  }

  @Test
  public void createBucketAndUploadObject_enterpriseStorageClass() throws Exception {
    StorageClass storageClass = testCase.storageClass;
    boolean checkLifecycle = storageClass.equals(StorageClass.STANDARD_ENTERPRISE);
    String bucketName = generator.randomBucketName();
    BucketInfo.Builder bucketBuilder =
        BucketInfo.newBuilder(bucketName)
            .setLocation(testCase.location)
            .setStorageClass(storageClass);
    if (checkLifecycle) {
      bucketBuilder.setLifecycleRules(ENTERPRISE_LIFECYCLE_RULES);
    }

    try (TemporaryBucket tempBucket =
        TemporaryBucket.newBuilder()
            .setBucketInfo(bucketBuilder.build())
            .setStorage(storage)
            .build()) {
      assertWithMessage("created bucket storage class for %s", storageClass)
          .that(tempBucket.getBucket().getStorageClass())
          .isEqualTo(storageClass);
      BucketInfo fetchedBucket = storage.get(bucketName);
      assertWithMessage("fetched bucket storage class for %s", storageClass)
          .that(fetchedBucket.getStorageClass())
          .isEqualTo(storageClass);
      if (checkLifecycle) {
        assertEnterpriseLifecycleRules(
            "create response", tempBucket.getBucket().getLifecycleRules());
        assertEnterpriseLifecycleRules("get readback", fetchedBucket.getLifecycleRules());
      }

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

  private static void assertEnterpriseLifecycleRules(
      String source, List<? extends LifecycleRule> remoteRules) {
    assertWithMessage("%s: lifecycle rule count", source).that(remoteRules).hasSize(3);

    // SetStorageClassLifecycleAction does not override equals(), so verify action fields
    // explicitly.
    LifecycleRule rule0 = remoteRules.get(0);
    assertWithMessage("%s: rule 0 action type", source)
        .that(rule0.getAction().getActionType())
        .isEqualTo(SetStorageClassLifecycleAction.TYPE);
    assertWithMessage("%s: rule 0 storage class", source)
        .that(((SetStorageClassLifecycleAction) rule0.getAction()).getStorageClass())
        .isEqualTo(StorageClass.STANDARD_ENTERPRISE);
    assertWithMessage("%s: rule 0 matchesStorageClass", source)
        .that(rule0.getCondition().getMatchesStorageClass())
        .containsExactly(StorageClass.STANDARD);

    LifecycleRule rule1 = remoteRules.get(1);
    assertWithMessage("%s: rule 1 action type", source)
        .that(rule1.getAction().getActionType())
        .isEqualTo(SetStorageClassLifecycleAction.TYPE);
    assertWithMessage("%s: rule 1 storage class", source)
        .that(((SetStorageClassLifecycleAction) rule1.getAction()).getStorageClass())
        .isEqualTo(StorageClass.LR_STANDARD_ENTERPRISE);
    assertWithMessage("%s: rule 1 matchesStorageClass", source)
        .that(rule1.getCondition().getMatchesStorageClass())
        .containsExactly(StorageClass.STANDARD, StorageClass.STANDARD_ENTERPRISE);

    LifecycleRule rule2 = remoteRules.get(2);
    assertWithMessage("%s: rule 2 action type", source)
        .that(rule2.getAction().getActionType())
        .isEqualTo(DeleteLifecycleAction.TYPE);
    assertWithMessage("%s: rule 2 matchesStorageClass", source)
        .that(rule2.getCondition().getMatchesStorageClass())
        .containsExactly(StorageClass.STANDARD_ENTERPRISE, StorageClass.LR_STANDARD_ENTERPRISE);
  }
}
