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

package com.google.cloud.universalledger.v1;

import com.google.api.core.BetaApi;
import com.google.cloud.universalledger.v1.UniversalLedgerGrpc.UniversalLedgerImplBase;
import com.google.protobuf.AbstractMessage;
import io.grpc.stub.StreamObserver;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import javax.annotation.Generated;

@BetaApi
@Generated("by gapic-generator-java")
public class MockUniversalLedgerImpl extends UniversalLedgerImplBase {
  private List<AbstractMessage> requests;
  private Queue<Object> responses;

  public MockUniversalLedgerImpl() {
    requests = new ArrayList<>();
    responses = new LinkedList<>();
  }

  public List<AbstractMessage> getRequests() {
    return requests;
  }

  public void addResponse(AbstractMessage response) {
    responses.add(response);
  }

  public void setResponses(List<AbstractMessage> responses) {
    this.responses = new LinkedList<Object>(responses);
  }

  public void addException(Exception exception) {
    responses.add(exception);
  }

  public void reset() {
    requests = new ArrayList<>();
    responses = new LinkedList<>();
  }

  @Override
  public void submitTransaction(
      SubmitTransactionRequest request,
      StreamObserver<SubmitTransactionResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SubmitTransactionResponse) {
      requests.add(request);
      responseObserver.onNext(((SubmitTransactionResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SubmitTransaction, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SubmitTransactionResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void listEndpoints(
      ListEndpointsRequest request, StreamObserver<ListEndpointsResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof ListEndpointsResponse) {
      requests.add(request);
      responseObserver.onNext(((ListEndpointsResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method ListEndpoints, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  ListEndpointsResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void getEndpoint(GetEndpointRequest request, StreamObserver<Endpoint> responseObserver) {
    Object response = responses.poll();
    if (response instanceof Endpoint) {
      requests.add(request);
      responseObserver.onNext(((Endpoint) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method GetEndpoint, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  Endpoint.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void submitOperationalTransaction(
      SubmitOperationalTransactionRequest request,
      StreamObserver<SubmitOperationalTransactionResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SubmitOperationalTransactionResponse) {
      requests.add(request);
      responseObserver.onNext(((SubmitOperationalTransactionResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SubmitOperationalTransaction, expected"
                      + " %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SubmitOperationalTransactionResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void queryTransactionState(
      QueryTransactionStateRequest request,
      StreamObserver<QueryTransactionStateResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof QueryTransactionStateResponse) {
      requests.add(request);
      responseObserver.onNext(((QueryTransactionStateResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method QueryTransactionState, expected %s or"
                      + " %s",
                  response == null ? "null" : response.getClass().getName(),
                  QueryTransactionStateResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void queryAccount(
      QueryAccountRequest request, StreamObserver<QueryAccountResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof QueryAccountResponse) {
      requests.add(request);
      responseObserver.onNext(((QueryAccountResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method QueryAccount, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  QueryAccountResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void queryData(
      QueryDataRequest request, StreamObserver<QueryDataResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof QueryDataResponse) {
      requests.add(request);
      responseObserver.onNext(((QueryDataResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method QueryData, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  QueryDataResponse.class.getName(),
                  Exception.class.getName())));
    }
  }
}
