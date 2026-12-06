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

package com.google.cloud.storage;

import static com.google.common.truth.Truth.assertThat;

import java.util.Arrays;
import org.junit.Test;

public class StorageClassTest {

  @Test
  public void enterpriseStorageClasses() {
    assertThat(StorageClass.STANDARD_ENTERPRISE.toString()).isEqualTo("STANDARD_ENTERPRISE");
    assertThat(StorageClass.LR_STANDARD_ENTERPRISE.toString()).isEqualTo("LR_STANDARD_ENTERPRISE");
    assertThat(StorageClass.STANDARD_FLEXBACKUP_ENTERPRISE.toString())
        .isEqualTo("STANDARD_FLEXBACKUP_ENTERPRISE");

    assertThat(StorageClass.valueOfStrict("STANDARD_ENTERPRISE"))
        .isSameInstanceAs(StorageClass.STANDARD_ENTERPRISE);
    assertThat(StorageClass.valueOfStrict("LR_STANDARD_ENTERPRISE"))
        .isSameInstanceAs(StorageClass.LR_STANDARD_ENTERPRISE);
    assertThat(StorageClass.valueOfStrict("STANDARD_FLEXBACKUP_ENTERPRISE"))
        .isSameInstanceAs(StorageClass.STANDARD_FLEXBACKUP_ENTERPRISE);

    assertThat(Arrays.asList(StorageClass.values()))
        .containsAtLeast(
            StorageClass.STANDARD_ENTERPRISE,
            StorageClass.LR_STANDARD_ENTERPRISE,
            StorageClass.STANDARD_FLEXBACKUP_ENTERPRISE);
  }
}
