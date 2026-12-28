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

import com.google.api.core.ApiFuture;
import com.google.api.core.ApiFutures;
import com.google.api.core.BetaApi;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.httpjson.longrunning.OperationsClient;
import com.google.api.gax.longrunning.OperationFuture;
import com.google.api.gax.paging.AbstractFixedSizeCollection;
import com.google.api.gax.paging.AbstractPage;
import com.google.api.gax.paging.AbstractPagedListResponse;
import com.google.api.gax.rpc.OperationCallable;
import com.google.api.gax.rpc.PageContext;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.dataproc.v1.stub.SessionControllerStub;
import com.google.cloud.dataproc.v1.stub.SessionControllerStubSettings;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.iam.v1.GetIamPolicyRequest;
import com.google.iam.v1.Policy;
import com.google.iam.v1.SetIamPolicyRequest;
import com.google.iam.v1.TestIamPermissionsRequest;
import com.google.iam.v1.TestIamPermissionsResponse;
import com.google.longrunning.Operation;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: The `SessionController` provides methods to manage interactive sessions.
 *
 * <p>This class provides the ability to make remote calls to the backing service through method
 * calls that map to API methods. Sample code to get started:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
 *   SessionName name = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
 *   Session response = sessionControllerClient.getSession(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the SessionControllerClient object to clean up resources
 * such as threads. In the example above, try-with-resources is used, which automatically calls
 * close().
 *
 * <table>
 *    <caption>Methods</caption>
 *    <tr>
 *      <th>Method</th>
 *      <th>Description</th>
 *      <th>Method Variants</th>
 *    </tr>
 *    <tr>
 *      <td><p> CreateSession</td>
 *      <td><p> Create an interactive session asynchronously.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createSessionAsync(CreateSessionRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createSessionAsync(LocationName parent, Session session, String sessionId)
 *           <li><p> createSessionAsync(String parent, Session session, String sessionId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createSessionOperationCallable()
 *           <li><p> createSessionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetSession</td>
 *      <td><p> Gets the resource representation for an interactive session.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getSession(GetSessionRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getSession(SessionName name)
 *           <li><p> getSession(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getSessionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListSessions</td>
 *      <td><p> Lists interactive sessions.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listSessions(ListSessionsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listSessions(LocationName parent)
 *           <li><p> listSessions(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listSessionsPagedCallable()
 *           <li><p> listSessionsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> TerminateSession</td>
 *      <td><p> Terminates the interactive session.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> terminateSessionAsync(TerminateSessionRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> terminateSessionAsync(SessionName name)
 *           <li><p> terminateSessionAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> terminateSessionOperationCallable()
 *           <li><p> terminateSessionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteSession</td>
 *      <td><p> Deletes the interactive session resource. If the session is not in terminal state, it is terminated, and then deleted.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteSessionAsync(DeleteSessionRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> deleteSessionAsync(SessionName name)
 *           <li><p> deleteSessionAsync(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteSessionOperationCallable()
 *           <li><p> deleteSessionCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSessionSparkApplications</td>
 *      <td><p> Obtain high level information and list of Spark Applications corresponding to a session</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplications(SearchSessionSparkApplicationsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplications(SessionName parent)
 *           <li><p> searchSessionSparkApplications(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationsPagedCallable()
 *           <li><p> searchSessionSparkApplicationsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSessionSparkApplication</td>
 *      <td><p> Obtain high level information corresponding to a single Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplication(AccessSessionSparkApplicationRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplication(SparkApplicationName name, SessionName parent)
 *           <li><p> accessSessionSparkApplication(SparkApplicationName name, String parent)
 *           <li><p> accessSessionSparkApplication(String name, SessionName parent)
 *           <li><p> accessSessionSparkApplication(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSessionSparkApplicationJobs</td>
 *      <td><p> Obtain list of spark jobs corresponding to a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationJobs(SearchSessionSparkApplicationJobsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationJobs(SparkApplicationName name, SessionName parent)
 *           <li><p> searchSessionSparkApplicationJobs(SparkApplicationName name, String parent)
 *           <li><p> searchSessionSparkApplicationJobs(String name, SessionName parent)
 *           <li><p> searchSessionSparkApplicationJobs(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationJobsPagedCallable()
 *           <li><p> searchSessionSparkApplicationJobsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSessionSparkApplicationJob</td>
 *      <td><p> Obtain data corresponding to a spark job for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationJob(AccessSessionSparkApplicationJobRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationJob(SparkApplicationName name, SessionName parent, long jobId)
 *           <li><p> accessSessionSparkApplicationJob(SparkApplicationName name, String parent, long jobId)
 *           <li><p> accessSessionSparkApplicationJob(String name, SessionName parent, long jobId)
 *           <li><p> accessSessionSparkApplicationJob(String name, String parent, long jobId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationJobCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSessionSparkApplicationStages</td>
 *      <td><p> Obtain data corresponding to stages for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationStages(SearchSessionSparkApplicationStagesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationStages(SparkApplicationName name, SessionName parent)
 *           <li><p> searchSessionSparkApplicationStages(SparkApplicationName name, String parent)
 *           <li><p> searchSessionSparkApplicationStages(String name, SessionName parent)
 *           <li><p> searchSessionSparkApplicationStages(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationStagesPagedCallable()
 *           <li><p> searchSessionSparkApplicationStagesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSessionSparkApplicationStageAttempts</td>
 *      <td><p> Obtain data corresponding to a spark stage attempts for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationStageAttempts(SearchSessionSparkApplicationStageAttemptsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationStageAttempts(SparkApplicationName name, SessionName parent, long stageId)
 *           <li><p> searchSessionSparkApplicationStageAttempts(SparkApplicationName name, String parent, long stageId)
 *           <li><p> searchSessionSparkApplicationStageAttempts(String name, SessionName parent, long stageId)
 *           <li><p> searchSessionSparkApplicationStageAttempts(String name, String parent, long stageId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationStageAttemptsPagedCallable()
 *           <li><p> searchSessionSparkApplicationStageAttemptsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSessionSparkApplicationStageAttempt</td>
 *      <td><p> Obtain data corresponding to a spark stage attempt for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationStageAttempt(AccessSessionSparkApplicationStageAttemptRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationStageAttempt(SparkApplicationName name, SessionName parent, long stageId, int stageAttemptId)
 *           <li><p> accessSessionSparkApplicationStageAttempt(SparkApplicationName name, String parent, long stageId, int stageAttemptId)
 *           <li><p> accessSessionSparkApplicationStageAttempt(String name, SessionName parent, long stageId, int stageAttemptId)
 *           <li><p> accessSessionSparkApplicationStageAttempt(String name, String parent, long stageId, int stageAttemptId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationStageAttemptCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSessionSparkApplicationStageAttemptTasks</td>
 *      <td><p> Obtain data corresponding to tasks for a spark stage attempt for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationStageAttemptTasks(SearchSessionSparkApplicationStageAttemptTasksRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationStageAttemptTasks(SparkApplicationName name, SessionName parent, long stageId, int stageAttemptId)
 *           <li><p> searchSessionSparkApplicationStageAttemptTasks(SparkApplicationName name, String parent, long stageId, int stageAttemptId)
 *           <li><p> searchSessionSparkApplicationStageAttemptTasks(String name, SessionName parent, long stageId, int stageAttemptId)
 *           <li><p> searchSessionSparkApplicationStageAttemptTasks(String name, String parent, long stageId, int stageAttemptId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationStageAttemptTasksPagedCallable()
 *           <li><p> searchSessionSparkApplicationStageAttemptTasksCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSessionSparkApplicationExecutors</td>
 *      <td><p> Obtain data corresponding to executors for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationExecutors(SearchSessionSparkApplicationExecutorsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationExecutors(SparkApplicationName name, SessionName parent)
 *           <li><p> searchSessionSparkApplicationExecutors(SparkApplicationName name, String parent)
 *           <li><p> searchSessionSparkApplicationExecutors(String name, SessionName parent)
 *           <li><p> searchSessionSparkApplicationExecutors(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationExecutorsPagedCallable()
 *           <li><p> searchSessionSparkApplicationExecutorsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSessionSparkApplicationExecutorStageSummary</td>
 *      <td><p> Obtain executor summary with respect to a spark stage attempt.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationExecutorStageSummary(SearchSessionSparkApplicationExecutorStageSummaryRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationExecutorStageSummary(SparkApplicationName name, SessionName parent, long stageId, int stageAttemptId)
 *           <li><p> searchSessionSparkApplicationExecutorStageSummary(SparkApplicationName name, String parent, long stageId, int stageAttemptId)
 *           <li><p> searchSessionSparkApplicationExecutorStageSummary(String name, SessionName parent, long stageId, int stageAttemptId)
 *           <li><p> searchSessionSparkApplicationExecutorStageSummary(String name, String parent, long stageId, int stageAttemptId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationExecutorStageSummaryPagedCallable()
 *           <li><p> searchSessionSparkApplicationExecutorStageSummaryCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSessionSparkApplicationSqlQueries</td>
 *      <td><p> Obtain data corresponding to SQL Queries for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationSqlQueries(SearchSessionSparkApplicationSqlQueriesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationSqlQueries(SparkApplicationName name, SessionName parent)
 *           <li><p> searchSessionSparkApplicationSqlQueries(SparkApplicationName name, String parent)
 *           <li><p> searchSessionSparkApplicationSqlQueries(String name, SessionName parent)
 *           <li><p> searchSessionSparkApplicationSqlQueries(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationSqlQueriesPagedCallable()
 *           <li><p> searchSessionSparkApplicationSqlQueriesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSessionSparkApplicationSqlQuery</td>
 *      <td><p> Obtain data corresponding to a particular SQL Query for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationSqlQuery(AccessSessionSparkApplicationSqlQueryRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationSqlQuery(SparkApplicationName name, SessionName parent, long executionId)
 *           <li><p> accessSessionSparkApplicationSqlQuery(SparkApplicationName name, String parent, long executionId)
 *           <li><p> accessSessionSparkApplicationSqlQuery(String name, SessionName parent, long executionId)
 *           <li><p> accessSessionSparkApplicationSqlQuery(String name, String parent, long executionId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationSqlQueryCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSessionSparkApplicationSqlSparkPlanGraph</td>
 *      <td><p> Obtain Spark Plan Graph for a Spark Application SQL execution. Limits the number of clusters returned as part of the graph to 10000.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationSqlSparkPlanGraph(AccessSessionSparkApplicationSqlSparkPlanGraphRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationSqlSparkPlanGraph(SparkApplicationName name, SessionName parent, long executionId)
 *           <li><p> accessSessionSparkApplicationSqlSparkPlanGraph(SparkApplicationName name, String parent, long executionId)
 *           <li><p> accessSessionSparkApplicationSqlSparkPlanGraph(String name, SessionName parent, long executionId)
 *           <li><p> accessSessionSparkApplicationSqlSparkPlanGraph(String name, String parent, long executionId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationSqlSparkPlanGraphCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSessionSparkApplicationStageRddOperationGraph</td>
 *      <td><p> Obtain RDD operation graph for a Spark Application Stage. Limits the number of clusters returned as part of the graph to 10000.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationStageRddOperationGraph(AccessSessionSparkApplicationStageRddOperationGraphRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationStageRddOperationGraph(SparkApplicationName name, SessionName parent, long stageId)
 *           <li><p> accessSessionSparkApplicationStageRddOperationGraph(SparkApplicationName name, String parent, long stageId)
 *           <li><p> accessSessionSparkApplicationStageRddOperationGraph(String name, SessionName parent, long stageId)
 *           <li><p> accessSessionSparkApplicationStageRddOperationGraph(String name, String parent, long stageId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationStageRddOperationGraphCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSessionSparkApplicationEnvironmentInfo</td>
 *      <td><p> Obtain environment details for a Spark Application</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationEnvironmentInfo(AccessSessionSparkApplicationEnvironmentInfoRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationEnvironmentInfo(SparkApplicationName name, SessionName parent)
 *           <li><p> accessSessionSparkApplicationEnvironmentInfo(SparkApplicationName name, String parent)
 *           <li><p> accessSessionSparkApplicationEnvironmentInfo(String name, SessionName parent)
 *           <li><p> accessSessionSparkApplicationEnvironmentInfo(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationEnvironmentInfoCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SummarizeSessionSparkApplicationJobs</td>
 *      <td><p> Obtain summary of Jobs for a Spark Application</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> summarizeSessionSparkApplicationJobs(SummarizeSessionSparkApplicationJobsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> summarizeSessionSparkApplicationJobs(SparkApplicationName name, SessionName parent)
 *           <li><p> summarizeSessionSparkApplicationJobs(SparkApplicationName name, String parent)
 *           <li><p> summarizeSessionSparkApplicationJobs(String name, SessionName parent)
 *           <li><p> summarizeSessionSparkApplicationJobs(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> summarizeSessionSparkApplicationJobsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SummarizeSessionSparkApplicationStages</td>
 *      <td><p> Obtain summary of Stages for a Spark Application</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> summarizeSessionSparkApplicationStages(SummarizeSessionSparkApplicationStagesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> summarizeSessionSparkApplicationStages(SparkApplicationName name, SessionName parent)
 *           <li><p> summarizeSessionSparkApplicationStages(SparkApplicationName name, String parent)
 *           <li><p> summarizeSessionSparkApplicationStages(String name, SessionName parent)
 *           <li><p> summarizeSessionSparkApplicationStages(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> summarizeSessionSparkApplicationStagesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SummarizeSessionSparkApplicationStageAttemptTasks</td>
 *      <td><p> Obtain summary of Tasks for a Spark Application Stage Attempt</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> summarizeSessionSparkApplicationStageAttemptTasks(SummarizeSessionSparkApplicationStageAttemptTasksRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> summarizeSessionSparkApplicationStageAttemptTasks(SparkApplicationName name, SessionName parent, long stageId, int stageAttemptId)
 *           <li><p> summarizeSessionSparkApplicationStageAttemptTasks(SparkApplicationName name, String parent, long stageId, int stageAttemptId)
 *           <li><p> summarizeSessionSparkApplicationStageAttemptTasks(String name, SessionName parent, long stageId, int stageAttemptId)
 *           <li><p> summarizeSessionSparkApplicationStageAttemptTasks(String name, String parent, long stageId, int stageAttemptId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> summarizeSessionSparkApplicationStageAttemptTasksCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SummarizeSessionSparkApplicationExecutors</td>
 *      <td><p> Obtain summary of Executor Summary for a Spark Application</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> summarizeSessionSparkApplicationExecutors(SummarizeSessionSparkApplicationExecutorsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> summarizeSessionSparkApplicationExecutors(SparkApplicationName name, SessionName parent)
 *           <li><p> summarizeSessionSparkApplicationExecutors(SparkApplicationName name, String parent)
 *           <li><p> summarizeSessionSparkApplicationExecutors(String name, SessionName parent)
 *           <li><p> summarizeSessionSparkApplicationExecutors(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> summarizeSessionSparkApplicationExecutorsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSessionSparkApplicationNativeSqlQueries</td>
 *      <td><p> Obtain data corresponding to Native SQL Queries for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationNativeSqlQueries(SearchSessionSparkApplicationNativeSqlQueriesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationNativeSqlQueries(SparkApplicationName name, SessionName parent)
 *           <li><p> searchSessionSparkApplicationNativeSqlQueries(SparkApplicationName name, String parent)
 *           <li><p> searchSessionSparkApplicationNativeSqlQueries(String name, SessionName parent)
 *           <li><p> searchSessionSparkApplicationNativeSqlQueries(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSessionSparkApplicationNativeSqlQueriesPagedCallable()
 *           <li><p> searchSessionSparkApplicationNativeSqlQueriesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSessionSparkApplicationNativeSqlQuery</td>
 *      <td><p> Obtain data corresponding to a particular Native SQL Query for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationNativeSqlQuery(AccessSessionSparkApplicationNativeSqlQueryRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationNativeSqlQuery(SparkApplicationName name, SessionName parent, long executionId)
 *           <li><p> accessSessionSparkApplicationNativeSqlQuery(SparkApplicationName name, String parent, long executionId)
 *           <li><p> accessSessionSparkApplicationNativeSqlQuery(String name, SessionName parent, long executionId)
 *           <li><p> accessSessionSparkApplicationNativeSqlQuery(String name, String parent, long executionId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationNativeSqlQueryCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSessionSparkApplicationNativeBuildInfo</td>
 *      <td><p> Obtain data corresponding to Native Build Information for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationNativeBuildInfo(AccessSessionSparkApplicationNativeBuildInfoRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationNativeBuildInfo(SparkApplicationName name, SessionName parent)
 *           <li><p> accessSessionSparkApplicationNativeBuildInfo(SparkApplicationName name, String parent)
 *           <li><p> accessSessionSparkApplicationNativeBuildInfo(String name, SessionName parent)
 *           <li><p> accessSessionSparkApplicationNativeBuildInfo(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSessionSparkApplicationNativeBuildInfoCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SetIamPolicy</td>
 *      <td><p> Sets the access control policy on the specified resource. Replacesany existing policy.
 * <p> Can return `NOT_FOUND`, `INVALID_ARGUMENT`, and `PERMISSION_DENIED`errors.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> setIamPolicy(SetIamPolicyRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> setIamPolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetIamPolicy</td>
 *      <td><p> Gets the access control policy for a resource. Returns an empty policyif the resource exists and does not have a policy set.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getIamPolicy(GetIamPolicyRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getIamPolicyCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> TestIamPermissions</td>
 *      <td><p> Returns permissions that a caller has on the specified resource. If theresource does not exist, this will return an empty set ofpermissions, not a `NOT_FOUND` error.
 * <p> Note: This operation is designed to be used for buildingpermission-aware UIs and command-line tools, not for authorizationchecking. This operation may "fail open" without warning.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> testIamPermissions(TestIamPermissionsRequest request)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> testIamPermissionsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *  </table>
 *
 * <p>See the individual methods for example code.
 *
 * <p>Many parameters require resource names to be formatted in a particular way. To assist with
 * these names, generated resource name classes (ending in {@code Name}) provide static {@code of},
 * {@code format}, {@code parse}, and {@code isParsableFrom} methods to construct, validate, and
 * extract individual identifiers from resource names.
 *
 * <p>This class can be customized by passing in a custom instance of SessionControllerSettings to
 * create(). For example:
 *
 * <p>To customize credentials:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * GoogleCredentials myCredentials = GoogleCredentials.getApplicationDefault();
 * SessionControllerSettings sessionControllerSettings =
 *     SessionControllerSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * SessionControllerClient sessionControllerClient =
 *     SessionControllerClient.create(sessionControllerSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * sessionControllerClient.close();
 * }</pre>
 *
 * <p>To customize the endpoint:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * String myEndpoint = "my-endpoint:443";
 * SessionControllerSettings sessionControllerSettings =
 *     SessionControllerSettings.newBuilder().setEndpoint(myEndpoint).build();
 * SessionControllerClient sessionControllerClient =
 *     SessionControllerClient.create(sessionControllerSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * sessionControllerClient.close();
 * }</pre>
 *
 * <p>To use REST (HTTP1.1/JSON) transport (instead of gRPC) for sending and receiving requests over
 * the wire:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * SessionControllerSettings sessionControllerSettings =
 *     SessionControllerSettings.newHttpJsonBuilder().build();
 * SessionControllerClient sessionControllerClient =
 *     SessionControllerClient.create(sessionControllerSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * sessionControllerClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class SessionControllerClient implements BackgroundResource {
  private final @Nullable SessionControllerSettings settings;
  private final SessionControllerStub stub;
  private final OperationsClient httpJsonOperationsClient;
  private final com.google.longrunning.OperationsClient operationsClient;

  /** Constructs an instance of SessionControllerClient with default settings. */
  public static final SessionControllerClient create() throws IOException {
    return create(SessionControllerSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of SessionControllerClient, using the given settings. The channels are
   * created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final SessionControllerClient create(SessionControllerSettings settings)
      throws IOException {
    return new SessionControllerClient(settings);
  }

  /**
   * Constructs an instance of SessionControllerClient, using the given stub for making calls. This
   * is for advanced usage - prefer using create(SessionControllerSettings).
   */
  public static final SessionControllerClient create(SessionControllerStub stub) {
    return new SessionControllerClient(stub);
  }

  /**
   * Constructs an instance of SessionControllerClient, using the given settings. This is protected
   * so that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected SessionControllerClient(SessionControllerSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((SessionControllerStubSettings) settings.getStubSettings()).createStub();
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  protected SessionControllerClient(SessionControllerStub stub) {
    this.settings = null;
    this.stub = stub;
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  public final @Nullable SessionControllerSettings getSettings() {
    return settings;
  }

  public SessionControllerStub getStub() {
    return stub;
  }

  /**
   * Returns the OperationsClient that can be used to query the status of a long-running operation
   * returned by another API method call.
   */
  public final com.google.longrunning.OperationsClient getOperationsClient() {
    return operationsClient;
  }

  /**
   * Returns the OperationsClient that can be used to query the status of a long-running operation
   * returned by another API method call.
   */
  @BetaApi
  public final OperationsClient getHttpJsonOperationsClient() {
    return httpJsonOperationsClient;
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Create an interactive session asynchronously.
   *
   * <p>Starts this long-running operation asynchronously and returns an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>
   * that polls for completion while this client remains open. Operation failures surface through
   * {@code get()} as an {@code ExecutionException} (typically wrapping an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ApiException">ApiException</a>),
   * and <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling
   * timeouts</a> throw {@code CancellationException}. Calling {@code get(timeout, unit)} stops only
   * local waiting, and {@code cancel(boolean)} stops only local polling without cancelling the
   * server-side operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   Session session = Session.newBuilder().build();
   *   String sessionId = "sessionId607796817";
   *   Session response =
   *       sessionControllerClient.createSessionAsync(parent, session, sessionId).get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this session will be created.
   * @param session Required. The interactive session to create.
   * @param sessionId Required. The ID to use for the session, which becomes the final component of
   *     the session's resource name.
   *     <p>This value must be 4-63 characters. Valid characters are /[a-z][0-9]-/.
   */
  public final OperationFuture<Session, SessionOperationMetadata> createSessionAsync(
      @Nullable LocationName parent, Session session, String sessionId) {
    CreateSessionRequest request =
        CreateSessionRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setSession(session)
            .setSessionId(sessionId)
            .build();
    return createSessionAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Create an interactive session asynchronously.
   *
   * <p>Starts this long-running operation asynchronously and returns an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>
   * that polls for completion while this client remains open. Operation failures surface through
   * {@code get()} as an {@code ExecutionException} (typically wrapping an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ApiException">ApiException</a>),
   * and <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling
   * timeouts</a> throw {@code CancellationException}. Calling {@code get(timeout, unit)} stops only
   * local waiting, and {@code cancel(boolean)} stops only local polling without cancelling the
   * server-side operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   Session session = Session.newBuilder().build();
   *   String sessionId = "sessionId607796817";
   *   Session response =
   *       sessionControllerClient.createSessionAsync(parent, session, sessionId).get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this session will be created.
   * @param session Required. The interactive session to create.
   * @param sessionId Required. The ID to use for the session, which becomes the final component of
   *     the session's resource name.
   *     <p>This value must be 4-63 characters. Valid characters are /[a-z][0-9]-/.
   */
  public final OperationFuture<Session, SessionOperationMetadata> createSessionAsync(
      String parent, Session session, String sessionId) {
    CreateSessionRequest request =
        CreateSessionRequest.newBuilder()
            .setParent(parent)
            .setSession(session)
            .setSessionId(sessionId)
            .build();
    return createSessionAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Create an interactive session asynchronously.
   *
   * <p>Starts this long-running operation asynchronously and returns an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>
   * that polls for completion while this client remains open. Operation failures surface through
   * {@code get()} as an {@code ExecutionException} (typically wrapping an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ApiException">ApiException</a>),
   * and <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling
   * timeouts</a> throw {@code CancellationException}. Calling {@code get(timeout, unit)} stops only
   * local waiting, and {@code cancel(boolean)} stops only local polling without cancelling the
   * server-side operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   CreateSessionRequest request =
   *       CreateSessionRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setSession(Session.newBuilder().build())
   *           .setSessionId("sessionId607796817")
   *           .setRequestId("requestId693933066")
   *           .build();
   *   Session response = sessionControllerClient.createSessionAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Session, SessionOperationMetadata> createSessionAsync(
      CreateSessionRequest request) {
    return createSessionOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createSessionAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * SessionControllerSettings}, and keep this client open until the operation completes.
   *
   * <p>Create an interactive session asynchronously.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   CreateSessionRequest request =
   *       CreateSessionRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setSession(Session.newBuilder().build())
   *           .setSessionId("sessionId607796817")
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<Session, SessionOperationMetadata> future =
   *       sessionControllerClient.createSessionOperationCallable().futureCall(request);
   *   // Do something.
   *   Session response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<CreateSessionRequest, Session, SessionOperationMetadata>
      createSessionOperationCallable() {
    return stub.createSessionOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createSessionAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * SessionControllerSettings}.
   *
   * <p>Create an interactive session asynchronously.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   CreateSessionRequest request =
   *       CreateSessionRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setSession(Session.newBuilder().build())
   *           .setSessionId("sessionId607796817")
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       sessionControllerClient.createSessionCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateSessionRequest, Operation> createSessionCallable() {
    return stub.createSessionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the resource representation for an interactive session.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SessionName name = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   Session response = sessionControllerClient.getSession(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the session to retrieve.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Session getSession(@Nullable SessionName name) {
    GetSessionRequest request =
        GetSessionRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getSession(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the resource representation for an interactive session.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   Session response = sessionControllerClient.getSession(name);
   * }
   * }</pre>
   *
   * @param name Required. The name of the session to retrieve.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Session getSession(String name) {
    GetSessionRequest request = GetSessionRequest.newBuilder().setName(name).build();
    return getSession(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the resource representation for an interactive session.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   GetSessionRequest request =
   *       GetSessionRequest.newBuilder()
   *           .setName(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .build();
   *   Session response = sessionControllerClient.getSession(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Session getSession(GetSessionRequest request) {
    return getSessionCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getSession(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link SessionControllerSettings}.
   *
   * <p>Gets the resource representation for an interactive session.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   GetSessionRequest request =
   *       GetSessionRequest.newBuilder()
   *           .setName(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .build();
   *   ApiFuture<Session> future = sessionControllerClient.getSessionCallable().futureCall(request);
   *   // Do something.
   *   Session response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetSessionRequest, Session> getSessionCallable() {
    return stub.getSessionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists interactive sessions.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (Session element : sessionControllerClient.listSessions(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of sessions.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSessionsPagedResponse listSessions(@Nullable LocationName parent) {
    ListSessionsRequest request =
        ListSessionsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listSessions(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists interactive sessions.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (Session element : sessionControllerClient.listSessions(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of sessions.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSessionsPagedResponse listSessions(String parent) {
    ListSessionsRequest request = ListSessionsRequest.newBuilder().setParent(parent).build();
    return listSessions(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists interactive sessions.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   ListSessionsRequest request =
   *       ListSessionsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   for (Session element : sessionControllerClient.listSessions(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListSessionsPagedResponse listSessions(ListSessionsRequest request) {
    return listSessionsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists interactive sessions.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   ListSessionsRequest request =
   *       ListSessionsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   ApiFuture<Session> future =
   *       sessionControllerClient.listSessionsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Session element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListSessionsRequest, ListSessionsPagedResponse>
      listSessionsPagedCallable() {
    return stub.listSessionsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listSessions(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Lists interactive sessions.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   ListSessionsRequest request =
   *       ListSessionsRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .build();
   *   while (true) {
   *     ListSessionsResponse response =
   *         sessionControllerClient.listSessionsCallable().call(request);
   *     for (Session element : response.getSessionsList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListSessionsRequest, ListSessionsResponse> listSessionsCallable() {
    return stub.listSessionsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Terminates the interactive session.
   *
   * <p>Starts this long-running operation asynchronously and returns an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>
   * that polls for completion while this client remains open. Operation failures surface through
   * {@code get()} as an {@code ExecutionException} (typically wrapping an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ApiException">ApiException</a>),
   * and <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling
   * timeouts</a> throw {@code CancellationException}. Calling {@code get(timeout, unit)} stops only
   * local waiting, and {@code cancel(boolean)} stops only local polling without cancelling the
   * server-side operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SessionName name = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   Session response = sessionControllerClient.terminateSessionAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the session resource to terminate.
   */
  public final OperationFuture<Session, SessionOperationMetadata> terminateSessionAsync(
      @Nullable SessionName name) {
    TerminateSessionRequest request =
        TerminateSessionRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return terminateSessionAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Terminates the interactive session.
   *
   * <p>Starts this long-running operation asynchronously and returns an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>
   * that polls for completion while this client remains open. Operation failures surface through
   * {@code get()} as an {@code ExecutionException} (typically wrapping an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ApiException">ApiException</a>),
   * and <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling
   * timeouts</a> throw {@code CancellationException}. Calling {@code get(timeout, unit)} stops only
   * local waiting, and {@code cancel(boolean)} stops only local polling without cancelling the
   * server-side operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   Session response = sessionControllerClient.terminateSessionAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the session resource to terminate.
   */
  public final OperationFuture<Session, SessionOperationMetadata> terminateSessionAsync(
      String name) {
    TerminateSessionRequest request = TerminateSessionRequest.newBuilder().setName(name).build();
    return terminateSessionAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Terminates the interactive session.
   *
   * <p>Starts this long-running operation asynchronously and returns an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>
   * that polls for completion while this client remains open. Operation failures surface through
   * {@code get()} as an {@code ExecutionException} (typically wrapping an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ApiException">ApiException</a>),
   * and <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling
   * timeouts</a> throw {@code CancellationException}. Calling {@code get(timeout, unit)} stops only
   * local waiting, and {@code cancel(boolean)} stops only local polling without cancelling the
   * server-side operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   TerminateSessionRequest request =
   *       TerminateSessionRequest.newBuilder()
   *           .setName(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   Session response = sessionControllerClient.terminateSessionAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Session, SessionOperationMetadata> terminateSessionAsync(
      TerminateSessionRequest request) {
    return terminateSessionOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code terminateSessionAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * SessionControllerSettings}, and keep this client open until the operation completes.
   *
   * <p>Terminates the interactive session.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   TerminateSessionRequest request =
   *       TerminateSessionRequest.newBuilder()
   *           .setName(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<Session, SessionOperationMetadata> future =
   *       sessionControllerClient.terminateSessionOperationCallable().futureCall(request);
   *   // Do something.
   *   Session response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<TerminateSessionRequest, Session, SessionOperationMetadata>
      terminateSessionOperationCallable() {
    return stub.terminateSessionOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code terminateSessionAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * SessionControllerSettings}.
   *
   * <p>Terminates the interactive session.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   TerminateSessionRequest request =
   *       TerminateSessionRequest.newBuilder()
   *           .setName(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       sessionControllerClient.terminateSessionCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<TerminateSessionRequest, Operation> terminateSessionCallable() {
    return stub.terminateSessionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes the interactive session resource. If the session is not in terminal state, it is
   * terminated, and then deleted.
   *
   * <p>Starts this long-running operation asynchronously and returns an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>
   * that polls for completion while this client remains open. Operation failures surface through
   * {@code get()} as an {@code ExecutionException} (typically wrapping an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ApiException">ApiException</a>),
   * and <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling
   * timeouts</a> throw {@code CancellationException}. Calling {@code get(timeout, unit)} stops only
   * local waiting, and {@code cancel(boolean)} stops only local polling without cancelling the
   * server-side operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SessionName name = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   Session response = sessionControllerClient.deleteSessionAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the session resource to delete.
   */
  public final OperationFuture<Session, SessionOperationMetadata> deleteSessionAsync(
      @Nullable SessionName name) {
    DeleteSessionRequest request =
        DeleteSessionRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return deleteSessionAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes the interactive session resource. If the session is not in terminal state, it is
   * terminated, and then deleted.
   *
   * <p>Starts this long-running operation asynchronously and returns an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>
   * that polls for completion while this client remains open. Operation failures surface through
   * {@code get()} as an {@code ExecutionException} (typically wrapping an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ApiException">ApiException</a>),
   * and <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling
   * timeouts</a> throw {@code CancellationException}. Calling {@code get(timeout, unit)} stops only
   * local waiting, and {@code cancel(boolean)} stops only local polling without cancelling the
   * server-side operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   Session response = sessionControllerClient.deleteSessionAsync(name).get();
   * }
   * }</pre>
   *
   * @param name Required. The name of the session resource to delete.
   */
  public final OperationFuture<Session, SessionOperationMetadata> deleteSessionAsync(String name) {
    DeleteSessionRequest request = DeleteSessionRequest.newBuilder().setName(name).build();
    return deleteSessionAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes the interactive session resource. If the session is not in terminal state, it is
   * terminated, and then deleted.
   *
   * <p>Starts this long-running operation asynchronously and returns an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>
   * that polls for completion while this client remains open. Operation failures surface through
   * {@code get()} as an {@code ExecutionException} (typically wrapping an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.ApiException">ApiException</a>),
   * and <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling
   * timeouts</a> throw {@code CancellationException}. Calling {@code get(timeout, unit)} stops only
   * local waiting, and {@code cancel(boolean)} stops only local polling without cancelling the
   * server-side operation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   DeleteSessionRequest request =
   *       DeleteSessionRequest.newBuilder()
   *           .setName(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   Session response = sessionControllerClient.deleteSessionAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Session, SessionOperationMetadata> deleteSessionAsync(
      DeleteSessionRequest request) {
    return deleteSessionOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code deleteSessionAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * SessionControllerSettings}, and keep this client open until the operation completes.
   *
   * <p>Deletes the interactive session resource. If the session is not in terminal state, it is
   * terminated, and then deleted.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   DeleteSessionRequest request =
   *       DeleteSessionRequest.newBuilder()
   *           .setName(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<Session, SessionOperationMetadata> future =
   *       sessionControllerClient.deleteSessionOperationCallable().futureCall(request);
   *   // Do something.
   *   Session response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<DeleteSessionRequest, Session, SessionOperationMetadata>
      deleteSessionOperationCallable() {
    return stub.deleteSessionOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code deleteSessionAsync(...)} on this client and
   * configure <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a>
   * or <a href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * SessionControllerSettings}.
   *
   * <p>Deletes the interactive session resource. If the session is not in terminal state, it is
   * terminated, and then deleted.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   DeleteSessionRequest request =
   *       DeleteSessionRequest.newBuilder()
   *           .setName(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future =
   *       sessionControllerClient.deleteSessionCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteSessionRequest, Operation> deleteSessionCallable() {
    return stub.deleteSessionCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain high level information and list of Spark Applications corresponding to a session
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   for (SparkApplication element :
   *       sessionControllerClient.searchSessionSparkApplications(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The fully qualified name of the session to retrieve in the format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID"
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationsPagedResponse searchSessionSparkApplications(
      @Nullable SessionName parent) {
    SearchSessionSparkApplicationsRequest request =
        SearchSessionSparkApplicationsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSessionSparkApplications(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain high level information and list of Spark Applications corresponding to a session
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   for (SparkApplication element :
   *       sessionControllerClient.searchSessionSparkApplications(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The fully qualified name of the session to retrieve in the format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID"
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationsPagedResponse searchSessionSparkApplications(
      String parent) {
    SearchSessionSparkApplicationsRequest request =
        SearchSessionSparkApplicationsRequest.newBuilder().setParent(parent).build();
    return searchSessionSparkApplications(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain high level information and list of Spark Applications corresponding to a session
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationsRequest request =
   *       SearchSessionSparkApplicationsRequest.newBuilder()
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (SparkApplication element :
   *       sessionControllerClient.searchSessionSparkApplications(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationsPagedResponse searchSessionSparkApplications(
      SearchSessionSparkApplicationsRequest request) {
    return searchSessionSparkApplicationsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain high level information and list of Spark Applications corresponding to a session
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationsRequest request =
   *       SearchSessionSparkApplicationsRequest.newBuilder()
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<SparkApplication> future =
   *       sessionControllerClient.searchSessionSparkApplicationsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (SparkApplication element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationsRequest, SearchSessionSparkApplicationsPagedResponse>
      searchSessionSparkApplicationsPagedCallable() {
    return stub.searchSessionSparkApplicationsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSessionSparkApplications(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain high level information and list of Spark Applications corresponding to a session
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationsRequest request =
   *       SearchSessionSparkApplicationsRequest.newBuilder()
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     SearchSessionSparkApplicationsResponse response =
   *         sessionControllerClient.searchSessionSparkApplicationsCallable().call(request);
   *     for (SparkApplication element : response.getSparkApplicationsList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationsRequest, SearchSessionSparkApplicationsResponse>
      searchSessionSparkApplicationsCallable() {
    return stub.searchSessionSparkApplicationsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain high level information corresponding to a single Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   AccessSessionSparkApplicationResponse response =
   *       sessionControllerClient.accessSessionSparkApplication(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationResponse accessSessionSparkApplication(
      @Nullable SparkApplicationName name, @Nullable SessionName parent) {
    AccessSessionSparkApplicationRequest request =
        AccessSessionSparkApplicationRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return accessSessionSparkApplication(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain high level information corresponding to a single Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   AccessSessionSparkApplicationResponse response =
   *       sessionControllerClient.accessSessionSparkApplication(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationResponse accessSessionSparkApplication(
      @Nullable SparkApplicationName name, String parent) {
    AccessSessionSparkApplicationRequest request =
        AccessSessionSparkApplicationRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return accessSessionSparkApplication(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain high level information corresponding to a single Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   AccessSessionSparkApplicationResponse response =
   *       sessionControllerClient.accessSessionSparkApplication(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationResponse accessSessionSparkApplication(
      String name, @Nullable SessionName parent) {
    AccessSessionSparkApplicationRequest request =
        AccessSessionSparkApplicationRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return accessSessionSparkApplication(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain high level information corresponding to a single Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   AccessSessionSparkApplicationResponse response =
   *       sessionControllerClient.accessSessionSparkApplication(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationResponse accessSessionSparkApplication(
      String name, String parent) {
    AccessSessionSparkApplicationRequest request =
        AccessSessionSparkApplicationRequest.newBuilder().setName(name).setParent(parent).build();
    return accessSessionSparkApplication(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain high level information corresponding to a single Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationRequest request =
   *       AccessSessionSparkApplicationRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .build();
   *   AccessSessionSparkApplicationResponse response =
   *       sessionControllerClient.accessSessionSparkApplication(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationResponse accessSessionSparkApplication(
      AccessSessionSparkApplicationRequest request) {
    return accessSessionSparkApplicationCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * accessSessionSparkApplication(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain high level information corresponding to a single Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationRequest request =
   *       AccessSessionSparkApplicationRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .build();
   *   ApiFuture<AccessSessionSparkApplicationResponse> future =
   *       sessionControllerClient.accessSessionSparkApplicationCallable().futureCall(request);
   *   // Do something.
   *   AccessSessionSparkApplicationResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AccessSessionSparkApplicationRequest, AccessSessionSparkApplicationResponse>
      accessSessionSparkApplicationCallable() {
    return stub.accessSessionSparkApplicationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain list of spark jobs corresponding to a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   for (JobData element :
   *       sessionControllerClient.searchSessionSparkApplicationJobs(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationJobsPagedResponse searchSessionSparkApplicationJobs(
      @Nullable SparkApplicationName name, @Nullable SessionName parent) {
    SearchSessionSparkApplicationJobsRequest request =
        SearchSessionSparkApplicationJobsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSessionSparkApplicationJobs(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain list of spark jobs corresponding to a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   for (JobData element :
   *       sessionControllerClient.searchSessionSparkApplicationJobs(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationJobsPagedResponse searchSessionSparkApplicationJobs(
      @Nullable SparkApplicationName name, String parent) {
    SearchSessionSparkApplicationJobsRequest request =
        SearchSessionSparkApplicationJobsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return searchSessionSparkApplicationJobs(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain list of spark jobs corresponding to a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   for (JobData element :
   *       sessionControllerClient.searchSessionSparkApplicationJobs(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationJobsPagedResponse searchSessionSparkApplicationJobs(
      String name, @Nullable SessionName parent) {
    SearchSessionSparkApplicationJobsRequest request =
        SearchSessionSparkApplicationJobsRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSessionSparkApplicationJobs(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain list of spark jobs corresponding to a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   for (JobData element :
   *       sessionControllerClient.searchSessionSparkApplicationJobs(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationJobsPagedResponse searchSessionSparkApplicationJobs(
      String name, String parent) {
    SearchSessionSparkApplicationJobsRequest request =
        SearchSessionSparkApplicationJobsRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .build();
    return searchSessionSparkApplicationJobs(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain list of spark jobs corresponding to a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationJobsRequest request =
   *       SearchSessionSparkApplicationJobsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setJobStatus(JobExecutionStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .addAllJobIds(new ArrayList<Long>())
   *           .build();
   *   for (JobData element :
   *       sessionControllerClient.searchSessionSparkApplicationJobs(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationJobsPagedResponse searchSessionSparkApplicationJobs(
      SearchSessionSparkApplicationJobsRequest request) {
    return searchSessionSparkApplicationJobsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain list of spark jobs corresponding to a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationJobsRequest request =
   *       SearchSessionSparkApplicationJobsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setJobStatus(JobExecutionStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .addAllJobIds(new ArrayList<Long>())
   *           .build();
   *   ApiFuture<JobData> future =
   *       sessionControllerClient
   *           .searchSessionSparkApplicationJobsPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (JobData element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationJobsRequest, SearchSessionSparkApplicationJobsPagedResponse>
      searchSessionSparkApplicationJobsPagedCallable() {
    return stub.searchSessionSparkApplicationJobsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSessionSparkApplicationJobs(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain list of spark jobs corresponding to a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationJobsRequest request =
   *       SearchSessionSparkApplicationJobsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setJobStatus(JobExecutionStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .addAllJobIds(new ArrayList<Long>())
   *           .build();
   *   while (true) {
   *     SearchSessionSparkApplicationJobsResponse response =
   *         sessionControllerClient.searchSessionSparkApplicationJobsCallable().call(request);
   *     for (JobData element : response.getSparkApplicationJobsList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationJobsRequest, SearchSessionSparkApplicationJobsResponse>
      searchSessionSparkApplicationJobsCallable() {
    return stub.searchSessionSparkApplicationJobsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a spark job for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long jobId = -1154752291;
   *   AccessSessionSparkApplicationJobResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationJob(name, parent, jobId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param jobId Required. Job ID to fetch data for.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationJobResponse accessSessionSparkApplicationJob(
      @Nullable SparkApplicationName name, @Nullable SessionName parent, long jobId) {
    AccessSessionSparkApplicationJobRequest request =
        AccessSessionSparkApplicationJobRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setJobId(jobId)
            .build();
    return accessSessionSparkApplicationJob(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a spark job for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long jobId = -1154752291;
   *   AccessSessionSparkApplicationJobResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationJob(name, parent, jobId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param jobId Required. Job ID to fetch data for.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationJobResponse accessSessionSparkApplicationJob(
      @Nullable SparkApplicationName name, String parent, long jobId) {
    AccessSessionSparkApplicationJobRequest request =
        AccessSessionSparkApplicationJobRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setJobId(jobId)
            .build();
    return accessSessionSparkApplicationJob(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a spark job for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long jobId = -1154752291;
   *   AccessSessionSparkApplicationJobResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationJob(name, parent, jobId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param jobId Required. Job ID to fetch data for.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationJobResponse accessSessionSparkApplicationJob(
      String name, @Nullable SessionName parent, long jobId) {
    AccessSessionSparkApplicationJobRequest request =
        AccessSessionSparkApplicationJobRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setJobId(jobId)
            .build();
    return accessSessionSparkApplicationJob(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a spark job for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long jobId = -1154752291;
   *   AccessSessionSparkApplicationJobResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationJob(name, parent, jobId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param jobId Required. Job ID to fetch data for.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationJobResponse accessSessionSparkApplicationJob(
      String name, String parent, long jobId) {
    AccessSessionSparkApplicationJobRequest request =
        AccessSessionSparkApplicationJobRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setJobId(jobId)
            .build();
    return accessSessionSparkApplicationJob(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a spark job for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationJobRequest request =
   *       AccessSessionSparkApplicationJobRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setJobId(-1154752291)
   *           .build();
   *   AccessSessionSparkApplicationJobResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationJob(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationJobResponse accessSessionSparkApplicationJob(
      AccessSessionSparkApplicationJobRequest request) {
    return accessSessionSparkApplicationJobCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * accessSessionSparkApplicationJob(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain data corresponding to a spark job for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationJobRequest request =
   *       AccessSessionSparkApplicationJobRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setJobId(-1154752291)
   *           .build();
   *   ApiFuture<AccessSessionSparkApplicationJobResponse> future =
   *       sessionControllerClient.accessSessionSparkApplicationJobCallable().futureCall(request);
   *   // Do something.
   *   AccessSessionSparkApplicationJobResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AccessSessionSparkApplicationJobRequest, AccessSessionSparkApplicationJobResponse>
      accessSessionSparkApplicationJobCallable() {
    return stub.accessSessionSparkApplicationJobCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to stages for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   for (StageData element :
   *       sessionControllerClient.searchSessionSparkApplicationStages(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationStagesPagedResponse searchSessionSparkApplicationStages(
      @Nullable SparkApplicationName name, @Nullable SessionName parent) {
    SearchSessionSparkApplicationStagesRequest request =
        SearchSessionSparkApplicationStagesRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSessionSparkApplicationStages(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to stages for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   for (StageData element :
   *       sessionControllerClient.searchSessionSparkApplicationStages(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationStagesPagedResponse searchSessionSparkApplicationStages(
      @Nullable SparkApplicationName name, String parent) {
    SearchSessionSparkApplicationStagesRequest request =
        SearchSessionSparkApplicationStagesRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return searchSessionSparkApplicationStages(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to stages for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   for (StageData element :
   *       sessionControllerClient.searchSessionSparkApplicationStages(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationStagesPagedResponse searchSessionSparkApplicationStages(
      String name, @Nullable SessionName parent) {
    SearchSessionSparkApplicationStagesRequest request =
        SearchSessionSparkApplicationStagesRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSessionSparkApplicationStages(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to stages for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   for (StageData element :
   *       sessionControllerClient.searchSessionSparkApplicationStages(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationStagesPagedResponse searchSessionSparkApplicationStages(
      String name, String parent) {
    SearchSessionSparkApplicationStagesRequest request =
        SearchSessionSparkApplicationStagesRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .build();
    return searchSessionSparkApplicationStages(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to stages for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationStagesRequest request =
   *       SearchSessionSparkApplicationStagesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageStatus(StageStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSummaryMetricsMask(FieldMask.newBuilder().build())
   *           .addAllStageIds(new ArrayList<Long>())
   *           .build();
   *   for (StageData element :
   *       sessionControllerClient.searchSessionSparkApplicationStages(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationStagesPagedResponse searchSessionSparkApplicationStages(
      SearchSessionSparkApplicationStagesRequest request) {
    return searchSessionSparkApplicationStagesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to stages for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationStagesRequest request =
   *       SearchSessionSparkApplicationStagesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageStatus(StageStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSummaryMetricsMask(FieldMask.newBuilder().build())
   *           .addAllStageIds(new ArrayList<Long>())
   *           .build();
   *   ApiFuture<StageData> future =
   *       sessionControllerClient
   *           .searchSessionSparkApplicationStagesPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (StageData element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationStagesRequest,
          SearchSessionSparkApplicationStagesPagedResponse>
      searchSessionSparkApplicationStagesPagedCallable() {
    return stub.searchSessionSparkApplicationStagesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSessionSparkApplicationStages(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain data corresponding to stages for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationStagesRequest request =
   *       SearchSessionSparkApplicationStagesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageStatus(StageStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSummaryMetricsMask(FieldMask.newBuilder().build())
   *           .addAllStageIds(new ArrayList<Long>())
   *           .build();
   *   while (true) {
   *     SearchSessionSparkApplicationStagesResponse response =
   *         sessionControllerClient.searchSessionSparkApplicationStagesCallable().call(request);
   *     for (StageData element : response.getSparkApplicationStagesList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationStagesRequest, SearchSessionSparkApplicationStagesResponse>
      searchSessionSparkApplicationStagesCallable() {
    return stub.searchSessionSparkApplicationStagesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a spark stage attempts for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long stageId = 1306191356;
   *   for (StageData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationStageAttempts(name, parent, stageId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID for which attempts are to be fetched
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationStageAttemptsPagedResponse
      searchSessionSparkApplicationStageAttempts(
          @Nullable SparkApplicationName name, @Nullable SessionName parent, long stageId) {
    SearchSessionSparkApplicationStageAttemptsRequest request =
        SearchSessionSparkApplicationStageAttemptsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .build();
    return searchSessionSparkApplicationStageAttempts(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a spark stage attempts for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long stageId = 1306191356;
   *   for (StageData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationStageAttempts(name, parent, stageId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID for which attempts are to be fetched
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationStageAttemptsPagedResponse
      searchSessionSparkApplicationStageAttempts(
          @Nullable SparkApplicationName name, String parent, long stageId) {
    SearchSessionSparkApplicationStageAttemptsRequest request =
        SearchSessionSparkApplicationStageAttemptsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setStageId(stageId)
            .build();
    return searchSessionSparkApplicationStageAttempts(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a spark stage attempts for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long stageId = 1306191356;
   *   for (StageData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationStageAttempts(name, parent, stageId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID for which attempts are to be fetched
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationStageAttemptsPagedResponse
      searchSessionSparkApplicationStageAttempts(
          String name, @Nullable SessionName parent, long stageId) {
    SearchSessionSparkApplicationStageAttemptsRequest request =
        SearchSessionSparkApplicationStageAttemptsRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .build();
    return searchSessionSparkApplicationStageAttempts(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a spark stage attempts for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long stageId = 1306191356;
   *   for (StageData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationStageAttempts(name, parent, stageId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID for which attempts are to be fetched
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationStageAttemptsPagedResponse
      searchSessionSparkApplicationStageAttempts(String name, String parent, long stageId) {
    SearchSessionSparkApplicationStageAttemptsRequest request =
        SearchSessionSparkApplicationStageAttemptsRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setStageId(stageId)
            .build();
    return searchSessionSparkApplicationStageAttempts(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a spark stage attempts for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationStageAttemptsRequest request =
   *       SearchSessionSparkApplicationStageAttemptsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageId(1306191356)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSummaryMetricsMask(FieldMask.newBuilder().build())
   *           .build();
   *   for (StageData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationStageAttempts(request)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationStageAttemptsPagedResponse
      searchSessionSparkApplicationStageAttempts(
          SearchSessionSparkApplicationStageAttemptsRequest request) {
    return searchSessionSparkApplicationStageAttemptsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a spark stage attempts for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationStageAttemptsRequest request =
   *       SearchSessionSparkApplicationStageAttemptsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageId(1306191356)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSummaryMetricsMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<StageData> future =
   *       sessionControllerClient
   *           .searchSessionSparkApplicationStageAttemptsPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (StageData element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationStageAttemptsRequest,
          SearchSessionSparkApplicationStageAttemptsPagedResponse>
      searchSessionSparkApplicationStageAttemptsPagedCallable() {
    return stub.searchSessionSparkApplicationStageAttemptsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSessionSparkApplicationStageAttempts(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain data corresponding to a spark stage attempts for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationStageAttemptsRequest request =
   *       SearchSessionSparkApplicationStageAttemptsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageId(1306191356)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSummaryMetricsMask(FieldMask.newBuilder().build())
   *           .build();
   *   while (true) {
   *     SearchSessionSparkApplicationStageAttemptsResponse response =
   *         sessionControllerClient
   *             .searchSessionSparkApplicationStageAttemptsCallable()
   *             .call(request);
   *     for (StageData element : response.getSparkApplicationStageAttemptsList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationStageAttemptsRequest,
          SearchSessionSparkApplicationStageAttemptsResponse>
      searchSessionSparkApplicationStageAttemptsCallable() {
    return stub.searchSessionSparkApplicationStageAttemptsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a spark stage attempt for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   AccessSessionSparkApplicationStageAttemptResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationStageAttempt(
   *           name, parent, stageId, stageAttemptId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationStageAttemptResponse
      accessSessionSparkApplicationStageAttempt(
          @Nullable SparkApplicationName name,
          @Nullable SessionName parent,
          long stageId,
          int stageAttemptId) {
    AccessSessionSparkApplicationStageAttemptRequest request =
        AccessSessionSparkApplicationStageAttemptRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return accessSessionSparkApplicationStageAttempt(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a spark stage attempt for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   AccessSessionSparkApplicationStageAttemptResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationStageAttempt(
   *           name, parent, stageId, stageAttemptId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationStageAttemptResponse
      accessSessionSparkApplicationStageAttempt(
          @Nullable SparkApplicationName name, String parent, long stageId, int stageAttemptId) {
    AccessSessionSparkApplicationStageAttemptRequest request =
        AccessSessionSparkApplicationStageAttemptRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return accessSessionSparkApplicationStageAttempt(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a spark stage attempt for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   AccessSessionSparkApplicationStageAttemptResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationStageAttempt(
   *           name, parent, stageId, stageAttemptId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationStageAttemptResponse
      accessSessionSparkApplicationStageAttempt(
          String name, @Nullable SessionName parent, long stageId, int stageAttemptId) {
    AccessSessionSparkApplicationStageAttemptRequest request =
        AccessSessionSparkApplicationStageAttemptRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return accessSessionSparkApplicationStageAttempt(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a spark stage attempt for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   AccessSessionSparkApplicationStageAttemptResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationStageAttempt(
   *           name, parent, stageId, stageAttemptId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationStageAttemptResponse
      accessSessionSparkApplicationStageAttempt(
          String name, String parent, long stageId, int stageAttemptId) {
    AccessSessionSparkApplicationStageAttemptRequest request =
        AccessSessionSparkApplicationStageAttemptRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return accessSessionSparkApplicationStageAttempt(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a spark stage attempt for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationStageAttemptRequest request =
   *       AccessSessionSparkApplicationStageAttemptRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .setSummaryMetricsMask(FieldMask.newBuilder().build())
   *           .build();
   *   AccessSessionSparkApplicationStageAttemptResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationStageAttempt(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationStageAttemptResponse
      accessSessionSparkApplicationStageAttempt(
          AccessSessionSparkApplicationStageAttemptRequest request) {
    return accessSessionSparkApplicationStageAttemptCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * accessSessionSparkApplicationStageAttempt(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain data corresponding to a spark stage attempt for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationStageAttemptRequest request =
   *       AccessSessionSparkApplicationStageAttemptRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .setSummaryMetricsMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<AccessSessionSparkApplicationStageAttemptResponse> future =
   *       sessionControllerClient
   *           .accessSessionSparkApplicationStageAttemptCallable()
   *           .futureCall(request);
   *   // Do something.
   *   AccessSessionSparkApplicationStageAttemptResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AccessSessionSparkApplicationStageAttemptRequest,
          AccessSessionSparkApplicationStageAttemptResponse>
      accessSessionSparkApplicationStageAttemptCallable() {
    return stub.accessSessionSparkApplicationStageAttemptCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to tasks for a spark stage attempt for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   for (TaskData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationStageAttemptTasksPagedResponse
      searchSessionSparkApplicationStageAttemptTasks(
          @Nullable SparkApplicationName name,
          @Nullable SessionName parent,
          long stageId,
          int stageAttemptId) {
    SearchSessionSparkApplicationStageAttemptTasksRequest request =
        SearchSessionSparkApplicationStageAttemptTasksRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return searchSessionSparkApplicationStageAttemptTasks(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to tasks for a spark stage attempt for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   for (TaskData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationStageAttemptTasksPagedResponse
      searchSessionSparkApplicationStageAttemptTasks(
          @Nullable SparkApplicationName name, String parent, long stageId, int stageAttemptId) {
    SearchSessionSparkApplicationStageAttemptTasksRequest request =
        SearchSessionSparkApplicationStageAttemptTasksRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return searchSessionSparkApplicationStageAttemptTasks(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to tasks for a spark stage attempt for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   for (TaskData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationStageAttemptTasksPagedResponse
      searchSessionSparkApplicationStageAttemptTasks(
          String name, @Nullable SessionName parent, long stageId, int stageAttemptId) {
    SearchSessionSparkApplicationStageAttemptTasksRequest request =
        SearchSessionSparkApplicationStageAttemptTasksRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return searchSessionSparkApplicationStageAttemptTasks(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to tasks for a spark stage attempt for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   for (TaskData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationStageAttemptTasksPagedResponse
      searchSessionSparkApplicationStageAttemptTasks(
          String name, String parent, long stageId, int stageAttemptId) {
    SearchSessionSparkApplicationStageAttemptTasksRequest request =
        SearchSessionSparkApplicationStageAttemptTasksRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return searchSessionSparkApplicationStageAttemptTasks(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to tasks for a spark stage attempt for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationStageAttemptTasksRequest request =
   *       SearchSessionSparkApplicationStageAttemptTasksRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (TaskData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationStageAttemptTasks(request)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationStageAttemptTasksPagedResponse
      searchSessionSparkApplicationStageAttemptTasks(
          SearchSessionSparkApplicationStageAttemptTasksRequest request) {
    return searchSessionSparkApplicationStageAttemptTasksPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to tasks for a spark stage attempt for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationStageAttemptTasksRequest request =
   *       SearchSessionSparkApplicationStageAttemptTasksRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<TaskData> future =
   *       sessionControllerClient
   *           .searchSessionSparkApplicationStageAttemptTasksPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (TaskData element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationStageAttemptTasksRequest,
          SearchSessionSparkApplicationStageAttemptTasksPagedResponse>
      searchSessionSparkApplicationStageAttemptTasksPagedCallable() {
    return stub.searchSessionSparkApplicationStageAttemptTasksPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSessionSparkApplicationStageAttemptTasks(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain data corresponding to tasks for a spark stage attempt for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationStageAttemptTasksRequest request =
   *       SearchSessionSparkApplicationStageAttemptTasksRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     SearchSessionSparkApplicationStageAttemptTasksResponse response =
   *         sessionControllerClient
   *             .searchSessionSparkApplicationStageAttemptTasksCallable()
   *             .call(request);
   *     for (TaskData element : response.getSparkApplicationStageAttemptTasksList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationStageAttemptTasksRequest,
          SearchSessionSparkApplicationStageAttemptTasksResponse>
      searchSessionSparkApplicationStageAttemptTasksCallable() {
    return stub.searchSessionSparkApplicationStageAttemptTasksCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to executors for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   for (ExecutorSummary element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationExecutors(name, parent)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationExecutorsPagedResponse
      searchSessionSparkApplicationExecutors(
          @Nullable SparkApplicationName name, @Nullable SessionName parent) {
    SearchSessionSparkApplicationExecutorsRequest request =
        SearchSessionSparkApplicationExecutorsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSessionSparkApplicationExecutors(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to executors for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   for (ExecutorSummary element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationExecutors(name, parent)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationExecutorsPagedResponse
      searchSessionSparkApplicationExecutors(@Nullable SparkApplicationName name, String parent) {
    SearchSessionSparkApplicationExecutorsRequest request =
        SearchSessionSparkApplicationExecutorsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return searchSessionSparkApplicationExecutors(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to executors for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   for (ExecutorSummary element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationExecutors(name, parent)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationExecutorsPagedResponse
      searchSessionSparkApplicationExecutors(String name, @Nullable SessionName parent) {
    SearchSessionSparkApplicationExecutorsRequest request =
        SearchSessionSparkApplicationExecutorsRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSessionSparkApplicationExecutors(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to executors for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   for (ExecutorSummary element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationExecutors(name, parent)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationExecutorsPagedResponse
      searchSessionSparkApplicationExecutors(String name, String parent) {
    SearchSessionSparkApplicationExecutorsRequest request =
        SearchSessionSparkApplicationExecutorsRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .build();
    return searchSessionSparkApplicationExecutors(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to executors for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationExecutorsRequest request =
   *       SearchSessionSparkApplicationExecutorsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setExecutorStatus(ExecutorStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (ExecutorSummary element :
   *       sessionControllerClient.searchSessionSparkApplicationExecutors(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationExecutorsPagedResponse
      searchSessionSparkApplicationExecutors(
          SearchSessionSparkApplicationExecutorsRequest request) {
    return searchSessionSparkApplicationExecutorsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to executors for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationExecutorsRequest request =
   *       SearchSessionSparkApplicationExecutorsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setExecutorStatus(ExecutorStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<ExecutorSummary> future =
   *       sessionControllerClient
   *           .searchSessionSparkApplicationExecutorsPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (ExecutorSummary element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationExecutorsRequest,
          SearchSessionSparkApplicationExecutorsPagedResponse>
      searchSessionSparkApplicationExecutorsPagedCallable() {
    return stub.searchSessionSparkApplicationExecutorsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSessionSparkApplicationExecutors(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain data corresponding to executors for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationExecutorsRequest request =
   *       SearchSessionSparkApplicationExecutorsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setExecutorStatus(ExecutorStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     SearchSessionSparkApplicationExecutorsResponse response =
   *         sessionControllerClient.searchSessionSparkApplicationExecutorsCallable().call(request);
   *     for (ExecutorSummary element : response.getSparkApplicationExecutorsList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationExecutorsRequest,
          SearchSessionSparkApplicationExecutorsResponse>
      searchSessionSparkApplicationExecutorsCallable() {
    return stub.searchSessionSparkApplicationExecutorsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain executor summary with respect to a spark stage attempt.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   for (ExecutorStageSummary element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationExecutorStageSummary(
   *               name, parent, stageId, stageAttemptId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationExecutorStageSummaryPagedResponse
      searchSessionSparkApplicationExecutorStageSummary(
          @Nullable SparkApplicationName name,
          @Nullable SessionName parent,
          long stageId,
          int stageAttemptId) {
    SearchSessionSparkApplicationExecutorStageSummaryRequest request =
        SearchSessionSparkApplicationExecutorStageSummaryRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return searchSessionSparkApplicationExecutorStageSummary(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain executor summary with respect to a spark stage attempt.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   for (ExecutorStageSummary element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationExecutorStageSummary(
   *               name, parent, stageId, stageAttemptId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationExecutorStageSummaryPagedResponse
      searchSessionSparkApplicationExecutorStageSummary(
          @Nullable SparkApplicationName name, String parent, long stageId, int stageAttemptId) {
    SearchSessionSparkApplicationExecutorStageSummaryRequest request =
        SearchSessionSparkApplicationExecutorStageSummaryRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return searchSessionSparkApplicationExecutorStageSummary(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain executor summary with respect to a spark stage attempt.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   for (ExecutorStageSummary element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationExecutorStageSummary(
   *               name, parent, stageId, stageAttemptId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationExecutorStageSummaryPagedResponse
      searchSessionSparkApplicationExecutorStageSummary(
          String name, @Nullable SessionName parent, long stageId, int stageAttemptId) {
    SearchSessionSparkApplicationExecutorStageSummaryRequest request =
        SearchSessionSparkApplicationExecutorStageSummaryRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return searchSessionSparkApplicationExecutorStageSummary(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain executor summary with respect to a spark stage attempt.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   for (ExecutorStageSummary element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationExecutorStageSummary(
   *               name, parent, stageId, stageAttemptId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationExecutorStageSummaryPagedResponse
      searchSessionSparkApplicationExecutorStageSummary(
          String name, String parent, long stageId, int stageAttemptId) {
    SearchSessionSparkApplicationExecutorStageSummaryRequest request =
        SearchSessionSparkApplicationExecutorStageSummaryRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return searchSessionSparkApplicationExecutorStageSummary(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain executor summary with respect to a spark stage attempt.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationExecutorStageSummaryRequest request =
   *       SearchSessionSparkApplicationExecutorStageSummaryRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (ExecutorStageSummary element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationExecutorStageSummary(request)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationExecutorStageSummaryPagedResponse
      searchSessionSparkApplicationExecutorStageSummary(
          SearchSessionSparkApplicationExecutorStageSummaryRequest request) {
    return searchSessionSparkApplicationExecutorStageSummaryPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain executor summary with respect to a spark stage attempt.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationExecutorStageSummaryRequest request =
   *       SearchSessionSparkApplicationExecutorStageSummaryRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<ExecutorStageSummary> future =
   *       sessionControllerClient
   *           .searchSessionSparkApplicationExecutorStageSummaryPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (ExecutorStageSummary element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationExecutorStageSummaryRequest,
          SearchSessionSparkApplicationExecutorStageSummaryPagedResponse>
      searchSessionSparkApplicationExecutorStageSummaryPagedCallable() {
    return stub.searchSessionSparkApplicationExecutorStageSummaryPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSessionSparkApplicationExecutorStageSummary(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain executor summary with respect to a spark stage attempt.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationExecutorStageSummaryRequest request =
   *       SearchSessionSparkApplicationExecutorStageSummaryRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     SearchSessionSparkApplicationExecutorStageSummaryResponse response =
   *         sessionControllerClient
   *             .searchSessionSparkApplicationExecutorStageSummaryCallable()
   *             .call(request);
   *     for (ExecutorStageSummary element : response.getSparkApplicationStageExecutorsList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationExecutorStageSummaryRequest,
          SearchSessionSparkApplicationExecutorStageSummaryResponse>
      searchSessionSparkApplicationExecutorStageSummaryCallable() {
    return stub.searchSessionSparkApplicationExecutorStageSummaryCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to SQL Queries for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   for (SqlExecutionUiData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationSqlQueries(name, parent)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationSqlQueriesPagedResponse
      searchSessionSparkApplicationSqlQueries(
          @Nullable SparkApplicationName name, @Nullable SessionName parent) {
    SearchSessionSparkApplicationSqlQueriesRequest request =
        SearchSessionSparkApplicationSqlQueriesRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSessionSparkApplicationSqlQueries(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to SQL Queries for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   for (SqlExecutionUiData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationSqlQueries(name, parent)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationSqlQueriesPagedResponse
      searchSessionSparkApplicationSqlQueries(@Nullable SparkApplicationName name, String parent) {
    SearchSessionSparkApplicationSqlQueriesRequest request =
        SearchSessionSparkApplicationSqlQueriesRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return searchSessionSparkApplicationSqlQueries(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to SQL Queries for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   for (SqlExecutionUiData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationSqlQueries(name, parent)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationSqlQueriesPagedResponse
      searchSessionSparkApplicationSqlQueries(String name, @Nullable SessionName parent) {
    SearchSessionSparkApplicationSqlQueriesRequest request =
        SearchSessionSparkApplicationSqlQueriesRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSessionSparkApplicationSqlQueries(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to SQL Queries for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   for (SqlExecutionUiData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationSqlQueries(name, parent)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationSqlQueriesPagedResponse
      searchSessionSparkApplicationSqlQueries(String name, String parent) {
    SearchSessionSparkApplicationSqlQueriesRequest request =
        SearchSessionSparkApplicationSqlQueriesRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .build();
    return searchSessionSparkApplicationSqlQueries(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to SQL Queries for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationSqlQueriesRequest request =
   *       SearchSessionSparkApplicationSqlQueriesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setDetails(true)
   *           .setPlanDescription(true)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .addAllOperationIds(new ArrayList<String>())
   *           .build();
   *   for (SqlExecutionUiData element :
   *       sessionControllerClient.searchSessionSparkApplicationSqlQueries(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationSqlQueriesPagedResponse
      searchSessionSparkApplicationSqlQueries(
          SearchSessionSparkApplicationSqlQueriesRequest request) {
    return searchSessionSparkApplicationSqlQueriesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to SQL Queries for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationSqlQueriesRequest request =
   *       SearchSessionSparkApplicationSqlQueriesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setDetails(true)
   *           .setPlanDescription(true)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .addAllOperationIds(new ArrayList<String>())
   *           .build();
   *   ApiFuture<SqlExecutionUiData> future =
   *       sessionControllerClient
   *           .searchSessionSparkApplicationSqlQueriesPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (SqlExecutionUiData element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationSqlQueriesRequest,
          SearchSessionSparkApplicationSqlQueriesPagedResponse>
      searchSessionSparkApplicationSqlQueriesPagedCallable() {
    return stub.searchSessionSparkApplicationSqlQueriesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSessionSparkApplicationSqlQueries(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain data corresponding to SQL Queries for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationSqlQueriesRequest request =
   *       SearchSessionSparkApplicationSqlQueriesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setDetails(true)
   *           .setPlanDescription(true)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .addAllOperationIds(new ArrayList<String>())
   *           .build();
   *   while (true) {
   *     SearchSessionSparkApplicationSqlQueriesResponse response =
   *         sessionControllerClient.searchSessionSparkApplicationSqlQueriesCallable().call(request);
   *     for (SqlExecutionUiData element : response.getSparkApplicationSqlQueriesList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationSqlQueriesRequest,
          SearchSessionSparkApplicationSqlQueriesResponse>
      searchSessionSparkApplicationSqlQueriesCallable() {
    return stub.searchSessionSparkApplicationSqlQueriesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a particular SQL Query for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long executionId = -1217171550;
   *   AccessSessionSparkApplicationSqlQueryResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationSqlQuery(name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationSqlQueryResponse accessSessionSparkApplicationSqlQuery(
      @Nullable SparkApplicationName name, @Nullable SessionName parent, long executionId) {
    AccessSessionSparkApplicationSqlQueryRequest request =
        AccessSessionSparkApplicationSqlQueryRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setExecutionId(executionId)
            .build();
    return accessSessionSparkApplicationSqlQuery(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a particular SQL Query for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long executionId = -1217171550;
   *   AccessSessionSparkApplicationSqlQueryResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationSqlQuery(name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationSqlQueryResponse accessSessionSparkApplicationSqlQuery(
      @Nullable SparkApplicationName name, String parent, long executionId) {
    AccessSessionSparkApplicationSqlQueryRequest request =
        AccessSessionSparkApplicationSqlQueryRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setExecutionId(executionId)
            .build();
    return accessSessionSparkApplicationSqlQuery(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a particular SQL Query for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long executionId = -1217171550;
   *   AccessSessionSparkApplicationSqlQueryResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationSqlQuery(name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationSqlQueryResponse accessSessionSparkApplicationSqlQuery(
      String name, @Nullable SessionName parent, long executionId) {
    AccessSessionSparkApplicationSqlQueryRequest request =
        AccessSessionSparkApplicationSqlQueryRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setExecutionId(executionId)
            .build();
    return accessSessionSparkApplicationSqlQuery(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a particular SQL Query for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long executionId = -1217171550;
   *   AccessSessionSparkApplicationSqlQueryResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationSqlQuery(name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationSqlQueryResponse accessSessionSparkApplicationSqlQuery(
      String name, String parent, long executionId) {
    AccessSessionSparkApplicationSqlQueryRequest request =
        AccessSessionSparkApplicationSqlQueryRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setExecutionId(executionId)
            .build();
    return accessSessionSparkApplicationSqlQuery(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a particular SQL Query for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationSqlQueryRequest request =
   *       AccessSessionSparkApplicationSqlQueryRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setExecutionId(-1217171550)
   *           .setDetails(true)
   *           .setPlanDescription(true)
   *           .build();
   *   AccessSessionSparkApplicationSqlQueryResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationSqlQuery(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationSqlQueryResponse accessSessionSparkApplicationSqlQuery(
      AccessSessionSparkApplicationSqlQueryRequest request) {
    return accessSessionSparkApplicationSqlQueryCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * accessSessionSparkApplicationSqlQuery(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain data corresponding to a particular SQL Query for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationSqlQueryRequest request =
   *       AccessSessionSparkApplicationSqlQueryRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setExecutionId(-1217171550)
   *           .setDetails(true)
   *           .setPlanDescription(true)
   *           .build();
   *   ApiFuture<AccessSessionSparkApplicationSqlQueryResponse> future =
   *       sessionControllerClient
   *           .accessSessionSparkApplicationSqlQueryCallable()
   *           .futureCall(request);
   *   // Do something.
   *   AccessSessionSparkApplicationSqlQueryResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AccessSessionSparkApplicationSqlQueryRequest,
          AccessSessionSparkApplicationSqlQueryResponse>
      accessSessionSparkApplicationSqlQueryCallable() {
    return stub.accessSessionSparkApplicationSqlQueryCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain Spark Plan Graph for a Spark Application SQL execution. Limits the number of clusters
   * returned as part of the graph to 10000.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long executionId = -1217171550;
   *   AccessSessionSparkApplicationSqlSparkPlanGraphResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationSqlSparkPlanGraph(
   *           name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationSqlSparkPlanGraphResponse
      accessSessionSparkApplicationSqlSparkPlanGraph(
          @Nullable SparkApplicationName name, @Nullable SessionName parent, long executionId) {
    AccessSessionSparkApplicationSqlSparkPlanGraphRequest request =
        AccessSessionSparkApplicationSqlSparkPlanGraphRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setExecutionId(executionId)
            .build();
    return accessSessionSparkApplicationSqlSparkPlanGraph(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain Spark Plan Graph for a Spark Application SQL execution. Limits the number of clusters
   * returned as part of the graph to 10000.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long executionId = -1217171550;
   *   AccessSessionSparkApplicationSqlSparkPlanGraphResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationSqlSparkPlanGraph(
   *           name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationSqlSparkPlanGraphResponse
      accessSessionSparkApplicationSqlSparkPlanGraph(
          @Nullable SparkApplicationName name, String parent, long executionId) {
    AccessSessionSparkApplicationSqlSparkPlanGraphRequest request =
        AccessSessionSparkApplicationSqlSparkPlanGraphRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setExecutionId(executionId)
            .build();
    return accessSessionSparkApplicationSqlSparkPlanGraph(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain Spark Plan Graph for a Spark Application SQL execution. Limits the number of clusters
   * returned as part of the graph to 10000.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long executionId = -1217171550;
   *   AccessSessionSparkApplicationSqlSparkPlanGraphResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationSqlSparkPlanGraph(
   *           name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationSqlSparkPlanGraphResponse
      accessSessionSparkApplicationSqlSparkPlanGraph(
          String name, @Nullable SessionName parent, long executionId) {
    AccessSessionSparkApplicationSqlSparkPlanGraphRequest request =
        AccessSessionSparkApplicationSqlSparkPlanGraphRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setExecutionId(executionId)
            .build();
    return accessSessionSparkApplicationSqlSparkPlanGraph(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain Spark Plan Graph for a Spark Application SQL execution. Limits the number of clusters
   * returned as part of the graph to 10000.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long executionId = -1217171550;
   *   AccessSessionSparkApplicationSqlSparkPlanGraphResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationSqlSparkPlanGraph(
   *           name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationSqlSparkPlanGraphResponse
      accessSessionSparkApplicationSqlSparkPlanGraph(String name, String parent, long executionId) {
    AccessSessionSparkApplicationSqlSparkPlanGraphRequest request =
        AccessSessionSparkApplicationSqlSparkPlanGraphRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setExecutionId(executionId)
            .build();
    return accessSessionSparkApplicationSqlSparkPlanGraph(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain Spark Plan Graph for a Spark Application SQL execution. Limits the number of clusters
   * returned as part of the graph to 10000.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationSqlSparkPlanGraphRequest request =
   *       AccessSessionSparkApplicationSqlSparkPlanGraphRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setExecutionId(-1217171550)
   *           .build();
   *   AccessSessionSparkApplicationSqlSparkPlanGraphResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationSqlSparkPlanGraph(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationSqlSparkPlanGraphResponse
      accessSessionSparkApplicationSqlSparkPlanGraph(
          AccessSessionSparkApplicationSqlSparkPlanGraphRequest request) {
    return accessSessionSparkApplicationSqlSparkPlanGraphCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * accessSessionSparkApplicationSqlSparkPlanGraph(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain Spark Plan Graph for a Spark Application SQL execution. Limits the number of clusters
   * returned as part of the graph to 10000.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationSqlSparkPlanGraphRequest request =
   *       AccessSessionSparkApplicationSqlSparkPlanGraphRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setExecutionId(-1217171550)
   *           .build();
   *   ApiFuture<AccessSessionSparkApplicationSqlSparkPlanGraphResponse> future =
   *       sessionControllerClient
   *           .accessSessionSparkApplicationSqlSparkPlanGraphCallable()
   *           .futureCall(request);
   *   // Do something.
   *   AccessSessionSparkApplicationSqlSparkPlanGraphResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
          AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
      accessSessionSparkApplicationSqlSparkPlanGraphCallable() {
    return stub.accessSessionSparkApplicationSqlSparkPlanGraphCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain RDD operation graph for a Spark Application Stage. Limits the number of clusters
   * returned as part of the graph to 10000.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long stageId = 1306191356;
   *   AccessSessionSparkApplicationStageRddOperationGraphResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationStageRddOperationGraph(
   *           name, parent, stageId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationStageRddOperationGraphResponse
      accessSessionSparkApplicationStageRddOperationGraph(
          @Nullable SparkApplicationName name, @Nullable SessionName parent, long stageId) {
    AccessSessionSparkApplicationStageRddOperationGraphRequest request =
        AccessSessionSparkApplicationStageRddOperationGraphRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .build();
    return accessSessionSparkApplicationStageRddOperationGraph(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain RDD operation graph for a Spark Application Stage. Limits the number of clusters
   * returned as part of the graph to 10000.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long stageId = 1306191356;
   *   AccessSessionSparkApplicationStageRddOperationGraphResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationStageRddOperationGraph(
   *           name, parent, stageId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationStageRddOperationGraphResponse
      accessSessionSparkApplicationStageRddOperationGraph(
          @Nullable SparkApplicationName name, String parent, long stageId) {
    AccessSessionSparkApplicationStageRddOperationGraphRequest request =
        AccessSessionSparkApplicationStageRddOperationGraphRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setStageId(stageId)
            .build();
    return accessSessionSparkApplicationStageRddOperationGraph(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain RDD operation graph for a Spark Application Stage. Limits the number of clusters
   * returned as part of the graph to 10000.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long stageId = 1306191356;
   *   AccessSessionSparkApplicationStageRddOperationGraphResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationStageRddOperationGraph(
   *           name, parent, stageId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationStageRddOperationGraphResponse
      accessSessionSparkApplicationStageRddOperationGraph(
          String name, @Nullable SessionName parent, long stageId) {
    AccessSessionSparkApplicationStageRddOperationGraphRequest request =
        AccessSessionSparkApplicationStageRddOperationGraphRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .build();
    return accessSessionSparkApplicationStageRddOperationGraph(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain RDD operation graph for a Spark Application Stage. Limits the number of clusters
   * returned as part of the graph to 10000.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long stageId = 1306191356;
   *   AccessSessionSparkApplicationStageRddOperationGraphResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationStageRddOperationGraph(
   *           name, parent, stageId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationStageRddOperationGraphResponse
      accessSessionSparkApplicationStageRddOperationGraph(
          String name, String parent, long stageId) {
    AccessSessionSparkApplicationStageRddOperationGraphRequest request =
        AccessSessionSparkApplicationStageRddOperationGraphRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setStageId(stageId)
            .build();
    return accessSessionSparkApplicationStageRddOperationGraph(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain RDD operation graph for a Spark Application Stage. Limits the number of clusters
   * returned as part of the graph to 10000.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationStageRddOperationGraphRequest request =
   *       AccessSessionSparkApplicationStageRddOperationGraphRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageId(1306191356)
   *           .build();
   *   AccessSessionSparkApplicationStageRddOperationGraphResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationStageRddOperationGraph(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationStageRddOperationGraphResponse
      accessSessionSparkApplicationStageRddOperationGraph(
          AccessSessionSparkApplicationStageRddOperationGraphRequest request) {
    return accessSessionSparkApplicationStageRddOperationGraphCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * accessSessionSparkApplicationStageRddOperationGraph(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain RDD operation graph for a Spark Application Stage. Limits the number of clusters
   * returned as part of the graph to 10000.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationStageRddOperationGraphRequest request =
   *       AccessSessionSparkApplicationStageRddOperationGraphRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageId(1306191356)
   *           .build();
   *   ApiFuture<AccessSessionSparkApplicationStageRddOperationGraphResponse> future =
   *       sessionControllerClient
   *           .accessSessionSparkApplicationStageRddOperationGraphCallable()
   *           .futureCall(request);
   *   // Do something.
   *   AccessSessionSparkApplicationStageRddOperationGraphResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AccessSessionSparkApplicationStageRddOperationGraphRequest,
          AccessSessionSparkApplicationStageRddOperationGraphResponse>
      accessSessionSparkApplicationStageRddOperationGraphCallable() {
    return stub.accessSessionSparkApplicationStageRddOperationGraphCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain environment details for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   AccessSessionSparkApplicationEnvironmentInfoResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationEnvironmentInfo(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationEnvironmentInfoResponse
      accessSessionSparkApplicationEnvironmentInfo(
          @Nullable SparkApplicationName name, @Nullable SessionName parent) {
    AccessSessionSparkApplicationEnvironmentInfoRequest request =
        AccessSessionSparkApplicationEnvironmentInfoRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return accessSessionSparkApplicationEnvironmentInfo(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain environment details for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   AccessSessionSparkApplicationEnvironmentInfoResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationEnvironmentInfo(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationEnvironmentInfoResponse
      accessSessionSparkApplicationEnvironmentInfo(
          @Nullable SparkApplicationName name, String parent) {
    AccessSessionSparkApplicationEnvironmentInfoRequest request =
        AccessSessionSparkApplicationEnvironmentInfoRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return accessSessionSparkApplicationEnvironmentInfo(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain environment details for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   AccessSessionSparkApplicationEnvironmentInfoResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationEnvironmentInfo(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationEnvironmentInfoResponse
      accessSessionSparkApplicationEnvironmentInfo(String name, @Nullable SessionName parent) {
    AccessSessionSparkApplicationEnvironmentInfoRequest request =
        AccessSessionSparkApplicationEnvironmentInfoRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return accessSessionSparkApplicationEnvironmentInfo(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain environment details for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   AccessSessionSparkApplicationEnvironmentInfoResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationEnvironmentInfo(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationEnvironmentInfoResponse
      accessSessionSparkApplicationEnvironmentInfo(String name, String parent) {
    AccessSessionSparkApplicationEnvironmentInfoRequest request =
        AccessSessionSparkApplicationEnvironmentInfoRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .build();
    return accessSessionSparkApplicationEnvironmentInfo(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain environment details for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationEnvironmentInfoRequest request =
   *       AccessSessionSparkApplicationEnvironmentInfoRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .build();
   *   AccessSessionSparkApplicationEnvironmentInfoResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationEnvironmentInfo(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationEnvironmentInfoResponse
      accessSessionSparkApplicationEnvironmentInfo(
          AccessSessionSparkApplicationEnvironmentInfoRequest request) {
    return accessSessionSparkApplicationEnvironmentInfoCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * accessSessionSparkApplicationEnvironmentInfo(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain environment details for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationEnvironmentInfoRequest request =
   *       AccessSessionSparkApplicationEnvironmentInfoRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .build();
   *   ApiFuture<AccessSessionSparkApplicationEnvironmentInfoResponse> future =
   *       sessionControllerClient
   *           .accessSessionSparkApplicationEnvironmentInfoCallable()
   *           .futureCall(request);
   *   // Do something.
   *   AccessSessionSparkApplicationEnvironmentInfoResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AccessSessionSparkApplicationEnvironmentInfoRequest,
          AccessSessionSparkApplicationEnvironmentInfoResponse>
      accessSessionSparkApplicationEnvironmentInfoCallable() {
    return stub.accessSessionSparkApplicationEnvironmentInfoCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Jobs for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   SummarizeSessionSparkApplicationJobsResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationJobs(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationJobsResponse summarizeSessionSparkApplicationJobs(
      @Nullable SparkApplicationName name, @Nullable SessionName parent) {
    SummarizeSessionSparkApplicationJobsRequest request =
        SummarizeSessionSparkApplicationJobsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return summarizeSessionSparkApplicationJobs(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Jobs for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   SummarizeSessionSparkApplicationJobsResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationJobs(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationJobsResponse summarizeSessionSparkApplicationJobs(
      @Nullable SparkApplicationName name, String parent) {
    SummarizeSessionSparkApplicationJobsRequest request =
        SummarizeSessionSparkApplicationJobsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return summarizeSessionSparkApplicationJobs(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Jobs for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   SummarizeSessionSparkApplicationJobsResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationJobs(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationJobsResponse summarizeSessionSparkApplicationJobs(
      String name, @Nullable SessionName parent) {
    SummarizeSessionSparkApplicationJobsRequest request =
        SummarizeSessionSparkApplicationJobsRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return summarizeSessionSparkApplicationJobs(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Jobs for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   SummarizeSessionSparkApplicationJobsResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationJobs(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationJobsResponse summarizeSessionSparkApplicationJobs(
      String name, String parent) {
    SummarizeSessionSparkApplicationJobsRequest request =
        SummarizeSessionSparkApplicationJobsRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .build();
    return summarizeSessionSparkApplicationJobs(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Jobs for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SummarizeSessionSparkApplicationJobsRequest request =
   *       SummarizeSessionSparkApplicationJobsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .addAllJobIds(new ArrayList<Long>())
   *           .build();
   *   SummarizeSessionSparkApplicationJobsResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationJobs(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationJobsResponse summarizeSessionSparkApplicationJobs(
      SummarizeSessionSparkApplicationJobsRequest request) {
    return summarizeSessionSparkApplicationJobsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * summarizeSessionSparkApplicationJobs(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain summary of Jobs for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SummarizeSessionSparkApplicationJobsRequest request =
   *       SummarizeSessionSparkApplicationJobsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .addAllJobIds(new ArrayList<Long>())
   *           .build();
   *   ApiFuture<SummarizeSessionSparkApplicationJobsResponse> future =
   *       sessionControllerClient
   *           .summarizeSessionSparkApplicationJobsCallable()
   *           .futureCall(request);
   *   // Do something.
   *   SummarizeSessionSparkApplicationJobsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SummarizeSessionSparkApplicationJobsRequest, SummarizeSessionSparkApplicationJobsResponse>
      summarizeSessionSparkApplicationJobsCallable() {
    return stub.summarizeSessionSparkApplicationJobsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Stages for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   SummarizeSessionSparkApplicationStagesResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationStages(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationStagesResponse
      summarizeSessionSparkApplicationStages(
          @Nullable SparkApplicationName name, @Nullable SessionName parent) {
    SummarizeSessionSparkApplicationStagesRequest request =
        SummarizeSessionSparkApplicationStagesRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return summarizeSessionSparkApplicationStages(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Stages for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   SummarizeSessionSparkApplicationStagesResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationStages(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationStagesResponse
      summarizeSessionSparkApplicationStages(@Nullable SparkApplicationName name, String parent) {
    SummarizeSessionSparkApplicationStagesRequest request =
        SummarizeSessionSparkApplicationStagesRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return summarizeSessionSparkApplicationStages(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Stages for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   SummarizeSessionSparkApplicationStagesResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationStages(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationStagesResponse
      summarizeSessionSparkApplicationStages(String name, @Nullable SessionName parent) {
    SummarizeSessionSparkApplicationStagesRequest request =
        SummarizeSessionSparkApplicationStagesRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return summarizeSessionSparkApplicationStages(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Stages for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   SummarizeSessionSparkApplicationStagesResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationStages(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationStagesResponse
      summarizeSessionSparkApplicationStages(String name, String parent) {
    SummarizeSessionSparkApplicationStagesRequest request =
        SummarizeSessionSparkApplicationStagesRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .build();
    return summarizeSessionSparkApplicationStages(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Stages for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SummarizeSessionSparkApplicationStagesRequest request =
   *       SummarizeSessionSparkApplicationStagesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .addAllStageIds(new ArrayList<Long>())
   *           .build();
   *   SummarizeSessionSparkApplicationStagesResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationStages(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationStagesResponse
      summarizeSessionSparkApplicationStages(
          SummarizeSessionSparkApplicationStagesRequest request) {
    return summarizeSessionSparkApplicationStagesCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * summarizeSessionSparkApplicationStages(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain summary of Stages for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SummarizeSessionSparkApplicationStagesRequest request =
   *       SummarizeSessionSparkApplicationStagesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .addAllStageIds(new ArrayList<Long>())
   *           .build();
   *   ApiFuture<SummarizeSessionSparkApplicationStagesResponse> future =
   *       sessionControllerClient
   *           .summarizeSessionSparkApplicationStagesCallable()
   *           .futureCall(request);
   *   // Do something.
   *   SummarizeSessionSparkApplicationStagesResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SummarizeSessionSparkApplicationStagesRequest,
          SummarizeSessionSparkApplicationStagesResponse>
      summarizeSessionSparkApplicationStagesCallable() {
    return stub.summarizeSessionSparkApplicationStagesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Tasks for a Spark Application Stage Attempt
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   SummarizeSessionSparkApplicationStageAttemptTasksResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationStageAttemptTasks(
   *           name, parent, stageId, stageAttemptId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationStageAttemptTasksResponse
      summarizeSessionSparkApplicationStageAttemptTasks(
          @Nullable SparkApplicationName name,
          @Nullable SessionName parent,
          long stageId,
          int stageAttemptId) {
    SummarizeSessionSparkApplicationStageAttemptTasksRequest request =
        SummarizeSessionSparkApplicationStageAttemptTasksRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return summarizeSessionSparkApplicationStageAttemptTasks(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Tasks for a Spark Application Stage Attempt
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   SummarizeSessionSparkApplicationStageAttemptTasksResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationStageAttemptTasks(
   *           name, parent, stageId, stageAttemptId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationStageAttemptTasksResponse
      summarizeSessionSparkApplicationStageAttemptTasks(
          @Nullable SparkApplicationName name, String parent, long stageId, int stageAttemptId) {
    SummarizeSessionSparkApplicationStageAttemptTasksRequest request =
        SummarizeSessionSparkApplicationStageAttemptTasksRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return summarizeSessionSparkApplicationStageAttemptTasks(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Tasks for a Spark Application Stage Attempt
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   SummarizeSessionSparkApplicationStageAttemptTasksResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationStageAttemptTasks(
   *           name, parent, stageId, stageAttemptId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationStageAttemptTasksResponse
      summarizeSessionSparkApplicationStageAttemptTasks(
          String name, @Nullable SessionName parent, long stageId, int stageAttemptId) {
    SummarizeSessionSparkApplicationStageAttemptTasksRequest request =
        SummarizeSessionSparkApplicationStageAttemptTasksRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return summarizeSessionSparkApplicationStageAttemptTasks(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Tasks for a Spark Application Stage Attempt
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   SummarizeSessionSparkApplicationStageAttemptTasksResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationStageAttemptTasks(
   *           name, parent, stageId, stageAttemptId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationStageAttemptTasksResponse
      summarizeSessionSparkApplicationStageAttemptTasks(
          String name, String parent, long stageId, int stageAttemptId) {
    SummarizeSessionSparkApplicationStageAttemptTasksRequest request =
        SummarizeSessionSparkApplicationStageAttemptTasksRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return summarizeSessionSparkApplicationStageAttemptTasks(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Tasks for a Spark Application Stage Attempt
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SummarizeSessionSparkApplicationStageAttemptTasksRequest request =
   *       SummarizeSessionSparkApplicationStageAttemptTasksRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .build();
   *   SummarizeSessionSparkApplicationStageAttemptTasksResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationStageAttemptTasks(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationStageAttemptTasksResponse
      summarizeSessionSparkApplicationStageAttemptTasks(
          SummarizeSessionSparkApplicationStageAttemptTasksRequest request) {
    return summarizeSessionSparkApplicationStageAttemptTasksCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * summarizeSessionSparkApplicationStageAttemptTasks(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain summary of Tasks for a Spark Application Stage Attempt
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SummarizeSessionSparkApplicationStageAttemptTasksRequest request =
   *       SummarizeSessionSparkApplicationStageAttemptTasksRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .build();
   *   ApiFuture<SummarizeSessionSparkApplicationStageAttemptTasksResponse> future =
   *       sessionControllerClient
   *           .summarizeSessionSparkApplicationStageAttemptTasksCallable()
   *           .futureCall(request);
   *   // Do something.
   *   SummarizeSessionSparkApplicationStageAttemptTasksResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SummarizeSessionSparkApplicationStageAttemptTasksRequest,
          SummarizeSessionSparkApplicationStageAttemptTasksResponse>
      summarizeSessionSparkApplicationStageAttemptTasksCallable() {
    return stub.summarizeSessionSparkApplicationStageAttemptTasksCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Executor Summary for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   SummarizeSessionSparkApplicationExecutorsResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationExecutors(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationExecutorsResponse
      summarizeSessionSparkApplicationExecutors(
          @Nullable SparkApplicationName name, @Nullable SessionName parent) {
    SummarizeSessionSparkApplicationExecutorsRequest request =
        SummarizeSessionSparkApplicationExecutorsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return summarizeSessionSparkApplicationExecutors(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Executor Summary for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   SummarizeSessionSparkApplicationExecutorsResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationExecutors(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationExecutorsResponse
      summarizeSessionSparkApplicationExecutors(
          @Nullable SparkApplicationName name, String parent) {
    SummarizeSessionSparkApplicationExecutorsRequest request =
        SummarizeSessionSparkApplicationExecutorsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return summarizeSessionSparkApplicationExecutors(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Executor Summary for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   SummarizeSessionSparkApplicationExecutorsResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationExecutors(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationExecutorsResponse
      summarizeSessionSparkApplicationExecutors(String name, @Nullable SessionName parent) {
    SummarizeSessionSparkApplicationExecutorsRequest request =
        SummarizeSessionSparkApplicationExecutorsRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return summarizeSessionSparkApplicationExecutors(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Executor Summary for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   SummarizeSessionSparkApplicationExecutorsResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationExecutors(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationExecutorsResponse
      summarizeSessionSparkApplicationExecutors(String name, String parent) {
    SummarizeSessionSparkApplicationExecutorsRequest request =
        SummarizeSessionSparkApplicationExecutorsRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .build();
    return summarizeSessionSparkApplicationExecutors(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain summary of Executor Summary for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SummarizeSessionSparkApplicationExecutorsRequest request =
   *       SummarizeSessionSparkApplicationExecutorsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .build();
   *   SummarizeSessionSparkApplicationExecutorsResponse response =
   *       sessionControllerClient.summarizeSessionSparkApplicationExecutors(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSessionSparkApplicationExecutorsResponse
      summarizeSessionSparkApplicationExecutors(
          SummarizeSessionSparkApplicationExecutorsRequest request) {
    return summarizeSessionSparkApplicationExecutorsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * summarizeSessionSparkApplicationExecutors(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain summary of Executor Summary for a Spark Application
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SummarizeSessionSparkApplicationExecutorsRequest request =
   *       SummarizeSessionSparkApplicationExecutorsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .build();
   *   ApiFuture<SummarizeSessionSparkApplicationExecutorsResponse> future =
   *       sessionControllerClient
   *           .summarizeSessionSparkApplicationExecutorsCallable()
   *           .futureCall(request);
   *   // Do something.
   *   SummarizeSessionSparkApplicationExecutorsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SummarizeSessionSparkApplicationExecutorsRequest,
          SummarizeSessionSparkApplicationExecutorsResponse>
      summarizeSessionSparkApplicationExecutorsCallable() {
    return stub.summarizeSessionSparkApplicationExecutorsCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to Native SQL Queries for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   for (NativeSqlExecutionUiData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationNativeSqlQueries(name, parent)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationNativeSqlQueriesPagedResponse
      searchSessionSparkApplicationNativeSqlQueries(
          @Nullable SparkApplicationName name, @Nullable SessionName parent) {
    SearchSessionSparkApplicationNativeSqlQueriesRequest request =
        SearchSessionSparkApplicationNativeSqlQueriesRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSessionSparkApplicationNativeSqlQueries(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to Native SQL Queries for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   for (NativeSqlExecutionUiData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationNativeSqlQueries(name, parent)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationNativeSqlQueriesPagedResponse
      searchSessionSparkApplicationNativeSqlQueries(
          @Nullable SparkApplicationName name, String parent) {
    SearchSessionSparkApplicationNativeSqlQueriesRequest request =
        SearchSessionSparkApplicationNativeSqlQueriesRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return searchSessionSparkApplicationNativeSqlQueries(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to Native SQL Queries for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   for (NativeSqlExecutionUiData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationNativeSqlQueries(name, parent)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationNativeSqlQueriesPagedResponse
      searchSessionSparkApplicationNativeSqlQueries(String name, @Nullable SessionName parent) {
    SearchSessionSparkApplicationNativeSqlQueriesRequest request =
        SearchSessionSparkApplicationNativeSqlQueriesRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSessionSparkApplicationNativeSqlQueries(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to Native SQL Queries for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   for (NativeSqlExecutionUiData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationNativeSqlQueries(name, parent)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationNativeSqlQueriesPagedResponse
      searchSessionSparkApplicationNativeSqlQueries(String name, String parent) {
    SearchSessionSparkApplicationNativeSqlQueriesRequest request =
        SearchSessionSparkApplicationNativeSqlQueriesRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .build();
    return searchSessionSparkApplicationNativeSqlQueries(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to Native SQL Queries for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationNativeSqlQueriesRequest request =
   *       SearchSessionSparkApplicationNativeSqlQueriesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (NativeSqlExecutionUiData element :
   *       sessionControllerClient
   *           .searchSessionSparkApplicationNativeSqlQueries(request)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSessionSparkApplicationNativeSqlQueriesPagedResponse
      searchSessionSparkApplicationNativeSqlQueries(
          SearchSessionSparkApplicationNativeSqlQueriesRequest request) {
    return searchSessionSparkApplicationNativeSqlQueriesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to Native SQL Queries for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationNativeSqlQueriesRequest request =
   *       SearchSessionSparkApplicationNativeSqlQueriesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<NativeSqlExecutionUiData> future =
   *       sessionControllerClient
   *           .searchSessionSparkApplicationNativeSqlQueriesPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (NativeSqlExecutionUiData element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationNativeSqlQueriesRequest,
          SearchSessionSparkApplicationNativeSqlQueriesPagedResponse>
      searchSessionSparkApplicationNativeSqlQueriesPagedCallable() {
    return stub.searchSessionSparkApplicationNativeSqlQueriesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSessionSparkApplicationNativeSqlQueries(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain data corresponding to Native SQL Queries for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SearchSessionSparkApplicationNativeSqlQueriesRequest request =
   *       SearchSessionSparkApplicationNativeSqlQueriesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     SearchSessionSparkApplicationNativeSqlQueriesResponse response =
   *         sessionControllerClient
   *             .searchSessionSparkApplicationNativeSqlQueriesCallable()
   *             .call(request);
   *     for (NativeSqlExecutionUiData element :
   *         response.getSparkApplicationNativeSqlQueriesList()) {
   *       // doThingsWith(element);
   *     }
   *     String nextPageToken = response.getNextPageToken();
   *     if (!Strings.isNullOrEmpty(nextPageToken)) {
   *       request = request.toBuilder().setPageToken(nextPageToken).build();
   *     } else {
   *       break;
   *     }
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSessionSparkApplicationNativeSqlQueriesRequest,
          SearchSessionSparkApplicationNativeSqlQueriesResponse>
      searchSessionSparkApplicationNativeSqlQueriesCallable() {
    return stub.searchSessionSparkApplicationNativeSqlQueriesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a particular Native SQL Query for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long executionId = -1217171550;
   *   AccessSessionSparkApplicationNativeSqlQueryResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationNativeSqlQuery(
   *           name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationNativeSqlQueryResponse
      accessSessionSparkApplicationNativeSqlQuery(
          @Nullable SparkApplicationName name, @Nullable SessionName parent, long executionId) {
    AccessSessionSparkApplicationNativeSqlQueryRequest request =
        AccessSessionSparkApplicationNativeSqlQueryRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setExecutionId(executionId)
            .build();
    return accessSessionSparkApplicationNativeSqlQuery(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a particular Native SQL Query for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long executionId = -1217171550;
   *   AccessSessionSparkApplicationNativeSqlQueryResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationNativeSqlQuery(
   *           name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationNativeSqlQueryResponse
      accessSessionSparkApplicationNativeSqlQuery(
          @Nullable SparkApplicationName name, String parent, long executionId) {
    AccessSessionSparkApplicationNativeSqlQueryRequest request =
        AccessSessionSparkApplicationNativeSqlQueryRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setExecutionId(executionId)
            .build();
    return accessSessionSparkApplicationNativeSqlQuery(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a particular Native SQL Query for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   long executionId = -1217171550;
   *   AccessSessionSparkApplicationNativeSqlQueryResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationNativeSqlQuery(
   *           name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationNativeSqlQueryResponse
      accessSessionSparkApplicationNativeSqlQuery(
          String name, @Nullable SessionName parent, long executionId) {
    AccessSessionSparkApplicationNativeSqlQueryRequest request =
        AccessSessionSparkApplicationNativeSqlQueryRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setExecutionId(executionId)
            .build();
    return accessSessionSparkApplicationNativeSqlQuery(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a particular Native SQL Query for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   long executionId = -1217171550;
   *   AccessSessionSparkApplicationNativeSqlQueryResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationNativeSqlQuery(
   *           name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationNativeSqlQueryResponse
      accessSessionSparkApplicationNativeSqlQuery(String name, String parent, long executionId) {
    AccessSessionSparkApplicationNativeSqlQueryRequest request =
        AccessSessionSparkApplicationNativeSqlQueryRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setExecutionId(executionId)
            .build();
    return accessSessionSparkApplicationNativeSqlQuery(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to a particular Native SQL Query for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationNativeSqlQueryRequest request =
   *       AccessSessionSparkApplicationNativeSqlQueryRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setExecutionId(-1217171550)
   *           .build();
   *   AccessSessionSparkApplicationNativeSqlQueryResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationNativeSqlQuery(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationNativeSqlQueryResponse
      accessSessionSparkApplicationNativeSqlQuery(
          AccessSessionSparkApplicationNativeSqlQueryRequest request) {
    return accessSessionSparkApplicationNativeSqlQueryCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * accessSessionSparkApplicationNativeSqlQuery(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain data corresponding to a particular Native SQL Query for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationNativeSqlQueryRequest request =
   *       AccessSessionSparkApplicationNativeSqlQueryRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .setExecutionId(-1217171550)
   *           .build();
   *   ApiFuture<AccessSessionSparkApplicationNativeSqlQueryResponse> future =
   *       sessionControllerClient
   *           .accessSessionSparkApplicationNativeSqlQueryCallable()
   *           .futureCall(request);
   *   // Do something.
   *   AccessSessionSparkApplicationNativeSqlQueryResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AccessSessionSparkApplicationNativeSqlQueryRequest,
          AccessSessionSparkApplicationNativeSqlQueryResponse>
      accessSessionSparkApplicationNativeSqlQueryCallable() {
    return stub.accessSessionSparkApplicationNativeSqlQueryCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to Native Build Information for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   AccessSessionSparkApplicationNativeBuildInfoResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationNativeBuildInfo(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationNativeBuildInfoResponse
      accessSessionSparkApplicationNativeBuildInfo(
          @Nullable SparkApplicationName name, @Nullable SessionName parent) {
    AccessSessionSparkApplicationNativeBuildInfoRequest request =
        AccessSessionSparkApplicationNativeBuildInfoRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return accessSessionSparkApplicationNativeBuildInfo(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to Native Build Information for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationSessionApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]");
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   AccessSessionSparkApplicationNativeBuildInfoResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationNativeBuildInfo(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationNativeBuildInfoResponse
      accessSessionSparkApplicationNativeBuildInfo(
          @Nullable SparkApplicationName name, String parent) {
    AccessSessionSparkApplicationNativeBuildInfoRequest request =
        AccessSessionSparkApplicationNativeBuildInfoRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return accessSessionSparkApplicationNativeBuildInfo(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to Native Build Information for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   SessionName parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]");
   *   AccessSessionSparkApplicationNativeBuildInfoResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationNativeBuildInfo(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationNativeBuildInfoResponse
      accessSessionSparkApplicationNativeBuildInfo(String name, @Nullable SessionName parent) {
    AccessSessionSparkApplicationNativeBuildInfoRequest request =
        AccessSessionSparkApplicationNativeBuildInfoRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return accessSessionSparkApplicationNativeBuildInfo(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to Native Build Information for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString();
   *   AccessSessionSparkApplicationNativeBuildInfoResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationNativeBuildInfo(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/sessions/SESSION_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Session) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationNativeBuildInfoResponse
      accessSessionSparkApplicationNativeBuildInfo(String name, String parent) {
    AccessSessionSparkApplicationNativeBuildInfoRequest request =
        AccessSessionSparkApplicationNativeBuildInfoRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .build();
    return accessSessionSparkApplicationNativeBuildInfo(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain data corresponding to Native Build Information for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationNativeBuildInfoRequest request =
   *       AccessSessionSparkApplicationNativeBuildInfoRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .build();
   *   AccessSessionSparkApplicationNativeBuildInfoResponse response =
   *       sessionControllerClient.accessSessionSparkApplicationNativeBuildInfo(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSessionSparkApplicationNativeBuildInfoResponse
      accessSessionSparkApplicationNativeBuildInfo(
          AccessSessionSparkApplicationNativeBuildInfoRequest request) {
    return accessSessionSparkApplicationNativeBuildInfoCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * accessSessionSparkApplicationNativeBuildInfo(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Obtain data corresponding to Native Build Information for a Spark Application.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   AccessSessionSparkApplicationNativeBuildInfoRequest request =
   *       AccessSessionSparkApplicationNativeBuildInfoRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationSessionApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[SESSION]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(SessionName.of("[PROJECT]", "[LOCATION]", "[SESSION]").toString())
   *           .build();
   *   ApiFuture<AccessSessionSparkApplicationNativeBuildInfoResponse> future =
   *       sessionControllerClient
   *           .accessSessionSparkApplicationNativeBuildInfoCallable()
   *           .futureCall(request);
   *   // Do something.
   *   AccessSessionSparkApplicationNativeBuildInfoResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AccessSessionSparkApplicationNativeBuildInfoRequest,
          AccessSessionSparkApplicationNativeBuildInfoResponse>
      accessSessionSparkApplicationNativeBuildInfoCallable() {
    return stub.accessSessionSparkApplicationNativeBuildInfoCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Sets the access control policy on the specified resource. Replacesany existing policy.
   *
   * <p>Can return `NOT_FOUND`, `INVALID_ARGUMENT`, and `PERMISSION_DENIED`errors.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SetIamPolicyRequest request =
   *       SetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
   *                       "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
   *                   .toString())
   *           .setPolicy(Policy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   Policy response = sessionControllerClient.setIamPolicy(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Policy setIamPolicy(SetIamPolicyRequest request) {
    return setIamPolicyCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code setIamPolicy(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link SessionControllerSettings}.
   *
   * <p>Sets the access control policy on the specified resource. Replacesany existing policy.
   *
   * <p>Can return `NOT_FOUND`, `INVALID_ARGUMENT`, and `PERMISSION_DENIED`errors.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   SetIamPolicyRequest request =
   *       SetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
   *                       "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
   *                   .toString())
   *           .setPolicy(Policy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<Policy> future = sessionControllerClient.setIamPolicyCallable().futureCall(request);
   *   // Do something.
   *   Policy response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<SetIamPolicyRequest, Policy> setIamPolicyCallable() {
    return stub.setIamPolicyCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the access control policy for a resource. Returns an empty policyif the resource exists
   * and does not have a policy set.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   GetIamPolicyRequest request =
   *       GetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
   *                       "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
   *                   .toString())
   *           .setOptions(GetPolicyOptions.newBuilder().build())
   *           .build();
   *   Policy response = sessionControllerClient.getIamPolicy(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Policy getIamPolicy(GetIamPolicyRequest request) {
    return getIamPolicyCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getIamPolicy(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link SessionControllerSettings}.
   *
   * <p>Gets the access control policy for a resource. Returns an empty policyif the resource exists
   * and does not have a policy set.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   GetIamPolicyRequest request =
   *       GetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
   *                       "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
   *                   .toString())
   *           .setOptions(GetPolicyOptions.newBuilder().build())
   *           .build();
   *   ApiFuture<Policy> future = sessionControllerClient.getIamPolicyCallable().futureCall(request);
   *   // Do something.
   *   Policy response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetIamPolicyRequest, Policy> getIamPolicyCallable() {
    return stub.getIamPolicyCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns permissions that a caller has on the specified resource. If theresource does not exist,
   * this will return an empty set ofpermissions, not a `NOT_FOUND` error.
   *
   * <p>Note: This operation is designed to be used for buildingpermission-aware UIs and
   * command-line tools, not for authorizationchecking. This operation may "fail open" without
   * warning.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   TestIamPermissionsRequest request =
   *       TestIamPermissionsRequest.newBuilder()
   *           .setResource(
   *               AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
   *                       "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
   *                   .toString())
   *           .addAllPermissions(new ArrayList<String>())
   *           .build();
   *   TestIamPermissionsResponse response = sessionControllerClient.testIamPermissions(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final TestIamPermissionsResponse testIamPermissions(TestIamPermissionsRequest request) {
    return testIamPermissionsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code testIamPermissions(...)} on
   * this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link SessionControllerSettings}.
   *
   * <p>Returns permissions that a caller has on the specified resource. If theresource does not
   * exist, this will return an empty set ofpermissions, not a `NOT_FOUND` error.
   *
   * <p>Note: This operation is designed to be used for buildingpermission-aware UIs and
   * command-line tools, not for authorizationchecking. This operation may "fail open" without
   * warning.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (SessionControllerClient sessionControllerClient = SessionControllerClient.create()) {
   *   TestIamPermissionsRequest request =
   *       TestIamPermissionsRequest.newBuilder()
   *           .setResource(
   *               AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
   *                       "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
   *                   .toString())
   *           .addAllPermissions(new ArrayList<String>())
   *           .build();
   *   ApiFuture<TestIamPermissionsResponse> future =
   *       sessionControllerClient.testIamPermissionsCallable().futureCall(request);
   *   // Do something.
   *   TestIamPermissionsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsCallable() {
    return stub.testIamPermissionsCallable();
  }

  @Override
  public final void close() {
    stub.close();
  }

  @Override
  public void shutdown() {
    stub.shutdown();
  }

  @Override
  public boolean isShutdown() {
    return stub.isShutdown();
  }

  @Override
  public boolean isTerminated() {
    return stub.isTerminated();
  }

  @Override
  public void shutdownNow() {
    stub.shutdownNow();
  }

  @Override
  public boolean awaitTermination(long duration, TimeUnit unit) throws InterruptedException {
    return stub.awaitTermination(duration, unit);
  }

  public static class ListSessionsPagedResponse
      extends AbstractPagedListResponse<
          ListSessionsRequest,
          ListSessionsResponse,
          Session,
          ListSessionsPage,
          ListSessionsFixedSizeCollection> {

    public static ApiFuture<ListSessionsPagedResponse> createAsync(
        PageContext<ListSessionsRequest, ListSessionsResponse, Session> context,
        ApiFuture<ListSessionsResponse> futureResponse) {
      ApiFuture<ListSessionsPage> futurePage =
          ListSessionsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new ListSessionsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private ListSessionsPagedResponse(ListSessionsPage page) {
      super(page, ListSessionsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListSessionsPage
      extends AbstractPage<ListSessionsRequest, ListSessionsResponse, Session, ListSessionsPage> {

    private ListSessionsPage(
        @Nullable PageContext<ListSessionsRequest, ListSessionsResponse, Session> context,
        @Nullable ListSessionsResponse response) {
      super(context, response);
    }

    private static ListSessionsPage createEmptyPage() {
      return new ListSessionsPage(null, null);
    }

    @Override
    protected ListSessionsPage createPage(
        @Nullable PageContext<ListSessionsRequest, ListSessionsResponse, Session> context,
        @Nullable ListSessionsResponse response) {
      return new ListSessionsPage(context, response);
    }

    @Override
    public ApiFuture<ListSessionsPage> createPageAsync(
        @Nullable PageContext<ListSessionsRequest, ListSessionsResponse, Session> context,
        ApiFuture<ListSessionsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListSessionsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListSessionsRequest,
          ListSessionsResponse,
          Session,
          ListSessionsPage,
          ListSessionsFixedSizeCollection> {

    private ListSessionsFixedSizeCollection(
        @Nullable List<ListSessionsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListSessionsFixedSizeCollection createEmptyCollection() {
      return new ListSessionsFixedSizeCollection(null, 0);
    }

    @Override
    protected ListSessionsFixedSizeCollection createCollection(
        @Nullable List<ListSessionsPage> pages, int collectionSize) {
      return new ListSessionsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchSessionSparkApplicationsPagedResponse
      extends AbstractPagedListResponse<
          SearchSessionSparkApplicationsRequest,
          SearchSessionSparkApplicationsResponse,
          SparkApplication,
          SearchSessionSparkApplicationsPage,
          SearchSessionSparkApplicationsFixedSizeCollection> {

    public static ApiFuture<SearchSessionSparkApplicationsPagedResponse> createAsync(
        PageContext<
                SearchSessionSparkApplicationsRequest,
                SearchSessionSparkApplicationsResponse,
                SparkApplication>
            context,
        ApiFuture<SearchSessionSparkApplicationsResponse> futureResponse) {
      ApiFuture<SearchSessionSparkApplicationsPage> futurePage =
          SearchSessionSparkApplicationsPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSessionSparkApplicationsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSessionSparkApplicationsPagedResponse(SearchSessionSparkApplicationsPage page) {
      super(page, SearchSessionSparkApplicationsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchSessionSparkApplicationsPage
      extends AbstractPage<
          SearchSessionSparkApplicationsRequest,
          SearchSessionSparkApplicationsResponse,
          SparkApplication,
          SearchSessionSparkApplicationsPage> {

    private SearchSessionSparkApplicationsPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationsRequest,
                SearchSessionSparkApplicationsResponse,
                SparkApplication>
            context,
        @Nullable SearchSessionSparkApplicationsResponse response) {
      super(context, response);
    }

    private static SearchSessionSparkApplicationsPage createEmptyPage() {
      return new SearchSessionSparkApplicationsPage(null, null);
    }

    @Override
    protected SearchSessionSparkApplicationsPage createPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationsRequest,
                SearchSessionSparkApplicationsResponse,
                SparkApplication>
            context,
        @Nullable SearchSessionSparkApplicationsResponse response) {
      return new SearchSessionSparkApplicationsPage(context, response);
    }

    @Override
    public ApiFuture<SearchSessionSparkApplicationsPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationsRequest,
                SearchSessionSparkApplicationsResponse,
                SparkApplication>
            context,
        ApiFuture<SearchSessionSparkApplicationsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSessionSparkApplicationsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSessionSparkApplicationsRequest,
          SearchSessionSparkApplicationsResponse,
          SparkApplication,
          SearchSessionSparkApplicationsPage,
          SearchSessionSparkApplicationsFixedSizeCollection> {

    private SearchSessionSparkApplicationsFixedSizeCollection(
        @Nullable List<SearchSessionSparkApplicationsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSessionSparkApplicationsFixedSizeCollection createEmptyCollection() {
      return new SearchSessionSparkApplicationsFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSessionSparkApplicationsFixedSizeCollection createCollection(
        @Nullable List<SearchSessionSparkApplicationsPage> pages, int collectionSize) {
      return new SearchSessionSparkApplicationsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchSessionSparkApplicationJobsPagedResponse
      extends AbstractPagedListResponse<
          SearchSessionSparkApplicationJobsRequest,
          SearchSessionSparkApplicationJobsResponse,
          JobData,
          SearchSessionSparkApplicationJobsPage,
          SearchSessionSparkApplicationJobsFixedSizeCollection> {

    public static ApiFuture<SearchSessionSparkApplicationJobsPagedResponse> createAsync(
        PageContext<
                SearchSessionSparkApplicationJobsRequest,
                SearchSessionSparkApplicationJobsResponse,
                JobData>
            context,
        ApiFuture<SearchSessionSparkApplicationJobsResponse> futureResponse) {
      ApiFuture<SearchSessionSparkApplicationJobsPage> futurePage =
          SearchSessionSparkApplicationJobsPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSessionSparkApplicationJobsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSessionSparkApplicationJobsPagedResponse(
        SearchSessionSparkApplicationJobsPage page) {
      super(page, SearchSessionSparkApplicationJobsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchSessionSparkApplicationJobsPage
      extends AbstractPage<
          SearchSessionSparkApplicationJobsRequest,
          SearchSessionSparkApplicationJobsResponse,
          JobData,
          SearchSessionSparkApplicationJobsPage> {

    private SearchSessionSparkApplicationJobsPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationJobsRequest,
                SearchSessionSparkApplicationJobsResponse,
                JobData>
            context,
        @Nullable SearchSessionSparkApplicationJobsResponse response) {
      super(context, response);
    }

    private static SearchSessionSparkApplicationJobsPage createEmptyPage() {
      return new SearchSessionSparkApplicationJobsPage(null, null);
    }

    @Override
    protected SearchSessionSparkApplicationJobsPage createPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationJobsRequest,
                SearchSessionSparkApplicationJobsResponse,
                JobData>
            context,
        @Nullable SearchSessionSparkApplicationJobsResponse response) {
      return new SearchSessionSparkApplicationJobsPage(context, response);
    }

    @Override
    public ApiFuture<SearchSessionSparkApplicationJobsPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationJobsRequest,
                SearchSessionSparkApplicationJobsResponse,
                JobData>
            context,
        ApiFuture<SearchSessionSparkApplicationJobsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSessionSparkApplicationJobsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSessionSparkApplicationJobsRequest,
          SearchSessionSparkApplicationJobsResponse,
          JobData,
          SearchSessionSparkApplicationJobsPage,
          SearchSessionSparkApplicationJobsFixedSizeCollection> {

    private SearchSessionSparkApplicationJobsFixedSizeCollection(
        @Nullable List<SearchSessionSparkApplicationJobsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSessionSparkApplicationJobsFixedSizeCollection createEmptyCollection() {
      return new SearchSessionSparkApplicationJobsFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSessionSparkApplicationJobsFixedSizeCollection createCollection(
        @Nullable List<SearchSessionSparkApplicationJobsPage> pages, int collectionSize) {
      return new SearchSessionSparkApplicationJobsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchSessionSparkApplicationStagesPagedResponse
      extends AbstractPagedListResponse<
          SearchSessionSparkApplicationStagesRequest,
          SearchSessionSparkApplicationStagesResponse,
          StageData,
          SearchSessionSparkApplicationStagesPage,
          SearchSessionSparkApplicationStagesFixedSizeCollection> {

    public static ApiFuture<SearchSessionSparkApplicationStagesPagedResponse> createAsync(
        PageContext<
                SearchSessionSparkApplicationStagesRequest,
                SearchSessionSparkApplicationStagesResponse,
                StageData>
            context,
        ApiFuture<SearchSessionSparkApplicationStagesResponse> futureResponse) {
      ApiFuture<SearchSessionSparkApplicationStagesPage> futurePage =
          SearchSessionSparkApplicationStagesPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSessionSparkApplicationStagesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSessionSparkApplicationStagesPagedResponse(
        SearchSessionSparkApplicationStagesPage page) {
      super(page, SearchSessionSparkApplicationStagesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchSessionSparkApplicationStagesPage
      extends AbstractPage<
          SearchSessionSparkApplicationStagesRequest,
          SearchSessionSparkApplicationStagesResponse,
          StageData,
          SearchSessionSparkApplicationStagesPage> {

    private SearchSessionSparkApplicationStagesPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationStagesRequest,
                SearchSessionSparkApplicationStagesResponse,
                StageData>
            context,
        @Nullable SearchSessionSparkApplicationStagesResponse response) {
      super(context, response);
    }

    private static SearchSessionSparkApplicationStagesPage createEmptyPage() {
      return new SearchSessionSparkApplicationStagesPage(null, null);
    }

    @Override
    protected SearchSessionSparkApplicationStagesPage createPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationStagesRequest,
                SearchSessionSparkApplicationStagesResponse,
                StageData>
            context,
        @Nullable SearchSessionSparkApplicationStagesResponse response) {
      return new SearchSessionSparkApplicationStagesPage(context, response);
    }

    @Override
    public ApiFuture<SearchSessionSparkApplicationStagesPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationStagesRequest,
                SearchSessionSparkApplicationStagesResponse,
                StageData>
            context,
        ApiFuture<SearchSessionSparkApplicationStagesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSessionSparkApplicationStagesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSessionSparkApplicationStagesRequest,
          SearchSessionSparkApplicationStagesResponse,
          StageData,
          SearchSessionSparkApplicationStagesPage,
          SearchSessionSparkApplicationStagesFixedSizeCollection> {

    private SearchSessionSparkApplicationStagesFixedSizeCollection(
        @Nullable List<SearchSessionSparkApplicationStagesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSessionSparkApplicationStagesFixedSizeCollection createEmptyCollection() {
      return new SearchSessionSparkApplicationStagesFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSessionSparkApplicationStagesFixedSizeCollection createCollection(
        @Nullable List<SearchSessionSparkApplicationStagesPage> pages, int collectionSize) {
      return new SearchSessionSparkApplicationStagesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchSessionSparkApplicationStageAttemptsPagedResponse
      extends AbstractPagedListResponse<
          SearchSessionSparkApplicationStageAttemptsRequest,
          SearchSessionSparkApplicationStageAttemptsResponse,
          StageData,
          SearchSessionSparkApplicationStageAttemptsPage,
          SearchSessionSparkApplicationStageAttemptsFixedSizeCollection> {

    public static ApiFuture<SearchSessionSparkApplicationStageAttemptsPagedResponse> createAsync(
        PageContext<
                SearchSessionSparkApplicationStageAttemptsRequest,
                SearchSessionSparkApplicationStageAttemptsResponse,
                StageData>
            context,
        ApiFuture<SearchSessionSparkApplicationStageAttemptsResponse> futureResponse) {
      ApiFuture<SearchSessionSparkApplicationStageAttemptsPage> futurePage =
          SearchSessionSparkApplicationStageAttemptsPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSessionSparkApplicationStageAttemptsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSessionSparkApplicationStageAttemptsPagedResponse(
        SearchSessionSparkApplicationStageAttemptsPage page) {
      super(
          page,
          SearchSessionSparkApplicationStageAttemptsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchSessionSparkApplicationStageAttemptsPage
      extends AbstractPage<
          SearchSessionSparkApplicationStageAttemptsRequest,
          SearchSessionSparkApplicationStageAttemptsResponse,
          StageData,
          SearchSessionSparkApplicationStageAttemptsPage> {

    private SearchSessionSparkApplicationStageAttemptsPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationStageAttemptsRequest,
                SearchSessionSparkApplicationStageAttemptsResponse,
                StageData>
            context,
        @Nullable SearchSessionSparkApplicationStageAttemptsResponse response) {
      super(context, response);
    }

    private static SearchSessionSparkApplicationStageAttemptsPage createEmptyPage() {
      return new SearchSessionSparkApplicationStageAttemptsPage(null, null);
    }

    @Override
    protected SearchSessionSparkApplicationStageAttemptsPage createPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationStageAttemptsRequest,
                SearchSessionSparkApplicationStageAttemptsResponse,
                StageData>
            context,
        @Nullable SearchSessionSparkApplicationStageAttemptsResponse response) {
      return new SearchSessionSparkApplicationStageAttemptsPage(context, response);
    }

    @Override
    public ApiFuture<SearchSessionSparkApplicationStageAttemptsPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationStageAttemptsRequest,
                SearchSessionSparkApplicationStageAttemptsResponse,
                StageData>
            context,
        ApiFuture<SearchSessionSparkApplicationStageAttemptsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSessionSparkApplicationStageAttemptsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSessionSparkApplicationStageAttemptsRequest,
          SearchSessionSparkApplicationStageAttemptsResponse,
          StageData,
          SearchSessionSparkApplicationStageAttemptsPage,
          SearchSessionSparkApplicationStageAttemptsFixedSizeCollection> {

    private SearchSessionSparkApplicationStageAttemptsFixedSizeCollection(
        @Nullable List<SearchSessionSparkApplicationStageAttemptsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSessionSparkApplicationStageAttemptsFixedSizeCollection
        createEmptyCollection() {
      return new SearchSessionSparkApplicationStageAttemptsFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSessionSparkApplicationStageAttemptsFixedSizeCollection createCollection(
        @Nullable List<SearchSessionSparkApplicationStageAttemptsPage> pages, int collectionSize) {
      return new SearchSessionSparkApplicationStageAttemptsFixedSizeCollection(
          pages, collectionSize);
    }
  }

  public static class SearchSessionSparkApplicationStageAttemptTasksPagedResponse
      extends AbstractPagedListResponse<
          SearchSessionSparkApplicationStageAttemptTasksRequest,
          SearchSessionSparkApplicationStageAttemptTasksResponse,
          TaskData,
          SearchSessionSparkApplicationStageAttemptTasksPage,
          SearchSessionSparkApplicationStageAttemptTasksFixedSizeCollection> {

    public static ApiFuture<SearchSessionSparkApplicationStageAttemptTasksPagedResponse>
        createAsync(
            PageContext<
                    SearchSessionSparkApplicationStageAttemptTasksRequest,
                    SearchSessionSparkApplicationStageAttemptTasksResponse,
                    TaskData>
                context,
            ApiFuture<SearchSessionSparkApplicationStageAttemptTasksResponse> futureResponse) {
      ApiFuture<SearchSessionSparkApplicationStageAttemptTasksPage> futurePage =
          SearchSessionSparkApplicationStageAttemptTasksPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSessionSparkApplicationStageAttemptTasksPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSessionSparkApplicationStageAttemptTasksPagedResponse(
        SearchSessionSparkApplicationStageAttemptTasksPage page) {
      super(
          page,
          SearchSessionSparkApplicationStageAttemptTasksFixedSizeCollection
              .createEmptyCollection());
    }
  }

  public static class SearchSessionSparkApplicationStageAttemptTasksPage
      extends AbstractPage<
          SearchSessionSparkApplicationStageAttemptTasksRequest,
          SearchSessionSparkApplicationStageAttemptTasksResponse,
          TaskData,
          SearchSessionSparkApplicationStageAttemptTasksPage> {

    private SearchSessionSparkApplicationStageAttemptTasksPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationStageAttemptTasksRequest,
                SearchSessionSparkApplicationStageAttemptTasksResponse,
                TaskData>
            context,
        @Nullable SearchSessionSparkApplicationStageAttemptTasksResponse response) {
      super(context, response);
    }

    private static SearchSessionSparkApplicationStageAttemptTasksPage createEmptyPage() {
      return new SearchSessionSparkApplicationStageAttemptTasksPage(null, null);
    }

    @Override
    protected SearchSessionSparkApplicationStageAttemptTasksPage createPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationStageAttemptTasksRequest,
                SearchSessionSparkApplicationStageAttemptTasksResponse,
                TaskData>
            context,
        @Nullable SearchSessionSparkApplicationStageAttemptTasksResponse response) {
      return new SearchSessionSparkApplicationStageAttemptTasksPage(context, response);
    }

    @Override
    public ApiFuture<SearchSessionSparkApplicationStageAttemptTasksPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationStageAttemptTasksRequest,
                SearchSessionSparkApplicationStageAttemptTasksResponse,
                TaskData>
            context,
        ApiFuture<SearchSessionSparkApplicationStageAttemptTasksResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSessionSparkApplicationStageAttemptTasksFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSessionSparkApplicationStageAttemptTasksRequest,
          SearchSessionSparkApplicationStageAttemptTasksResponse,
          TaskData,
          SearchSessionSparkApplicationStageAttemptTasksPage,
          SearchSessionSparkApplicationStageAttemptTasksFixedSizeCollection> {

    private SearchSessionSparkApplicationStageAttemptTasksFixedSizeCollection(
        @Nullable List<SearchSessionSparkApplicationStageAttemptTasksPage> pages,
        int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSessionSparkApplicationStageAttemptTasksFixedSizeCollection
        createEmptyCollection() {
      return new SearchSessionSparkApplicationStageAttemptTasksFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSessionSparkApplicationStageAttemptTasksFixedSizeCollection createCollection(
        @Nullable List<SearchSessionSparkApplicationStageAttemptTasksPage> pages,
        int collectionSize) {
      return new SearchSessionSparkApplicationStageAttemptTasksFixedSizeCollection(
          pages, collectionSize);
    }
  }

  public static class SearchSessionSparkApplicationExecutorsPagedResponse
      extends AbstractPagedListResponse<
          SearchSessionSparkApplicationExecutorsRequest,
          SearchSessionSparkApplicationExecutorsResponse,
          ExecutorSummary,
          SearchSessionSparkApplicationExecutorsPage,
          SearchSessionSparkApplicationExecutorsFixedSizeCollection> {

    public static ApiFuture<SearchSessionSparkApplicationExecutorsPagedResponse> createAsync(
        PageContext<
                SearchSessionSparkApplicationExecutorsRequest,
                SearchSessionSparkApplicationExecutorsResponse,
                ExecutorSummary>
            context,
        ApiFuture<SearchSessionSparkApplicationExecutorsResponse> futureResponse) {
      ApiFuture<SearchSessionSparkApplicationExecutorsPage> futurePage =
          SearchSessionSparkApplicationExecutorsPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSessionSparkApplicationExecutorsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSessionSparkApplicationExecutorsPagedResponse(
        SearchSessionSparkApplicationExecutorsPage page) {
      super(
          page, SearchSessionSparkApplicationExecutorsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchSessionSparkApplicationExecutorsPage
      extends AbstractPage<
          SearchSessionSparkApplicationExecutorsRequest,
          SearchSessionSparkApplicationExecutorsResponse,
          ExecutorSummary,
          SearchSessionSparkApplicationExecutorsPage> {

    private SearchSessionSparkApplicationExecutorsPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationExecutorsRequest,
                SearchSessionSparkApplicationExecutorsResponse,
                ExecutorSummary>
            context,
        @Nullable SearchSessionSparkApplicationExecutorsResponse response) {
      super(context, response);
    }

    private static SearchSessionSparkApplicationExecutorsPage createEmptyPage() {
      return new SearchSessionSparkApplicationExecutorsPage(null, null);
    }

    @Override
    protected SearchSessionSparkApplicationExecutorsPage createPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationExecutorsRequest,
                SearchSessionSparkApplicationExecutorsResponse,
                ExecutorSummary>
            context,
        @Nullable SearchSessionSparkApplicationExecutorsResponse response) {
      return new SearchSessionSparkApplicationExecutorsPage(context, response);
    }

    @Override
    public ApiFuture<SearchSessionSparkApplicationExecutorsPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationExecutorsRequest,
                SearchSessionSparkApplicationExecutorsResponse,
                ExecutorSummary>
            context,
        ApiFuture<SearchSessionSparkApplicationExecutorsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSessionSparkApplicationExecutorsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSessionSparkApplicationExecutorsRequest,
          SearchSessionSparkApplicationExecutorsResponse,
          ExecutorSummary,
          SearchSessionSparkApplicationExecutorsPage,
          SearchSessionSparkApplicationExecutorsFixedSizeCollection> {

    private SearchSessionSparkApplicationExecutorsFixedSizeCollection(
        @Nullable List<SearchSessionSparkApplicationExecutorsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSessionSparkApplicationExecutorsFixedSizeCollection
        createEmptyCollection() {
      return new SearchSessionSparkApplicationExecutorsFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSessionSparkApplicationExecutorsFixedSizeCollection createCollection(
        @Nullable List<SearchSessionSparkApplicationExecutorsPage> pages, int collectionSize) {
      return new SearchSessionSparkApplicationExecutorsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchSessionSparkApplicationExecutorStageSummaryPagedResponse
      extends AbstractPagedListResponse<
          SearchSessionSparkApplicationExecutorStageSummaryRequest,
          SearchSessionSparkApplicationExecutorStageSummaryResponse,
          ExecutorStageSummary,
          SearchSessionSparkApplicationExecutorStageSummaryPage,
          SearchSessionSparkApplicationExecutorStageSummaryFixedSizeCollection> {

    public static ApiFuture<SearchSessionSparkApplicationExecutorStageSummaryPagedResponse>
        createAsync(
            PageContext<
                    SearchSessionSparkApplicationExecutorStageSummaryRequest,
                    SearchSessionSparkApplicationExecutorStageSummaryResponse,
                    ExecutorStageSummary>
                context,
            ApiFuture<SearchSessionSparkApplicationExecutorStageSummaryResponse> futureResponse) {
      ApiFuture<SearchSessionSparkApplicationExecutorStageSummaryPage> futurePage =
          SearchSessionSparkApplicationExecutorStageSummaryPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSessionSparkApplicationExecutorStageSummaryPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSessionSparkApplicationExecutorStageSummaryPagedResponse(
        SearchSessionSparkApplicationExecutorStageSummaryPage page) {
      super(
          page,
          SearchSessionSparkApplicationExecutorStageSummaryFixedSizeCollection
              .createEmptyCollection());
    }
  }

  public static class SearchSessionSparkApplicationExecutorStageSummaryPage
      extends AbstractPage<
          SearchSessionSparkApplicationExecutorStageSummaryRequest,
          SearchSessionSparkApplicationExecutorStageSummaryResponse,
          ExecutorStageSummary,
          SearchSessionSparkApplicationExecutorStageSummaryPage> {

    private SearchSessionSparkApplicationExecutorStageSummaryPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationExecutorStageSummaryRequest,
                SearchSessionSparkApplicationExecutorStageSummaryResponse,
                ExecutorStageSummary>
            context,
        @Nullable SearchSessionSparkApplicationExecutorStageSummaryResponse response) {
      super(context, response);
    }

    private static SearchSessionSparkApplicationExecutorStageSummaryPage createEmptyPage() {
      return new SearchSessionSparkApplicationExecutorStageSummaryPage(null, null);
    }

    @Override
    protected SearchSessionSparkApplicationExecutorStageSummaryPage createPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationExecutorStageSummaryRequest,
                SearchSessionSparkApplicationExecutorStageSummaryResponse,
                ExecutorStageSummary>
            context,
        @Nullable SearchSessionSparkApplicationExecutorStageSummaryResponse response) {
      return new SearchSessionSparkApplicationExecutorStageSummaryPage(context, response);
    }

    @Override
    public ApiFuture<SearchSessionSparkApplicationExecutorStageSummaryPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationExecutorStageSummaryRequest,
                SearchSessionSparkApplicationExecutorStageSummaryResponse,
                ExecutorStageSummary>
            context,
        ApiFuture<SearchSessionSparkApplicationExecutorStageSummaryResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSessionSparkApplicationExecutorStageSummaryFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSessionSparkApplicationExecutorStageSummaryRequest,
          SearchSessionSparkApplicationExecutorStageSummaryResponse,
          ExecutorStageSummary,
          SearchSessionSparkApplicationExecutorStageSummaryPage,
          SearchSessionSparkApplicationExecutorStageSummaryFixedSizeCollection> {

    private SearchSessionSparkApplicationExecutorStageSummaryFixedSizeCollection(
        @Nullable List<SearchSessionSparkApplicationExecutorStageSummaryPage> pages,
        int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSessionSparkApplicationExecutorStageSummaryFixedSizeCollection
        createEmptyCollection() {
      return new SearchSessionSparkApplicationExecutorStageSummaryFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSessionSparkApplicationExecutorStageSummaryFixedSizeCollection createCollection(
        @Nullable List<SearchSessionSparkApplicationExecutorStageSummaryPage> pages,
        int collectionSize) {
      return new SearchSessionSparkApplicationExecutorStageSummaryFixedSizeCollection(
          pages, collectionSize);
    }
  }

  public static class SearchSessionSparkApplicationSqlQueriesPagedResponse
      extends AbstractPagedListResponse<
          SearchSessionSparkApplicationSqlQueriesRequest,
          SearchSessionSparkApplicationSqlQueriesResponse,
          SqlExecutionUiData,
          SearchSessionSparkApplicationSqlQueriesPage,
          SearchSessionSparkApplicationSqlQueriesFixedSizeCollection> {

    public static ApiFuture<SearchSessionSparkApplicationSqlQueriesPagedResponse> createAsync(
        PageContext<
                SearchSessionSparkApplicationSqlQueriesRequest,
                SearchSessionSparkApplicationSqlQueriesResponse,
                SqlExecutionUiData>
            context,
        ApiFuture<SearchSessionSparkApplicationSqlQueriesResponse> futureResponse) {
      ApiFuture<SearchSessionSparkApplicationSqlQueriesPage> futurePage =
          SearchSessionSparkApplicationSqlQueriesPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSessionSparkApplicationSqlQueriesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSessionSparkApplicationSqlQueriesPagedResponse(
        SearchSessionSparkApplicationSqlQueriesPage page) {
      super(
          page, SearchSessionSparkApplicationSqlQueriesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchSessionSparkApplicationSqlQueriesPage
      extends AbstractPage<
          SearchSessionSparkApplicationSqlQueriesRequest,
          SearchSessionSparkApplicationSqlQueriesResponse,
          SqlExecutionUiData,
          SearchSessionSparkApplicationSqlQueriesPage> {

    private SearchSessionSparkApplicationSqlQueriesPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationSqlQueriesRequest,
                SearchSessionSparkApplicationSqlQueriesResponse,
                SqlExecutionUiData>
            context,
        @Nullable SearchSessionSparkApplicationSqlQueriesResponse response) {
      super(context, response);
    }

    private static SearchSessionSparkApplicationSqlQueriesPage createEmptyPage() {
      return new SearchSessionSparkApplicationSqlQueriesPage(null, null);
    }

    @Override
    protected SearchSessionSparkApplicationSqlQueriesPage createPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationSqlQueriesRequest,
                SearchSessionSparkApplicationSqlQueriesResponse,
                SqlExecutionUiData>
            context,
        @Nullable SearchSessionSparkApplicationSqlQueriesResponse response) {
      return new SearchSessionSparkApplicationSqlQueriesPage(context, response);
    }

    @Override
    public ApiFuture<SearchSessionSparkApplicationSqlQueriesPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationSqlQueriesRequest,
                SearchSessionSparkApplicationSqlQueriesResponse,
                SqlExecutionUiData>
            context,
        ApiFuture<SearchSessionSparkApplicationSqlQueriesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSessionSparkApplicationSqlQueriesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSessionSparkApplicationSqlQueriesRequest,
          SearchSessionSparkApplicationSqlQueriesResponse,
          SqlExecutionUiData,
          SearchSessionSparkApplicationSqlQueriesPage,
          SearchSessionSparkApplicationSqlQueriesFixedSizeCollection> {

    private SearchSessionSparkApplicationSqlQueriesFixedSizeCollection(
        @Nullable List<SearchSessionSparkApplicationSqlQueriesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSessionSparkApplicationSqlQueriesFixedSizeCollection
        createEmptyCollection() {
      return new SearchSessionSparkApplicationSqlQueriesFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSessionSparkApplicationSqlQueriesFixedSizeCollection createCollection(
        @Nullable List<SearchSessionSparkApplicationSqlQueriesPage> pages, int collectionSize) {
      return new SearchSessionSparkApplicationSqlQueriesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchSessionSparkApplicationNativeSqlQueriesPagedResponse
      extends AbstractPagedListResponse<
          SearchSessionSparkApplicationNativeSqlQueriesRequest,
          SearchSessionSparkApplicationNativeSqlQueriesResponse,
          NativeSqlExecutionUiData,
          SearchSessionSparkApplicationNativeSqlQueriesPage,
          SearchSessionSparkApplicationNativeSqlQueriesFixedSizeCollection> {

    public static ApiFuture<SearchSessionSparkApplicationNativeSqlQueriesPagedResponse> createAsync(
        PageContext<
                SearchSessionSparkApplicationNativeSqlQueriesRequest,
                SearchSessionSparkApplicationNativeSqlQueriesResponse,
                NativeSqlExecutionUiData>
            context,
        ApiFuture<SearchSessionSparkApplicationNativeSqlQueriesResponse> futureResponse) {
      ApiFuture<SearchSessionSparkApplicationNativeSqlQueriesPage> futurePage =
          SearchSessionSparkApplicationNativeSqlQueriesPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSessionSparkApplicationNativeSqlQueriesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSessionSparkApplicationNativeSqlQueriesPagedResponse(
        SearchSessionSparkApplicationNativeSqlQueriesPage page) {
      super(
          page,
          SearchSessionSparkApplicationNativeSqlQueriesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchSessionSparkApplicationNativeSqlQueriesPage
      extends AbstractPage<
          SearchSessionSparkApplicationNativeSqlQueriesRequest,
          SearchSessionSparkApplicationNativeSqlQueriesResponse,
          NativeSqlExecutionUiData,
          SearchSessionSparkApplicationNativeSqlQueriesPage> {

    private SearchSessionSparkApplicationNativeSqlQueriesPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationNativeSqlQueriesRequest,
                SearchSessionSparkApplicationNativeSqlQueriesResponse,
                NativeSqlExecutionUiData>
            context,
        @Nullable SearchSessionSparkApplicationNativeSqlQueriesResponse response) {
      super(context, response);
    }

    private static SearchSessionSparkApplicationNativeSqlQueriesPage createEmptyPage() {
      return new SearchSessionSparkApplicationNativeSqlQueriesPage(null, null);
    }

    @Override
    protected SearchSessionSparkApplicationNativeSqlQueriesPage createPage(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationNativeSqlQueriesRequest,
                SearchSessionSparkApplicationNativeSqlQueriesResponse,
                NativeSqlExecutionUiData>
            context,
        @Nullable SearchSessionSparkApplicationNativeSqlQueriesResponse response) {
      return new SearchSessionSparkApplicationNativeSqlQueriesPage(context, response);
    }

    @Override
    public ApiFuture<SearchSessionSparkApplicationNativeSqlQueriesPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSessionSparkApplicationNativeSqlQueriesRequest,
                SearchSessionSparkApplicationNativeSqlQueriesResponse,
                NativeSqlExecutionUiData>
            context,
        ApiFuture<SearchSessionSparkApplicationNativeSqlQueriesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSessionSparkApplicationNativeSqlQueriesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSessionSparkApplicationNativeSqlQueriesRequest,
          SearchSessionSparkApplicationNativeSqlQueriesResponse,
          NativeSqlExecutionUiData,
          SearchSessionSparkApplicationNativeSqlQueriesPage,
          SearchSessionSparkApplicationNativeSqlQueriesFixedSizeCollection> {

    private SearchSessionSparkApplicationNativeSqlQueriesFixedSizeCollection(
        @Nullable List<SearchSessionSparkApplicationNativeSqlQueriesPage> pages,
        int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSessionSparkApplicationNativeSqlQueriesFixedSizeCollection
        createEmptyCollection() {
      return new SearchSessionSparkApplicationNativeSqlQueriesFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSessionSparkApplicationNativeSqlQueriesFixedSizeCollection createCollection(
        @Nullable List<SearchSessionSparkApplicationNativeSqlQueriesPage> pages,
        int collectionSize) {
      return new SearchSessionSparkApplicationNativeSqlQueriesFixedSizeCollection(
          pages, collectionSize);
    }
  }
}
