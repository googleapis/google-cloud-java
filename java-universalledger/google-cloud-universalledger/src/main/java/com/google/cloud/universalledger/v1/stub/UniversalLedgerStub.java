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

package com.google.cloud.universalledger.v1.stub;

import static com.google.cloud.universalledger.v1.UniversalLedgerClient.ListEndpointsPagedResponse;

import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.universalledger.v1.Endpoint;
import com.google.cloud.universalledger.v1.GetEndpointRequest;
import com.google.cloud.universalledger.v1.ListEndpointsRequest;
import com.google.cloud.universalledger.v1.ListEndpointsResponse;
import com.google.cloud.universalledger.v1.QueryAccountRequest;
import com.google.cloud.universalledger.v1.QueryAccountResponse;
import com.google.cloud.universalledger.v1.QueryDataRequest;
import com.google.cloud.universalledger.v1.QueryDataResponse;
import com.google.cloud.universalledger.v1.QueryTransactionStateRequest;
import com.google.cloud.universalledger.v1.QueryTransactionStateResponse;
import com.google.cloud.universalledger.v1.SubmitOperationalTransactionRequest;
import com.google.cloud.universalledger.v1.SubmitOperationalTransactionResponse;
import com.google.cloud.universalledger.v1.SubmitTransactionRequest;
import com.google.cloud.universalledger.v1.SubmitTransactionResponse;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Base stub class for the UniversalLedger service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public abstract class UniversalLedgerStub implements BackgroundResource {

  public UnaryCallable<SubmitTransactionRequest, SubmitTransactionResponse>
      submitTransactionCallable() {
    throw new UnsupportedOperationException("Not implemented: submitTransactionCallable()");
  }

  public UnaryCallable<ListEndpointsRequest, ListEndpointsPagedResponse>
      listEndpointsPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listEndpointsPagedCallable()");
  }

  public UnaryCallable<ListEndpointsRequest, ListEndpointsResponse> listEndpointsCallable() {
    throw new UnsupportedOperationException("Not implemented: listEndpointsCallable()");
  }

  public UnaryCallable<GetEndpointRequest, Endpoint> getEndpointCallable() {
    throw new UnsupportedOperationException("Not implemented: getEndpointCallable()");
  }

  public UnaryCallable<SubmitOperationalTransactionRequest, SubmitOperationalTransactionResponse>
      submitOperationalTransactionCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: submitOperationalTransactionCallable()");
  }

  @Deprecated
  public UnaryCallable<QueryTransactionStateRequest, QueryTransactionStateResponse>
      queryTransactionStateCallable() {
    throw new UnsupportedOperationException("Not implemented: queryTransactionStateCallable()");
  }

  @Deprecated
  public UnaryCallable<QueryAccountRequest, QueryAccountResponse> queryAccountCallable() {
    throw new UnsupportedOperationException("Not implemented: queryAccountCallable()");
  }

  public UnaryCallable<QueryDataRequest, QueryDataResponse> queryDataCallable() {
    throw new UnsupportedOperationException("Not implemented: queryDataCallable()");
  }

  @Override
  public abstract void close();
}
