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

import com.google.api.HttpRule;
import com.google.api.core.InternalApi;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.core.BackgroundResourceAggregation;
import com.google.api.gax.httpjson.ApiMethodDescriptor;
import com.google.api.gax.httpjson.HttpJsonCallSettings;
import com.google.api.gax.httpjson.HttpJsonOperationSnapshot;
import com.google.api.gax.httpjson.HttpJsonStubCallableFactory;
import com.google.api.gax.httpjson.ProtoMessageRequestFormatter;
import com.google.api.gax.httpjson.ProtoMessageResponseParser;
import com.google.api.gax.httpjson.ProtoRestSerializer;
import com.google.api.gax.httpjson.longrunning.stub.HttpJsonOperationsStub;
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
import com.google.common.collect.ImmutableMap;
import com.google.longrunning.Operation;
import com.google.protobuf.Empty;
import com.google.protobuf.TypeRegistry;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * REST stub implementation for the CloudBuild service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class HttpJsonCloudBuildStub extends CloudBuildStub {
  private static final TypeRegistry typeRegistry =
      TypeRegistry.newBuilder()
          .add(DeleteWorkerPoolOperationMetadata.getDescriptor())
          .add(DeleteGitHubEnterpriseConfigOperationMetadata.getDescriptor())
          .add(BatchCreateBitbucketServerConnectedRepositoriesResponse.getDescriptor())
          .add(GitHubEnterpriseConfig.getDescriptor())
          .add(BitbucketServerConfig.getDescriptor())
          .add(CreateWorkerPoolOperationMetadata.getDescriptor())
          .add(DeleteBitbucketServerConfigOperationMetadata.getDescriptor())
          .add(BatchCreateBitbucketServerConnectedRepositoriesResponseMetadata.getDescriptor())
          .add(Empty.getDescriptor())
          .add(UpdateGitHubEnterpriseConfigOperationMetadata.getDescriptor())
          .add(CreateGitHubEnterpriseConfigOperationMetadata.getDescriptor())
          .add(UpdateWorkerPoolOperationMetadata.getDescriptor())
          .add(Build.getDescriptor())
          .add(UpdateBitbucketServerConfigOperationMetadata.getDescriptor())
          .add(WorkerPool.getDescriptor())
          .add(CreateBitbucketServerConfigOperationMetadata.getDescriptor())
          .add(BuildOperationMetadata.getDescriptor())
          .build();

  private static final ApiMethodDescriptor<CreateBuildRequest, Operation>
      createBuildMethodDescriptor =
          ApiMethodDescriptor.<CreateBuildRequest, Operation>newBuilder()
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/CreateBuild")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreateBuildRequest>newBuilder()
                      .setPath(
                          "/v1/projects/{projectId}/builds",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreateBuildRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            serializer.putPathParam(fields, "projectId", request.getProjectId());
                            return fields;
                          })
                      .setAdditionalPaths("/v1/{parent=projects/*/locations/*}/builds")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreateBuildRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("build", request.getBuild(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (CreateBuildRequest request, Operation response) ->
                      HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<GetBuildRequest, Build> getBuildMethodDescriptor =
      ApiMethodDescriptor.<GetBuildRequest, Build>newBuilder()
          .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/GetBuild")
          .setHttpMethod("GET")
          .setType(ApiMethodDescriptor.MethodType.UNARY)
          .setRequestFormatter(
              ProtoMessageRequestFormatter.<GetBuildRequest>newBuilder()
                  .setPath(
                      "/v1/projects/{projectId}/builds/{id}",
                      request -> {
                        Map<String, String> fields = new HashMap<>();
                        ProtoRestSerializer<GetBuildRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putPathParam(fields, "id", request.getId());
                        serializer.putPathParam(fields, "name", request.getName());
                        serializer.putPathParam(fields, "projectId", request.getProjectId());
                        return fields;
                      })
                  .setAdditionalPaths("/v1/{name=projects/*/locations/*/builds/*}")
                  .setQueryParamsExtractor(
                      request -> {
                        Map<String, List<String>> fields = new HashMap<>();
                        ProtoRestSerializer<GetBuildRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                        return fields;
                      })
                  .setRequestBodyExtractor(request -> null)
                  .build())
          .setResponseParser(
              ProtoMessageResponseParser.<Build>newBuilder()
                  .setDefaultInstance(Build.getDefaultInstance())
                  .setDefaultTypeRegistry(typeRegistry)
                  .build())
          .build();

  private static final ApiMethodDescriptor<ListBuildsRequest, ListBuildsResponse>
      listBuildsMethodDescriptor =
          ApiMethodDescriptor.<ListBuildsRequest, ListBuildsResponse>newBuilder()
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/ListBuilds")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListBuildsRequest>newBuilder()
                      .setPath(
                          "/v1/projects/{projectId}/builds",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListBuildsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            serializer.putPathParam(fields, "projectId", request.getProjectId());
                            return fields;
                          })
                      .setAdditionalPaths("/v1/{parent=projects/*/locations/*}/builds")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListBuildsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "filter", request.getFilter());
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListBuildsResponse>newBuilder()
                      .setDefaultInstance(ListBuildsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<CancelBuildRequest, Build> cancelBuildMethodDescriptor =
      ApiMethodDescriptor.<CancelBuildRequest, Build>newBuilder()
          .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/CancelBuild")
          .setHttpMethod("POST")
          .setType(ApiMethodDescriptor.MethodType.UNARY)
          .setRequestFormatter(
              ProtoMessageRequestFormatter.<CancelBuildRequest>newBuilder()
                  .setPath(
                      "/v1/projects/{projectId}/builds/{id}:cancel",
                      request -> {
                        Map<String, String> fields = new HashMap<>();
                        ProtoRestSerializer<CancelBuildRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putPathParam(fields, "id", request.getId());
                        serializer.putPathParam(fields, "name", request.getName());
                        serializer.putPathParam(fields, "projectId", request.getProjectId());
                        return fields;
                      })
                  .setAdditionalPaths("/v1/{name=projects/*/locations/*/builds/*}:cancel")
                  .setQueryParamsExtractor(
                      request -> {
                        Map<String, List<String>> fields = new HashMap<>();
                        ProtoRestSerializer<CancelBuildRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                        return fields;
                      })
                  .setRequestBodyExtractor(
                      request ->
                          ProtoRestSerializer.create()
                              .toBody(
                                  "*",
                                  request.toBuilder()
                                      .clearId()
                                      .clearName()
                                      .clearProjectId()
                                      .build(),
                                  true))
                  .build())
          .setResponseParser(
              ProtoMessageResponseParser.<Build>newBuilder()
                  .setDefaultInstance(Build.getDefaultInstance())
                  .setDefaultTypeRegistry(typeRegistry)
                  .build())
          .build();

  private static final ApiMethodDescriptor<RetryBuildRequest, Operation>
      retryBuildMethodDescriptor =
          ApiMethodDescriptor.<RetryBuildRequest, Operation>newBuilder()
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/RetryBuild")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<RetryBuildRequest>newBuilder()
                      .setPath(
                          "/v1/projects/{projectId}/builds/{id}:retry",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<RetryBuildRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "id", request.getId());
                            serializer.putPathParam(fields, "name", request.getName());
                            serializer.putPathParam(fields, "projectId", request.getProjectId());
                            return fields;
                          })
                      .setAdditionalPaths("/v1/{name=projects/*/locations/*/builds/*}:retry")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<RetryBuildRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody(
                                      "*",
                                      request.toBuilder()
                                          .clearId()
                                          .clearName()
                                          .clearProjectId()
                                          .build(),
                                      true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (RetryBuildRequest request, Operation response) ->
                      HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<ApproveBuildRequest, Operation>
      approveBuildMethodDescriptor =
          ApiMethodDescriptor.<ApproveBuildRequest, Operation>newBuilder()
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/ApproveBuild")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ApproveBuildRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/builds/*}:approve",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ApproveBuildRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setAdditionalPaths("/v1/{name=projects/*/locations/*/builds/*}:approve")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ApproveBuildRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearName().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (ApproveBuildRequest request, Operation response) ->
                      HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<CreateBuildTriggerRequest, BuildTrigger>
      createBuildTriggerMethodDescriptor =
          ApiMethodDescriptor.<CreateBuildTriggerRequest, BuildTrigger>newBuilder()
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/CreateBuildTrigger")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreateBuildTriggerRequest>newBuilder()
                      .setPath(
                          "/v1/projects/{projectId}/triggers",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreateBuildTriggerRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            serializer.putPathParam(fields, "projectId", request.getProjectId());
                            return fields;
                          })
                      .setAdditionalPaths("/v1/{parent=projects/*/locations/*}/triggers")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreateBuildTriggerRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("trigger", request.getTrigger(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<BuildTrigger>newBuilder()
                      .setDefaultInstance(BuildTrigger.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<GetBuildTriggerRequest, BuildTrigger>
      getBuildTriggerMethodDescriptor =
          ApiMethodDescriptor.<GetBuildTriggerRequest, BuildTrigger>newBuilder()
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/GetBuildTrigger")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetBuildTriggerRequest>newBuilder()
                      .setPath(
                          "/v1/projects/{projectId}/triggers/{triggerId}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetBuildTriggerRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            serializer.putPathParam(fields, "projectId", request.getProjectId());
                            serializer.putPathParam(fields, "triggerId", request.getTriggerId());
                            return fields;
                          })
                      .setAdditionalPaths("/v1/{name=projects/*/locations/*/triggers/*}")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetBuildTriggerRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<BuildTrigger>newBuilder()
                      .setDefaultInstance(BuildTrigger.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<ListBuildTriggersRequest, ListBuildTriggersResponse>
      listBuildTriggersMethodDescriptor =
          ApiMethodDescriptor.<ListBuildTriggersRequest, ListBuildTriggersResponse>newBuilder()
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/ListBuildTriggers")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListBuildTriggersRequest>newBuilder()
                      .setPath(
                          "/v1/projects/{projectId}/triggers",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListBuildTriggersRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            serializer.putPathParam(fields, "projectId", request.getProjectId());
                            return fields;
                          })
                      .setAdditionalPaths("/v1/{parent=projects/*/locations/*}/triggers")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListBuildTriggersRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListBuildTriggersResponse>newBuilder()
                      .setDefaultInstance(ListBuildTriggersResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<DeleteBuildTriggerRequest, Empty>
      deleteBuildTriggerMethodDescriptor =
          ApiMethodDescriptor.<DeleteBuildTriggerRequest, Empty>newBuilder()
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/DeleteBuildTrigger")
              .setHttpMethod("DELETE")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<DeleteBuildTriggerRequest>newBuilder()
                      .setPath(
                          "/v1/projects/{projectId}/triggers/{triggerId}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteBuildTriggerRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            serializer.putPathParam(fields, "projectId", request.getProjectId());
                            serializer.putPathParam(fields, "triggerId", request.getTriggerId());
                            return fields;
                          })
                      .setAdditionalPaths("/v1/{name=projects/*/locations/*/triggers/*}")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteBuildTriggerRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Empty>newBuilder()
                      .setDefaultInstance(Empty.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<UpdateBuildTriggerRequest, BuildTrigger>
      updateBuildTriggerMethodDescriptor =
          ApiMethodDescriptor.<UpdateBuildTriggerRequest, BuildTrigger>newBuilder()
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/UpdateBuildTrigger")
              .setHttpMethod("PATCH")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UpdateBuildTriggerRequest>newBuilder()
                      .setPath(
                          "/v1/projects/{projectId}/triggers/{triggerId}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateBuildTriggerRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "projectId", request.getProjectId());
                            serializer.putPathParam(
                                fields,
                                "trigger.resourceName",
                                request.getTrigger().getResourceName());
                            serializer.putPathParam(fields, "triggerId", request.getTriggerId());
                            return fields;
                          })
                      .setAdditionalPaths(
                          "/v1/{trigger.resourceName=projects/*/locations/*/triggers/*}")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateBuildTriggerRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("trigger", request.getTrigger(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<BuildTrigger>newBuilder()
                      .setDefaultInstance(BuildTrigger.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<RunBuildTriggerRequest, Operation>
      runBuildTriggerMethodDescriptor =
          ApiMethodDescriptor.<RunBuildTriggerRequest, Operation>newBuilder()
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/RunBuildTrigger")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<RunBuildTriggerRequest>newBuilder()
                      .setPath(
                          "/v1/projects/{projectId}/triggers/{triggerId}:run",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<RunBuildTriggerRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            serializer.putPathParam(fields, "projectId", request.getProjectId());
                            serializer.putPathParam(fields, "triggerId", request.getTriggerId());
                            return fields;
                          })
                      .setAdditionalPaths("/v1/{name=projects/*/locations/*/triggers/*}:run")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<RunBuildTriggerRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("source", request.getSource(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (RunBuildTriggerRequest request, Operation response) ->
                      HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<WebhookRequest, Empty>
      receiveGitHubDotComWebhookMethodDescriptor =
          ApiMethodDescriptor.<WebhookRequest, Empty>newBuilder()
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/ReceiveGitHubDotComWebhook")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<WebhookRequest>newBuilder()
                      .setPath(
                          "/v1/githubDotComWebhook:receive",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<WebhookRequest> serializer =
                                ProtoRestSerializer.create();
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<WebhookRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "webhookKey", request.getWebhookKey());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create().toBody("body", request.getBody(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Empty>newBuilder()
                      .setDefaultInstance(Empty.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<RegionalWebhookRequest, Empty>
      receiveRegionalWebhookMethodDescriptor =
          ApiMethodDescriptor.<RegionalWebhookRequest, Empty>newBuilder()
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/ReceiveRegionalWebhook")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<RegionalWebhookRequest>newBuilder()
                      .setPath(
                          "/v1/{location=locations/*}/regionalWebhook",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<RegionalWebhookRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "location", request.getLocation());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<RegionalWebhookRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "webhookKey", request.getWebhookKey());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create().toBody("body", request.getBody(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Empty>newBuilder()
                      .setDefaultInstance(Empty.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<WebhookRequest, Empty> receiveWebhookMethodDescriptor =
      ApiMethodDescriptor.<WebhookRequest, Empty>newBuilder()
          .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/ReceiveWebhook")
          .setHttpMethod("POST")
          .setType(ApiMethodDescriptor.MethodType.UNARY)
          .setRequestFormatter(
              ProtoMessageRequestFormatter.<WebhookRequest>newBuilder()
                  .setPath(
                      "/v1/webhook",
                      request -> {
                        Map<String, String> fields = new HashMap<>();
                        ProtoRestSerializer<WebhookRequest> serializer =
                            ProtoRestSerializer.create();
                        return fields;
                      })
                  .setQueryParamsExtractor(
                      request -> {
                        Map<String, List<String>> fields = new HashMap<>();
                        ProtoRestSerializer<WebhookRequest> serializer =
                            ProtoRestSerializer.create();
                        serializer.putQueryParam(fields, "webhookKey", request.getWebhookKey());
                        serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                        return fields;
                      })
                  .setRequestBodyExtractor(
                      request ->
                          ProtoRestSerializer.create().toBody("body", request.getBody(), true))
                  .build())
          .setResponseParser(
              ProtoMessageResponseParser.<Empty>newBuilder()
                  .setDefaultInstance(Empty.getDefaultInstance())
                  .setDefaultTypeRegistry(typeRegistry)
                  .build())
          .build();

  private static final ApiMethodDescriptor<
          ReceiveTriggerWebhookRequest, ReceiveTriggerWebhookResponse>
      receiveTriggerWebhookMethodDescriptor =
          ApiMethodDescriptor
              .<ReceiveTriggerWebhookRequest, ReceiveTriggerWebhookResponse>newBuilder()
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/ReceiveTriggerWebhook")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ReceiveTriggerWebhookRequest>newBuilder()
                      .setPath(
                          "/v1/projects/{projectId}/triggers/{trigger}:webhook",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ReceiveTriggerWebhookRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            serializer.putPathParam(fields, "projectId", request.getProjectId());
                            serializer.putPathParam(fields, "trigger", request.getTrigger());
                            return fields;
                          })
                      .setAdditionalPaths("/v1/{name=projects/*/locations/*/triggers/*}:webhook")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ReceiveTriggerWebhookRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "secret", request.getSecret());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create().toBody("body", request.getBody(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ReceiveTriggerWebhookResponse>newBuilder()
                      .setDefaultInstance(ReceiveTriggerWebhookResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<CreateBitbucketServerConfigRequest, Operation>
      createBitbucketServerConfigMethodDescriptor =
          ApiMethodDescriptor.<CreateBitbucketServerConfigRequest, Operation>newBuilder()
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/CreateBitbucketServerConfig")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreateBitbucketServerConfigRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*/locations/*}/bitbucketServerConfigs",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreateBitbucketServerConfigRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreateBitbucketServerConfigRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(
                                fields,
                                "bitbucketServerConfigId",
                                request.getBitbucketServerConfigId());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody(
                                      "bitbucketServerConfig",
                                      request.getBitbucketServerConfig(),
                                      true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (CreateBitbucketServerConfigRequest request, Operation response) ->
                      HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<UpdateBitbucketServerConfigRequest, Operation>
      updateBitbucketServerConfigMethodDescriptor =
          ApiMethodDescriptor.<UpdateBitbucketServerConfigRequest, Operation>newBuilder()
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/UpdateBitbucketServerConfig")
              .setHttpMethod("PATCH")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UpdateBitbucketServerConfigRequest>newBuilder()
                      .setPath(
                          "/v1/{bitbucketServerConfig.name=projects/*/locations/*/bitbucketServerConfigs/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateBitbucketServerConfigRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(
                                fields,
                                "bitbucketServerConfig.name",
                                request.getBitbucketServerConfig().getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateBitbucketServerConfigRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody(
                                      "bitbucketServerConfig",
                                      request.getBitbucketServerConfig(),
                                      true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (UpdateBitbucketServerConfigRequest request, Operation response) ->
                      HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<GetBitbucketServerConfigRequest, BitbucketServerConfig>
      getBitbucketServerConfigMethodDescriptor =
          ApiMethodDescriptor.<GetBitbucketServerConfigRequest, BitbucketServerConfig>newBuilder()
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/GetBitbucketServerConfig")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetBitbucketServerConfigRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/bitbucketServerConfigs/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetBitbucketServerConfigRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetBitbucketServerConfigRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<BitbucketServerConfig>newBuilder()
                      .setDefaultInstance(BitbucketServerConfig.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          ListBitbucketServerConfigsRequest, ListBitbucketServerConfigsResponse>
      listBitbucketServerConfigsMethodDescriptor =
          ApiMethodDescriptor
              .<ListBitbucketServerConfigsRequest, ListBitbucketServerConfigsResponse>newBuilder()
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/ListBitbucketServerConfigs")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListBitbucketServerConfigsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*/locations/*}/bitbucketServerConfigs",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListBitbucketServerConfigsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListBitbucketServerConfigsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListBitbucketServerConfigsResponse>newBuilder()
                      .setDefaultInstance(ListBitbucketServerConfigsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<DeleteBitbucketServerConfigRequest, Operation>
      deleteBitbucketServerConfigMethodDescriptor =
          ApiMethodDescriptor.<DeleteBitbucketServerConfigRequest, Operation>newBuilder()
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/DeleteBitbucketServerConfig")
              .setHttpMethod("DELETE")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<DeleteBitbucketServerConfigRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/bitbucketServerConfigs/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteBitbucketServerConfigRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteBitbucketServerConfigRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (DeleteBitbucketServerConfigRequest request, Operation response) ->
                      HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<
          ListBitbucketServerRepositoriesRequest, ListBitbucketServerRepositoriesResponse>
      listBitbucketServerRepositoriesMethodDescriptor =
          ApiMethodDescriptor
              .<ListBitbucketServerRepositoriesRequest, ListBitbucketServerRepositoriesResponse>
                  newBuilder()
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/ListBitbucketServerRepositories")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListBitbucketServerRepositoriesRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*/locations/*/bitbucketServerConfigs/*}/repos",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListBitbucketServerRepositoriesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListBitbucketServerRepositoriesRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListBitbucketServerRepositoriesResponse>newBuilder()
                      .setDefaultInstance(
                          ListBitbucketServerRepositoriesResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<RemoveBitbucketServerConnectedRepositoryRequest, Empty>
      removeBitbucketServerConnectedRepositoryMethodDescriptor =
          ApiMethodDescriptor.<RemoveBitbucketServerConnectedRepositoryRequest, Empty>newBuilder()
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/RemoveBitbucketServerConnectedRepository")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<RemoveBitbucketServerConnectedRepositoryRequest>newBuilder()
                      .setPath(
                          "/v1/{config=projects/*/locations/*/bitbucketServerConfigs/*}:removeBitbucketServerConnectedRepository",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<RemoveBitbucketServerConnectedRepositoryRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "config", request.getConfig());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<RemoveBitbucketServerConnectedRepositoryRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearConfig().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Empty>newBuilder()
                      .setDefaultInstance(Empty.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          BatchCreateBitbucketServerConnectedRepositoriesRequest, Operation>
      batchCreateBitbucketServerConnectedRepositoriesMethodDescriptor =
          ApiMethodDescriptor
              .<BatchCreateBitbucketServerConnectedRepositoriesRequest, Operation>newBuilder()
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/BatchCreateBitbucketServerConnectedRepositories")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter
                      .<BatchCreateBitbucketServerConnectedRepositoriesRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*/locations/*/bitbucketServerConfigs/*}/connectedRepositories:batchCreate",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<
                                    BatchCreateBitbucketServerConnectedRepositoriesRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<
                                    BatchCreateBitbucketServerConnectedRepositoriesRequest>
                                serializer = ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("*", request.toBuilder().clearParent().build(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (BatchCreateBitbucketServerConnectedRepositoriesRequest request,
                      Operation response) -> HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<CreateGitHubEnterpriseConfigRequest, Operation>
      createGitHubEnterpriseConfigMethodDescriptor =
          ApiMethodDescriptor.<CreateGitHubEnterpriseConfigRequest, Operation>newBuilder()
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/CreateGitHubEnterpriseConfig")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreateGitHubEnterpriseConfigRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*}/githubEnterpriseConfigs",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreateGitHubEnterpriseConfigRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setAdditionalPaths(
                          "/v1/{parent=projects/*/locations/*}/githubEnterpriseConfigs")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreateGitHubEnterpriseConfigRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(
                                fields, "gheConfigId", request.getGheConfigId());
                            serializer.putQueryParam(fields, "projectId", request.getProjectId());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("config", request.getConfig(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (CreateGitHubEnterpriseConfigRequest request, Operation response) ->
                      HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<UpdateGitHubEnterpriseConfigRequest, Operation>
      updateGitHubEnterpriseConfigMethodDescriptor =
          ApiMethodDescriptor.<UpdateGitHubEnterpriseConfigRequest, Operation>newBuilder()
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/UpdateGitHubEnterpriseConfig")
              .setHttpMethod("PATCH")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UpdateGitHubEnterpriseConfigRequest>newBuilder()
                      .setPath(
                          "/v1/{githubEnterpriseConfig.name=projects/*/githubEnterpriseConfigs/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateGitHubEnterpriseConfigRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(
                                fields,
                                "githubEnterpriseConfig.name",
                                request.getGithubEnterpriseConfig().getName());
                            return fields;
                          })
                      .setAdditionalPaths(
                          "/v1/{githubEnterpriseConfig.name=projects/*/locations/*/githubEnterpriseConfigs/*}")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateGitHubEnterpriseConfigRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody(
                                      "githubEnterpriseConfig",
                                      request.getGithubEnterpriseConfig(),
                                      true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (UpdateGitHubEnterpriseConfigRequest request, Operation response) ->
                      HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<GetGitHubEnterpriseConfigRequest, GitHubEnterpriseConfig>
      getGitHubEnterpriseConfigMethodDescriptor =
          ApiMethodDescriptor.<GetGitHubEnterpriseConfigRequest, GitHubEnterpriseConfig>newBuilder()
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/GetGitHubEnterpriseConfig")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetGitHubEnterpriseConfigRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/githubEnterpriseConfigs/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetGitHubEnterpriseConfigRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setAdditionalPaths(
                          "/v1/{name=projects/*/locations/*/githubEnterpriseConfigs/*}")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetGitHubEnterpriseConfigRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "configId", request.getConfigId());
                            serializer.putQueryParam(fields, "projectId", request.getProjectId());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<GitHubEnterpriseConfig>newBuilder()
                      .setDefaultInstance(GitHubEnterpriseConfig.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<
          ListGithubEnterpriseConfigsRequest, ListGithubEnterpriseConfigsResponse>
      listGitHubEnterpriseConfigsMethodDescriptor =
          ApiMethodDescriptor
              .<ListGithubEnterpriseConfigsRequest, ListGithubEnterpriseConfigsResponse>newBuilder()
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/ListGitHubEnterpriseConfigs")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListGithubEnterpriseConfigsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*}/githubEnterpriseConfigs",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListGithubEnterpriseConfigsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setAdditionalPaths(
                          "/v1/{parent=projects/*/locations/*}/githubEnterpriseConfigs")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListGithubEnterpriseConfigsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "projectId", request.getProjectId());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListGithubEnterpriseConfigsResponse>newBuilder()
                      .setDefaultInstance(ListGithubEnterpriseConfigsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<DeleteGitHubEnterpriseConfigRequest, Operation>
      deleteGitHubEnterpriseConfigMethodDescriptor =
          ApiMethodDescriptor.<DeleteGitHubEnterpriseConfigRequest, Operation>newBuilder()
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/DeleteGitHubEnterpriseConfig")
              .setHttpMethod("DELETE")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<DeleteGitHubEnterpriseConfigRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/githubEnterpriseConfigs/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteGitHubEnterpriseConfigRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setAdditionalPaths(
                          "/v1/{name=projects/*/locations/*/githubEnterpriseConfigs/*}")
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteGitHubEnterpriseConfigRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "configId", request.getConfigId());
                            serializer.putQueryParam(fields, "projectId", request.getProjectId());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (DeleteGitHubEnterpriseConfigRequest request, Operation response) ->
                      HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<CreateWorkerPoolRequest, Operation>
      createWorkerPoolMethodDescriptor =
          ApiMethodDescriptor.<CreateWorkerPoolRequest, Operation>newBuilder()
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/CreateWorkerPool")
              .setHttpMethod("POST")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<CreateWorkerPoolRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*/locations/*}/workerPools",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<CreateWorkerPoolRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<CreateWorkerPoolRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(
                                fields, "validateOnly", request.getValidateOnly());
                            serializer.putQueryParam(
                                fields, "workerPoolId", request.getWorkerPoolId());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("workerPool", request.getWorkerPool(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (CreateWorkerPoolRequest request, Operation response) ->
                      HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<GetWorkerPoolRequest, WorkerPool>
      getWorkerPoolMethodDescriptor =
          ApiMethodDescriptor.<GetWorkerPoolRequest, WorkerPool>newBuilder()
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/GetWorkerPool")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetWorkerPoolRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/workerPools/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetWorkerPoolRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetWorkerPoolRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<WorkerPool>newBuilder()
                      .setDefaultInstance(WorkerPool.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<DeleteWorkerPoolRequest, Operation>
      deleteWorkerPoolMethodDescriptor =
          ApiMethodDescriptor.<DeleteWorkerPoolRequest, Operation>newBuilder()
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/DeleteWorkerPool")
              .setHttpMethod("DELETE")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<DeleteWorkerPoolRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/workerPools/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteWorkerPoolRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<DeleteWorkerPoolRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(
                                fields, "allowMissing", request.getAllowMissing());
                            serializer.putQueryParam(fields, "etag", request.getEtag());
                            serializer.putQueryParam(
                                fields, "validateOnly", request.getValidateOnly());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (DeleteWorkerPoolRequest request, Operation response) ->
                      HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<UpdateWorkerPoolRequest, Operation>
      updateWorkerPoolMethodDescriptor =
          ApiMethodDescriptor.<UpdateWorkerPoolRequest, Operation>newBuilder()
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/UpdateWorkerPool")
              .setHttpMethod("PATCH")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<UpdateWorkerPoolRequest>newBuilder()
                      .setPath(
                          "/v1/{workerPool.name=projects/*/locations/*/workerPools/*}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateWorkerPoolRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(
                                fields, "workerPool.name", request.getWorkerPool().getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<UpdateWorkerPoolRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "updateMask", request.getUpdateMask());
                            serializer.putQueryParam(
                                fields, "validateOnly", request.getValidateOnly());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(
                          request ->
                              ProtoRestSerializer.create()
                                  .toBody("workerPool", request.getWorkerPool(), true))
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<Operation>newBuilder()
                      .setDefaultInstance(Operation.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .setOperationSnapshotFactory(
                  (UpdateWorkerPoolRequest request, Operation response) ->
                      HttpJsonOperationSnapshot.create(response))
              .build();

  private static final ApiMethodDescriptor<ListWorkerPoolsRequest, ListWorkerPoolsResponse>
      listWorkerPoolsMethodDescriptor =
          ApiMethodDescriptor.<ListWorkerPoolsRequest, ListWorkerPoolsResponse>newBuilder()
              .setFullMethodName("google.devtools.cloudbuild.v1.CloudBuild/ListWorkerPools")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<ListWorkerPoolsRequest>newBuilder()
                      .setPath(
                          "/v1/{parent=projects/*/locations/*}/workerPools",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<ListWorkerPoolsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "parent", request.getParent());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<ListWorkerPoolsRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "pageSize", request.getPageSize());
                            serializer.putQueryParam(fields, "pageToken", request.getPageToken());
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<ListWorkerPoolsResponse>newBuilder()
                      .setDefaultInstance(ListWorkerPoolsResponse.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
              .build();

  private static final ApiMethodDescriptor<GetDefaultServiceAccountRequest, DefaultServiceAccount>
      getDefaultServiceAccountMethodDescriptor =
          ApiMethodDescriptor.<GetDefaultServiceAccountRequest, DefaultServiceAccount>newBuilder()
              .setFullMethodName(
                  "google.devtools.cloudbuild.v1.CloudBuild/GetDefaultServiceAccount")
              .setHttpMethod("GET")
              .setType(ApiMethodDescriptor.MethodType.UNARY)
              .setRequestFormatter(
                  ProtoMessageRequestFormatter.<GetDefaultServiceAccountRequest>newBuilder()
                      .setPath(
                          "/v1/{name=projects/*/locations/*/defaultServiceAccount}",
                          request -> {
                            Map<String, String> fields = new HashMap<>();
                            ProtoRestSerializer<GetDefaultServiceAccountRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putPathParam(fields, "name", request.getName());
                            return fields;
                          })
                      .setQueryParamsExtractor(
                          request -> {
                            Map<String, List<String>> fields = new HashMap<>();
                            ProtoRestSerializer<GetDefaultServiceAccountRequest> serializer =
                                ProtoRestSerializer.create();
                            serializer.putQueryParam(fields, "$alt", "json;enum-encoding=int");
                            return fields;
                          })
                      .setRequestBodyExtractor(request -> null)
                      .build())
              .setResponseParser(
                  ProtoMessageResponseParser.<DefaultServiceAccount>newBuilder()
                      .setDefaultInstance(DefaultServiceAccount.getDefaultInstance())
                      .setDefaultTypeRegistry(typeRegistry)
                      .build())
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
  private final HttpJsonOperationsStub httpJsonOperationsStub;
  private final HttpJsonStubCallableFactory callableFactory;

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

  public static final HttpJsonCloudBuildStub create(CloudBuildStubSettings settings)
      throws IOException {
    return new HttpJsonCloudBuildStub(settings, ClientContext.create(settings));
  }

  public static final HttpJsonCloudBuildStub create(ClientContext clientContext)
      throws IOException {
    return new HttpJsonCloudBuildStub(
        CloudBuildStubSettings.newHttpJsonBuilder().build(), clientContext);
  }

  public static final HttpJsonCloudBuildStub create(
      ClientContext clientContext, HttpJsonStubCallableFactory callableFactory) throws IOException {
    return new HttpJsonCloudBuildStub(
        CloudBuildStubSettings.newHttpJsonBuilder().build(), clientContext, callableFactory);
  }

  /**
   * Constructs an instance of HttpJsonCloudBuildStub, using the given settings. This is protected
   * so that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected HttpJsonCloudBuildStub(CloudBuildStubSettings settings, ClientContext clientContext)
      throws IOException {
    this(settings, clientContext, new HttpJsonCloudBuildCallableFactory());
  }

  /**
   * Constructs an instance of HttpJsonCloudBuildStub, using the given settings. This is protected
   * so that it is easy to make a subclass, but otherwise, the static factory methods should be
   * preferred.
   */
  protected HttpJsonCloudBuildStub(
      CloudBuildStubSettings settings,
      ClientContext clientContext,
      HttpJsonStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;
    this.httpJsonOperationsStub =
        HttpJsonOperationsStub.create(
            clientContext,
            callableFactory,
            typeRegistry,
            ImmutableMap.<String, HttpRule>builder()
                .put(
                    "google.longrunning.Operations.CancelOperation",
                    HttpRule.newBuilder()
                        .setPost("/v1/{name=operations/**}:cancel")
                        .addAdditionalBindings(
                            HttpRule.newBuilder()
                                .setPost("/v1/{name=projects/*/locations/*/operations/*}:cancel")
                                .build())
                        .build())
                .put(
                    "google.longrunning.Operations.GetOperation",
                    HttpRule.newBuilder()
                        .setGet("/v1/{name=operations/**}")
                        .addAdditionalBindings(
                            HttpRule.newBuilder()
                                .setGet("/v1/{name=projects/*/locations/*/operations/*}")
                                .build())
                        .build())
                .build());

    HttpJsonCallSettings<CreateBuildRequest, Operation> createBuildTransportSettings =
        HttpJsonCallSettings.<CreateBuildRequest, Operation>newBuilder()
            .setMethodDescriptor(createBuildMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getParent(), "location", CREATE_BUILD_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    HttpJsonCallSettings<GetBuildRequest, Build> getBuildTransportSettings =
        HttpJsonCallSettings.<GetBuildRequest, Build>newBuilder()
            .setMethodDescriptor(getBuildMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", GET_BUILD_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<ListBuildsRequest, ListBuildsResponse> listBuildsTransportSettings =
        HttpJsonCallSettings.<ListBuildsRequest, ListBuildsResponse>newBuilder()
            .setMethodDescriptor(listBuildsMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getParent(), "location", LIST_BUILDS_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    HttpJsonCallSettings<CancelBuildRequest, Build> cancelBuildTransportSettings =
        HttpJsonCallSettings.<CancelBuildRequest, Build>newBuilder()
            .setMethodDescriptor(cancelBuildMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", CANCEL_BUILD_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<RetryBuildRequest, Operation> retryBuildTransportSettings =
        HttpJsonCallSettings.<RetryBuildRequest, Operation>newBuilder()
            .setMethodDescriptor(retryBuildMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", RETRY_BUILD_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<ApproveBuildRequest, Operation> approveBuildTransportSettings =
        HttpJsonCallSettings.<ApproveBuildRequest, Operation>newBuilder()
            .setMethodDescriptor(approveBuildMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", APPROVE_BUILD_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .build();
    HttpJsonCallSettings<CreateBuildTriggerRequest, BuildTrigger>
        createBuildTriggerTransportSettings =
            HttpJsonCallSettings.<CreateBuildTriggerRequest, BuildTrigger>newBuilder()
                .setMethodDescriptor(createBuildTriggerMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          request.getParent(), "location", CREATE_BUILD_TRIGGER_0_PATH_TEMPLATE);
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<GetBuildTriggerRequest, BuildTrigger> getBuildTriggerTransportSettings =
        HttpJsonCallSettings.<GetBuildTriggerRequest, BuildTrigger>newBuilder()
            .setMethodDescriptor(getBuildTriggerMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", GET_BUILD_TRIGGER_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<ListBuildTriggersRequest, ListBuildTriggersResponse>
        listBuildTriggersTransportSettings =
            HttpJsonCallSettings.<ListBuildTriggersRequest, ListBuildTriggersResponse>newBuilder()
                .setMethodDescriptor(listBuildTriggersMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          request.getParent(), "location", LIST_BUILD_TRIGGERS_0_PATH_TEMPLATE);
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<DeleteBuildTriggerRequest, Empty> deleteBuildTriggerTransportSettings =
        HttpJsonCallSettings.<DeleteBuildTriggerRequest, Empty>newBuilder()
            .setMethodDescriptor(deleteBuildTriggerMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", DELETE_BUILD_TRIGGER_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<UpdateBuildTriggerRequest, BuildTrigger>
        updateBuildTriggerTransportSettings =
            HttpJsonCallSettings.<UpdateBuildTriggerRequest, BuildTrigger>newBuilder()
                .setMethodDescriptor(updateBuildTriggerMethodDescriptor)
                .setTypeRegistry(typeRegistry)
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
    HttpJsonCallSettings<RunBuildTriggerRequest, Operation> runBuildTriggerTransportSettings =
        HttpJsonCallSettings.<RunBuildTriggerRequest, Operation>newBuilder()
            .setMethodDescriptor(runBuildTriggerMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", RUN_BUILD_TRIGGER_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<WebhookRequest, Empty> receiveGitHubDotComWebhookTransportSettings =
        HttpJsonCallSettings.<WebhookRequest, Empty>newBuilder()
            .setMethodDescriptor(receiveGitHubDotComWebhookMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .build();
    HttpJsonCallSettings<RegionalWebhookRequest, Empty> receiveRegionalWebhookTransportSettings =
        HttpJsonCallSettings.<RegionalWebhookRequest, Empty>newBuilder()
            .setMethodDescriptor(receiveRegionalWebhookMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("location", String.valueOf(request.getLocation()));
                  return builder.build();
                })
            .build();
    HttpJsonCallSettings<WebhookRequest, Empty> receiveWebhookTransportSettings =
        HttpJsonCallSettings.<WebhookRequest, Empty>newBuilder()
            .setMethodDescriptor(receiveWebhookMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .build();
    HttpJsonCallSettings<ReceiveTriggerWebhookRequest, ReceiveTriggerWebhookResponse>
        receiveTriggerWebhookTransportSettings =
            HttpJsonCallSettings
                .<ReceiveTriggerWebhookRequest, ReceiveTriggerWebhookResponse>newBuilder()
                .setMethodDescriptor(receiveTriggerWebhookMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      builder.add("project_id", String.valueOf(request.getProjectId()));
                      builder.add("trigger", String.valueOf(request.getTrigger()));
                      return builder.build();
                    })
                .build();
    HttpJsonCallSettings<CreateBitbucketServerConfigRequest, Operation>
        createBitbucketServerConfigTransportSettings =
            HttpJsonCallSettings.<CreateBitbucketServerConfigRequest, Operation>newBuilder()
                .setMethodDescriptor(createBitbucketServerConfigMethodDescriptor)
                .setTypeRegistry(typeRegistry)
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
    HttpJsonCallSettings<UpdateBitbucketServerConfigRequest, Operation>
        updateBitbucketServerConfigTransportSettings =
            HttpJsonCallSettings.<UpdateBitbucketServerConfigRequest, Operation>newBuilder()
                .setMethodDescriptor(updateBitbucketServerConfigMethodDescriptor)
                .setTypeRegistry(typeRegistry)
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
    HttpJsonCallSettings<GetBitbucketServerConfigRequest, BitbucketServerConfig>
        getBitbucketServerConfigTransportSettings =
            HttpJsonCallSettings
                .<GetBitbucketServerConfigRequest, BitbucketServerConfig>newBuilder()
                .setMethodDescriptor(getBitbucketServerConfigMethodDescriptor)
                .setTypeRegistry(typeRegistry)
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
    HttpJsonCallSettings<ListBitbucketServerConfigsRequest, ListBitbucketServerConfigsResponse>
        listBitbucketServerConfigsTransportSettings =
            HttpJsonCallSettings
                .<ListBitbucketServerConfigsRequest, ListBitbucketServerConfigsResponse>newBuilder()
                .setMethodDescriptor(listBitbucketServerConfigsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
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
    HttpJsonCallSettings<DeleteBitbucketServerConfigRequest, Operation>
        deleteBitbucketServerConfigTransportSettings =
            HttpJsonCallSettings.<DeleteBitbucketServerConfigRequest, Operation>newBuilder()
                .setMethodDescriptor(deleteBitbucketServerConfigMethodDescriptor)
                .setTypeRegistry(typeRegistry)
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
    HttpJsonCallSettings<
            ListBitbucketServerRepositoriesRequest, ListBitbucketServerRepositoriesResponse>
        listBitbucketServerRepositoriesTransportSettings =
            HttpJsonCallSettings
                .<ListBitbucketServerRepositoriesRequest, ListBitbucketServerRepositoriesResponse>
                    newBuilder()
                .setMethodDescriptor(listBitbucketServerRepositoriesMethodDescriptor)
                .setTypeRegistry(typeRegistry)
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
    HttpJsonCallSettings<RemoveBitbucketServerConnectedRepositoryRequest, Empty>
        removeBitbucketServerConnectedRepositoryTransportSettings =
            HttpJsonCallSettings
                .<RemoveBitbucketServerConnectedRepositoryRequest, Empty>newBuilder()
                .setMethodDescriptor(removeBitbucketServerConnectedRepositoryMethodDescriptor)
                .setTypeRegistry(typeRegistry)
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
    HttpJsonCallSettings<BatchCreateBitbucketServerConnectedRepositoriesRequest, Operation>
        batchCreateBitbucketServerConnectedRepositoriesTransportSettings =
            HttpJsonCallSettings
                .<BatchCreateBitbucketServerConnectedRepositoriesRequest, Operation>newBuilder()
                .setMethodDescriptor(
                    batchCreateBitbucketServerConnectedRepositoriesMethodDescriptor)
                .setTypeRegistry(typeRegistry)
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
    HttpJsonCallSettings<CreateGitHubEnterpriseConfigRequest, Operation>
        createGitHubEnterpriseConfigTransportSettings =
            HttpJsonCallSettings.<CreateGitHubEnterpriseConfigRequest, Operation>newBuilder()
                .setMethodDescriptor(createGitHubEnterpriseConfigMethodDescriptor)
                .setTypeRegistry(typeRegistry)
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
    HttpJsonCallSettings<UpdateGitHubEnterpriseConfigRequest, Operation>
        updateGitHubEnterpriseConfigTransportSettings =
            HttpJsonCallSettings.<UpdateGitHubEnterpriseConfigRequest, Operation>newBuilder()
                .setMethodDescriptor(updateGitHubEnterpriseConfigMethodDescriptor)
                .setTypeRegistry(typeRegistry)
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
    HttpJsonCallSettings<GetGitHubEnterpriseConfigRequest, GitHubEnterpriseConfig>
        getGitHubEnterpriseConfigTransportSettings =
            HttpJsonCallSettings
                .<GetGitHubEnterpriseConfigRequest, GitHubEnterpriseConfig>newBuilder()
                .setMethodDescriptor(getGitHubEnterpriseConfigMethodDescriptor)
                .setTypeRegistry(typeRegistry)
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
    HttpJsonCallSettings<ListGithubEnterpriseConfigsRequest, ListGithubEnterpriseConfigsResponse>
        listGitHubEnterpriseConfigsTransportSettings =
            HttpJsonCallSettings
                .<ListGithubEnterpriseConfigsRequest, ListGithubEnterpriseConfigsResponse>
                    newBuilder()
                .setMethodDescriptor(listGitHubEnterpriseConfigsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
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
    HttpJsonCallSettings<DeleteGitHubEnterpriseConfigRequest, Operation>
        deleteGitHubEnterpriseConfigTransportSettings =
            HttpJsonCallSettings.<DeleteGitHubEnterpriseConfigRequest, Operation>newBuilder()
                .setMethodDescriptor(deleteGitHubEnterpriseConfigMethodDescriptor)
                .setTypeRegistry(typeRegistry)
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
    HttpJsonCallSettings<CreateWorkerPoolRequest, Operation> createWorkerPoolTransportSettings =
        HttpJsonCallSettings.<CreateWorkerPoolRequest, Operation>newBuilder()
            .setMethodDescriptor(createWorkerPoolMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getParent(), "location", CREATE_WORKER_POOL_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getParent())
            .build();
    HttpJsonCallSettings<GetWorkerPoolRequest, WorkerPool> getWorkerPoolTransportSettings =
        HttpJsonCallSettings.<GetWorkerPoolRequest, WorkerPool>newBuilder()
            .setMethodDescriptor(getWorkerPoolMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", GET_WORKER_POOL_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<DeleteWorkerPoolRequest, Operation> deleteWorkerPoolTransportSettings =
        HttpJsonCallSettings.<DeleteWorkerPoolRequest, Operation>newBuilder()
            .setMethodDescriptor(deleteWorkerPoolMethodDescriptor)
            .setTypeRegistry(typeRegistry)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add(request.getName(), "location", DELETE_WORKER_POOL_0_PATH_TEMPLATE);
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getName())
            .build();
    HttpJsonCallSettings<UpdateWorkerPoolRequest, Operation> updateWorkerPoolTransportSettings =
        HttpJsonCallSettings.<UpdateWorkerPoolRequest, Operation>newBuilder()
            .setMethodDescriptor(updateWorkerPoolMethodDescriptor)
            .setTypeRegistry(typeRegistry)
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
    HttpJsonCallSettings<ListWorkerPoolsRequest, ListWorkerPoolsResponse>
        listWorkerPoolsTransportSettings =
            HttpJsonCallSettings.<ListWorkerPoolsRequest, ListWorkerPoolsResponse>newBuilder()
                .setMethodDescriptor(listWorkerPoolsMethodDescriptor)
                .setTypeRegistry(typeRegistry)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          request.getParent(), "location", LIST_WORKER_POOLS_0_PATH_TEMPLATE);
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    HttpJsonCallSettings<GetDefaultServiceAccountRequest, DefaultServiceAccount>
        getDefaultServiceAccountTransportSettings =
            HttpJsonCallSettings
                .<GetDefaultServiceAccountRequest, DefaultServiceAccount>newBuilder()
                .setMethodDescriptor(getDefaultServiceAccountMethodDescriptor)
                .setTypeRegistry(typeRegistry)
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
            httpJsonOperationsStub);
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
            httpJsonOperationsStub);
    this.approveBuildCallable =
        callableFactory.createUnaryCallable(
            approveBuildTransportSettings, settings.approveBuildSettings(), clientContext);
    this.approveBuildOperationCallable =
        callableFactory.createOperationCallable(
            approveBuildTransportSettings,
            settings.approveBuildOperationSettings(),
            clientContext,
            httpJsonOperationsStub);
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
            httpJsonOperationsStub);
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
            httpJsonOperationsStub);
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
            httpJsonOperationsStub);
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
            httpJsonOperationsStub);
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
            httpJsonOperationsStub);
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
            httpJsonOperationsStub);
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
            httpJsonOperationsStub);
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
            httpJsonOperationsStub);
    this.createWorkerPoolCallable =
        callableFactory.createUnaryCallable(
            createWorkerPoolTransportSettings, settings.createWorkerPoolSettings(), clientContext);
    this.createWorkerPoolOperationCallable =
        callableFactory.createOperationCallable(
            createWorkerPoolTransportSettings,
            settings.createWorkerPoolOperationSettings(),
            clientContext,
            httpJsonOperationsStub);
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
            httpJsonOperationsStub);
    this.updateWorkerPoolCallable =
        callableFactory.createUnaryCallable(
            updateWorkerPoolTransportSettings, settings.updateWorkerPoolSettings(), clientContext);
    this.updateWorkerPoolOperationCallable =
        callableFactory.createOperationCallable(
            updateWorkerPoolTransportSettings,
            settings.updateWorkerPoolOperationSettings(),
            clientContext,
            httpJsonOperationsStub);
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

  @InternalApi
  public static List<ApiMethodDescriptor> getMethodDescriptors() {
    List<ApiMethodDescriptor> methodDescriptors = new ArrayList<>();
    methodDescriptors.add(createBuildMethodDescriptor);
    methodDescriptors.add(getBuildMethodDescriptor);
    methodDescriptors.add(listBuildsMethodDescriptor);
    methodDescriptors.add(cancelBuildMethodDescriptor);
    methodDescriptors.add(retryBuildMethodDescriptor);
    methodDescriptors.add(approveBuildMethodDescriptor);
    methodDescriptors.add(createBuildTriggerMethodDescriptor);
    methodDescriptors.add(getBuildTriggerMethodDescriptor);
    methodDescriptors.add(listBuildTriggersMethodDescriptor);
    methodDescriptors.add(deleteBuildTriggerMethodDescriptor);
    methodDescriptors.add(updateBuildTriggerMethodDescriptor);
    methodDescriptors.add(runBuildTriggerMethodDescriptor);
    methodDescriptors.add(receiveGitHubDotComWebhookMethodDescriptor);
    methodDescriptors.add(receiveRegionalWebhookMethodDescriptor);
    methodDescriptors.add(receiveWebhookMethodDescriptor);
    methodDescriptors.add(receiveTriggerWebhookMethodDescriptor);
    methodDescriptors.add(createBitbucketServerConfigMethodDescriptor);
    methodDescriptors.add(updateBitbucketServerConfigMethodDescriptor);
    methodDescriptors.add(getBitbucketServerConfigMethodDescriptor);
    methodDescriptors.add(listBitbucketServerConfigsMethodDescriptor);
    methodDescriptors.add(deleteBitbucketServerConfigMethodDescriptor);
    methodDescriptors.add(listBitbucketServerRepositoriesMethodDescriptor);
    methodDescriptors.add(removeBitbucketServerConnectedRepositoryMethodDescriptor);
    methodDescriptors.add(batchCreateBitbucketServerConnectedRepositoriesMethodDescriptor);
    methodDescriptors.add(createGitHubEnterpriseConfigMethodDescriptor);
    methodDescriptors.add(updateGitHubEnterpriseConfigMethodDescriptor);
    methodDescriptors.add(getGitHubEnterpriseConfigMethodDescriptor);
    methodDescriptors.add(listGitHubEnterpriseConfigsMethodDescriptor);
    methodDescriptors.add(deleteGitHubEnterpriseConfigMethodDescriptor);
    methodDescriptors.add(createWorkerPoolMethodDescriptor);
    methodDescriptors.add(getWorkerPoolMethodDescriptor);
    methodDescriptors.add(deleteWorkerPoolMethodDescriptor);
    methodDescriptors.add(updateWorkerPoolMethodDescriptor);
    methodDescriptors.add(listWorkerPoolsMethodDescriptor);
    methodDescriptors.add(getDefaultServiceAccountMethodDescriptor);
    return methodDescriptors;
  }

  public HttpJsonOperationsStub getHttpJsonOperationsStub() {
    return httpJsonOperationsStub;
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
