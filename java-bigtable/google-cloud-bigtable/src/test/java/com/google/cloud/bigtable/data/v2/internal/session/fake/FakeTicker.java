/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.google.cloud.bigtable.data.v2.internal.session.fake;

import com.google.common.base.Ticker;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

public final class FakeTicker extends Ticker {
  private final AtomicLong nanos;

  public FakeTicker(long initialNanos) {
    this.nanos = new AtomicLong(initialNanos);
  }

  public void set(long value) {
    nanos.set(value);
  }

  public void advance(Duration delta) {
    nanos.addAndGet(delta.toNanos());
  }

  @Override
  public long read() {
    return nanos.get();
  }
}
