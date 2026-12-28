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

package com.google.ads.admanager.v1.stub;

import static com.google.ads.admanager.v1.ExchangeAdvertiserServiceClient.ListExchangeAdvertisersPagedResponse;

import com.google.ads.admanager.v1.ExchangeAdvertiser;
import com.google.ads.admanager.v1.GetExchangeAdvertiserRequest;
import com.google.ads.admanager.v1.ListExchangeAdvertisersRequest;
import com.google.ads.admanager.v1.ListExchangeAdvertisersResponse;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.rpc.UnaryCallable;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Base stub class for the ExchangeAdvertiserService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public abstract class ExchangeAdvertiserServiceStub implements BackgroundResource {

  public UnaryCallable<GetExchangeAdvertiserRequest, ExchangeAdvertiser>
      getExchangeAdvertiserCallable() {
    throw new UnsupportedOperationException("Not implemented: getExchangeAdvertiserCallable()");
  }

  public UnaryCallable<ListExchangeAdvertisersRequest, ListExchangeAdvertisersPagedResponse>
      listExchangeAdvertisersPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: listExchangeAdvertisersPagedCallable()");
  }

  public UnaryCallable<ListExchangeAdvertisersRequest, ListExchangeAdvertisersResponse>
      listExchangeAdvertisersCallable() {
    throw new UnsupportedOperationException("Not implemented: listExchangeAdvertisersCallable()");
  }

  @Override
  public abstract void close();
}
