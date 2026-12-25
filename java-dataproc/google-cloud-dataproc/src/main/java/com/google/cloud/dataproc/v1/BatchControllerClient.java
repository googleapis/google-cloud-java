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
import com.google.cloud.dataproc.v1.stub.BatchControllerStub;
import com.google.cloud.dataproc.v1.stub.BatchControllerStubSettings;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.iam.v1.GetIamPolicyRequest;
import com.google.iam.v1.Policy;
import com.google.iam.v1.SetIamPolicyRequest;
import com.google.iam.v1.TestIamPermissionsRequest;
import com.google.iam.v1.TestIamPermissionsResponse;
import com.google.longrunning.Operation;
import com.google.protobuf.Empty;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Service Description: The BatchController provides methods to manage batch workloads.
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
 * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
 *   BatchName name = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
 *   Batch response = batchControllerClient.getBatch(name);
 * }
 * }</pre>
 *
 * <p>Note: close() needs to be called on the BatchControllerClient object to clean up resources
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
 *      <td><p> CreateBatch</td>
 *      <td><p> Creates a batch workload that executes asynchronously.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> createBatchAsync(CreateBatchRequest request)
 *      </ul>
 *      <p>Methods that return long-running operations have "Async" method variants that return <a href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>, which is used to track polling of the service.</p>
 *      <ul>
 *           <li><p> createBatchAsync(LocationName parent, Batch batch, String batchId)
 *           <li><p> createBatchAsync(String parent, Batch batch, String batchId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> createBatchOperationCallable()
 *           <li><p> createBatchCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> GetBatch</td>
 *      <td><p> Gets the batch workload resource representation.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> getBatch(GetBatchRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> getBatch(BatchName name)
 *           <li><p> getBatch(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> getBatchCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> ListBatches</td>
 *      <td><p> Lists batch workloads.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> listBatches(ListBatchesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> listBatches(LocationName parent)
 *           <li><p> listBatches(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> listBatchesPagedCallable()
 *           <li><p> listBatchesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> DeleteBatch</td>
 *      <td><p> Deletes the batch workload resource. If the batch is not in a `CANCELLED`, `SUCCEEDED` or `FAILED` [`State`][google.cloud.dataproc.v1.Batch.State], the delete operation fails and the response returns `FAILED_PRECONDITION`.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> deleteBatch(DeleteBatchRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> deleteBatch(BatchName name)
 *           <li><p> deleteBatch(String name)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> deleteBatchCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSparkApplications</td>
 *      <td><p> Obtain high level information and list of Spark Applications corresponding to a batch</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSparkApplications(SearchSparkApplicationsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSparkApplications(BatchName parent)
 *           <li><p> searchSparkApplications(String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationsPagedCallable()
 *           <li><p> searchSparkApplicationsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSparkApplication</td>
 *      <td><p> Obtain high level information corresponding to a single Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSparkApplication(AccessSparkApplicationRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSparkApplication(SparkApplicationName name, BatchName parent)
 *           <li><p> accessSparkApplication(SparkApplicationName name, String parent)
 *           <li><p> accessSparkApplication(String name, BatchName parent)
 *           <li><p> accessSparkApplication(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSparkApplicationJobs</td>
 *      <td><p> Obtain list of spark jobs corresponding to a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationJobs(SearchSparkApplicationJobsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationJobs(SparkApplicationName name, BatchName parent)
 *           <li><p> searchSparkApplicationJobs(SparkApplicationName name, String parent)
 *           <li><p> searchSparkApplicationJobs(String name, BatchName parent)
 *           <li><p> searchSparkApplicationJobs(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationJobsPagedCallable()
 *           <li><p> searchSparkApplicationJobsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSparkApplicationJob</td>
 *      <td><p> Obtain data corresponding to a spark job for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationJob(AccessSparkApplicationJobRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationJob(SparkApplicationName name, BatchName parent, long jobId)
 *           <li><p> accessSparkApplicationJob(SparkApplicationName name, String parent, long jobId)
 *           <li><p> accessSparkApplicationJob(String name, BatchName parent, long jobId)
 *           <li><p> accessSparkApplicationJob(String name, String parent, long jobId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationJobCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSparkApplicationStages</td>
 *      <td><p> Obtain data corresponding to stages for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationStages(SearchSparkApplicationStagesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationStages(SparkApplicationName name, BatchName parent)
 *           <li><p> searchSparkApplicationStages(SparkApplicationName name, String parent)
 *           <li><p> searchSparkApplicationStages(String name, BatchName parent)
 *           <li><p> searchSparkApplicationStages(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationStagesPagedCallable()
 *           <li><p> searchSparkApplicationStagesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSparkApplicationStageAttempts</td>
 *      <td><p> Obtain data corresponding to a spark stage attempts for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationStageAttempts(SearchSparkApplicationStageAttemptsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationStageAttempts(SparkApplicationName name, BatchName parent, long stageId)
 *           <li><p> searchSparkApplicationStageAttempts(SparkApplicationName name, String parent, long stageId)
 *           <li><p> searchSparkApplicationStageAttempts(String name, BatchName parent, long stageId)
 *           <li><p> searchSparkApplicationStageAttempts(String name, String parent, long stageId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationStageAttemptsPagedCallable()
 *           <li><p> searchSparkApplicationStageAttemptsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSparkApplicationStageAttempt</td>
 *      <td><p> Obtain data corresponding to a spark stage attempt for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationStageAttempt(AccessSparkApplicationStageAttemptRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationStageAttempt(SparkApplicationName name, BatchName parent, long stageId, int stageAttemptId)
 *           <li><p> accessSparkApplicationStageAttempt(SparkApplicationName name, String parent, long stageId, int stageAttemptId)
 *           <li><p> accessSparkApplicationStageAttempt(String name, BatchName parent, long stageId, int stageAttemptId)
 *           <li><p> accessSparkApplicationStageAttempt(String name, String parent, long stageId, int stageAttemptId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationStageAttemptCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSparkApplicationStageAttemptTasks</td>
 *      <td><p> Obtain data corresponding to tasks for a spark stage attempt for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationStageAttemptTasks(SearchSparkApplicationStageAttemptTasksRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationStageAttemptTasks(SparkApplicationName name, BatchName parent, long stageId, int stageAttemptId)
 *           <li><p> searchSparkApplicationStageAttemptTasks(SparkApplicationName name, String parent, long stageId, int stageAttemptId)
 *           <li><p> searchSparkApplicationStageAttemptTasks(String name, BatchName parent, long stageId, int stageAttemptId)
 *           <li><p> searchSparkApplicationStageAttemptTasks(String name, String parent, long stageId, int stageAttemptId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationStageAttemptTasksPagedCallable()
 *           <li><p> searchSparkApplicationStageAttemptTasksCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSparkApplicationExecutors</td>
 *      <td><p> Obtain data corresponding to executors for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationExecutors(SearchSparkApplicationExecutorsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationExecutors(SparkApplicationName name, BatchName parent)
 *           <li><p> searchSparkApplicationExecutors(SparkApplicationName name, String parent)
 *           <li><p> searchSparkApplicationExecutors(String name, BatchName parent)
 *           <li><p> searchSparkApplicationExecutors(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationExecutorsPagedCallable()
 *           <li><p> searchSparkApplicationExecutorsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSparkApplicationExecutorStageSummary</td>
 *      <td><p> Obtain executor summary with respect to a spark stage attempt.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationExecutorStageSummary(SearchSparkApplicationExecutorStageSummaryRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationExecutorStageSummary(SparkApplicationName name, BatchName parent, long stageId, int stageAttemptId)
 *           <li><p> searchSparkApplicationExecutorStageSummary(SparkApplicationName name, String parent, long stageId, int stageAttemptId)
 *           <li><p> searchSparkApplicationExecutorStageSummary(String name, BatchName parent, long stageId, int stageAttemptId)
 *           <li><p> searchSparkApplicationExecutorStageSummary(String name, String parent, long stageId, int stageAttemptId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationExecutorStageSummaryPagedCallable()
 *           <li><p> searchSparkApplicationExecutorStageSummaryCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSparkApplicationSqlQueries</td>
 *      <td><p> Obtain data corresponding to SQL Queries for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationSqlQueries(SearchSparkApplicationSqlQueriesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationSqlQueries(SparkApplicationName name, BatchName parent)
 *           <li><p> searchSparkApplicationSqlQueries(SparkApplicationName name, String parent)
 *           <li><p> searchSparkApplicationSqlQueries(String name, BatchName parent)
 *           <li><p> searchSparkApplicationSqlQueries(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationSqlQueriesPagedCallable()
 *           <li><p> searchSparkApplicationSqlQueriesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSparkApplicationSqlQuery</td>
 *      <td><p> Obtain data corresponding to a particular SQL Query for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationSqlQuery(AccessSparkApplicationSqlQueryRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationSqlQuery(SparkApplicationName name, BatchName parent, long executionId)
 *           <li><p> accessSparkApplicationSqlQuery(SparkApplicationName name, String parent, long executionId)
 *           <li><p> accessSparkApplicationSqlQuery(String name, BatchName parent, long executionId)
 *           <li><p> accessSparkApplicationSqlQuery(String name, String parent, long executionId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationSqlQueryCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSparkApplicationSqlSparkPlanGraph</td>
 *      <td><p> Obtain Spark Plan Graph for a Spark Application SQL execution. Limits the number of clusters returned as part of the graph to 10000.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationSqlSparkPlanGraph(AccessSparkApplicationSqlSparkPlanGraphRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationSqlSparkPlanGraph(SparkApplicationName name, BatchName parent, long executionId)
 *           <li><p> accessSparkApplicationSqlSparkPlanGraph(SparkApplicationName name, String parent, long executionId)
 *           <li><p> accessSparkApplicationSqlSparkPlanGraph(String name, BatchName parent, long executionId)
 *           <li><p> accessSparkApplicationSqlSparkPlanGraph(String name, String parent, long executionId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationSqlSparkPlanGraphCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSparkApplicationStageRddOperationGraph</td>
 *      <td><p> Obtain RDD operation graph for a Spark Application Stage. Limits the number of clusters returned as part of the graph to 10000.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationStageRddOperationGraph(AccessSparkApplicationStageRddOperationGraphRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationStageRddOperationGraph(SparkApplicationName name, BatchName parent, long stageId)
 *           <li><p> accessSparkApplicationStageRddOperationGraph(SparkApplicationName name, String parent, long stageId)
 *           <li><p> accessSparkApplicationStageRddOperationGraph(String name, BatchName parent, long stageId)
 *           <li><p> accessSparkApplicationStageRddOperationGraph(String name, String parent, long stageId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationStageRddOperationGraphCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSparkApplicationEnvironmentInfo</td>
 *      <td><p> Obtain environment details for a Spark Application</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationEnvironmentInfo(AccessSparkApplicationEnvironmentInfoRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationEnvironmentInfo(SparkApplicationName name, BatchName parent)
 *           <li><p> accessSparkApplicationEnvironmentInfo(SparkApplicationName name, String parent)
 *           <li><p> accessSparkApplicationEnvironmentInfo(String name, BatchName parent)
 *           <li><p> accessSparkApplicationEnvironmentInfo(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationEnvironmentInfoCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SummarizeSparkApplicationJobs</td>
 *      <td><p> Obtain summary of Jobs for a Spark Application</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> summarizeSparkApplicationJobs(SummarizeSparkApplicationJobsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> summarizeSparkApplicationJobs(SparkApplicationName name, BatchName parent)
 *           <li><p> summarizeSparkApplicationJobs(SparkApplicationName name, String parent)
 *           <li><p> summarizeSparkApplicationJobs(String name, BatchName parent)
 *           <li><p> summarizeSparkApplicationJobs(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> summarizeSparkApplicationJobsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SummarizeSparkApplicationStages</td>
 *      <td><p> Obtain summary of Stages for a Spark Application</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> summarizeSparkApplicationStages(SummarizeSparkApplicationStagesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> summarizeSparkApplicationStages(SparkApplicationName name, BatchName parent)
 *           <li><p> summarizeSparkApplicationStages(SparkApplicationName name, String parent)
 *           <li><p> summarizeSparkApplicationStages(String name, BatchName parent)
 *           <li><p> summarizeSparkApplicationStages(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> summarizeSparkApplicationStagesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SummarizeSparkApplicationStageAttemptTasks</td>
 *      <td><p> Obtain summary of Tasks for a Spark Application Stage Attempt</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> summarizeSparkApplicationStageAttemptTasks(SummarizeSparkApplicationStageAttemptTasksRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> summarizeSparkApplicationStageAttemptTasks(SparkApplicationName name, BatchName parent, long stageId, int stageAttemptId)
 *           <li><p> summarizeSparkApplicationStageAttemptTasks(SparkApplicationName name, String parent, long stageId, int stageAttemptId)
 *           <li><p> summarizeSparkApplicationStageAttemptTasks(String name, BatchName parent, long stageId, int stageAttemptId)
 *           <li><p> summarizeSparkApplicationStageAttemptTasks(String name, String parent, long stageId, int stageAttemptId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> summarizeSparkApplicationStageAttemptTasksCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SummarizeSparkApplicationExecutors</td>
 *      <td><p> Obtain summary of Executor Summary for a Spark Application</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> summarizeSparkApplicationExecutors(SummarizeSparkApplicationExecutorsRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> summarizeSparkApplicationExecutors(SparkApplicationName name, BatchName parent)
 *           <li><p> summarizeSparkApplicationExecutors(SparkApplicationName name, String parent)
 *           <li><p> summarizeSparkApplicationExecutors(String name, BatchName parent)
 *           <li><p> summarizeSparkApplicationExecutors(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> summarizeSparkApplicationExecutorsCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> SearchSparkApplicationNativeSqlQueries</td>
 *      <td><p> Obtain data corresponding to Native SQL Queries for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationNativeSqlQueries(SearchSparkApplicationNativeSqlQueriesRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationNativeSqlQueries(SparkApplicationName name, BatchName parent)
 *           <li><p> searchSparkApplicationNativeSqlQueries(SparkApplicationName name, String parent)
 *           <li><p> searchSparkApplicationNativeSqlQueries(String name, BatchName parent)
 *           <li><p> searchSparkApplicationNativeSqlQueries(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> searchSparkApplicationNativeSqlQueriesPagedCallable()
 *           <li><p> searchSparkApplicationNativeSqlQueriesCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSparkApplicationNativeSqlQuery</td>
 *      <td><p> Obtain data corresponding to a particular Native SQL Query for a Spark Application.</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationNativeSqlQuery(AccessSparkApplicationNativeSqlQueryRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationNativeSqlQuery(SparkApplicationName name, BatchName parent, long executionId)
 *           <li><p> accessSparkApplicationNativeSqlQuery(SparkApplicationName name, String parent, long executionId)
 *           <li><p> accessSparkApplicationNativeSqlQuery(String name, BatchName parent, long executionId)
 *           <li><p> accessSparkApplicationNativeSqlQuery(String name, String parent, long executionId)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationNativeSqlQueryCallable()
 *      </ul>
 *       </td>
 *    </tr>
 *    <tr>
 *      <td><p> AccessSparkApplicationNativeBuildInfo</td>
 *      <td><p> Obtain build data for Native Job</td>
 *      <td>
 *      <p>Request object method variants only take one parameter, a request object, which must be constructed before the call.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationNativeBuildInfo(AccessSparkApplicationNativeBuildInfoRequest request)
 *      </ul>
 *      <p>"Flattened" method variants have converted the fields of the request object into function parameters to enable multiple ways to call the same method.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationNativeBuildInfo(SparkApplicationName name, BatchName parent)
 *           <li><p> accessSparkApplicationNativeBuildInfo(SparkApplicationName name, String parent)
 *           <li><p> accessSparkApplicationNativeBuildInfo(String name, BatchName parent)
 *           <li><p> accessSparkApplicationNativeBuildInfo(String name, String parent)
 *      </ul>
 *      <p>Callable method variants take no parameters and return an immutable API callable object, which can be used to initiate calls to the service.</p>
 *      <ul>
 *           <li><p> accessSparkApplicationNativeBuildInfoCallable()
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
 * <p>This class can be customized by passing in a custom instance of BatchControllerSettings to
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
 * BatchControllerSettings batchControllerSettings =
 *     BatchControllerSettings.newBuilder()
 *         .setCredentialsProvider(FixedCredentialsProvider.create(myCredentials))
 *         .build();
 * BatchControllerClient batchControllerClient =
 *     BatchControllerClient.create(batchControllerSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * batchControllerClient.close();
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
 * BatchControllerSettings batchControllerSettings =
 *     BatchControllerSettings.newBuilder().setEndpoint(myEndpoint).build();
 * BatchControllerClient batchControllerClient =
 *     BatchControllerClient.create(batchControllerSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * batchControllerClient.close();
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
 * BatchControllerSettings batchControllerSettings =
 *     BatchControllerSettings.newHttpJsonBuilder().build();
 * BatchControllerClient batchControllerClient =
 *     BatchControllerClient.create(batchControllerSettings);
 * // Reuse the client across requests, and close it on application shutdown.
 * batchControllerClient.close();
 * }</pre>
 *
 * <p>Please refer to the GitHub repository's samples for more quickstart code snippets.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class BatchControllerClient implements BackgroundResource {
  private final @Nullable BatchControllerSettings settings;
  private final BatchControllerStub stub;
  private final OperationsClient httpJsonOperationsClient;
  private final com.google.longrunning.OperationsClient operationsClient;

  /** Constructs an instance of BatchControllerClient with default settings. */
  public static final BatchControllerClient create() throws IOException {
    return create(BatchControllerSettings.newBuilder().build());
  }

  /**
   * Constructs an instance of BatchControllerClient, using the given settings. The channels are
   * created based on the settings passed in, or defaults for any settings that are not set.
   */
  public static final BatchControllerClient create(BatchControllerSettings settings)
      throws IOException {
    return new BatchControllerClient(settings);
  }

  /**
   * Constructs an instance of BatchControllerClient, using the given stub for making calls. This is
   * for advanced usage - prefer using create(BatchControllerSettings).
   */
  public static final BatchControllerClient create(BatchControllerStub stub) {
    return new BatchControllerClient(stub);
  }

  /**
   * Constructs an instance of BatchControllerClient, using the given settings. This is protected so
   * that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected BatchControllerClient(BatchControllerSettings settings) throws IOException {
    this.settings = settings;
    this.stub = ((BatchControllerStubSettings) settings.getStubSettings()).createStub();
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  protected BatchControllerClient(BatchControllerStub stub) {
    this.settings = null;
    this.stub = stub;
    this.operationsClient =
        com.google.longrunning.OperationsClient.create(this.stub.getOperationsStub());
    this.httpJsonOperationsClient = OperationsClient.create(this.stub.getHttpJsonOperationsStub());
  }

  public final @Nullable BatchControllerSettings getSettings() {
    return settings;
  }

  public BatchControllerStub getStub() {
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
   * Creates a batch workload that executes asynchronously.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   Batch batch = Batch.newBuilder().build();
   *   String batchId = "batchId-331744779";
   *   Batch response = batchControllerClient.createBatchAsync(parent, batch, batchId).get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this batch will be created.
   * @param batch Required. The batch to create.
   * @param batchId Optional. The ID to use for the batch, which will become the final component of
   *     the batch's resource name.
   *     <p>This value must be 4-63 characters. Valid characters are `/[a-z][0-9]-/`.
   */
  public final OperationFuture<Batch, BatchOperationMetadata> createBatchAsync(
      @Nullable LocationName parent, Batch batch, String batchId) {
    CreateBatchRequest request =
        CreateBatchRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .setBatch(batch)
            .setBatchId(batchId)
            .build();
    return createBatchAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a batch workload that executes asynchronously.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   Batch batch = Batch.newBuilder().build();
   *   String batchId = "batchId-331744779";
   *   Batch response = batchControllerClient.createBatchAsync(parent, batch, batchId).get();
   * }
   * }</pre>
   *
   * @param parent Required. The parent resource where this batch will be created.
   * @param batch Required. The batch to create.
   * @param batchId Optional. The ID to use for the batch, which will become the final component of
   *     the batch's resource name.
   *     <p>This value must be 4-63 characters. Valid characters are `/[a-z][0-9]-/`.
   */
  public final OperationFuture<Batch, BatchOperationMetadata> createBatchAsync(
      String parent, Batch batch, String batchId) {
    CreateBatchRequest request =
        CreateBatchRequest.newBuilder()
            .setParent(parent)
            .setBatch(batch)
            .setBatchId(batchId)
            .build();
    return createBatchAsync(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Creates a batch workload that executes asynchronously.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   CreateBatchRequest request =
   *       CreateBatchRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setBatch(Batch.newBuilder().build())
   *           .setBatchId("batchId-331744779")
   *           .setRequestId("requestId693933066")
   *           .build();
   *   Batch response = batchControllerClient.createBatchAsync(request).get();
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   */
  public final OperationFuture<Batch, BatchOperationMetadata> createBatchAsync(
      CreateBatchRequest request) {
    return createBatchOperationCallable().futureCall(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable">OperationCallable</a>
   * for invoking this long-running operation and polling it through an <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture">OperationFuture</a>.
   * For most use cases, prefer {@code createBatchAsync(...)} on this client, configure <a
   * href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BatchControllerSettings}, and keep this client open until the operation completes.
   *
   * <p>Creates a batch workload that executes asynchronously.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   CreateBatchRequest request =
   *       CreateBatchRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setBatch(Batch.newBuilder().build())
   *           .setBatchId("batchId-331744779")
   *           .setRequestId("requestId693933066")
   *           .build();
   *   OperationFuture<Batch, BatchOperationMetadata> future =
   *       batchControllerClient.createBatchOperationCallable().futureCall(request);
   *   // Do something.
   *   Batch response = future.get();
   * }
   * }</pre>
   */
  public final OperationCallable<CreateBatchRequest, Batch, BatchOperationMetadata>
      createBatchOperationCallable() {
    return stub.createBatchOperationCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that starts this long-running operation and returns the initial operation object without
   * polling. For most use cases, prefer {@code createBatchAsync(...)} on this client and configure
   * <a href="https://docs.cloud.google.com/java/docs/long-running-operations">polling</a> or <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries</a> through {@link
   * BatchControllerSettings}.
   *
   * <p>Creates a batch workload that executes asynchronously.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   CreateBatchRequest request =
   *       CreateBatchRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setBatch(Batch.newBuilder().build())
   *           .setBatchId("batchId-331744779")
   *           .setRequestId("requestId693933066")
   *           .build();
   *   ApiFuture<Operation> future = batchControllerClient.createBatchCallable().futureCall(request);
   *   // Do something.
   *   Operation response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<CreateBatchRequest, Operation> createBatchCallable() {
    return stub.createBatchCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the batch workload resource representation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   BatchName name = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   Batch response = batchControllerClient.getBatch(name);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the batch to retrieve in the format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID"
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Batch getBatch(@Nullable BatchName name) {
    GetBatchRequest request =
        GetBatchRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    return getBatch(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the batch workload resource representation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   Batch response = batchControllerClient.getBatch(name);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the batch to retrieve in the format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID"
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Batch getBatch(String name) {
    GetBatchRequest request = GetBatchRequest.newBuilder().setName(name).build();
    return getBatch(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Gets the batch workload resource representation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   GetBatchRequest request =
   *       GetBatchRequest.newBuilder()
   *           .setName(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .build();
   *   Batch response = batchControllerClient.getBatch(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final Batch getBatch(GetBatchRequest request) {
    return getBatchCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code getBatch(...)} on this client
   * and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries or
   * timeouts</a> through {@link BatchControllerSettings}.
   *
   * <p>Gets the batch workload resource representation.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   GetBatchRequest request =
   *       GetBatchRequest.newBuilder()
   *           .setName(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .build();
   *   ApiFuture<Batch> future = batchControllerClient.getBatchCallable().futureCall(request);
   *   // Do something.
   *   Batch response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<GetBatchRequest, Batch> getBatchCallable() {
    return stub.getBatchCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists batch workloads.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
   *   for (Batch element : batchControllerClient.listBatches(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of batches.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBatchesPagedResponse listBatches(@Nullable LocationName parent) {
    ListBatchesRequest request =
        ListBatchesRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return listBatches(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists batch workloads.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String parent = LocationName.of("[PROJECT]", "[LOCATION]").toString();
   *   for (Batch element : batchControllerClient.listBatches(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The parent, which owns this collection of batches.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBatchesPagedResponse listBatches(String parent) {
    ListBatchesRequest request = ListBatchesRequest.newBuilder().setParent(parent).build();
    return listBatches(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists batch workloads.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   ListBatchesRequest request =
   *       ListBatchesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   for (Batch element : batchControllerClient.listBatches(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final ListBatchesPagedResponse listBatches(ListBatchesRequest request) {
    return listBatchesPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Lists batch workloads.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   ListBatchesRequest request =
   *       ListBatchesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   ApiFuture<Batch> future =
   *       batchControllerClient.listBatchesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (Batch element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<ListBatchesRequest, ListBatchesPagedResponse>
      listBatchesPagedCallable() {
    return stub.listBatchesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code listBatches(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
   *
   * <p>Lists batch workloads.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   ListBatchesRequest request =
   *       ListBatchesRequest.newBuilder()
   *           .setParent(LocationName.of("[PROJECT]", "[LOCATION]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setFilter("filter-1274492040")
   *           .setOrderBy("orderBy-1207110587")
   *           .build();
   *   while (true) {
   *     ListBatchesResponse response = batchControllerClient.listBatchesCallable().call(request);
   *     for (Batch element : response.getBatchesList()) {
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
  public final UnaryCallable<ListBatchesRequest, ListBatchesResponse> listBatchesCallable() {
    return stub.listBatchesCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes the batch workload resource. If the batch is not in a `CANCELLED`, `SUCCEEDED` or
   * `FAILED` [`State`][google.cloud.dataproc.v1.Batch.State], the delete operation fails and the
   * response returns `FAILED_PRECONDITION`.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   BatchName name = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   batchControllerClient.deleteBatch(name);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the batch to retrieve in the format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID"
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteBatch(@Nullable BatchName name) {
    DeleteBatchRequest request =
        DeleteBatchRequest.newBuilder().setName(name == null ? null : name.toString()).build();
    deleteBatch(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes the batch workload resource. If the batch is not in a `CANCELLED`, `SUCCEEDED` or
   * `FAILED` [`State`][google.cloud.dataproc.v1.Batch.State], the delete operation fails and the
   * response returns `FAILED_PRECONDITION`.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   batchControllerClient.deleteBatch(name);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the batch to retrieve in the format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID"
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteBatch(String name) {
    DeleteBatchRequest request = DeleteBatchRequest.newBuilder().setName(name).build();
    deleteBatch(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Deletes the batch workload resource. If the batch is not in a `CANCELLED`, `SUCCEEDED` or
   * `FAILED` [`State`][google.cloud.dataproc.v1.Batch.State], the delete operation fails and the
   * response returns `FAILED_PRECONDITION`.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   DeleteBatchRequest request =
   *       DeleteBatchRequest.newBuilder()
   *           .setName(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .build();
   *   batchControllerClient.deleteBatch(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final void deleteBatch(DeleteBatchRequest request) {
    deleteBatchCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code deleteBatch(...)} on this
   * client and configure <a href="https://docs.cloud.google.com/java/docs/client-retries">retries
   * or timeouts</a> through {@link BatchControllerSettings}.
   *
   * <p>Deletes the batch workload resource. If the batch is not in a `CANCELLED`, `SUCCEEDED` or
   * `FAILED` [`State`][google.cloud.dataproc.v1.Batch.State], the delete operation fails and the
   * response returns `FAILED_PRECONDITION`.
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   DeleteBatchRequest request =
   *       DeleteBatchRequest.newBuilder()
   *           .setName(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .build();
   *   ApiFuture<Empty> future = batchControllerClient.deleteBatchCallable().futureCall(request);
   *   // Do something.
   *   future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<DeleteBatchRequest, Empty> deleteBatchCallable() {
    return stub.deleteBatchCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain high level information and list of Spark Applications corresponding to a batch
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   for (SparkApplication element :
   *       batchControllerClient.searchSparkApplications(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The fully qualified name of the batch to retrieve in the format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID"
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationsPagedResponse searchSparkApplications(
      @Nullable BatchName parent) {
    SearchSparkApplicationsRequest request =
        SearchSparkApplicationsRequest.newBuilder()
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSparkApplications(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain high level information and list of Spark Applications corresponding to a batch
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   for (SparkApplication element :
   *       batchControllerClient.searchSparkApplications(parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param parent Required. The fully qualified name of the batch to retrieve in the format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID"
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationsPagedResponse searchSparkApplications(String parent) {
    SearchSparkApplicationsRequest request =
        SearchSparkApplicationsRequest.newBuilder().setParent(parent).build();
    return searchSparkApplications(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain high level information and list of Spark Applications corresponding to a batch
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationsRequest request =
   *       SearchSparkApplicationsRequest.newBuilder()
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (SparkApplication element :
   *       batchControllerClient.searchSparkApplications(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationsPagedResponse searchSparkApplications(
      SearchSparkApplicationsRequest request) {
    return searchSparkApplicationsPagedCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain high level information and list of Spark Applications corresponding to a batch
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationsRequest request =
   *       SearchSparkApplicationsRequest.newBuilder()
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<SparkApplication> future =
   *       batchControllerClient.searchSparkApplicationsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (SparkApplication element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<SearchSparkApplicationsRequest, SearchSparkApplicationsPagedResponse>
      searchSparkApplicationsPagedCallable() {
    return stub.searchSparkApplicationsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSparkApplications(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
   *
   * <p>Obtain high level information and list of Spark Applications corresponding to a batch
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationsRequest request =
   *       SearchSparkApplicationsRequest.newBuilder()
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     SearchSparkApplicationsResponse response =
   *         batchControllerClient.searchSparkApplicationsCallable().call(request);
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
  public final UnaryCallable<SearchSparkApplicationsRequest, SearchSparkApplicationsResponse>
      searchSparkApplicationsCallable() {
    return stub.searchSparkApplicationsCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   AccessSparkApplicationResponse response =
   *       batchControllerClient.accessSparkApplication(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationResponse accessSparkApplication(
      @Nullable SparkApplicationName name, @Nullable BatchName parent) {
    AccessSparkApplicationRequest request =
        AccessSparkApplicationRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return accessSparkApplication(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   AccessSparkApplicationResponse response =
   *       batchControllerClient.accessSparkApplication(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationResponse accessSparkApplication(
      @Nullable SparkApplicationName name, String parent) {
    AccessSparkApplicationRequest request =
        AccessSparkApplicationRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return accessSparkApplication(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   AccessSparkApplicationResponse response =
   *       batchControllerClient.accessSparkApplication(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationResponse accessSparkApplication(
      String name, @Nullable BatchName parent) {
    AccessSparkApplicationRequest request =
        AccessSparkApplicationRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return accessSparkApplication(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   AccessSparkApplicationResponse response =
   *       batchControllerClient.accessSparkApplication(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationResponse accessSparkApplication(String name, String parent) {
    AccessSparkApplicationRequest request =
        AccessSparkApplicationRequest.newBuilder().setName(name).setParent(parent).build();
    return accessSparkApplication(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationRequest request =
   *       AccessSparkApplicationRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .build();
   *   AccessSparkApplicationResponse response =
   *       batchControllerClient.accessSparkApplication(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationResponse accessSparkApplication(
      AccessSparkApplicationRequest request) {
    return accessSparkApplicationCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code accessSparkApplication(...)}
   * on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationRequest request =
   *       AccessSparkApplicationRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .build();
   *   ApiFuture<AccessSparkApplicationResponse> future =
   *       batchControllerClient.accessSparkApplicationCallable().futureCall(request);
   *   // Do something.
   *   AccessSparkApplicationResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<AccessSparkApplicationRequest, AccessSparkApplicationResponse>
      accessSparkApplicationCallable() {
    return stub.accessSparkApplicationCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   for (JobData element :
   *       batchControllerClient.searchSparkApplicationJobs(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationJobsPagedResponse searchSparkApplicationJobs(
      @Nullable SparkApplicationName name, @Nullable BatchName parent) {
    SearchSparkApplicationJobsRequest request =
        SearchSparkApplicationJobsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSparkApplicationJobs(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   for (JobData element :
   *       batchControllerClient.searchSparkApplicationJobs(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationJobsPagedResponse searchSparkApplicationJobs(
      @Nullable SparkApplicationName name, String parent) {
    SearchSparkApplicationJobsRequest request =
        SearchSparkApplicationJobsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return searchSparkApplicationJobs(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   for (JobData element :
   *       batchControllerClient.searchSparkApplicationJobs(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationJobsPagedResponse searchSparkApplicationJobs(
      String name, @Nullable BatchName parent) {
    SearchSparkApplicationJobsRequest request =
        SearchSparkApplicationJobsRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSparkApplicationJobs(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   for (JobData element :
   *       batchControllerClient.searchSparkApplicationJobs(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationJobsPagedResponse searchSparkApplicationJobs(
      String name, String parent) {
    SearchSparkApplicationJobsRequest request =
        SearchSparkApplicationJobsRequest.newBuilder().setName(name).setParent(parent).build();
    return searchSparkApplicationJobs(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationJobsRequest request =
   *       SearchSparkApplicationJobsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setJobStatus(JobExecutionStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (JobData element :
   *       batchControllerClient.searchSparkApplicationJobs(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationJobsPagedResponse searchSparkApplicationJobs(
      SearchSparkApplicationJobsRequest request) {
    return searchSparkApplicationJobsPagedCallable().call(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationJobsRequest request =
   *       SearchSparkApplicationJobsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setJobStatus(JobExecutionStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<JobData> future =
   *       batchControllerClient.searchSparkApplicationJobsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (JobData element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsPagedResponse>
      searchSparkApplicationJobsPagedCallable() {
    return stub.searchSparkApplicationJobsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSparkApplicationJobs(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationJobsRequest request =
   *       SearchSparkApplicationJobsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setJobStatus(JobExecutionStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     SearchSparkApplicationJobsResponse response =
   *         batchControllerClient.searchSparkApplicationJobsCallable().call(request);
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
  public final UnaryCallable<SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse>
      searchSparkApplicationJobsCallable() {
    return stub.searchSparkApplicationJobsCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long jobId = -1154752291;
   *   AccessSparkApplicationJobResponse response =
   *       batchControllerClient.accessSparkApplicationJob(name, parent, jobId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param jobId Required. Job ID to fetch data for.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationJobResponse accessSparkApplicationJob(
      @Nullable SparkApplicationName name, @Nullable BatchName parent, long jobId) {
    AccessSparkApplicationJobRequest request =
        AccessSparkApplicationJobRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setJobId(jobId)
            .build();
    return accessSparkApplicationJob(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long jobId = -1154752291;
   *   AccessSparkApplicationJobResponse response =
   *       batchControllerClient.accessSparkApplicationJob(name, parent, jobId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param jobId Required. Job ID to fetch data for.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationJobResponse accessSparkApplicationJob(
      @Nullable SparkApplicationName name, String parent, long jobId) {
    AccessSparkApplicationJobRequest request =
        AccessSparkApplicationJobRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setJobId(jobId)
            .build();
    return accessSparkApplicationJob(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long jobId = -1154752291;
   *   AccessSparkApplicationJobResponse response =
   *       batchControllerClient.accessSparkApplicationJob(name, parent, jobId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param jobId Required. Job ID to fetch data for.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationJobResponse accessSparkApplicationJob(
      String name, @Nullable BatchName parent, long jobId) {
    AccessSparkApplicationJobRequest request =
        AccessSparkApplicationJobRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setJobId(jobId)
            .build();
    return accessSparkApplicationJob(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long jobId = -1154752291;
   *   AccessSparkApplicationJobResponse response =
   *       batchControllerClient.accessSparkApplicationJob(name, parent, jobId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param jobId Required. Job ID to fetch data for.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationJobResponse accessSparkApplicationJob(
      String name, String parent, long jobId) {
    AccessSparkApplicationJobRequest request =
        AccessSparkApplicationJobRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setJobId(jobId)
            .build();
    return accessSparkApplicationJob(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationJobRequest request =
   *       AccessSparkApplicationJobRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setJobId(-1154752291)
   *           .build();
   *   AccessSparkApplicationJobResponse response =
   *       batchControllerClient.accessSparkApplicationJob(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationJobResponse accessSparkApplicationJob(
      AccessSparkApplicationJobRequest request) {
    return accessSparkApplicationJobCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * accessSparkApplicationJob(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationJobRequest request =
   *       AccessSparkApplicationJobRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setJobId(-1154752291)
   *           .build();
   *   ApiFuture<AccessSparkApplicationJobResponse> future =
   *       batchControllerClient.accessSparkApplicationJobCallable().futureCall(request);
   *   // Do something.
   *   AccessSparkApplicationJobResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<AccessSparkApplicationJobRequest, AccessSparkApplicationJobResponse>
      accessSparkApplicationJobCallable() {
    return stub.accessSparkApplicationJobCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   for (StageData element :
   *       batchControllerClient.searchSparkApplicationStages(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationStagesPagedResponse searchSparkApplicationStages(
      @Nullable SparkApplicationName name, @Nullable BatchName parent) {
    SearchSparkApplicationStagesRequest request =
        SearchSparkApplicationStagesRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSparkApplicationStages(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   for (StageData element :
   *       batchControllerClient.searchSparkApplicationStages(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationStagesPagedResponse searchSparkApplicationStages(
      @Nullable SparkApplicationName name, String parent) {
    SearchSparkApplicationStagesRequest request =
        SearchSparkApplicationStagesRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return searchSparkApplicationStages(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   for (StageData element :
   *       batchControllerClient.searchSparkApplicationStages(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationStagesPagedResponse searchSparkApplicationStages(
      String name, @Nullable BatchName parent) {
    SearchSparkApplicationStagesRequest request =
        SearchSparkApplicationStagesRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSparkApplicationStages(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   for (StageData element :
   *       batchControllerClient.searchSparkApplicationStages(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationStagesPagedResponse searchSparkApplicationStages(
      String name, String parent) {
    SearchSparkApplicationStagesRequest request =
        SearchSparkApplicationStagesRequest.newBuilder().setName(name).setParent(parent).build();
    return searchSparkApplicationStages(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationStagesRequest request =
   *       SearchSparkApplicationStagesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageStatus(StageStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSummaryMetricsMask(FieldMask.newBuilder().build())
   *           .build();
   *   for (StageData element :
   *       batchControllerClient.searchSparkApplicationStages(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationStagesPagedResponse searchSparkApplicationStages(
      SearchSparkApplicationStagesRequest request) {
    return searchSparkApplicationStagesPagedCallable().call(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationStagesRequest request =
   *       SearchSparkApplicationStagesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageStatus(StageStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSummaryMetricsMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<StageData> future =
   *       batchControllerClient.searchSparkApplicationStagesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (StageData element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesPagedResponse>
      searchSparkApplicationStagesPagedCallable() {
    return stub.searchSparkApplicationStagesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSparkApplicationStages(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationStagesRequest request =
   *       SearchSparkApplicationStagesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageStatus(StageStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSummaryMetricsMask(FieldMask.newBuilder().build())
   *           .build();
   *   while (true) {
   *     SearchSparkApplicationStagesResponse response =
   *         batchControllerClient.searchSparkApplicationStagesCallable().call(request);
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
          SearchSparkApplicationStagesRequest, SearchSparkApplicationStagesResponse>
      searchSparkApplicationStagesCallable() {
    return stub.searchSparkApplicationStagesCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long stageId = 1306191356;
   *   for (StageData element :
   *       batchControllerClient
   *           .searchSparkApplicationStageAttempts(name, parent, stageId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID for which attempts are to be fetched
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationStageAttemptsPagedResponse searchSparkApplicationStageAttempts(
      @Nullable SparkApplicationName name, @Nullable BatchName parent, long stageId) {
    SearchSparkApplicationStageAttemptsRequest request =
        SearchSparkApplicationStageAttemptsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .build();
    return searchSparkApplicationStageAttempts(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long stageId = 1306191356;
   *   for (StageData element :
   *       batchControllerClient
   *           .searchSparkApplicationStageAttempts(name, parent, stageId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID for which attempts are to be fetched
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationStageAttemptsPagedResponse searchSparkApplicationStageAttempts(
      @Nullable SparkApplicationName name, String parent, long stageId) {
    SearchSparkApplicationStageAttemptsRequest request =
        SearchSparkApplicationStageAttemptsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setStageId(stageId)
            .build();
    return searchSparkApplicationStageAttempts(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long stageId = 1306191356;
   *   for (StageData element :
   *       batchControllerClient
   *           .searchSparkApplicationStageAttempts(name, parent, stageId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID for which attempts are to be fetched
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationStageAttemptsPagedResponse searchSparkApplicationStageAttempts(
      String name, @Nullable BatchName parent, long stageId) {
    SearchSparkApplicationStageAttemptsRequest request =
        SearchSparkApplicationStageAttemptsRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .build();
    return searchSparkApplicationStageAttempts(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long stageId = 1306191356;
   *   for (StageData element :
   *       batchControllerClient
   *           .searchSparkApplicationStageAttempts(name, parent, stageId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID for which attempts are to be fetched
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationStageAttemptsPagedResponse searchSparkApplicationStageAttempts(
      String name, String parent, long stageId) {
    SearchSparkApplicationStageAttemptsRequest request =
        SearchSparkApplicationStageAttemptsRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setStageId(stageId)
            .build();
    return searchSparkApplicationStageAttempts(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationStageAttemptsRequest request =
   *       SearchSparkApplicationStageAttemptsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageId(1306191356)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSummaryMetricsMask(FieldMask.newBuilder().build())
   *           .build();
   *   for (StageData element :
   *       batchControllerClient.searchSparkApplicationStageAttempts(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationStageAttemptsPagedResponse searchSparkApplicationStageAttempts(
      SearchSparkApplicationStageAttemptsRequest request) {
    return searchSparkApplicationStageAttemptsPagedCallable().call(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationStageAttemptsRequest request =
   *       SearchSparkApplicationStageAttemptsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageId(1306191356)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSummaryMetricsMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<StageData> future =
   *       batchControllerClient
   *           .searchSparkApplicationStageAttemptsPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (StageData element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSparkApplicationStageAttemptsRequest,
          SearchSparkApplicationStageAttemptsPagedResponse>
      searchSparkApplicationStageAttemptsPagedCallable() {
    return stub.searchSparkApplicationStageAttemptsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSparkApplicationStageAttempts(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationStageAttemptsRequest request =
   *       SearchSparkApplicationStageAttemptsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageId(1306191356)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .setSummaryMetricsMask(FieldMask.newBuilder().build())
   *           .build();
   *   while (true) {
   *     SearchSparkApplicationStageAttemptsResponse response =
   *         batchControllerClient.searchSparkApplicationStageAttemptsCallable().call(request);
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
          SearchSparkApplicationStageAttemptsRequest, SearchSparkApplicationStageAttemptsResponse>
      searchSparkApplicationStageAttemptsCallable() {
    return stub.searchSparkApplicationStageAttemptsCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   AccessSparkApplicationStageAttemptResponse response =
   *       batchControllerClient.accessSparkApplicationStageAttempt(
   *           name, parent, stageId, stageAttemptId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationStageAttemptResponse accessSparkApplicationStageAttempt(
      @Nullable SparkApplicationName name,
      @Nullable BatchName parent,
      long stageId,
      int stageAttemptId) {
    AccessSparkApplicationStageAttemptRequest request =
        AccessSparkApplicationStageAttemptRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return accessSparkApplicationStageAttempt(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   AccessSparkApplicationStageAttemptResponse response =
   *       batchControllerClient.accessSparkApplicationStageAttempt(
   *           name, parent, stageId, stageAttemptId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationStageAttemptResponse accessSparkApplicationStageAttempt(
      @Nullable SparkApplicationName name, String parent, long stageId, int stageAttemptId) {
    AccessSparkApplicationStageAttemptRequest request =
        AccessSparkApplicationStageAttemptRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return accessSparkApplicationStageAttempt(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   AccessSparkApplicationStageAttemptResponse response =
   *       batchControllerClient.accessSparkApplicationStageAttempt(
   *           name, parent, stageId, stageAttemptId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationStageAttemptResponse accessSparkApplicationStageAttempt(
      String name, @Nullable BatchName parent, long stageId, int stageAttemptId) {
    AccessSparkApplicationStageAttemptRequest request =
        AccessSparkApplicationStageAttemptRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return accessSparkApplicationStageAttempt(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   AccessSparkApplicationStageAttemptResponse response =
   *       batchControllerClient.accessSparkApplicationStageAttempt(
   *           name, parent, stageId, stageAttemptId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationStageAttemptResponse accessSparkApplicationStageAttempt(
      String name, String parent, long stageId, int stageAttemptId) {
    AccessSparkApplicationStageAttemptRequest request =
        AccessSparkApplicationStageAttemptRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return accessSparkApplicationStageAttempt(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationStageAttemptRequest request =
   *       AccessSparkApplicationStageAttemptRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .setSummaryMetricsMask(FieldMask.newBuilder().build())
   *           .build();
   *   AccessSparkApplicationStageAttemptResponse response =
   *       batchControllerClient.accessSparkApplicationStageAttempt(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationStageAttemptResponse accessSparkApplicationStageAttempt(
      AccessSparkApplicationStageAttemptRequest request) {
    return accessSparkApplicationStageAttemptCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * accessSparkApplicationStageAttempt(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationStageAttemptRequest request =
   *       AccessSparkApplicationStageAttemptRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .setSummaryMetricsMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<AccessSparkApplicationStageAttemptResponse> future =
   *       batchControllerClient.accessSparkApplicationStageAttemptCallable().futureCall(request);
   *   // Do something.
   *   AccessSparkApplicationStageAttemptResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AccessSparkApplicationStageAttemptRequest, AccessSparkApplicationStageAttemptResponse>
      accessSparkApplicationStageAttemptCallable() {
    return stub.accessSparkApplicationStageAttemptCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   for (TaskData element :
   *       batchControllerClient
   *           .searchSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationStageAttemptTasksPagedResponse
      searchSparkApplicationStageAttemptTasks(
          @Nullable SparkApplicationName name,
          @Nullable BatchName parent,
          long stageId,
          int stageAttemptId) {
    SearchSparkApplicationStageAttemptTasksRequest request =
        SearchSparkApplicationStageAttemptTasksRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return searchSparkApplicationStageAttemptTasks(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   for (TaskData element :
   *       batchControllerClient
   *           .searchSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationStageAttemptTasksPagedResponse
      searchSparkApplicationStageAttemptTasks(
          @Nullable SparkApplicationName name, String parent, long stageId, int stageAttemptId) {
    SearchSparkApplicationStageAttemptTasksRequest request =
        SearchSparkApplicationStageAttemptTasksRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return searchSparkApplicationStageAttemptTasks(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   for (TaskData element :
   *       batchControllerClient
   *           .searchSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationStageAttemptTasksPagedResponse
      searchSparkApplicationStageAttemptTasks(
          String name, @Nullable BatchName parent, long stageId, int stageAttemptId) {
    SearchSparkApplicationStageAttemptTasksRequest request =
        SearchSparkApplicationStageAttemptTasksRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return searchSparkApplicationStageAttemptTasks(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   for (TaskData element :
   *       batchControllerClient
   *           .searchSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationStageAttemptTasksPagedResponse
      searchSparkApplicationStageAttemptTasks(
          String name, String parent, long stageId, int stageAttemptId) {
    SearchSparkApplicationStageAttemptTasksRequest request =
        SearchSparkApplicationStageAttemptTasksRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return searchSparkApplicationStageAttemptTasks(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationStageAttemptTasksRequest request =
   *       SearchSparkApplicationStageAttemptTasksRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (TaskData element :
   *       batchControllerClient.searchSparkApplicationStageAttemptTasks(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationStageAttemptTasksPagedResponse
      searchSparkApplicationStageAttemptTasks(
          SearchSparkApplicationStageAttemptTasksRequest request) {
    return searchSparkApplicationStageAttemptTasksPagedCallable().call(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationStageAttemptTasksRequest request =
   *       SearchSparkApplicationStageAttemptTasksRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<TaskData> future =
   *       batchControllerClient
   *           .searchSparkApplicationStageAttemptTasksPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (TaskData element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksPagedResponse>
      searchSparkApplicationStageAttemptTasksPagedCallable() {
    return stub.searchSparkApplicationStageAttemptTasksPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSparkApplicationStageAttemptTasks(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationStageAttemptTasksRequest request =
   *       SearchSparkApplicationStageAttemptTasksRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     SearchSparkApplicationStageAttemptTasksResponse response =
   *         batchControllerClient.searchSparkApplicationStageAttemptTasksCallable().call(request);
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
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksResponse>
      searchSparkApplicationStageAttemptTasksCallable() {
    return stub.searchSparkApplicationStageAttemptTasksCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   for (ExecutorSummary element :
   *       batchControllerClient.searchSparkApplicationExecutors(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationExecutorsPagedResponse searchSparkApplicationExecutors(
      @Nullable SparkApplicationName name, @Nullable BatchName parent) {
    SearchSparkApplicationExecutorsRequest request =
        SearchSparkApplicationExecutorsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSparkApplicationExecutors(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   for (ExecutorSummary element :
   *       batchControllerClient.searchSparkApplicationExecutors(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationExecutorsPagedResponse searchSparkApplicationExecutors(
      @Nullable SparkApplicationName name, String parent) {
    SearchSparkApplicationExecutorsRequest request =
        SearchSparkApplicationExecutorsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return searchSparkApplicationExecutors(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   for (ExecutorSummary element :
   *       batchControllerClient.searchSparkApplicationExecutors(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationExecutorsPagedResponse searchSparkApplicationExecutors(
      String name, @Nullable BatchName parent) {
    SearchSparkApplicationExecutorsRequest request =
        SearchSparkApplicationExecutorsRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSparkApplicationExecutors(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   for (ExecutorSummary element :
   *       batchControllerClient.searchSparkApplicationExecutors(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationExecutorsPagedResponse searchSparkApplicationExecutors(
      String name, String parent) {
    SearchSparkApplicationExecutorsRequest request =
        SearchSparkApplicationExecutorsRequest.newBuilder().setName(name).setParent(parent).build();
    return searchSparkApplicationExecutors(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationExecutorsRequest request =
   *       SearchSparkApplicationExecutorsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setExecutorStatus(ExecutorStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (ExecutorSummary element :
   *       batchControllerClient.searchSparkApplicationExecutors(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationExecutorsPagedResponse searchSparkApplicationExecutors(
      SearchSparkApplicationExecutorsRequest request) {
    return searchSparkApplicationExecutorsPagedCallable().call(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationExecutorsRequest request =
   *       SearchSparkApplicationExecutorsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setExecutorStatus(ExecutorStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<ExecutorSummary> future =
   *       batchControllerClient.searchSparkApplicationExecutorsPagedCallable().futureCall(request);
   *   // Do something.
   *   for (ExecutorSummary element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSparkApplicationExecutorsRequest, SearchSparkApplicationExecutorsPagedResponse>
      searchSparkApplicationExecutorsPagedCallable() {
    return stub.searchSparkApplicationExecutorsPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSparkApplicationExecutors(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationExecutorsRequest request =
   *       SearchSparkApplicationExecutorsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setExecutorStatus(ExecutorStatus.forNumber(0))
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     SearchSparkApplicationExecutorsResponse response =
   *         batchControllerClient.searchSparkApplicationExecutorsCallable().call(request);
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
          SearchSparkApplicationExecutorsRequest, SearchSparkApplicationExecutorsResponse>
      searchSparkApplicationExecutorsCallable() {
    return stub.searchSparkApplicationExecutorsCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   for (ExecutorStageSummary element :
   *       batchControllerClient
   *           .searchSparkApplicationExecutorStageSummary(name, parent, stageId, stageAttemptId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationExecutorStageSummaryPagedResponse
      searchSparkApplicationExecutorStageSummary(
          @Nullable SparkApplicationName name,
          @Nullable BatchName parent,
          long stageId,
          int stageAttemptId) {
    SearchSparkApplicationExecutorStageSummaryRequest request =
        SearchSparkApplicationExecutorStageSummaryRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return searchSparkApplicationExecutorStageSummary(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   for (ExecutorStageSummary element :
   *       batchControllerClient
   *           .searchSparkApplicationExecutorStageSummary(name, parent, stageId, stageAttemptId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationExecutorStageSummaryPagedResponse
      searchSparkApplicationExecutorStageSummary(
          @Nullable SparkApplicationName name, String parent, long stageId, int stageAttemptId) {
    SearchSparkApplicationExecutorStageSummaryRequest request =
        SearchSparkApplicationExecutorStageSummaryRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return searchSparkApplicationExecutorStageSummary(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   for (ExecutorStageSummary element :
   *       batchControllerClient
   *           .searchSparkApplicationExecutorStageSummary(name, parent, stageId, stageAttemptId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationExecutorStageSummaryPagedResponse
      searchSparkApplicationExecutorStageSummary(
          String name, @Nullable BatchName parent, long stageId, int stageAttemptId) {
    SearchSparkApplicationExecutorStageSummaryRequest request =
        SearchSparkApplicationExecutorStageSummaryRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return searchSparkApplicationExecutorStageSummary(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   for (ExecutorStageSummary element :
   *       batchControllerClient
   *           .searchSparkApplicationExecutorStageSummary(name, parent, stageId, stageAttemptId)
   *           .iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationExecutorStageSummaryPagedResponse
      searchSparkApplicationExecutorStageSummary(
          String name, String parent, long stageId, int stageAttemptId) {
    SearchSparkApplicationExecutorStageSummaryRequest request =
        SearchSparkApplicationExecutorStageSummaryRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return searchSparkApplicationExecutorStageSummary(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationExecutorStageSummaryRequest request =
   *       SearchSparkApplicationExecutorStageSummaryRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (ExecutorStageSummary element :
   *       batchControllerClient.searchSparkApplicationExecutorStageSummary(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationExecutorStageSummaryPagedResponse
      searchSparkApplicationExecutorStageSummary(
          SearchSparkApplicationExecutorStageSummaryRequest request) {
    return searchSparkApplicationExecutorStageSummaryPagedCallable().call(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationExecutorStageSummaryRequest request =
   *       SearchSparkApplicationExecutorStageSummaryRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<ExecutorStageSummary> future =
   *       batchControllerClient
   *           .searchSparkApplicationExecutorStageSummaryPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (ExecutorStageSummary element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSparkApplicationExecutorStageSummaryRequest,
          SearchSparkApplicationExecutorStageSummaryPagedResponse>
      searchSparkApplicationExecutorStageSummaryPagedCallable() {
    return stub.searchSparkApplicationExecutorStageSummaryPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSparkApplicationExecutorStageSummary(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationExecutorStageSummaryRequest request =
   *       SearchSparkApplicationExecutorStageSummaryRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     SearchSparkApplicationExecutorStageSummaryResponse response =
   *         batchControllerClient
   *             .searchSparkApplicationExecutorStageSummaryCallable()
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
          SearchSparkApplicationExecutorStageSummaryRequest,
          SearchSparkApplicationExecutorStageSummaryResponse>
      searchSparkApplicationExecutorStageSummaryCallable() {
    return stub.searchSparkApplicationExecutorStageSummaryCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   for (SqlExecutionUiData element :
   *       batchControllerClient.searchSparkApplicationSqlQueries(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationSqlQueriesPagedResponse searchSparkApplicationSqlQueries(
      @Nullable SparkApplicationName name, @Nullable BatchName parent) {
    SearchSparkApplicationSqlQueriesRequest request =
        SearchSparkApplicationSqlQueriesRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSparkApplicationSqlQueries(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   for (SqlExecutionUiData element :
   *       batchControllerClient.searchSparkApplicationSqlQueries(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationSqlQueriesPagedResponse searchSparkApplicationSqlQueries(
      @Nullable SparkApplicationName name, String parent) {
    SearchSparkApplicationSqlQueriesRequest request =
        SearchSparkApplicationSqlQueriesRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return searchSparkApplicationSqlQueries(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   for (SqlExecutionUiData element :
   *       batchControllerClient.searchSparkApplicationSqlQueries(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationSqlQueriesPagedResponse searchSparkApplicationSqlQueries(
      String name, @Nullable BatchName parent) {
    SearchSparkApplicationSqlQueriesRequest request =
        SearchSparkApplicationSqlQueriesRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSparkApplicationSqlQueries(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   for (SqlExecutionUiData element :
   *       batchControllerClient.searchSparkApplicationSqlQueries(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationSqlQueriesPagedResponse searchSparkApplicationSqlQueries(
      String name, String parent) {
    SearchSparkApplicationSqlQueriesRequest request =
        SearchSparkApplicationSqlQueriesRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .build();
    return searchSparkApplicationSqlQueries(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationSqlQueriesRequest request =
   *       SearchSparkApplicationSqlQueriesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setDetails(true)
   *           .setPlanDescription(true)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (SqlExecutionUiData element :
   *       batchControllerClient.searchSparkApplicationSqlQueries(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationSqlQueriesPagedResponse searchSparkApplicationSqlQueries(
      SearchSparkApplicationSqlQueriesRequest request) {
    return searchSparkApplicationSqlQueriesPagedCallable().call(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationSqlQueriesRequest request =
   *       SearchSparkApplicationSqlQueriesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setDetails(true)
   *           .setPlanDescription(true)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<SqlExecutionUiData> future =
   *       batchControllerClient.searchSparkApplicationSqlQueriesPagedCallable().futureCall(request);
   *   // Do something.
   *   for (SqlExecutionUiData element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSparkApplicationSqlQueriesRequest, SearchSparkApplicationSqlQueriesPagedResponse>
      searchSparkApplicationSqlQueriesPagedCallable() {
    return stub.searchSparkApplicationSqlQueriesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSparkApplicationSqlQueries(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationSqlQueriesRequest request =
   *       SearchSparkApplicationSqlQueriesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setDetails(true)
   *           .setPlanDescription(true)
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     SearchSparkApplicationSqlQueriesResponse response =
   *         batchControllerClient.searchSparkApplicationSqlQueriesCallable().call(request);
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
          SearchSparkApplicationSqlQueriesRequest, SearchSparkApplicationSqlQueriesResponse>
      searchSparkApplicationSqlQueriesCallable() {
    return stub.searchSparkApplicationSqlQueriesCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long executionId = -1217171550;
   *   AccessSparkApplicationSqlQueryResponse response =
   *       batchControllerClient.accessSparkApplicationSqlQuery(name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationSqlQueryResponse accessSparkApplicationSqlQuery(
      @Nullable SparkApplicationName name, @Nullable BatchName parent, long executionId) {
    AccessSparkApplicationSqlQueryRequest request =
        AccessSparkApplicationSqlQueryRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setExecutionId(executionId)
            .build();
    return accessSparkApplicationSqlQuery(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long executionId = -1217171550;
   *   AccessSparkApplicationSqlQueryResponse response =
   *       batchControllerClient.accessSparkApplicationSqlQuery(name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationSqlQueryResponse accessSparkApplicationSqlQuery(
      @Nullable SparkApplicationName name, String parent, long executionId) {
    AccessSparkApplicationSqlQueryRequest request =
        AccessSparkApplicationSqlQueryRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setExecutionId(executionId)
            .build();
    return accessSparkApplicationSqlQuery(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long executionId = -1217171550;
   *   AccessSparkApplicationSqlQueryResponse response =
   *       batchControllerClient.accessSparkApplicationSqlQuery(name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationSqlQueryResponse accessSparkApplicationSqlQuery(
      String name, @Nullable BatchName parent, long executionId) {
    AccessSparkApplicationSqlQueryRequest request =
        AccessSparkApplicationSqlQueryRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setExecutionId(executionId)
            .build();
    return accessSparkApplicationSqlQuery(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long executionId = -1217171550;
   *   AccessSparkApplicationSqlQueryResponse response =
   *       batchControllerClient.accessSparkApplicationSqlQuery(name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationSqlQueryResponse accessSparkApplicationSqlQuery(
      String name, String parent, long executionId) {
    AccessSparkApplicationSqlQueryRequest request =
        AccessSparkApplicationSqlQueryRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setExecutionId(executionId)
            .build();
    return accessSparkApplicationSqlQuery(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationSqlQueryRequest request =
   *       AccessSparkApplicationSqlQueryRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setExecutionId(-1217171550)
   *           .setDetails(true)
   *           .setPlanDescription(true)
   *           .build();
   *   AccessSparkApplicationSqlQueryResponse response =
   *       batchControllerClient.accessSparkApplicationSqlQuery(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationSqlQueryResponse accessSparkApplicationSqlQuery(
      AccessSparkApplicationSqlQueryRequest request) {
    return accessSparkApplicationSqlQueryCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * accessSparkApplicationSqlQuery(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationSqlQueryRequest request =
   *       AccessSparkApplicationSqlQueryRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setExecutionId(-1217171550)
   *           .setDetails(true)
   *           .setPlanDescription(true)
   *           .build();
   *   ApiFuture<AccessSparkApplicationSqlQueryResponse> future =
   *       batchControllerClient.accessSparkApplicationSqlQueryCallable().futureCall(request);
   *   // Do something.
   *   AccessSparkApplicationSqlQueryResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AccessSparkApplicationSqlQueryRequest, AccessSparkApplicationSqlQueryResponse>
      accessSparkApplicationSqlQueryCallable() {
    return stub.accessSparkApplicationSqlQueryCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long executionId = -1217171550;
   *   AccessSparkApplicationSqlSparkPlanGraphResponse response =
   *       batchControllerClient.accessSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationSqlSparkPlanGraphResponse
      accessSparkApplicationSqlSparkPlanGraph(
          @Nullable SparkApplicationName name, @Nullable BatchName parent, long executionId) {
    AccessSparkApplicationSqlSparkPlanGraphRequest request =
        AccessSparkApplicationSqlSparkPlanGraphRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setExecutionId(executionId)
            .build();
    return accessSparkApplicationSqlSparkPlanGraph(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long executionId = -1217171550;
   *   AccessSparkApplicationSqlSparkPlanGraphResponse response =
   *       batchControllerClient.accessSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationSqlSparkPlanGraphResponse
      accessSparkApplicationSqlSparkPlanGraph(
          @Nullable SparkApplicationName name, String parent, long executionId) {
    AccessSparkApplicationSqlSparkPlanGraphRequest request =
        AccessSparkApplicationSqlSparkPlanGraphRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setExecutionId(executionId)
            .build();
    return accessSparkApplicationSqlSparkPlanGraph(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long executionId = -1217171550;
   *   AccessSparkApplicationSqlSparkPlanGraphResponse response =
   *       batchControllerClient.accessSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationSqlSparkPlanGraphResponse
      accessSparkApplicationSqlSparkPlanGraph(
          String name, @Nullable BatchName parent, long executionId) {
    AccessSparkApplicationSqlSparkPlanGraphRequest request =
        AccessSparkApplicationSqlSparkPlanGraphRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setExecutionId(executionId)
            .build();
    return accessSparkApplicationSqlSparkPlanGraph(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long executionId = -1217171550;
   *   AccessSparkApplicationSqlSparkPlanGraphResponse response =
   *       batchControllerClient.accessSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationSqlSparkPlanGraphResponse
      accessSparkApplicationSqlSparkPlanGraph(String name, String parent, long executionId) {
    AccessSparkApplicationSqlSparkPlanGraphRequest request =
        AccessSparkApplicationSqlSparkPlanGraphRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setExecutionId(executionId)
            .build();
    return accessSparkApplicationSqlSparkPlanGraph(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationSqlSparkPlanGraphRequest request =
   *       AccessSparkApplicationSqlSparkPlanGraphRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setExecutionId(-1217171550)
   *           .build();
   *   AccessSparkApplicationSqlSparkPlanGraphResponse response =
   *       batchControllerClient.accessSparkApplicationSqlSparkPlanGraph(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationSqlSparkPlanGraphResponse
      accessSparkApplicationSqlSparkPlanGraph(
          AccessSparkApplicationSqlSparkPlanGraphRequest request) {
    return accessSparkApplicationSqlSparkPlanGraphCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * accessSparkApplicationSqlSparkPlanGraph(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationSqlSparkPlanGraphRequest request =
   *       AccessSparkApplicationSqlSparkPlanGraphRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setExecutionId(-1217171550)
   *           .build();
   *   ApiFuture<AccessSparkApplicationSqlSparkPlanGraphResponse> future =
   *       batchControllerClient
   *           .accessSparkApplicationSqlSparkPlanGraphCallable()
   *           .futureCall(request);
   *   // Do something.
   *   AccessSparkApplicationSqlSparkPlanGraphResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AccessSparkApplicationSqlSparkPlanGraphRequest,
          AccessSparkApplicationSqlSparkPlanGraphResponse>
      accessSparkApplicationSqlSparkPlanGraphCallable() {
    return stub.accessSparkApplicationSqlSparkPlanGraphCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long stageId = 1306191356;
   *   AccessSparkApplicationStageRddOperationGraphResponse response =
   *       batchControllerClient.accessSparkApplicationStageRddOperationGraph(name, parent, stageId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationStageRddOperationGraphResponse
      accessSparkApplicationStageRddOperationGraph(
          @Nullable SparkApplicationName name, @Nullable BatchName parent, long stageId) {
    AccessSparkApplicationStageRddOperationGraphRequest request =
        AccessSparkApplicationStageRddOperationGraphRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .build();
    return accessSparkApplicationStageRddOperationGraph(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long stageId = 1306191356;
   *   AccessSparkApplicationStageRddOperationGraphResponse response =
   *       batchControllerClient.accessSparkApplicationStageRddOperationGraph(name, parent, stageId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationStageRddOperationGraphResponse
      accessSparkApplicationStageRddOperationGraph(
          @Nullable SparkApplicationName name, String parent, long stageId) {
    AccessSparkApplicationStageRddOperationGraphRequest request =
        AccessSparkApplicationStageRddOperationGraphRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setStageId(stageId)
            .build();
    return accessSparkApplicationStageRddOperationGraph(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long stageId = 1306191356;
   *   AccessSparkApplicationStageRddOperationGraphResponse response =
   *       batchControllerClient.accessSparkApplicationStageRddOperationGraph(name, parent, stageId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationStageRddOperationGraphResponse
      accessSparkApplicationStageRddOperationGraph(
          String name, @Nullable BatchName parent, long stageId) {
    AccessSparkApplicationStageRddOperationGraphRequest request =
        AccessSparkApplicationStageRddOperationGraphRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .build();
    return accessSparkApplicationStageRddOperationGraph(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long stageId = 1306191356;
   *   AccessSparkApplicationStageRddOperationGraphResponse response =
   *       batchControllerClient.accessSparkApplicationStageRddOperationGraph(name, parent, stageId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationStageRddOperationGraphResponse
      accessSparkApplicationStageRddOperationGraph(String name, String parent, long stageId) {
    AccessSparkApplicationStageRddOperationGraphRequest request =
        AccessSparkApplicationStageRddOperationGraphRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setStageId(stageId)
            .build();
    return accessSparkApplicationStageRddOperationGraph(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationStageRddOperationGraphRequest request =
   *       AccessSparkApplicationStageRddOperationGraphRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageId(1306191356)
   *           .build();
   *   AccessSparkApplicationStageRddOperationGraphResponse response =
   *       batchControllerClient.accessSparkApplicationStageRddOperationGraph(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationStageRddOperationGraphResponse
      accessSparkApplicationStageRddOperationGraph(
          AccessSparkApplicationStageRddOperationGraphRequest request) {
    return accessSparkApplicationStageRddOperationGraphCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * accessSparkApplicationStageRddOperationGraph(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationStageRddOperationGraphRequest request =
   *       AccessSparkApplicationStageRddOperationGraphRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageId(1306191356)
   *           .build();
   *   ApiFuture<AccessSparkApplicationStageRddOperationGraphResponse> future =
   *       batchControllerClient
   *           .accessSparkApplicationStageRddOperationGraphCallable()
   *           .futureCall(request);
   *   // Do something.
   *   AccessSparkApplicationStageRddOperationGraphResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AccessSparkApplicationStageRddOperationGraphRequest,
          AccessSparkApplicationStageRddOperationGraphResponse>
      accessSparkApplicationStageRddOperationGraphCallable() {
    return stub.accessSparkApplicationStageRddOperationGraphCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   AccessSparkApplicationEnvironmentInfoResponse response =
   *       batchControllerClient.accessSparkApplicationEnvironmentInfo(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationEnvironmentInfoResponse accessSparkApplicationEnvironmentInfo(
      @Nullable SparkApplicationName name, @Nullable BatchName parent) {
    AccessSparkApplicationEnvironmentInfoRequest request =
        AccessSparkApplicationEnvironmentInfoRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return accessSparkApplicationEnvironmentInfo(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   AccessSparkApplicationEnvironmentInfoResponse response =
   *       batchControllerClient.accessSparkApplicationEnvironmentInfo(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationEnvironmentInfoResponse accessSparkApplicationEnvironmentInfo(
      @Nullable SparkApplicationName name, String parent) {
    AccessSparkApplicationEnvironmentInfoRequest request =
        AccessSparkApplicationEnvironmentInfoRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return accessSparkApplicationEnvironmentInfo(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   AccessSparkApplicationEnvironmentInfoResponse response =
   *       batchControllerClient.accessSparkApplicationEnvironmentInfo(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationEnvironmentInfoResponse accessSparkApplicationEnvironmentInfo(
      String name, @Nullable BatchName parent) {
    AccessSparkApplicationEnvironmentInfoRequest request =
        AccessSparkApplicationEnvironmentInfoRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return accessSparkApplicationEnvironmentInfo(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   AccessSparkApplicationEnvironmentInfoResponse response =
   *       batchControllerClient.accessSparkApplicationEnvironmentInfo(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationEnvironmentInfoResponse accessSparkApplicationEnvironmentInfo(
      String name, String parent) {
    AccessSparkApplicationEnvironmentInfoRequest request =
        AccessSparkApplicationEnvironmentInfoRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .build();
    return accessSparkApplicationEnvironmentInfo(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationEnvironmentInfoRequest request =
   *       AccessSparkApplicationEnvironmentInfoRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .build();
   *   AccessSparkApplicationEnvironmentInfoResponse response =
   *       batchControllerClient.accessSparkApplicationEnvironmentInfo(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationEnvironmentInfoResponse accessSparkApplicationEnvironmentInfo(
      AccessSparkApplicationEnvironmentInfoRequest request) {
    return accessSparkApplicationEnvironmentInfoCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * accessSparkApplicationEnvironmentInfo(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationEnvironmentInfoRequest request =
   *       AccessSparkApplicationEnvironmentInfoRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .build();
   *   ApiFuture<AccessSparkApplicationEnvironmentInfoResponse> future =
   *       batchControllerClient.accessSparkApplicationEnvironmentInfoCallable().futureCall(request);
   *   // Do something.
   *   AccessSparkApplicationEnvironmentInfoResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AccessSparkApplicationEnvironmentInfoRequest,
          AccessSparkApplicationEnvironmentInfoResponse>
      accessSparkApplicationEnvironmentInfoCallable() {
    return stub.accessSparkApplicationEnvironmentInfoCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   SummarizeSparkApplicationJobsResponse response =
   *       batchControllerClient.summarizeSparkApplicationJobs(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationJobsResponse summarizeSparkApplicationJobs(
      @Nullable SparkApplicationName name, @Nullable BatchName parent) {
    SummarizeSparkApplicationJobsRequest request =
        SummarizeSparkApplicationJobsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return summarizeSparkApplicationJobs(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   SummarizeSparkApplicationJobsResponse response =
   *       batchControllerClient.summarizeSparkApplicationJobs(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationJobsResponse summarizeSparkApplicationJobs(
      @Nullable SparkApplicationName name, String parent) {
    SummarizeSparkApplicationJobsRequest request =
        SummarizeSparkApplicationJobsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return summarizeSparkApplicationJobs(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   SummarizeSparkApplicationJobsResponse response =
   *       batchControllerClient.summarizeSparkApplicationJobs(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationJobsResponse summarizeSparkApplicationJobs(
      String name, @Nullable BatchName parent) {
    SummarizeSparkApplicationJobsRequest request =
        SummarizeSparkApplicationJobsRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return summarizeSparkApplicationJobs(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   SummarizeSparkApplicationJobsResponse response =
   *       batchControllerClient.summarizeSparkApplicationJobs(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationJobsResponse summarizeSparkApplicationJobs(
      String name, String parent) {
    SummarizeSparkApplicationJobsRequest request =
        SummarizeSparkApplicationJobsRequest.newBuilder().setName(name).setParent(parent).build();
    return summarizeSparkApplicationJobs(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SummarizeSparkApplicationJobsRequest request =
   *       SummarizeSparkApplicationJobsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .build();
   *   SummarizeSparkApplicationJobsResponse response =
   *       batchControllerClient.summarizeSparkApplicationJobs(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationJobsResponse summarizeSparkApplicationJobs(
      SummarizeSparkApplicationJobsRequest request) {
    return summarizeSparkApplicationJobsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * summarizeSparkApplicationJobs(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SummarizeSparkApplicationJobsRequest request =
   *       SummarizeSparkApplicationJobsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .build();
   *   ApiFuture<SummarizeSparkApplicationJobsResponse> future =
   *       batchControllerClient.summarizeSparkApplicationJobsCallable().futureCall(request);
   *   // Do something.
   *   SummarizeSparkApplicationJobsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SummarizeSparkApplicationJobsRequest, SummarizeSparkApplicationJobsResponse>
      summarizeSparkApplicationJobsCallable() {
    return stub.summarizeSparkApplicationJobsCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   SummarizeSparkApplicationStagesResponse response =
   *       batchControllerClient.summarizeSparkApplicationStages(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationStagesResponse summarizeSparkApplicationStages(
      @Nullable SparkApplicationName name, @Nullable BatchName parent) {
    SummarizeSparkApplicationStagesRequest request =
        SummarizeSparkApplicationStagesRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return summarizeSparkApplicationStages(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   SummarizeSparkApplicationStagesResponse response =
   *       batchControllerClient.summarizeSparkApplicationStages(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationStagesResponse summarizeSparkApplicationStages(
      @Nullable SparkApplicationName name, String parent) {
    SummarizeSparkApplicationStagesRequest request =
        SummarizeSparkApplicationStagesRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return summarizeSparkApplicationStages(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   SummarizeSparkApplicationStagesResponse response =
   *       batchControllerClient.summarizeSparkApplicationStages(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationStagesResponse summarizeSparkApplicationStages(
      String name, @Nullable BatchName parent) {
    SummarizeSparkApplicationStagesRequest request =
        SummarizeSparkApplicationStagesRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return summarizeSparkApplicationStages(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   SummarizeSparkApplicationStagesResponse response =
   *       batchControllerClient.summarizeSparkApplicationStages(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationStagesResponse summarizeSparkApplicationStages(
      String name, String parent) {
    SummarizeSparkApplicationStagesRequest request =
        SummarizeSparkApplicationStagesRequest.newBuilder().setName(name).setParent(parent).build();
    return summarizeSparkApplicationStages(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SummarizeSparkApplicationStagesRequest request =
   *       SummarizeSparkApplicationStagesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .build();
   *   SummarizeSparkApplicationStagesResponse response =
   *       batchControllerClient.summarizeSparkApplicationStages(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationStagesResponse summarizeSparkApplicationStages(
      SummarizeSparkApplicationStagesRequest request) {
    return summarizeSparkApplicationStagesCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * summarizeSparkApplicationStages(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SummarizeSparkApplicationStagesRequest request =
   *       SummarizeSparkApplicationStagesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .build();
   *   ApiFuture<SummarizeSparkApplicationStagesResponse> future =
   *       batchControllerClient.summarizeSparkApplicationStagesCallable().futureCall(request);
   *   // Do something.
   *   SummarizeSparkApplicationStagesResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SummarizeSparkApplicationStagesRequest, SummarizeSparkApplicationStagesResponse>
      summarizeSparkApplicationStagesCallable() {
    return stub.summarizeSparkApplicationStagesCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   SummarizeSparkApplicationStageAttemptTasksResponse response =
   *       batchControllerClient.summarizeSparkApplicationStageAttemptTasks(
   *           name, parent, stageId, stageAttemptId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationStageAttemptTasksResponse
      summarizeSparkApplicationStageAttemptTasks(
          @Nullable SparkApplicationName name,
          @Nullable BatchName parent,
          long stageId,
          int stageAttemptId) {
    SummarizeSparkApplicationStageAttemptTasksRequest request =
        SummarizeSparkApplicationStageAttemptTasksRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return summarizeSparkApplicationStageAttemptTasks(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   SummarizeSparkApplicationStageAttemptTasksResponse response =
   *       batchControllerClient.summarizeSparkApplicationStageAttemptTasks(
   *           name, parent, stageId, stageAttemptId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationStageAttemptTasksResponse
      summarizeSparkApplicationStageAttemptTasks(
          @Nullable SparkApplicationName name, String parent, long stageId, int stageAttemptId) {
    SummarizeSparkApplicationStageAttemptTasksRequest request =
        SummarizeSparkApplicationStageAttemptTasksRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return summarizeSparkApplicationStageAttemptTasks(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   SummarizeSparkApplicationStageAttemptTasksResponse response =
   *       batchControllerClient.summarizeSparkApplicationStageAttemptTasks(
   *           name, parent, stageId, stageAttemptId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationStageAttemptTasksResponse
      summarizeSparkApplicationStageAttemptTasks(
          String name, @Nullable BatchName parent, long stageId, int stageAttemptId) {
    SummarizeSparkApplicationStageAttemptTasksRequest request =
        SummarizeSparkApplicationStageAttemptTasksRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return summarizeSparkApplicationStageAttemptTasks(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long stageId = 1306191356;
   *   int stageAttemptId = 1371338670;
   *   SummarizeSparkApplicationStageAttemptTasksResponse response =
   *       batchControllerClient.summarizeSparkApplicationStageAttemptTasks(
   *           name, parent, stageId, stageAttemptId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param stageId Required. Stage ID
   * @param stageAttemptId Required. Stage Attempt ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationStageAttemptTasksResponse
      summarizeSparkApplicationStageAttemptTasks(
          String name, String parent, long stageId, int stageAttemptId) {
    SummarizeSparkApplicationStageAttemptTasksRequest request =
        SummarizeSparkApplicationStageAttemptTasksRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setStageId(stageId)
            .setStageAttemptId(stageAttemptId)
            .build();
    return summarizeSparkApplicationStageAttemptTasks(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SummarizeSparkApplicationStageAttemptTasksRequest request =
   *       SummarizeSparkApplicationStageAttemptTasksRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .build();
   *   SummarizeSparkApplicationStageAttemptTasksResponse response =
   *       batchControllerClient.summarizeSparkApplicationStageAttemptTasks(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationStageAttemptTasksResponse
      summarizeSparkApplicationStageAttemptTasks(
          SummarizeSparkApplicationStageAttemptTasksRequest request) {
    return summarizeSparkApplicationStageAttemptTasksCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * summarizeSparkApplicationStageAttemptTasks(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SummarizeSparkApplicationStageAttemptTasksRequest request =
   *       SummarizeSparkApplicationStageAttemptTasksRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setStageId(1306191356)
   *           .setStageAttemptId(1371338670)
   *           .build();
   *   ApiFuture<SummarizeSparkApplicationStageAttemptTasksResponse> future =
   *       batchControllerClient
   *           .summarizeSparkApplicationStageAttemptTasksCallable()
   *           .futureCall(request);
   *   // Do something.
   *   SummarizeSparkApplicationStageAttemptTasksResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SummarizeSparkApplicationStageAttemptTasksRequest,
          SummarizeSparkApplicationStageAttemptTasksResponse>
      summarizeSparkApplicationStageAttemptTasksCallable() {
    return stub.summarizeSparkApplicationStageAttemptTasksCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   SummarizeSparkApplicationExecutorsResponse response =
   *       batchControllerClient.summarizeSparkApplicationExecutors(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationExecutorsResponse summarizeSparkApplicationExecutors(
      @Nullable SparkApplicationName name, @Nullable BatchName parent) {
    SummarizeSparkApplicationExecutorsRequest request =
        SummarizeSparkApplicationExecutorsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return summarizeSparkApplicationExecutors(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   SummarizeSparkApplicationExecutorsResponse response =
   *       batchControllerClient.summarizeSparkApplicationExecutors(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationExecutorsResponse summarizeSparkApplicationExecutors(
      @Nullable SparkApplicationName name, String parent) {
    SummarizeSparkApplicationExecutorsRequest request =
        SummarizeSparkApplicationExecutorsRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return summarizeSparkApplicationExecutors(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   SummarizeSparkApplicationExecutorsResponse response =
   *       batchControllerClient.summarizeSparkApplicationExecutors(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationExecutorsResponse summarizeSparkApplicationExecutors(
      String name, @Nullable BatchName parent) {
    SummarizeSparkApplicationExecutorsRequest request =
        SummarizeSparkApplicationExecutorsRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return summarizeSparkApplicationExecutors(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   SummarizeSparkApplicationExecutorsResponse response =
   *       batchControllerClient.summarizeSparkApplicationExecutors(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationExecutorsResponse summarizeSparkApplicationExecutors(
      String name, String parent) {
    SummarizeSparkApplicationExecutorsRequest request =
        SummarizeSparkApplicationExecutorsRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .build();
    return summarizeSparkApplicationExecutors(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SummarizeSparkApplicationExecutorsRequest request =
   *       SummarizeSparkApplicationExecutorsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .build();
   *   SummarizeSparkApplicationExecutorsResponse response =
   *       batchControllerClient.summarizeSparkApplicationExecutors(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SummarizeSparkApplicationExecutorsResponse summarizeSparkApplicationExecutors(
      SummarizeSparkApplicationExecutorsRequest request) {
    return summarizeSparkApplicationExecutorsCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * summarizeSparkApplicationExecutors(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SummarizeSparkApplicationExecutorsRequest request =
   *       SummarizeSparkApplicationExecutorsRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .build();
   *   ApiFuture<SummarizeSparkApplicationExecutorsResponse> future =
   *       batchControllerClient.summarizeSparkApplicationExecutorsCallable().futureCall(request);
   *   // Do something.
   *   SummarizeSparkApplicationExecutorsResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SummarizeSparkApplicationExecutorsRequest, SummarizeSparkApplicationExecutorsResponse>
      summarizeSparkApplicationExecutorsCallable() {
    return stub.summarizeSparkApplicationExecutorsCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   for (NativeSqlExecutionUiData element :
   *       batchControllerClient.searchSparkApplicationNativeSqlQueries(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationNativeSqlQueriesPagedResponse
      searchSparkApplicationNativeSqlQueries(
          @Nullable SparkApplicationName name, @Nullable BatchName parent) {
    SearchSparkApplicationNativeSqlQueriesRequest request =
        SearchSparkApplicationNativeSqlQueriesRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSparkApplicationNativeSqlQueries(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   for (NativeSqlExecutionUiData element :
   *       batchControllerClient.searchSparkApplicationNativeSqlQueries(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationNativeSqlQueriesPagedResponse
      searchSparkApplicationNativeSqlQueries(@Nullable SparkApplicationName name, String parent) {
    SearchSparkApplicationNativeSqlQueriesRequest request =
        SearchSparkApplicationNativeSqlQueriesRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return searchSparkApplicationNativeSqlQueries(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   for (NativeSqlExecutionUiData element :
   *       batchControllerClient.searchSparkApplicationNativeSqlQueries(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationNativeSqlQueriesPagedResponse
      searchSparkApplicationNativeSqlQueries(String name, @Nullable BatchName parent) {
    SearchSparkApplicationNativeSqlQueriesRequest request =
        SearchSparkApplicationNativeSqlQueriesRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return searchSparkApplicationNativeSqlQueries(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   for (NativeSqlExecutionUiData element :
   *       batchControllerClient.searchSparkApplicationNativeSqlQueries(name, parent).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationNativeSqlQueriesPagedResponse
      searchSparkApplicationNativeSqlQueries(String name, String parent) {
    SearchSparkApplicationNativeSqlQueriesRequest request =
        SearchSparkApplicationNativeSqlQueriesRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .build();
    return searchSparkApplicationNativeSqlQueries(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationNativeSqlQueriesRequest request =
   *       SearchSparkApplicationNativeSqlQueriesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   for (NativeSqlExecutionUiData element :
   *       batchControllerClient.searchSparkApplicationNativeSqlQueries(request).iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final SearchSparkApplicationNativeSqlQueriesPagedResponse
      searchSparkApplicationNativeSqlQueries(
          SearchSparkApplicationNativeSqlQueriesRequest request) {
    return searchSparkApplicationNativeSqlQueriesPagedCallable().call(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationNativeSqlQueriesRequest request =
   *       SearchSparkApplicationNativeSqlQueriesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   ApiFuture<NativeSqlExecutionUiData> future =
   *       batchControllerClient
   *           .searchSparkApplicationNativeSqlQueriesPagedCallable()
   *           .futureCall(request);
   *   // Do something.
   *   for (NativeSqlExecutionUiData element : future.get().iterateAll()) {
   *     // doThingsWith(element);
   *   }
   * }
   * }</pre>
   */
  public final UnaryCallable<
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesPagedResponse>
      searchSparkApplicationNativeSqlQueriesPagedCallable() {
    return stub.searchSparkApplicationNativeSqlQueriesPagedCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * that fetches a single unpaged response without automatic pagination. For most use cases, prefer
   * {@code searchSparkApplicationNativeSqlQueries(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SearchSparkApplicationNativeSqlQueriesRequest request =
   *       SearchSparkApplicationNativeSqlQueriesRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setPageSize(883849137)
   *           .setPageToken("pageToken873572522")
   *           .build();
   *   while (true) {
   *     SearchSparkApplicationNativeSqlQueriesResponse response =
   *         batchControllerClient.searchSparkApplicationNativeSqlQueriesCallable().call(request);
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
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesResponse>
      searchSparkApplicationNativeSqlQueriesCallable() {
    return stub.searchSparkApplicationNativeSqlQueriesCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long executionId = -1217171550;
   *   AccessSparkApplicationNativeSqlQueryResponse response =
   *       batchControllerClient.accessSparkApplicationNativeSqlQuery(name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationNativeSqlQueryResponse accessSparkApplicationNativeSqlQuery(
      @Nullable SparkApplicationName name, @Nullable BatchName parent, long executionId) {
    AccessSparkApplicationNativeSqlQueryRequest request =
        AccessSparkApplicationNativeSqlQueryRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .setExecutionId(executionId)
            .build();
    return accessSparkApplicationNativeSqlQuery(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long executionId = -1217171550;
   *   AccessSparkApplicationNativeSqlQueryResponse response =
   *       batchControllerClient.accessSparkApplicationNativeSqlQuery(name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationNativeSqlQueryResponse accessSparkApplicationNativeSqlQuery(
      @Nullable SparkApplicationName name, String parent, long executionId) {
    AccessSparkApplicationNativeSqlQueryRequest request =
        AccessSparkApplicationNativeSqlQueryRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .setExecutionId(executionId)
            .build();
    return accessSparkApplicationNativeSqlQuery(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   long executionId = -1217171550;
   *   AccessSparkApplicationNativeSqlQueryResponse response =
   *       batchControllerClient.accessSparkApplicationNativeSqlQuery(name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationNativeSqlQueryResponse accessSparkApplicationNativeSqlQuery(
      String name, @Nullable BatchName parent, long executionId) {
    AccessSparkApplicationNativeSqlQueryRequest request =
        AccessSparkApplicationNativeSqlQueryRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .setExecutionId(executionId)
            .build();
    return accessSparkApplicationNativeSqlQuery(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   long executionId = -1217171550;
   *   AccessSparkApplicationNativeSqlQueryResponse response =
   *       batchControllerClient.accessSparkApplicationNativeSqlQuery(name, parent, executionId);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @param executionId Required. Execution ID
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationNativeSqlQueryResponse accessSparkApplicationNativeSqlQuery(
      String name, String parent, long executionId) {
    AccessSparkApplicationNativeSqlQueryRequest request =
        AccessSparkApplicationNativeSqlQueryRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .setExecutionId(executionId)
            .build();
    return accessSparkApplicationNativeSqlQuery(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationNativeSqlQueryRequest request =
   *       AccessSparkApplicationNativeSqlQueryRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setExecutionId(-1217171550)
   *           .build();
   *   AccessSparkApplicationNativeSqlQueryResponse response =
   *       batchControllerClient.accessSparkApplicationNativeSqlQuery(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationNativeSqlQueryResponse accessSparkApplicationNativeSqlQuery(
      AccessSparkApplicationNativeSqlQueryRequest request) {
    return accessSparkApplicationNativeSqlQueryCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * accessSparkApplicationNativeSqlQuery(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationNativeSqlQueryRequest request =
   *       AccessSparkApplicationNativeSqlQueryRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .setExecutionId(-1217171550)
   *           .build();
   *   ApiFuture<AccessSparkApplicationNativeSqlQueryResponse> future =
   *       batchControllerClient.accessSparkApplicationNativeSqlQueryCallable().futureCall(request);
   *   // Do something.
   *   AccessSparkApplicationNativeSqlQueryResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AccessSparkApplicationNativeSqlQueryRequest, AccessSparkApplicationNativeSqlQueryResponse>
      accessSparkApplicationNativeSqlQueryCallable() {
    return stub.accessSparkApplicationNativeSqlQueryCallable();
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain build data for Native Job
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   AccessSparkApplicationNativeBuildInfoResponse response =
   *       batchControllerClient.accessSparkApplicationNativeBuildInfo(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationNativeBuildInfoResponse accessSparkApplicationNativeBuildInfo(
      @Nullable SparkApplicationName name, @Nullable BatchName parent) {
    AccessSparkApplicationNativeBuildInfoRequest request =
        AccessSparkApplicationNativeBuildInfoRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent == null ? null : parent.toString())
            .build();
    return accessSparkApplicationNativeBuildInfo(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain build data for Native Job
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SparkApplicationName name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *           "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   AccessSparkApplicationNativeBuildInfoResponse response =
   *       batchControllerClient.accessSparkApplicationNativeBuildInfo(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationNativeBuildInfoResponse accessSparkApplicationNativeBuildInfo(
      @Nullable SparkApplicationName name, String parent) {
    AccessSparkApplicationNativeBuildInfoRequest request =
        AccessSparkApplicationNativeBuildInfoRequest.newBuilder()
            .setName(name == null ? null : name.toString())
            .setParent(parent)
            .build();
    return accessSparkApplicationNativeBuildInfo(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain build data for Native Job
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
   *   AccessSparkApplicationNativeBuildInfoResponse response =
   *       batchControllerClient.accessSparkApplicationNativeBuildInfo(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationNativeBuildInfoResponse accessSparkApplicationNativeBuildInfo(
      String name, @Nullable BatchName parent) {
    AccessSparkApplicationNativeBuildInfoRequest request =
        AccessSparkApplicationNativeBuildInfoRequest.newBuilder()
            .setName(name)
            .setParent(parent == null ? null : parent.toString())
            .build();
    return accessSparkApplicationNativeBuildInfo(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain build data for Native Job
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   String name =
   *       SparkApplicationName.ofProjectLocationBatchApplicationName(
   *               "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *           .toString();
   *   String parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString();
   *   AccessSparkApplicationNativeBuildInfoResponse response =
   *       batchControllerClient.accessSparkApplicationNativeBuildInfo(name, parent);
   * }
   * }</pre>
   *
   * @param name Required. The fully qualified name of the spark application to retrieve in the
   *     format
   *     "projects/PROJECT_ID/locations/DATAPROC_REGION/batches/BATCH_ID/sparkApplications/APPLICATION_ID"
   * @param parent Required. Parent (Batch) resource reference.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationNativeBuildInfoResponse accessSparkApplicationNativeBuildInfo(
      String name, String parent) {
    AccessSparkApplicationNativeBuildInfoRequest request =
        AccessSparkApplicationNativeBuildInfoRequest.newBuilder()
            .setName(name)
            .setParent(parent)
            .build();
    return accessSparkApplicationNativeBuildInfo(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Obtain build data for Native Job
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationNativeBuildInfoRequest request =
   *       AccessSparkApplicationNativeBuildInfoRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .build();
   *   AccessSparkApplicationNativeBuildInfoResponse response =
   *       batchControllerClient.accessSparkApplicationNativeBuildInfo(request);
   * }
   * }</pre>
   *
   * @param request The request object containing all of the parameters for the API call.
   * @throws com.google.api.gax.rpc.ApiException if the remote call fails
   */
  public final AccessSparkApplicationNativeBuildInfoResponse accessSparkApplicationNativeBuildInfo(
      AccessSparkApplicationNativeBuildInfoRequest request) {
    return accessSparkApplicationNativeBuildInfoCallable().call(request);
  }

  // AUTO-GENERATED DOCUMENTATION AND METHOD.
  /**
   * Returns an immutable <a
   * href="https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.UnaryCallable">UnaryCallable</a>
   * for invoking this RPC directly. For most use cases, prefer {@code
   * accessSparkApplicationNativeBuildInfo(...)} on this client and configure <a
   * href="https://docs.cloud.google.com/java/docs/client-retries">retries or timeouts</a> through
   * {@link BatchControllerSettings}.
   *
   * <p>Obtain build data for Native Job
   *
   * <p>Sample code:
   *
   * <pre>{@code
   * // This snippet has been automatically generated and should be regarded as a code template only.
   * // It will require modifications to work:
   * // - It may require correct/in-range values for request initialization.
   * // - It may require specifying regional endpoints when creating the service client as shown in
   * // https://docs.cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   AccessSparkApplicationNativeBuildInfoRequest request =
   *       AccessSparkApplicationNativeBuildInfoRequest.newBuilder()
   *           .setName(
   *               SparkApplicationName.ofProjectLocationBatchApplicationName(
   *                       "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]")
   *                   .toString())
   *           .setParent(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
   *           .build();
   *   ApiFuture<AccessSparkApplicationNativeBuildInfoResponse> future =
   *       batchControllerClient.accessSparkApplicationNativeBuildInfoCallable().futureCall(request);
   *   // Do something.
   *   AccessSparkApplicationNativeBuildInfoResponse response = future.get();
   * }
   * }</pre>
   */
  public final UnaryCallable<
          AccessSparkApplicationNativeBuildInfoRequest,
          AccessSparkApplicationNativeBuildInfoResponse>
      accessSparkApplicationNativeBuildInfoCallable() {
    return stub.accessSparkApplicationNativeBuildInfoCallable();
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SetIamPolicyRequest request =
   *       SetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
   *                       "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
   *                   .toString())
   *           .setPolicy(Policy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   Policy response = batchControllerClient.setIamPolicy(request);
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
   * or timeouts</a> through {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   SetIamPolicyRequest request =
   *       SetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
   *                       "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
   *                   .toString())
   *           .setPolicy(Policy.newBuilder().build())
   *           .setUpdateMask(FieldMask.newBuilder().build())
   *           .build();
   *   ApiFuture<Policy> future = batchControllerClient.setIamPolicyCallable().futureCall(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   GetIamPolicyRequest request =
   *       GetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
   *                       "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
   *                   .toString())
   *           .setOptions(GetPolicyOptions.newBuilder().build())
   *           .build();
   *   Policy response = batchControllerClient.getIamPolicy(request);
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
   * or timeouts</a> through {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   GetIamPolicyRequest request =
   *       GetIamPolicyRequest.newBuilder()
   *           .setResource(
   *               AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
   *                       "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
   *                   .toString())
   *           .setOptions(GetPolicyOptions.newBuilder().build())
   *           .build();
   *   ApiFuture<Policy> future = batchControllerClient.getIamPolicyCallable().futureCall(request);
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   TestIamPermissionsRequest request =
   *       TestIamPermissionsRequest.newBuilder()
   *           .setResource(
   *               AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
   *                       "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
   *                   .toString())
   *           .addAllPermissions(new ArrayList<String>())
   *           .build();
   *   TestIamPermissionsResponse response = batchControllerClient.testIamPermissions(request);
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
   * {@link BatchControllerSettings}.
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
   * try (BatchControllerClient batchControllerClient = BatchControllerClient.create()) {
   *   TestIamPermissionsRequest request =
   *       TestIamPermissionsRequest.newBuilder()
   *           .setResource(
   *               AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
   *                       "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
   *                   .toString())
   *           .addAllPermissions(new ArrayList<String>())
   *           .build();
   *   ApiFuture<TestIamPermissionsResponse> future =
   *       batchControllerClient.testIamPermissionsCallable().futureCall(request);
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

  public static class ListBatchesPagedResponse
      extends AbstractPagedListResponse<
          ListBatchesRequest,
          ListBatchesResponse,
          Batch,
          ListBatchesPage,
          ListBatchesFixedSizeCollection> {

    public static ApiFuture<ListBatchesPagedResponse> createAsync(
        PageContext<ListBatchesRequest, ListBatchesResponse, Batch> context,
        ApiFuture<ListBatchesResponse> futureResponse) {
      ApiFuture<ListBatchesPage> futurePage =
          ListBatchesPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage, input -> new ListBatchesPagedResponse(input), MoreExecutors.directExecutor());
    }

    private ListBatchesPagedResponse(ListBatchesPage page) {
      super(page, ListBatchesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class ListBatchesPage
      extends AbstractPage<ListBatchesRequest, ListBatchesResponse, Batch, ListBatchesPage> {

    private ListBatchesPage(
        @Nullable PageContext<ListBatchesRequest, ListBatchesResponse, Batch> context,
        @Nullable ListBatchesResponse response) {
      super(context, response);
    }

    private static ListBatchesPage createEmptyPage() {
      return new ListBatchesPage(null, null);
    }

    @Override
    protected ListBatchesPage createPage(
        @Nullable PageContext<ListBatchesRequest, ListBatchesResponse, Batch> context,
        @Nullable ListBatchesResponse response) {
      return new ListBatchesPage(context, response);
    }

    @Override
    public ApiFuture<ListBatchesPage> createPageAsync(
        @Nullable PageContext<ListBatchesRequest, ListBatchesResponse, Batch> context,
        ApiFuture<ListBatchesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class ListBatchesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          ListBatchesRequest,
          ListBatchesResponse,
          Batch,
          ListBatchesPage,
          ListBatchesFixedSizeCollection> {

    private ListBatchesFixedSizeCollection(
        @Nullable List<ListBatchesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static ListBatchesFixedSizeCollection createEmptyCollection() {
      return new ListBatchesFixedSizeCollection(null, 0);
    }

    @Override
    protected ListBatchesFixedSizeCollection createCollection(
        @Nullable List<ListBatchesPage> pages, int collectionSize) {
      return new ListBatchesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchSparkApplicationsPagedResponse
      extends AbstractPagedListResponse<
          SearchSparkApplicationsRequest,
          SearchSparkApplicationsResponse,
          SparkApplication,
          SearchSparkApplicationsPage,
          SearchSparkApplicationsFixedSizeCollection> {

    public static ApiFuture<SearchSparkApplicationsPagedResponse> createAsync(
        PageContext<
                SearchSparkApplicationsRequest, SearchSparkApplicationsResponse, SparkApplication>
            context,
        ApiFuture<SearchSparkApplicationsResponse> futureResponse) {
      ApiFuture<SearchSparkApplicationsPage> futurePage =
          SearchSparkApplicationsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSparkApplicationsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSparkApplicationsPagedResponse(SearchSparkApplicationsPage page) {
      super(page, SearchSparkApplicationsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchSparkApplicationsPage
      extends AbstractPage<
          SearchSparkApplicationsRequest,
          SearchSparkApplicationsResponse,
          SparkApplication,
          SearchSparkApplicationsPage> {

    private SearchSparkApplicationsPage(
        @Nullable
            PageContext<
                SearchSparkApplicationsRequest, SearchSparkApplicationsResponse, SparkApplication>
            context,
        @Nullable SearchSparkApplicationsResponse response) {
      super(context, response);
    }

    private static SearchSparkApplicationsPage createEmptyPage() {
      return new SearchSparkApplicationsPage(null, null);
    }

    @Override
    protected SearchSparkApplicationsPage createPage(
        @Nullable
            PageContext<
                SearchSparkApplicationsRequest, SearchSparkApplicationsResponse, SparkApplication>
            context,
        @Nullable SearchSparkApplicationsResponse response) {
      return new SearchSparkApplicationsPage(context, response);
    }

    @Override
    public ApiFuture<SearchSparkApplicationsPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSparkApplicationsRequest, SearchSparkApplicationsResponse, SparkApplication>
            context,
        ApiFuture<SearchSparkApplicationsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSparkApplicationsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSparkApplicationsRequest,
          SearchSparkApplicationsResponse,
          SparkApplication,
          SearchSparkApplicationsPage,
          SearchSparkApplicationsFixedSizeCollection> {

    private SearchSparkApplicationsFixedSizeCollection(
        @Nullable List<SearchSparkApplicationsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSparkApplicationsFixedSizeCollection createEmptyCollection() {
      return new SearchSparkApplicationsFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSparkApplicationsFixedSizeCollection createCollection(
        @Nullable List<SearchSparkApplicationsPage> pages, int collectionSize) {
      return new SearchSparkApplicationsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchSparkApplicationJobsPagedResponse
      extends AbstractPagedListResponse<
          SearchSparkApplicationJobsRequest,
          SearchSparkApplicationJobsResponse,
          JobData,
          SearchSparkApplicationJobsPage,
          SearchSparkApplicationJobsFixedSizeCollection> {

    public static ApiFuture<SearchSparkApplicationJobsPagedResponse> createAsync(
        PageContext<SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse, JobData>
            context,
        ApiFuture<SearchSparkApplicationJobsResponse> futureResponse) {
      ApiFuture<SearchSparkApplicationJobsPage> futurePage =
          SearchSparkApplicationJobsPage.createEmptyPage().createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSparkApplicationJobsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSparkApplicationJobsPagedResponse(SearchSparkApplicationJobsPage page) {
      super(page, SearchSparkApplicationJobsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchSparkApplicationJobsPage
      extends AbstractPage<
          SearchSparkApplicationJobsRequest,
          SearchSparkApplicationJobsResponse,
          JobData,
          SearchSparkApplicationJobsPage> {

    private SearchSparkApplicationJobsPage(
        @Nullable
            PageContext<
                SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse, JobData>
            context,
        @Nullable SearchSparkApplicationJobsResponse response) {
      super(context, response);
    }

    private static SearchSparkApplicationJobsPage createEmptyPage() {
      return new SearchSparkApplicationJobsPage(null, null);
    }

    @Override
    protected SearchSparkApplicationJobsPage createPage(
        @Nullable
            PageContext<
                SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse, JobData>
            context,
        @Nullable SearchSparkApplicationJobsResponse response) {
      return new SearchSparkApplicationJobsPage(context, response);
    }

    @Override
    public ApiFuture<SearchSparkApplicationJobsPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSparkApplicationJobsRequest, SearchSparkApplicationJobsResponse, JobData>
            context,
        ApiFuture<SearchSparkApplicationJobsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSparkApplicationJobsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSparkApplicationJobsRequest,
          SearchSparkApplicationJobsResponse,
          JobData,
          SearchSparkApplicationJobsPage,
          SearchSparkApplicationJobsFixedSizeCollection> {

    private SearchSparkApplicationJobsFixedSizeCollection(
        @Nullable List<SearchSparkApplicationJobsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSparkApplicationJobsFixedSizeCollection createEmptyCollection() {
      return new SearchSparkApplicationJobsFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSparkApplicationJobsFixedSizeCollection createCollection(
        @Nullable List<SearchSparkApplicationJobsPage> pages, int collectionSize) {
      return new SearchSparkApplicationJobsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchSparkApplicationStagesPagedResponse
      extends AbstractPagedListResponse<
          SearchSparkApplicationStagesRequest,
          SearchSparkApplicationStagesResponse,
          StageData,
          SearchSparkApplicationStagesPage,
          SearchSparkApplicationStagesFixedSizeCollection> {

    public static ApiFuture<SearchSparkApplicationStagesPagedResponse> createAsync(
        PageContext<
                SearchSparkApplicationStagesRequest,
                SearchSparkApplicationStagesResponse,
                StageData>
            context,
        ApiFuture<SearchSparkApplicationStagesResponse> futureResponse) {
      ApiFuture<SearchSparkApplicationStagesPage> futurePage =
          SearchSparkApplicationStagesPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSparkApplicationStagesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSparkApplicationStagesPagedResponse(SearchSparkApplicationStagesPage page) {
      super(page, SearchSparkApplicationStagesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchSparkApplicationStagesPage
      extends AbstractPage<
          SearchSparkApplicationStagesRequest,
          SearchSparkApplicationStagesResponse,
          StageData,
          SearchSparkApplicationStagesPage> {

    private SearchSparkApplicationStagesPage(
        @Nullable
            PageContext<
                SearchSparkApplicationStagesRequest,
                SearchSparkApplicationStagesResponse,
                StageData>
            context,
        @Nullable SearchSparkApplicationStagesResponse response) {
      super(context, response);
    }

    private static SearchSparkApplicationStagesPage createEmptyPage() {
      return new SearchSparkApplicationStagesPage(null, null);
    }

    @Override
    protected SearchSparkApplicationStagesPage createPage(
        @Nullable
            PageContext<
                SearchSparkApplicationStagesRequest,
                SearchSparkApplicationStagesResponse,
                StageData>
            context,
        @Nullable SearchSparkApplicationStagesResponse response) {
      return new SearchSparkApplicationStagesPage(context, response);
    }

    @Override
    public ApiFuture<SearchSparkApplicationStagesPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSparkApplicationStagesRequest,
                SearchSparkApplicationStagesResponse,
                StageData>
            context,
        ApiFuture<SearchSparkApplicationStagesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSparkApplicationStagesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSparkApplicationStagesRequest,
          SearchSparkApplicationStagesResponse,
          StageData,
          SearchSparkApplicationStagesPage,
          SearchSparkApplicationStagesFixedSizeCollection> {

    private SearchSparkApplicationStagesFixedSizeCollection(
        @Nullable List<SearchSparkApplicationStagesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSparkApplicationStagesFixedSizeCollection createEmptyCollection() {
      return new SearchSparkApplicationStagesFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSparkApplicationStagesFixedSizeCollection createCollection(
        @Nullable List<SearchSparkApplicationStagesPage> pages, int collectionSize) {
      return new SearchSparkApplicationStagesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchSparkApplicationStageAttemptsPagedResponse
      extends AbstractPagedListResponse<
          SearchSparkApplicationStageAttemptsRequest,
          SearchSparkApplicationStageAttemptsResponse,
          StageData,
          SearchSparkApplicationStageAttemptsPage,
          SearchSparkApplicationStageAttemptsFixedSizeCollection> {

    public static ApiFuture<SearchSparkApplicationStageAttemptsPagedResponse> createAsync(
        PageContext<
                SearchSparkApplicationStageAttemptsRequest,
                SearchSparkApplicationStageAttemptsResponse,
                StageData>
            context,
        ApiFuture<SearchSparkApplicationStageAttemptsResponse> futureResponse) {
      ApiFuture<SearchSparkApplicationStageAttemptsPage> futurePage =
          SearchSparkApplicationStageAttemptsPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSparkApplicationStageAttemptsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSparkApplicationStageAttemptsPagedResponse(
        SearchSparkApplicationStageAttemptsPage page) {
      super(page, SearchSparkApplicationStageAttemptsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchSparkApplicationStageAttemptsPage
      extends AbstractPage<
          SearchSparkApplicationStageAttemptsRequest,
          SearchSparkApplicationStageAttemptsResponse,
          StageData,
          SearchSparkApplicationStageAttemptsPage> {

    private SearchSparkApplicationStageAttemptsPage(
        @Nullable
            PageContext<
                SearchSparkApplicationStageAttemptsRequest,
                SearchSparkApplicationStageAttemptsResponse,
                StageData>
            context,
        @Nullable SearchSparkApplicationStageAttemptsResponse response) {
      super(context, response);
    }

    private static SearchSparkApplicationStageAttemptsPage createEmptyPage() {
      return new SearchSparkApplicationStageAttemptsPage(null, null);
    }

    @Override
    protected SearchSparkApplicationStageAttemptsPage createPage(
        @Nullable
            PageContext<
                SearchSparkApplicationStageAttemptsRequest,
                SearchSparkApplicationStageAttemptsResponse,
                StageData>
            context,
        @Nullable SearchSparkApplicationStageAttemptsResponse response) {
      return new SearchSparkApplicationStageAttemptsPage(context, response);
    }

    @Override
    public ApiFuture<SearchSparkApplicationStageAttemptsPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSparkApplicationStageAttemptsRequest,
                SearchSparkApplicationStageAttemptsResponse,
                StageData>
            context,
        ApiFuture<SearchSparkApplicationStageAttemptsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSparkApplicationStageAttemptsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSparkApplicationStageAttemptsRequest,
          SearchSparkApplicationStageAttemptsResponse,
          StageData,
          SearchSparkApplicationStageAttemptsPage,
          SearchSparkApplicationStageAttemptsFixedSizeCollection> {

    private SearchSparkApplicationStageAttemptsFixedSizeCollection(
        @Nullable List<SearchSparkApplicationStageAttemptsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSparkApplicationStageAttemptsFixedSizeCollection createEmptyCollection() {
      return new SearchSparkApplicationStageAttemptsFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSparkApplicationStageAttemptsFixedSizeCollection createCollection(
        @Nullable List<SearchSparkApplicationStageAttemptsPage> pages, int collectionSize) {
      return new SearchSparkApplicationStageAttemptsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchSparkApplicationStageAttemptTasksPagedResponse
      extends AbstractPagedListResponse<
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksResponse,
          TaskData,
          SearchSparkApplicationStageAttemptTasksPage,
          SearchSparkApplicationStageAttemptTasksFixedSizeCollection> {

    public static ApiFuture<SearchSparkApplicationStageAttemptTasksPagedResponse> createAsync(
        PageContext<
                SearchSparkApplicationStageAttemptTasksRequest,
                SearchSparkApplicationStageAttemptTasksResponse,
                TaskData>
            context,
        ApiFuture<SearchSparkApplicationStageAttemptTasksResponse> futureResponse) {
      ApiFuture<SearchSparkApplicationStageAttemptTasksPage> futurePage =
          SearchSparkApplicationStageAttemptTasksPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSparkApplicationStageAttemptTasksPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSparkApplicationStageAttemptTasksPagedResponse(
        SearchSparkApplicationStageAttemptTasksPage page) {
      super(
          page, SearchSparkApplicationStageAttemptTasksFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchSparkApplicationStageAttemptTasksPage
      extends AbstractPage<
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksResponse,
          TaskData,
          SearchSparkApplicationStageAttemptTasksPage> {

    private SearchSparkApplicationStageAttemptTasksPage(
        @Nullable
            PageContext<
                SearchSparkApplicationStageAttemptTasksRequest,
                SearchSparkApplicationStageAttemptTasksResponse,
                TaskData>
            context,
        @Nullable SearchSparkApplicationStageAttemptTasksResponse response) {
      super(context, response);
    }

    private static SearchSparkApplicationStageAttemptTasksPage createEmptyPage() {
      return new SearchSparkApplicationStageAttemptTasksPage(null, null);
    }

    @Override
    protected SearchSparkApplicationStageAttemptTasksPage createPage(
        @Nullable
            PageContext<
                SearchSparkApplicationStageAttemptTasksRequest,
                SearchSparkApplicationStageAttemptTasksResponse,
                TaskData>
            context,
        @Nullable SearchSparkApplicationStageAttemptTasksResponse response) {
      return new SearchSparkApplicationStageAttemptTasksPage(context, response);
    }

    @Override
    public ApiFuture<SearchSparkApplicationStageAttemptTasksPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSparkApplicationStageAttemptTasksRequest,
                SearchSparkApplicationStageAttemptTasksResponse,
                TaskData>
            context,
        ApiFuture<SearchSparkApplicationStageAttemptTasksResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSparkApplicationStageAttemptTasksFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSparkApplicationStageAttemptTasksRequest,
          SearchSparkApplicationStageAttemptTasksResponse,
          TaskData,
          SearchSparkApplicationStageAttemptTasksPage,
          SearchSparkApplicationStageAttemptTasksFixedSizeCollection> {

    private SearchSparkApplicationStageAttemptTasksFixedSizeCollection(
        @Nullable List<SearchSparkApplicationStageAttemptTasksPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSparkApplicationStageAttemptTasksFixedSizeCollection
        createEmptyCollection() {
      return new SearchSparkApplicationStageAttemptTasksFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSparkApplicationStageAttemptTasksFixedSizeCollection createCollection(
        @Nullable List<SearchSparkApplicationStageAttemptTasksPage> pages, int collectionSize) {
      return new SearchSparkApplicationStageAttemptTasksFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchSparkApplicationExecutorsPagedResponse
      extends AbstractPagedListResponse<
          SearchSparkApplicationExecutorsRequest,
          SearchSparkApplicationExecutorsResponse,
          ExecutorSummary,
          SearchSparkApplicationExecutorsPage,
          SearchSparkApplicationExecutorsFixedSizeCollection> {

    public static ApiFuture<SearchSparkApplicationExecutorsPagedResponse> createAsync(
        PageContext<
                SearchSparkApplicationExecutorsRequest,
                SearchSparkApplicationExecutorsResponse,
                ExecutorSummary>
            context,
        ApiFuture<SearchSparkApplicationExecutorsResponse> futureResponse) {
      ApiFuture<SearchSparkApplicationExecutorsPage> futurePage =
          SearchSparkApplicationExecutorsPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSparkApplicationExecutorsPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSparkApplicationExecutorsPagedResponse(SearchSparkApplicationExecutorsPage page) {
      super(page, SearchSparkApplicationExecutorsFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchSparkApplicationExecutorsPage
      extends AbstractPage<
          SearchSparkApplicationExecutorsRequest,
          SearchSparkApplicationExecutorsResponse,
          ExecutorSummary,
          SearchSparkApplicationExecutorsPage> {

    private SearchSparkApplicationExecutorsPage(
        @Nullable
            PageContext<
                SearchSparkApplicationExecutorsRequest,
                SearchSparkApplicationExecutorsResponse,
                ExecutorSummary>
            context,
        @Nullable SearchSparkApplicationExecutorsResponse response) {
      super(context, response);
    }

    private static SearchSparkApplicationExecutorsPage createEmptyPage() {
      return new SearchSparkApplicationExecutorsPage(null, null);
    }

    @Override
    protected SearchSparkApplicationExecutorsPage createPage(
        @Nullable
            PageContext<
                SearchSparkApplicationExecutorsRequest,
                SearchSparkApplicationExecutorsResponse,
                ExecutorSummary>
            context,
        @Nullable SearchSparkApplicationExecutorsResponse response) {
      return new SearchSparkApplicationExecutorsPage(context, response);
    }

    @Override
    public ApiFuture<SearchSparkApplicationExecutorsPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSparkApplicationExecutorsRequest,
                SearchSparkApplicationExecutorsResponse,
                ExecutorSummary>
            context,
        ApiFuture<SearchSparkApplicationExecutorsResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSparkApplicationExecutorsFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSparkApplicationExecutorsRequest,
          SearchSparkApplicationExecutorsResponse,
          ExecutorSummary,
          SearchSparkApplicationExecutorsPage,
          SearchSparkApplicationExecutorsFixedSizeCollection> {

    private SearchSparkApplicationExecutorsFixedSizeCollection(
        @Nullable List<SearchSparkApplicationExecutorsPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSparkApplicationExecutorsFixedSizeCollection createEmptyCollection() {
      return new SearchSparkApplicationExecutorsFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSparkApplicationExecutorsFixedSizeCollection createCollection(
        @Nullable List<SearchSparkApplicationExecutorsPage> pages, int collectionSize) {
      return new SearchSparkApplicationExecutorsFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchSparkApplicationExecutorStageSummaryPagedResponse
      extends AbstractPagedListResponse<
          SearchSparkApplicationExecutorStageSummaryRequest,
          SearchSparkApplicationExecutorStageSummaryResponse,
          ExecutorStageSummary,
          SearchSparkApplicationExecutorStageSummaryPage,
          SearchSparkApplicationExecutorStageSummaryFixedSizeCollection> {

    public static ApiFuture<SearchSparkApplicationExecutorStageSummaryPagedResponse> createAsync(
        PageContext<
                SearchSparkApplicationExecutorStageSummaryRequest,
                SearchSparkApplicationExecutorStageSummaryResponse,
                ExecutorStageSummary>
            context,
        ApiFuture<SearchSparkApplicationExecutorStageSummaryResponse> futureResponse) {
      ApiFuture<SearchSparkApplicationExecutorStageSummaryPage> futurePage =
          SearchSparkApplicationExecutorStageSummaryPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSparkApplicationExecutorStageSummaryPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSparkApplicationExecutorStageSummaryPagedResponse(
        SearchSparkApplicationExecutorStageSummaryPage page) {
      super(
          page,
          SearchSparkApplicationExecutorStageSummaryFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchSparkApplicationExecutorStageSummaryPage
      extends AbstractPage<
          SearchSparkApplicationExecutorStageSummaryRequest,
          SearchSparkApplicationExecutorStageSummaryResponse,
          ExecutorStageSummary,
          SearchSparkApplicationExecutorStageSummaryPage> {

    private SearchSparkApplicationExecutorStageSummaryPage(
        @Nullable
            PageContext<
                SearchSparkApplicationExecutorStageSummaryRequest,
                SearchSparkApplicationExecutorStageSummaryResponse,
                ExecutorStageSummary>
            context,
        @Nullable SearchSparkApplicationExecutorStageSummaryResponse response) {
      super(context, response);
    }

    private static SearchSparkApplicationExecutorStageSummaryPage createEmptyPage() {
      return new SearchSparkApplicationExecutorStageSummaryPage(null, null);
    }

    @Override
    protected SearchSparkApplicationExecutorStageSummaryPage createPage(
        @Nullable
            PageContext<
                SearchSparkApplicationExecutorStageSummaryRequest,
                SearchSparkApplicationExecutorStageSummaryResponse,
                ExecutorStageSummary>
            context,
        @Nullable SearchSparkApplicationExecutorStageSummaryResponse response) {
      return new SearchSparkApplicationExecutorStageSummaryPage(context, response);
    }

    @Override
    public ApiFuture<SearchSparkApplicationExecutorStageSummaryPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSparkApplicationExecutorStageSummaryRequest,
                SearchSparkApplicationExecutorStageSummaryResponse,
                ExecutorStageSummary>
            context,
        ApiFuture<SearchSparkApplicationExecutorStageSummaryResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSparkApplicationExecutorStageSummaryFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSparkApplicationExecutorStageSummaryRequest,
          SearchSparkApplicationExecutorStageSummaryResponse,
          ExecutorStageSummary,
          SearchSparkApplicationExecutorStageSummaryPage,
          SearchSparkApplicationExecutorStageSummaryFixedSizeCollection> {

    private SearchSparkApplicationExecutorStageSummaryFixedSizeCollection(
        @Nullable List<SearchSparkApplicationExecutorStageSummaryPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSparkApplicationExecutorStageSummaryFixedSizeCollection
        createEmptyCollection() {
      return new SearchSparkApplicationExecutorStageSummaryFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSparkApplicationExecutorStageSummaryFixedSizeCollection createCollection(
        @Nullable List<SearchSparkApplicationExecutorStageSummaryPage> pages, int collectionSize) {
      return new SearchSparkApplicationExecutorStageSummaryFixedSizeCollection(
          pages, collectionSize);
    }
  }

  public static class SearchSparkApplicationSqlQueriesPagedResponse
      extends AbstractPagedListResponse<
          SearchSparkApplicationSqlQueriesRequest,
          SearchSparkApplicationSqlQueriesResponse,
          SqlExecutionUiData,
          SearchSparkApplicationSqlQueriesPage,
          SearchSparkApplicationSqlQueriesFixedSizeCollection> {

    public static ApiFuture<SearchSparkApplicationSqlQueriesPagedResponse> createAsync(
        PageContext<
                SearchSparkApplicationSqlQueriesRequest,
                SearchSparkApplicationSqlQueriesResponse,
                SqlExecutionUiData>
            context,
        ApiFuture<SearchSparkApplicationSqlQueriesResponse> futureResponse) {
      ApiFuture<SearchSparkApplicationSqlQueriesPage> futurePage =
          SearchSparkApplicationSqlQueriesPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSparkApplicationSqlQueriesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSparkApplicationSqlQueriesPagedResponse(
        SearchSparkApplicationSqlQueriesPage page) {
      super(page, SearchSparkApplicationSqlQueriesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchSparkApplicationSqlQueriesPage
      extends AbstractPage<
          SearchSparkApplicationSqlQueriesRequest,
          SearchSparkApplicationSqlQueriesResponse,
          SqlExecutionUiData,
          SearchSparkApplicationSqlQueriesPage> {

    private SearchSparkApplicationSqlQueriesPage(
        @Nullable
            PageContext<
                SearchSparkApplicationSqlQueriesRequest,
                SearchSparkApplicationSqlQueriesResponse,
                SqlExecutionUiData>
            context,
        @Nullable SearchSparkApplicationSqlQueriesResponse response) {
      super(context, response);
    }

    private static SearchSparkApplicationSqlQueriesPage createEmptyPage() {
      return new SearchSparkApplicationSqlQueriesPage(null, null);
    }

    @Override
    protected SearchSparkApplicationSqlQueriesPage createPage(
        @Nullable
            PageContext<
                SearchSparkApplicationSqlQueriesRequest,
                SearchSparkApplicationSqlQueriesResponse,
                SqlExecutionUiData>
            context,
        @Nullable SearchSparkApplicationSqlQueriesResponse response) {
      return new SearchSparkApplicationSqlQueriesPage(context, response);
    }

    @Override
    public ApiFuture<SearchSparkApplicationSqlQueriesPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSparkApplicationSqlQueriesRequest,
                SearchSparkApplicationSqlQueriesResponse,
                SqlExecutionUiData>
            context,
        ApiFuture<SearchSparkApplicationSqlQueriesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSparkApplicationSqlQueriesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSparkApplicationSqlQueriesRequest,
          SearchSparkApplicationSqlQueriesResponse,
          SqlExecutionUiData,
          SearchSparkApplicationSqlQueriesPage,
          SearchSparkApplicationSqlQueriesFixedSizeCollection> {

    private SearchSparkApplicationSqlQueriesFixedSizeCollection(
        @Nullable List<SearchSparkApplicationSqlQueriesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSparkApplicationSqlQueriesFixedSizeCollection createEmptyCollection() {
      return new SearchSparkApplicationSqlQueriesFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSparkApplicationSqlQueriesFixedSizeCollection createCollection(
        @Nullable List<SearchSparkApplicationSqlQueriesPage> pages, int collectionSize) {
      return new SearchSparkApplicationSqlQueriesFixedSizeCollection(pages, collectionSize);
    }
  }

  public static class SearchSparkApplicationNativeSqlQueriesPagedResponse
      extends AbstractPagedListResponse<
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesResponse,
          NativeSqlExecutionUiData,
          SearchSparkApplicationNativeSqlQueriesPage,
          SearchSparkApplicationNativeSqlQueriesFixedSizeCollection> {

    public static ApiFuture<SearchSparkApplicationNativeSqlQueriesPagedResponse> createAsync(
        PageContext<
                SearchSparkApplicationNativeSqlQueriesRequest,
                SearchSparkApplicationNativeSqlQueriesResponse,
                NativeSqlExecutionUiData>
            context,
        ApiFuture<SearchSparkApplicationNativeSqlQueriesResponse> futureResponse) {
      ApiFuture<SearchSparkApplicationNativeSqlQueriesPage> futurePage =
          SearchSparkApplicationNativeSqlQueriesPage.createEmptyPage()
              .createPageAsync(context, futureResponse);
      return ApiFutures.transform(
          futurePage,
          input -> new SearchSparkApplicationNativeSqlQueriesPagedResponse(input),
          MoreExecutors.directExecutor());
    }

    private SearchSparkApplicationNativeSqlQueriesPagedResponse(
        SearchSparkApplicationNativeSqlQueriesPage page) {
      super(
          page, SearchSparkApplicationNativeSqlQueriesFixedSizeCollection.createEmptyCollection());
    }
  }

  public static class SearchSparkApplicationNativeSqlQueriesPage
      extends AbstractPage<
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesResponse,
          NativeSqlExecutionUiData,
          SearchSparkApplicationNativeSqlQueriesPage> {

    private SearchSparkApplicationNativeSqlQueriesPage(
        @Nullable
            PageContext<
                SearchSparkApplicationNativeSqlQueriesRequest,
                SearchSparkApplicationNativeSqlQueriesResponse,
                NativeSqlExecutionUiData>
            context,
        @Nullable SearchSparkApplicationNativeSqlQueriesResponse response) {
      super(context, response);
    }

    private static SearchSparkApplicationNativeSqlQueriesPage createEmptyPage() {
      return new SearchSparkApplicationNativeSqlQueriesPage(null, null);
    }

    @Override
    protected SearchSparkApplicationNativeSqlQueriesPage createPage(
        @Nullable
            PageContext<
                SearchSparkApplicationNativeSqlQueriesRequest,
                SearchSparkApplicationNativeSqlQueriesResponse,
                NativeSqlExecutionUiData>
            context,
        @Nullable SearchSparkApplicationNativeSqlQueriesResponse response) {
      return new SearchSparkApplicationNativeSqlQueriesPage(context, response);
    }

    @Override
    public ApiFuture<SearchSparkApplicationNativeSqlQueriesPage> createPageAsync(
        @Nullable
            PageContext<
                SearchSparkApplicationNativeSqlQueriesRequest,
                SearchSparkApplicationNativeSqlQueriesResponse,
                NativeSqlExecutionUiData>
            context,
        ApiFuture<SearchSparkApplicationNativeSqlQueriesResponse> futureResponse) {
      return super.createPageAsync(context, futureResponse);
    }
  }

  public static class SearchSparkApplicationNativeSqlQueriesFixedSizeCollection
      extends AbstractFixedSizeCollection<
          SearchSparkApplicationNativeSqlQueriesRequest,
          SearchSparkApplicationNativeSqlQueriesResponse,
          NativeSqlExecutionUiData,
          SearchSparkApplicationNativeSqlQueriesPage,
          SearchSparkApplicationNativeSqlQueriesFixedSizeCollection> {

    private SearchSparkApplicationNativeSqlQueriesFixedSizeCollection(
        @Nullable List<SearchSparkApplicationNativeSqlQueriesPage> pages, int collectionSize) {
      super(pages, collectionSize);
    }

    private static SearchSparkApplicationNativeSqlQueriesFixedSizeCollection
        createEmptyCollection() {
      return new SearchSparkApplicationNativeSqlQueriesFixedSizeCollection(null, 0);
    }

    @Override
    protected SearchSparkApplicationNativeSqlQueriesFixedSizeCollection createCollection(
        @Nullable List<SearchSparkApplicationNativeSqlQueriesPage> pages, int collectionSize) {
      return new SearchSparkApplicationNativeSqlQueriesFixedSizeCollection(pages, collectionSize);
    }
  }
}
