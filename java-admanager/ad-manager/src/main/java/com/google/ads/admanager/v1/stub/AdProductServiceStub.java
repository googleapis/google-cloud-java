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

import static com.google.ads.admanager.v1.AdProductServiceClient.ListAdProductsPagedResponse;

import com.google.ads.admanager.v1.AdProduct;
import com.google.ads.admanager.v1.BatchArchiveAdProductsRequest;
import com.google.ads.admanager.v1.BatchArchiveAdProductsResponse;
import com.google.ads.admanager.v1.BatchCreateAdProductsRequest;
import com.google.ads.admanager.v1.BatchCreateAdProductsResponse;
import com.google.ads.admanager.v1.BatchUnarchiveAdProductsRequest;
import com.google.ads.admanager.v1.BatchUnarchiveAdProductsResponse;
import com.google.ads.admanager.v1.BatchUpdateAdProductsRequest;
import com.google.ads.admanager.v1.BatchUpdateAdProductsResponse;
import com.google.ads.admanager.v1.CreateAdProductRequest;
import com.google.ads.admanager.v1.GetAdProductRequest;
import com.google.ads.admanager.v1.ListAdProductsRequest;
import com.google.ads.admanager.v1.ListAdProductsResponse;
import com.google.ads.admanager.v1.UpdateAdProductRequest;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.rpc.UnaryCallable;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Base stub class for the AdProductService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public abstract class AdProductServiceStub implements BackgroundResource {

  public UnaryCallable<GetAdProductRequest, AdProduct> getAdProductCallable() {
    throw new UnsupportedOperationException("Not implemented: getAdProductCallable()");
  }

  public UnaryCallable<ListAdProductsRequest, ListAdProductsPagedResponse>
      listAdProductsPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listAdProductsPagedCallable()");
  }

  public UnaryCallable<ListAdProductsRequest, ListAdProductsResponse> listAdProductsCallable() {
    throw new UnsupportedOperationException("Not implemented: listAdProductsCallable()");
  }

  public UnaryCallable<CreateAdProductRequest, AdProduct> createAdProductCallable() {
    throw new UnsupportedOperationException("Not implemented: createAdProductCallable()");
  }

  public UnaryCallable<BatchCreateAdProductsRequest, BatchCreateAdProductsResponse>
      batchCreateAdProductsCallable() {
    throw new UnsupportedOperationException("Not implemented: batchCreateAdProductsCallable()");
  }

  public UnaryCallable<UpdateAdProductRequest, AdProduct> updateAdProductCallable() {
    throw new UnsupportedOperationException("Not implemented: updateAdProductCallable()");
  }

  public UnaryCallable<BatchUpdateAdProductsRequest, BatchUpdateAdProductsResponse>
      batchUpdateAdProductsCallable() {
    throw new UnsupportedOperationException("Not implemented: batchUpdateAdProductsCallable()");
  }

  public UnaryCallable<BatchArchiveAdProductsRequest, BatchArchiveAdProductsResponse>
      batchArchiveAdProductsCallable() {
    throw new UnsupportedOperationException("Not implemented: batchArchiveAdProductsCallable()");
  }

  public UnaryCallable<BatchUnarchiveAdProductsRequest, BatchUnarchiveAdProductsResponse>
      batchUnarchiveAdProductsCallable() {
    throw new UnsupportedOperationException("Not implemented: batchUnarchiveAdProductsCallable()");
  }

  @Override
  public abstract void close();
}
