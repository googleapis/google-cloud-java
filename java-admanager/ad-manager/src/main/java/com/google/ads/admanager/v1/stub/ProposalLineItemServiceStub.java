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

import static com.google.ads.admanager.v1.ProposalLineItemServiceClient.ListProposalLineItemsPagedResponse;

import com.google.ads.admanager.v1.BatchArchiveProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchArchiveProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchCreateProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchCreateProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchPauseProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchPauseProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchReleaseProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchReleaseProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchReserveProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchReserveProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchResumeProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchResumeProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchUnarchiveProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchUnarchiveProposalLineItemsResponse;
import com.google.ads.admanager.v1.BatchUpdateProposalLineItemsRequest;
import com.google.ads.admanager.v1.BatchUpdateProposalLineItemsResponse;
import com.google.ads.admanager.v1.CreateProposalLineItemRequest;
import com.google.ads.admanager.v1.GetProposalLineItemRequest;
import com.google.ads.admanager.v1.ListProposalLineItemsRequest;
import com.google.ads.admanager.v1.ListProposalLineItemsResponse;
import com.google.ads.admanager.v1.ProposalLineItem;
import com.google.ads.admanager.v1.UpdateProposalLineItemRequest;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.rpc.UnaryCallable;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Base stub class for the ProposalLineItemService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public abstract class ProposalLineItemServiceStub implements BackgroundResource {

  public UnaryCallable<GetProposalLineItemRequest, ProposalLineItem> getProposalLineItemCallable() {
    throw new UnsupportedOperationException("Not implemented: getProposalLineItemCallable()");
  }

  public UnaryCallable<ListProposalLineItemsRequest, ListProposalLineItemsPagedResponse>
      listProposalLineItemsPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: listProposalLineItemsPagedCallable()");
  }

  public UnaryCallable<ListProposalLineItemsRequest, ListProposalLineItemsResponse>
      listProposalLineItemsCallable() {
    throw new UnsupportedOperationException("Not implemented: listProposalLineItemsCallable()");
  }

  public UnaryCallable<CreateProposalLineItemRequest, ProposalLineItem>
      createProposalLineItemCallable() {
    throw new UnsupportedOperationException("Not implemented: createProposalLineItemCallable()");
  }

  public UnaryCallable<BatchCreateProposalLineItemsRequest, BatchCreateProposalLineItemsResponse>
      batchCreateProposalLineItemsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: batchCreateProposalLineItemsCallable()");
  }

  public UnaryCallable<UpdateProposalLineItemRequest, ProposalLineItem>
      updateProposalLineItemCallable() {
    throw new UnsupportedOperationException("Not implemented: updateProposalLineItemCallable()");
  }

  public UnaryCallable<BatchUpdateProposalLineItemsRequest, BatchUpdateProposalLineItemsResponse>
      batchUpdateProposalLineItemsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: batchUpdateProposalLineItemsCallable()");
  }

  public UnaryCallable<BatchArchiveProposalLineItemsRequest, BatchArchiveProposalLineItemsResponse>
      batchArchiveProposalLineItemsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: batchArchiveProposalLineItemsCallable()");
  }

  public UnaryCallable<
          BatchUnarchiveProposalLineItemsRequest, BatchUnarchiveProposalLineItemsResponse>
      batchUnarchiveProposalLineItemsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: batchUnarchiveProposalLineItemsCallable()");
  }

  public UnaryCallable<BatchReleaseProposalLineItemsRequest, BatchReleaseProposalLineItemsResponse>
      batchReleaseProposalLineItemsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: batchReleaseProposalLineItemsCallable()");
  }

  public UnaryCallable<BatchPauseProposalLineItemsRequest, BatchPauseProposalLineItemsResponse>
      batchPauseProposalLineItemsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: batchPauseProposalLineItemsCallable()");
  }

  public UnaryCallable<BatchResumeProposalLineItemsRequest, BatchResumeProposalLineItemsResponse>
      batchResumeProposalLineItemsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: batchResumeProposalLineItemsCallable()");
  }

  public UnaryCallable<BatchReserveProposalLineItemsRequest, BatchReserveProposalLineItemsResponse>
      batchReserveProposalLineItemsCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: batchReserveProposalLineItemsCallable()");
  }

  @Override
  public abstract void close();
}
