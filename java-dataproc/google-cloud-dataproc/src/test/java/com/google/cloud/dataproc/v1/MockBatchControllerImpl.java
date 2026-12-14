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

package com.google.cloud.dataproc.v1;

import com.google.api.core.BetaApi;
import com.google.cloud.dataproc.v1.BatchControllerGrpc.BatchControllerImplBase;
import com.google.longrunning.Operation;
import com.google.protobuf.AbstractMessage;
import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import javax.annotation.Generated;

@BetaApi
@Generated("by gapic-generator-java")
public class MockBatchControllerImpl extends BatchControllerImplBase {
  private List<AbstractMessage> requests;
  private Queue<Object> responses;

  public MockBatchControllerImpl() {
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
  public void createBatch(CreateBatchRequest request, StreamObserver<Operation> responseObserver) {
    Object response = responses.poll();
    if (response instanceof Operation) {
      requests.add(request);
      responseObserver.onNext(((Operation) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method CreateBatch, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  Operation.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void getBatch(GetBatchRequest request, StreamObserver<Batch> responseObserver) {
    Object response = responses.poll();
    if (response instanceof Batch) {
      requests.add(request);
      responseObserver.onNext(((Batch) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method GetBatch, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  Batch.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void listBatches(
      ListBatchesRequest request, StreamObserver<ListBatchesResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof ListBatchesResponse) {
      requests.add(request);
      responseObserver.onNext(((ListBatchesResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method ListBatches, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  ListBatchesResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void deleteBatch(DeleteBatchRequest request, StreamObserver<Empty> responseObserver) {
    Object response = responses.poll();
    if (response instanceof Empty) {
      requests.add(request);
      responseObserver.onNext(((Empty) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method DeleteBatch, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  Empty.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSparkApplications(
      SearchSparkApplicationsRequest request,
      StreamObserver<SearchSparkApplicationsResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSparkApplicationsResponse) {
      requests.add(request);
      responseObserver.onNext(((SearchSparkApplicationsResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SearchSparkApplications, expected %s or"
                      + " %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSparkApplicationsResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSparkApplication(
      AccessSparkApplicationRequest request,
      StreamObserver<AccessSparkApplicationResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSparkApplicationResponse) {
      requests.add(request);
      responseObserver.onNext(((AccessSparkApplicationResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method AccessSparkApplication, expected %s or"
                      + " %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSparkApplicationResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSparkApplicationJobs(
      SearchSparkApplicationJobsRequest request,
      StreamObserver<SearchSparkApplicationJobsResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSparkApplicationJobsResponse) {
      requests.add(request);
      responseObserver.onNext(((SearchSparkApplicationJobsResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SearchSparkApplicationJobs, expected %s"
                      + " or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSparkApplicationJobsResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSparkApplicationJob(
      AccessSparkApplicationJobRequest request,
      StreamObserver<AccessSparkApplicationJobResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSparkApplicationJobResponse) {
      requests.add(request);
      responseObserver.onNext(((AccessSparkApplicationJobResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method AccessSparkApplicationJob, expected %s"
                      + " or %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSparkApplicationJobResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSparkApplicationStages(
      SearchSparkApplicationStagesRequest request,
      StreamObserver<SearchSparkApplicationStagesResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSparkApplicationStagesResponse) {
      requests.add(request);
      responseObserver.onNext(((SearchSparkApplicationStagesResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SearchSparkApplicationStages, expected"
                      + " %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSparkApplicationStagesResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSparkApplicationStageAttempts(
      SearchSparkApplicationStageAttemptsRequest request,
      StreamObserver<SearchSparkApplicationStageAttemptsResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSparkApplicationStageAttemptsResponse) {
      requests.add(request);
      responseObserver.onNext(((SearchSparkApplicationStageAttemptsResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SearchSparkApplicationStageAttempts,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSparkApplicationStageAttemptsResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSparkApplicationStageAttempt(
      AccessSparkApplicationStageAttemptRequest request,
      StreamObserver<AccessSparkApplicationStageAttemptResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSparkApplicationStageAttemptResponse) {
      requests.add(request);
      responseObserver.onNext(((AccessSparkApplicationStageAttemptResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method AccessSparkApplicationStageAttempt,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSparkApplicationStageAttemptResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSparkApplicationStageAttemptTasks(
      SearchSparkApplicationStageAttemptTasksRequest request,
      StreamObserver<SearchSparkApplicationStageAttemptTasksResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSparkApplicationStageAttemptTasksResponse) {
      requests.add(request);
      responseObserver.onNext(((SearchSparkApplicationStageAttemptTasksResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " SearchSparkApplicationStageAttemptTasks, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSparkApplicationStageAttemptTasksResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSparkApplicationExecutors(
      SearchSparkApplicationExecutorsRequest request,
      StreamObserver<SearchSparkApplicationExecutorsResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSparkApplicationExecutorsResponse) {
      requests.add(request);
      responseObserver.onNext(((SearchSparkApplicationExecutorsResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SearchSparkApplicationExecutors,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSparkApplicationExecutorsResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSparkApplicationExecutorStageSummary(
      SearchSparkApplicationExecutorStageSummaryRequest request,
      StreamObserver<SearchSparkApplicationExecutorStageSummaryResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSparkApplicationExecutorStageSummaryResponse) {
      requests.add(request);
      responseObserver.onNext(((SearchSparkApplicationExecutorStageSummaryResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " SearchSparkApplicationExecutorStageSummary, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSparkApplicationExecutorStageSummaryResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSparkApplicationSqlQueries(
      SearchSparkApplicationSqlQueriesRequest request,
      StreamObserver<SearchSparkApplicationSqlQueriesResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSparkApplicationSqlQueriesResponse) {
      requests.add(request);
      responseObserver.onNext(((SearchSparkApplicationSqlQueriesResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SearchSparkApplicationSqlQueries,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSparkApplicationSqlQueriesResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSparkApplicationSqlQuery(
      AccessSparkApplicationSqlQueryRequest request,
      StreamObserver<AccessSparkApplicationSqlQueryResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSparkApplicationSqlQueryResponse) {
      requests.add(request);
      responseObserver.onNext(((AccessSparkApplicationSqlQueryResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method AccessSparkApplicationSqlQuery,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSparkApplicationSqlQueryResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSparkApplicationSqlSparkPlanGraph(
      AccessSparkApplicationSqlSparkPlanGraphRequest request,
      StreamObserver<AccessSparkApplicationSqlSparkPlanGraphResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSparkApplicationSqlSparkPlanGraphResponse) {
      requests.add(request);
      responseObserver.onNext(((AccessSparkApplicationSqlSparkPlanGraphResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " AccessSparkApplicationSqlSparkPlanGraph, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSparkApplicationSqlSparkPlanGraphResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSparkApplicationStageRddOperationGraph(
      AccessSparkApplicationStageRddOperationGraphRequest request,
      StreamObserver<AccessSparkApplicationStageRddOperationGraphResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSparkApplicationStageRddOperationGraphResponse) {
      requests.add(request);
      responseObserver.onNext(((AccessSparkApplicationStageRddOperationGraphResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " AccessSparkApplicationStageRddOperationGraph, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSparkApplicationStageRddOperationGraphResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSparkApplicationEnvironmentInfo(
      AccessSparkApplicationEnvironmentInfoRequest request,
      StreamObserver<AccessSparkApplicationEnvironmentInfoResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSparkApplicationEnvironmentInfoResponse) {
      requests.add(request);
      responseObserver.onNext(((AccessSparkApplicationEnvironmentInfoResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method AccessSparkApplicationEnvironmentInfo,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSparkApplicationEnvironmentInfoResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void summarizeSparkApplicationJobs(
      SummarizeSparkApplicationJobsRequest request,
      StreamObserver<SummarizeSparkApplicationJobsResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SummarizeSparkApplicationJobsResponse) {
      requests.add(request);
      responseObserver.onNext(((SummarizeSparkApplicationJobsResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SummarizeSparkApplicationJobs, expected"
                      + " %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SummarizeSparkApplicationJobsResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void summarizeSparkApplicationStages(
      SummarizeSparkApplicationStagesRequest request,
      StreamObserver<SummarizeSparkApplicationStagesResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SummarizeSparkApplicationStagesResponse) {
      requests.add(request);
      responseObserver.onNext(((SummarizeSparkApplicationStagesResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SummarizeSparkApplicationStages,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SummarizeSparkApplicationStagesResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void summarizeSparkApplicationStageAttemptTasks(
      SummarizeSparkApplicationStageAttemptTasksRequest request,
      StreamObserver<SummarizeSparkApplicationStageAttemptTasksResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SummarizeSparkApplicationStageAttemptTasksResponse) {
      requests.add(request);
      responseObserver.onNext(((SummarizeSparkApplicationStageAttemptTasksResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " SummarizeSparkApplicationStageAttemptTasks, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SummarizeSparkApplicationStageAttemptTasksResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void summarizeSparkApplicationExecutors(
      SummarizeSparkApplicationExecutorsRequest request,
      StreamObserver<SummarizeSparkApplicationExecutorsResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SummarizeSparkApplicationExecutorsResponse) {
      requests.add(request);
      responseObserver.onNext(((SummarizeSparkApplicationExecutorsResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SummarizeSparkApplicationExecutors,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SummarizeSparkApplicationExecutorsResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSparkApplicationNativeSqlQueries(
      SearchSparkApplicationNativeSqlQueriesRequest request,
      StreamObserver<SearchSparkApplicationNativeSqlQueriesResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSparkApplicationNativeSqlQueriesResponse) {
      requests.add(request);
      responseObserver.onNext(((SearchSparkApplicationNativeSqlQueriesResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SearchSparkApplicationNativeSqlQueries,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSparkApplicationNativeSqlQueriesResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSparkApplicationNativeSqlQuery(
      AccessSparkApplicationNativeSqlQueryRequest request,
      StreamObserver<AccessSparkApplicationNativeSqlQueryResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSparkApplicationNativeSqlQueryResponse) {
      requests.add(request);
      responseObserver.onNext(((AccessSparkApplicationNativeSqlQueryResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method AccessSparkApplicationNativeSqlQuery,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSparkApplicationNativeSqlQueryResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSparkApplicationNativeBuildInfo(
      AccessSparkApplicationNativeBuildInfoRequest request,
      StreamObserver<AccessSparkApplicationNativeBuildInfoResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSparkApplicationNativeBuildInfoResponse) {
      requests.add(request);
      responseObserver.onNext(((AccessSparkApplicationNativeBuildInfoResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method AccessSparkApplicationNativeBuildInfo,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSparkApplicationNativeBuildInfoResponse.class.getName(),
                  Exception.class.getName())));
    }
  }
}
