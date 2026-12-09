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

import static com.google.ads.admanager.v1.ExchangeBrandServiceClient.ListExchangeBrandsPagedResponse;

import com.google.ads.admanager.v1.ExchangeBrand;
import com.google.ads.admanager.v1.GetExchangeBrandRequest;
import com.google.ads.admanager.v1.ListExchangeBrandsRequest;
import com.google.ads.admanager.v1.ListExchangeBrandsResponse;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.rpc.UnaryCallable;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Base stub class for the ExchangeBrandService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public abstract class ExchangeBrandServiceStub implements BackgroundResource {

  public UnaryCallable<GetExchangeBrandRequest, ExchangeBrand> getExchangeBrandCallable() {
    throw new UnsupportedOperationException("Not implemented: getExchangeBrandCallable()");
  }

  public UnaryCallable<ListExchangeBrandsRequest, ListExchangeBrandsPagedResponse>
      listExchangeBrandsPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listExchangeBrandsPagedCallable()");
  }

  public UnaryCallable<ListExchangeBrandsRequest, ListExchangeBrandsResponse>
      listExchangeBrandsCallable() {
    throw new UnsupportedOperationException("Not implemented: listExchangeBrandsCallable()");
  }

  @Override
  public abstract void close();
}
