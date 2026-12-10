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

package com.google.cloud.devtools.cloudbuild.v1;

import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListBitbucketServerConfigsPagedResponse;
import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListBitbucketServerRepositoriesPagedResponse;
import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListBuildTriggersPagedResponse;
import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListBuildsPagedResponse;
import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListWorkerPoolsPagedResponse;

import com.google.api.HttpBody;
import com.google.api.gax.core.NoCredentialsProvider;
import com.google.api.gax.grpc.GaxGrpcProperties;
import com.google.api.gax.grpc.testing.LocalChannelProvider;
import com.google.api.gax.grpc.testing.MockGrpcService;
import com.google.api.gax.grpc.testing.MockServiceHelper;
import com.google.api.gax.rpc.ApiClientHeaderProvider;
import com.google.api.gax.rpc.InvalidArgumentException;
import com.google.api.gax.rpc.StatusCode;
import com.google.cloudbuild.v1.ApprovalConfig;
import com.google.cloudbuild.v1.ApprovalResult;
import com.google.cloudbuild.v1.ApproveBuildRequest;
import com.google.cloudbuild.v1.Artifacts;
import com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesRequest;
import com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesResponse;
import com.google.cloudbuild.v1.BitbucketServerConfig;
import com.google.cloudbuild.v1.BitbucketServerConfigName;
import com.google.cloudbuild.v1.BitbucketServerConnectedRepository;
import com.google.cloudbuild.v1.BitbucketServerRepository;
import com.google.cloudbuild.v1.BitbucketServerRepositoryId;
import com.google.cloudbuild.v1.BitbucketServerSecrets;
import com.google.cloudbuild.v1.BitbucketServerTriggerConfig;
import com.google.cloudbuild.v1.Build;
import com.google.cloudbuild.v1.BuildApproval;
import com.google.cloudbuild.v1.BuildName;
import com.google.cloudbuild.v1.BuildOptions;
import com.google.cloudbuild.v1.BuildStep;
import com.google.cloudbuild.v1.BuildTrigger;
import com.google.cloudbuild.v1.BuildTriggerName;
import com.google.cloudbuild.v1.CancelBuildRequest;
import com.google.cloudbuild.v1.CreateBitbucketServerConfigRequest;
import com.google.cloudbuild.v1.CreateBuildRequest;
import com.google.cloudbuild.v1.CreateBuildTriggerRequest;
import com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigRequest;
import com.google.cloudbuild.v1.CreateWorkerPoolRequest;
import com.google.cloudbuild.v1.DefaultServiceAccount;
import com.google.cloudbuild.v1.DefaultServiceAccountName;
import com.google.cloudbuild.v1.DeleteBitbucketServerConfigRequest;
import com.google.cloudbuild.v1.DeleteBuildTriggerRequest;
import com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigRequest;
import com.google.cloudbuild.v1.DeleteWorkerPoolRequest;
import com.google.cloudbuild.v1.Dependency;
import com.google.cloudbuild.v1.DeveloperConnectEventConfig;
import com.google.cloudbuild.v1.EventType;
import com.google.cloudbuild.v1.GetBitbucketServerConfigRequest;
import com.google.cloudbuild.v1.GetBuildRequest;
import com.google.cloudbuild.v1.GetBuildTriggerRequest;
import com.google.cloudbuild.v1.GetDefaultServiceAccountRequest;
import com.google.cloudbuild.v1.GetGitHubEnterpriseConfigRequest;
import com.google.cloudbuild.v1.GetWorkerPoolRequest;
import com.google.cloudbuild.v1.GitConfig;
import com.google.cloudbuild.v1.GitHubEnterpriseConfig;
import com.google.cloudbuild.v1.GitHubEnterpriseSecrets;
import com.google.cloudbuild.v1.GitHubEventsConfig;
import com.google.cloudbuild.v1.GitRepoSource;
import com.google.cloudbuild.v1.ListBitbucketServerConfigsRequest;
import com.google.cloudbuild.v1.ListBitbucketServerConfigsResponse;
import com.google.cloudbuild.v1.ListBitbucketServerRepositoriesRequest;
import com.google.cloudbuild.v1.ListBitbucketServerRepositoriesResponse;
import com.google.cloudbuild.v1.ListBuildTriggersRequest;
import com.google.cloudbuild.v1.ListBuildTriggersResponse;
import com.google.cloudbuild.v1.ListBuildsRequest;
import com.google.cloudbuild.v1.ListBuildsResponse;
import com.google.cloudbuild.v1.ListGithubEnterpriseConfigsRequest;
import com.google.cloudbuild.v1.ListGithubEnterpriseConfigsResponse;
import com.google.cloudbuild.v1.ListWorkerPoolsRequest;
import com.google.cloudbuild.v1.ListWorkerPoolsResponse;
import com.google.cloudbuild.v1.LocationName;
import com.google.cloudbuild.v1.ProjectName;
import com.google.cloudbuild.v1.PubsubConfig;
import com.google.cloudbuild.v1.ReceiveTriggerWebhookRequest;
import com.google.cloudbuild.v1.ReceiveTriggerWebhookResponse;
import com.google.cloudbuild.v1.RegionalWebhookRequest;
import com.google.cloudbuild.v1.RemoveBitbucketServerConnectedRepositoryRequest;
import com.google.cloudbuild.v1.RepoSource;
import com.google.cloudbuild.v1.RepositoryEventConfig;
import com.google.cloudbuild.v1.Results;
import com.google.cloudbuild.v1.RetryBuildRequest;
import com.google.cloudbuild.v1.RunBuildTriggerRequest;
import com.google.cloudbuild.v1.Secret;
import com.google.cloudbuild.v1.Secrets;
import com.google.cloudbuild.v1.Source;
import com.google.cloudbuild.v1.SourceProvenance;
import com.google.cloudbuild.v1.TimeSpan;
import com.google.cloudbuild.v1.UpdateBitbucketServerConfigRequest;
import com.google.cloudbuild.v1.UpdateBuildTriggerRequest;
import com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigRequest;
import com.google.cloudbuild.v1.UpdateWorkerPoolRequest;
import com.google.cloudbuild.v1.WebhookConfig;
import com.google.cloudbuild.v1.WebhookRequest;
import com.google.cloudbuild.v1.WorkerPool;
import com.google.cloudbuild.v1.WorkerPoolName;
import com.google.common.collect.Lists;
import com.google.longrunning.Operation;
import com.google.protobuf.AbstractMessage;
import com.google.protobuf.Any;
import com.google.protobuf.Duration;
import com.google.protobuf.Empty;
import com.google.protobuf.FieldMask;
import com.google.protobuf.Timestamp;
import io.grpc.StatusRuntimeException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import javax.annotation.Generated;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

@Generated("by gapic-generator-java")
public class CloudBuildClientTest {
  private static MockCloudBuild mockCloudBuild;
  private static MockServiceHelper mockServiceHelper;
  private LocalChannelProvider channelProvider;
  private CloudBuildClient client;

  @BeforeClass
  public static void startStaticServer() {
    mockCloudBuild = new MockCloudBuild();
    mockServiceHelper =
        new MockServiceHelper(
            UUID.randomUUID().toString(), Arrays.<MockGrpcService>asList(mockCloudBuild));
    mockServiceHelper.start();
  }

  @AfterClass
  public static void stopServer() {
    mockServiceHelper.stop();
  }

  @Before
  public void setUp() throws IOException {
    mockServiceHelper.reset();
    channelProvider = mockServiceHelper.createChannelProvider();
    CloudBuildSettings settings =
        CloudBuildSettings.newBuilder()
            .setTransportChannelProvider(channelProvider)
            .setCredentialsProvider(NoCredentialsProvider.create())
            .build();
    client = CloudBuildClient.create(settings);
  }

  @After
  public void tearDown() throws Exception {
    client.close();
  }

  @Test
  public void createBuildTest() throws Exception {
    Build expectedResponse =
        Build.newBuilder()
            .setName(BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]").toString())
            .setId("id3355")
            .setProjectId("projectId-894832108")
            .setStatusDetail("statusDetail1651087075")
            .setSource(Source.newBuilder().build())
            .addAllSteps(new ArrayList<BuildStep>())
            .setResults(Results.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setStartTime(Timestamp.newBuilder().build())
            .setFinishTime(Timestamp.newBuilder().build())
            .setTimeout(Duration.newBuilder().build())
            .addAllImages(new ArrayList<String>())
            .setQueueTtl(Duration.newBuilder().build())
            .setArtifacts(Artifacts.newBuilder().build())
            .setLogsBucket("logsBucket1592573049")
            .setSourceProvenance(SourceProvenance.newBuilder().build())
            .setBuildTriggerId("buildTriggerId781747749")
            .setOptions(BuildOptions.newBuilder().build())
            .setLogUrl("logUrl-1097354357")
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllTags(new ArrayList<String>())
            .addAllSecrets(new ArrayList<Secret>())
            .putAllTiming(new HashMap<String, TimeSpan>())
            .setApproval(BuildApproval.newBuilder().build())
            .setServiceAccount("serviceAccount1079137720")
            .setAvailableSecrets(Secrets.newBuilder().build())
            .addAllWarnings(new ArrayList<Build.Warning>())
            .setGitConfig(GitConfig.newBuilder().build())
            .setFailureInfo(Build.FailureInfo.newBuilder().build())
            .addAllDependencies(new ArrayList<Dependency>())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("createBuildTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");

    Build actualResponse = client.createBuildAsync(parent).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateBuildRequest actualRequest = ((CreateBuildRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createBuildExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
      client.createBuildAsync(parent).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void createBuildTest2() throws Exception {
    Build expectedResponse =
        Build.newBuilder()
            .setName(BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]").toString())
            .setId("id3355")
            .setProjectId("projectId-894832108")
            .setStatusDetail("statusDetail1651087075")
            .setSource(Source.newBuilder().build())
            .addAllSteps(new ArrayList<BuildStep>())
            .setResults(Results.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setStartTime(Timestamp.newBuilder().build())
            .setFinishTime(Timestamp.newBuilder().build())
            .setTimeout(Duration.newBuilder().build())
            .addAllImages(new ArrayList<String>())
            .setQueueTtl(Duration.newBuilder().build())
            .setArtifacts(Artifacts.newBuilder().build())
            .setLogsBucket("logsBucket1592573049")
            .setSourceProvenance(SourceProvenance.newBuilder().build())
            .setBuildTriggerId("buildTriggerId781747749")
            .setOptions(BuildOptions.newBuilder().build())
            .setLogUrl("logUrl-1097354357")
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllTags(new ArrayList<String>())
            .addAllSecrets(new ArrayList<Secret>())
            .putAllTiming(new HashMap<String, TimeSpan>())
            .setApproval(BuildApproval.newBuilder().build())
            .setServiceAccount("serviceAccount1079137720")
            .setAvailableSecrets(Secrets.newBuilder().build())
            .addAllWarnings(new ArrayList<Build.Warning>())
            .setGitConfig(GitConfig.newBuilder().build())
            .setFailureInfo(Build.FailureInfo.newBuilder().build())
            .addAllDependencies(new ArrayList<Dependency>())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("createBuildTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    ProjectName parent = ProjectName.of("[PROJECT]");

    Build actualResponse = client.createBuildAsync(parent).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateBuildRequest actualRequest = ((CreateBuildRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createBuildExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      ProjectName parent = ProjectName.of("[PROJECT]");
      client.createBuildAsync(parent).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void createBuildTest3() throws Exception {
    Build expectedResponse =
        Build.newBuilder()
            .setName(BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]").toString())
            .setId("id3355")
            .setProjectId("projectId-894832108")
            .setStatusDetail("statusDetail1651087075")
            .setSource(Source.newBuilder().build())
            .addAllSteps(new ArrayList<BuildStep>())
            .setResults(Results.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setStartTime(Timestamp.newBuilder().build())
            .setFinishTime(Timestamp.newBuilder().build())
            .setTimeout(Duration.newBuilder().build())
            .addAllImages(new ArrayList<String>())
            .setQueueTtl(Duration.newBuilder().build())
            .setArtifacts(Artifacts.newBuilder().build())
            .setLogsBucket("logsBucket1592573049")
            .setSourceProvenance(SourceProvenance.newBuilder().build())
            .setBuildTriggerId("buildTriggerId781747749")
            .setOptions(BuildOptions.newBuilder().build())
            .setLogUrl("logUrl-1097354357")
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllTags(new ArrayList<String>())
            .addAllSecrets(new ArrayList<Secret>())
            .putAllTiming(new HashMap<String, TimeSpan>())
            .setApproval(BuildApproval.newBuilder().build())
            .setServiceAccount("serviceAccount1079137720")
            .setAvailableSecrets(Secrets.newBuilder().build())
            .addAllWarnings(new ArrayList<Build.Warning>())
            .setGitConfig(GitConfig.newBuilder().build())
            .setFailureInfo(Build.FailureInfo.newBuilder().build())
            .addAllDependencies(new ArrayList<Dependency>())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("createBuildTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    String parent = "parent-995424086";

    Build actualResponse = client.createBuildAsync(parent).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateBuildRequest actualRequest = ((CreateBuildRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createBuildExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String parent = "parent-995424086";
      client.createBuildAsync(parent).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void createBuildTest4() throws Exception {
    Build expectedResponse =
        Build.newBuilder()
            .setName(BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]").toString())
            .setId("id3355")
            .setProjectId("projectId-894832108")
            .setStatusDetail("statusDetail1651087075")
            .setSource(Source.newBuilder().build())
            .addAllSteps(new ArrayList<BuildStep>())
            .setResults(Results.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setStartTime(Timestamp.newBuilder().build())
            .setFinishTime(Timestamp.newBuilder().build())
            .setTimeout(Duration.newBuilder().build())
            .addAllImages(new ArrayList<String>())
            .setQueueTtl(Duration.newBuilder().build())
            .setArtifacts(Artifacts.newBuilder().build())
            .setLogsBucket("logsBucket1592573049")
            .setSourceProvenance(SourceProvenance.newBuilder().build())
            .setBuildTriggerId("buildTriggerId781747749")
            .setOptions(BuildOptions.newBuilder().build())
            .setLogUrl("logUrl-1097354357")
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllTags(new ArrayList<String>())
            .addAllSecrets(new ArrayList<Secret>())
            .putAllTiming(new HashMap<String, TimeSpan>())
            .setApproval(BuildApproval.newBuilder().build())
            .setServiceAccount("serviceAccount1079137720")
            .setAvailableSecrets(Secrets.newBuilder().build())
            .addAllWarnings(new ArrayList<Build.Warning>())
            .setGitConfig(GitConfig.newBuilder().build())
            .setFailureInfo(Build.FailureInfo.newBuilder().build())
            .addAllDependencies(new ArrayList<Dependency>())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("createBuildTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    String projectId = "projectId-894832108";
    Build build = Build.newBuilder().build();

    Build actualResponse = client.createBuildAsync(projectId, build).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateBuildRequest actualRequest = ((CreateBuildRequest) actualRequests.get(0));

    Assert.assertEquals(projectId, actualRequest.getProjectId());
    Assert.assertEquals(build, actualRequest.getBuild());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createBuildExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String projectId = "projectId-894832108";
      Build build = Build.newBuilder().build();
      client.createBuildAsync(projectId, build).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void getBuildTest() throws Exception {
    Build expectedResponse =
        Build.newBuilder()
            .setName(BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]").toString())
            .setId("id3355")
            .setProjectId("projectId-894832108")
            .setStatusDetail("statusDetail1651087075")
            .setSource(Source.newBuilder().build())
            .addAllSteps(new ArrayList<BuildStep>())
            .setResults(Results.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setStartTime(Timestamp.newBuilder().build())
            .setFinishTime(Timestamp.newBuilder().build())
            .setTimeout(Duration.newBuilder().build())
            .addAllImages(new ArrayList<String>())
            .setQueueTtl(Duration.newBuilder().build())
            .setArtifacts(Artifacts.newBuilder().build())
            .setLogsBucket("logsBucket1592573049")
            .setSourceProvenance(SourceProvenance.newBuilder().build())
            .setBuildTriggerId("buildTriggerId781747749")
            .setOptions(BuildOptions.newBuilder().build())
            .setLogUrl("logUrl-1097354357")
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllTags(new ArrayList<String>())
            .addAllSecrets(new ArrayList<Secret>())
            .putAllTiming(new HashMap<String, TimeSpan>())
            .setApproval(BuildApproval.newBuilder().build())
            .setServiceAccount("serviceAccount1079137720")
            .setAvailableSecrets(Secrets.newBuilder().build())
            .addAllWarnings(new ArrayList<Build.Warning>())
            .setGitConfig(GitConfig.newBuilder().build())
            .setFailureInfo(Build.FailureInfo.newBuilder().build())
            .addAllDependencies(new ArrayList<Dependency>())
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    BuildName name = BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]");

    Build actualResponse = client.getBuild(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetBuildRequest actualRequest = ((GetBuildRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getBuildExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      BuildName name = BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]");
      client.getBuild(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getBuildTest2() throws Exception {
    Build expectedResponse =
        Build.newBuilder()
            .setName(BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]").toString())
            .setId("id3355")
            .setProjectId("projectId-894832108")
            .setStatusDetail("statusDetail1651087075")
            .setSource(Source.newBuilder().build())
            .addAllSteps(new ArrayList<BuildStep>())
            .setResults(Results.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setStartTime(Timestamp.newBuilder().build())
            .setFinishTime(Timestamp.newBuilder().build())
            .setTimeout(Duration.newBuilder().build())
            .addAllImages(new ArrayList<String>())
            .setQueueTtl(Duration.newBuilder().build())
            .setArtifacts(Artifacts.newBuilder().build())
            .setLogsBucket("logsBucket1592573049")
            .setSourceProvenance(SourceProvenance.newBuilder().build())
            .setBuildTriggerId("buildTriggerId781747749")
            .setOptions(BuildOptions.newBuilder().build())
            .setLogUrl("logUrl-1097354357")
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllTags(new ArrayList<String>())
            .addAllSecrets(new ArrayList<Secret>())
            .putAllTiming(new HashMap<String, TimeSpan>())
            .setApproval(BuildApproval.newBuilder().build())
            .setServiceAccount("serviceAccount1079137720")
            .setAvailableSecrets(Secrets.newBuilder().build())
            .addAllWarnings(new ArrayList<Build.Warning>())
            .setGitConfig(GitConfig.newBuilder().build())
            .setFailureInfo(Build.FailureInfo.newBuilder().build())
            .addAllDependencies(new ArrayList<Dependency>())
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String name = "name3373707";

    Build actualResponse = client.getBuild(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetBuildRequest actualRequest = ((GetBuildRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getBuildExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String name = "name3373707";
      client.getBuild(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getBuildTest3() throws Exception {
    Build expectedResponse =
        Build.newBuilder()
            .setName(BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]").toString())
            .setId("id3355")
            .setProjectId("projectId-894832108")
            .setStatusDetail("statusDetail1651087075")
            .setSource(Source.newBuilder().build())
            .addAllSteps(new ArrayList<BuildStep>())
            .setResults(Results.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setStartTime(Timestamp.newBuilder().build())
            .setFinishTime(Timestamp.newBuilder().build())
            .setTimeout(Duration.newBuilder().build())
            .addAllImages(new ArrayList<String>())
            .setQueueTtl(Duration.newBuilder().build())
            .setArtifacts(Artifacts.newBuilder().build())
            .setLogsBucket("logsBucket1592573049")
            .setSourceProvenance(SourceProvenance.newBuilder().build())
            .setBuildTriggerId("buildTriggerId781747749")
            .setOptions(BuildOptions.newBuilder().build())
            .setLogUrl("logUrl-1097354357")
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllTags(new ArrayList<String>())
            .addAllSecrets(new ArrayList<Secret>())
            .putAllTiming(new HashMap<String, TimeSpan>())
            .setApproval(BuildApproval.newBuilder().build())
            .setServiceAccount("serviceAccount1079137720")
            .setAvailableSecrets(Secrets.newBuilder().build())
            .addAllWarnings(new ArrayList<Build.Warning>())
            .setGitConfig(GitConfig.newBuilder().build())
            .setFailureInfo(Build.FailureInfo.newBuilder().build())
            .addAllDependencies(new ArrayList<Dependency>())
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String projectId = "projectId-894832108";
    String id = "id3355";

    Build actualResponse = client.getBuild(projectId, id);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetBuildRequest actualRequest = ((GetBuildRequest) actualRequests.get(0));

    Assert.assertEquals(projectId, actualRequest.getProjectId());
    Assert.assertEquals(id, actualRequest.getId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getBuildExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String projectId = "projectId-894832108";
      String id = "id3355";
      client.getBuild(projectId, id);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listBuildsTest() throws Exception {
    Build responsesElement = Build.newBuilder().build();
    ListBuildsResponse expectedResponse =
        ListBuildsResponse.newBuilder()
            .setNextPageToken("")
            .addAllBuilds(Arrays.asList(responsesElement))
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String projectId = "projectId-894832108";
    String filter = "filter-1274492040";

    ListBuildsPagedResponse pagedListResponse = client.listBuilds(projectId, filter);

    List<Build> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getBuildsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListBuildsRequest actualRequest = ((ListBuildsRequest) actualRequests.get(0));

    Assert.assertEquals(projectId, actualRequest.getProjectId());
    Assert.assertEquals(filter, actualRequest.getFilter());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listBuildsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String projectId = "projectId-894832108";
      String filter = "filter-1274492040";
      client.listBuilds(projectId, filter);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void cancelBuildTest() throws Exception {
    Build expectedResponse =
        Build.newBuilder()
            .setName(BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]").toString())
            .setId("id3355")
            .setProjectId("projectId-894832108")
            .setStatusDetail("statusDetail1651087075")
            .setSource(Source.newBuilder().build())
            .addAllSteps(new ArrayList<BuildStep>())
            .setResults(Results.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setStartTime(Timestamp.newBuilder().build())
            .setFinishTime(Timestamp.newBuilder().build())
            .setTimeout(Duration.newBuilder().build())
            .addAllImages(new ArrayList<String>())
            .setQueueTtl(Duration.newBuilder().build())
            .setArtifacts(Artifacts.newBuilder().build())
            .setLogsBucket("logsBucket1592573049")
            .setSourceProvenance(SourceProvenance.newBuilder().build())
            .setBuildTriggerId("buildTriggerId781747749")
            .setOptions(BuildOptions.newBuilder().build())
            .setLogUrl("logUrl-1097354357")
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllTags(new ArrayList<String>())
            .addAllSecrets(new ArrayList<Secret>())
            .putAllTiming(new HashMap<String, TimeSpan>())
            .setApproval(BuildApproval.newBuilder().build())
            .setServiceAccount("serviceAccount1079137720")
            .setAvailableSecrets(Secrets.newBuilder().build())
            .addAllWarnings(new ArrayList<Build.Warning>())
            .setGitConfig(GitConfig.newBuilder().build())
            .setFailureInfo(Build.FailureInfo.newBuilder().build())
            .addAllDependencies(new ArrayList<Dependency>())
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    BuildName name = BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]");

    Build actualResponse = client.cancelBuild(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CancelBuildRequest actualRequest = ((CancelBuildRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void cancelBuildExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      BuildName name = BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]");
      client.cancelBuild(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void cancelBuildTest2() throws Exception {
    Build expectedResponse =
        Build.newBuilder()
            .setName(BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]").toString())
            .setId("id3355")
            .setProjectId("projectId-894832108")
            .setStatusDetail("statusDetail1651087075")
            .setSource(Source.newBuilder().build())
            .addAllSteps(new ArrayList<BuildStep>())
            .setResults(Results.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setStartTime(Timestamp.newBuilder().build())
            .setFinishTime(Timestamp.newBuilder().build())
            .setTimeout(Duration.newBuilder().build())
            .addAllImages(new ArrayList<String>())
            .setQueueTtl(Duration.newBuilder().build())
            .setArtifacts(Artifacts.newBuilder().build())
            .setLogsBucket("logsBucket1592573049")
            .setSourceProvenance(SourceProvenance.newBuilder().build())
            .setBuildTriggerId("buildTriggerId781747749")
            .setOptions(BuildOptions.newBuilder().build())
            .setLogUrl("logUrl-1097354357")
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllTags(new ArrayList<String>())
            .addAllSecrets(new ArrayList<Secret>())
            .putAllTiming(new HashMap<String, TimeSpan>())
            .setApproval(BuildApproval.newBuilder().build())
            .setServiceAccount("serviceAccount1079137720")
            .setAvailableSecrets(Secrets.newBuilder().build())
            .addAllWarnings(new ArrayList<Build.Warning>())
            .setGitConfig(GitConfig.newBuilder().build())
            .setFailureInfo(Build.FailureInfo.newBuilder().build())
            .addAllDependencies(new ArrayList<Dependency>())
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String name = "name3373707";

    Build actualResponse = client.cancelBuild(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CancelBuildRequest actualRequest = ((CancelBuildRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void cancelBuildExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String name = "name3373707";
      client.cancelBuild(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void cancelBuildTest3() throws Exception {
    Build expectedResponse =
        Build.newBuilder()
            .setName(BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]").toString())
            .setId("id3355")
            .setProjectId("projectId-894832108")
            .setStatusDetail("statusDetail1651087075")
            .setSource(Source.newBuilder().build())
            .addAllSteps(new ArrayList<BuildStep>())
            .setResults(Results.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setStartTime(Timestamp.newBuilder().build())
            .setFinishTime(Timestamp.newBuilder().build())
            .setTimeout(Duration.newBuilder().build())
            .addAllImages(new ArrayList<String>())
            .setQueueTtl(Duration.newBuilder().build())
            .setArtifacts(Artifacts.newBuilder().build())
            .setLogsBucket("logsBucket1592573049")
            .setSourceProvenance(SourceProvenance.newBuilder().build())
            .setBuildTriggerId("buildTriggerId781747749")
            .setOptions(BuildOptions.newBuilder().build())
            .setLogUrl("logUrl-1097354357")
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllTags(new ArrayList<String>())
            .addAllSecrets(new ArrayList<Secret>())
            .putAllTiming(new HashMap<String, TimeSpan>())
            .setApproval(BuildApproval.newBuilder().build())
            .setServiceAccount("serviceAccount1079137720")
            .setAvailableSecrets(Secrets.newBuilder().build())
            .addAllWarnings(new ArrayList<Build.Warning>())
            .setGitConfig(GitConfig.newBuilder().build())
            .setFailureInfo(Build.FailureInfo.newBuilder().build())
            .addAllDependencies(new ArrayList<Dependency>())
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String projectId = "projectId-894832108";
    String id = "id3355";

    Build actualResponse = client.cancelBuild(projectId, id);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CancelBuildRequest actualRequest = ((CancelBuildRequest) actualRequests.get(0));

    Assert.assertEquals(projectId, actualRequest.getProjectId());
    Assert.assertEquals(id, actualRequest.getId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void cancelBuildExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String projectId = "projectId-894832108";
      String id = "id3355";
      client.cancelBuild(projectId, id);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void retryBuildTest() throws Exception {
    Build expectedResponse =
        Build.newBuilder()
            .setName(BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]").toString())
            .setId("id3355")
            .setProjectId("projectId-894832108")
            .setStatusDetail("statusDetail1651087075")
            .setSource(Source.newBuilder().build())
            .addAllSteps(new ArrayList<BuildStep>())
            .setResults(Results.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setStartTime(Timestamp.newBuilder().build())
            .setFinishTime(Timestamp.newBuilder().build())
            .setTimeout(Duration.newBuilder().build())
            .addAllImages(new ArrayList<String>())
            .setQueueTtl(Duration.newBuilder().build())
            .setArtifacts(Artifacts.newBuilder().build())
            .setLogsBucket("logsBucket1592573049")
            .setSourceProvenance(SourceProvenance.newBuilder().build())
            .setBuildTriggerId("buildTriggerId781747749")
            .setOptions(BuildOptions.newBuilder().build())
            .setLogUrl("logUrl-1097354357")
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllTags(new ArrayList<String>())
            .addAllSecrets(new ArrayList<Secret>())
            .putAllTiming(new HashMap<String, TimeSpan>())
            .setApproval(BuildApproval.newBuilder().build())
            .setServiceAccount("serviceAccount1079137720")
            .setAvailableSecrets(Secrets.newBuilder().build())
            .addAllWarnings(new ArrayList<Build.Warning>())
            .setGitConfig(GitConfig.newBuilder().build())
            .setFailureInfo(Build.FailureInfo.newBuilder().build())
            .addAllDependencies(new ArrayList<Dependency>())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("retryBuildTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    BuildName name = BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]");

    Build actualResponse = client.retryBuildAsync(name).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    RetryBuildRequest actualRequest = ((RetryBuildRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void retryBuildExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      BuildName name = BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]");
      client.retryBuildAsync(name).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void retryBuildTest2() throws Exception {
    Build expectedResponse =
        Build.newBuilder()
            .setName(BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]").toString())
            .setId("id3355")
            .setProjectId("projectId-894832108")
            .setStatusDetail("statusDetail1651087075")
            .setSource(Source.newBuilder().build())
            .addAllSteps(new ArrayList<BuildStep>())
            .setResults(Results.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setStartTime(Timestamp.newBuilder().build())
            .setFinishTime(Timestamp.newBuilder().build())
            .setTimeout(Duration.newBuilder().build())
            .addAllImages(new ArrayList<String>())
            .setQueueTtl(Duration.newBuilder().build())
            .setArtifacts(Artifacts.newBuilder().build())
            .setLogsBucket("logsBucket1592573049")
            .setSourceProvenance(SourceProvenance.newBuilder().build())
            .setBuildTriggerId("buildTriggerId781747749")
            .setOptions(BuildOptions.newBuilder().build())
            .setLogUrl("logUrl-1097354357")
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllTags(new ArrayList<String>())
            .addAllSecrets(new ArrayList<Secret>())
            .putAllTiming(new HashMap<String, TimeSpan>())
            .setApproval(BuildApproval.newBuilder().build())
            .setServiceAccount("serviceAccount1079137720")
            .setAvailableSecrets(Secrets.newBuilder().build())
            .addAllWarnings(new ArrayList<Build.Warning>())
            .setGitConfig(GitConfig.newBuilder().build())
            .setFailureInfo(Build.FailureInfo.newBuilder().build())
            .addAllDependencies(new ArrayList<Dependency>())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("retryBuildTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    String name = "name3373707";

    Build actualResponse = client.retryBuildAsync(name).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    RetryBuildRequest actualRequest = ((RetryBuildRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void retryBuildExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String name = "name3373707";
      client.retryBuildAsync(name).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void retryBuildTest3() throws Exception {
    Build expectedResponse =
        Build.newBuilder()
            .setName(BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]").toString())
            .setId("id3355")
            .setProjectId("projectId-894832108")
            .setStatusDetail("statusDetail1651087075")
            .setSource(Source.newBuilder().build())
            .addAllSteps(new ArrayList<BuildStep>())
            .setResults(Results.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setStartTime(Timestamp.newBuilder().build())
            .setFinishTime(Timestamp.newBuilder().build())
            .setTimeout(Duration.newBuilder().build())
            .addAllImages(new ArrayList<String>())
            .setQueueTtl(Duration.newBuilder().build())
            .setArtifacts(Artifacts.newBuilder().build())
            .setLogsBucket("logsBucket1592573049")
            .setSourceProvenance(SourceProvenance.newBuilder().build())
            .setBuildTriggerId("buildTriggerId781747749")
            .setOptions(BuildOptions.newBuilder().build())
            .setLogUrl("logUrl-1097354357")
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllTags(new ArrayList<String>())
            .addAllSecrets(new ArrayList<Secret>())
            .putAllTiming(new HashMap<String, TimeSpan>())
            .setApproval(BuildApproval.newBuilder().build())
            .setServiceAccount("serviceAccount1079137720")
            .setAvailableSecrets(Secrets.newBuilder().build())
            .addAllWarnings(new ArrayList<Build.Warning>())
            .setGitConfig(GitConfig.newBuilder().build())
            .setFailureInfo(Build.FailureInfo.newBuilder().build())
            .addAllDependencies(new ArrayList<Dependency>())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("retryBuildTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    String projectId = "projectId-894832108";
    String id = "id3355";

    Build actualResponse = client.retryBuildAsync(projectId, id).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    RetryBuildRequest actualRequest = ((RetryBuildRequest) actualRequests.get(0));

    Assert.assertEquals(projectId, actualRequest.getProjectId());
    Assert.assertEquals(id, actualRequest.getId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void retryBuildExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String projectId = "projectId-894832108";
      String id = "id3355";
      client.retryBuildAsync(projectId, id).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void approveBuildTest() throws Exception {
    Build expectedResponse =
        Build.newBuilder()
            .setName(BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]").toString())
            .setId("id3355")
            .setProjectId("projectId-894832108")
            .setStatusDetail("statusDetail1651087075")
            .setSource(Source.newBuilder().build())
            .addAllSteps(new ArrayList<BuildStep>())
            .setResults(Results.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setStartTime(Timestamp.newBuilder().build())
            .setFinishTime(Timestamp.newBuilder().build())
            .setTimeout(Duration.newBuilder().build())
            .addAllImages(new ArrayList<String>())
            .setQueueTtl(Duration.newBuilder().build())
            .setArtifacts(Artifacts.newBuilder().build())
            .setLogsBucket("logsBucket1592573049")
            .setSourceProvenance(SourceProvenance.newBuilder().build())
            .setBuildTriggerId("buildTriggerId781747749")
            .setOptions(BuildOptions.newBuilder().build())
            .setLogUrl("logUrl-1097354357")
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllTags(new ArrayList<String>())
            .addAllSecrets(new ArrayList<Secret>())
            .putAllTiming(new HashMap<String, TimeSpan>())
            .setApproval(BuildApproval.newBuilder().build())
            .setServiceAccount("serviceAccount1079137720")
            .setAvailableSecrets(Secrets.newBuilder().build())
            .addAllWarnings(new ArrayList<Build.Warning>())
            .setGitConfig(GitConfig.newBuilder().build())
            .setFailureInfo(Build.FailureInfo.newBuilder().build())
            .addAllDependencies(new ArrayList<Dependency>())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("approveBuildTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    String name = "name3373707";
    ApprovalResult approvalResult = ApprovalResult.newBuilder().build();

    Build actualResponse = client.approveBuildAsync(name, approvalResult).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ApproveBuildRequest actualRequest = ((ApproveBuildRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertEquals(approvalResult, actualRequest.getApprovalResult());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void approveBuildExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String name = "name3373707";
      ApprovalResult approvalResult = ApprovalResult.newBuilder().build();
      client.approveBuildAsync(name, approvalResult).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void createBuildTriggerTest() throws Exception {
    BuildTrigger expectedResponse =
        BuildTrigger.newBuilder()
            .setResourceName("resourceName-384566343")
            .setId("id3355")
            .setDescription("description-1724546052")
            .setName(BuildTriggerName.ofProjectTriggerName("[PROJECT]", "[TRIGGER]").toString())
            .addAllTags(new ArrayList<String>())
            .setTriggerTemplate(RepoSource.newBuilder().build())
            .setGithub(GitHubEventsConfig.newBuilder().build())
            .setPubsubConfig(PubsubConfig.newBuilder().build())
            .setWebhookConfig(WebhookConfig.newBuilder().build())
            .setBitbucketServerTriggerConfig(BitbucketServerTriggerConfig.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setDisabled(true)
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllIgnoredFiles(new ArrayList<String>())
            .addAllIncludedFiles(new ArrayList<String>())
            .setSourceToBuild(GitRepoSource.newBuilder().build())
            .setApprovalConfig(ApprovalConfig.newBuilder().build())
            .setFilter("filter-1274492040")
            .setServiceAccount("serviceAccount1079137720")
            .setEventType(EventType.forNumber(0))
            .setRepositoryEventConfig(RepositoryEventConfig.newBuilder().build())
            .setDeveloperConnectEventConfig(DeveloperConnectEventConfig.newBuilder().build())
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");

    BuildTrigger actualResponse = client.createBuildTrigger(parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateBuildTriggerRequest actualRequest = ((CreateBuildTriggerRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createBuildTriggerExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
      client.createBuildTrigger(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createBuildTriggerTest2() throws Exception {
    BuildTrigger expectedResponse =
        BuildTrigger.newBuilder()
            .setResourceName("resourceName-384566343")
            .setId("id3355")
            .setDescription("description-1724546052")
            .setName(BuildTriggerName.ofProjectTriggerName("[PROJECT]", "[TRIGGER]").toString())
            .addAllTags(new ArrayList<String>())
            .setTriggerTemplate(RepoSource.newBuilder().build())
            .setGithub(GitHubEventsConfig.newBuilder().build())
            .setPubsubConfig(PubsubConfig.newBuilder().build())
            .setWebhookConfig(WebhookConfig.newBuilder().build())
            .setBitbucketServerTriggerConfig(BitbucketServerTriggerConfig.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setDisabled(true)
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllIgnoredFiles(new ArrayList<String>())
            .addAllIncludedFiles(new ArrayList<String>())
            .setSourceToBuild(GitRepoSource.newBuilder().build())
            .setApprovalConfig(ApprovalConfig.newBuilder().build())
            .setFilter("filter-1274492040")
            .setServiceAccount("serviceAccount1079137720")
            .setEventType(EventType.forNumber(0))
            .setRepositoryEventConfig(RepositoryEventConfig.newBuilder().build())
            .setDeveloperConnectEventConfig(DeveloperConnectEventConfig.newBuilder().build())
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    ProjectName parent = ProjectName.of("[PROJECT]");

    BuildTrigger actualResponse = client.createBuildTrigger(parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateBuildTriggerRequest actualRequest = ((CreateBuildTriggerRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createBuildTriggerExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      ProjectName parent = ProjectName.of("[PROJECT]");
      client.createBuildTrigger(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createBuildTriggerTest3() throws Exception {
    BuildTrigger expectedResponse =
        BuildTrigger.newBuilder()
            .setResourceName("resourceName-384566343")
            .setId("id3355")
            .setDescription("description-1724546052")
            .setName(BuildTriggerName.ofProjectTriggerName("[PROJECT]", "[TRIGGER]").toString())
            .addAllTags(new ArrayList<String>())
            .setTriggerTemplate(RepoSource.newBuilder().build())
            .setGithub(GitHubEventsConfig.newBuilder().build())
            .setPubsubConfig(PubsubConfig.newBuilder().build())
            .setWebhookConfig(WebhookConfig.newBuilder().build())
            .setBitbucketServerTriggerConfig(BitbucketServerTriggerConfig.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setDisabled(true)
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllIgnoredFiles(new ArrayList<String>())
            .addAllIncludedFiles(new ArrayList<String>())
            .setSourceToBuild(GitRepoSource.newBuilder().build())
            .setApprovalConfig(ApprovalConfig.newBuilder().build())
            .setFilter("filter-1274492040")
            .setServiceAccount("serviceAccount1079137720")
            .setEventType(EventType.forNumber(0))
            .setRepositoryEventConfig(RepositoryEventConfig.newBuilder().build())
            .setDeveloperConnectEventConfig(DeveloperConnectEventConfig.newBuilder().build())
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String parent = "parent-995424086";

    BuildTrigger actualResponse = client.createBuildTrigger(parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateBuildTriggerRequest actualRequest = ((CreateBuildTriggerRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createBuildTriggerExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String parent = "parent-995424086";
      client.createBuildTrigger(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createBuildTriggerTest4() throws Exception {
    BuildTrigger expectedResponse =
        BuildTrigger.newBuilder()
            .setResourceName("resourceName-384566343")
            .setId("id3355")
            .setDescription("description-1724546052")
            .setName(BuildTriggerName.ofProjectTriggerName("[PROJECT]", "[TRIGGER]").toString())
            .addAllTags(new ArrayList<String>())
            .setTriggerTemplate(RepoSource.newBuilder().build())
            .setGithub(GitHubEventsConfig.newBuilder().build())
            .setPubsubConfig(PubsubConfig.newBuilder().build())
            .setWebhookConfig(WebhookConfig.newBuilder().build())
            .setBitbucketServerTriggerConfig(BitbucketServerTriggerConfig.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setDisabled(true)
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllIgnoredFiles(new ArrayList<String>())
            .addAllIncludedFiles(new ArrayList<String>())
            .setSourceToBuild(GitRepoSource.newBuilder().build())
            .setApprovalConfig(ApprovalConfig.newBuilder().build())
            .setFilter("filter-1274492040")
            .setServiceAccount("serviceAccount1079137720")
            .setEventType(EventType.forNumber(0))
            .setRepositoryEventConfig(RepositoryEventConfig.newBuilder().build())
            .setDeveloperConnectEventConfig(DeveloperConnectEventConfig.newBuilder().build())
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String projectId = "projectId-894832108";
    BuildTrigger trigger = BuildTrigger.newBuilder().build();

    BuildTrigger actualResponse = client.createBuildTrigger(projectId, trigger);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateBuildTriggerRequest actualRequest = ((CreateBuildTriggerRequest) actualRequests.get(0));

    Assert.assertEquals(projectId, actualRequest.getProjectId());
    Assert.assertEquals(trigger, actualRequest.getTrigger());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createBuildTriggerExceptionTest4() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String projectId = "projectId-894832108";
      BuildTrigger trigger = BuildTrigger.newBuilder().build();
      client.createBuildTrigger(projectId, trigger);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getBuildTriggerTest() throws Exception {
    BuildTrigger expectedResponse =
        BuildTrigger.newBuilder()
            .setResourceName("resourceName-384566343")
            .setId("id3355")
            .setDescription("description-1724546052")
            .setName(BuildTriggerName.ofProjectTriggerName("[PROJECT]", "[TRIGGER]").toString())
            .addAllTags(new ArrayList<String>())
            .setTriggerTemplate(RepoSource.newBuilder().build())
            .setGithub(GitHubEventsConfig.newBuilder().build())
            .setPubsubConfig(PubsubConfig.newBuilder().build())
            .setWebhookConfig(WebhookConfig.newBuilder().build())
            .setBitbucketServerTriggerConfig(BitbucketServerTriggerConfig.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setDisabled(true)
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllIgnoredFiles(new ArrayList<String>())
            .addAllIncludedFiles(new ArrayList<String>())
            .setSourceToBuild(GitRepoSource.newBuilder().build())
            .setApprovalConfig(ApprovalConfig.newBuilder().build())
            .setFilter("filter-1274492040")
            .setServiceAccount("serviceAccount1079137720")
            .setEventType(EventType.forNumber(0))
            .setRepositoryEventConfig(RepositoryEventConfig.newBuilder().build())
            .setDeveloperConnectEventConfig(DeveloperConnectEventConfig.newBuilder().build())
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    BuildTriggerName name = BuildTriggerName.ofProjectTriggerName("[PROJECT]", "[TRIGGER]");

    BuildTrigger actualResponse = client.getBuildTrigger(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetBuildTriggerRequest actualRequest = ((GetBuildTriggerRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getBuildTriggerExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      BuildTriggerName name = BuildTriggerName.ofProjectTriggerName("[PROJECT]", "[TRIGGER]");
      client.getBuildTrigger(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getBuildTriggerTest2() throws Exception {
    BuildTrigger expectedResponse =
        BuildTrigger.newBuilder()
            .setResourceName("resourceName-384566343")
            .setId("id3355")
            .setDescription("description-1724546052")
            .setName(BuildTriggerName.ofProjectTriggerName("[PROJECT]", "[TRIGGER]").toString())
            .addAllTags(new ArrayList<String>())
            .setTriggerTemplate(RepoSource.newBuilder().build())
            .setGithub(GitHubEventsConfig.newBuilder().build())
            .setPubsubConfig(PubsubConfig.newBuilder().build())
            .setWebhookConfig(WebhookConfig.newBuilder().build())
            .setBitbucketServerTriggerConfig(BitbucketServerTriggerConfig.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setDisabled(true)
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllIgnoredFiles(new ArrayList<String>())
            .addAllIncludedFiles(new ArrayList<String>())
            .setSourceToBuild(GitRepoSource.newBuilder().build())
            .setApprovalConfig(ApprovalConfig.newBuilder().build())
            .setFilter("filter-1274492040")
            .setServiceAccount("serviceAccount1079137720")
            .setEventType(EventType.forNumber(0))
            .setRepositoryEventConfig(RepositoryEventConfig.newBuilder().build())
            .setDeveloperConnectEventConfig(DeveloperConnectEventConfig.newBuilder().build())
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String name = "name3373707";

    BuildTrigger actualResponse = client.getBuildTrigger(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetBuildTriggerRequest actualRequest = ((GetBuildTriggerRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getBuildTriggerExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String name = "name3373707";
      client.getBuildTrigger(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getBuildTriggerTest3() throws Exception {
    BuildTrigger expectedResponse =
        BuildTrigger.newBuilder()
            .setResourceName("resourceName-384566343")
            .setId("id3355")
            .setDescription("description-1724546052")
            .setName(BuildTriggerName.ofProjectTriggerName("[PROJECT]", "[TRIGGER]").toString())
            .addAllTags(new ArrayList<String>())
            .setTriggerTemplate(RepoSource.newBuilder().build())
            .setGithub(GitHubEventsConfig.newBuilder().build())
            .setPubsubConfig(PubsubConfig.newBuilder().build())
            .setWebhookConfig(WebhookConfig.newBuilder().build())
            .setBitbucketServerTriggerConfig(BitbucketServerTriggerConfig.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setDisabled(true)
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllIgnoredFiles(new ArrayList<String>())
            .addAllIncludedFiles(new ArrayList<String>())
            .setSourceToBuild(GitRepoSource.newBuilder().build())
            .setApprovalConfig(ApprovalConfig.newBuilder().build())
            .setFilter("filter-1274492040")
            .setServiceAccount("serviceAccount1079137720")
            .setEventType(EventType.forNumber(0))
            .setRepositoryEventConfig(RepositoryEventConfig.newBuilder().build())
            .setDeveloperConnectEventConfig(DeveloperConnectEventConfig.newBuilder().build())
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String projectId = "projectId-894832108";
    String triggerId = "triggerId-648752909";

    BuildTrigger actualResponse = client.getBuildTrigger(projectId, triggerId);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetBuildTriggerRequest actualRequest = ((GetBuildTriggerRequest) actualRequests.get(0));

    Assert.assertEquals(projectId, actualRequest.getProjectId());
    Assert.assertEquals(triggerId, actualRequest.getTriggerId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getBuildTriggerExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String projectId = "projectId-894832108";
      String triggerId = "triggerId-648752909";
      client.getBuildTrigger(projectId, triggerId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listBuildTriggersTest() throws Exception {
    BuildTrigger responsesElement = BuildTrigger.newBuilder().build();
    ListBuildTriggersResponse expectedResponse =
        ListBuildTriggersResponse.newBuilder()
            .setNextPageToken("")
            .addAllTriggers(Arrays.asList(responsesElement))
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String projectId = "projectId-894832108";

    ListBuildTriggersPagedResponse pagedListResponse = client.listBuildTriggers(projectId);

    List<BuildTrigger> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getTriggersList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListBuildTriggersRequest actualRequest = ((ListBuildTriggersRequest) actualRequests.get(0));

    Assert.assertEquals(projectId, actualRequest.getProjectId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listBuildTriggersExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String projectId = "projectId-894832108";
      client.listBuildTriggers(projectId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteBuildTriggerTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockCloudBuild.addResponse(expectedResponse);

    BuildTriggerName name = BuildTriggerName.ofProjectTriggerName("[PROJECT]", "[TRIGGER]");

    client.deleteBuildTrigger(name);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteBuildTriggerRequest actualRequest = ((DeleteBuildTriggerRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteBuildTriggerExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      BuildTriggerName name = BuildTriggerName.ofProjectTriggerName("[PROJECT]", "[TRIGGER]");
      client.deleteBuildTrigger(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteBuildTriggerTest2() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockCloudBuild.addResponse(expectedResponse);

    String name = "name3373707";

    client.deleteBuildTrigger(name);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteBuildTriggerRequest actualRequest = ((DeleteBuildTriggerRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteBuildTriggerExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String name = "name3373707";
      client.deleteBuildTrigger(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteBuildTriggerTest3() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockCloudBuild.addResponse(expectedResponse);

    String projectId = "projectId-894832108";
    String triggerId = "triggerId-648752909";

    client.deleteBuildTrigger(projectId, triggerId);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteBuildTriggerRequest actualRequest = ((DeleteBuildTriggerRequest) actualRequests.get(0));

    Assert.assertEquals(projectId, actualRequest.getProjectId());
    Assert.assertEquals(triggerId, actualRequest.getTriggerId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteBuildTriggerExceptionTest3() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String projectId = "projectId-894832108";
      String triggerId = "triggerId-648752909";
      client.deleteBuildTrigger(projectId, triggerId);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void updateBuildTriggerTest() throws Exception {
    BuildTrigger expectedResponse =
        BuildTrigger.newBuilder()
            .setResourceName("resourceName-384566343")
            .setId("id3355")
            .setDescription("description-1724546052")
            .setName(BuildTriggerName.ofProjectTriggerName("[PROJECT]", "[TRIGGER]").toString())
            .addAllTags(new ArrayList<String>())
            .setTriggerTemplate(RepoSource.newBuilder().build())
            .setGithub(GitHubEventsConfig.newBuilder().build())
            .setPubsubConfig(PubsubConfig.newBuilder().build())
            .setWebhookConfig(WebhookConfig.newBuilder().build())
            .setBitbucketServerTriggerConfig(BitbucketServerTriggerConfig.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setDisabled(true)
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllIgnoredFiles(new ArrayList<String>())
            .addAllIncludedFiles(new ArrayList<String>())
            .setSourceToBuild(GitRepoSource.newBuilder().build())
            .setApprovalConfig(ApprovalConfig.newBuilder().build())
            .setFilter("filter-1274492040")
            .setServiceAccount("serviceAccount1079137720")
            .setEventType(EventType.forNumber(0))
            .setRepositoryEventConfig(RepositoryEventConfig.newBuilder().build())
            .setDeveloperConnectEventConfig(DeveloperConnectEventConfig.newBuilder().build())
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String projectId = "projectId-894832108";
    String triggerId = "triggerId-648752909";
    BuildTrigger trigger = BuildTrigger.newBuilder().build();

    BuildTrigger actualResponse = client.updateBuildTrigger(projectId, triggerId, trigger);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    UpdateBuildTriggerRequest actualRequest = ((UpdateBuildTriggerRequest) actualRequests.get(0));

    Assert.assertEquals(projectId, actualRequest.getProjectId());
    Assert.assertEquals(triggerId, actualRequest.getTriggerId());
    Assert.assertEquals(trigger, actualRequest.getTrigger());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void updateBuildTriggerExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String projectId = "projectId-894832108";
      String triggerId = "triggerId-648752909";
      BuildTrigger trigger = BuildTrigger.newBuilder().build();
      client.updateBuildTrigger(projectId, triggerId, trigger);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void runBuildTriggerTest() throws Exception {
    Build expectedResponse =
        Build.newBuilder()
            .setName(BuildName.ofProjectBuildName("[PROJECT]", "[BUILD]").toString())
            .setId("id3355")
            .setProjectId("projectId-894832108")
            .setStatusDetail("statusDetail1651087075")
            .setSource(Source.newBuilder().build())
            .addAllSteps(new ArrayList<BuildStep>())
            .setResults(Results.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setStartTime(Timestamp.newBuilder().build())
            .setFinishTime(Timestamp.newBuilder().build())
            .setTimeout(Duration.newBuilder().build())
            .addAllImages(new ArrayList<String>())
            .setQueueTtl(Duration.newBuilder().build())
            .setArtifacts(Artifacts.newBuilder().build())
            .setLogsBucket("logsBucket1592573049")
            .setSourceProvenance(SourceProvenance.newBuilder().build())
            .setBuildTriggerId("buildTriggerId781747749")
            .setOptions(BuildOptions.newBuilder().build())
            .setLogUrl("logUrl-1097354357")
            .putAllSubstitutions(new HashMap<String, String>())
            .addAllTags(new ArrayList<String>())
            .addAllSecrets(new ArrayList<Secret>())
            .putAllTiming(new HashMap<String, TimeSpan>())
            .setApproval(BuildApproval.newBuilder().build())
            .setServiceAccount("serviceAccount1079137720")
            .setAvailableSecrets(Secrets.newBuilder().build())
            .addAllWarnings(new ArrayList<Build.Warning>())
            .setGitConfig(GitConfig.newBuilder().build())
            .setFailureInfo(Build.FailureInfo.newBuilder().build())
            .addAllDependencies(new ArrayList<Dependency>())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("runBuildTriggerTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    String projectId = "projectId-894832108";
    String triggerId = "triggerId-648752909";
    RepoSource source = RepoSource.newBuilder().build();

    Build actualResponse = client.runBuildTriggerAsync(projectId, triggerId, source).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    RunBuildTriggerRequest actualRequest = ((RunBuildTriggerRequest) actualRequests.get(0));

    Assert.assertEquals(projectId, actualRequest.getProjectId());
    Assert.assertEquals(triggerId, actualRequest.getTriggerId());
    Assert.assertEquals(source, actualRequest.getSource());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void runBuildTriggerExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String projectId = "projectId-894832108";
      String triggerId = "triggerId-648752909";
      RepoSource source = RepoSource.newBuilder().build();
      client.runBuildTriggerAsync(projectId, triggerId, source).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void receiveGitHubDotComWebhookTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockCloudBuild.addResponse(expectedResponse);

    WebhookRequest request =
        WebhookRequest.newBuilder()
            .setBody(HttpBody.newBuilder().build())
            .setWebhookKey("webhookKey311855208")
            .build();

    client.receiveGitHubDotComWebhook(request);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    WebhookRequest actualRequest = ((WebhookRequest) actualRequests.get(0));

    Assert.assertEquals(request.getBody(), actualRequest.getBody());
    Assert.assertEquals(request.getWebhookKey(), actualRequest.getWebhookKey());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void receiveGitHubDotComWebhookExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      WebhookRequest request =
          WebhookRequest.newBuilder()
              .setBody(HttpBody.newBuilder().build())
              .setWebhookKey("webhookKey311855208")
              .build();
      client.receiveGitHubDotComWebhook(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void receiveRegionalWebhookTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockCloudBuild.addResponse(expectedResponse);

    RegionalWebhookRequest request =
        RegionalWebhookRequest.newBuilder()
            .setLocation("location1901043637")
            .setBody(HttpBody.newBuilder().build())
            .setWebhookKey("webhookKey311855208")
            .build();

    client.receiveRegionalWebhook(request);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    RegionalWebhookRequest actualRequest = ((RegionalWebhookRequest) actualRequests.get(0));

    Assert.assertEquals(request.getLocation(), actualRequest.getLocation());
    Assert.assertEquals(request.getBody(), actualRequest.getBody());
    Assert.assertEquals(request.getWebhookKey(), actualRequest.getWebhookKey());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void receiveRegionalWebhookExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      RegionalWebhookRequest request =
          RegionalWebhookRequest.newBuilder()
              .setLocation("location1901043637")
              .setBody(HttpBody.newBuilder().build())
              .setWebhookKey("webhookKey311855208")
              .build();
      client.receiveRegionalWebhook(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void receiveWebhookTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockCloudBuild.addResponse(expectedResponse);

    WebhookRequest request =
        WebhookRequest.newBuilder()
            .setBody(HttpBody.newBuilder().build())
            .setWebhookKey("webhookKey311855208")
            .build();

    client.receiveWebhook(request);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    WebhookRequest actualRequest = ((WebhookRequest) actualRequests.get(0));

    Assert.assertEquals(request.getBody(), actualRequest.getBody());
    Assert.assertEquals(request.getWebhookKey(), actualRequest.getWebhookKey());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void receiveWebhookExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      WebhookRequest request =
          WebhookRequest.newBuilder()
              .setBody(HttpBody.newBuilder().build())
              .setWebhookKey("webhookKey311855208")
              .build();
      client.receiveWebhook(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void receiveTriggerWebhookTest() throws Exception {
    ReceiveTriggerWebhookResponse expectedResponse =
        ReceiveTriggerWebhookResponse.newBuilder().build();
    mockCloudBuild.addResponse(expectedResponse);

    ReceiveTriggerWebhookRequest request =
        ReceiveTriggerWebhookRequest.newBuilder()
            .setName("name3373707")
            .setBody(HttpBody.newBuilder().build())
            .setProjectId("projectId-894832108")
            .setTrigger("trigger-1059891784")
            .setSecret("secret-906277200")
            .build();

    ReceiveTriggerWebhookResponse actualResponse = client.receiveTriggerWebhook(request);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ReceiveTriggerWebhookRequest actualRequest =
        ((ReceiveTriggerWebhookRequest) actualRequests.get(0));

    Assert.assertEquals(request.getName(), actualRequest.getName());
    Assert.assertEquals(request.getBody(), actualRequest.getBody());
    Assert.assertEquals(request.getProjectId(), actualRequest.getProjectId());
    Assert.assertEquals(request.getTrigger(), actualRequest.getTrigger());
    Assert.assertEquals(request.getSecret(), actualRequest.getSecret());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void receiveTriggerWebhookExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      ReceiveTriggerWebhookRequest request =
          ReceiveTriggerWebhookRequest.newBuilder()
              .setName("name3373707")
              .setBody(HttpBody.newBuilder().build())
              .setProjectId("projectId-894832108")
              .setTrigger("trigger-1059891784")
              .setSecret("secret-906277200")
              .build();
      client.receiveTriggerWebhook(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void createBitbucketServerConfigTest() throws Exception {
    BitbucketServerConfig expectedResponse =
        BitbucketServerConfig.newBuilder()
            .setName(BitbucketServerConfigName.of("[PROJECT]", "[LOCATION]", "[CONFIG]").toString())
            .setHostUri("hostUri1098684068")
            .setSecrets(BitbucketServerSecrets.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setUsername("username-265713450")
            .setWebhookKey("webhookKey311855208")
            .setApiKey("apiKey-1411301915")
            .addAllConnectedRepositories(new ArrayList<BitbucketServerRepositoryId>())
            .setPeeredNetwork("peeredNetwork-848871059")
            .setSslCa("sslCa109736842")
            .setPeeredNetworkIpRange("peeredNetworkIpRange-512446935")
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("createBitbucketServerConfigTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
    BitbucketServerConfig bitbucketServerConfig = BitbucketServerConfig.newBuilder().build();
    String bitbucketServerConfigId = "bitbucketServerConfigId288640375";

    BitbucketServerConfig actualResponse =
        client
            .createBitbucketServerConfigAsync(
                parent, bitbucketServerConfig, bitbucketServerConfigId)
            .get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateBitbucketServerConfigRequest actualRequest =
        ((CreateBitbucketServerConfigRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(bitbucketServerConfig, actualRequest.getBitbucketServerConfig());
    Assert.assertEquals(bitbucketServerConfigId, actualRequest.getBitbucketServerConfigId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createBitbucketServerConfigExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
      BitbucketServerConfig bitbucketServerConfig = BitbucketServerConfig.newBuilder().build();
      String bitbucketServerConfigId = "bitbucketServerConfigId288640375";
      client
          .createBitbucketServerConfigAsync(parent, bitbucketServerConfig, bitbucketServerConfigId)
          .get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void createBitbucketServerConfigTest2() throws Exception {
    BitbucketServerConfig expectedResponse =
        BitbucketServerConfig.newBuilder()
            .setName(BitbucketServerConfigName.of("[PROJECT]", "[LOCATION]", "[CONFIG]").toString())
            .setHostUri("hostUri1098684068")
            .setSecrets(BitbucketServerSecrets.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setUsername("username-265713450")
            .setWebhookKey("webhookKey311855208")
            .setApiKey("apiKey-1411301915")
            .addAllConnectedRepositories(new ArrayList<BitbucketServerRepositoryId>())
            .setPeeredNetwork("peeredNetwork-848871059")
            .setSslCa("sslCa109736842")
            .setPeeredNetworkIpRange("peeredNetworkIpRange-512446935")
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("createBitbucketServerConfigTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    String parent = "parent-995424086";
    BitbucketServerConfig bitbucketServerConfig = BitbucketServerConfig.newBuilder().build();
    String bitbucketServerConfigId = "bitbucketServerConfigId288640375";

    BitbucketServerConfig actualResponse =
        client
            .createBitbucketServerConfigAsync(
                parent, bitbucketServerConfig, bitbucketServerConfigId)
            .get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateBitbucketServerConfigRequest actualRequest =
        ((CreateBitbucketServerConfigRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(bitbucketServerConfig, actualRequest.getBitbucketServerConfig());
    Assert.assertEquals(bitbucketServerConfigId, actualRequest.getBitbucketServerConfigId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createBitbucketServerConfigExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String parent = "parent-995424086";
      BitbucketServerConfig bitbucketServerConfig = BitbucketServerConfig.newBuilder().build();
      String bitbucketServerConfigId = "bitbucketServerConfigId288640375";
      client
          .createBitbucketServerConfigAsync(parent, bitbucketServerConfig, bitbucketServerConfigId)
          .get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void updateBitbucketServerConfigTest() throws Exception {
    BitbucketServerConfig expectedResponse =
        BitbucketServerConfig.newBuilder()
            .setName(BitbucketServerConfigName.of("[PROJECT]", "[LOCATION]", "[CONFIG]").toString())
            .setHostUri("hostUri1098684068")
            .setSecrets(BitbucketServerSecrets.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setUsername("username-265713450")
            .setWebhookKey("webhookKey311855208")
            .setApiKey("apiKey-1411301915")
            .addAllConnectedRepositories(new ArrayList<BitbucketServerRepositoryId>())
            .setPeeredNetwork("peeredNetwork-848871059")
            .setSslCa("sslCa109736842")
            .setPeeredNetworkIpRange("peeredNetworkIpRange-512446935")
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("updateBitbucketServerConfigTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    BitbucketServerConfig bitbucketServerConfig = BitbucketServerConfig.newBuilder().build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    BitbucketServerConfig actualResponse =
        client.updateBitbucketServerConfigAsync(bitbucketServerConfig, updateMask).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    UpdateBitbucketServerConfigRequest actualRequest =
        ((UpdateBitbucketServerConfigRequest) actualRequests.get(0));

    Assert.assertEquals(bitbucketServerConfig, actualRequest.getBitbucketServerConfig());
    Assert.assertEquals(updateMask, actualRequest.getUpdateMask());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void updateBitbucketServerConfigExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      BitbucketServerConfig bitbucketServerConfig = BitbucketServerConfig.newBuilder().build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      client.updateBitbucketServerConfigAsync(bitbucketServerConfig, updateMask).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void getBitbucketServerConfigTest() throws Exception {
    BitbucketServerConfig expectedResponse =
        BitbucketServerConfig.newBuilder()
            .setName(BitbucketServerConfigName.of("[PROJECT]", "[LOCATION]", "[CONFIG]").toString())
            .setHostUri("hostUri1098684068")
            .setSecrets(BitbucketServerSecrets.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setUsername("username-265713450")
            .setWebhookKey("webhookKey311855208")
            .setApiKey("apiKey-1411301915")
            .addAllConnectedRepositories(new ArrayList<BitbucketServerRepositoryId>())
            .setPeeredNetwork("peeredNetwork-848871059")
            .setSslCa("sslCa109736842")
            .setPeeredNetworkIpRange("peeredNetworkIpRange-512446935")
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    BitbucketServerConfigName name =
        BitbucketServerConfigName.of("[PROJECT]", "[LOCATION]", "[CONFIG]");

    BitbucketServerConfig actualResponse = client.getBitbucketServerConfig(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetBitbucketServerConfigRequest actualRequest =
        ((GetBitbucketServerConfigRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getBitbucketServerConfigExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      BitbucketServerConfigName name =
          BitbucketServerConfigName.of("[PROJECT]", "[LOCATION]", "[CONFIG]");
      client.getBitbucketServerConfig(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getBitbucketServerConfigTest2() throws Exception {
    BitbucketServerConfig expectedResponse =
        BitbucketServerConfig.newBuilder()
            .setName(BitbucketServerConfigName.of("[PROJECT]", "[LOCATION]", "[CONFIG]").toString())
            .setHostUri("hostUri1098684068")
            .setSecrets(BitbucketServerSecrets.newBuilder().build())
            .setCreateTime(Timestamp.newBuilder().build())
            .setUsername("username-265713450")
            .setWebhookKey("webhookKey311855208")
            .setApiKey("apiKey-1411301915")
            .addAllConnectedRepositories(new ArrayList<BitbucketServerRepositoryId>())
            .setPeeredNetwork("peeredNetwork-848871059")
            .setSslCa("sslCa109736842")
            .setPeeredNetworkIpRange("peeredNetworkIpRange-512446935")
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String name = "name3373707";

    BitbucketServerConfig actualResponse = client.getBitbucketServerConfig(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetBitbucketServerConfigRequest actualRequest =
        ((GetBitbucketServerConfigRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getBitbucketServerConfigExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String name = "name3373707";
      client.getBitbucketServerConfig(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listBitbucketServerConfigsTest() throws Exception {
    BitbucketServerConfig responsesElement = BitbucketServerConfig.newBuilder().build();
    ListBitbucketServerConfigsResponse expectedResponse =
        ListBitbucketServerConfigsResponse.newBuilder()
            .setNextPageToken("")
            .addAllBitbucketServerConfigs(Arrays.asList(responsesElement))
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");

    ListBitbucketServerConfigsPagedResponse pagedListResponse =
        client.listBitbucketServerConfigs(parent);

    List<BitbucketServerConfig> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getBitbucketServerConfigsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListBitbucketServerConfigsRequest actualRequest =
        ((ListBitbucketServerConfigsRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listBitbucketServerConfigsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
      client.listBitbucketServerConfigs(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listBitbucketServerConfigsTest2() throws Exception {
    BitbucketServerConfig responsesElement = BitbucketServerConfig.newBuilder().build();
    ListBitbucketServerConfigsResponse expectedResponse =
        ListBitbucketServerConfigsResponse.newBuilder()
            .setNextPageToken("")
            .addAllBitbucketServerConfigs(Arrays.asList(responsesElement))
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListBitbucketServerConfigsPagedResponse pagedListResponse =
        client.listBitbucketServerConfigs(parent);

    List<BitbucketServerConfig> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getBitbucketServerConfigsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListBitbucketServerConfigsRequest actualRequest =
        ((ListBitbucketServerConfigsRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listBitbucketServerConfigsExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String parent = "parent-995424086";
      client.listBitbucketServerConfigs(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteBitbucketServerConfigTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("deleteBitbucketServerConfigTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    BitbucketServerConfigName name =
        BitbucketServerConfigName.of("[PROJECT]", "[LOCATION]", "[CONFIG]");

    client.deleteBitbucketServerConfigAsync(name).get();

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteBitbucketServerConfigRequest actualRequest =
        ((DeleteBitbucketServerConfigRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteBitbucketServerConfigExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      BitbucketServerConfigName name =
          BitbucketServerConfigName.of("[PROJECT]", "[LOCATION]", "[CONFIG]");
      client.deleteBitbucketServerConfigAsync(name).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void deleteBitbucketServerConfigTest2() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("deleteBitbucketServerConfigTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    String name = "name3373707";

    client.deleteBitbucketServerConfigAsync(name).get();

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteBitbucketServerConfigRequest actualRequest =
        ((DeleteBitbucketServerConfigRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteBitbucketServerConfigExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String name = "name3373707";
      client.deleteBitbucketServerConfigAsync(name).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void listBitbucketServerRepositoriesTest() throws Exception {
    BitbucketServerRepository responsesElement = BitbucketServerRepository.newBuilder().build();
    ListBitbucketServerRepositoriesResponse expectedResponse =
        ListBitbucketServerRepositoriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllBitbucketServerRepositories(Arrays.asList(responsesElement))
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    BitbucketServerConfigName parent =
        BitbucketServerConfigName.of("[PROJECT]", "[LOCATION]", "[CONFIG]");

    ListBitbucketServerRepositoriesPagedResponse pagedListResponse =
        client.listBitbucketServerRepositories(parent);

    List<BitbucketServerRepository> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getBitbucketServerRepositoriesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListBitbucketServerRepositoriesRequest actualRequest =
        ((ListBitbucketServerRepositoriesRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listBitbucketServerRepositoriesExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      BitbucketServerConfigName parent =
          BitbucketServerConfigName.of("[PROJECT]", "[LOCATION]", "[CONFIG]");
      client.listBitbucketServerRepositories(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listBitbucketServerRepositoriesTest2() throws Exception {
    BitbucketServerRepository responsesElement = BitbucketServerRepository.newBuilder().build();
    ListBitbucketServerRepositoriesResponse expectedResponse =
        ListBitbucketServerRepositoriesResponse.newBuilder()
            .setNextPageToken("")
            .addAllBitbucketServerRepositories(Arrays.asList(responsesElement))
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListBitbucketServerRepositoriesPagedResponse pagedListResponse =
        client.listBitbucketServerRepositories(parent);

    List<BitbucketServerRepository> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(
        expectedResponse.getBitbucketServerRepositoriesList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListBitbucketServerRepositoriesRequest actualRequest =
        ((ListBitbucketServerRepositoriesRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listBitbucketServerRepositoriesExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String parent = "parent-995424086";
      client.listBitbucketServerRepositories(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void removeBitbucketServerConnectedRepositoryTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    mockCloudBuild.addResponse(expectedResponse);

    RemoveBitbucketServerConnectedRepositoryRequest request =
        RemoveBitbucketServerConnectedRepositoryRequest.newBuilder()
            .setConfig(
                BitbucketServerConfigName.of("[PROJECT]", "[LOCATION]", "[CONFIG]").toString())
            .setConnectedRepository(BitbucketServerRepositoryId.newBuilder().build())
            .build();

    client.removeBitbucketServerConnectedRepository(request);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    RemoveBitbucketServerConnectedRepositoryRequest actualRequest =
        ((RemoveBitbucketServerConnectedRepositoryRequest) actualRequests.get(0));

    Assert.assertEquals(request.getConfig(), actualRequest.getConfig());
    Assert.assertEquals(request.getConnectedRepository(), actualRequest.getConnectedRepository());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void removeBitbucketServerConnectedRepositoryExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      RemoveBitbucketServerConnectedRepositoryRequest request =
          RemoveBitbucketServerConnectedRepositoryRequest.newBuilder()
              .setConfig(
                  BitbucketServerConfigName.of("[PROJECT]", "[LOCATION]", "[CONFIG]").toString())
              .setConnectedRepository(BitbucketServerRepositoryId.newBuilder().build())
              .build();
      client.removeBitbucketServerConnectedRepository(request);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void batchCreateBitbucketServerConnectedRepositoriesTest() throws Exception {
    BatchCreateBitbucketServerConnectedRepositoriesResponse expectedResponse =
        BatchCreateBitbucketServerConnectedRepositoriesResponse.newBuilder()
            .addAllBitbucketServerConnectedRepositories(
                new ArrayList<BitbucketServerConnectedRepository>())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("batchCreateBitbucketServerConnectedRepositoriesTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    BitbucketServerConfigName parent =
        BitbucketServerConfigName.of("[PROJECT]", "[LOCATION]", "[CONFIG]");

    BatchCreateBitbucketServerConnectedRepositoriesResponse actualResponse =
        client.batchCreateBitbucketServerConnectedRepositoriesAsync(parent).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    BatchCreateBitbucketServerConnectedRepositoriesRequest actualRequest =
        ((BatchCreateBitbucketServerConnectedRepositoriesRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void batchCreateBitbucketServerConnectedRepositoriesExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      BitbucketServerConfigName parent =
          BitbucketServerConfigName.of("[PROJECT]", "[LOCATION]", "[CONFIG]");
      client.batchCreateBitbucketServerConnectedRepositoriesAsync(parent).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void batchCreateBitbucketServerConnectedRepositoriesTest2() throws Exception {
    BatchCreateBitbucketServerConnectedRepositoriesResponse expectedResponse =
        BatchCreateBitbucketServerConnectedRepositoriesResponse.newBuilder()
            .addAllBitbucketServerConnectedRepositories(
                new ArrayList<BitbucketServerConnectedRepository>())
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("batchCreateBitbucketServerConnectedRepositoriesTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    String parent = "parent-995424086";

    BatchCreateBitbucketServerConnectedRepositoriesResponse actualResponse =
        client.batchCreateBitbucketServerConnectedRepositoriesAsync(parent).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    BatchCreateBitbucketServerConnectedRepositoriesRequest actualRequest =
        ((BatchCreateBitbucketServerConnectedRepositoriesRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void batchCreateBitbucketServerConnectedRepositoriesExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String parent = "parent-995424086";
      client.batchCreateBitbucketServerConnectedRepositoriesAsync(parent).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void createGitHubEnterpriseConfigTest() throws Exception {
    GitHubEnterpriseConfig expectedResponse =
        GitHubEnterpriseConfig.newBuilder()
            .setName("name3373707")
            .setHostUrl("hostUrl1098684071")
            .setAppId(-1411074055)
            .setCreateTime(Timestamp.newBuilder().build())
            .setWebhookKey("webhookKey311855208")
            .setPeeredNetwork("peeredNetwork-848871059")
            .setSecrets(GitHubEnterpriseSecrets.newBuilder().build())
            .setDisplayName("displayName1714148973")
            .setSslCa("sslCa109736842")
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("createGitHubEnterpriseConfigTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    String parent = "parent-995424086";
    GitHubEnterpriseConfig config = GitHubEnterpriseConfig.newBuilder().build();

    GitHubEnterpriseConfig actualResponse =
        client.createGitHubEnterpriseConfigAsync(parent, config).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateGitHubEnterpriseConfigRequest actualRequest =
        ((CreateGitHubEnterpriseConfigRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(config, actualRequest.getConfig());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createGitHubEnterpriseConfigExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String parent = "parent-995424086";
      GitHubEnterpriseConfig config = GitHubEnterpriseConfig.newBuilder().build();
      client.createGitHubEnterpriseConfigAsync(parent, config).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void createGitHubEnterpriseConfigTest2() throws Exception {
    GitHubEnterpriseConfig expectedResponse =
        GitHubEnterpriseConfig.newBuilder()
            .setName("name3373707")
            .setHostUrl("hostUrl1098684071")
            .setAppId(-1411074055)
            .setCreateTime(Timestamp.newBuilder().build())
            .setWebhookKey("webhookKey311855208")
            .setPeeredNetwork("peeredNetwork-848871059")
            .setSecrets(GitHubEnterpriseSecrets.newBuilder().build())
            .setDisplayName("displayName1714148973")
            .setSslCa("sslCa109736842")
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("createGitHubEnterpriseConfigTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    String parent = "parent-995424086";
    GitHubEnterpriseConfig config = GitHubEnterpriseConfig.newBuilder().build();
    String gheConfigId = "gheConfigId-2044734527";

    GitHubEnterpriseConfig actualResponse =
        client.createGitHubEnterpriseConfigAsync(parent, config, gheConfigId).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateGitHubEnterpriseConfigRequest actualRequest =
        ((CreateGitHubEnterpriseConfigRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(config, actualRequest.getConfig());
    Assert.assertEquals(gheConfigId, actualRequest.getGheConfigId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createGitHubEnterpriseConfigExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String parent = "parent-995424086";
      GitHubEnterpriseConfig config = GitHubEnterpriseConfig.newBuilder().build();
      String gheConfigId = "gheConfigId-2044734527";
      client.createGitHubEnterpriseConfigAsync(parent, config, gheConfigId).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void updateGitHubEnterpriseConfigTest() throws Exception {
    GitHubEnterpriseConfig expectedResponse =
        GitHubEnterpriseConfig.newBuilder()
            .setName("name3373707")
            .setHostUrl("hostUrl1098684071")
            .setAppId(-1411074055)
            .setCreateTime(Timestamp.newBuilder().build())
            .setWebhookKey("webhookKey311855208")
            .setPeeredNetwork("peeredNetwork-848871059")
            .setSecrets(GitHubEnterpriseSecrets.newBuilder().build())
            .setDisplayName("displayName1714148973")
            .setSslCa("sslCa109736842")
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("updateGitHubEnterpriseConfigTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    GitHubEnterpriseConfig githubEnterpriseConfig = GitHubEnterpriseConfig.newBuilder().build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    GitHubEnterpriseConfig actualResponse =
        client.updateGitHubEnterpriseConfigAsync(githubEnterpriseConfig, updateMask).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    UpdateGitHubEnterpriseConfigRequest actualRequest =
        ((UpdateGitHubEnterpriseConfigRequest) actualRequests.get(0));

    Assert.assertEquals(githubEnterpriseConfig, actualRequest.getGithubEnterpriseConfig());
    Assert.assertEquals(updateMask, actualRequest.getUpdateMask());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void updateGitHubEnterpriseConfigExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      GitHubEnterpriseConfig githubEnterpriseConfig = GitHubEnterpriseConfig.newBuilder().build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      client.updateGitHubEnterpriseConfigAsync(githubEnterpriseConfig, updateMask).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void getGitHubEnterpriseConfigTest() throws Exception {
    GitHubEnterpriseConfig expectedResponse =
        GitHubEnterpriseConfig.newBuilder()
            .setName("name3373707")
            .setHostUrl("hostUrl1098684071")
            .setAppId(-1411074055)
            .setCreateTime(Timestamp.newBuilder().build())
            .setWebhookKey("webhookKey311855208")
            .setPeeredNetwork("peeredNetwork-848871059")
            .setSecrets(GitHubEnterpriseSecrets.newBuilder().build())
            .setDisplayName("displayName1714148973")
            .setSslCa("sslCa109736842")
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String name = "name3373707";

    GitHubEnterpriseConfig actualResponse = client.getGitHubEnterpriseConfig(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetGitHubEnterpriseConfigRequest actualRequest =
        ((GetGitHubEnterpriseConfigRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getGitHubEnterpriseConfigExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String name = "name3373707";
      client.getGitHubEnterpriseConfig(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listGitHubEnterpriseConfigsTest() throws Exception {
    ListGithubEnterpriseConfigsResponse expectedResponse =
        ListGithubEnterpriseConfigsResponse.newBuilder()
            .addAllConfigs(new ArrayList<GitHubEnterpriseConfig>())
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListGithubEnterpriseConfigsResponse actualResponse = client.listGitHubEnterpriseConfigs(parent);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListGithubEnterpriseConfigsRequest actualRequest =
        ((ListGithubEnterpriseConfigsRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listGitHubEnterpriseConfigsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String parent = "parent-995424086";
      client.listGitHubEnterpriseConfigs(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteGitHubEnterpriseConfigTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("deleteGitHubEnterpriseConfigTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    String name = "name3373707";

    client.deleteGitHubEnterpriseConfigAsync(name).get();

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteGitHubEnterpriseConfigRequest actualRequest =
        ((DeleteGitHubEnterpriseConfigRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteGitHubEnterpriseConfigExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String name = "name3373707";
      client.deleteGitHubEnterpriseConfigAsync(name).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void createWorkerPoolTest() throws Exception {
    WorkerPool expectedResponse =
        WorkerPool.newBuilder()
            .setName(WorkerPoolName.of("[PROJECT]", "[LOCATION]", "[WORKER_POOL]").toString())
            .setDisplayName("displayName1714148973")
            .setUid("uid115792")
            .putAllAnnotations(new HashMap<String, String>())
            .setCreateTime(Timestamp.newBuilder().build())
            .setUpdateTime(Timestamp.newBuilder().build())
            .setDeleteTime(Timestamp.newBuilder().build())
            .setEtag("etag3123477")
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("createWorkerPoolTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
    WorkerPool workerPool = WorkerPool.newBuilder().build();
    String workerPoolId = "workerPoolId-46320779";

    WorkerPool actualResponse =
        client.createWorkerPoolAsync(parent, workerPool, workerPoolId).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateWorkerPoolRequest actualRequest = ((CreateWorkerPoolRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertEquals(workerPool, actualRequest.getWorkerPool());
    Assert.assertEquals(workerPoolId, actualRequest.getWorkerPoolId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createWorkerPoolExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
      WorkerPool workerPool = WorkerPool.newBuilder().build();
      String workerPoolId = "workerPoolId-46320779";
      client.createWorkerPoolAsync(parent, workerPool, workerPoolId).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void createWorkerPoolTest2() throws Exception {
    WorkerPool expectedResponse =
        WorkerPool.newBuilder()
            .setName(WorkerPoolName.of("[PROJECT]", "[LOCATION]", "[WORKER_POOL]").toString())
            .setDisplayName("displayName1714148973")
            .setUid("uid115792")
            .putAllAnnotations(new HashMap<String, String>())
            .setCreateTime(Timestamp.newBuilder().build())
            .setUpdateTime(Timestamp.newBuilder().build())
            .setDeleteTime(Timestamp.newBuilder().build())
            .setEtag("etag3123477")
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("createWorkerPoolTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    String parent = "parent-995424086";
    WorkerPool workerPool = WorkerPool.newBuilder().build();
    String workerPoolId = "workerPoolId-46320779";

    WorkerPool actualResponse =
        client.createWorkerPoolAsync(parent, workerPool, workerPoolId).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    CreateWorkerPoolRequest actualRequest = ((CreateWorkerPoolRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertEquals(workerPool, actualRequest.getWorkerPool());
    Assert.assertEquals(workerPoolId, actualRequest.getWorkerPoolId());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void createWorkerPoolExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String parent = "parent-995424086";
      WorkerPool workerPool = WorkerPool.newBuilder().build();
      String workerPoolId = "workerPoolId-46320779";
      client.createWorkerPoolAsync(parent, workerPool, workerPoolId).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void getWorkerPoolTest() throws Exception {
    WorkerPool expectedResponse =
        WorkerPool.newBuilder()
            .setName(WorkerPoolName.of("[PROJECT]", "[LOCATION]", "[WORKER_POOL]").toString())
            .setDisplayName("displayName1714148973")
            .setUid("uid115792")
            .putAllAnnotations(new HashMap<String, String>())
            .setCreateTime(Timestamp.newBuilder().build())
            .setUpdateTime(Timestamp.newBuilder().build())
            .setDeleteTime(Timestamp.newBuilder().build())
            .setEtag("etag3123477")
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    WorkerPoolName name = WorkerPoolName.of("[PROJECT]", "[LOCATION]", "[WORKER_POOL]");

    WorkerPool actualResponse = client.getWorkerPool(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetWorkerPoolRequest actualRequest = ((GetWorkerPoolRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getWorkerPoolExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      WorkerPoolName name = WorkerPoolName.of("[PROJECT]", "[LOCATION]", "[WORKER_POOL]");
      client.getWorkerPool(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getWorkerPoolTest2() throws Exception {
    WorkerPool expectedResponse =
        WorkerPool.newBuilder()
            .setName(WorkerPoolName.of("[PROJECT]", "[LOCATION]", "[WORKER_POOL]").toString())
            .setDisplayName("displayName1714148973")
            .setUid("uid115792")
            .putAllAnnotations(new HashMap<String, String>())
            .setCreateTime(Timestamp.newBuilder().build())
            .setUpdateTime(Timestamp.newBuilder().build())
            .setDeleteTime(Timestamp.newBuilder().build())
            .setEtag("etag3123477")
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String name = "name3373707";

    WorkerPool actualResponse = client.getWorkerPool(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetWorkerPoolRequest actualRequest = ((GetWorkerPoolRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getWorkerPoolExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String name = "name3373707";
      client.getWorkerPool(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void deleteWorkerPoolTest() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("deleteWorkerPoolTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    WorkerPoolName name = WorkerPoolName.of("[PROJECT]", "[LOCATION]", "[WORKER_POOL]");

    client.deleteWorkerPoolAsync(name).get();

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteWorkerPoolRequest actualRequest = ((DeleteWorkerPoolRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteWorkerPoolExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      WorkerPoolName name = WorkerPoolName.of("[PROJECT]", "[LOCATION]", "[WORKER_POOL]");
      client.deleteWorkerPoolAsync(name).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void deleteWorkerPoolTest2() throws Exception {
    Empty expectedResponse = Empty.newBuilder().build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("deleteWorkerPoolTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    String name = "name3373707";

    client.deleteWorkerPoolAsync(name).get();

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    DeleteWorkerPoolRequest actualRequest = ((DeleteWorkerPoolRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void deleteWorkerPoolExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String name = "name3373707";
      client.deleteWorkerPoolAsync(name).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void updateWorkerPoolTest() throws Exception {
    WorkerPool expectedResponse =
        WorkerPool.newBuilder()
            .setName(WorkerPoolName.of("[PROJECT]", "[LOCATION]", "[WORKER_POOL]").toString())
            .setDisplayName("displayName1714148973")
            .setUid("uid115792")
            .putAllAnnotations(new HashMap<String, String>())
            .setCreateTime(Timestamp.newBuilder().build())
            .setUpdateTime(Timestamp.newBuilder().build())
            .setDeleteTime(Timestamp.newBuilder().build())
            .setEtag("etag3123477")
            .build();
    Operation resultOperation =
        Operation.newBuilder()
            .setName("updateWorkerPoolTest")
            .setDone(true)
            .setResponse(Any.pack(expectedResponse))
            .build();
    mockCloudBuild.addResponse(resultOperation);

    WorkerPool workerPool = WorkerPool.newBuilder().build();
    FieldMask updateMask = FieldMask.newBuilder().build();

    WorkerPool actualResponse = client.updateWorkerPoolAsync(workerPool, updateMask).get();
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    UpdateWorkerPoolRequest actualRequest = ((UpdateWorkerPoolRequest) actualRequests.get(0));

    Assert.assertEquals(workerPool, actualRequest.getWorkerPool());
    Assert.assertEquals(updateMask, actualRequest.getUpdateMask());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void updateWorkerPoolExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      WorkerPool workerPool = WorkerPool.newBuilder().build();
      FieldMask updateMask = FieldMask.newBuilder().build();
      client.updateWorkerPoolAsync(workerPool, updateMask).get();
      Assert.fail("No exception raised");
    } catch (ExecutionException e) {
      Assert.assertEquals(InvalidArgumentException.class, e.getCause().getClass());
      InvalidArgumentException apiException = ((InvalidArgumentException) e.getCause());
      Assert.assertEquals(StatusCode.Code.INVALID_ARGUMENT, apiException.getStatusCode().getCode());
    }
  }

  @Test
  public void listWorkerPoolsTest() throws Exception {
    WorkerPool responsesElement = WorkerPool.newBuilder().build();
    ListWorkerPoolsResponse expectedResponse =
        ListWorkerPoolsResponse.newBuilder()
            .setNextPageToken("")
            .addAllWorkerPools(Arrays.asList(responsesElement))
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");

    ListWorkerPoolsPagedResponse pagedListResponse = client.listWorkerPools(parent);

    List<WorkerPool> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getWorkerPoolsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListWorkerPoolsRequest actualRequest = ((ListWorkerPoolsRequest) actualRequests.get(0));

    Assert.assertEquals(parent.toString(), actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listWorkerPoolsExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
      client.listWorkerPools(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void listWorkerPoolsTest2() throws Exception {
    WorkerPool responsesElement = WorkerPool.newBuilder().build();
    ListWorkerPoolsResponse expectedResponse =
        ListWorkerPoolsResponse.newBuilder()
            .setNextPageToken("")
            .addAllWorkerPools(Arrays.asList(responsesElement))
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String parent = "parent-995424086";

    ListWorkerPoolsPagedResponse pagedListResponse = client.listWorkerPools(parent);

    List<WorkerPool> resources = Lists.newArrayList(pagedListResponse.iterateAll());

    Assert.assertEquals(1, resources.size());
    Assert.assertEquals(expectedResponse.getWorkerPoolsList().get(0), resources.get(0));

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    ListWorkerPoolsRequest actualRequest = ((ListWorkerPoolsRequest) actualRequests.get(0));

    Assert.assertEquals(parent, actualRequest.getParent());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void listWorkerPoolsExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String parent = "parent-995424086";
      client.listWorkerPools(parent);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getDefaultServiceAccountTest() throws Exception {
    DefaultServiceAccount expectedResponse =
        DefaultServiceAccount.newBuilder()
            .setName(DefaultServiceAccountName.of("[PROJECT]", "[LOCATION]").toString())
            .setServiceAccountEmail("serviceAccountEmail1825953988")
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    DefaultServiceAccountName name = DefaultServiceAccountName.of("[PROJECT]", "[LOCATION]");

    DefaultServiceAccount actualResponse = client.getDefaultServiceAccount(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetDefaultServiceAccountRequest actualRequest =
        ((GetDefaultServiceAccountRequest) actualRequests.get(0));

    Assert.assertEquals(name.toString(), actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getDefaultServiceAccountExceptionTest() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      DefaultServiceAccountName name = DefaultServiceAccountName.of("[PROJECT]", "[LOCATION]");
      client.getDefaultServiceAccount(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }

  @Test
  public void getDefaultServiceAccountTest2() throws Exception {
    DefaultServiceAccount expectedResponse =
        DefaultServiceAccount.newBuilder()
            .setName(DefaultServiceAccountName.of("[PROJECT]", "[LOCATION]").toString())
            .setServiceAccountEmail("serviceAccountEmail1825953988")
            .build();
    mockCloudBuild.addResponse(expectedResponse);

    String name = "name3373707";

    DefaultServiceAccount actualResponse = client.getDefaultServiceAccount(name);
    Assert.assertEquals(expectedResponse, actualResponse);

    List<AbstractMessage> actualRequests = mockCloudBuild.getRequests();
    Assert.assertEquals(1, actualRequests.size());
    GetDefaultServiceAccountRequest actualRequest =
        ((GetDefaultServiceAccountRequest) actualRequests.get(0));

    Assert.assertEquals(name, actualRequest.getName());
    Assert.assertTrue(
        channelProvider.isHeaderSent(
            ApiClientHeaderProvider.getDefaultApiClientHeaderKey(),
            GaxGrpcProperties.getDefaultApiClientHeaderPattern()));
  }

  @Test
  public void getDefaultServiceAccountExceptionTest2() throws Exception {
    StatusRuntimeException exception = new StatusRuntimeException(io.grpc.Status.INVALID_ARGUMENT);
    mockCloudBuild.addException(exception);

    try {
      String name = "name3373707";
      client.getDefaultServiceAccount(name);
      Assert.fail("No exception raised");
    } catch (InvalidArgumentException e) {
      // Expected exception.
    }
  }
}
