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

package com.google.cloud.devtools.cloudbuild.v1.stub;

import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListBitbucketServerConfigsPagedResponse;
import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListBitbucketServerRepositoriesPagedResponse;
import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListBuildTriggersPagedResponse;
import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListBuildsPagedResponse;
import static com.google.cloud.devtools.cloudbuild.v1.CloudBuildClient.ListWorkerPoolsPagedResponse;

import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.core.BackgroundResourceAggregation;
import com.google.api.gax.grpc.GrpcCallSettings;
import com.google.api.gax.grpc.GrpcStubCallableFactory;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.OperationCallable;
import com.google.api.gax.rpc.RequestParamsBuilder;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.api.pathtemplate.PathTemplate;
import com.google.cloudbuild.v1.ApproveBuildRequest;
import com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesRequest;
import com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesResponse;
import com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesResponseMetadata;
import com.google.cloudbuild.v1.BitbucketServerConfig;
import com.google.cloudbuild.v1.Build;
import com.google.cloudbuild.v1.BuildOperationMetadata;
import com.google.cloudbuild.v1.BuildTrigger;
import com.google.cloudbuild.v1.CancelBuildRequest;
import com.google.cloudbuild.v1.CreateBitbucketServerConfigOperationMetadata;
import com.google.cloudbuild.v1.CreateBitbucketServerConfigRequest;
import com.google.cloudbuild.v1.CreateBuildRequest;
import com.google.cloudbuild.v1.CreateBuildTriggerRequest;
import com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigOperationMetadata;
import com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigRequest;
import com.google.cloudbuild.v1.CreateWorkerPoolOperationMetadata;
import com.google.cloudbuild.v1.CreateWorkerPoolRequest;
import com.google.cloudbuild.v1.DefaultServiceAccount;
import com.google.cloudbuild.v1.DeleteBitbucketServerConfigOperationMetadata;
import com.google.cloudbuild.v1.DeleteBitbucketServerConfigRequest;
import com.google.cloudbuild.v1.DeleteBuildTriggerRequest;
import com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigOperationMetadata;
import com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigRequest;
import com.google.cloudbuild.v1.DeleteWorkerPoolOperationMetadata;
import com.google.cloudbuild.v1.DeleteWorkerPoolRequest;
import com.google.cloudbuild.v1.GetBitbucketServerConfigRequest;
import com.google.cloudbuild.v1.GetBuildRequest;
import com.google.cloudbuild.v1.GetBuildTriggerRequest;
import com.google.cloudbuild.v1.GetDefaultServiceAccountRequest;
import com.google.cloudbuild.v1.GetGitHubEnterpriseConfigRequest;
import com.google.cloudbuild.v1.GetWorkerPoolRequest;
import com.google.cloudbuild.v1.GitHubEnterpriseConfig;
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
import com.google.cloudbuild.v1.ReceiveTriggerWebhookRequest;
import com.google.cloudbuild.v1.ReceiveTriggerWebhookResponse;
import com.google.cloudbuild.v1.RegionalWebhookRequest;
import com.google.cloudbuild.v1.RemoveBitbucketServerConnectedRepositoryRequest;
import com.google.cloudbuild.v1.RetryBuildRequest;
import com.google.cloudbuild.v1.RunBuildTriggerRequest;
import com.google.cloudbuild.v1.UpdateBitbucketServerConfigOperationMetadata;
import com.google.cloudbuild.v1.UpdateBitbucketServerConfigRequest;
import com.google.cloudbuild.v1.UpdateBuildTriggerRequest;
import com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigOperationMetadata;
import com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigRequest;
import com.google.cloudbuild.v1.UpdateWorkerPoolOperationMetadata;
import com.google.cloudbuild.v1.UpdateWorkerPoolRequest;
import com.google.cloudbuild.v1.WebhookRequest;
import com.google.cloudbuild.v1.WorkerPool;
import com.google.longrunning.Operation;
import com.google.longrunning.stub.GrpcOperationsStub;
import com.google.protobuf.Empty;
import io.grpc.MethodDescriptor;
import io.grpc.protobuf.ProtoUtils;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * gRPC stub implementation for the CloudBuild service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class GrpcCloudBuildStub extends CloudBuildStub {
  private static final MethodDescriptor<CreateBuildRequest, Operation> createBuildMethodDescriptor =
      MethodDescriptor.<CreateBuildRequest, Operation>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/CreateBuild")
          .setRequestMarshaller(ProtoUtils.marshaller(CreateBuildRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<GetBuildRequest, Build> getBuildMethodDescriptor =
      MethodDescriptor.<GetBuildRequest, Build>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/GetBuild")
          .setRequestMarshaller(ProtoUtils.marshaller(GetBuildRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Build.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<ListBuildsRequest, ListBuildsResponse>
      listBuildsMethodDescriptor =
          MethodDescriptor.<ListBuildsRequest, ListBuildsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/ListBuilds")
              .setRequestMarshaller(ProtoUtils.marshaller(ListBuildsRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(ListBuildsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<CancelBuildRequest, Build> cancelBuildMethodDescriptor =
      MethodDescriptor.<CancelBuildRequest, Build>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/CancelBuild")
          .setRequestMarshaller(ProtoUtils.marshaller(CancelBuildRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Build.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<RetryBuildRequest, Operation> retryBuildMethodDescriptor =
      MethodDescriptor.<RetryBuildRequest, Operation>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/RetryBuild")
          .setRequestMarshaller(ProtoUtils.marshaller(RetryBuildRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<ApproveBuildRequest, Operation>
      approveBuildMethodDescriptor =
          MethodDescriptor.<ApproveBuildRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/ApproveBuild")
              .setRequestMarshaller(ProtoUtils.marshaller(ApproveBuildRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<CreateBuildTriggerRequest, BuildTrigger>
      createBuildTriggerMethodDescriptor =
          MethodDescriptor.<CreateBuildTriggerRequest, BuildTrigger>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/CreateBuildTrigger")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(CreateBuildTriggerRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(BuildTrigger.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetBuildTriggerRequest, BuildTrigger>
      getBuildTriggerMethodDescriptor =
          MethodDescriptor.<GetBuildTriggerRequest, BuildTrigger>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/GetBuildTrigger")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(GetBuildTriggerRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(BuildTrigger.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<ListBuildTriggersRequest, ListBuildTriggersResponse>
      listBuildTriggersMethodDescriptor =
          MethodDescriptor.<ListBuildTriggersRequest, ListBuildTriggersResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/ListBuildTriggers")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListBuildTriggersRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListBuildTriggersResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<DeleteBuildTriggerRequest, Empty>
      deleteBuildTriggerMethodDescriptor =
          MethodDescriptor.<DeleteBuildTriggerRequest, Empty>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/DeleteBuildTrigger")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(DeleteBuildTriggerRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Empty.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<UpdateBuildTriggerRequest, BuildTrigger>
      updateBuildTriggerMethodDescriptor =
          MethodDescriptor.<UpdateBuildTriggerRequest, BuildTrigger>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/UpdateBuildTrigger")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(UpdateBuildTriggerRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(BuildTrigger.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<RunBuildTriggerRequest, Operation>
      runBuildTriggerMethodDescriptor =
          MethodDescriptor.<RunBuildTriggerRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/RunBuildTrigger")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(RunBuildTriggerRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<WebhookRequest, Empty>
      receiveGitHubDotComWebhookMethodDescriptor =
          MethodDescriptor.<WebhookRequest, Empty>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/ReceiveGitHubDotComWebhook")
              .setRequestMarshaller(ProtoUtils.marshaller(WebhookRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Empty.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<RegionalWebhookRequest, Empty>
      receiveRegionalWebhookMethodDescriptor =
          MethodDescriptor.<RegionalWebhookRequest, Empty>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/ReceiveRegionalWebhook")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(RegionalWebhookRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Empty.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<WebhookRequest, Empty> receiveWebhookMethodDescriptor =
      MethodDescriptor.<WebhookRequest, Empty>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/ReceiveWebhook")
          .setRequestMarshaller(ProtoUtils.marshaller(WebhookRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Empty.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<ReceiveTriggerWebhookRequest, ReceiveTriggerWebhookResponse>
      receiveTriggerWebhookMethodDescriptor =
          MethodDescriptor.<ReceiveTriggerWebhookRequest, ReceiveTriggerWebhookResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/ReceiveTriggerWebhook")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ReceiveTriggerWebhookRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ReceiveTriggerWebhookResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<CreateBitbucketServerConfigRequest, Operation>
      createBitbucketServerConfigMethodDescriptor =
          MethodDescriptor.<CreateBitbucketServerConfigRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/CreateBitbucketServerConfig")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(CreateBitbucketServerConfigRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<UpdateBitbucketServerConfigRequest, Operation>
      updateBitbucketServerConfigMethodDescriptor =
          MethodDescriptor.<UpdateBitbucketServerConfigRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/UpdateBitbucketServerConfig")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(UpdateBitbucketServerConfigRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetBitbucketServerConfigRequest, BitbucketServerConfig>
      getBitbucketServerConfigMethodDescriptor =
          MethodDescriptor.<GetBitbucketServerConfigRequest, BitbucketServerConfig>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/GetBitbucketServerConfig")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(GetBitbucketServerConfigRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(BitbucketServerConfig.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          ListBitbucketServerConfigsRequest, ListBitbucketServerConfigsResponse>
      listBitbucketServerConfigsMethodDescriptor =
          MethodDescriptor
              .<ListBitbucketServerConfigsRequest, ListBitbucketServerConfigsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/ListBitbucketServerConfigs")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListBitbucketServerConfigsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListBitbucketServerConfigsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<DeleteBitbucketServerConfigRequest, Operation>
      deleteBitbucketServerConfigMethodDescriptor =
          MethodDescriptor.<DeleteBitbucketServerConfigRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/DeleteBitbucketServerConfig")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(DeleteBitbucketServerConfigRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          ListBitbucketServerRepositoriesRequest, ListBitbucketServerRepositoriesResponse>
      listBitbucketServerRepositoriesMethodDescriptor =
          MethodDescriptor
              .<ListBitbucketServerRepositoriesRequest, ListBitbucketServerRepositoriesResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/ListBitbucketServerRepositories")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      ListBitbucketServerRepositoriesRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      ListBitbucketServerRepositoriesResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<RemoveBitbucketServerConnectedRepositoryRequest, Empty>
      removeBitbucketServerConnectedRepositoryMethodDescriptor =
          MethodDescriptor.<RemoveBitbucketServerConnectedRepositoryRequest, Empty>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/RemoveBitbucketServerConnectedRepository")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      RemoveBitbucketServerConnectedRepositoryRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Empty.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          BatchCreateBitbucketServerConnectedRepositoriesRequest, Operation>
      batchCreateBitbucketServerConnectedRepositoriesMethodDescriptor =
          MethodDescriptor
              .<BatchCreateBitbucketServerConnectedRepositoriesRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/BatchCreateBitbucketServerConnectedRepositories")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(
                      BatchCreateBitbucketServerConnectedRepositoriesRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<CreateGitHubEnterpriseConfigRequest, Operation>
      createGitHubEnterpriseConfigMethodDescriptor =
          MethodDescriptor.<CreateGitHubEnterpriseConfigRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/CreateGitHubEnterpriseConfig")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(CreateGitHubEnterpriseConfigRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<UpdateGitHubEnterpriseConfigRequest, Operation>
      updateGitHubEnterpriseConfigMethodDescriptor =
          MethodDescriptor.<UpdateGitHubEnterpriseConfigRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/UpdateGitHubEnterpriseConfig")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(UpdateGitHubEnterpriseConfigRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetGitHubEnterpriseConfigRequest, GitHubEnterpriseConfig>
      getGitHubEnterpriseConfigMethodDescriptor =
          MethodDescriptor.<GetGitHubEnterpriseConfigRequest, GitHubEnterpriseConfig>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/GetGitHubEnterpriseConfig")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(GetGitHubEnterpriseConfigRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(GitHubEnterpriseConfig.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          ListGithubEnterpriseConfigsRequest, ListGithubEnterpriseConfigsResponse>
      listGitHubEnterpriseConfigsMethodDescriptor =
          MethodDescriptor
              .<ListGithubEnterpriseConfigsRequest, ListGithubEnterpriseConfigsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/ListGitHubEnterpriseConfigs")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListGithubEnterpriseConfigsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListGithubEnterpriseConfigsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<DeleteGitHubEnterpriseConfigRequest, Operation>
      deleteGitHubEnterpriseConfigMethodDescriptor =
          MethodDescriptor.<DeleteGitHubEnterpriseConfigRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/DeleteGitHubEnterpriseConfig")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(DeleteGitHubEnterpriseConfigRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<CreateWorkerPoolRequest, Operation>
      createWorkerPoolMethodDescriptor =
          MethodDescriptor.<CreateWorkerPoolRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/CreateWorkerPool")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(CreateWorkerPoolRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetWorkerPoolRequest, WorkerPool>
      getWorkerPoolMethodDescriptor =
          MethodDescriptor.<GetWorkerPoolRequest, WorkerPool>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/GetWorkerPool")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(GetWorkerPoolRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(WorkerPool.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<DeleteWorkerPoolRequest, Operation>
      deleteWorkerPoolMethodDescriptor =
          MethodDescriptor.<DeleteWorkerPoolRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/DeleteWorkerPool")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(DeleteWorkerPoolRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<UpdateWorkerPoolRequest, Operation>
      updateWorkerPoolMethodDescriptor =
          MethodDescriptor.<UpdateWorkerPoolRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/UpdateWorkerPool")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(UpdateWorkerPoolRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<ListWorkerPoolsRequest, ListWorkerPoolsResponse>
      listWorkerPoolsMethodDescriptor =
          MethodDescriptor.<ListWorkerPoolsRequest, ListWorkerPoolsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/ListWorkerPools")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListWorkerPoolsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListWorkerPoolsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetDefaultServiceAccountRequest, DefaultServiceAccount>
      getDefaultServiceAccountMethodDescriptor =
          MethodDescriptor.<GetDefaultServiceAccountRequest, DefaultServiceAccount>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/GetDefaultServiceAccount")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(GetDefaultServiceAccountRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(DefaultServiceAccount.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private final UnaryCallable<CreateBuildRequest, Operation> createBuildCallable;
  private final OperationCallable<CreateBuildRequest, Build, BuildOperationMetadata>
      createBuildOperationCallable;
  private final UnaryCallable<GetBuildRequest, Build> getBuildCallable;
  private final UnaryCallable<ListBuildsRequest, ListBuildsResponse> listBuildsCallable;
  private final UnaryCallable<ListBuildsRequest, ListBuildsPagedResponse> listBuildsPagedCallable;
  private final UnaryCallable<CancelBuildRequest, Build> cancelBuildCallable;
  private final UnaryCallable<RetryBuildRequest, Operation> retryBuildCallable;
  private final OperationCallable<RetryBuildRequest, Build, BuildOperationMetadata>
      retryBuildOperationCallable;
  private final UnaryCallable<ApproveBuildRequest, Operation> approveBuildCallable;
  private final OperationCallable<ApproveBuildRequest, Build, BuildOperationMetadata>
      approveBuildOperationCallable;
  private final UnaryCallable<CreateBuildTriggerRequest, BuildTrigger> createBuildTriggerCallable;
  private final UnaryCallable<GetBuildTriggerRequest, BuildTrigger> getBuildTriggerCallable;
  private final UnaryCallable<ListBuildTriggersRequest, ListBuildTriggersResponse>
      listBuildTriggersCallable;
  private final UnaryCallable<ListBuildTriggersRequest, ListBuildTriggersPagedResponse>
      listBuildTriggersPagedCallable;
  private final UnaryCallable<DeleteBuildTriggerRequest, Empty> deleteBuildTriggerCallable;
  private final UnaryCallable<UpdateBuildTriggerRequest, BuildTrigger> updateBuildTriggerCallable;
  private final UnaryCallable<RunBuildTriggerRequest, Operation> runBuildTriggerCallable;
  private final OperationCallable<RunBuildTriggerRequest, Build, BuildOperationMetadata>
      runBuildTriggerOperationCallable;
  private final UnaryCallable<WebhookRequest, Empty> receiveGitHubDotComWebhookCallable;
  private final UnaryCallable<RegionalWebhookRequest, Empty> receiveRegionalWebhookCallable;
  private final UnaryCallable<WebhookRequest, Empty> receiveWebhookCallable;
  private final UnaryCallable<ReceiveTriggerWebhookRequest, ReceiveTriggerWebhookResponse>
      receiveTriggerWebhookCallable;
  private final UnaryCallable<CreateBitbucketServerConfigRequest, Operation>
      createBitbucketServerConfigCallable;
  private final OperationCallable<
          CreateBitbucketServerConfigRequest,
          BitbucketServerConfig,
          CreateBitbucketServerConfigOperationMetadata>
      createBitbucketServerConfigOperationCallable;
  private final UnaryCallable<UpdateBitbucketServerConfigRequest, Operation>
      updateBitbucketServerConfigCallable;
  private final OperationCallable<
          UpdateBitbucketServerConfigRequest,
          BitbucketServerConfig,
          UpdateBitbucketServerConfigOperationMetadata>
      updateBitbucketServerConfigOperationCallable;
  private final UnaryCallable<GetBitbucketServerConfigRequest, BitbucketServerConfig>
      getBitbucketServerConfigCallable;
  private final UnaryCallable<ListBitbucketServerConfigsRequest, ListBitbucketServerConfigsResponse>
      listBitbucketServerConfigsCallable;
  private final UnaryCallable<
          ListBitbucketServerConfigsRequest, ListBitbucketServerConfigsPagedResponse>
      listBitbucketServerConfigsPagedCallable;
  private final UnaryCallable<DeleteBitbucketServerConfigRequest, Operation>
      deleteBitbucketServerConfigCallable;
  private final OperationCallable<
          DeleteBitbucketServerConfigRequest, Empty, DeleteBitbucketServerConfigOperationMetadata>
      deleteBitbucketServerConfigOperationCallable;
  private final UnaryCallable<
          ListBitbucketServerRepositoriesRequest, ListBitbucketServerRepositoriesResponse>
      listBitbucketServerRepositoriesCallable;
  private final UnaryCallable<
          ListBitbucketServerRepositoriesRequest, ListBitbucketServerRepositoriesPagedResponse>
      listBitbucketServerRepositoriesPagedCallable;
  private final UnaryCallable<RemoveBitbucketServerConnectedRepositoryRequest, Empty>
      removeBitbucketServerConnectedRepositoryCallable;
  private final UnaryCallable<BatchCreateBitbucketServerConnectedRepositoriesRequest, Operation>
      batchCreateBitbucketServerConnectedRepositoriesCallable;
  private final OperationCallable<
          BatchCreateBitbucketServerConnectedRepositoriesRequest,
          BatchCreateBitbucketServerConnectedRepositoriesResponse,
          BatchCreateBitbucketServerConnectedRepositoriesResponseMetadata>
      batchCreateBitbucketServerConnectedRepositoriesOperationCallable;
  private final UnaryCallable<CreateGitHubEnterpriseConfigRequest, Operation>
      createGitHubEnterpriseConfigCallable;
  private final OperationCallable<
          CreateGitHubEnterpriseConfigRequest,
          GitHubEnterpriseConfig,
          CreateGitHubEnterpriseConfigOperationMetadata>
      createGitHubEnterpriseConfigOperationCallable;
  private final UnaryCallable<UpdateGitHubEnterpriseConfigRequest, Operation>
      updateGitHubEnterpriseConfigCallable;
  private final OperationCallable<
          UpdateGitHubEnterpriseConfigRequest,
          GitHubEnterpriseConfig,
          UpdateGitHubEnterpriseConfigOperationMetadata>
      updateGitHubEnterpriseConfigOperationCallable;
  private final UnaryCallable<GetGitHubEnterpriseConfigRequest, GitHubEnterpriseConfig>
      getGitHubEnterpriseConfigCallable;
  private final UnaryCallable<
          ListGithubEnterpriseConfigsRequest, ListGithubEnterpriseConfigsResponse>
      listGitHubEnterpriseConfigsCallable;
  private final UnaryCallable<DeleteGitHubEnterpriseConfigRequest, Operation>
      deleteGitHubEnterpriseConfigCallable;
  private final OperationCallable<
          DeleteGitHubEnterpriseConfigRequest, Empty, DeleteGitHubEnterpriseConfigOperationMetadata>
      deleteGitHubEnterpriseConfigOperationCallable;
  private final UnaryCallable<CreateWorkerPoolRequest, Operation> createWorkerPoolCallable;
  private final OperationCallable<
          CreateWorkerPoolRequest, WorkerPool, CreateWorkerPoolOperationMetadata>
      createWorkerPoolOperationCallable;
  private final UnaryCallable<GetWorkerPoolRequest, WorkerPool> getWorkerPoolCallable;
  private final UnaryCallable<DeleteWorkerPoolRequest, Operation> deleteWorkerPoolCallable;
  private final OperationCallable<DeleteWorkerPoolRequest, Empty, DeleteWorkerPoolOperationMetadata>
      deleteWorkerPoolOperationCallable;
  private final UnaryCallable<UpdateWorkerPoolRequest, Operation> updateWorkerPoolCallable;
  private final OperationCallable<
          UpdateWorkerPoolRequest, WorkerPool, UpdateWorkerPoolOperationMetadata>
      updateWorkerPoolOperationCallable;
  private final UnaryCallable<ListWorkerPoolsRequest, ListWorkerPoolsResponse>
      listWorkerPoolsCallable;
  private final UnaryCallable<ListWorkerPoolsRequest, ListWorkerPoolsPagedResponse>
      listWorkerPoolsPagedCallable;
  private final UnaryCallable<GetDefaultServiceAccountRequest, DefaultServiceAccount>
      getDefaultServiceAccountCallable;

  private final BackgroundResource backgroundResources;
  private final GrpcOperationsStub operationsStub;
  private final GrpcStubCallableFactory callableFactory;

  private static final PathTemplate CREATE_BUILD_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}");
  private static final PathTemplate GET_BUILD_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/builds/*");
  private static final PathTemplate LIST_BUILDS_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}");
  private static final PathTemplate CANCEL_BUILD_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/builds/*");
  private static final PathTemplate RETRY_BUILD_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/builds/*");
  private static final PathTemplate APPROVE_BUILD_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/builds/*");
  private static final PathTemplate CREATE_BUILD_TRIGGER_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}");
  private static final PathTemplate GET_BUILD_TRIGGER_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/triggers/*");
  private static final PathTemplate LIST_BUILD_TRIGGERS_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}");
  private static final PathTemplate DELETE_BUILD_TRIGGER_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/triggers/*");
  private static final PathTemplate UPDATE_BUILD_TRIGGER_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/triggers/*");
  private static final PathTemplate RUN_BUILD_TRIGGER_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/triggers/*");
  private static final PathTemplate CREATE_BITBUCKET_SERVER_CONFIG_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}");
  private static final PathTemplate UPDATE_BITBUCKET_SERVER_CONFIG_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/bitbucketServerConfigs/*");
  private static final PathTemplate GET_BITBUCKET_SERVER_CONFIG_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/bitbucketServerConfigs/*");
  private static final PathTemplate LIST_BITBUCKET_SERVER_CONFIGS_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}");
  private static final PathTemplate DELETE_BITBUCKET_SERVER_CONFIG_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/bitbucketServerConfigs/*");
  private static final PathTemplate LIST_BITBUCKET_SERVER_REPOSITORIES_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/bitbucketServerConfigs/*");
  private static final PathTemplate REMOVE_BITBUCKET_SERVER_CONNECTED_REPOSITORY_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/bitbucketServerConfigs/*");
  private static final PathTemplate
      BATCH_CREATE_BITBUCKET_SERVER_CONNECTED_REPOSITORIES_0_PATH_TEMPLATE =
          PathTemplate.create("projects/*/locations/{location=*}/bitbucketServerConfigs/*");
  private static final PathTemplate CREATE_GIT_HUB_ENTERPRISE_CONFIG_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}");
  private static final PathTemplate UPDATE_GIT_HUB_ENTERPRISE_CONFIG_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/githubEnterpriseConfigs/*");
  private static final PathTemplate GET_GIT_HUB_ENTERPRISE_CONFIG_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/githubEnterpriseConfigs/*");
  private static final PathTemplate LIST_GIT_HUB_ENTERPRISE_CONFIGS_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}");
  private static final PathTemplate DELETE_GIT_HUB_ENTERPRISE_CONFIG_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/githubEnterpriseConfigs/*");
  private static final PathTemplate CREATE_WORKER_POOL_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}");
  private static final PathTemplate GET_WORKER_POOL_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/workerPools/*");
  private static final PathTemplate DELETE_WORKER_POOL_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/workerPools/*");
  private static final PathTemplate UPDATE_WORKER_POOL_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/workerPools/*");
  private static final PathTemplate LIST_WORKER_POOLS_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}");
  private static final PathTemplate GET_DEFAULT_SERVICE_ACCOUNT_0_PATH_TEMPLATE =
      PathTemplate.create("projects/*/locations/{location=*}/defaultServiceAccount");

  public static final GrpcCloudBuildStub create(CloudBuildStubSettings settings)
      throws IOException {
    return new GrpcCloudBuildStub(settings, ClientContext.create(settings));
  }

  public static final GrpcCloudBuildStub create(ClientContext clientContext) throws IOException {
    return new GrpcCloudBuildStub(CloudBuildStubSettings.newBuilder().build(), clientContext);
  }

  public static final GrpcCloudBuildStub create(
      ClientContext clientContext, GrpcStubCallableFactory callableFactory) throws IOException {
    return new GrpcCloudBuildStub(
        CloudBuildStubSettings.newBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of GrpcCloudBuildStub, using the given settings. This is protected so
   * that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected GrpcCloudBuildStub(CloudBuildStubSettings settings, ClientContext clientContext)
      throws IOException {
    this(settings, clientContext, new GrpcCloudBuildCallableFactory());
  }

  /**
   * Constructs an instance of GrpcCloudBuildStub, using the given settings. This is protected so
   * that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected GrpcCloudBuildStub(
      CloudBuildStubSettings settings,
      ClientContext clientContext,
      GrpcStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;
    this.operationsStub = GrpcOperationsStub.create(clientContext, callableFactory);

    GrpcCallSettings<CreateBuildRequest, Operation> createBuildTransportSettings =
        GrpcCallSettings.<CreateBuildRequest, Operation>newBuilder()
            .setMethodDescriptor(createBuildMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getParent(), "location", CREATE_BUILD_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<GetBuildRequest, Build> getBuildTransportSettings =
        GrpcCallSettings.<GetBuildRequest, Build>newBuilder()
            .setMethodDescriptor(getBuildMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", GET_BUILD_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<ListBuildsRequest, ListBuildsResponse> listBuildsTransportSettings =
        GrpcCallSettings.<ListBuildsRequest, ListBuildsResponse>newBuilder()
            .setMethodDescriptor(listBuildsMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getParent(), "location", LIST_BUILDS_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<CancelBuildRequest, Build> cancelBuildTransportSettings =
        GrpcCallSettings.<CancelBuildRequest, Build>newBuilder()
            .setMethodDescriptor(cancelBuildMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", CANCEL_BUILD_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<RetryBuildRequest, Operation> retryBuildTransportSettings =
        GrpcCallSettings.<RetryBuildRequest, Operation>newBuilder()
            .setMethodDescriptor(retryBuildMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", RETRY_BUILD_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<ApproveBuildRequest, Operation> approveBuildTransportSettings =
        GrpcCallSettings.<ApproveBuildRequest, Operation>newBuilder()
            .setMethodDescriptor(approveBuildMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", APPROVE_BUILD_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .build();
    GrpcCallSettings<CreateBuildTriggerRequest, BuildTrigger> createBuildTriggerTransportSettings =
        GrpcCallSettings.<CreateBuildTriggerRequest, BuildTrigger>newBuilder()
            .setMethodDescriptor(createBuildTriggerMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(
                      request.getParent(), "location", CREATE_BUILD_TRIGGER_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<GetBuildTriggerRequest, BuildTrigger> getBuildTriggerTransportSettings =
        GrpcCallSettings.<GetBuildTriggerRequest, BuildTrigger>newBuilder()
            .setMethodDescriptor(getBuildTriggerMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", GET_BUILD_TRIGGER_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<ListBuildTriggersRequest, ListBuildTriggersResponse>
        listBuildTriggersTransportSettings =
            GrpcCallSettings.<ListBuildTriggersRequest, ListBuildTriggersResponse>newBuilder()
                .setMethodDescriptor(listBuildTriggersMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          request.getParent(), "location", LIST_BUILD_TRIGGERS_0_PATH_TEMPLATE);
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<DeleteBuildTriggerRequest, Empty> deleteBuildTriggerTransportSettings =
        GrpcCallSettings.<DeleteBuildTriggerRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteBuildTriggerMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", DELETE_BUILD_TRIGGER_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<UpdateBuildTriggerRequest, BuildTrigger> updateBuildTriggerTransportSettings =
        GrpcCallSettings.<UpdateBuildTriggerRequest, BuildTrigger>newBuilder()
            .setMethodDescriptor(updateBuildTriggerMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  if (request.getTrigger() != null) {
                    builder.add(
                        request.getTrigger().getResourceName(),
                        "location",
                        UPDATE_BUILD_TRIGGER_0_PATH_TEMPLATE);
                  }
                  return builder.build();
                })
            .build();
    GrpcCallSettings<RunBuildTriggerRequest, Operation> runBuildTriggerTransportSettings =
        GrpcCallSettings.<RunBuildTriggerRequest, Operation>newBuilder()
            .setMethodDescriptor(runBuildTriggerMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", RUN_BUILD_TRIGGER_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<WebhookRequest, Empty> receiveGitHubDotComWebhookTransportSettings =
        GrpcCallSettings.<WebhookRequest, Empty>newBuilder()
            .setMethodDescriptor(receiveGitHubDotComWebhookMethodDescriptor)
            .build();
    GrpcCallSettings<RegionalWebhookRequest, Empty> receiveRegionalWebhookTransportSettings =
        GrpcCallSettings.<RegionalWebhookRequest, Empty>newBuilder()
            .setMethodDescriptor(receiveRegionalWebhookMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("location", String.valueOf(request.getLocation()));
                  return builder.build();
                })
            .build();
    GrpcCallSettings<WebhookRequest, Empty> receiveWebhookTransportSettings =
        GrpcCallSettings.<WebhookRequest, Empty>newBuilder()
            .setMethodDescriptor(receiveWebhookMethodDescriptor)
            .build();
    GrpcCallSettings<ReceiveTriggerWebhookRequest, ReceiveTriggerWebhookResponse>
        receiveTriggerWebhookTransportSettings =
            GrpcCallSettings
                .<ReceiveTriggerWebhookRequest, ReceiveTriggerWebhookResponse>newBuilder()
                .setMethodDescriptor(receiveTriggerWebhookMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      builder.add("project_id", String.valueOf(request.getProjectId()));
                      builder.add("trigger", String.valueOf(request.getTrigger()));
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<CreateBitbucketServerConfigRequest, Operation>
        createBitbucketServerConfigTransportSettings =
            GrpcCallSettings.<CreateBitbucketServerConfigRequest, Operation>newBuilder()
                .setMethodDescriptor(createBitbucketServerConfigMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          request.getParent(),
                          "location",
                          CREATE_BITBUCKET_SERVER_CONFIG_0_PATH_TEMPLATE);
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<UpdateBitbucketServerConfigRequest, Operation>
        updateBitbucketServerConfigTransportSettings =
            GrpcCallSettings.<UpdateBitbucketServerConfigRequest, Operation>newBuilder()
                .setMethodDescriptor(updateBitbucketServerConfigMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      if (request.getBitbucketServerConfig() != null) {
                        builder.add(
                            request.getBitbucketServerConfig().getName(),
                            "location",
                            UPDATE_BITBUCKET_SERVER_CONFIG_0_PATH_TEMPLATE);
                      }
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<GetBitbucketServerConfigRequest, BitbucketServerConfig>
        getBitbucketServerConfigTransportSettings =
            GrpcCallSettings.<GetBitbucketServerConfigRequest, BitbucketServerConfig>newBuilder()
                .setMethodDescriptor(getBitbucketServerConfigMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          request.getName(),
                          "location",
                          GET_BITBUCKET_SERVER_CONFIG_0_PATH_TEMPLATE);
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<ListBitbucketServerConfigsRequest, ListBitbucketServerConfigsResponse>
        listBitbucketServerConfigsTransportSettings =
            GrpcCallSettings
                .<ListBitbucketServerConfigsRequest, ListBitbucketServerConfigsResponse>newBuilder()
                .setMethodDescriptor(listBitbucketServerConfigsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          request.getParent(),
                          "location",
                          LIST_BITBUCKET_SERVER_CONFIGS_0_PATH_TEMPLATE);
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<DeleteBitbucketServerConfigRequest, Operation>
        deleteBitbucketServerConfigTransportSettings =
            GrpcCallSettings.<DeleteBitbucketServerConfigRequest, Operation>newBuilder()
                .setMethodDescriptor(deleteBitbucketServerConfigMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          request.getName(),
                          "location",
                          DELETE_BITBUCKET_SERVER_CONFIG_0_PATH_TEMPLATE);
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<
            ListBitbucketServerRepositoriesRequest, ListBitbucketServerRepositoriesResponse>
        listBitbucketServerRepositoriesTransportSettings =
            GrpcCallSettings
                .<ListBitbucketServerRepositoriesRequest, ListBitbucketServerRepositoriesResponse>
                    newBuilder()
                .setMethodDescriptor(listBitbucketServerRepositoriesMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          request.getParent(),
                          "location",
                          LIST_BITBUCKET_SERVER_REPOSITORIES_0_PATH_TEMPLATE);
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<RemoveBitbucketServerConnectedRepositoryRequest, Empty>
        removeBitbucketServerConnectedRepositoryTransportSettings =
            GrpcCallSettings.<RemoveBitbucketServerConnectedRepositoryRequest, Empty>newBuilder()
                .setMethodDescriptor(removeBitbucketServerConnectedRepositoryMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          request.getConfig(),
                          "location",
                          REMOVE_BITBUCKET_SERVER_CONNECTED_REPOSITORY_0_PATH_TEMPLATE);
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getConfig())
                .build();
    GrpcCallSettings<BatchCreateBitbucketServerConnectedRepositoriesRequest, Operation>
        batchCreateBitbucketServerConnectedRepositoriesTransportSettings =
            GrpcCallSettings
                .<BatchCreateBitbucketServerConnectedRepositoriesRequest, Operation>newBuilder()
                .setMethodDescriptor(
                    batchCreateBitbucketServerConnectedRepositoriesMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          request.getParent(),
                          "location",
                          BATCH_CREATE_BITBUCKET_SERVER_CONNECTED_REPOSITORIES_0_PATH_TEMPLATE);
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<CreateGitHubEnterpriseConfigRequest, Operation>
        createGitHubEnterpriseConfigTransportSettings =
            GrpcCallSettings.<CreateGitHubEnterpriseConfigRequest, Operation>newBuilder()
                .setMethodDescriptor(createGitHubEnterpriseConfigMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          request.getParent(),
                          "location",
                          CREATE_GIT_HUB_ENTERPRISE_CONFIG_0_PATH_TEMPLATE);
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<UpdateGitHubEnterpriseConfigRequest, Operation>
        updateGitHubEnterpriseConfigTransportSettings =
            GrpcCallSettings.<UpdateGitHubEnterpriseConfigRequest, Operation>newBuilder()
                .setMethodDescriptor(updateGitHubEnterpriseConfigMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      if (request.getGithubEnterpriseConfig() != null) {
                        builder.add(
                            request.getGithubEnterpriseConfig().getName(),
                            "location",
                            UPDATE_GIT_HUB_ENTERPRISE_CONFIG_0_PATH_TEMPLATE);
                      }
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<GetGitHubEnterpriseConfigRequest, GitHubEnterpriseConfig>
        getGitHubEnterpriseConfigTransportSettings =
            GrpcCallSettings.<GetGitHubEnterpriseConfigRequest, GitHubEnterpriseConfig>newBuilder()
                .setMethodDescriptor(getGitHubEnterpriseConfigMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          request.getName(),
                          "location",
                          GET_GIT_HUB_ENTERPRISE_CONFIG_0_PATH_TEMPLATE);
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<ListGithubEnterpriseConfigsRequest, ListGithubEnterpriseConfigsResponse>
        listGitHubEnterpriseConfigsTransportSettings =
            GrpcCallSettings
                .<ListGithubEnterpriseConfigsRequest, ListGithubEnterpriseConfigsResponse>
                    newBuilder()
                .setMethodDescriptor(listGitHubEnterpriseConfigsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          request.getParent(),
                          "location",
                          LIST_GIT_HUB_ENTERPRISE_CONFIGS_0_PATH_TEMPLATE);
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<DeleteGitHubEnterpriseConfigRequest, Operation>
        deleteGitHubEnterpriseConfigTransportSettings =
            GrpcCallSettings.<DeleteGitHubEnterpriseConfigRequest, Operation>newBuilder()
                .setMethodDescriptor(deleteGitHubEnterpriseConfigMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          request.getName(),
                          "location",
                          DELETE_GIT_HUB_ENTERPRISE_CONFIG_0_PATH_TEMPLATE);
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<CreateWorkerPoolRequest, Operation> createWorkerPoolTransportSettings =
        GrpcCallSettings.<CreateWorkerPoolRequest, Operation>newBuilder()
            .setMethodDescriptor(createWorkerPoolMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getParent(), "location", CREATE_WORKER_POOL_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    GrpcCallSettings<GetWorkerPoolRequest, WorkerPool> getWorkerPoolTransportSettings =
        GrpcCallSettings.<GetWorkerPoolRequest, WorkerPool>newBuilder()
            .setMethodDescriptor(getWorkerPoolMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", GET_WORKER_POOL_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<DeleteWorkerPoolRequest, Operation> deleteWorkerPoolTransportSettings =
        GrpcCallSettings.<DeleteWorkerPoolRequest, Operation>newBuilder()
            .setMethodDescriptor(deleteWorkerPoolMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", DELETE_WORKER_POOL_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    GrpcCallSettings<UpdateWorkerPoolRequest, Operation> updateWorkerPoolTransportSettings =
        GrpcCallSettings.<UpdateWorkerPoolRequest, Operation>newBuilder()
            .setMethodDescriptor(updateWorkerPoolMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  if (request.getWorkerPool() != null) {
                    builder.add(
                        request.getWorkerPool().getName(),
                        "location",
                        UPDATE_WORKER_POOL_0_PATH_TEMPLATE);
                  }
                  return builder.build();
                })
            .build();
    GrpcCallSettings<ListWorkerPoolsRequest, ListWorkerPoolsResponse>
        listWorkerPoolsTransportSettings =
            GrpcCallSettings.<ListWorkerPoolsRequest, ListWorkerPoolsResponse>newBuilder()
                .setMethodDescriptor(listWorkerPoolsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          request.getParent(), "location", LIST_WORKER_POOLS_0_PATH_TEMPLATE);
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<GetDefaultServiceAccountRequest, DefaultServiceAccount>
        getDefaultServiceAccountTransportSettings =
            GrpcCallSettings.<GetDefaultServiceAccountRequest, DefaultServiceAccount>newBuilder()
                .setMethodDescriptor(getDefaultServiceAccountMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          request.getName(),
                          "location",
                          GET_DEFAULT_SERVICE_ACCOUNT_0_PATH_TEMPLATE);
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();

    this.createBuildCallable =
        callableFactory.createUnaryCallable(
            createBuildTransportSettings, settings.createBuildSettings(), clientContext);
    this.createBuildOperationCallable =
        callableFactory.createOperationCallable(
            createBuildTransportSettings,
            settings.createBuildOperationSettings(),
            clientContext,
            operationsStub);
    this.getBuildCallable =
        callableFactory.createUnaryCallable(
            getBuildTransportSettings, settings.getBuildSettings(), clientContext);
    this.listBuildsCallable =
        callableFactory.createUnaryCallable(
            listBuildsTransportSettings, settings.listBuildsSettings(), clientContext);
    this.listBuildsPagedCallable =
        callableFactory.createPagedCallable(
            listBuildsTransportSettings, settings.listBuildsSettings(), clientContext);
    this.cancelBuildCallable =
        callableFactory.createUnaryCallable(
            cancelBuildTransportSettings, settings.cancelBuildSettings(), clientContext);
    this.retryBuildCallable =
        callableFactory.createUnaryCallable(
            retryBuildTransportSettings, settings.retryBuildSettings(), clientContext);
    this.retryBuildOperationCallable =
        callableFactory.createOperationCallable(
            retryBuildTransportSettings,
            settings.retryBuildOperationSettings(),
            clientContext,
            operationsStub);
    this.approveBuildCallable =
        callableFactory.createUnaryCallable(
            approveBuildTransportSettings, settings.approveBuildSettings(), clientContext);
    this.approveBuildOperationCallable =
        callableFactory.createOperationCallable(
            approveBuildTransportSettings,
            settings.approveBuildOperationSettings(),
            clientContext,
            operationsStub);
    this.createBuildTriggerCallable =
        callableFactory.createUnaryCallable(
            createBuildTriggerTransportSettings,
            settings.createBuildTriggerSettings(),
            clientContext);
    this.getBuildTriggerCallable =
        callableFactory.createUnaryCallable(
            getBuildTriggerTransportSettings, settings.getBuildTriggerSettings(), clientContext);
    this.listBuildTriggersCallable =
        callableFactory.createUnaryCallable(
            listBuildTriggersTransportSettings,
            settings.listBuildTriggersSettings(),
            clientContext);
    this.listBuildTriggersPagedCallable =
        callableFactory.createPagedCallable(
            listBuildTriggersTransportSettings,
            settings.listBuildTriggersSettings(),
            clientContext);
    this.deleteBuildTriggerCallable =
        callableFactory.createUnaryCallable(
            deleteBuildTriggerTransportSettings,
            settings.deleteBuildTriggerSettings(),
            clientContext);
    this.updateBuildTriggerCallable =
        callableFactory.createUnaryCallable(
            updateBuildTriggerTransportSettings,
            settings.updateBuildTriggerSettings(),
            clientContext);
    this.runBuildTriggerCallable =
        callableFactory.createUnaryCallable(
            runBuildTriggerTransportSettings, settings.runBuildTriggerSettings(), clientContext);
    this.runBuildTriggerOperationCallable =
        callableFactory.createOperationCallable(
            runBuildTriggerTransportSettings,
            settings.runBuildTriggerOperationSettings(),
            clientContext,
            operationsStub);
    this.receiveGitHubDotComWebhookCallable =
        callableFactory.createUnaryCallable(
            receiveGitHubDotComWebhookTransportSettings,
            settings.receiveGitHubDotComWebhookSettings(),
            clientContext);
    this.receiveRegionalWebhookCallable =
        callableFactory.createUnaryCallable(
            receiveRegionalWebhookTransportSettings,
            settings.receiveRegionalWebhookSettings(),
            clientContext);
    this.receiveWebhookCallable =
        callableFactory.createUnaryCallable(
            receiveWebhookTransportSettings, settings.receiveWebhookSettings(), clientContext);
    this.receiveTriggerWebhookCallable =
        callableFactory.createUnaryCallable(
            receiveTriggerWebhookTransportSettings,
            settings.receiveTriggerWebhookSettings(),
            clientContext);
    this.createBitbucketServerConfigCallable =
        callableFactory.createUnaryCallable(
            createBitbucketServerConfigTransportSettings,
            settings.createBitbucketServerConfigSettings(),
            clientContext);
    this.createBitbucketServerConfigOperationCallable =
        callableFactory.createOperationCallable(
            createBitbucketServerConfigTransportSettings,
            settings.createBitbucketServerConfigOperationSettings(),
            clientContext,
            operationsStub);
    this.updateBitbucketServerConfigCallable =
        callableFactory.createUnaryCallable(
            updateBitbucketServerConfigTransportSettings,
            settings.updateBitbucketServerConfigSettings(),
            clientContext);
    this.updateBitbucketServerConfigOperationCallable =
        callableFactory.createOperationCallable(
            updateBitbucketServerConfigTransportSettings,
            settings.updateBitbucketServerConfigOperationSettings(),
            clientContext,
            operationsStub);
    this.getBitbucketServerConfigCallable =
        callableFactory.createUnaryCallable(
            getBitbucketServerConfigTransportSettings,
            settings.getBitbucketServerConfigSettings(),
            clientContext);
    this.listBitbucketServerConfigsCallable =
        callableFactory.createUnaryCallable(
            listBitbucketServerConfigsTransportSettings,
            settings.listBitbucketServerConfigsSettings(),
            clientContext);
    this.listBitbucketServerConfigsPagedCallable =
        callableFactory.createPagedCallable(
            listBitbucketServerConfigsTransportSettings,
            settings.listBitbucketServerConfigsSettings(),
            clientContext);
    this.deleteBitbucketServerConfigCallable =
        callableFactory.createUnaryCallable(
            deleteBitbucketServerConfigTransportSettings,
            settings.deleteBitbucketServerConfigSettings(),
            clientContext);
    this.deleteBitbucketServerConfigOperationCallable =
        callableFactory.createOperationCallable(
            deleteBitbucketServerConfigTransportSettings,
            settings.deleteBitbucketServerConfigOperationSettings(),
            clientContext,
            operationsStub);
    this.listBitbucketServerRepositoriesCallable =
        callableFactory.createUnaryCallable(
            listBitbucketServerRepositoriesTransportSettings,
            settings.listBitbucketServerRepositoriesSettings(),
            clientContext);
    this.listBitbucketServerRepositoriesPagedCallable =
        callableFactory.createPagedCallable(
            listBitbucketServerRepositoriesTransportSettings,
            settings.listBitbucketServerRepositoriesSettings(),
            clientContext);
    this.removeBitbucketServerConnectedRepositoryCallable =
        callableFactory.createUnaryCallable(
            removeBitbucketServerConnectedRepositoryTransportSettings,
            settings.removeBitbucketServerConnectedRepositorySettings(),
            clientContext);
    this.batchCreateBitbucketServerConnectedRepositoriesCallable =
        callableFactory.createUnaryCallable(
            batchCreateBitbucketServerConnectedRepositoriesTransportSettings,
            settings.batchCreateBitbucketServerConnectedRepositoriesSettings(),
            clientContext);
    this.batchCreateBitbucketServerConnectedRepositoriesOperationCallable =
        callableFactory.createOperationCallable(
            batchCreateBitbucketServerConnectedRepositoriesTransportSettings,
            settings.batchCreateBitbucketServerConnectedRepositoriesOperationSettings(),
            clientContext,
            operationsStub);
    this.createGitHubEnterpriseConfigCallable =
        callableFactory.createUnaryCallable(
            createGitHubEnterpriseConfigTransportSettings,
            settings.createGitHubEnterpriseConfigSettings(),
            clientContext);
    this.createGitHubEnterpriseConfigOperationCallable =
        callableFactory.createOperationCallable(
            createGitHubEnterpriseConfigTransportSettings,
            settings.createGitHubEnterpriseConfigOperationSettings(),
            clientContext,
            operationsStub);
    this.updateGitHubEnterpriseConfigCallable =
        callableFactory.createUnaryCallable(
            updateGitHubEnterpriseConfigTransportSettings,
            settings.updateGitHubEnterpriseConfigSettings(),
            clientContext);
    this.updateGitHubEnterpriseConfigOperationCallable =
        callableFactory.createOperationCallable(
            updateGitHubEnterpriseConfigTransportSettings,
            settings.updateGitHubEnterpriseConfigOperationSettings(),
            clientContext,
            operationsStub);
    this.getGitHubEnterpriseConfigCallable =
        callableFactory.createUnaryCallable(
            getGitHubEnterpriseConfigTransportSettings,
            settings.getGitHubEnterpriseConfigSettings(),
            clientContext);
    this.listGitHubEnterpriseConfigsCallable =
        callableFactory.createUnaryCallable(
            listGitHubEnterpriseConfigsTransportSettings,
            settings.listGitHubEnterpriseConfigsSettings(),
            clientContext);
    this.deleteGitHubEnterpriseConfigCallable =
        callableFactory.createUnaryCallable(
            deleteGitHubEnterpriseConfigTransportSettings,
            settings.deleteGitHubEnterpriseConfigSettings(),
            clientContext);
    this.deleteGitHubEnterpriseConfigOperationCallable =
        callableFactory.createOperationCallable(
            deleteGitHubEnterpriseConfigTransportSettings,
            settings.deleteGitHubEnterpriseConfigOperationSettings(),
            clientContext,
            operationsStub);
    this.createWorkerPoolCallable =
        callableFactory.createUnaryCallable(
            createWorkerPoolTransportSettings, settings.createWorkerPoolSettings(), clientContext);
    this.createWorkerPoolOperationCallable =
        callableFactory.createOperationCallable(
            createWorkerPoolTransportSettings,
            settings.createWorkerPoolOperationSettings(),
            clientContext,
            operationsStub);
    this.getWorkerPoolCallable =
        callableFactory.createUnaryCallable(
            getWorkerPoolTransportSettings, settings.getWorkerPoolSettings(), clientContext);
    this.deleteWorkerPoolCallable =
        callableFactory.createUnaryCallable(
            deleteWorkerPoolTransportSettings, settings.deleteWorkerPoolSettings(), clientContext);
    this.deleteWorkerPoolOperationCallable =
        callableFactory.createOperationCallable(
            deleteWorkerPoolTransportSettings,
            settings.deleteWorkerPoolOperationSettings(),
            clientContext,
            operationsStub);
    this.updateWorkerPoolCallable =
        callableFactory.createUnaryCallable(
            updateWorkerPoolTransportSettings, settings.updateWorkerPoolSettings(), clientContext);
    this.updateWorkerPoolOperationCallable =
        callableFactory.createOperationCallable(
            updateWorkerPoolTransportSettings,
            settings.updateWorkerPoolOperationSettings(),
            clientContext,
            operationsStub);
    this.listWorkerPoolsCallable =
        callableFactory.createUnaryCallable(
            listWorkerPoolsTransportSettings, settings.listWorkerPoolsSettings(), clientContext);
    this.listWorkerPoolsPagedCallable =
        callableFactory.createPagedCallable(
            listWorkerPoolsTransportSettings, settings.listWorkerPoolsSettings(), clientContext);
    this.getDefaultServiceAccountCallable =
        callableFactory.createUnaryCallable(
            getDefaultServiceAccountTransportSettings,
            settings.getDefaultServiceAccountSettings(),
            clientContext);

    this.backgroundResources =
        new BackgroundResourceAggregation(clientContext.getBackgroundResources());
  }

  public GrpcOperationsStub getOperationsStub() {
    return operationsStub;
  }

  @Override
  public UnaryCallable<CreateBuildRequest, Operation> createBuildCallable() {
    return createBuildCallable;
  }

  @Override
  public OperationCallable<CreateBuildRequest, Build, BuildOperationMetadata>
      createBuildOperationCallable() {
    return createBuildOperationCallable;
  }

  @Override
  public UnaryCallable<GetBuildRequest, Build> getBuildCallable() {
    return getBuildCallable;
  }

  @Override
  public UnaryCallable<ListBuildsRequest, ListBuildsResponse> listBuildsCallable() {
    return listBuildsCallable;
  }

  @Override
  public UnaryCallable<ListBuildsRequest, ListBuildsPagedResponse> listBuildsPagedCallable() {
    return listBuildsPagedCallable;
  }

  @Override
  public UnaryCallable<CancelBuildRequest, Build> cancelBuildCallable() {
    return cancelBuildCallable;
  }

  @Override
  public UnaryCallable<RetryBuildRequest, Operation> retryBuildCallable() {
    return retryBuildCallable;
  }

  @Override
  public OperationCallable<RetryBuildRequest, Build, BuildOperationMetadata>
      retryBuildOperationCallable() {
    return retryBuildOperationCallable;
  }

  @Override
  public UnaryCallable<ApproveBuildRequest, Operation> approveBuildCallable() {
    return approveBuildCallable;
  }

  @Override
  public OperationCallable<ApproveBuildRequest, Build, BuildOperationMetadata>
      approveBuildOperationCallable() {
    return approveBuildOperationCallable;
  }

  @Override
  public UnaryCallable<CreateBuildTriggerRequest, BuildTrigger> createBuildTriggerCallable() {
    return createBuildTriggerCallable;
  }

  @Override
  public UnaryCallable<GetBuildTriggerRequest, BuildTrigger> getBuildTriggerCallable() {
    return getBuildTriggerCallable;
  }

  @Override
  public UnaryCallable<ListBuildTriggersRequest, ListBuildTriggersResponse>
      listBuildTriggersCallable() {
    return listBuildTriggersCallable;
  }

  @Override
  public UnaryCallable<ListBuildTriggersRequest, ListBuildTriggersPagedResponse>
      listBuildTriggersPagedCallable() {
    return listBuildTriggersPagedCallable;
  }

  @Override
  public UnaryCallable<DeleteBuildTriggerRequest, Empty> deleteBuildTriggerCallable() {
    return deleteBuildTriggerCallable;
  }

  @Override
  public UnaryCallable<UpdateBuildTriggerRequest, BuildTrigger> updateBuildTriggerCallable() {
    return updateBuildTriggerCallable;
  }

  @Override
  public UnaryCallable<RunBuildTriggerRequest, Operation> runBuildTriggerCallable() {
    return runBuildTriggerCallable;
  }

  @Override
  public OperationCallable<RunBuildTriggerRequest, Build, BuildOperationMetadata>
      runBuildTriggerOperationCallable() {
    return runBuildTriggerOperationCallable;
  }

  @Override
  public UnaryCallable<WebhookRequest, Empty> receiveGitHubDotComWebhookCallable() {
    return receiveGitHubDotComWebhookCallable;
  }

  @Override
  public UnaryCallable<RegionalWebhookRequest, Empty> receiveRegionalWebhookCallable() {
    return receiveRegionalWebhookCallable;
  }

  @Override
  public UnaryCallable<WebhookRequest, Empty> receiveWebhookCallable() {
    return receiveWebhookCallable;
  }

  @Override
  public UnaryCallable<ReceiveTriggerWebhookRequest, ReceiveTriggerWebhookResponse>
      receiveTriggerWebhookCallable() {
    return receiveTriggerWebhookCallable;
  }

  @Override
  public UnaryCallable<CreateBitbucketServerConfigRequest, Operation>
      createBitbucketServerConfigCallable() {
    return createBitbucketServerConfigCallable;
  }

  @Override
  public OperationCallable<
          CreateBitbucketServerConfigRequest,
          BitbucketServerConfig,
          CreateBitbucketServerConfigOperationMetadata>
      createBitbucketServerConfigOperationCallable() {
    return createBitbucketServerConfigOperationCallable;
  }

  @Override
  public UnaryCallable<UpdateBitbucketServerConfigRequest, Operation>
      updateBitbucketServerConfigCallable() {
    return updateBitbucketServerConfigCallable;
  }

  @Override
  public OperationCallable<
          UpdateBitbucketServerConfigRequest,
          BitbucketServerConfig,
          UpdateBitbucketServerConfigOperationMetadata>
      updateBitbucketServerConfigOperationCallable() {
    return updateBitbucketServerConfigOperationCallable;
  }

  @Override
  public UnaryCallable<GetBitbucketServerConfigRequest, BitbucketServerConfig>
      getBitbucketServerConfigCallable() {
    return getBitbucketServerConfigCallable;
  }

  @Override
  public UnaryCallable<ListBitbucketServerConfigsRequest, ListBitbucketServerConfigsResponse>
      listBitbucketServerConfigsCallable() {
    return listBitbucketServerConfigsCallable;
  }

  @Override
  public UnaryCallable<ListBitbucketServerConfigsRequest, ListBitbucketServerConfigsPagedResponse>
      listBitbucketServerConfigsPagedCallable() {
    return listBitbucketServerConfigsPagedCallable;
  }

  @Override
  public UnaryCallable<DeleteBitbucketServerConfigRequest, Operation>
      deleteBitbucketServerConfigCallable() {
    return deleteBitbucketServerConfigCallable;
  }

  @Override
  public OperationCallable<
          DeleteBitbucketServerConfigRequest, Empty, DeleteBitbucketServerConfigOperationMetadata>
      deleteBitbucketServerConfigOperationCallable() {
    return deleteBitbucketServerConfigOperationCallable;
  }

  @Override
  public UnaryCallable<
          ListBitbucketServerRepositoriesRequest, ListBitbucketServerRepositoriesResponse>
      listBitbucketServerRepositoriesCallable() {
    return listBitbucketServerRepositoriesCallable;
  }

  @Override
  public UnaryCallable<
          ListBitbucketServerRepositoriesRequest, ListBitbucketServerRepositoriesPagedResponse>
      listBitbucketServerRepositoriesPagedCallable() {
    return listBitbucketServerRepositoriesPagedCallable;
  }

  @Override
  public UnaryCallable<RemoveBitbucketServerConnectedRepositoryRequest, Empty>
      removeBitbucketServerConnectedRepositoryCallable() {
    return removeBitbucketServerConnectedRepositoryCallable;
  }

  @Override
  public UnaryCallable<BatchCreateBitbucketServerConnectedRepositoriesRequest, Operation>
      batchCreateBitbucketServerConnectedRepositoriesCallable() {
    return batchCreateBitbucketServerConnectedRepositoriesCallable;
  }

  @Override
  public OperationCallable<
          BatchCreateBitbucketServerConnectedRepositoriesRequest,
          BatchCreateBitbucketServerConnectedRepositoriesResponse,
          BatchCreateBitbucketServerConnectedRepositoriesResponseMetadata>
      batchCreateBitbucketServerConnectedRepositoriesOperationCallable() {
    return batchCreateBitbucketServerConnectedRepositoriesOperationCallable;
  }

  @Override
  public UnaryCallable<CreateGitHubEnterpriseConfigRequest, Operation>
      createGitHubEnterpriseConfigCallable() {
    return createGitHubEnterpriseConfigCallable;
  }

  @Override
  public OperationCallable<
          CreateGitHubEnterpriseConfigRequest,
          GitHubEnterpriseConfig,
          CreateGitHubEnterpriseConfigOperationMetadata>
      createGitHubEnterpriseConfigOperationCallable() {
    return createGitHubEnterpriseConfigOperationCallable;
  }

  @Override
  public UnaryCallable<UpdateGitHubEnterpriseConfigRequest, Operation>
      updateGitHubEnterpriseConfigCallable() {
    return updateGitHubEnterpriseConfigCallable;
  }

  @Override
  public OperationCallable<
          UpdateGitHubEnterpriseConfigRequest,
          GitHubEnterpriseConfig,
          UpdateGitHubEnterpriseConfigOperationMetadata>
      updateGitHubEnterpriseConfigOperationCallable() {
    return updateGitHubEnterpriseConfigOperationCallable;
  }

  @Override
  public UnaryCallable<GetGitHubEnterpriseConfigRequest, GitHubEnterpriseConfig>
      getGitHubEnterpriseConfigCallable() {
    return getGitHubEnterpriseConfigCallable;
  }

  @Override
  public UnaryCallable<ListGithubEnterpriseConfigsRequest, ListGithubEnterpriseConfigsResponse>
      listGitHubEnterpriseConfigsCallable() {
    return listGitHubEnterpriseConfigsCallable;
  }

  @Override
  public UnaryCallable<DeleteGitHubEnterpriseConfigRequest, Operation>
      deleteGitHubEnterpriseConfigCallable() {
    return deleteGitHubEnterpriseConfigCallable;
  }

  @Override
  public OperationCallable<
          DeleteGitHubEnterpriseConfigRequest, Empty, DeleteGitHubEnterpriseConfigOperationMetadata>
      deleteGitHubEnterpriseConfigOperationCallable() {
    return deleteGitHubEnterpriseConfigOperationCallable;
  }

  @Override
  public UnaryCallable<CreateWorkerPoolRequest, Operation> createWorkerPoolCallable() {
    return createWorkerPoolCallable;
  }

  @Override
  public OperationCallable<CreateWorkerPoolRequest, WorkerPool, CreateWorkerPoolOperationMetadata>
      createWorkerPoolOperationCallable() {
    return createWorkerPoolOperationCallable;
  }

  @Override
  public UnaryCallable<GetWorkerPoolRequest, WorkerPool> getWorkerPoolCallable() {
    return getWorkerPoolCallable;
  }

  @Override
  public UnaryCallable<DeleteWorkerPoolRequest, Operation> deleteWorkerPoolCallable() {
    return deleteWorkerPoolCallable;
  }

  @Override
  public OperationCallable<DeleteWorkerPoolRequest, Empty, DeleteWorkerPoolOperationMetadata>
      deleteWorkerPoolOperationCallable() {
    return deleteWorkerPoolOperationCallable;
  }

  @Override
  public UnaryCallable<UpdateWorkerPoolRequest, Operation> updateWorkerPoolCallable() {
    return updateWorkerPoolCallable;
  }

  @Override
  public OperationCallable<UpdateWorkerPoolRequest, WorkerPool, UpdateWorkerPoolOperationMetadata>
      updateWorkerPoolOperationCallable() {
    return updateWorkerPoolOperationCallable;
  }

  @Override
  public UnaryCallable<ListWorkerPoolsRequest, ListWorkerPoolsResponse> listWorkerPoolsCallable() {
    return listWorkerPoolsCallable;
  }

  @Override
  public UnaryCallable<ListWorkerPoolsRequest, ListWorkerPoolsPagedResponse>
      listWorkerPoolsPagedCallable() {
    return listWorkerPoolsPagedCallable;
  }

  @Override
  public UnaryCallable<GetDefaultServiceAccountRequest, DefaultServiceAccount>
      getDefaultServiceAccountCallable() {
    return getDefaultServiceAccountCallable;
  }

  @Override
  public final void close() {
    try {
      backgroundResources.close();
    } catch (RuntimeException e) {
      throw e;
    } catch (Exception e) {
      throw new IllegalStateException("Failed to close resource", e);
    }
  }

  @Override
  public void shutdown() {
    backgroundResources.shutdown();
  }

  @Override
  public boolean isShutdown() {
    return backgroundResources.isShutdown();
  }

  @Override
  public boolean isTerminated() {
    return backgroundResources.isTerminated();
  }

  @Override
  public void shutdownNow() {
    backgroundResources.shutdownNow();
  }

  @Override
  public boolean awaitTermination(long duration, TimeUnit unit) throws InterruptedException {
    return backgroundResources.awaitTermination(duration, unit);
  }
}
