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

import static com.google.cloud.dataproc.v1.BatchControllerClient.ListBatchesPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationExecutorStageSummaryPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationExecutorsPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationJobsPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationNativeSqlQueriesPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationSqlQueriesPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationStageAttemptTasksPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationStageAttemptsPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationStagesPagedResponse;
import static com.google.cloud.dataproc.v1.BatchControllerClient.SearchSparkApplicationsPagedResponse;

import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.httpjson.GaxHttpJsonProperties;
import com.google.api.gax.httpjson.testing.MockHttpService;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.ApiException;
import com.google.api.gax.rpc.ApiExceptionFactory;
import com.google.api.gax.rpc.InvalidArgumentException;
import com.google.api.gax.rpc.StatusCode;
import com.google.api.gax.rpc.testing.FakeStatusCode;
import com.google.cloud.dataproc.v1.stub.HttpJsonBatchControllerStub;
import com.google.common.collect.Lists;
import com.google.iam.v1.AuditConfig;
import com.google.iam.v1.Binding;
import com.google.iam.v1.GetIamPolicyRequest;
import com.google.iam.v1.GetPolicyOptions;
import com.google.iam.v1.Policy;
import com.google.iam.v1.SetIamPolicyRequest;
import com.google.iam.v1.TestIamPermissionsRequest;
import com.google.iam.v1.TestIamPermissionsResponse;
import com.google.longrunning.Operation;
import com.google.protobuf.Any;
import com.google.protobuf.ByteString;
import com.google.protobuf.Empty;
import com.google.protobuf.FieldMask;
import com.google.protobuf.Timestamp;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.annotation.Generated;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

@Generated("by gapic-generator-java")
public class BatchControllerClientHttpJsonTest {
  private static MockHttpService mockService;
  private static BatchControllerClient client;

  @BeforeClass
  public static void startStaticServer() throws IOException {
    mockService =
        new MockHttpService(
            HttpJsonBatchControllerStub.getMethodDescriptors(),
            BatchControllerSettings.getDefaultEndpoint());
    BatchControllerSettings settings =
        BatchControllerSettings.newHttpJsonBuilder()
            .setTransportChannelProvider(
                BatchControllerSettings.defaultHttpJsonTransportProviderBuilder()
                    .setHttpTransport(mockService)
                    .build())
            .setCredentialsProvider(NoCredentialsProvider.create())
            .build();
    client = BatchControllerClient.create(settings);
  }

  @AfterClass
  public static void stopServer() {
    client.close();
  }

  @Before
  public void setUp() {}

  @After
  public void tearDown() throws Exception {
    mockService.reset();
  }

  @Test
  public void createBatchTest() throws Exception {
    Batch expectedResponse =
        Batch.newBuilder()
            .setName(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
            .setUuid("uuid3601339")
            .setCreateTime(Timestamp.newBuilder().build())
            .setRuntimeInfo(RuntimeInfo.newBuilder().build())
            .setStateMessage("stateMessage1128185398")
            .setStateTime(Timestamp.newBuilder().build())
            .setCreator("creator1028554796")
            .putAllLabels(new HashMap<String, String>())
            .setRuntimeConfig(RuntimeConfig.newBuilder().build())
            .setEnvironmentConfig(EnvironmentConfig.newBuilder().build())
            .setOperation("operation1662702951")
            .addAllStateHistory(new ArrayList<Batch.StateHistory>())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("createBatchTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockService.addResponse(resultOperation);

    LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
    Batch batch = Batch.newBuilder().build();
    String batchId = "batchId-331744779";

    Batch actualResponse = client.createBatchAsync(parent, batch, batchId).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void createBatchExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
      Batch batch = Batch.newBuilder().build();
      String batchId = "batchId-331744779";
      client.createBatchAsync(parent, batch, batchId).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
    }
  }

  @Test
  public void createBatchTest2() throws Exception {
    Batch expectedResponse =
        Batch.newBuilder()
            .setName(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
            .setUuid("uuid3601339")
            .setCreateTime(Timestamp.newBuilder().build())
            .setRuntimeInfo(RuntimeInfo.newBuilder().build())
            .setStateMessage("stateMessage1128185398")
            .setStateTime(Timestamp.newBuilder().build())
            .setCreator("creator1028554796")
            .putAllLabels(new HashMap<String, String>())
            .setRuntimeConfig(RuntimeConfig.newBuilder().build())
            .setEnvironmentConfig(EnvironmentConfig.newBuilder().build())
            .setOperation("operation1662702951")
            .addAllStateHistory(new ArrayList<Batch.StateHistory>())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("createBatchTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockService.addResponse(resultOperation);

    String parent = "projects/project-5833/locations/location-5833";
    Batch batch = Batch.newBuilder().build();
    String batchId = "batchId-331744779";

    Batch actualResponse = client.createBatchAsync(parent, batch, batchId).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void createBatchExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "projects/project-5833/locations/location-5833";
      Batch batch = Batch.newBuilder().build();
      String batchId = "batchId-331744779";
      client.createBatchAsync(parent, batch, batchId).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
    }
  }

  @Test
  public void getBatchTest() throws Exception {
    Batch expectedResponse =
        Batch.newBuilder()
            .setName(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
            .setUuid("uuid3601339")
            .setCreateTime(Timestamp.newBuilder().build())
            .setRuntimeInfo(RuntimeInfo.newBuilder().build())
            .setStateMessage("stateMessage1128185398")
            .setStateTime(Timestamp.newBuilder().build())
            .setCreator("creator1028554796")
            .putAllLabels(new HashMap<String, String>())
            .setRuntimeConfig(RuntimeConfig.newBuilder().build())
            .setEnvironmentConfig(EnvironmentConfig.newBuilder().build())
            .setOperation("operation1662702951")
            .addAllStateHistory(new ArrayList<Batch.StateHistory>())
            .build();
    mockService.addResponse(expectedResponse);

    BatchName name = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    Batch actualResponse = client.getBatch(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void getBatchExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      BatchName name = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.getBatch(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getBatchTest2() throws Exception {
    Batch expectedResponse =
        Batch.newBuilder()
            .setName(BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]").toString())
            .setUuid("uuid3601339")
            .setCreateTime(Timestamp.newBuilder().build())
            .setRuntimeInfo(RuntimeInfo.newBuilder().build())
            .setStateMessage("stateMessage1128185398")
            .setStateTime(Timestamp.newBuilder().build())
            .setCreator("creator1028554796")
            .putAllLabels(new HashMap<String, String>())
            .setRuntimeConfig(RuntimeConfig.newBuilder().build())
            .setEnvironmentConfig(EnvironmentConfig.newBuilder().build())
            .setOperation("operation1662702951")
            .addAllStateHistory(new ArrayList<Batch.StateHistory>())
            .build();
    mockService.addResponse(expectedResponse);

    String name = "projects/project-1682/locations/location-1682/batches/batche-1682";

    Batch actualResponse = client.getBatch(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void getBatchExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name = "projects/project-1682/locations/location-1682/batches/batche-1682";
      client.getBatch(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listBatchesTest() throws Exception {
    Batch responsesElement = Batch.newBuilder().build();
    ListBatchesResponse expectedResponse =
        ListBatchesResponse.newBuilder()
            .setNextPageToken("")
            .addAllBatches(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");

    ListBatchesPagedResponse pagedListResponse = client.listBatches(parent);

    List<Batch> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getBatchesList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void listBatchesExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
      client.listBatches(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listBatchesTest2() throws Exception {
    Batch responsesElement = Batch.newBuilder().build();
    ListBatchesResponse expectedResponse =
        ListBatchesResponse.newBuilder()
            .setNextPageToken("")
            .addAllBatches(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String parent = "projects/project-5833/locations/location-5833";

    ListBatchesPagedResponse pagedListResponse = client.listBatches(parent);

    List<Batch> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getBatchesList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void listBatchesExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "projects/project-5833/locations/location-5833";
      client.listBatches(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteBatchTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockService.addResponse(expectedResponse);

    BatchName name = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    client.deleteBatch(name);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void deleteBatchExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      BatchName name = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.deleteBatch(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteBatchTest2() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockService.addResponse(expectedResponse);

    String name = "projects/project-1682/locations/location-1682/batches/batche-1682";

    client.deleteBatch(name);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void deleteBatchExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name = "projects/project-1682/locations/location-1682/batches/batche-1682";
      client.deleteBatch(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationsTest() throws Exception {
    SparkApplication responsesElement = SparkApplication.newBuilder().build();
    SearchSparkApplicationsResponse expectedResponse =
        SearchSparkApplicationsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplications(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    SearchSparkApplicationsPagedResponse pagedListResponse = client.searchSparkApplications(parent);

    List<SparkApplication> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.searchSparkApplications(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationsTest2() throws Exception {
    SparkApplication responsesElement = SparkApplication.newBuilder().build();
    SearchSparkApplicationsResponse expectedResponse =
        SearchSparkApplicationsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplications(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String parent = "projects/project-7891/locations/location-7891/batches/batche-7891";

    SearchSparkApplicationsPagedResponse pagedListResponse = client.searchSparkApplications(parent);

    List<SparkApplication> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String parent = "projects/project-7891/locations/location-7891/batches/batche-7891";
      client.searchSparkApplications(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationTest() throws Exception {
    AccessSparkApplicationResponse expectedResponse =
        AccessSparkApplicationResponse.newBuilder()
            .setApplication(ApplicationInfo.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    AccessSparkApplicationResponse actualResponse = client.accessSparkApplication(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.accessSparkApplication(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationTest2() throws Exception {
    AccessSparkApplicationResponse expectedResponse =
        AccessSparkApplicationResponse.newBuilder()
            .setApplication(ApplicationInfo.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";

    AccessSparkApplicationResponse actualResponse = client.accessSparkApplication(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.accessSparkApplication(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationTest3() throws Exception {
    AccessSparkApplicationResponse expectedResponse =
        AccessSparkApplicationResponse.newBuilder()
            .setApplication(ApplicationInfo.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    AccessSparkApplicationResponse actualResponse = client.accessSparkApplication(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.accessSparkApplication(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationTest4() throws Exception {
    AccessSparkApplicationResponse expectedResponse =
        AccessSparkApplicationResponse.newBuilder()
            .setApplication(ApplicationInfo.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";

    AccessSparkApplicationResponse actualResponse = client.accessSparkApplication(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      client.accessSparkApplication(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationJobsTest() throws Exception {
    JobData responsesElement = JobData.newBuilder().build();
    SearchSparkApplicationJobsResponse expectedResponse =
        SearchSparkApplicationJobsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationJobs(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    SearchSparkApplicationJobsPagedResponse pagedListResponse =
        client.searchSparkApplicationJobs(name, parent);

    List<JobData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationJobsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationJobsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.searchSparkApplicationJobs(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationJobsTest2() throws Exception {
    JobData responsesElement = JobData.newBuilder().build();
    SearchSparkApplicationJobsResponse expectedResponse =
        SearchSparkApplicationJobsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationJobs(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";

    SearchSparkApplicationJobsPagedResponse pagedListResponse =
        client.searchSparkApplicationJobs(name, parent);

    List<JobData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationJobsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationJobsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.searchSparkApplicationJobs(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationJobsTest3() throws Exception {
    JobData responsesElement = JobData.newBuilder().build();
    SearchSparkApplicationJobsResponse expectedResponse =
        SearchSparkApplicationJobsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationJobs(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    SearchSparkApplicationJobsPagedResponse pagedListResponse =
        client.searchSparkApplicationJobs(name, parent);

    List<JobData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationJobsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationJobsExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.searchSparkApplicationJobs(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationJobsTest4() throws Exception {
    JobData responsesElement = JobData.newBuilder().build();
    SearchSparkApplicationJobsResponse expectedResponse =
        SearchSparkApplicationJobsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationJobs(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";

    SearchSparkApplicationJobsPagedResponse pagedListResponse =
        client.searchSparkApplicationJobs(name, parent);

    List<JobData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationJobsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationJobsExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      client.searchSparkApplicationJobs(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationJobTest() throws Exception {
    AccessSparkApplicationJobResponse expectedResponse =
        AccessSparkApplicationJobResponse.newBuilder()
            .setJobData(JobData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long jobId = -1154752291;

    AccessSparkApplicationJobResponse actualResponse =
        client.accessSparkApplicationJob(name, parent, jobId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationJobExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long jobId = -1154752291;
      client.accessSparkApplicationJob(name, parent, jobId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationJobTest2() throws Exception {
    AccessSparkApplicationJobResponse expectedResponse =
        AccessSparkApplicationJobResponse.newBuilder()
            .setJobData(JobData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";
    long jobId = -1154752291;

    AccessSparkApplicationJobResponse actualResponse =
        client.accessSparkApplicationJob(name, parent, jobId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationJobExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      long jobId = -1154752291;
      client.accessSparkApplicationJob(name, parent, jobId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationJobTest3() throws Exception {
    AccessSparkApplicationJobResponse expectedResponse =
        AccessSparkApplicationJobResponse.newBuilder()
            .setJobData(JobData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long jobId = -1154752291;

    AccessSparkApplicationJobResponse actualResponse =
        client.accessSparkApplicationJob(name, parent, jobId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationJobExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long jobId = -1154752291;
      client.accessSparkApplicationJob(name, parent, jobId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationJobTest4() throws Exception {
    AccessSparkApplicationJobResponse expectedResponse =
        AccessSparkApplicationJobResponse.newBuilder()
            .setJobData(JobData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";
    long jobId = -1154752291;

    AccessSparkApplicationJobResponse actualResponse =
        client.accessSparkApplicationJob(name, parent, jobId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationJobExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      long jobId = -1154752291;
      client.accessSparkApplicationJob(name, parent, jobId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationStagesTest() throws Exception {
    StageData responsesElement = StageData.newBuilder().build();
    SearchSparkApplicationStagesResponse expectedResponse =
        SearchSparkApplicationStagesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStages(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    SearchSparkApplicationStagesPagedResponse pagedListResponse =
        client.searchSparkApplicationStages(name, parent);

    List<StageData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationStagesList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationStagesExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.searchSparkApplicationStages(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationStagesTest2() throws Exception {
    StageData responsesElement = StageData.newBuilder().build();
    SearchSparkApplicationStagesResponse expectedResponse =
        SearchSparkApplicationStagesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStages(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";

    SearchSparkApplicationStagesPagedResponse pagedListResponse =
        client.searchSparkApplicationStages(name, parent);

    List<StageData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationStagesList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationStagesExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.searchSparkApplicationStages(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationStagesTest3() throws Exception {
    StageData responsesElement = StageData.newBuilder().build();
    SearchSparkApplicationStagesResponse expectedResponse =
        SearchSparkApplicationStagesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStages(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    SearchSparkApplicationStagesPagedResponse pagedListResponse =
        client.searchSparkApplicationStages(name, parent);

    List<StageData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationStagesList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationStagesExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.searchSparkApplicationStages(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationStagesTest4() throws Exception {
    StageData responsesElement = StageData.newBuilder().build();
    SearchSparkApplicationStagesResponse expectedResponse =
        SearchSparkApplicationStagesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStages(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";

    SearchSparkApplicationStagesPagedResponse pagedListResponse =
        client.searchSparkApplicationStages(name, parent);

    List<StageData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getSparkApplicationStagesList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationStagesExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      client.searchSparkApplicationStages(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationStageAttemptsTest() throws Exception {
    StageData responsesElement = StageData.newBuilder().build();
    SearchSparkApplicationStageAttemptsResponse expectedResponse =
        SearchSparkApplicationStageAttemptsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageAttempts(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long stageId = 1306191356;

    SearchSparkApplicationStageAttemptsPagedResponse pagedListResponse =
        client.searchSparkApplicationStageAttempts(name, parent, stageId);

    List<StageData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageAttemptsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationStageAttemptsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long stageId = 1306191356;
      client.searchSparkApplicationStageAttempts(name, parent, stageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationStageAttemptsTest2() throws Exception {
    StageData responsesElement = StageData.newBuilder().build();
    SearchSparkApplicationStageAttemptsResponse expectedResponse =
        SearchSparkApplicationStageAttemptsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageAttempts(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";
    long stageId = 1306191356;

    SearchSparkApplicationStageAttemptsPagedResponse pagedListResponse =
        client.searchSparkApplicationStageAttempts(name, parent, stageId);

    List<StageData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageAttemptsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationStageAttemptsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      long stageId = 1306191356;
      client.searchSparkApplicationStageAttempts(name, parent, stageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationStageAttemptsTest3() throws Exception {
    StageData responsesElement = StageData.newBuilder().build();
    SearchSparkApplicationStageAttemptsResponse expectedResponse =
        SearchSparkApplicationStageAttemptsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageAttempts(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long stageId = 1306191356;

    SearchSparkApplicationStageAttemptsPagedResponse pagedListResponse =
        client.searchSparkApplicationStageAttempts(name, parent, stageId);

    List<StageData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageAttemptsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationStageAttemptsExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long stageId = 1306191356;
      client.searchSparkApplicationStageAttempts(name, parent, stageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationStageAttemptsTest4() throws Exception {
    StageData responsesElement = StageData.newBuilder().build();
    SearchSparkApplicationStageAttemptsResponse expectedResponse =
        SearchSparkApplicationStageAttemptsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageAttempts(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";
    long stageId = 1306191356;

    SearchSparkApplicationStageAttemptsPagedResponse pagedListResponse =
        client.searchSparkApplicationStageAttempts(name, parent, stageId);

    List<StageData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageAttemptsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationStageAttemptsExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      long stageId = 1306191356;
      client.searchSparkApplicationStageAttempts(name, parent, stageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationStageAttemptTest() throws Exception {
    AccessSparkApplicationStageAttemptResponse expectedResponse =
        AccessSparkApplicationStageAttemptResponse.newBuilder()
            .setStageData(StageData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    AccessSparkApplicationStageAttemptResponse actualResponse =
        client.accessSparkApplicationStageAttempt(name, parent, stageId, stageAttemptId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationStageAttemptExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.accessSparkApplicationStageAttempt(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationStageAttemptTest2() throws Exception {
    AccessSparkApplicationStageAttemptResponse expectedResponse =
        AccessSparkApplicationStageAttemptResponse.newBuilder()
            .setStageData(StageData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    AccessSparkApplicationStageAttemptResponse actualResponse =
        client.accessSparkApplicationStageAttempt(name, parent, stageId, stageAttemptId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationStageAttemptExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.accessSparkApplicationStageAttempt(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationStageAttemptTest3() throws Exception {
    AccessSparkApplicationStageAttemptResponse expectedResponse =
        AccessSparkApplicationStageAttemptResponse.newBuilder()
            .setStageData(StageData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    AccessSparkApplicationStageAttemptResponse actualResponse =
        client.accessSparkApplicationStageAttempt(name, parent, stageId, stageAttemptId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationStageAttemptExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.accessSparkApplicationStageAttempt(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationStageAttemptTest4() throws Exception {
    AccessSparkApplicationStageAttemptResponse expectedResponse =
        AccessSparkApplicationStageAttemptResponse.newBuilder()
            .setStageData(StageData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    AccessSparkApplicationStageAttemptResponse actualResponse =
        client.accessSparkApplicationStageAttempt(name, parent, stageId, stageAttemptId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationStageAttemptExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.accessSparkApplicationStageAttempt(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationStageAttemptTasksTest() throws Exception {
    TaskData responsesElement = TaskData.newBuilder().build();
    SearchSparkApplicationStageAttemptTasksResponse expectedResponse =
        SearchSparkApplicationStageAttemptTasksResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageAttemptTasks(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SearchSparkApplicationStageAttemptTasksPagedResponse pagedListResponse =
        client.searchSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);

    List<TaskData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageAttemptTasksList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationStageAttemptTasksExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.searchSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationStageAttemptTasksTest2() throws Exception {
    TaskData responsesElement = TaskData.newBuilder().build();
    SearchSparkApplicationStageAttemptTasksResponse expectedResponse =
        SearchSparkApplicationStageAttemptTasksResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageAttemptTasks(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SearchSparkApplicationStageAttemptTasksPagedResponse pagedListResponse =
        client.searchSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);

    List<TaskData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageAttemptTasksList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationStageAttemptTasksExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.searchSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationStageAttemptTasksTest3() throws Exception {
    TaskData responsesElement = TaskData.newBuilder().build();
    SearchSparkApplicationStageAttemptTasksResponse expectedResponse =
        SearchSparkApplicationStageAttemptTasksResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageAttemptTasks(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SearchSparkApplicationStageAttemptTasksPagedResponse pagedListResponse =
        client.searchSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);

    List<TaskData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageAttemptTasksList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationStageAttemptTasksExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.searchSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationStageAttemptTasksTest4() throws Exception {
    TaskData responsesElement = TaskData.newBuilder().build();
    SearchSparkApplicationStageAttemptTasksResponse expectedResponse =
        SearchSparkApplicationStageAttemptTasksResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageAttemptTasks(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SearchSparkApplicationStageAttemptTasksPagedResponse pagedListResponse =
        client.searchSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);

    List<TaskData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageAttemptTasksList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationStageAttemptTasksExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.searchSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationExecutorsTest() throws Exception {
    ExecutorSummary responsesElement = ExecutorSummary.newBuilder().build();
    SearchSparkApplicationExecutorsResponse expectedResponse =
        SearchSparkApplicationExecutorsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationExecutors(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    SearchSparkApplicationExecutorsPagedResponse pagedListResponse =
        client.searchSparkApplicationExecutors(name, parent);

    List<ExecutorSummary> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationExecutorsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationExecutorsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.searchSparkApplicationExecutors(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationExecutorsTest2() throws Exception {
    ExecutorSummary responsesElement = ExecutorSummary.newBuilder().build();
    SearchSparkApplicationExecutorsResponse expectedResponse =
        SearchSparkApplicationExecutorsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationExecutors(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";

    SearchSparkApplicationExecutorsPagedResponse pagedListResponse =
        client.searchSparkApplicationExecutors(name, parent);

    List<ExecutorSummary> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationExecutorsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationExecutorsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.searchSparkApplicationExecutors(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationExecutorsTest3() throws Exception {
    ExecutorSummary responsesElement = ExecutorSummary.newBuilder().build();
    SearchSparkApplicationExecutorsResponse expectedResponse =
        SearchSparkApplicationExecutorsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationExecutors(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    SearchSparkApplicationExecutorsPagedResponse pagedListResponse =
        client.searchSparkApplicationExecutors(name, parent);

    List<ExecutorSummary> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationExecutorsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationExecutorsExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.searchSparkApplicationExecutors(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationExecutorsTest4() throws Exception {
    ExecutorSummary responsesElement = ExecutorSummary.newBuilder().build();
    SearchSparkApplicationExecutorsResponse expectedResponse =
        SearchSparkApplicationExecutorsResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationExecutors(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";

    SearchSparkApplicationExecutorsPagedResponse pagedListResponse =
        client.searchSparkApplicationExecutors(name, parent);

    List<ExecutorSummary> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationExecutorsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationExecutorsExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      client.searchSparkApplicationExecutors(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationExecutorStageSummaryTest() throws Exception {
    ExecutorStageSummary responsesElement = ExecutorStageSummary.newBuilder().build();
    SearchSparkApplicationExecutorStageSummaryResponse expectedResponse =
        SearchSparkApplicationExecutorStageSummaryResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageExecutors(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SearchSparkApplicationExecutorStageSummaryPagedResponse pagedListResponse =
        client.searchSparkApplicationExecutorStageSummary(name, parent, stageId, stageAttemptId);

    List<ExecutorStageSummary> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageExecutorsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationExecutorStageSummaryExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.searchSparkApplicationExecutorStageSummary(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationExecutorStageSummaryTest2() throws Exception {
    ExecutorStageSummary responsesElement = ExecutorStageSummary.newBuilder().build();
    SearchSparkApplicationExecutorStageSummaryResponse expectedResponse =
        SearchSparkApplicationExecutorStageSummaryResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageExecutors(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SearchSparkApplicationExecutorStageSummaryPagedResponse pagedListResponse =
        client.searchSparkApplicationExecutorStageSummary(name, parent, stageId, stageAttemptId);

    List<ExecutorStageSummary> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageExecutorsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationExecutorStageSummaryExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.searchSparkApplicationExecutorStageSummary(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationExecutorStageSummaryTest3() throws Exception {
    ExecutorStageSummary responsesElement = ExecutorStageSummary.newBuilder().build();
    SearchSparkApplicationExecutorStageSummaryResponse expectedResponse =
        SearchSparkApplicationExecutorStageSummaryResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageExecutors(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SearchSparkApplicationExecutorStageSummaryPagedResponse pagedListResponse =
        client.searchSparkApplicationExecutorStageSummary(name, parent, stageId, stageAttemptId);

    List<ExecutorStageSummary> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageExecutorsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationExecutorStageSummaryExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.searchSparkApplicationExecutorStageSummary(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationExecutorStageSummaryTest4() throws Exception {
    ExecutorStageSummary responsesElement = ExecutorStageSummary.newBuilder().build();
    SearchSparkApplicationExecutorStageSummaryResponse expectedResponse =
        SearchSparkApplicationExecutorStageSummaryResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationStageExecutors(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SearchSparkApplicationExecutorStageSummaryPagedResponse pagedListResponse =
        client.searchSparkApplicationExecutorStageSummary(name, parent, stageId, stageAttemptId);

    List<ExecutorStageSummary> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationStageExecutorsList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationExecutorStageSummaryExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.searchSparkApplicationExecutorStageSummary(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationSqlQueriesTest() throws Exception {
    SqlExecutionUiData responsesElement = SqlExecutionUiData.newBuilder().build();
    SearchSparkApplicationSqlQueriesResponse expectedResponse =
        SearchSparkApplicationSqlQueriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationSqlQueries(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    SearchSparkApplicationSqlQueriesPagedResponse pagedListResponse =
        client.searchSparkApplicationSqlQueries(name, parent);

    List<SqlExecutionUiData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationSqlQueriesList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationSqlQueriesExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.searchSparkApplicationSqlQueries(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationSqlQueriesTest2() throws Exception {
    SqlExecutionUiData responsesElement = SqlExecutionUiData.newBuilder().build();
    SearchSparkApplicationSqlQueriesResponse expectedResponse =
        SearchSparkApplicationSqlQueriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationSqlQueries(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";

    SearchSparkApplicationSqlQueriesPagedResponse pagedListResponse =
        client.searchSparkApplicationSqlQueries(name, parent);

    List<SqlExecutionUiData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationSqlQueriesList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationSqlQueriesExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.searchSparkApplicationSqlQueries(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationSqlQueriesTest3() throws Exception {
    SqlExecutionUiData responsesElement = SqlExecutionUiData.newBuilder().build();
    SearchSparkApplicationSqlQueriesResponse expectedResponse =
        SearchSparkApplicationSqlQueriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationSqlQueries(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    SearchSparkApplicationSqlQueriesPagedResponse pagedListResponse =
        client.searchSparkApplicationSqlQueries(name, parent);

    List<SqlExecutionUiData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationSqlQueriesList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationSqlQueriesExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.searchSparkApplicationSqlQueries(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationSqlQueriesTest4() throws Exception {
    SqlExecutionUiData responsesElement = SqlExecutionUiData.newBuilder().build();
    SearchSparkApplicationSqlQueriesResponse expectedResponse =
        SearchSparkApplicationSqlQueriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationSqlQueries(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";

    SearchSparkApplicationSqlQueriesPagedResponse pagedListResponse =
        client.searchSparkApplicationSqlQueries(name, parent);

    List<SqlExecutionUiData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationSqlQueriesList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationSqlQueriesExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      client.searchSparkApplicationSqlQueries(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationSqlQueryTest() throws Exception {
    AccessSparkApplicationSqlQueryResponse expectedResponse =
        AccessSparkApplicationSqlQueryResponse.newBuilder()
            .setExecutionData(SqlExecutionUiData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long executionId = -1217171550;

    AccessSparkApplicationSqlQueryResponse actualResponse =
        client.accessSparkApplicationSqlQuery(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationSqlQueryExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long executionId = -1217171550;
      client.accessSparkApplicationSqlQuery(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationSqlQueryTest2() throws Exception {
    AccessSparkApplicationSqlQueryResponse expectedResponse =
        AccessSparkApplicationSqlQueryResponse.newBuilder()
            .setExecutionData(SqlExecutionUiData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";
    long executionId = -1217171550;

    AccessSparkApplicationSqlQueryResponse actualResponse =
        client.accessSparkApplicationSqlQuery(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationSqlQueryExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      long executionId = -1217171550;
      client.accessSparkApplicationSqlQuery(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationSqlQueryTest3() throws Exception {
    AccessSparkApplicationSqlQueryResponse expectedResponse =
        AccessSparkApplicationSqlQueryResponse.newBuilder()
            .setExecutionData(SqlExecutionUiData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long executionId = -1217171550;

    AccessSparkApplicationSqlQueryResponse actualResponse =
        client.accessSparkApplicationSqlQuery(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationSqlQueryExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long executionId = -1217171550;
      client.accessSparkApplicationSqlQuery(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationSqlQueryTest4() throws Exception {
    AccessSparkApplicationSqlQueryResponse expectedResponse =
        AccessSparkApplicationSqlQueryResponse.newBuilder()
            .setExecutionData(SqlExecutionUiData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";
    long executionId = -1217171550;

    AccessSparkApplicationSqlQueryResponse actualResponse =
        client.accessSparkApplicationSqlQuery(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationSqlQueryExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      long executionId = -1217171550;
      client.accessSparkApplicationSqlQuery(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationSqlSparkPlanGraphTest() throws Exception {
    AccessSparkApplicationSqlSparkPlanGraphResponse expectedResponse =
        AccessSparkApplicationSqlSparkPlanGraphResponse.newBuilder()
            .setSparkPlanGraph(SparkPlanGraph.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long executionId = -1217171550;

    AccessSparkApplicationSqlSparkPlanGraphResponse actualResponse =
        client.accessSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationSqlSparkPlanGraphExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long executionId = -1217171550;
      client.accessSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationSqlSparkPlanGraphTest2() throws Exception {
    AccessSparkApplicationSqlSparkPlanGraphResponse expectedResponse =
        AccessSparkApplicationSqlSparkPlanGraphResponse.newBuilder()
            .setSparkPlanGraph(SparkPlanGraph.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";
    long executionId = -1217171550;

    AccessSparkApplicationSqlSparkPlanGraphResponse actualResponse =
        client.accessSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationSqlSparkPlanGraphExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      long executionId = -1217171550;
      client.accessSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationSqlSparkPlanGraphTest3() throws Exception {
    AccessSparkApplicationSqlSparkPlanGraphResponse expectedResponse =
        AccessSparkApplicationSqlSparkPlanGraphResponse.newBuilder()
            .setSparkPlanGraph(SparkPlanGraph.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long executionId = -1217171550;

    AccessSparkApplicationSqlSparkPlanGraphResponse actualResponse =
        client.accessSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationSqlSparkPlanGraphExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long executionId = -1217171550;
      client.accessSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationSqlSparkPlanGraphTest4() throws Exception {
    AccessSparkApplicationSqlSparkPlanGraphResponse expectedResponse =
        AccessSparkApplicationSqlSparkPlanGraphResponse.newBuilder()
            .setSparkPlanGraph(SparkPlanGraph.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";
    long executionId = -1217171550;

    AccessSparkApplicationSqlSparkPlanGraphResponse actualResponse =
        client.accessSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationSqlSparkPlanGraphExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      long executionId = -1217171550;
      client.accessSparkApplicationSqlSparkPlanGraph(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationStageRddOperationGraphTest() throws Exception {
    AccessSparkApplicationStageRddOperationGraphResponse expectedResponse =
        AccessSparkApplicationStageRddOperationGraphResponse.newBuilder()
            .setRddOperationGraph(RddOperationGraph.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long stageId = 1306191356;

    AccessSparkApplicationStageRddOperationGraphResponse actualResponse =
        client.accessSparkApplicationStageRddOperationGraph(name, parent, stageId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationStageRddOperationGraphExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long stageId = 1306191356;
      client.accessSparkApplicationStageRddOperationGraph(name, parent, stageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationStageRddOperationGraphTest2() throws Exception {
    AccessSparkApplicationStageRddOperationGraphResponse expectedResponse =
        AccessSparkApplicationStageRddOperationGraphResponse.newBuilder()
            .setRddOperationGraph(RddOperationGraph.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";
    long stageId = 1306191356;

    AccessSparkApplicationStageRddOperationGraphResponse actualResponse =
        client.accessSparkApplicationStageRddOperationGraph(name, parent, stageId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationStageRddOperationGraphExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      long stageId = 1306191356;
      client.accessSparkApplicationStageRddOperationGraph(name, parent, stageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationStageRddOperationGraphTest3() throws Exception {
    AccessSparkApplicationStageRddOperationGraphResponse expectedResponse =
        AccessSparkApplicationStageRddOperationGraphResponse.newBuilder()
            .setRddOperationGraph(RddOperationGraph.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long stageId = 1306191356;

    AccessSparkApplicationStageRddOperationGraphResponse actualResponse =
        client.accessSparkApplicationStageRddOperationGraph(name, parent, stageId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationStageRddOperationGraphExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long stageId = 1306191356;
      client.accessSparkApplicationStageRddOperationGraph(name, parent, stageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationStageRddOperationGraphTest4() throws Exception {
    AccessSparkApplicationStageRddOperationGraphResponse expectedResponse =
        AccessSparkApplicationStageRddOperationGraphResponse.newBuilder()
            .setRddOperationGraph(RddOperationGraph.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";
    long stageId = 1306191356;

    AccessSparkApplicationStageRddOperationGraphResponse actualResponse =
        client.accessSparkApplicationStageRddOperationGraph(name, parent, stageId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationStageRddOperationGraphExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      long stageId = 1306191356;
      client.accessSparkApplicationStageRddOperationGraph(name, parent, stageId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationEnvironmentInfoTest() throws Exception {
    AccessSparkApplicationEnvironmentInfoResponse expectedResponse =
        AccessSparkApplicationEnvironmentInfoResponse.newBuilder()
            .setApplicationEnvironmentInfo(ApplicationEnvironmentInfo.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    AccessSparkApplicationEnvironmentInfoResponse actualResponse =
        client.accessSparkApplicationEnvironmentInfo(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationEnvironmentInfoExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.accessSparkApplicationEnvironmentInfo(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationEnvironmentInfoTest2() throws Exception {
    AccessSparkApplicationEnvironmentInfoResponse expectedResponse =
        AccessSparkApplicationEnvironmentInfoResponse.newBuilder()
            .setApplicationEnvironmentInfo(ApplicationEnvironmentInfo.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";

    AccessSparkApplicationEnvironmentInfoResponse actualResponse =
        client.accessSparkApplicationEnvironmentInfo(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationEnvironmentInfoExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.accessSparkApplicationEnvironmentInfo(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationEnvironmentInfoTest3() throws Exception {
    AccessSparkApplicationEnvironmentInfoResponse expectedResponse =
        AccessSparkApplicationEnvironmentInfoResponse.newBuilder()
            .setApplicationEnvironmentInfo(ApplicationEnvironmentInfo.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    AccessSparkApplicationEnvironmentInfoResponse actualResponse =
        client.accessSparkApplicationEnvironmentInfo(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationEnvironmentInfoExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.accessSparkApplicationEnvironmentInfo(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationEnvironmentInfoTest4() throws Exception {
    AccessSparkApplicationEnvironmentInfoResponse expectedResponse =
        AccessSparkApplicationEnvironmentInfoResponse.newBuilder()
            .setApplicationEnvironmentInfo(ApplicationEnvironmentInfo.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";

    AccessSparkApplicationEnvironmentInfoResponse actualResponse =
        client.accessSparkApplicationEnvironmentInfo(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationEnvironmentInfoExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      client.accessSparkApplicationEnvironmentInfo(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSparkApplicationJobsTest() throws Exception {
    SummarizeSparkApplicationJobsResponse expectedResponse =
        SummarizeSparkApplicationJobsResponse.newBuilder()
            .setJobsSummary(JobsSummary.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    SummarizeSparkApplicationJobsResponse actualResponse =
        client.summarizeSparkApplicationJobs(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void summarizeSparkApplicationJobsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.summarizeSparkApplicationJobs(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSparkApplicationJobsTest2() throws Exception {
    SummarizeSparkApplicationJobsResponse expectedResponse =
        SummarizeSparkApplicationJobsResponse.newBuilder()
            .setJobsSummary(JobsSummary.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";

    SummarizeSparkApplicationJobsResponse actualResponse =
        client.summarizeSparkApplicationJobs(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void summarizeSparkApplicationJobsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.summarizeSparkApplicationJobs(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSparkApplicationJobsTest3() throws Exception {
    SummarizeSparkApplicationJobsResponse expectedResponse =
        SummarizeSparkApplicationJobsResponse.newBuilder()
            .setJobsSummary(JobsSummary.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    SummarizeSparkApplicationJobsResponse actualResponse =
        client.summarizeSparkApplicationJobs(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void summarizeSparkApplicationJobsExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.summarizeSparkApplicationJobs(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSparkApplicationJobsTest4() throws Exception {
    SummarizeSparkApplicationJobsResponse expectedResponse =
        SummarizeSparkApplicationJobsResponse.newBuilder()
            .setJobsSummary(JobsSummary.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";

    SummarizeSparkApplicationJobsResponse actualResponse =
        client.summarizeSparkApplicationJobs(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void summarizeSparkApplicationJobsExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      client.summarizeSparkApplicationJobs(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSparkApplicationStagesTest() throws Exception {
    SummarizeSparkApplicationStagesResponse expectedResponse =
        SummarizeSparkApplicationStagesResponse.newBuilder()
            .setStagesSummary(StagesSummary.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    SummarizeSparkApplicationStagesResponse actualResponse =
        client.summarizeSparkApplicationStages(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void summarizeSparkApplicationStagesExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.summarizeSparkApplicationStages(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSparkApplicationStagesTest2() throws Exception {
    SummarizeSparkApplicationStagesResponse expectedResponse =
        SummarizeSparkApplicationStagesResponse.newBuilder()
            .setStagesSummary(StagesSummary.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";

    SummarizeSparkApplicationStagesResponse actualResponse =
        client.summarizeSparkApplicationStages(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void summarizeSparkApplicationStagesExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.summarizeSparkApplicationStages(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSparkApplicationStagesTest3() throws Exception {
    SummarizeSparkApplicationStagesResponse expectedResponse =
        SummarizeSparkApplicationStagesResponse.newBuilder()
            .setStagesSummary(StagesSummary.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    SummarizeSparkApplicationStagesResponse actualResponse =
        client.summarizeSparkApplicationStages(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void summarizeSparkApplicationStagesExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.summarizeSparkApplicationStages(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSparkApplicationStagesTest4() throws Exception {
    SummarizeSparkApplicationStagesResponse expectedResponse =
        SummarizeSparkApplicationStagesResponse.newBuilder()
            .setStagesSummary(StagesSummary.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";

    SummarizeSparkApplicationStagesResponse actualResponse =
        client.summarizeSparkApplicationStages(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void summarizeSparkApplicationStagesExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      client.summarizeSparkApplicationStages(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSparkApplicationStageAttemptTasksTest() throws Exception {
    SummarizeSparkApplicationStageAttemptTasksResponse expectedResponse =
        SummarizeSparkApplicationStageAttemptTasksResponse.newBuilder()
            .setStageAttemptTasksSummary(StageAttemptTasksSummary.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SummarizeSparkApplicationStageAttemptTasksResponse actualResponse =
        client.summarizeSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void summarizeSparkApplicationStageAttemptTasksExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.summarizeSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSparkApplicationStageAttemptTasksTest2() throws Exception {
    SummarizeSparkApplicationStageAttemptTasksResponse expectedResponse =
        SummarizeSparkApplicationStageAttemptTasksResponse.newBuilder()
            .setStageAttemptTasksSummary(StageAttemptTasksSummary.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SummarizeSparkApplicationStageAttemptTasksResponse actualResponse =
        client.summarizeSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void summarizeSparkApplicationStageAttemptTasksExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.summarizeSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSparkApplicationStageAttemptTasksTest3() throws Exception {
    SummarizeSparkApplicationStageAttemptTasksResponse expectedResponse =
        SummarizeSparkApplicationStageAttemptTasksResponse.newBuilder()
            .setStageAttemptTasksSummary(StageAttemptTasksSummary.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SummarizeSparkApplicationStageAttemptTasksResponse actualResponse =
        client.summarizeSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void summarizeSparkApplicationStageAttemptTasksExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.summarizeSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSparkApplicationStageAttemptTasksTest4() throws Exception {
    SummarizeSparkApplicationStageAttemptTasksResponse expectedResponse =
        SummarizeSparkApplicationStageAttemptTasksResponse.newBuilder()
            .setStageAttemptTasksSummary(StageAttemptTasksSummary.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";
    long stageId = 1306191356;
    int stageAttemptId = 1371338670;

    SummarizeSparkApplicationStageAttemptTasksResponse actualResponse =
        client.summarizeSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void summarizeSparkApplicationStageAttemptTasksExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      long stageId = 1306191356;
      int stageAttemptId = 1371338670;
      client.summarizeSparkApplicationStageAttemptTasks(name, parent, stageId, stageAttemptId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSparkApplicationExecutorsTest() throws Exception {
    SummarizeSparkApplicationExecutorsResponse expectedResponse =
        SummarizeSparkApplicationExecutorsResponse.newBuilder()
            .setApplicationId("applicationId-1011352949")
            .setActiveExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .setDeadExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .setTotalExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    SummarizeSparkApplicationExecutorsResponse actualResponse =
        client.summarizeSparkApplicationExecutors(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void summarizeSparkApplicationExecutorsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.summarizeSparkApplicationExecutors(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSparkApplicationExecutorsTest2() throws Exception {
    SummarizeSparkApplicationExecutorsResponse expectedResponse =
        SummarizeSparkApplicationExecutorsResponse.newBuilder()
            .setApplicationId("applicationId-1011352949")
            .setActiveExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .setDeadExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .setTotalExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";

    SummarizeSparkApplicationExecutorsResponse actualResponse =
        client.summarizeSparkApplicationExecutors(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void summarizeSparkApplicationExecutorsExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.summarizeSparkApplicationExecutors(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSparkApplicationExecutorsTest3() throws Exception {
    SummarizeSparkApplicationExecutorsResponse expectedResponse =
        SummarizeSparkApplicationExecutorsResponse.newBuilder()
            .setApplicationId("applicationId-1011352949")
            .setActiveExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .setDeadExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .setTotalExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    SummarizeSparkApplicationExecutorsResponse actualResponse =
        client.summarizeSparkApplicationExecutors(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void summarizeSparkApplicationExecutorsExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.summarizeSparkApplicationExecutors(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void summarizeSparkApplicationExecutorsTest4() throws Exception {
    SummarizeSparkApplicationExecutorsResponse expectedResponse =
        SummarizeSparkApplicationExecutorsResponse.newBuilder()
            .setApplicationId("applicationId-1011352949")
            .setActiveExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .setDeadExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .setTotalExecutorSummary(ConsolidatedExecutorSummary.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";

    SummarizeSparkApplicationExecutorsResponse actualResponse =
        client.summarizeSparkApplicationExecutors(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void summarizeSparkApplicationExecutorsExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      client.summarizeSparkApplicationExecutors(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationNativeSqlQueriesTest() throws Exception {
    NativeSqlExecutionUiData responsesElement = NativeSqlExecutionUiData.newBuilder().build();
    SearchSparkApplicationNativeSqlQueriesResponse expectedResponse =
        SearchSparkApplicationNativeSqlQueriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationNativeSqlQueries(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    SearchSparkApplicationNativeSqlQueriesPagedResponse pagedListResponse =
        client.searchSparkApplicationNativeSqlQueries(name, parent);

    List<NativeSqlExecutionUiData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationNativeSqlQueriesList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationNativeSqlQueriesExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.searchSparkApplicationNativeSqlQueries(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationNativeSqlQueriesTest2() throws Exception {
    NativeSqlExecutionUiData responsesElement = NativeSqlExecutionUiData.newBuilder().build();
    SearchSparkApplicationNativeSqlQueriesResponse expectedResponse =
        SearchSparkApplicationNativeSqlQueriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationNativeSqlQueries(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";

    SearchSparkApplicationNativeSqlQueriesPagedResponse pagedListResponse =
        client.searchSparkApplicationNativeSqlQueries(name, parent);

    List<NativeSqlExecutionUiData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationNativeSqlQueriesList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationNativeSqlQueriesExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.searchSparkApplicationNativeSqlQueries(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationNativeSqlQueriesTest3() throws Exception {
    NativeSqlExecutionUiData responsesElement = NativeSqlExecutionUiData.newBuilder().build();
    SearchSparkApplicationNativeSqlQueriesResponse expectedResponse =
        SearchSparkApplicationNativeSqlQueriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationNativeSqlQueries(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    SearchSparkApplicationNativeSqlQueriesPagedResponse pagedListResponse =
        client.searchSparkApplicationNativeSqlQueries(name, parent);

    List<NativeSqlExecutionUiData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationNativeSqlQueriesList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationNativeSqlQueriesExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.searchSparkApplicationNativeSqlQueries(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void searchSparkApplicationNativeSqlQueriesTest4() throws Exception {
    NativeSqlExecutionUiData responsesElement = NativeSqlExecutionUiData.newBuilder().build();
    SearchSparkApplicationNativeSqlQueriesResponse expectedResponse =
        SearchSparkApplicationNativeSqlQueriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllSparkApplicationNativeSqlQueries(Arrays.asList(responsesElement))
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";

    SearchSparkApplicationNativeSqlQueriesPagedResponse pagedListResponse =
        client.searchSparkApplicationNativeSqlQueries(name, parent);

    List<NativeSqlExecutionUiData> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getSparkApplicationNativeSqlQueriesList().get(0), resources.get(0));

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void searchSparkApplicationNativeSqlQueriesExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      client.searchSparkApplicationNativeSqlQueries(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationNativeSqlQueryTest() throws Exception {
    AccessSparkApplicationNativeSqlQueryResponse expectedResponse =
        AccessSparkApplicationNativeSqlQueryResponse.newBuilder()
            .setExecutionData(NativeSqlExecutionUiData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long executionId = -1217171550;

    AccessSparkApplicationNativeSqlQueryResponse actualResponse =
        client.accessSparkApplicationNativeSqlQuery(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationNativeSqlQueryExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long executionId = -1217171550;
      client.accessSparkApplicationNativeSqlQuery(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationNativeSqlQueryTest2() throws Exception {
    AccessSparkApplicationNativeSqlQueryResponse expectedResponse =
        AccessSparkApplicationNativeSqlQueryResponse.newBuilder()
            .setExecutionData(NativeSqlExecutionUiData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";
    long executionId = -1217171550;

    AccessSparkApplicationNativeSqlQueryResponse actualResponse =
        client.accessSparkApplicationNativeSqlQuery(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationNativeSqlQueryExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      long executionId = -1217171550;
      client.accessSparkApplicationNativeSqlQuery(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationNativeSqlQueryTest3() throws Exception {
    AccessSparkApplicationNativeSqlQueryResponse expectedResponse =
        AccessSparkApplicationNativeSqlQueryResponse.newBuilder()
            .setExecutionData(NativeSqlExecutionUiData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
    long executionId = -1217171550;

    AccessSparkApplicationNativeSqlQueryResponse actualResponse =
        client.accessSparkApplicationNativeSqlQuery(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationNativeSqlQueryExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      long executionId = -1217171550;
      client.accessSparkApplicationNativeSqlQuery(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationNativeSqlQueryTest4() throws Exception {
    AccessSparkApplicationNativeSqlQueryResponse expectedResponse =
        AccessSparkApplicationNativeSqlQueryResponse.newBuilder()
            .setExecutionData(NativeSqlExecutionUiData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";
    long executionId = -1217171550;

    AccessSparkApplicationNativeSqlQueryResponse actualResponse =
        client.accessSparkApplicationNativeSqlQuery(name, parent, executionId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationNativeSqlQueryExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      long executionId = -1217171550;
      client.accessSparkApplicationNativeSqlQuery(name, parent, executionId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationNativeBuildInfoTest() throws Exception {
    AccessSparkApplicationNativeBuildInfoResponse expectedResponse =
        AccessSparkApplicationNativeBuildInfoResponse.newBuilder()
            .setBuildInfo(NativeBuildInfoUiData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    AccessSparkApplicationNativeBuildInfoResponse actualResponse =
        client.accessSparkApplicationNativeBuildInfo(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationNativeBuildInfoExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.accessSparkApplicationNativeBuildInfo(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationNativeBuildInfoTest2() throws Exception {
    AccessSparkApplicationNativeBuildInfoResponse expectedResponse =
        AccessSparkApplicationNativeBuildInfoResponse.newBuilder()
            .setBuildInfo(NativeBuildInfoUiData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    SparkApplicationName name =
        SparkApplicationName.ofProjectLocationBatchApplicationName(
            "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
    String parent = "parent-995424086";

    AccessSparkApplicationNativeBuildInfoResponse actualResponse =
        client.accessSparkApplicationNativeBuildInfo(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationNativeBuildInfoExceptionTest2() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SparkApplicationName name =
          SparkApplicationName.ofProjectLocationBatchApplicationName(
              "[PROJECT]", "[LOCATION]", "[BATCH]", "[APPLICATION]");
      String parent = "parent-995424086";
      client.accessSparkApplicationNativeBuildInfo(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationNativeBuildInfoTest3() throws Exception {
    AccessSparkApplicationNativeBuildInfoResponse expectedResponse =
        AccessSparkApplicationNativeBuildInfoResponse.newBuilder()
            .setBuildInfo(NativeBuildInfoUiData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");

    AccessSparkApplicationNativeBuildInfoResponse actualResponse =
        client.accessSparkApplicationNativeBuildInfo(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationNativeBuildInfoExceptionTest3() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      BatchName parent = BatchName.of("[PROJECT]", "[LOCATION]", "[BATCH]");
      client.accessSparkApplicationNativeBuildInfo(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void accessSparkApplicationNativeBuildInfoTest4() throws Exception {
    AccessSparkApplicationNativeBuildInfoResponse expectedResponse =
        AccessSparkApplicationNativeBuildInfoResponse.newBuilder()
            .setBuildInfo(NativeBuildInfoUiData.newBuilder().build())
            .build();
    mockService.addResponse(expectedResponse);

    String name =
        "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
    String parent = "parent-995424086";

    AccessSparkApplicationNativeBuildInfoResponse actualResponse =
        client.accessSparkApplicationNativeBuildInfo(name, parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void accessSparkApplicationNativeBuildInfoExceptionTest4() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      String name =
          "projects/project-282/locations/location-282/batches/batche-282/sparkApplications/sparkApplication-282";
      String parent = "parent-995424086";
      client.accessSparkApplicationNativeBuildInfo(name, parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void setIamPolicyTest() throws Exception {
    Policy expectedResponse =
        Policy.newBuilder()
            .setVersion(351608024)
            .addAllBindings(new ArrayList<Binding>())
            .addAllAuditConfigs(new ArrayList<AuditConfig>())
            .setEtag(ByteString.EMPTY)
            .build();
    mockService.addResponse(expectedResponse);

    SetIamPolicyRequest request =
        SetIamPolicyRequest.newBuilder()
            .setResource(
                AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
                        "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
                    .toString())
            .setPolicy(Policy.newBuilder().build())
            .setUpdateMask(FieldMask.newBuilder().build())
            .build();

    Policy actualResponse = client.setIamPolicy(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void setIamPolicyExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      SetIamPolicyRequest request =
          SetIamPolicyRequest.newBuilder()
              .setResource(
                  AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
                          "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
                      .toString())
              .setPolicy(Policy.newBuilder().build())
              .setUpdateMask(FieldMask.newBuilder().build())
              .build();
      client.setIamPolicy(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getIamPolicyTest() throws Exception {
    Policy expectedResponse =
        Policy.newBuilder()
            .setVersion(351608024)
            .addAllBindings(new ArrayList<Binding>())
            .addAllAuditConfigs(new ArrayList<AuditConfig>())
            .setEtag(ByteString.EMPTY)
            .build();
    mockService.addResponse(expectedResponse);

    GetIamPolicyRequest request =
        GetIamPolicyRequest.newBuilder()
            .setResource(
                AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
                        "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
                    .toString())
            .setOptions(GetPolicyOptions.newBuilder().build())
            .build();

    Policy actualResponse = client.getIamPolicy(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void getIamPolicyExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      GetIamPolicyRequest request =
          GetIamPolicyRequest.newBuilder()
              .setResource(
                  AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
                          "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
                      .toString())
              .setOptions(GetPolicyOptions.newBuilder().build())
              .build();
      client.getIamPolicy(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void testIamPermissionsTest() throws Exception {
    TestIamPermissionsResponse expectedResponse =
        TestIamPermissionsResponse.newBuilder().addAllPermissions(new ArrayList<String>()).build();
    mockService.addResponse(expectedResponse);

    TestIamPermissionsRequest request =
        TestIamPermissionsRequest.newBuilder()
            .setResource(
                AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
                        "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
                    .toString())
            .addAllPermissions(new ArrayList<String>())
            .build();

    TestIamPermissionsResponse actualResponse = client.testIamPermissions(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<String> actualRequests = mockService.getRequestPaths();
    Assert.assertEquals(1, actualRequests.size());

    String apiClientHeaderKey =
        mockService
            .getRequestHeaders()
            .get(ApiClientHeaderProvider.getDefaultApiClientHeaderKey())
            .iterator()
            .next();
    Assert.assertTrue(
        GaxHttpJsonProperties.getDefaultApiClientHeaderPattern()
            .matcher(apiClientHeaderKey)
            .matches());
  }

  @Test
  public void testIamPermissionsExceptionTest() throws Exception {
    ApiException exception =
        ApiExceptionFactory.createException(
            new Exception(), FakeStatusCode.of(StatusCode.Code.INVALID_ARGUMENT), false);
    mockService.addException(exception);

    try {
      TestIamPermissionsRequest request =
          TestIamPermissionsRequest.newBuilder()
              .setResource(
                  AutoscalingPolicyName.ofProjectRegionAutoscalingPolicyName(
                          "[PROJECT]", "[REGION]", "[AUTOSCALING_POLICY]")
                      .toString())
              .addAllPermissions(new ArrayList<String>())
              .build();
      client.testIamPermissions(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }
}
