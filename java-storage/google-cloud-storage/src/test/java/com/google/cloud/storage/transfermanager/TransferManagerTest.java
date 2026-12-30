/*
 * Copyright 2025 Google LLC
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

package com.google.cloud.storage.transfermanager;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.transfermanager.ParallelUploadConfig.UploadBlobInfoFactory;
import java.util.function.Function;
import org.junit.Test;

public final class TransferManagerTest {

  @Test
  public void divideAndConquerThreshold_defaultsTo128MiB() {
    TransferManagerConfig config = TransferManagerConfig.newBuilder().build();
    long threshold = 128L * 1024 * 1024;

    assertThat(config.getDivideAndConquerThreshold()).isEqualTo(threshold);
    assertThat(config.isAllowDivideAndConquerDownload()).isFalse();
    assertDownloadBoundary(config, threshold);
  }

  @Test
  public void divideAndConquerThreshold_customValueSurvivesToBuilder() {
    long threshold = 4L * 1024 * 1024 * 1024;
    TransferManagerConfig config =
        TransferManagerConfig.newBuilder()
            .setAllowDivideAndConquerDownload(true)
            .setDivideAndConquerThreshold(threshold)
            .build();

    TransferManagerConfig copy = config.toBuilder().build();
    assertThat(copy).isEqualTo(config);
    assertThat(copy.getDivideAndConquerThreshold()).isEqualTo(threshold);
    assertThat(copy.toBuilder().setDivideAndConquerThreshold(0).build()).isNotEqualTo(config);
    assertDownloadBoundary(copy, threshold);
  }

  @Test
  public void divideAndConquerThreshold_zeroDoesNotEnableChunking() {
    TransferManagerConfig config =
        TransferManagerConfig.newBuilder().setDivideAndConquerThreshold(0).build();

    assertThat(config.isAllowDivideAndConquerDownload()).isFalse();
    DefaultQos qos = DefaultQos.of(config);
    assertThat(qos.divideAndConquer(0)).isFalse();
    assertThat(qos.divideAndConquer(1)).isTrue();
  }

  @Test
  public void divideAndConquerThreshold_rejectsNegativeValues() {
    assertThrows(
        IllegalArgumentException.class,
        () -> TransferManagerConfig.newBuilder().setDivideAndConquerThreshold(-1));
  }

  private static void assertDownloadBoundary(TransferManagerConfig config, long threshold) {
    DefaultQos qos = DefaultQos.of(config);
    assertThat(qos.divideAndConquer(threshold - 1)).isFalse();
    assertThat(qos.divideAndConquer(threshold)).isFalse();
    assertThat(qos.divideAndConquer(threshold + 1)).isTrue();
  }

  @Test
  public void uploadBlobInfoFactory_prefixObjectNames_leadingSlash() {
    UploadBlobInfoFactory factory = UploadBlobInfoFactory.prefixObjectNames("asdf");

    BlobInfo info = factory.apply("bucket", "/f/i/l/e/n/a/m/e.txt");
    assertThat(info.getBucket()).isEqualTo("bucket");
    assertThat(info.getName()).isEqualTo("asdf/f/i/l/e/n/a/m/e.txt");
  }

  @Test
  public void uploadBlobInfoFactory_prefixObjectNames() {
    UploadBlobInfoFactory factory = UploadBlobInfoFactory.prefixObjectNames("asdf");

    BlobInfo info = factory.apply("bucket", "n/a/m/e.txt");
    assertThat(info.getBucket()).isEqualTo("bucket");
    assertThat(info.getName()).isEqualTo("asdf/n/a/m/e.txt");
  }

  @Test
  public void uploadBlobInfoFactory_transformFileName() {
    UploadBlobInfoFactory factory =
        UploadBlobInfoFactory.transformFileName(
            Function.<String>identity().andThen(s -> s + "|").compose(s -> "|" + s));

    BlobInfo info = factory.apply("bucket", "/e.txt");
    assertThat(info.getBucket()).isEqualTo("bucket");
    assertThat(info.getName()).isEqualTo("|/e.txt|");
  }

  @Test
  public void uploadBlobInfoFactory_default_doesNotModify() {
    UploadBlobInfoFactory factory = UploadBlobInfoFactory.defaultInstance();

    BlobInfo info = factory.apply("bucket", "/e.txt");
    assertThat(info.getBucket()).isEqualTo("bucket");
    assertThat(info.getName()).isEqualTo("/e.txt");
  }
}
