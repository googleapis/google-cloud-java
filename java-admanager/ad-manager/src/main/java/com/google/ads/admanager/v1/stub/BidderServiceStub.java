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

import static com.google.ads.admanager.v1.BidderServiceClient.ListBiddersPagedResponse;

import com.google.ads.admanager.v1.Bidder;
import com.google.ads.admanager.v1.GetBidderRequest;
import com.google.ads.admanager.v1.ListBiddersRequest;
import com.google.ads.admanager.v1.ListBiddersResponse;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.rpc.UnaryCallable;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Base stub class for the BidderService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public abstract class BidderServiceStub implements BackgroundResource {

  public UnaryCallable<GetBidderRequest, Bidder> getBidderCallable() {
    throw new UnsupportedOperationException("Not implemented: getBidderCallable()");
  }

  public UnaryCallable<ListBiddersRequest, ListBiddersPagedResponse> listBiddersPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listBiddersPagedCallable()");
  }

  public UnaryCallable<ListBiddersRequest, ListBiddersResponse> listBiddersCallable() {
    throw new UnsupportedOperationException("Not implemented: listBiddersCallable()");
  }

  @Override
  public abstract void close();
}
