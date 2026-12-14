/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.google.cloudbuild.v1;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 *
 *
 * <pre>
 * Creates and manages builds on Google Cloud Platform.
 * The main concept used by this API is a `Build`, which describes the location
 * of the source to build, how to build the source, and where to store the
 * built artifacts, if any.
 * A user can list previously-requested builds or get builds by their ID to
 * determine the status of the build.
 * </pre>
 */
@io.grpc.stub.annotations.GrpcGenerated
public final class CloudBuildGrpc {

  private CloudBuildGrpc() {}

  public static final java.lang.String SERVICE_NAME = "google.devtools.cloudbuild.v1.CloudBuild";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.CreateBuildRequest, com.google.longrunning.Operation>
      getCreateBuildMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreateBuild",
      requestType = com.google.cloudbuild.v1.CreateBuildRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.CreateBuildRequest, com.google.longrunning.Operation>
      getCreateBuildMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.CreateBuildRequest, com.google.longrunning.Operation>
        getCreateBuildMethod;
    if ((getCreateBuildMethod = CloudBuildGrpc.getCreateBuildMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getCreateBuildMethod = CloudBuildGrpc.getCreateBuildMethod) == null) {
          CloudBuildGrpc.getCreateBuildMethod =
              getCreateBuildMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.CreateBuildRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CreateBuild"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.CreateBuildRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(new CloudBuildMethodDescriptorSupplier("CreateBuild"))
                      .build();
        }
      }
    }
    return getCreateBuildMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.GetBuildRequest, com.google.cloudbuild.v1.Build>
      getGetBuildMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetBuild",
      requestType = com.google.cloudbuild.v1.GetBuildRequest.class,
      responseType = com.google.cloudbuild.v1.Build.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.GetBuildRequest, com.google.cloudbuild.v1.Build>
      getGetBuildMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.GetBuildRequest, com.google.cloudbuild.v1.Build>
        getGetBuildMethod;
    if ((getGetBuildMethod = CloudBuildGrpc.getGetBuildMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getGetBuildMethod = CloudBuildGrpc.getGetBuildMethod) == null) {
          CloudBuildGrpc.getGetBuildMethod =
              getGetBuildMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.GetBuildRequest, com.google.cloudbuild.v1.Build>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetBuild"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.GetBuildRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.Build.getDefaultInstance()))
                      .setSchemaDescriptor(new CloudBuildMethodDescriptorSupplier("GetBuild"))
                      .build();
        }
      }
    }
    return getGetBuildMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.ListBuildsRequest, com.google.cloudbuild.v1.ListBuildsResponse>
      getListBuildsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListBuilds",
      requestType = com.google.cloudbuild.v1.ListBuildsRequest.class,
      responseType = com.google.cloudbuild.v1.ListBuildsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.ListBuildsRequest, com.google.cloudbuild.v1.ListBuildsResponse>
      getListBuildsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.ListBuildsRequest, com.google.cloudbuild.v1.ListBuildsResponse>
        getListBuildsMethod;
    if ((getListBuildsMethod = CloudBuildGrpc.getListBuildsMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getListBuildsMethod = CloudBuildGrpc.getListBuildsMethod) == null) {
          CloudBuildGrpc.getListBuildsMethod =
              getListBuildsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.ListBuildsRequest,
                          com.google.cloudbuild.v1.ListBuildsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListBuilds"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.ListBuildsRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.ListBuildsResponse.getDefaultInstance()))
                      .setSchemaDescriptor(new CloudBuildMethodDescriptorSupplier("ListBuilds"))
                      .build();
        }
      }
    }
    return getListBuildsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.CancelBuildRequest, com.google.cloudbuild.v1.Build>
      getCancelBuildMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CancelBuild",
      requestType = com.google.cloudbuild.v1.CancelBuildRequest.class,
      responseType = com.google.cloudbuild.v1.Build.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.CancelBuildRequest, com.google.cloudbuild.v1.Build>
      getCancelBuildMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.CancelBuildRequest, com.google.cloudbuild.v1.Build>
        getCancelBuildMethod;
    if ((getCancelBuildMethod = CloudBuildGrpc.getCancelBuildMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getCancelBuildMethod = CloudBuildGrpc.getCancelBuildMethod) == null) {
          CloudBuildGrpc.getCancelBuildMethod =
              getCancelBuildMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.CancelBuildRequest, com.google.cloudbuild.v1.Build>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CancelBuild"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.CancelBuildRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.Build.getDefaultInstance()))
                      .setSchemaDescriptor(new CloudBuildMethodDescriptorSupplier("CancelBuild"))
                      .build();
        }
      }
    }
    return getCancelBuildMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.RetryBuildRequest, com.google.longrunning.Operation>
      getRetryBuildMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "RetryBuild",
      requestType = com.google.cloudbuild.v1.RetryBuildRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.RetryBuildRequest, com.google.longrunning.Operation>
      getRetryBuildMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.RetryBuildRequest, com.google.longrunning.Operation>
        getRetryBuildMethod;
    if ((getRetryBuildMethod = CloudBuildGrpc.getRetryBuildMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getRetryBuildMethod = CloudBuildGrpc.getRetryBuildMethod) == null) {
          CloudBuildGrpc.getRetryBuildMethod =
              getRetryBuildMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.RetryBuildRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "RetryBuild"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.RetryBuildRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(new CloudBuildMethodDescriptorSupplier("RetryBuild"))
                      .build();
        }
      }
    }
    return getRetryBuildMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.ApproveBuildRequest, com.google.longrunning.Operation>
      getApproveBuildMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ApproveBuild",
      requestType = com.google.cloudbuild.v1.ApproveBuildRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.ApproveBuildRequest, com.google.longrunning.Operation>
      getApproveBuildMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.ApproveBuildRequest, com.google.longrunning.Operation>
        getApproveBuildMethod;
    if ((getApproveBuildMethod = CloudBuildGrpc.getApproveBuildMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getApproveBuildMethod = CloudBuildGrpc.getApproveBuildMethod) == null) {
          CloudBuildGrpc.getApproveBuildMethod =
              getApproveBuildMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.ApproveBuildRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ApproveBuild"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.ApproveBuildRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(new CloudBuildMethodDescriptorSupplier("ApproveBuild"))
                      .build();
        }
      }
    }
    return getApproveBuildMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.CreateBuildTriggerRequest, com.google.cloudbuild.v1.BuildTrigger>
      getCreateBuildTriggerMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreateBuildTrigger",
      requestType = com.google.cloudbuild.v1.CreateBuildTriggerRequest.class,
      responseType = com.google.cloudbuild.v1.BuildTrigger.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.CreateBuildTriggerRequest, com.google.cloudbuild.v1.BuildTrigger>
      getCreateBuildTriggerMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.CreateBuildTriggerRequest,
            com.google.cloudbuild.v1.BuildTrigger>
        getCreateBuildTriggerMethod;
    if ((getCreateBuildTriggerMethod = CloudBuildGrpc.getCreateBuildTriggerMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getCreateBuildTriggerMethod = CloudBuildGrpc.getCreateBuildTriggerMethod) == null) {
          CloudBuildGrpc.getCreateBuildTriggerMethod =
              getCreateBuildTriggerMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.CreateBuildTriggerRequest,
                          com.google.cloudbuild.v1.BuildTrigger>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CreateBuildTrigger"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.CreateBuildTriggerRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.BuildTrigger.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("CreateBuildTrigger"))
                      .build();
        }
      }
    }
    return getCreateBuildTriggerMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.GetBuildTriggerRequest, com.google.cloudbuild.v1.BuildTrigger>
      getGetBuildTriggerMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetBuildTrigger",
      requestType = com.google.cloudbuild.v1.GetBuildTriggerRequest.class,
      responseType = com.google.cloudbuild.v1.BuildTrigger.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.GetBuildTriggerRequest, com.google.cloudbuild.v1.BuildTrigger>
      getGetBuildTriggerMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.GetBuildTriggerRequest, com.google.cloudbuild.v1.BuildTrigger>
        getGetBuildTriggerMethod;
    if ((getGetBuildTriggerMethod = CloudBuildGrpc.getGetBuildTriggerMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getGetBuildTriggerMethod = CloudBuildGrpc.getGetBuildTriggerMethod) == null) {
          CloudBuildGrpc.getGetBuildTriggerMethod =
              getGetBuildTriggerMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.GetBuildTriggerRequest,
                          com.google.cloudbuild.v1.BuildTrigger>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetBuildTrigger"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.GetBuildTriggerRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.BuildTrigger.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("GetBuildTrigger"))
                      .build();
        }
      }
    }
    return getGetBuildTriggerMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.ListBuildTriggersRequest,
          com.google.cloudbuild.v1.ListBuildTriggersResponse>
      getListBuildTriggersMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListBuildTriggers",
      requestType = com.google.cloudbuild.v1.ListBuildTriggersRequest.class,
      responseType = com.google.cloudbuild.v1.ListBuildTriggersResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.ListBuildTriggersRequest,
          com.google.cloudbuild.v1.ListBuildTriggersResponse>
      getListBuildTriggersMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.ListBuildTriggersRequest,
            com.google.cloudbuild.v1.ListBuildTriggersResponse>
        getListBuildTriggersMethod;
    if ((getListBuildTriggersMethod = CloudBuildGrpc.getListBuildTriggersMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getListBuildTriggersMethod = CloudBuildGrpc.getListBuildTriggersMethod) == null) {
          CloudBuildGrpc.getListBuildTriggersMethod =
              getListBuildTriggersMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.ListBuildTriggersRequest,
                          com.google.cloudbuild.v1.ListBuildTriggersResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListBuildTriggers"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.ListBuildTriggersRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.ListBuildTriggersResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("ListBuildTriggers"))
                      .build();
        }
      }
    }
    return getListBuildTriggersMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.DeleteBuildTriggerRequest, com.google.protobuf.Empty>
      getDeleteBuildTriggerMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DeleteBuildTrigger",
      requestType = com.google.cloudbuild.v1.DeleteBuildTriggerRequest.class,
      responseType = com.google.protobuf.Empty.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.DeleteBuildTriggerRequest, com.google.protobuf.Empty>
      getDeleteBuildTriggerMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.DeleteBuildTriggerRequest, com.google.protobuf.Empty>
        getDeleteBuildTriggerMethod;
    if ((getDeleteBuildTriggerMethod = CloudBuildGrpc.getDeleteBuildTriggerMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getDeleteBuildTriggerMethod = CloudBuildGrpc.getDeleteBuildTriggerMethod) == null) {
          CloudBuildGrpc.getDeleteBuildTriggerMethod =
              getDeleteBuildTriggerMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.DeleteBuildTriggerRequest,
                          com.google.protobuf.Empty>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "DeleteBuildTrigger"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.DeleteBuildTriggerRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.protobuf.Empty.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("DeleteBuildTrigger"))
                      .build();
        }
      }
    }
    return getDeleteBuildTriggerMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.UpdateBuildTriggerRequest, com.google.cloudbuild.v1.BuildTrigger>
      getUpdateBuildTriggerMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateBuildTrigger",
      requestType = com.google.cloudbuild.v1.UpdateBuildTriggerRequest.class,
      responseType = com.google.cloudbuild.v1.BuildTrigger.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.UpdateBuildTriggerRequest, com.google.cloudbuild.v1.BuildTrigger>
      getUpdateBuildTriggerMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.UpdateBuildTriggerRequest,
            com.google.cloudbuild.v1.BuildTrigger>
        getUpdateBuildTriggerMethod;
    if ((getUpdateBuildTriggerMethod = CloudBuildGrpc.getUpdateBuildTriggerMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getUpdateBuildTriggerMethod = CloudBuildGrpc.getUpdateBuildTriggerMethod) == null) {
          CloudBuildGrpc.getUpdateBuildTriggerMethod =
              getUpdateBuildTriggerMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.UpdateBuildTriggerRequest,
                          com.google.cloudbuild.v1.BuildTrigger>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "UpdateBuildTrigger"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.UpdateBuildTriggerRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.BuildTrigger.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("UpdateBuildTrigger"))
                      .build();
        }
      }
    }
    return getUpdateBuildTriggerMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.RunBuildTriggerRequest, com.google.longrunning.Operation>
      getRunBuildTriggerMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "RunBuildTrigger",
      requestType = com.google.cloudbuild.v1.RunBuildTriggerRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.RunBuildTriggerRequest, com.google.longrunning.Operation>
      getRunBuildTriggerMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.RunBuildTriggerRequest, com.google.longrunning.Operation>
        getRunBuildTriggerMethod;
    if ((getRunBuildTriggerMethod = CloudBuildGrpc.getRunBuildTriggerMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getRunBuildTriggerMethod = CloudBuildGrpc.getRunBuildTriggerMethod) == null) {
          CloudBuildGrpc.getRunBuildTriggerMethod =
              getRunBuildTriggerMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.RunBuildTriggerRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "RunBuildTrigger"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.RunBuildTriggerRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("RunBuildTrigger"))
                      .build();
        }
      }
    }
    return getRunBuildTriggerMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.WebhookRequest, com.google.protobuf.Empty>
      getReceiveGitHubDotComWebhookMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ReceiveGitHubDotComWebhook",
      requestType = com.google.cloudbuild.v1.WebhookRequest.class,
      responseType = com.google.protobuf.Empty.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.WebhookRequest, com.google.protobuf.Empty>
      getReceiveGitHubDotComWebhookMethod() {
    io.grpc.MethodDescriptor<com.google.cloudbuild.v1.WebhookRequest, com.google.protobuf.Empty>
        getReceiveGitHubDotComWebhookMethod;
    if ((getReceiveGitHubDotComWebhookMethod = CloudBuildGrpc.getReceiveGitHubDotComWebhookMethod)
        == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getReceiveGitHubDotComWebhookMethod =
                CloudBuildGrpc.getReceiveGitHubDotComWebhookMethod)
            == null) {
          CloudBuildGrpc.getReceiveGitHubDotComWebhookMethod =
              getReceiveGitHubDotComWebhookMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.WebhookRequest, com.google.protobuf.Empty>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "ReceiveGitHubDotComWebhook"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.WebhookRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.protobuf.Empty.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("ReceiveGitHubDotComWebhook"))
                      .build();
        }
      }
    }
    return getReceiveGitHubDotComWebhookMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.RegionalWebhookRequest, com.google.protobuf.Empty>
      getReceiveRegionalWebhookMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ReceiveRegionalWebhook",
      requestType = com.google.cloudbuild.v1.RegionalWebhookRequest.class,
      responseType = com.google.protobuf.Empty.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.RegionalWebhookRequest, com.google.protobuf.Empty>
      getReceiveRegionalWebhookMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.RegionalWebhookRequest, com.google.protobuf.Empty>
        getReceiveRegionalWebhookMethod;
    if ((getReceiveRegionalWebhookMethod = CloudBuildGrpc.getReceiveRegionalWebhookMethod)
        == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getReceiveRegionalWebhookMethod = CloudBuildGrpc.getReceiveRegionalWebhookMethod)
            == null) {
          CloudBuildGrpc.getReceiveRegionalWebhookMethod =
              getReceiveRegionalWebhookMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.RegionalWebhookRequest, com.google.protobuf.Empty>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "ReceiveRegionalWebhook"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.RegionalWebhookRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.protobuf.Empty.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("ReceiveRegionalWebhook"))
                      .build();
        }
      }
    }
    return getReceiveRegionalWebhookMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.WebhookRequest, com.google.protobuf.Empty>
      getReceiveWebhookMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ReceiveWebhook",
      requestType = com.google.cloudbuild.v1.WebhookRequest.class,
      responseType = com.google.protobuf.Empty.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.WebhookRequest, com.google.protobuf.Empty>
      getReceiveWebhookMethod() {
    io.grpc.MethodDescriptor<com.google.cloudbuild.v1.WebhookRequest, com.google.protobuf.Empty>
        getReceiveWebhookMethod;
    if ((getReceiveWebhookMethod = CloudBuildGrpc.getReceiveWebhookMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getReceiveWebhookMethod = CloudBuildGrpc.getReceiveWebhookMethod) == null) {
          CloudBuildGrpc.getReceiveWebhookMethod =
              getReceiveWebhookMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.WebhookRequest, com.google.protobuf.Empty>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ReceiveWebhook"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.WebhookRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.protobuf.Empty.getDefaultInstance()))
                      .setSchemaDescriptor(new CloudBuildMethodDescriptorSupplier("ReceiveWebhook"))
                      .build();
        }
      }
    }
    return getReceiveWebhookMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.ReceiveTriggerWebhookRequest,
          com.google.cloudbuild.v1.ReceiveTriggerWebhookResponse>
      getReceiveTriggerWebhookMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ReceiveTriggerWebhook",
      requestType = com.google.cloudbuild.v1.ReceiveTriggerWebhookRequest.class,
      responseType = com.google.cloudbuild.v1.ReceiveTriggerWebhookResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.ReceiveTriggerWebhookRequest,
          com.google.cloudbuild.v1.ReceiveTriggerWebhookResponse>
      getReceiveTriggerWebhookMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.ReceiveTriggerWebhookRequest,
            com.google.cloudbuild.v1.ReceiveTriggerWebhookResponse>
        getReceiveTriggerWebhookMethod;
    if ((getReceiveTriggerWebhookMethod = CloudBuildGrpc.getReceiveTriggerWebhookMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getReceiveTriggerWebhookMethod = CloudBuildGrpc.getReceiveTriggerWebhookMethod)
            == null) {
          CloudBuildGrpc.getReceiveTriggerWebhookMethod =
              getReceiveTriggerWebhookMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.ReceiveTriggerWebhookRequest,
                          com.google.cloudbuild.v1.ReceiveTriggerWebhookResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "ReceiveTriggerWebhook"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.ReceiveTriggerWebhookRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.ReceiveTriggerWebhookResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("ReceiveTriggerWebhook"))
                      .build();
        }
      }
    }
    return getReceiveTriggerWebhookMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.CreateBitbucketServerConfigRequest,
          com.google.longrunning.Operation>
      getCreateBitbucketServerConfigMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreateBitbucketServerConfig",
      requestType = com.google.cloudbuild.v1.CreateBitbucketServerConfigRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.CreateBitbucketServerConfigRequest,
          com.google.longrunning.Operation>
      getCreateBitbucketServerConfigMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.CreateBitbucketServerConfigRequest,
            com.google.longrunning.Operation>
        getCreateBitbucketServerConfigMethod;
    if ((getCreateBitbucketServerConfigMethod = CloudBuildGrpc.getCreateBitbucketServerConfigMethod)
        == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getCreateBitbucketServerConfigMethod =
                CloudBuildGrpc.getCreateBitbucketServerConfigMethod)
            == null) {
          CloudBuildGrpc.getCreateBitbucketServerConfigMethod =
              getCreateBitbucketServerConfigMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.CreateBitbucketServerConfigRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "CreateBitbucketServerConfig"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.CreateBitbucketServerConfigRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("CreateBitbucketServerConfig"))
                      .build();
        }
      }
    }
    return getCreateBitbucketServerConfigMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.UpdateBitbucketServerConfigRequest,
          com.google.longrunning.Operation>
      getUpdateBitbucketServerConfigMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateBitbucketServerConfig",
      requestType = com.google.cloudbuild.v1.UpdateBitbucketServerConfigRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.UpdateBitbucketServerConfigRequest,
          com.google.longrunning.Operation>
      getUpdateBitbucketServerConfigMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.UpdateBitbucketServerConfigRequest,
            com.google.longrunning.Operation>
        getUpdateBitbucketServerConfigMethod;
    if ((getUpdateBitbucketServerConfigMethod = CloudBuildGrpc.getUpdateBitbucketServerConfigMethod)
        == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getUpdateBitbucketServerConfigMethod =
                CloudBuildGrpc.getUpdateBitbucketServerConfigMethod)
            == null) {
          CloudBuildGrpc.getUpdateBitbucketServerConfigMethod =
              getUpdateBitbucketServerConfigMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.UpdateBitbucketServerConfigRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "UpdateBitbucketServerConfig"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.UpdateBitbucketServerConfigRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("UpdateBitbucketServerConfig"))
                      .build();
        }
      }
    }
    return getUpdateBitbucketServerConfigMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.GetBitbucketServerConfigRequest,
          com.google.cloudbuild.v1.BitbucketServerConfig>
      getGetBitbucketServerConfigMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetBitbucketServerConfig",
      requestType = com.google.cloudbuild.v1.GetBitbucketServerConfigRequest.class,
      responseType = com.google.cloudbuild.v1.BitbucketServerConfig.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.GetBitbucketServerConfigRequest,
          com.google.cloudbuild.v1.BitbucketServerConfig>
      getGetBitbucketServerConfigMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.GetBitbucketServerConfigRequest,
            com.google.cloudbuild.v1.BitbucketServerConfig>
        getGetBitbucketServerConfigMethod;
    if ((getGetBitbucketServerConfigMethod = CloudBuildGrpc.getGetBitbucketServerConfigMethod)
        == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getGetBitbucketServerConfigMethod = CloudBuildGrpc.getGetBitbucketServerConfigMethod)
            == null) {
          CloudBuildGrpc.getGetBitbucketServerConfigMethod =
              getGetBitbucketServerConfigMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.GetBitbucketServerConfigRequest,
                          com.google.cloudbuild.v1.BitbucketServerConfig>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "GetBitbucketServerConfig"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.GetBitbucketServerConfigRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.BitbucketServerConfig.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("GetBitbucketServerConfig"))
                      .build();
        }
      }
    }
    return getGetBitbucketServerConfigMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.ListBitbucketServerConfigsRequest,
          com.google.cloudbuild.v1.ListBitbucketServerConfigsResponse>
      getListBitbucketServerConfigsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListBitbucketServerConfigs",
      requestType = com.google.cloudbuild.v1.ListBitbucketServerConfigsRequest.class,
      responseType = com.google.cloudbuild.v1.ListBitbucketServerConfigsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.ListBitbucketServerConfigsRequest,
          com.google.cloudbuild.v1.ListBitbucketServerConfigsResponse>
      getListBitbucketServerConfigsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.ListBitbucketServerConfigsRequest,
            com.google.cloudbuild.v1.ListBitbucketServerConfigsResponse>
        getListBitbucketServerConfigsMethod;
    if ((getListBitbucketServerConfigsMethod = CloudBuildGrpc.getListBitbucketServerConfigsMethod)
        == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getListBitbucketServerConfigsMethod =
                CloudBuildGrpc.getListBitbucketServerConfigsMethod)
            == null) {
          CloudBuildGrpc.getListBitbucketServerConfigsMethod =
              getListBitbucketServerConfigsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.ListBitbucketServerConfigsRequest,
                          com.google.cloudbuild.v1.ListBitbucketServerConfigsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "ListBitbucketServerConfigs"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.ListBitbucketServerConfigsRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.ListBitbucketServerConfigsResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("ListBitbucketServerConfigs"))
                      .build();
        }
      }
    }
    return getListBitbucketServerConfigsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.DeleteBitbucketServerConfigRequest,
          com.google.longrunning.Operation>
      getDeleteBitbucketServerConfigMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DeleteBitbucketServerConfig",
      requestType = com.google.cloudbuild.v1.DeleteBitbucketServerConfigRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.DeleteBitbucketServerConfigRequest,
          com.google.longrunning.Operation>
      getDeleteBitbucketServerConfigMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.DeleteBitbucketServerConfigRequest,
            com.google.longrunning.Operation>
        getDeleteBitbucketServerConfigMethod;
    if ((getDeleteBitbucketServerConfigMethod = CloudBuildGrpc.getDeleteBitbucketServerConfigMethod)
        == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getDeleteBitbucketServerConfigMethod =
                CloudBuildGrpc.getDeleteBitbucketServerConfigMethod)
            == null) {
          CloudBuildGrpc.getDeleteBitbucketServerConfigMethod =
              getDeleteBitbucketServerConfigMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.DeleteBitbucketServerConfigRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "DeleteBitbucketServerConfig"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.DeleteBitbucketServerConfigRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("DeleteBitbucketServerConfig"))
                      .build();
        }
      }
    }
    return getDeleteBitbucketServerConfigMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.ListBitbucketServerRepositoriesRequest,
          com.google.cloudbuild.v1.ListBitbucketServerRepositoriesResponse>
      getListBitbucketServerRepositoriesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListBitbucketServerRepositories",
      requestType = com.google.cloudbuild.v1.ListBitbucketServerRepositoriesRequest.class,
      responseType = com.google.cloudbuild.v1.ListBitbucketServerRepositoriesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.ListBitbucketServerRepositoriesRequest,
          com.google.cloudbuild.v1.ListBitbucketServerRepositoriesResponse>
      getListBitbucketServerRepositoriesMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.ListBitbucketServerRepositoriesRequest,
            com.google.cloudbuild.v1.ListBitbucketServerRepositoriesResponse>
        getListBitbucketServerRepositoriesMethod;
    if ((getListBitbucketServerRepositoriesMethod =
            CloudBuildGrpc.getListBitbucketServerRepositoriesMethod)
        == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getListBitbucketServerRepositoriesMethod =
                CloudBuildGrpc.getListBitbucketServerRepositoriesMethod)
            == null) {
          CloudBuildGrpc.getListBitbucketServerRepositoriesMethod =
              getListBitbucketServerRepositoriesMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.ListBitbucketServerRepositoriesRequest,
                          com.google.cloudbuild.v1.ListBitbucketServerRepositoriesResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "ListBitbucketServerRepositories"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.ListBitbucketServerRepositoriesRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.ListBitbucketServerRepositoriesResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("ListBitbucketServerRepositories"))
                      .build();
        }
      }
    }
    return getListBitbucketServerRepositoriesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.RemoveBitbucketServerConnectedRepositoryRequest,
          com.google.protobuf.Empty>
      getRemoveBitbucketServerConnectedRepositoryMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "RemoveBitbucketServerConnectedRepository",
      requestType = com.google.cloudbuild.v1.RemoveBitbucketServerConnectedRepositoryRequest.class,
      responseType = com.google.protobuf.Empty.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.RemoveBitbucketServerConnectedRepositoryRequest,
          com.google.protobuf.Empty>
      getRemoveBitbucketServerConnectedRepositoryMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.RemoveBitbucketServerConnectedRepositoryRequest,
            com.google.protobuf.Empty>
        getRemoveBitbucketServerConnectedRepositoryMethod;
    if ((getRemoveBitbucketServerConnectedRepositoryMethod =
            CloudBuildGrpc.getRemoveBitbucketServerConnectedRepositoryMethod)
        == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getRemoveBitbucketServerConnectedRepositoryMethod =
                CloudBuildGrpc.getRemoveBitbucketServerConnectedRepositoryMethod)
            == null) {
          CloudBuildGrpc.getRemoveBitbucketServerConnectedRepositoryMethod =
              getRemoveBitbucketServerConnectedRepositoryMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.RemoveBitbucketServerConnectedRepositoryRequest,
                          com.google.protobuf.Empty>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "RemoveBitbucketServerConnectedRepository"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1
                                  .RemoveBitbucketServerConnectedRepositoryRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.protobuf.Empty.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier(
                              "RemoveBitbucketServerConnectedRepository"))
                      .build();
        }
      }
    }
    return getRemoveBitbucketServerConnectedRepositoryMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesRequest,
          com.google.longrunning.Operation>
      getBatchCreateBitbucketServerConnectedRepositoriesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "BatchCreateBitbucketServerConnectedRepositories",
      requestType =
          com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesRequest,
          com.google.longrunning.Operation>
      getBatchCreateBitbucketServerConnectedRepositoriesMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesRequest,
            com.google.longrunning.Operation>
        getBatchCreateBitbucketServerConnectedRepositoriesMethod;
    if ((getBatchCreateBitbucketServerConnectedRepositoriesMethod =
            CloudBuildGrpc.getBatchCreateBitbucketServerConnectedRepositoriesMethod)
        == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getBatchCreateBitbucketServerConnectedRepositoriesMethod =
                CloudBuildGrpc.getBatchCreateBitbucketServerConnectedRepositoriesMethod)
            == null) {
          CloudBuildGrpc.getBatchCreateBitbucketServerConnectedRepositoriesMethod =
              getBatchCreateBitbucketServerConnectedRepositoriesMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1
                              .BatchCreateBitbucketServerConnectedRepositoriesRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "BatchCreateBitbucketServerConnectedRepositories"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1
                                  .BatchCreateBitbucketServerConnectedRepositoriesRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier(
                              "BatchCreateBitbucketServerConnectedRepositories"))
                      .build();
        }
      }
    }
    return getBatchCreateBitbucketServerConnectedRepositoriesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigRequest,
          com.google.longrunning.Operation>
      getCreateGitHubEnterpriseConfigMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreateGitHubEnterpriseConfig",
      requestType = com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigRequest,
          com.google.longrunning.Operation>
      getCreateGitHubEnterpriseConfigMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigRequest,
            com.google.longrunning.Operation>
        getCreateGitHubEnterpriseConfigMethod;
    if ((getCreateGitHubEnterpriseConfigMethod =
            CloudBuildGrpc.getCreateGitHubEnterpriseConfigMethod)
        == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getCreateGitHubEnterpriseConfigMethod =
                CloudBuildGrpc.getCreateGitHubEnterpriseConfigMethod)
            == null) {
          CloudBuildGrpc.getCreateGitHubEnterpriseConfigMethod =
              getCreateGitHubEnterpriseConfigMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "CreateGitHubEnterpriseConfig"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("CreateGitHubEnterpriseConfig"))
                      .build();
        }
      }
    }
    return getCreateGitHubEnterpriseConfigMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigRequest,
          com.google.longrunning.Operation>
      getUpdateGitHubEnterpriseConfigMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateGitHubEnterpriseConfig",
      requestType = com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigRequest,
          com.google.longrunning.Operation>
      getUpdateGitHubEnterpriseConfigMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigRequest,
            com.google.longrunning.Operation>
        getUpdateGitHubEnterpriseConfigMethod;
    if ((getUpdateGitHubEnterpriseConfigMethod =
            CloudBuildGrpc.getUpdateGitHubEnterpriseConfigMethod)
        == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getUpdateGitHubEnterpriseConfigMethod =
                CloudBuildGrpc.getUpdateGitHubEnterpriseConfigMethod)
            == null) {
          CloudBuildGrpc.getUpdateGitHubEnterpriseConfigMethod =
              getUpdateGitHubEnterpriseConfigMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "UpdateGitHubEnterpriseConfig"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("UpdateGitHubEnterpriseConfig"))
                      .build();
        }
      }
    }
    return getUpdateGitHubEnterpriseConfigMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.GetGitHubEnterpriseConfigRequest,
          com.google.cloudbuild.v1.GitHubEnterpriseConfig>
      getGetGitHubEnterpriseConfigMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetGitHubEnterpriseConfig",
      requestType = com.google.cloudbuild.v1.GetGitHubEnterpriseConfigRequest.class,
      responseType = com.google.cloudbuild.v1.GitHubEnterpriseConfig.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.GetGitHubEnterpriseConfigRequest,
          com.google.cloudbuild.v1.GitHubEnterpriseConfig>
      getGetGitHubEnterpriseConfigMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.GetGitHubEnterpriseConfigRequest,
            com.google.cloudbuild.v1.GitHubEnterpriseConfig>
        getGetGitHubEnterpriseConfigMethod;
    if ((getGetGitHubEnterpriseConfigMethod = CloudBuildGrpc.getGetGitHubEnterpriseConfigMethod)
        == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getGetGitHubEnterpriseConfigMethod = CloudBuildGrpc.getGetGitHubEnterpriseConfigMethod)
            == null) {
          CloudBuildGrpc.getGetGitHubEnterpriseConfigMethod =
              getGetGitHubEnterpriseConfigMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.GetGitHubEnterpriseConfigRequest,
                          com.google.cloudbuild.v1.GitHubEnterpriseConfig>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "GetGitHubEnterpriseConfig"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.GetGitHubEnterpriseConfigRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.GitHubEnterpriseConfig.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("GetGitHubEnterpriseConfig"))
                      .build();
        }
      }
    }
    return getGetGitHubEnterpriseConfigMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.ListGithubEnterpriseConfigsRequest,
          com.google.cloudbuild.v1.ListGithubEnterpriseConfigsResponse>
      getListGitHubEnterpriseConfigsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListGitHubEnterpriseConfigs",
      requestType = com.google.cloudbuild.v1.ListGithubEnterpriseConfigsRequest.class,
      responseType = com.google.cloudbuild.v1.ListGithubEnterpriseConfigsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.ListGithubEnterpriseConfigsRequest,
          com.google.cloudbuild.v1.ListGithubEnterpriseConfigsResponse>
      getListGitHubEnterpriseConfigsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.ListGithubEnterpriseConfigsRequest,
            com.google.cloudbuild.v1.ListGithubEnterpriseConfigsResponse>
        getListGitHubEnterpriseConfigsMethod;
    if ((getListGitHubEnterpriseConfigsMethod = CloudBuildGrpc.getListGitHubEnterpriseConfigsMethod)
        == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getListGitHubEnterpriseConfigsMethod =
                CloudBuildGrpc.getListGitHubEnterpriseConfigsMethod)
            == null) {
          CloudBuildGrpc.getListGitHubEnterpriseConfigsMethod =
              getListGitHubEnterpriseConfigsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.ListGithubEnterpriseConfigsRequest,
                          com.google.cloudbuild.v1.ListGithubEnterpriseConfigsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "ListGitHubEnterpriseConfigs"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.ListGithubEnterpriseConfigsRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.ListGithubEnterpriseConfigsResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("ListGitHubEnterpriseConfigs"))
                      .build();
        }
      }
    }
    return getListGitHubEnterpriseConfigsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigRequest,
          com.google.longrunning.Operation>
      getDeleteGitHubEnterpriseConfigMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DeleteGitHubEnterpriseConfig",
      requestType = com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigRequest,
          com.google.longrunning.Operation>
      getDeleteGitHubEnterpriseConfigMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigRequest,
            com.google.longrunning.Operation>
        getDeleteGitHubEnterpriseConfigMethod;
    if ((getDeleteGitHubEnterpriseConfigMethod =
            CloudBuildGrpc.getDeleteGitHubEnterpriseConfigMethod)
        == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getDeleteGitHubEnterpriseConfigMethod =
                CloudBuildGrpc.getDeleteGitHubEnterpriseConfigMethod)
            == null) {
          CloudBuildGrpc.getDeleteGitHubEnterpriseConfigMethod =
              getDeleteGitHubEnterpriseConfigMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "DeleteGitHubEnterpriseConfig"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("DeleteGitHubEnterpriseConfig"))
                      .build();
        }
      }
    }
    return getDeleteGitHubEnterpriseConfigMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.CreateWorkerPoolRequest, com.google.longrunning.Operation>
      getCreateWorkerPoolMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreateWorkerPool",
      requestType = com.google.cloudbuild.v1.CreateWorkerPoolRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.CreateWorkerPoolRequest, com.google.longrunning.Operation>
      getCreateWorkerPoolMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.CreateWorkerPoolRequest, com.google.longrunning.Operation>
        getCreateWorkerPoolMethod;
    if ((getCreateWorkerPoolMethod = CloudBuildGrpc.getCreateWorkerPoolMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getCreateWorkerPoolMethod = CloudBuildGrpc.getCreateWorkerPoolMethod) == null) {
          CloudBuildGrpc.getCreateWorkerPoolMethod =
              getCreateWorkerPoolMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.CreateWorkerPoolRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CreateWorkerPool"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.CreateWorkerPoolRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("CreateWorkerPool"))
                      .build();
        }
      }
    }
    return getCreateWorkerPoolMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.GetWorkerPoolRequest, com.google.cloudbuild.v1.WorkerPool>
      getGetWorkerPoolMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetWorkerPool",
      requestType = com.google.cloudbuild.v1.GetWorkerPoolRequest.class,
      responseType = com.google.cloudbuild.v1.WorkerPool.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.GetWorkerPoolRequest, com.google.cloudbuild.v1.WorkerPool>
      getGetWorkerPoolMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.GetWorkerPoolRequest, com.google.cloudbuild.v1.WorkerPool>
        getGetWorkerPoolMethod;
    if ((getGetWorkerPoolMethod = CloudBuildGrpc.getGetWorkerPoolMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getGetWorkerPoolMethod = CloudBuildGrpc.getGetWorkerPoolMethod) == null) {
          CloudBuildGrpc.getGetWorkerPoolMethod =
              getGetWorkerPoolMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.GetWorkerPoolRequest,
                          com.google.cloudbuild.v1.WorkerPool>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetWorkerPool"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.GetWorkerPoolRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.WorkerPool.getDefaultInstance()))
                      .setSchemaDescriptor(new CloudBuildMethodDescriptorSupplier("GetWorkerPool"))
                      .build();
        }
      }
    }
    return getGetWorkerPoolMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.DeleteWorkerPoolRequest, com.google.longrunning.Operation>
      getDeleteWorkerPoolMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DeleteWorkerPool",
      requestType = com.google.cloudbuild.v1.DeleteWorkerPoolRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.DeleteWorkerPoolRequest, com.google.longrunning.Operation>
      getDeleteWorkerPoolMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.DeleteWorkerPoolRequest, com.google.longrunning.Operation>
        getDeleteWorkerPoolMethod;
    if ((getDeleteWorkerPoolMethod = CloudBuildGrpc.getDeleteWorkerPoolMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getDeleteWorkerPoolMethod = CloudBuildGrpc.getDeleteWorkerPoolMethod) == null) {
          CloudBuildGrpc.getDeleteWorkerPoolMethod =
              getDeleteWorkerPoolMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.DeleteWorkerPoolRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "DeleteWorkerPool"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.DeleteWorkerPoolRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("DeleteWorkerPool"))
                      .build();
        }
      }
    }
    return getDeleteWorkerPoolMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.UpdateWorkerPoolRequest, com.google.longrunning.Operation>
      getUpdateWorkerPoolMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateWorkerPool",
      requestType = com.google.cloudbuild.v1.UpdateWorkerPoolRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.UpdateWorkerPoolRequest, com.google.longrunning.Operation>
      getUpdateWorkerPoolMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.UpdateWorkerPoolRequest, com.google.longrunning.Operation>
        getUpdateWorkerPoolMethod;
    if ((getUpdateWorkerPoolMethod = CloudBuildGrpc.getUpdateWorkerPoolMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getUpdateWorkerPoolMethod = CloudBuildGrpc.getUpdateWorkerPoolMethod) == null) {
          CloudBuildGrpc.getUpdateWorkerPoolMethod =
              getUpdateWorkerPoolMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.UpdateWorkerPoolRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "UpdateWorkerPool"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.UpdateWorkerPoolRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("UpdateWorkerPool"))
                      .build();
        }
      }
    }
    return getUpdateWorkerPoolMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.ListWorkerPoolsRequest,
          com.google.cloudbuild.v1.ListWorkerPoolsResponse>
      getListWorkerPoolsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListWorkerPools",
      requestType = com.google.cloudbuild.v1.ListWorkerPoolsRequest.class,
      responseType = com.google.cloudbuild.v1.ListWorkerPoolsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.ListWorkerPoolsRequest,
          com.google.cloudbuild.v1.ListWorkerPoolsResponse>
      getListWorkerPoolsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.ListWorkerPoolsRequest,
            com.google.cloudbuild.v1.ListWorkerPoolsResponse>
        getListWorkerPoolsMethod;
    if ((getListWorkerPoolsMethod = CloudBuildGrpc.getListWorkerPoolsMethod) == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getListWorkerPoolsMethod = CloudBuildGrpc.getListWorkerPoolsMethod) == null) {
          CloudBuildGrpc.getListWorkerPoolsMethod =
              getListWorkerPoolsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.ListWorkerPoolsRequest,
                          com.google.cloudbuild.v1.ListWorkerPoolsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListWorkerPools"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.ListWorkerPoolsRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.ListWorkerPoolsResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("ListWorkerPools"))
                      .build();
        }
      }
    }
    return getListWorkerPoolsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.GetDefaultServiceAccountRequest,
          com.google.cloudbuild.v1.DefaultServiceAccount>
      getGetDefaultServiceAccountMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetDefaultServiceAccount",
      requestType = com.google.cloudbuild.v1.GetDefaultServiceAccountRequest.class,
      responseType = com.google.cloudbuild.v1.DefaultServiceAccount.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloudbuild.v1.GetDefaultServiceAccountRequest,
          com.google.cloudbuild.v1.DefaultServiceAccount>
      getGetDefaultServiceAccountMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloudbuild.v1.GetDefaultServiceAccountRequest,
            com.google.cloudbuild.v1.DefaultServiceAccount>
        getGetDefaultServiceAccountMethod;
    if ((getGetDefaultServiceAccountMethod = CloudBuildGrpc.getGetDefaultServiceAccountMethod)
        == null) {
      synchronized (CloudBuildGrpc.class) {
        if ((getGetDefaultServiceAccountMethod = CloudBuildGrpc.getGetDefaultServiceAccountMethod)
            == null) {
          CloudBuildGrpc.getGetDefaultServiceAccountMethod =
              getGetDefaultServiceAccountMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloudbuild.v1.GetDefaultServiceAccountRequest,
                          com.google.cloudbuild.v1.DefaultServiceAccount>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "GetDefaultServiceAccount"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.GetDefaultServiceAccountRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloudbuild.v1.DefaultServiceAccount.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new CloudBuildMethodDescriptorSupplier("GetDefaultServiceAccount"))
                      .build();
        }
      }
    }
    return getGetDefaultServiceAccountMethod;
  }

  /** Creates a new async stub that supports all call types for the service */
  public static CloudBuildStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<CloudBuildStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<CloudBuildStub>() {
          @java.lang.Override
          public CloudBuildStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new CloudBuildStub(channel, callOptions);
          }
        };
    return CloudBuildStub.newStub(factory, channel);
  }

  /** Creates a new blocking-style stub that supports all types of calls on the service */
  public static CloudBuildBlockingV2Stub newBlockingV2Stub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<CloudBuildBlockingV2Stub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<CloudBuildBlockingV2Stub>() {
          @java.lang.Override
          public CloudBuildBlockingV2Stub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new CloudBuildBlockingV2Stub(channel, callOptions);
          }
        };
    return CloudBuildBlockingV2Stub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static CloudBuildBlockingStub newBlockingStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<CloudBuildBlockingStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<CloudBuildBlockingStub>() {
          @java.lang.Override
          public CloudBuildBlockingStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new CloudBuildBlockingStub(channel, callOptions);
          }
        };
    return CloudBuildBlockingStub.newStub(factory, channel);
  }

  /** Creates a new ListenableFuture-style stub that supports unary calls on the service */
  public static CloudBuildFutureStub newFutureStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<CloudBuildFutureStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<CloudBuildFutureStub>() {
          @java.lang.Override
          public CloudBuildFutureStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new CloudBuildFutureStub(channel, callOptions);
          }
        };
    return CloudBuildFutureStub.newStub(factory, channel);
  }

  /**
   *
   *
   * <pre>
   * Creates and manages builds on Google Cloud Platform.
   * The main concept used by this API is a `Build`, which describes the location
   * of the source to build, how to build the source, and where to store the
   * built artifacts, if any.
   * A user can list previously-requested builds or get builds by their ID to
   * determine the status of the build.
   * </pre>
   */
  public interface AsyncService {

    /**
     *
     *
     * <pre>
     * Starts a build with the specified configuration.
     * This method returns a long-running `Operation`, which includes the build
     * ID. Pass the build ID to `GetBuild` to determine the build status (such as
     * `SUCCESS` or `FAILURE`).
     * Note: This method only creates builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds`.
     * </pre>
     */
    default void createBuild(
        com.google.cloudbuild.v1.CreateBuildRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCreateBuildMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns information about a previously requested build.
     * The `Build` that is returned includes its status (such as `SUCCESS`,
     * `FAILURE`, or `WORKING`), and timing information.
     * Note: This method only gets builds in the "global" region when using
     * the legacy resource path projects/{project_id}/builds/{id}. For all
     * regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}`.
     * </pre>
     */
    default void getBuild(
        com.google.cloudbuild.v1.GetBuildRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.Build> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetBuildMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists previously requested builds.
     * Previously requested builds may still be in-progress, or may have finished
     * successfully or unsuccessfully.
     * Note: This method only lists builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds`.
     * </pre>
     */
    default void listBuilds(
        com.google.cloudbuild.v1.ListBuildsRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.ListBuildsResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getListBuildsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Cancels a build in progress.
     * Note: This method only cancels builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds/{id}:cancel. For all
     * regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}:cancel`.
     * </pre>
     */
    default void cancelBuild(
        com.google.cloudbuild.v1.CancelBuildRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.Build> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCancelBuildMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a new build based on the specified build.
     * Note: This method only creates builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds/{id}:retry. For all
     * regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}:retry`.
     * This method creates a new build using the original build request, which may
     * or may not result in an identical build.
     * For triggered builds:
     * * Triggered builds resolve to a precise revision; therefore a retry of a
     * triggered build will result in a build that uses the same revision.
     * For non-triggered builds that specify `RepoSource`:
     * * If the original build built from the tip of a branch, the retried build
     * will build from the tip of that branch, which may not be the same revision
     * as the original build.
     * * If the original build specified a commit sha or revision ID, the retried
     * build will use the identical source.
     * For builds that specify `StorageSource`:
     * * If the original build pulled source from Cloud Storage without
     * specifying the generation of the object, the new build will use the current
     * object, which may be different from the original build source.
     * * If the original build pulled source from Cloud Storage and specified the
     * generation of the object, the new build will attempt to use the same
     * object, which may or may not be available depending on the bucket's
     * lifecycle management settings.
     * </pre>
     */
    default void retryBuild(
        com.google.cloudbuild.v1.RetryBuildRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getRetryBuildMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Approves or rejects a pending build.
     * If approved, the returned long-running operation (LRO) will be analogous to
     * the LRO returned from a CreateBuild call.
     * If rejected, the returned LRO will be immediately done.
     * Note: This method only approves or rejects builds in the "global" region
     * when using the legacy resource path
     * projects/{project_id}/builds/{id}:approve. For all regions, use the
     * regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}:approve`.
     * </pre>
     */
    default void approveBuild(
        com.google.cloudbuild.v1.ApproveBuildRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getApproveBuildMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a new `BuildTrigger`.
     * Note: This method only creates triggers in the "global" region when using
     * the legacy resource path projects/{project_id}/triggers. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers`.
     * </pre>
     */
    default void createBuildTrigger(
        com.google.cloudbuild.v1.CreateBuildTriggerRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.BuildTrigger> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCreateBuildTriggerMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns information about a `BuildTrigger`.
     * Note: This method only gets triggers in the "global" region when using the
     * legacy resource path projects/{project_id}/triggers/{trigger_id}. For all
     * regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers/{trigger_id}`.
     * </pre>
     */
    default void getBuildTrigger(
        com.google.cloudbuild.v1.GetBuildTriggerRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.BuildTrigger> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetBuildTriggerMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists existing `BuildTrigger`s.
     * Note: This method only lists triggers in the "global" region when using the
     * legacy resource path projects/{project_id}/triggers. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers`.
     * </pre>
     */
    default void listBuildTriggers(
        com.google.cloudbuild.v1.ListBuildTriggersRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.ListBuildTriggersResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListBuildTriggersMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a `BuildTrigger` by its project ID and trigger ID.
     * Note: This method only deletes triggers in the "global" region when using
     * the legacy resource path projects/{project_id}/triggers/{trigger_id}. For
     * all regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers/{trigger_id}`.
     * </pre>
     */
    default void deleteBuildTrigger(
        com.google.cloudbuild.v1.DeleteBuildTriggerRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getDeleteBuildTriggerMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a `BuildTrigger` by its project ID and trigger ID.
     * Note: This method only updates triggers in the "global" region when using
     * the legacy resource path projects/{project_id}/triggers/{trigger_id}. For
     * all regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers/{trigger_id}`.
     * </pre>
     */
    default void updateBuildTrigger(
        com.google.cloudbuild.v1.UpdateBuildTriggerRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.BuildTrigger> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getUpdateBuildTriggerMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Runs a `BuildTrigger` at a particular source revision.
     * To run a regional or global trigger, use the POST request
     * that includes the location endpoint in the path (ex.
     * v1/projects/{projectId}/locations/{region}/triggers/{triggerId}:run). The
     * POST request that does not include the location endpoint in the path can
     * only be used when running global triggers.
     * </pre>
     */
    default void runBuildTrigger(
        com.google.cloudbuild.v1.RunBuildTriggerRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getRunBuildTriggerMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * ReceiveGitHubDotComWebhook is called when the API receives a github.com
     * webhook.
     * </pre>
     */
    default void receiveGitHubDotComWebhook(
        com.google.cloudbuild.v1.WebhookRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getReceiveGitHubDotComWebhookMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * ReceiveRegionalWebhook is called when the API receives a regional GitHub
     * webhook.
     * </pre>
     */
    default void receiveRegionalWebhook(
        com.google.cloudbuild.v1.RegionalWebhookRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getReceiveRegionalWebhookMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * ReceiveWebhook is called when the API receives a GitHub webhook.
     * </pre>
     */
    default void receiveWebhook(
        com.google.cloudbuild.v1.WebhookRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getReceiveWebhookMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * ReceiveTriggerWebhook [Experimental] is called when the API receives a
     * webhook request targeted at a specific trigger.
     * </pre>
     */
    default void receiveTriggerWebhook(
        com.google.cloudbuild.v1.ReceiveTriggerWebhookRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.ReceiveTriggerWebhookResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getReceiveTriggerWebhookMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a new `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    default void createBitbucketServerConfig(
        com.google.cloudbuild.v1.CreateBitbucketServerConfigRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCreateBitbucketServerConfigMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates an existing `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    default void updateBitbucketServerConfig(
        com.google.cloudbuild.v1.UpdateBitbucketServerConfigRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getUpdateBitbucketServerConfigMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Retrieve a `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    default void getBitbucketServerConfig(
        com.google.cloudbuild.v1.GetBitbucketServerConfigRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.BitbucketServerConfig>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetBitbucketServerConfigMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * List all `BitbucketServerConfigs` for a given project.
     * This API is experimental.
     * </pre>
     */
    default void listBitbucketServerConfigs(
        com.google.cloudbuild.v1.ListBitbucketServerConfigsRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.ListBitbucketServerConfigsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListBitbucketServerConfigsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Delete a `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    default void deleteBitbucketServerConfig(
        com.google.cloudbuild.v1.DeleteBitbucketServerConfigRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getDeleteBitbucketServerConfigMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * List all repositories for a given `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    default void listBitbucketServerRepositories(
        com.google.cloudbuild.v1.ListBitbucketServerRepositoriesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloudbuild.v1.ListBitbucketServerRepositoriesResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListBitbucketServerRepositoriesMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Remove a Bitbucket Server repository from a given
     * BitbucketServerConfig's connected repositories.
     * This API is experimental.
     * </pre>
     */
    default void removeBitbucketServerConnectedRepository(
        com.google.cloudbuild.v1.RemoveBitbucketServerConnectedRepositoryRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getRemoveBitbucketServerConnectedRepositoryMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Batch connecting Bitbucket Server repositories to Cloud Build.
     * </pre>
     */
    default void batchCreateBitbucketServerConnectedRepositories(
        com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getBatchCreateBitbucketServerConnectedRepositoriesMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Create an association between a GCP project and a GitHub Enterprise server.
     * </pre>
     */
    default void createGitHubEnterpriseConfig(
        com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCreateGitHubEnterpriseConfigMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Update an association between a GCP project and a GitHub Enterprise server.
     * </pre>
     */
    default void updateGitHubEnterpriseConfig(
        com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getUpdateGitHubEnterpriseConfigMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Retrieve a GitHubEnterpriseConfig.
     * </pre>
     */
    default void getGitHubEnterpriseConfig(
        com.google.cloudbuild.v1.GetGitHubEnterpriseConfigRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.GitHubEnterpriseConfig>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetGitHubEnterpriseConfigMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * List all GitHubEnterpriseConfigs for a given project.
     * </pre>
     */
    default void listGitHubEnterpriseConfigs(
        com.google.cloudbuild.v1.ListGithubEnterpriseConfigsRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.ListGithubEnterpriseConfigsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListGitHubEnterpriseConfigsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Delete an association between a GCP project and a GitHub Enterprise server.
     * </pre>
     */
    default void deleteGitHubEnterpriseConfig(
        com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getDeleteGitHubEnterpriseConfigMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a `WorkerPool`.
     * </pre>
     */
    default void createWorkerPool(
        com.google.cloudbuild.v1.CreateWorkerPoolRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCreateWorkerPoolMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns details of a `WorkerPool`.
     * </pre>
     */
    default void getWorkerPool(
        com.google.cloudbuild.v1.GetWorkerPoolRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.WorkerPool> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetWorkerPoolMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a `WorkerPool`.
     * </pre>
     */
    default void deleteWorkerPool(
        com.google.cloudbuild.v1.DeleteWorkerPoolRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getDeleteWorkerPoolMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a `WorkerPool`.
     * </pre>
     */
    default void updateWorkerPool(
        com.google.cloudbuild.v1.UpdateWorkerPoolRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getUpdateWorkerPoolMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists `WorkerPool`s.
     * </pre>
     */
    default void listWorkerPools(
        com.google.cloudbuild.v1.ListWorkerPoolsRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.ListWorkerPoolsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListWorkerPoolsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns the `DefaultServiceAccount` used by the project.
     * </pre>
     */
    default void getDefaultServiceAccount(
        com.google.cloudbuild.v1.GetDefaultServiceAccountRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.DefaultServiceAccount>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getGetDefaultServiceAccountMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service CloudBuild.
   *
   * <pre>
   * Creates and manages builds on Google Cloud Platform.
   * The main concept used by this API is a `Build`, which describes the location
   * of the source to build, how to build the source, and where to store the
   * built artifacts, if any.
   * A user can list previously-requested builds or get builds by their ID to
   * determine the status of the build.
   * </pre>
   */
  public abstract static class CloudBuildImplBase implements io.grpc.BindableService, AsyncService {

    @java.lang.Override
    public final io.grpc.ServerServiceDefinition bindService() {
      return CloudBuildGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service CloudBuild.
   *
   * <pre>
   * Creates and manages builds on Google Cloud Platform.
   * The main concept used by this API is a `Build`, which describes the location
   * of the source to build, how to build the source, and where to store the
   * built artifacts, if any.
   * A user can list previously-requested builds or get builds by their ID to
   * determine the status of the build.
   * </pre>
   */
  public static final class CloudBuildStub extends io.grpc.stub.AbstractAsyncStub<CloudBuildStub> {
    private CloudBuildStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected CloudBuildStub build(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new CloudBuildStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Starts a build with the specified configuration.
     * This method returns a long-running `Operation`, which includes the build
     * ID. Pass the build ID to `GetBuild` to determine the build status (such as
     * `SUCCESS` or `FAILURE`).
     * Note: This method only creates builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds`.
     * </pre>
     */
    public void createBuild(
        com.google.cloudbuild.v1.CreateBuildRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreateBuildMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns information about a previously requested build.
     * The `Build` that is returned includes its status (such as `SUCCESS`,
     * `FAILURE`, or `WORKING`), and timing information.
     * Note: This method only gets builds in the "global" region when using
     * the legacy resource path projects/{project_id}/builds/{id}. For all
     * regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}`.
     * </pre>
     */
    public void getBuild(
        com.google.cloudbuild.v1.GetBuildRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.Build> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetBuildMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists previously requested builds.
     * Previously requested builds may still be in-progress, or may have finished
     * successfully or unsuccessfully.
     * Note: This method only lists builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds`.
     * </pre>
     */
    public void listBuilds(
        com.google.cloudbuild.v1.ListBuildsRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.ListBuildsResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListBuildsMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Cancels a build in progress.
     * Note: This method only cancels builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds/{id}:cancel. For all
     * regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}:cancel`.
     * </pre>
     */
    public void cancelBuild(
        com.google.cloudbuild.v1.CancelBuildRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.Build> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCancelBuildMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a new build based on the specified build.
     * Note: This method only creates builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds/{id}:retry. For all
     * regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}:retry`.
     * This method creates a new build using the original build request, which may
     * or may not result in an identical build.
     * For triggered builds:
     * * Triggered builds resolve to a precise revision; therefore a retry of a
     * triggered build will result in a build that uses the same revision.
     * For non-triggered builds that specify `RepoSource`:
     * * If the original build built from the tip of a branch, the retried build
     * will build from the tip of that branch, which may not be the same revision
     * as the original build.
     * * If the original build specified a commit sha or revision ID, the retried
     * build will use the identical source.
     * For builds that specify `StorageSource`:
     * * If the original build pulled source from Cloud Storage without
     * specifying the generation of the object, the new build will use the current
     * object, which may be different from the original build source.
     * * If the original build pulled source from Cloud Storage and specified the
     * generation of the object, the new build will attempt to use the same
     * object, which may or may not be available depending on the bucket's
     * lifecycle management settings.
     * </pre>
     */
    public void retryBuild(
        com.google.cloudbuild.v1.RetryBuildRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getRetryBuildMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Approves or rejects a pending build.
     * If approved, the returned long-running operation (LRO) will be analogous to
     * the LRO returned from a CreateBuild call.
     * If rejected, the returned LRO will be immediately done.
     * Note: This method only approves or rejects builds in the "global" region
     * when using the legacy resource path
     * projects/{project_id}/builds/{id}:approve. For all regions, use the
     * regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}:approve`.
     * </pre>
     */
    public void approveBuild(
        com.google.cloudbuild.v1.ApproveBuildRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getApproveBuildMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a new `BuildTrigger`.
     * Note: This method only creates triggers in the "global" region when using
     * the legacy resource path projects/{project_id}/triggers. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers`.
     * </pre>
     */
    public void createBuildTrigger(
        com.google.cloudbuild.v1.CreateBuildTriggerRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.BuildTrigger> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreateBuildTriggerMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns information about a `BuildTrigger`.
     * Note: This method only gets triggers in the "global" region when using the
     * legacy resource path projects/{project_id}/triggers/{trigger_id}. For all
     * regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers/{trigger_id}`.
     * </pre>
     */
    public void getBuildTrigger(
        com.google.cloudbuild.v1.GetBuildTriggerRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.BuildTrigger> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetBuildTriggerMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists existing `BuildTrigger`s.
     * Note: This method only lists triggers in the "global" region when using the
     * legacy resource path projects/{project_id}/triggers. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers`.
     * </pre>
     */
    public void listBuildTriggers(
        com.google.cloudbuild.v1.ListBuildTriggersRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.ListBuildTriggersResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListBuildTriggersMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a `BuildTrigger` by its project ID and trigger ID.
     * Note: This method only deletes triggers in the "global" region when using
     * the legacy resource path projects/{project_id}/triggers/{trigger_id}. For
     * all regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers/{trigger_id}`.
     * </pre>
     */
    public void deleteBuildTrigger(
        com.google.cloudbuild.v1.DeleteBuildTriggerRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDeleteBuildTriggerMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a `BuildTrigger` by its project ID and trigger ID.
     * Note: This method only updates triggers in the "global" region when using
     * the legacy resource path projects/{project_id}/triggers/{trigger_id}. For
     * all regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers/{trigger_id}`.
     * </pre>
     */
    public void updateBuildTrigger(
        com.google.cloudbuild.v1.UpdateBuildTriggerRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.BuildTrigger> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateBuildTriggerMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Runs a `BuildTrigger` at a particular source revision.
     * To run a regional or global trigger, use the POST request
     * that includes the location endpoint in the path (ex.
     * v1/projects/{projectId}/locations/{region}/triggers/{triggerId}:run). The
     * POST request that does not include the location endpoint in the path can
     * only be used when running global triggers.
     * </pre>
     */
    public void runBuildTrigger(
        com.google.cloudbuild.v1.RunBuildTriggerRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getRunBuildTriggerMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * ReceiveGitHubDotComWebhook is called when the API receives a github.com
     * webhook.
     * </pre>
     */
    public void receiveGitHubDotComWebhook(
        com.google.cloudbuild.v1.WebhookRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getReceiveGitHubDotComWebhookMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * ReceiveRegionalWebhook is called when the API receives a regional GitHub
     * webhook.
     * </pre>
     */
    public void receiveRegionalWebhook(
        com.google.cloudbuild.v1.RegionalWebhookRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getReceiveRegionalWebhookMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * ReceiveWebhook is called when the API receives a GitHub webhook.
     * </pre>
     */
    public void receiveWebhook(
        com.google.cloudbuild.v1.WebhookRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getReceiveWebhookMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * ReceiveTriggerWebhook [Experimental] is called when the API receives a
     * webhook request targeted at a specific trigger.
     * </pre>
     */
    public void receiveTriggerWebhook(
        com.google.cloudbuild.v1.ReceiveTriggerWebhookRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.ReceiveTriggerWebhookResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getReceiveTriggerWebhookMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a new `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public void createBitbucketServerConfig(
        com.google.cloudbuild.v1.CreateBitbucketServerConfigRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreateBitbucketServerConfigMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates an existing `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public void updateBitbucketServerConfig(
        com.google.cloudbuild.v1.UpdateBitbucketServerConfigRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateBitbucketServerConfigMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Retrieve a `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public void getBitbucketServerConfig(
        com.google.cloudbuild.v1.GetBitbucketServerConfigRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.BitbucketServerConfig>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetBitbucketServerConfigMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * List all `BitbucketServerConfigs` for a given project.
     * This API is experimental.
     * </pre>
     */
    public void listBitbucketServerConfigs(
        com.google.cloudbuild.v1.ListBitbucketServerConfigsRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.ListBitbucketServerConfigsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListBitbucketServerConfigsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Delete a `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public void deleteBitbucketServerConfig(
        com.google.cloudbuild.v1.DeleteBitbucketServerConfigRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDeleteBitbucketServerConfigMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * List all repositories for a given `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public void listBitbucketServerRepositories(
        com.google.cloudbuild.v1.ListBitbucketServerRepositoriesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloudbuild.v1.ListBitbucketServerRepositoriesResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListBitbucketServerRepositoriesMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Remove a Bitbucket Server repository from a given
     * BitbucketServerConfig's connected repositories.
     * This API is experimental.
     * </pre>
     */
    public void removeBitbucketServerConnectedRepository(
        com.google.cloudbuild.v1.RemoveBitbucketServerConnectedRepositoryRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(getRemoveBitbucketServerConnectedRepositoryMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Batch connecting Bitbucket Server repositories to Cloud Build.
     * </pre>
     */
    public void batchCreateBitbucketServerConnectedRepositories(
        com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(
                  getBatchCreateBitbucketServerConnectedRepositoriesMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Create an association between a GCP project and a GitHub Enterprise server.
     * </pre>
     */
    public void createGitHubEnterpriseConfig(
        com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreateGitHubEnterpriseConfigMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Update an association between a GCP project and a GitHub Enterprise server.
     * </pre>
     */
    public void updateGitHubEnterpriseConfig(
        com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateGitHubEnterpriseConfigMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Retrieve a GitHubEnterpriseConfig.
     * </pre>
     */
    public void getGitHubEnterpriseConfig(
        com.google.cloudbuild.v1.GetGitHubEnterpriseConfigRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.GitHubEnterpriseConfig>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetGitHubEnterpriseConfigMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * List all GitHubEnterpriseConfigs for a given project.
     * </pre>
     */
    public void listGitHubEnterpriseConfigs(
        com.google.cloudbuild.v1.ListGithubEnterpriseConfigsRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.ListGithubEnterpriseConfigsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListGitHubEnterpriseConfigsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Delete an association between a GCP project and a GitHub Enterprise server.
     * </pre>
     */
    public void deleteGitHubEnterpriseConfig(
        com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDeleteGitHubEnterpriseConfigMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Creates a `WorkerPool`.
     * </pre>
     */
    public void createWorkerPool(
        com.google.cloudbuild.v1.CreateWorkerPoolRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreateWorkerPoolMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns details of a `WorkerPool`.
     * </pre>
     */
    public void getWorkerPool(
        com.google.cloudbuild.v1.GetWorkerPoolRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.WorkerPool> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetWorkerPoolMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes a `WorkerPool`.
     * </pre>
     */
    public void deleteWorkerPool(
        com.google.cloudbuild.v1.DeleteWorkerPoolRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDeleteWorkerPoolMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Updates a `WorkerPool`.
     * </pre>
     */
    public void updateWorkerPool(
        com.google.cloudbuild.v1.UpdateWorkerPoolRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateWorkerPoolMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists `WorkerPool`s.
     * </pre>
     */
    public void listWorkerPools(
        com.google.cloudbuild.v1.ListWorkerPoolsRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.ListWorkerPoolsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListWorkerPoolsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Returns the `DefaultServiceAccount` used by the project.
     * </pre>
     */
    public void getDefaultServiceAccount(
        com.google.cloudbuild.v1.GetDefaultServiceAccountRequest request,
        io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.DefaultServiceAccount>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetDefaultServiceAccountMethod(), getCallOptions()),
          request,
          responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service CloudBuild.
   *
   * <pre>
   * Creates and manages builds on Google Cloud Platform.
   * The main concept used by this API is a `Build`, which describes the location
   * of the source to build, how to build the source, and where to store the
   * built artifacts, if any.
   * A user can list previously-requested builds or get builds by their ID to
   * determine the status of the build.
   * </pre>
   */
  public static final class CloudBuildBlockingV2Stub
      extends io.grpc.stub.AbstractBlockingStub<CloudBuildBlockingV2Stub> {
    private CloudBuildBlockingV2Stub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected CloudBuildBlockingV2Stub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new CloudBuildBlockingV2Stub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Starts a build with the specified configuration.
     * This method returns a long-running `Operation`, which includes the build
     * ID. Pass the build ID to `GetBuild` to determine the build status (such as
     * `SUCCESS` or `FAILURE`).
     * Note: This method only creates builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds`.
     * </pre>
     */
    public com.google.longrunning.Operation createBuild(
        com.google.cloudbuild.v1.CreateBuildRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCreateBuildMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns information about a previously requested build.
     * The `Build` that is returned includes its status (such as `SUCCESS`,
     * `FAILURE`, or `WORKING`), and timing information.
     * Note: This method only gets builds in the "global" region when using
     * the legacy resource path projects/{project_id}/builds/{id}. For all
     * regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}`.
     * </pre>
     */
    public com.google.cloudbuild.v1.Build getBuild(com.google.cloudbuild.v1.GetBuildRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetBuildMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists previously requested builds.
     * Previously requested builds may still be in-progress, or may have finished
     * successfully or unsuccessfully.
     * Note: This method only lists builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds`.
     * </pre>
     */
    public com.google.cloudbuild.v1.ListBuildsResponse listBuilds(
        com.google.cloudbuild.v1.ListBuildsRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListBuildsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Cancels a build in progress.
     * Note: This method only cancels builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds/{id}:cancel. For all
     * regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}:cancel`.
     * </pre>
     */
    public com.google.cloudbuild.v1.Build cancelBuild(
        com.google.cloudbuild.v1.CancelBuildRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCancelBuildMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a new build based on the specified build.
     * Note: This method only creates builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds/{id}:retry. For all
     * regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}:retry`.
     * This method creates a new build using the original build request, which may
     * or may not result in an identical build.
     * For triggered builds:
     * * Triggered builds resolve to a precise revision; therefore a retry of a
     * triggered build will result in a build that uses the same revision.
     * For non-triggered builds that specify `RepoSource`:
     * * If the original build built from the tip of a branch, the retried build
     * will build from the tip of that branch, which may not be the same revision
     * as the original build.
     * * If the original build specified a commit sha or revision ID, the retried
     * build will use the identical source.
     * For builds that specify `StorageSource`:
     * * If the original build pulled source from Cloud Storage without
     * specifying the generation of the object, the new build will use the current
     * object, which may be different from the original build source.
     * * If the original build pulled source from Cloud Storage and specified the
     * generation of the object, the new build will attempt to use the same
     * object, which may or may not be available depending on the bucket's
     * lifecycle management settings.
     * </pre>
     */
    public com.google.longrunning.Operation retryBuild(
        com.google.cloudbuild.v1.RetryBuildRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getRetryBuildMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Approves or rejects a pending build.
     * If approved, the returned long-running operation (LRO) will be analogous to
     * the LRO returned from a CreateBuild call.
     * If rejected, the returned LRO will be immediately done.
     * Note: This method only approves or rejects builds in the "global" region
     * when using the legacy resource path
     * projects/{project_id}/builds/{id}:approve. For all regions, use the
     * regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}:approve`.
     * </pre>
     */
    public com.google.longrunning.Operation approveBuild(
        com.google.cloudbuild.v1.ApproveBuildRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getApproveBuildMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a new `BuildTrigger`.
     * Note: This method only creates triggers in the "global" region when using
     * the legacy resource path projects/{project_id}/triggers. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers`.
     * </pre>
     */
    public com.google.cloudbuild.v1.BuildTrigger createBuildTrigger(
        com.google.cloudbuild.v1.CreateBuildTriggerRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCreateBuildTriggerMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns information about a `BuildTrigger`.
     * Note: This method only gets triggers in the "global" region when using the
     * legacy resource path projects/{project_id}/triggers/{trigger_id}. For all
     * regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers/{trigger_id}`.
     * </pre>
     */
    public com.google.cloudbuild.v1.BuildTrigger getBuildTrigger(
        com.google.cloudbuild.v1.GetBuildTriggerRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetBuildTriggerMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists existing `BuildTrigger`s.
     * Note: This method only lists triggers in the "global" region when using the
     * legacy resource path projects/{project_id}/triggers. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers`.
     * </pre>
     */
    public com.google.cloudbuild.v1.ListBuildTriggersResponse listBuildTriggers(
        com.google.cloudbuild.v1.ListBuildTriggersRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListBuildTriggersMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a `BuildTrigger` by its project ID and trigger ID.
     * Note: This method only deletes triggers in the "global" region when using
     * the legacy resource path projects/{project_id}/triggers/{trigger_id}. For
     * all regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers/{trigger_id}`.
     * </pre>
     */
    public com.google.protobuf.Empty deleteBuildTrigger(
        com.google.cloudbuild.v1.DeleteBuildTriggerRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getDeleteBuildTriggerMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a `BuildTrigger` by its project ID and trigger ID.
     * Note: This method only updates triggers in the "global" region when using
     * the legacy resource path projects/{project_id}/triggers/{trigger_id}. For
     * all regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers/{trigger_id}`.
     * </pre>
     */
    public com.google.cloudbuild.v1.BuildTrigger updateBuildTrigger(
        com.google.cloudbuild.v1.UpdateBuildTriggerRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getUpdateBuildTriggerMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Runs a `BuildTrigger` at a particular source revision.
     * To run a regional or global trigger, use the POST request
     * that includes the location endpoint in the path (ex.
     * v1/projects/{projectId}/locations/{region}/triggers/{triggerId}:run). The
     * POST request that does not include the location endpoint in the path can
     * only be used when running global triggers.
     * </pre>
     */
    public com.google.longrunning.Operation runBuildTrigger(
        com.google.cloudbuild.v1.RunBuildTriggerRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getRunBuildTriggerMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * ReceiveGitHubDotComWebhook is called when the API receives a github.com
     * webhook.
     * </pre>
     */
    public com.google.protobuf.Empty receiveGitHubDotComWebhook(
        com.google.cloudbuild.v1.WebhookRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getReceiveGitHubDotComWebhookMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * ReceiveRegionalWebhook is called when the API receives a regional GitHub
     * webhook.
     * </pre>
     */
    public com.google.protobuf.Empty receiveRegionalWebhook(
        com.google.cloudbuild.v1.RegionalWebhookRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getReceiveRegionalWebhookMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * ReceiveWebhook is called when the API receives a GitHub webhook.
     * </pre>
     */
    public com.google.protobuf.Empty receiveWebhook(com.google.cloudbuild.v1.WebhookRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getReceiveWebhookMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * ReceiveTriggerWebhook [Experimental] is called when the API receives a
     * webhook request targeted at a specific trigger.
     * </pre>
     */
    public com.google.cloudbuild.v1.ReceiveTriggerWebhookResponse receiveTriggerWebhook(
        com.google.cloudbuild.v1.ReceiveTriggerWebhookRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getReceiveTriggerWebhookMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a new `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public com.google.longrunning.Operation createBitbucketServerConfig(
        com.google.cloudbuild.v1.CreateBitbucketServerConfigRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCreateBitbucketServerConfigMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates an existing `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public com.google.longrunning.Operation updateBitbucketServerConfig(
        com.google.cloudbuild.v1.UpdateBitbucketServerConfigRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getUpdateBitbucketServerConfigMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Retrieve a `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public com.google.cloudbuild.v1.BitbucketServerConfig getBitbucketServerConfig(
        com.google.cloudbuild.v1.GetBitbucketServerConfigRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetBitbucketServerConfigMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * List all `BitbucketServerConfigs` for a given project.
     * This API is experimental.
     * </pre>
     */
    public com.google.cloudbuild.v1.ListBitbucketServerConfigsResponse listBitbucketServerConfigs(
        com.google.cloudbuild.v1.ListBitbucketServerConfigsRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListBitbucketServerConfigsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Delete a `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public com.google.longrunning.Operation deleteBitbucketServerConfig(
        com.google.cloudbuild.v1.DeleteBitbucketServerConfigRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getDeleteBitbucketServerConfigMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * List all repositories for a given `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public com.google.cloudbuild.v1.ListBitbucketServerRepositoriesResponse
        listBitbucketServerRepositories(
            com.google.cloudbuild.v1.ListBitbucketServerRepositoriesRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListBitbucketServerRepositoriesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Remove a Bitbucket Server repository from a given
     * BitbucketServerConfig's connected repositories.
     * This API is experimental.
     * </pre>
     */
    public com.google.protobuf.Empty removeBitbucketServerConnectedRepository(
        com.google.cloudbuild.v1.RemoveBitbucketServerConnectedRepositoryRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getRemoveBitbucketServerConnectedRepositoryMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Batch connecting Bitbucket Server repositories to Cloud Build.
     * </pre>
     */
    public com.google.longrunning.Operation batchCreateBitbucketServerConnectedRepositories(
        com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getBatchCreateBitbucketServerConnectedRepositoriesMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Create an association between a GCP project and a GitHub Enterprise server.
     * </pre>
     */
    public com.google.longrunning.Operation createGitHubEnterpriseConfig(
        com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCreateGitHubEnterpriseConfigMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Update an association between a GCP project and a GitHub Enterprise server.
     * </pre>
     */
    public com.google.longrunning.Operation updateGitHubEnterpriseConfig(
        com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getUpdateGitHubEnterpriseConfigMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Retrieve a GitHubEnterpriseConfig.
     * </pre>
     */
    public com.google.cloudbuild.v1.GitHubEnterpriseConfig getGitHubEnterpriseConfig(
        com.google.cloudbuild.v1.GetGitHubEnterpriseConfigRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetGitHubEnterpriseConfigMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * List all GitHubEnterpriseConfigs for a given project.
     * </pre>
     */
    public com.google.cloudbuild.v1.ListGithubEnterpriseConfigsResponse listGitHubEnterpriseConfigs(
        com.google.cloudbuild.v1.ListGithubEnterpriseConfigsRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListGitHubEnterpriseConfigsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Delete an association between a GCP project and a GitHub Enterprise server.
     * </pre>
     */
    public com.google.longrunning.Operation deleteGitHubEnterpriseConfig(
        com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getDeleteGitHubEnterpriseConfigMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a `WorkerPool`.
     * </pre>
     */
    public com.google.longrunning.Operation createWorkerPool(
        com.google.cloudbuild.v1.CreateWorkerPoolRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCreateWorkerPoolMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details of a `WorkerPool`.
     * </pre>
     */
    public com.google.cloudbuild.v1.WorkerPool getWorkerPool(
        com.google.cloudbuild.v1.GetWorkerPoolRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetWorkerPoolMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a `WorkerPool`.
     * </pre>
     */
    public com.google.longrunning.Operation deleteWorkerPool(
        com.google.cloudbuild.v1.DeleteWorkerPoolRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getDeleteWorkerPoolMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a `WorkerPool`.
     * </pre>
     */
    public com.google.longrunning.Operation updateWorkerPool(
        com.google.cloudbuild.v1.UpdateWorkerPoolRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getUpdateWorkerPoolMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists `WorkerPool`s.
     * </pre>
     */
    public com.google.cloudbuild.v1.ListWorkerPoolsResponse listWorkerPools(
        com.google.cloudbuild.v1.ListWorkerPoolsRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListWorkerPoolsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns the `DefaultServiceAccount` used by the project.
     * </pre>
     */
    public com.google.cloudbuild.v1.DefaultServiceAccount getDefaultServiceAccount(
        com.google.cloudbuild.v1.GetDefaultServiceAccountRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetDefaultServiceAccountMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do limited synchronous rpc calls to service CloudBuild.
   *
   * <pre>
   * Creates and manages builds on Google Cloud Platform.
   * The main concept used by this API is a `Build`, which describes the location
   * of the source to build, how to build the source, and where to store the
   * built artifacts, if any.
   * A user can list previously-requested builds or get builds by their ID to
   * determine the status of the build.
   * </pre>
   */
  public static final class CloudBuildBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<CloudBuildBlockingStub> {
    private CloudBuildBlockingStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected CloudBuildBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new CloudBuildBlockingStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Starts a build with the specified configuration.
     * This method returns a long-running `Operation`, which includes the build
     * ID. Pass the build ID to `GetBuild` to determine the build status (such as
     * `SUCCESS` or `FAILURE`).
     * Note: This method only creates builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds`.
     * </pre>
     */
    public com.google.longrunning.Operation createBuild(
        com.google.cloudbuild.v1.CreateBuildRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreateBuildMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns information about a previously requested build.
     * The `Build` that is returned includes its status (such as `SUCCESS`,
     * `FAILURE`, or `WORKING`), and timing information.
     * Note: This method only gets builds in the "global" region when using
     * the legacy resource path projects/{project_id}/builds/{id}. For all
     * regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}`.
     * </pre>
     */
    public com.google.cloudbuild.v1.Build getBuild(
        com.google.cloudbuild.v1.GetBuildRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetBuildMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists previously requested builds.
     * Previously requested builds may still be in-progress, or may have finished
     * successfully or unsuccessfully.
     * Note: This method only lists builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds`.
     * </pre>
     */
    public com.google.cloudbuild.v1.ListBuildsResponse listBuilds(
        com.google.cloudbuild.v1.ListBuildsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListBuildsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Cancels a build in progress.
     * Note: This method only cancels builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds/{id}:cancel. For all
     * regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}:cancel`.
     * </pre>
     */
    public com.google.cloudbuild.v1.Build cancelBuild(
        com.google.cloudbuild.v1.CancelBuildRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCancelBuildMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a new build based on the specified build.
     * Note: This method only creates builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds/{id}:retry. For all
     * regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}:retry`.
     * This method creates a new build using the original build request, which may
     * or may not result in an identical build.
     * For triggered builds:
     * * Triggered builds resolve to a precise revision; therefore a retry of a
     * triggered build will result in a build that uses the same revision.
     * For non-triggered builds that specify `RepoSource`:
     * * If the original build built from the tip of a branch, the retried build
     * will build from the tip of that branch, which may not be the same revision
     * as the original build.
     * * If the original build specified a commit sha or revision ID, the retried
     * build will use the identical source.
     * For builds that specify `StorageSource`:
     * * If the original build pulled source from Cloud Storage without
     * specifying the generation of the object, the new build will use the current
     * object, which may be different from the original build source.
     * * If the original build pulled source from Cloud Storage and specified the
     * generation of the object, the new build will attempt to use the same
     * object, which may or may not be available depending on the bucket's
     * lifecycle management settings.
     * </pre>
     */
    public com.google.longrunning.Operation retryBuild(
        com.google.cloudbuild.v1.RetryBuildRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getRetryBuildMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Approves or rejects a pending build.
     * If approved, the returned long-running operation (LRO) will be analogous to
     * the LRO returned from a CreateBuild call.
     * If rejected, the returned LRO will be immediately done.
     * Note: This method only approves or rejects builds in the "global" region
     * when using the legacy resource path
     * projects/{project_id}/builds/{id}:approve. For all regions, use the
     * regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}:approve`.
     * </pre>
     */
    public com.google.longrunning.Operation approveBuild(
        com.google.cloudbuild.v1.ApproveBuildRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getApproveBuildMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a new `BuildTrigger`.
     * Note: This method only creates triggers in the "global" region when using
     * the legacy resource path projects/{project_id}/triggers. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers`.
     * </pre>
     */
    public com.google.cloudbuild.v1.BuildTrigger createBuildTrigger(
        com.google.cloudbuild.v1.CreateBuildTriggerRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreateBuildTriggerMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns information about a `BuildTrigger`.
     * Note: This method only gets triggers in the "global" region when using the
     * legacy resource path projects/{project_id}/triggers/{trigger_id}. For all
     * regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers/{trigger_id}`.
     * </pre>
     */
    public com.google.cloudbuild.v1.BuildTrigger getBuildTrigger(
        com.google.cloudbuild.v1.GetBuildTriggerRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetBuildTriggerMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists existing `BuildTrigger`s.
     * Note: This method only lists triggers in the "global" region when using the
     * legacy resource path projects/{project_id}/triggers. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers`.
     * </pre>
     */
    public com.google.cloudbuild.v1.ListBuildTriggersResponse listBuildTriggers(
        com.google.cloudbuild.v1.ListBuildTriggersRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListBuildTriggersMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a `BuildTrigger` by its project ID and trigger ID.
     * Note: This method only deletes triggers in the "global" region when using
     * the legacy resource path projects/{project_id}/triggers/{trigger_id}. For
     * all regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers/{trigger_id}`.
     * </pre>
     */
    public com.google.protobuf.Empty deleteBuildTrigger(
        com.google.cloudbuild.v1.DeleteBuildTriggerRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDeleteBuildTriggerMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a `BuildTrigger` by its project ID and trigger ID.
     * Note: This method only updates triggers in the "global" region when using
     * the legacy resource path projects/{project_id}/triggers/{trigger_id}. For
     * all regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers/{trigger_id}`.
     * </pre>
     */
    public com.google.cloudbuild.v1.BuildTrigger updateBuildTrigger(
        com.google.cloudbuild.v1.UpdateBuildTriggerRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateBuildTriggerMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Runs a `BuildTrigger` at a particular source revision.
     * To run a regional or global trigger, use the POST request
     * that includes the location endpoint in the path (ex.
     * v1/projects/{projectId}/locations/{region}/triggers/{triggerId}:run). The
     * POST request that does not include the location endpoint in the path can
     * only be used when running global triggers.
     * </pre>
     */
    public com.google.longrunning.Operation runBuildTrigger(
        com.google.cloudbuild.v1.RunBuildTriggerRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getRunBuildTriggerMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * ReceiveGitHubDotComWebhook is called when the API receives a github.com
     * webhook.
     * </pre>
     */
    public com.google.protobuf.Empty receiveGitHubDotComWebhook(
        com.google.cloudbuild.v1.WebhookRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getReceiveGitHubDotComWebhookMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * ReceiveRegionalWebhook is called when the API receives a regional GitHub
     * webhook.
     * </pre>
     */
    public com.google.protobuf.Empty receiveRegionalWebhook(
        com.google.cloudbuild.v1.RegionalWebhookRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getReceiveRegionalWebhookMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * ReceiveWebhook is called when the API receives a GitHub webhook.
     * </pre>
     */
    public com.google.protobuf.Empty receiveWebhook(
        com.google.cloudbuild.v1.WebhookRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getReceiveWebhookMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * ReceiveTriggerWebhook [Experimental] is called when the API receives a
     * webhook request targeted at a specific trigger.
     * </pre>
     */
    public com.google.cloudbuild.v1.ReceiveTriggerWebhookResponse receiveTriggerWebhook(
        com.google.cloudbuild.v1.ReceiveTriggerWebhookRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getReceiveTriggerWebhookMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a new `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public com.google.longrunning.Operation createBitbucketServerConfig(
        com.google.cloudbuild.v1.CreateBitbucketServerConfigRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreateBitbucketServerConfigMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates an existing `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public com.google.longrunning.Operation updateBitbucketServerConfig(
        com.google.cloudbuild.v1.UpdateBitbucketServerConfigRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateBitbucketServerConfigMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Retrieve a `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public com.google.cloudbuild.v1.BitbucketServerConfig getBitbucketServerConfig(
        com.google.cloudbuild.v1.GetBitbucketServerConfigRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetBitbucketServerConfigMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * List all `BitbucketServerConfigs` for a given project.
     * This API is experimental.
     * </pre>
     */
    public com.google.cloudbuild.v1.ListBitbucketServerConfigsResponse listBitbucketServerConfigs(
        com.google.cloudbuild.v1.ListBitbucketServerConfigsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListBitbucketServerConfigsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Delete a `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public com.google.longrunning.Operation deleteBitbucketServerConfig(
        com.google.cloudbuild.v1.DeleteBitbucketServerConfigRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDeleteBitbucketServerConfigMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * List all repositories for a given `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public com.google.cloudbuild.v1.ListBitbucketServerRepositoriesResponse
        listBitbucketServerRepositories(
            com.google.cloudbuild.v1.ListBitbucketServerRepositoriesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListBitbucketServerRepositoriesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Remove a Bitbucket Server repository from a given
     * BitbucketServerConfig's connected repositories.
     * This API is experimental.
     * </pre>
     */
    public com.google.protobuf.Empty removeBitbucketServerConnectedRepository(
        com.google.cloudbuild.v1.RemoveBitbucketServerConnectedRepositoryRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getRemoveBitbucketServerConnectedRepositoryMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Batch connecting Bitbucket Server repositories to Cloud Build.
     * </pre>
     */
    public com.google.longrunning.Operation batchCreateBitbucketServerConnectedRepositories(
        com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getBatchCreateBitbucketServerConnectedRepositoriesMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Create an association between a GCP project and a GitHub Enterprise server.
     * </pre>
     */
    public com.google.longrunning.Operation createGitHubEnterpriseConfig(
        com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreateGitHubEnterpriseConfigMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Update an association between a GCP project and a GitHub Enterprise server.
     * </pre>
     */
    public com.google.longrunning.Operation updateGitHubEnterpriseConfig(
        com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateGitHubEnterpriseConfigMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Retrieve a GitHubEnterpriseConfig.
     * </pre>
     */
    public com.google.cloudbuild.v1.GitHubEnterpriseConfig getGitHubEnterpriseConfig(
        com.google.cloudbuild.v1.GetGitHubEnterpriseConfigRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetGitHubEnterpriseConfigMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * List all GitHubEnterpriseConfigs for a given project.
     * </pre>
     */
    public com.google.cloudbuild.v1.ListGithubEnterpriseConfigsResponse listGitHubEnterpriseConfigs(
        com.google.cloudbuild.v1.ListGithubEnterpriseConfigsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListGitHubEnterpriseConfigsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Delete an association between a GCP project and a GitHub Enterprise server.
     * </pre>
     */
    public com.google.longrunning.Operation deleteGitHubEnterpriseConfig(
        com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDeleteGitHubEnterpriseConfigMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a `WorkerPool`.
     * </pre>
     */
    public com.google.longrunning.Operation createWorkerPool(
        com.google.cloudbuild.v1.CreateWorkerPoolRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreateWorkerPoolMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details of a `WorkerPool`.
     * </pre>
     */
    public com.google.cloudbuild.v1.WorkerPool getWorkerPool(
        com.google.cloudbuild.v1.GetWorkerPoolRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetWorkerPoolMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a `WorkerPool`.
     * </pre>
     */
    public com.google.longrunning.Operation deleteWorkerPool(
        com.google.cloudbuild.v1.DeleteWorkerPoolRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDeleteWorkerPoolMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a `WorkerPool`.
     * </pre>
     */
    public com.google.longrunning.Operation updateWorkerPool(
        com.google.cloudbuild.v1.UpdateWorkerPoolRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateWorkerPoolMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists `WorkerPool`s.
     * </pre>
     */
    public com.google.cloudbuild.v1.ListWorkerPoolsResponse listWorkerPools(
        com.google.cloudbuild.v1.ListWorkerPoolsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListWorkerPoolsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Returns the `DefaultServiceAccount` used by the project.
     * </pre>
     */
    public com.google.cloudbuild.v1.DefaultServiceAccount getDefaultServiceAccount(
        com.google.cloudbuild.v1.GetDefaultServiceAccountRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetDefaultServiceAccountMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service CloudBuild.
   *
   * <pre>
   * Creates and manages builds on Google Cloud Platform.
   * The main concept used by this API is a `Build`, which describes the location
   * of the source to build, how to build the source, and where to store the
   * built artifacts, if any.
   * A user can list previously-requested builds or get builds by their ID to
   * determine the status of the build.
   * </pre>
   */
  public static final class CloudBuildFutureStub
      extends io.grpc.stub.AbstractFutureStub<CloudBuildFutureStub> {
    private CloudBuildFutureStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected CloudBuildFutureStub build(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new CloudBuildFutureStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Starts a build with the specified configuration.
     * This method returns a long-running `Operation`, which includes the build
     * ID. Pass the build ID to `GetBuild` to determine the build status (such as
     * `SUCCESS` or `FAILURE`).
     * Note: This method only creates builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds`.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        createBuild(com.google.cloudbuild.v1.CreateBuildRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreateBuildMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Returns information about a previously requested build.
     * The `Build` that is returned includes its status (such as `SUCCESS`,
     * `FAILURE`, or `WORKING`), and timing information.
     * Note: This method only gets builds in the "global" region when using
     * the legacy resource path projects/{project_id}/builds/{id}. For all
     * regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}`.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.cloudbuild.v1.Build>
        getBuild(com.google.cloudbuild.v1.GetBuildRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetBuildMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists previously requested builds.
     * Previously requested builds may still be in-progress, or may have finished
     * successfully or unsuccessfully.
     * Note: This method only lists builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds`.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloudbuild.v1.ListBuildsResponse>
        listBuilds(com.google.cloudbuild.v1.ListBuildsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListBuildsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Cancels a build in progress.
     * Note: This method only cancels builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds/{id}:cancel. For all
     * regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}:cancel`.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.cloudbuild.v1.Build>
        cancelBuild(com.google.cloudbuild.v1.CancelBuildRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCancelBuildMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a new build based on the specified build.
     * Note: This method only creates builds in the "global" region when using the
     * legacy resource path projects/{project_id}/builds/{id}:retry. For all
     * regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}:retry`.
     * This method creates a new build using the original build request, which may
     * or may not result in an identical build.
     * For triggered builds:
     * * Triggered builds resolve to a precise revision; therefore a retry of a
     * triggered build will result in a build that uses the same revision.
     * For non-triggered builds that specify `RepoSource`:
     * * If the original build built from the tip of a branch, the retried build
     * will build from the tip of that branch, which may not be the same revision
     * as the original build.
     * * If the original build specified a commit sha or revision ID, the retried
     * build will use the identical source.
     * For builds that specify `StorageSource`:
     * * If the original build pulled source from Cloud Storage without
     * specifying the generation of the object, the new build will use the current
     * object, which may be different from the original build source.
     * * If the original build pulled source from Cloud Storage and specified the
     * generation of the object, the new build will attempt to use the same
     * object, which may or may not be available depending on the bucket's
     * lifecycle management settings.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        retryBuild(com.google.cloudbuild.v1.RetryBuildRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getRetryBuildMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Approves or rejects a pending build.
     * If approved, the returned long-running operation (LRO) will be analogous to
     * the LRO returned from a CreateBuild call.
     * If rejected, the returned LRO will be immediately done.
     * Note: This method only approves or rejects builds in the "global" region
     * when using the legacy resource path
     * projects/{project_id}/builds/{id}:approve. For all regions, use the
     * regional resource path:
     * `projects/{project_id}/locations/{location}/builds/{id}:approve`.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        approveBuild(com.google.cloudbuild.v1.ApproveBuildRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getApproveBuildMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a new `BuildTrigger`.
     * Note: This method only creates triggers in the "global" region when using
     * the legacy resource path projects/{project_id}/triggers. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers`.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.cloudbuild.v1.BuildTrigger>
        createBuildTrigger(com.google.cloudbuild.v1.CreateBuildTriggerRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreateBuildTriggerMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Returns information about a `BuildTrigger`.
     * Note: This method only gets triggers in the "global" region when using the
     * legacy resource path projects/{project_id}/triggers/{trigger_id}. For all
     * regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers/{trigger_id}`.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.cloudbuild.v1.BuildTrigger>
        getBuildTrigger(com.google.cloudbuild.v1.GetBuildTriggerRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetBuildTriggerMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists existing `BuildTrigger`s.
     * Note: This method only lists triggers in the "global" region when using the
     * legacy resource path projects/{project_id}/triggers. For all regions,
     * use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers`.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloudbuild.v1.ListBuildTriggersResponse>
        listBuildTriggers(com.google.cloudbuild.v1.ListBuildTriggersRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListBuildTriggersMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a `BuildTrigger` by its project ID and trigger ID.
     * Note: This method only deletes triggers in the "global" region when using
     * the legacy resource path projects/{project_id}/triggers/{trigger_id}. For
     * all regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers/{trigger_id}`.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.protobuf.Empty>
        deleteBuildTrigger(com.google.cloudbuild.v1.DeleteBuildTriggerRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDeleteBuildTriggerMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a `BuildTrigger` by its project ID and trigger ID.
     * Note: This method only updates triggers in the "global" region when using
     * the legacy resource path projects/{project_id}/triggers/{trigger_id}. For
     * all regions, use the regional resource path:
     * `projects/{project_id}/locations/{location}/triggers/{trigger_id}`.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.cloudbuild.v1.BuildTrigger>
        updateBuildTrigger(com.google.cloudbuild.v1.UpdateBuildTriggerRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateBuildTriggerMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Runs a `BuildTrigger` at a particular source revision.
     * To run a regional or global trigger, use the POST request
     * that includes the location endpoint in the path (ex.
     * v1/projects/{projectId}/locations/{region}/triggers/{triggerId}:run). The
     * POST request that does not include the location endpoint in the path can
     * only be used when running global triggers.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        runBuildTrigger(com.google.cloudbuild.v1.RunBuildTriggerRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getRunBuildTriggerMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * ReceiveGitHubDotComWebhook is called when the API receives a github.com
     * webhook.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.protobuf.Empty>
        receiveGitHubDotComWebhook(com.google.cloudbuild.v1.WebhookRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getReceiveGitHubDotComWebhookMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * ReceiveRegionalWebhook is called when the API receives a regional GitHub
     * webhook.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.protobuf.Empty>
        receiveRegionalWebhook(com.google.cloudbuild.v1.RegionalWebhookRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getReceiveRegionalWebhookMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * ReceiveWebhook is called when the API receives a GitHub webhook.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.protobuf.Empty>
        receiveWebhook(com.google.cloudbuild.v1.WebhookRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getReceiveWebhookMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * ReceiveTriggerWebhook [Experimental] is called when the API receives a
     * webhook request targeted at a specific trigger.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloudbuild.v1.ReceiveTriggerWebhookResponse>
        receiveTriggerWebhook(com.google.cloudbuild.v1.ReceiveTriggerWebhookRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getReceiveTriggerWebhookMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a new `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        createBitbucketServerConfig(
            com.google.cloudbuild.v1.CreateBitbucketServerConfigRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreateBitbucketServerConfigMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Updates an existing `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        updateBitbucketServerConfig(
            com.google.cloudbuild.v1.UpdateBitbucketServerConfigRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateBitbucketServerConfigMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Retrieve a `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloudbuild.v1.BitbucketServerConfig>
        getBitbucketServerConfig(com.google.cloudbuild.v1.GetBitbucketServerConfigRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetBitbucketServerConfigMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * List all `BitbucketServerConfigs` for a given project.
     * This API is experimental.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloudbuild.v1.ListBitbucketServerConfigsResponse>
        listBitbucketServerConfigs(
            com.google.cloudbuild.v1.ListBitbucketServerConfigsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListBitbucketServerConfigsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Delete a `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        deleteBitbucketServerConfig(
            com.google.cloudbuild.v1.DeleteBitbucketServerConfigRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDeleteBitbucketServerConfigMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * List all repositories for a given `BitbucketServerConfig`.
     * This API is experimental.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloudbuild.v1.ListBitbucketServerRepositoriesResponse>
        listBitbucketServerRepositories(
            com.google.cloudbuild.v1.ListBitbucketServerRepositoriesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListBitbucketServerRepositoriesMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Remove a Bitbucket Server repository from a given
     * BitbucketServerConfig's connected repositories.
     * This API is experimental.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.protobuf.Empty>
        removeBitbucketServerConnectedRepository(
            com.google.cloudbuild.v1.RemoveBitbucketServerConnectedRepositoryRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(getRemoveBitbucketServerConnectedRepositoryMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Batch connecting Bitbucket Server repositories to Cloud Build.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        batchCreateBitbucketServerConnectedRepositories(
            com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesRequest
                request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(
                  getBatchCreateBitbucketServerConnectedRepositoriesMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Create an association between a GCP project and a GitHub Enterprise server.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        createGitHubEnterpriseConfig(
            com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreateGitHubEnterpriseConfigMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Update an association between a GCP project and a GitHub Enterprise server.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        updateGitHubEnterpriseConfig(
            com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateGitHubEnterpriseConfigMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Retrieve a GitHubEnterpriseConfig.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloudbuild.v1.GitHubEnterpriseConfig>
        getGitHubEnterpriseConfig(
            com.google.cloudbuild.v1.GetGitHubEnterpriseConfigRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetGitHubEnterpriseConfigMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * List all GitHubEnterpriseConfigs for a given project.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloudbuild.v1.ListGithubEnterpriseConfigsResponse>
        listGitHubEnterpriseConfigs(
            com.google.cloudbuild.v1.ListGithubEnterpriseConfigsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListGitHubEnterpriseConfigsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Delete an association between a GCP project and a GitHub Enterprise server.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        deleteGitHubEnterpriseConfig(
            com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDeleteGitHubEnterpriseConfigMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Creates a `WorkerPool`.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        createWorkerPool(com.google.cloudbuild.v1.CreateWorkerPoolRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreateWorkerPoolMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Returns details of a `WorkerPool`.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.cloudbuild.v1.WorkerPool>
        getWorkerPool(com.google.cloudbuild.v1.GetWorkerPoolRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetWorkerPoolMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes a `WorkerPool`.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        deleteWorkerPool(com.google.cloudbuild.v1.DeleteWorkerPoolRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDeleteWorkerPoolMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Updates a `WorkerPool`.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        updateWorkerPool(com.google.cloudbuild.v1.UpdateWorkerPoolRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateWorkerPoolMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists `WorkerPool`s.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloudbuild.v1.ListWorkerPoolsResponse>
        listWorkerPools(com.google.cloudbuild.v1.ListWorkerPoolsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListWorkerPoolsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Returns the `DefaultServiceAccount` used by the project.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloudbuild.v1.DefaultServiceAccount>
        getDefaultServiceAccount(com.google.cloudbuild.v1.GetDefaultServiceAccountRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetDefaultServiceAccountMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_CREATE_BUILD = 0;
  private static final int METHODID_GET_BUILD = 1;
  private static final int METHODID_LIST_BUILDS = 2;
  private static final int METHODID_CANCEL_BUILD = 3;
  private static final int METHODID_RETRY_BUILD = 4;
  private static final int METHODID_APPROVE_BUILD = 5;
  private static final int METHODID_CREATE_BUILD_TRIGGER = 6;
  private static final int METHODID_GET_BUILD_TRIGGER = 7;
  private static final int METHODID_LIST_BUILD_TRIGGERS = 8;
  private static final int METHODID_DELETE_BUILD_TRIGGER = 9;
  private static final int METHODID_UPDATE_BUILD_TRIGGER = 10;
  private static final int METHODID_RUN_BUILD_TRIGGER = 11;
  private static final int METHODID_RECEIVE_GIT_HUB_DOT_COM_WEBHOOK = 12;
  private static final int METHODID_RECEIVE_REGIONAL_WEBHOOK = 13;
  private static final int METHODID_RECEIVE_WEBHOOK = 14;
  private static final int METHODID_RECEIVE_TRIGGER_WEBHOOK = 15;
  private static final int METHODID_CREATE_BITBUCKET_SERVER_CONFIG = 16;
  private static final int METHODID_UPDATE_BITBUCKET_SERVER_CONFIG = 17;
  private static final int METHODID_GET_BITBUCKET_SERVER_CONFIG = 18;
  private static final int METHODID_LIST_BITBUCKET_SERVER_CONFIGS = 19;
  private static final int METHODID_DELETE_BITBUCKET_SERVER_CONFIG = 20;
  private static final int METHODID_LIST_BITBUCKET_SERVER_REPOSITORIES = 21;
  private static final int METHODID_REMOVE_BITBUCKET_SERVER_CONNECTED_REPOSITORY = 22;
  private static final int METHODID_BATCH_CREATE_BITBUCKET_SERVER_CONNECTED_REPOSITORIES = 23;
  private static final int METHODID_CREATE_GIT_HUB_ENTERPRISE_CONFIG = 24;
  private static final int METHODID_UPDATE_GIT_HUB_ENTERPRISE_CONFIG = 25;
  private static final int METHODID_GET_GIT_HUB_ENTERPRISE_CONFIG = 26;
  private static final int METHODID_LIST_GIT_HUB_ENTERPRISE_CONFIGS = 27;
  private static final int METHODID_DELETE_GIT_HUB_ENTERPRISE_CONFIG = 28;
  private static final int METHODID_CREATE_WORKER_POOL = 29;
  private static final int METHODID_GET_WORKER_POOL = 30;
  private static final int METHODID_DELETE_WORKER_POOL = 31;
  private static final int METHODID_UPDATE_WORKER_POOL = 32;
  private static final int METHODID_LIST_WORKER_POOLS = 33;
  private static final int METHODID_GET_DEFAULT_SERVICE_ACCOUNT = 34;

  private static final class MethodHandlers<Req, Resp>
      implements io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
          io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
          io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
          io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_CREATE_BUILD:
          serviceImpl.createBuild(
              (com.google.cloudbuild.v1.CreateBuildRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_GET_BUILD:
          serviceImpl.getBuild(
              (com.google.cloudbuild.v1.GetBuildRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.Build>) responseObserver);
          break;
        case METHODID_LIST_BUILDS:
          serviceImpl.listBuilds(
              (com.google.cloudbuild.v1.ListBuildsRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.ListBuildsResponse>)
                  responseObserver);
          break;
        case METHODID_CANCEL_BUILD:
          serviceImpl.cancelBuild(
              (com.google.cloudbuild.v1.CancelBuildRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.Build>) responseObserver);
          break;
        case METHODID_RETRY_BUILD:
          serviceImpl.retryBuild(
              (com.google.cloudbuild.v1.RetryBuildRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_APPROVE_BUILD:
          serviceImpl.approveBuild(
              (com.google.cloudbuild.v1.ApproveBuildRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_CREATE_BUILD_TRIGGER:
          serviceImpl.createBuildTrigger(
              (com.google.cloudbuild.v1.CreateBuildTriggerRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.BuildTrigger>)
                  responseObserver);
          break;
        case METHODID_GET_BUILD_TRIGGER:
          serviceImpl.getBuildTrigger(
              (com.google.cloudbuild.v1.GetBuildTriggerRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.BuildTrigger>)
                  responseObserver);
          break;
        case METHODID_LIST_BUILD_TRIGGERS:
          serviceImpl.listBuildTriggers(
              (com.google.cloudbuild.v1.ListBuildTriggersRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.ListBuildTriggersResponse>)
                  responseObserver);
          break;
        case METHODID_DELETE_BUILD_TRIGGER:
          serviceImpl.deleteBuildTrigger(
              (com.google.cloudbuild.v1.DeleteBuildTriggerRequest) request,
              (io.grpc.stub.StreamObserver<com.google.protobuf.Empty>) responseObserver);
          break;
        case METHODID_UPDATE_BUILD_TRIGGER:
          serviceImpl.updateBuildTrigger(
              (com.google.cloudbuild.v1.UpdateBuildTriggerRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.BuildTrigger>)
                  responseObserver);
          break;
        case METHODID_RUN_BUILD_TRIGGER:
          serviceImpl.runBuildTrigger(
              (com.google.cloudbuild.v1.RunBuildTriggerRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_RECEIVE_GIT_HUB_DOT_COM_WEBHOOK:
          serviceImpl.receiveGitHubDotComWebhook(
              (com.google.cloudbuild.v1.WebhookRequest) request,
              (io.grpc.stub.StreamObserver<com.google.protobuf.Empty>) responseObserver);
          break;
        case METHODID_RECEIVE_REGIONAL_WEBHOOK:
          serviceImpl.receiveRegionalWebhook(
              (com.google.cloudbuild.v1.RegionalWebhookRequest) request,
              (io.grpc.stub.StreamObserver<com.google.protobuf.Empty>) responseObserver);
          break;
        case METHODID_RECEIVE_WEBHOOK:
          serviceImpl.receiveWebhook(
              (com.google.cloudbuild.v1.WebhookRequest) request,
              (io.grpc.stub.StreamObserver<com.google.protobuf.Empty>) responseObserver);
          break;
        case METHODID_RECEIVE_TRIGGER_WEBHOOK:
          serviceImpl.receiveTriggerWebhook(
              (com.google.cloudbuild.v1.ReceiveTriggerWebhookRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.ReceiveTriggerWebhookResponse>)
                  responseObserver);
          break;
        case METHODID_CREATE_BITBUCKET_SERVER_CONFIG:
          serviceImpl.createBitbucketServerConfig(
              (com.google.cloudbuild.v1.CreateBitbucketServerConfigRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_UPDATE_BITBUCKET_SERVER_CONFIG:
          serviceImpl.updateBitbucketServerConfig(
              (com.google.cloudbuild.v1.UpdateBitbucketServerConfigRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_GET_BITBUCKET_SERVER_CONFIG:
          serviceImpl.getBitbucketServerConfig(
              (com.google.cloudbuild.v1.GetBitbucketServerConfigRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.BitbucketServerConfig>)
                  responseObserver);
          break;
        case METHODID_LIST_BITBUCKET_SERVER_CONFIGS:
          serviceImpl.listBitbucketServerConfigs(
              (com.google.cloudbuild.v1.ListBitbucketServerConfigsRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloudbuild.v1.ListBitbucketServerConfigsResponse>)
                  responseObserver);
          break;
        case METHODID_DELETE_BITBUCKET_SERVER_CONFIG:
          serviceImpl.deleteBitbucketServerConfig(
              (com.google.cloudbuild.v1.DeleteBitbucketServerConfigRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_LIST_BITBUCKET_SERVER_REPOSITORIES:
          serviceImpl.listBitbucketServerRepositories(
              (com.google.cloudbuild.v1.ListBitbucketServerRepositoriesRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloudbuild.v1.ListBitbucketServerRepositoriesResponse>)
                  responseObserver);
          break;
        case METHODID_REMOVE_BITBUCKET_SERVER_CONNECTED_REPOSITORY:
          serviceImpl.removeBitbucketServerConnectedRepository(
              (com.google.cloudbuild.v1.RemoveBitbucketServerConnectedRepositoryRequest) request,
              (io.grpc.stub.StreamObserver<com.google.protobuf.Empty>) responseObserver);
          break;
        case METHODID_BATCH_CREATE_BITBUCKET_SERVER_CONNECTED_REPOSITORIES:
          serviceImpl.batchCreateBitbucketServerConnectedRepositories(
              (com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesRequest)
                  request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_CREATE_GIT_HUB_ENTERPRISE_CONFIG:
          serviceImpl.createGitHubEnterpriseConfig(
              (com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_UPDATE_GIT_HUB_ENTERPRISE_CONFIG:
          serviceImpl.updateGitHubEnterpriseConfig(
              (com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_GET_GIT_HUB_ENTERPRISE_CONFIG:
          serviceImpl.getGitHubEnterpriseConfig(
              (com.google.cloudbuild.v1.GetGitHubEnterpriseConfigRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.GitHubEnterpriseConfig>)
                  responseObserver);
          break;
        case METHODID_LIST_GIT_HUB_ENTERPRISE_CONFIGS:
          serviceImpl.listGitHubEnterpriseConfigs(
              (com.google.cloudbuild.v1.ListGithubEnterpriseConfigsRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloudbuild.v1.ListGithubEnterpriseConfigsResponse>)
                  responseObserver);
          break;
        case METHODID_DELETE_GIT_HUB_ENTERPRISE_CONFIG:
          serviceImpl.deleteGitHubEnterpriseConfig(
              (com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_CREATE_WORKER_POOL:
          serviceImpl.createWorkerPool(
              (com.google.cloudbuild.v1.CreateWorkerPoolRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_GET_WORKER_POOL:
          serviceImpl.getWorkerPool(
              (com.google.cloudbuild.v1.GetWorkerPoolRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.WorkerPool>) responseObserver);
          break;
        case METHODID_DELETE_WORKER_POOL:
          serviceImpl.deleteWorkerPool(
              (com.google.cloudbuild.v1.DeleteWorkerPoolRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_UPDATE_WORKER_POOL:
          serviceImpl.updateWorkerPool(
              (com.google.cloudbuild.v1.UpdateWorkerPoolRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_LIST_WORKER_POOLS:
          serviceImpl.listWorkerPools(
              (com.google.cloudbuild.v1.ListWorkerPoolsRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.ListWorkerPoolsResponse>)
                  responseObserver);
          break;
        case METHODID_GET_DEFAULT_SERVICE_ACCOUNT:
          serviceImpl.getDefaultServiceAccount(
              (com.google.cloudbuild.v1.GetDefaultServiceAccountRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloudbuild.v1.DefaultServiceAccount>)
                  responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
            getCreateBuildMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.CreateBuildRequest, com.google.longrunning.Operation>(
                    service, METHODID_CREATE_BUILD)))
        .addMethod(
            getGetBuildMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.GetBuildRequest, com.google.cloudbuild.v1.Build>(
                    service, METHODID_GET_BUILD)))
        .addMethod(
            getListBuildsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.ListBuildsRequest,
                    com.google.cloudbuild.v1.ListBuildsResponse>(service, METHODID_LIST_BUILDS)))
        .addMethod(
            getCancelBuildMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.CancelBuildRequest, com.google.cloudbuild.v1.Build>(
                    service, METHODID_CANCEL_BUILD)))
        .addMethod(
            getRetryBuildMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.RetryBuildRequest, com.google.longrunning.Operation>(
                    service, METHODID_RETRY_BUILD)))
        .addMethod(
            getApproveBuildMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.ApproveBuildRequest, com.google.longrunning.Operation>(
                    service, METHODID_APPROVE_BUILD)))
        .addMethod(
            getCreateBuildTriggerMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.CreateBuildTriggerRequest,
                    com.google.cloudbuild.v1.BuildTrigger>(service, METHODID_CREATE_BUILD_TRIGGER)))
        .addMethod(
            getGetBuildTriggerMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.GetBuildTriggerRequest,
                    com.google.cloudbuild.v1.BuildTrigger>(service, METHODID_GET_BUILD_TRIGGER)))
        .addMethod(
            getListBuildTriggersMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.ListBuildTriggersRequest,
                    com.google.cloudbuild.v1.ListBuildTriggersResponse>(
                    service, METHODID_LIST_BUILD_TRIGGERS)))
        .addMethod(
            getDeleteBuildTriggerMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.DeleteBuildTriggerRequest, com.google.protobuf.Empty>(
                    service, METHODID_DELETE_BUILD_TRIGGER)))
        .addMethod(
            getUpdateBuildTriggerMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.UpdateBuildTriggerRequest,
                    com.google.cloudbuild.v1.BuildTrigger>(service, METHODID_UPDATE_BUILD_TRIGGER)))
        .addMethod(
            getRunBuildTriggerMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.RunBuildTriggerRequest,
                    com.google.longrunning.Operation>(service, METHODID_RUN_BUILD_TRIGGER)))
        .addMethod(
            getReceiveGitHubDotComWebhookMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.WebhookRequest, com.google.protobuf.Empty>(
                    service, METHODID_RECEIVE_GIT_HUB_DOT_COM_WEBHOOK)))
        .addMethod(
            getReceiveRegionalWebhookMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.RegionalWebhookRequest, com.google.protobuf.Empty>(
                    service, METHODID_RECEIVE_REGIONAL_WEBHOOK)))
        .addMethod(
            getReceiveWebhookMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.WebhookRequest, com.google.protobuf.Empty>(
                    service, METHODID_RECEIVE_WEBHOOK)))
        .addMethod(
            getReceiveTriggerWebhookMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.ReceiveTriggerWebhookRequest,
                    com.google.cloudbuild.v1.ReceiveTriggerWebhookResponse>(
                    service, METHODID_RECEIVE_TRIGGER_WEBHOOK)))
        .addMethod(
            getCreateBitbucketServerConfigMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.CreateBitbucketServerConfigRequest,
                    com.google.longrunning.Operation>(
                    service, METHODID_CREATE_BITBUCKET_SERVER_CONFIG)))
        .addMethod(
            getUpdateBitbucketServerConfigMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.UpdateBitbucketServerConfigRequest,
                    com.google.longrunning.Operation>(
                    service, METHODID_UPDATE_BITBUCKET_SERVER_CONFIG)))
        .addMethod(
            getGetBitbucketServerConfigMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.GetBitbucketServerConfigRequest,
                    com.google.cloudbuild.v1.BitbucketServerConfig>(
                    service, METHODID_GET_BITBUCKET_SERVER_CONFIG)))
        .addMethod(
            getListBitbucketServerConfigsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.ListBitbucketServerConfigsRequest,
                    com.google.cloudbuild.v1.ListBitbucketServerConfigsResponse>(
                    service, METHODID_LIST_BITBUCKET_SERVER_CONFIGS)))
        .addMethod(
            getDeleteBitbucketServerConfigMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.DeleteBitbucketServerConfigRequest,
                    com.google.longrunning.Operation>(
                    service, METHODID_DELETE_BITBUCKET_SERVER_CONFIG)))
        .addMethod(
            getListBitbucketServerRepositoriesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.ListBitbucketServerRepositoriesRequest,
                    com.google.cloudbuild.v1.ListBitbucketServerRepositoriesResponse>(
                    service, METHODID_LIST_BITBUCKET_SERVER_REPOSITORIES)))
        .addMethod(
            getRemoveBitbucketServerConnectedRepositoryMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.RemoveBitbucketServerConnectedRepositoryRequest,
                    com.google.protobuf.Empty>(
                    service, METHODID_REMOVE_BITBUCKET_SERVER_CONNECTED_REPOSITORY)))
        .addMethod(
            getBatchCreateBitbucketServerConnectedRepositoriesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.BatchCreateBitbucketServerConnectedRepositoriesRequest,
                    com.google.longrunning.Operation>(
                    service, METHODID_BATCH_CREATE_BITBUCKET_SERVER_CONNECTED_REPOSITORIES)))
        .addMethod(
            getCreateGitHubEnterpriseConfigMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.CreateGitHubEnterpriseConfigRequest,
                    com.google.longrunning.Operation>(
                    service, METHODID_CREATE_GIT_HUB_ENTERPRISE_CONFIG)))
        .addMethod(
            getUpdateGitHubEnterpriseConfigMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.UpdateGitHubEnterpriseConfigRequest,
                    com.google.longrunning.Operation>(
                    service, METHODID_UPDATE_GIT_HUB_ENTERPRISE_CONFIG)))
        .addMethod(
            getGetGitHubEnterpriseConfigMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.GetGitHubEnterpriseConfigRequest,
                    com.google.cloudbuild.v1.GitHubEnterpriseConfig>(
                    service, METHODID_GET_GIT_HUB_ENTERPRISE_CONFIG)))
        .addMethod(
            getListGitHubEnterpriseConfigsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.ListGithubEnterpriseConfigsRequest,
                    com.google.cloudbuild.v1.ListGithubEnterpriseConfigsResponse>(
                    service, METHODID_LIST_GIT_HUB_ENTERPRISE_CONFIGS)))
        .addMethod(
            getDeleteGitHubEnterpriseConfigMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.DeleteGitHubEnterpriseConfigRequest,
                    com.google.longrunning.Operation>(
                    service, METHODID_DELETE_GIT_HUB_ENTERPRISE_CONFIG)))
        .addMethod(
            getCreateWorkerPoolMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.CreateWorkerPoolRequest,
                    com.google.longrunning.Operation>(service, METHODID_CREATE_WORKER_POOL)))
        .addMethod(
            getGetWorkerPoolMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.GetWorkerPoolRequest,
                    com.google.cloudbuild.v1.WorkerPool>(service, METHODID_GET_WORKER_POOL)))
        .addMethod(
            getDeleteWorkerPoolMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.DeleteWorkerPoolRequest,
                    com.google.longrunning.Operation>(service, METHODID_DELETE_WORKER_POOL)))
        .addMethod(
            getUpdateWorkerPoolMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.UpdateWorkerPoolRequest,
                    com.google.longrunning.Operation>(service, METHODID_UPDATE_WORKER_POOL)))
        .addMethod(
            getListWorkerPoolsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.ListWorkerPoolsRequest,
                    com.google.cloudbuild.v1.ListWorkerPoolsResponse>(
                    service, METHODID_LIST_WORKER_POOLS)))
        .addMethod(
            getGetDefaultServiceAccountMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloudbuild.v1.GetDefaultServiceAccountRequest,
                    com.google.cloudbuild.v1.DefaultServiceAccount>(
                    service, METHODID_GET_DEFAULT_SERVICE_ACCOUNT)))
        .build();
  }

  private abstract static class CloudBuildBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier,
          io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    CloudBuildBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.google.cloudbuild.v1.Cloudbuild.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("CloudBuild");
    }
  }

  private static final class CloudBuildFileDescriptorSupplier
      extends CloudBuildBaseDescriptorSupplier {
    CloudBuildFileDescriptorSupplier() {}
  }

  private static final class CloudBuildMethodDescriptorSupplier
      extends CloudBuildBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    CloudBuildMethodDescriptorSupplier(java.lang.String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (CloudBuildGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor =
              result =
                  io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
                      .setSchemaDescriptor(new CloudBuildFileDescriptorSupplier())
                      .addMethod(getCreateBuildMethod())
                      .addMethod(getGetBuildMethod())
                      .addMethod(getListBuildsMethod())
                      .addMethod(getCancelBuildMethod())
                      .addMethod(getRetryBuildMethod())
                      .addMethod(getApproveBuildMethod())
                      .addMethod(getCreateBuildTriggerMethod())
                      .addMethod(getGetBuildTriggerMethod())
                      .addMethod(getListBuildTriggersMethod())
                      .addMethod(getDeleteBuildTriggerMethod())
                      .addMethod(getUpdateBuildTriggerMethod())
                      .addMethod(getRunBuildTriggerMethod())
                      .addMethod(getReceiveGitHubDotComWebhookMethod())
                      .addMethod(getReceiveRegionalWebhookMethod())
                      .addMethod(getReceiveWebhookMethod())
                      .addMethod(getReceiveTriggerWebhookMethod())
                      .addMethod(getCreateBitbucketServerConfigMethod())
                      .addMethod(getUpdateBitbucketServerConfigMethod())
                      .addMethod(getGetBitbucketServerConfigMethod())
                      .addMethod(getListBitbucketServerConfigsMethod())
                      .addMethod(getDeleteBitbucketServerConfigMethod())
                      .addMethod(getListBitbucketServerRepositoriesMethod())
                      .addMethod(getRemoveBitbucketServerConnectedRepositoryMethod())
                      .addMethod(getBatchCreateBitbucketServerConnectedRepositoriesMethod())
                      .addMethod(getCreateGitHubEnterpriseConfigMethod())
                      .addMethod(getUpdateGitHubEnterpriseConfigMethod())
                      .addMethod(getGetGitHubEnterpriseConfigMethod())
                      .addMethod(getListGitHubEnterpriseConfigsMethod())
                      .addMethod(getDeleteGitHubEnterpriseConfigMethod())
                      .addMethod(getCreateWorkerPoolMethod())
                      .addMethod(getGetWorkerPoolMethod())
                      .addMethod(getDeleteWorkerPoolMethod())
                      .addMethod(getUpdateWorkerPoolMethod())
                      .addMethod(getListWorkerPoolsMethod())
                      .addMethod(getGetDefaultServiceAccountMethod())
                      .build();
        }
      }
    }
    return result;
  }
}
