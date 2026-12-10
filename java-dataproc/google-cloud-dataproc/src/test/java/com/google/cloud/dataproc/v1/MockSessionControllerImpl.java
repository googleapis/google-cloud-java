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
import com.google.cloud.dataproc.v1.SessionControllerGrpc.SessionControllerImplBase;
import com.google.longrunning.Operation;
import com.google.protobuf.AbstractMessage;
import io.grpc.stub.StreamObserver;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import javax.annotation.Generated;

@BetaApi
@Generated("by gapic-generator-java")
public class MockSessionControllerImpl extends SessionControllerImplBase {
  private List<AbstractMessage> requests;
  private Queue<Object> responses;

  public MockSessionControllerImpl() {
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
  public void createSession(
      CreateSessionRequest request, StreamObserver<Operation> responseObserver) {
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
                  "Unrecognized response type %s for method CreateSession, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  Operation.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void getSession(GetSessionRequest request, StreamObserver<Session> responseObserver) {
    Object response = responses.poll();
    if (response instanceof Session) {
      requests.add(request);
      responseObserver.onNext(((Session) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method GetSession, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  Session.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void listSessions(
      ListSessionsRequest request, StreamObserver<ListSessionsResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof ListSessionsResponse) {
      requests.add(request);
      responseObserver.onNext(((ListSessionsResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method ListSessions, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  ListSessionsResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void terminateSession(
      TerminateSessionRequest request, StreamObserver<Operation> responseObserver) {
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
                  "Unrecognized response type %s for method TerminateSession, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  Operation.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void deleteSession(
      DeleteSessionRequest request, StreamObserver<Operation> responseObserver) {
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
                  "Unrecognized response type %s for method DeleteSession, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  Operation.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSessionSparkApplications(
      SearchSessionSparkApplicationsRequest request,
      StreamObserver<SearchSessionSparkApplicationsResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSessionSparkApplicationsResponse) {
      requests.add(request);
      responseObserver.onNext(((SearchSessionSparkApplicationsResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SearchSessionSparkApplications,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSessionSparkApplicationsResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSessionSparkApplication(
      AccessSessionSparkApplicationRequest request,
      StreamObserver<AccessSessionSparkApplicationResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSessionSparkApplicationResponse) {
      requests.add(request);
      responseObserver.onNext(((AccessSessionSparkApplicationResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method AccessSessionSparkApplication, expected"
                      + " %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSessionSparkApplicationResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSessionSparkApplicationJobs(
      SearchSessionSparkApplicationJobsRequest request,
      StreamObserver<SearchSessionSparkApplicationJobsResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSessionSparkApplicationJobsResponse) {
      requests.add(request);
      responseObserver.onNext(((SearchSessionSparkApplicationJobsResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SearchSessionSparkApplicationJobs,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSessionSparkApplicationJobsResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSessionSparkApplicationJob(
      AccessSessionSparkApplicationJobRequest request,
      StreamObserver<AccessSessionSparkApplicationJobResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSessionSparkApplicationJobResponse) {
      requests.add(request);
      responseObserver.onNext(((AccessSessionSparkApplicationJobResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method AccessSessionSparkApplicationJob,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSessionSparkApplicationJobResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSessionSparkApplicationStages(
      SearchSessionSparkApplicationStagesRequest request,
      StreamObserver<SearchSessionSparkApplicationStagesResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSessionSparkApplicationStagesResponse) {
      requests.add(request);
      responseObserver.onNext(((SearchSessionSparkApplicationStagesResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SearchSessionSparkApplicationStages,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSessionSparkApplicationStagesResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSessionSparkApplicationStageAttempts(
      SearchSessionSparkApplicationStageAttemptsRequest request,
      StreamObserver<SearchSessionSparkApplicationStageAttemptsResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSessionSparkApplicationStageAttemptsResponse) {
      requests.add(request);
      responseObserver.onNext(((SearchSessionSparkApplicationStageAttemptsResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " SearchSessionSparkApplicationStageAttempts, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSessionSparkApplicationStageAttemptsResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSessionSparkApplicationStageAttempt(
      AccessSessionSparkApplicationStageAttemptRequest request,
      StreamObserver<AccessSessionSparkApplicationStageAttemptResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSessionSparkApplicationStageAttemptResponse) {
      requests.add(request);
      responseObserver.onNext(((AccessSessionSparkApplicationStageAttemptResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " AccessSessionSparkApplicationStageAttempt, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSessionSparkApplicationStageAttemptResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSessionSparkApplicationStageAttemptTasks(
      SearchSessionSparkApplicationStageAttemptTasksRequest request,
      StreamObserver<SearchSessionSparkApplicationStageAttemptTasksResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSessionSparkApplicationStageAttemptTasksResponse) {
      requests.add(request);
      responseObserver.onNext(((SearchSessionSparkApplicationStageAttemptTasksResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " SearchSessionSparkApplicationStageAttemptTasks, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSessionSparkApplicationStageAttemptTasksResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSessionSparkApplicationExecutors(
      SearchSessionSparkApplicationExecutorsRequest request,
      StreamObserver<SearchSessionSparkApplicationExecutorsResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSessionSparkApplicationExecutorsResponse) {
      requests.add(request);
      responseObserver.onNext(((SearchSessionSparkApplicationExecutorsResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SearchSessionSparkApplicationExecutors,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSessionSparkApplicationExecutorsResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSessionSparkApplicationExecutorStageSummary(
      SearchSessionSparkApplicationExecutorStageSummaryRequest request,
      StreamObserver<SearchSessionSparkApplicationExecutorStageSummaryResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSessionSparkApplicationExecutorStageSummaryResponse) {
      requests.add(request);
      responseObserver.onNext(
          ((SearchSessionSparkApplicationExecutorStageSummaryResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " SearchSessionSparkApplicationExecutorStageSummary, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSessionSparkApplicationExecutorStageSummaryResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSessionSparkApplicationSqlQueries(
      SearchSessionSparkApplicationSqlQueriesRequest request,
      StreamObserver<SearchSessionSparkApplicationSqlQueriesResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSessionSparkApplicationSqlQueriesResponse) {
      requests.add(request);
      responseObserver.onNext(((SearchSessionSparkApplicationSqlQueriesResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " SearchSessionSparkApplicationSqlQueries, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSessionSparkApplicationSqlQueriesResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSessionSparkApplicationSqlQuery(
      AccessSessionSparkApplicationSqlQueryRequest request,
      StreamObserver<AccessSessionSparkApplicationSqlQueryResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSessionSparkApplicationSqlQueryResponse) {
      requests.add(request);
      responseObserver.onNext(((AccessSessionSparkApplicationSqlQueryResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method AccessSessionSparkApplicationSqlQuery,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSessionSparkApplicationSqlQueryResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSessionSparkApplicationSqlSparkPlanGraph(
      AccessSessionSparkApplicationSqlSparkPlanGraphRequest request,
      StreamObserver<AccessSessionSparkApplicationSqlSparkPlanGraphResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSessionSparkApplicationSqlSparkPlanGraphResponse) {
      requests.add(request);
      responseObserver.onNext(((AccessSessionSparkApplicationSqlSparkPlanGraphResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " AccessSessionSparkApplicationSqlSparkPlanGraph, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSessionSparkApplicationSqlSparkPlanGraphResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSessionSparkApplicationStageRddOperationGraph(
      AccessSessionSparkApplicationStageRddOperationGraphRequest request,
      StreamObserver<AccessSessionSparkApplicationStageRddOperationGraphResponse>
          responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSessionSparkApplicationStageRddOperationGraphResponse) {
      requests.add(request);
      responseObserver.onNext(
          ((AccessSessionSparkApplicationStageRddOperationGraphResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " AccessSessionSparkApplicationStageRddOperationGraph, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSessionSparkApplicationStageRddOperationGraphResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSessionSparkApplicationEnvironmentInfo(
      AccessSessionSparkApplicationEnvironmentInfoRequest request,
      StreamObserver<AccessSessionSparkApplicationEnvironmentInfoResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSessionSparkApplicationEnvironmentInfoResponse) {
      requests.add(request);
      responseObserver.onNext(((AccessSessionSparkApplicationEnvironmentInfoResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " AccessSessionSparkApplicationEnvironmentInfo, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSessionSparkApplicationEnvironmentInfoResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void summarizeSessionSparkApplicationJobs(
      SummarizeSessionSparkApplicationJobsRequest request,
      StreamObserver<SummarizeSessionSparkApplicationJobsResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SummarizeSessionSparkApplicationJobsResponse) {
      requests.add(request);
      responseObserver.onNext(((SummarizeSessionSparkApplicationJobsResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SummarizeSessionSparkApplicationJobs,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SummarizeSessionSparkApplicationJobsResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void summarizeSessionSparkApplicationStages(
      SummarizeSessionSparkApplicationStagesRequest request,
      StreamObserver<SummarizeSessionSparkApplicationStagesResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SummarizeSessionSparkApplicationStagesResponse) {
      requests.add(request);
      responseObserver.onNext(((SummarizeSessionSparkApplicationStagesResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method SummarizeSessionSparkApplicationStages,"
                      + " expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SummarizeSessionSparkApplicationStagesResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void summarizeSessionSparkApplicationStageAttemptTasks(
      SummarizeSessionSparkApplicationStageAttemptTasksRequest request,
      StreamObserver<SummarizeSessionSparkApplicationStageAttemptTasksResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SummarizeSessionSparkApplicationStageAttemptTasksResponse) {
      requests.add(request);
      responseObserver.onNext(
          ((SummarizeSessionSparkApplicationStageAttemptTasksResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " SummarizeSessionSparkApplicationStageAttemptTasks, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SummarizeSessionSparkApplicationStageAttemptTasksResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void summarizeSessionSparkApplicationExecutors(
      SummarizeSessionSparkApplicationExecutorsRequest request,
      StreamObserver<SummarizeSessionSparkApplicationExecutorsResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SummarizeSessionSparkApplicationExecutorsResponse) {
      requests.add(request);
      responseObserver.onNext(((SummarizeSessionSparkApplicationExecutorsResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " SummarizeSessionSparkApplicationExecutors, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SummarizeSessionSparkApplicationExecutorsResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void searchSessionSparkApplicationNativeSqlQueries(
      SearchSessionSparkApplicationNativeSqlQueriesRequest request,
      StreamObserver<SearchSessionSparkApplicationNativeSqlQueriesResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof SearchSessionSparkApplicationNativeSqlQueriesResponse) {
      requests.add(request);
      responseObserver.onNext(((SearchSessionSparkApplicationNativeSqlQueriesResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " SearchSessionSparkApplicationNativeSqlQueries, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  SearchSessionSparkApplicationNativeSqlQueriesResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSessionSparkApplicationNativeSqlQuery(
      AccessSessionSparkApplicationNativeSqlQueryRequest request,
      StreamObserver<AccessSessionSparkApplicationNativeSqlQueryResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSessionSparkApplicationNativeSqlQueryResponse) {
      requests.add(request);
      responseObserver.onNext(((AccessSessionSparkApplicationNativeSqlQueryResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " AccessSessionSparkApplicationNativeSqlQuery, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSessionSparkApplicationNativeSqlQueryResponse.class.getName(),
                  Exception.class.getName())));
    }
  }

  @Override
  public void accessSessionSparkApplicationNativeBuildInfo(
      AccessSessionSparkApplicationNativeBuildInfoRequest request,
      StreamObserver<AccessSessionSparkApplicationNativeBuildInfoResponse> responseObserver) {
    Object response = responses.poll();
    if (response instanceof AccessSessionSparkApplicationNativeBuildInfoResponse) {
      requests.add(request);
      responseObserver.onNext(((AccessSessionSparkApplicationNativeBuildInfoResponse) response));
      responseObserver.onCompleted();
    } else if (response instanceof Exception) {
      responseObserver.onError(((Exception) response));
    } else {
      responseObserver.onError(
          new IllegalArgumentException(
              String.format(
                  "Unrecognized response type %s for method"
                      + " AccessSessionSparkApplicationNativeBuildInfo, expected %s or %s",
                  response == null ? "null" : response.getClass().getName(),
                  AccessSessionSparkApplicationNativeBuildInfoResponse.class.getName(),
                  Exception.class.getName())));
    }
  }
}
