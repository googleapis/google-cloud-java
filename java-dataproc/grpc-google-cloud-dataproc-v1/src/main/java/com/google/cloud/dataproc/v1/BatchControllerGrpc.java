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
package com.google.cloud.dataproc.v1;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 *
 *
 * <pre>
 * The BatchController provides methods to manage batch workloads.
 * </pre>
 */
@io.grpc.stub.annotations.GrpcGenerated
public final class BatchControllerGrpc {

  private BatchControllerGrpc() {}

  public static final java.lang.String SERVICE_NAME = "google.cloud.dataproc.v1.BatchController";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.CreateBatchRequest, com.google.longrunning.Operation>
      getCreateBatchMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreateBatch",
      requestType = com.google.cloud.dataproc.v1.CreateBatchRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.CreateBatchRequest, com.google.longrunning.Operation>
      getCreateBatchMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.CreateBatchRequest, com.google.longrunning.Operation>
        getCreateBatchMethod;
    if ((getCreateBatchMethod = BatchControllerGrpc.getCreateBatchMethod) == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getCreateBatchMethod = BatchControllerGrpc.getCreateBatchMethod) == null) {
          BatchControllerGrpc.getCreateBatchMethod =
              getCreateBatchMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.CreateBatchRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CreateBatch"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.CreateBatchRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier("CreateBatch"))
                      .build();
        }
      }
    }
    return getCreateBatchMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.GetBatchRequest, com.google.cloud.dataproc.v1.Batch>
      getGetBatchMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetBatch",
      requestType = com.google.cloud.dataproc.v1.GetBatchRequest.class,
      responseType = com.google.cloud.dataproc.v1.Batch.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.GetBatchRequest, com.google.cloud.dataproc.v1.Batch>
      getGetBatchMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.GetBatchRequest, com.google.cloud.dataproc.v1.Batch>
        getGetBatchMethod;
    if ((getGetBatchMethod = BatchControllerGrpc.getGetBatchMethod) == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getGetBatchMethod = BatchControllerGrpc.getGetBatchMethod) == null) {
          BatchControllerGrpc.getGetBatchMethod =
              getGetBatchMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.GetBatchRequest,
                          com.google.cloud.dataproc.v1.Batch>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetBatch"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.GetBatchRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.Batch.getDefaultInstance()))
                      .setSchemaDescriptor(new BatchControllerMethodDescriptorSupplier("GetBatch"))
                      .build();
        }
      }
    }
    return getGetBatchMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.ListBatchesRequest,
          com.google.cloud.dataproc.v1.ListBatchesResponse>
      getListBatchesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListBatches",
      requestType = com.google.cloud.dataproc.v1.ListBatchesRequest.class,
      responseType = com.google.cloud.dataproc.v1.ListBatchesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.ListBatchesRequest,
          com.google.cloud.dataproc.v1.ListBatchesResponse>
      getListBatchesMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.ListBatchesRequest,
            com.google.cloud.dataproc.v1.ListBatchesResponse>
        getListBatchesMethod;
    if ((getListBatchesMethod = BatchControllerGrpc.getListBatchesMethod) == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getListBatchesMethod = BatchControllerGrpc.getListBatchesMethod) == null) {
          BatchControllerGrpc.getListBatchesMethod =
              getListBatchesMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.ListBatchesRequest,
                          com.google.cloud.dataproc.v1.ListBatchesResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListBatches"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.ListBatchesRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.ListBatchesResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier("ListBatches"))
                      .build();
        }
      }
    }
    return getListBatchesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.DeleteBatchRequest, com.google.protobuf.Empty>
      getDeleteBatchMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DeleteBatch",
      requestType = com.google.cloud.dataproc.v1.DeleteBatchRequest.class,
      responseType = com.google.protobuf.Empty.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.DeleteBatchRequest, com.google.protobuf.Empty>
      getDeleteBatchMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.DeleteBatchRequest, com.google.protobuf.Empty>
        getDeleteBatchMethod;
    if ((getDeleteBatchMethod = BatchControllerGrpc.getDeleteBatchMethod) == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getDeleteBatchMethod = BatchControllerGrpc.getDeleteBatchMethod) == null) {
          BatchControllerGrpc.getDeleteBatchMethod =
              getDeleteBatchMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.DeleteBatchRequest, com.google.protobuf.Empty>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "DeleteBatch"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.DeleteBatchRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.protobuf.Empty.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier("DeleteBatch"))
                      .build();
        }
      }
    }
    return getDeleteBatchMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationsRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationsResponse>
      getSearchSparkApplicationsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSparkApplications",
      requestType = com.google.cloud.dataproc.v1.SearchSparkApplicationsRequest.class,
      responseType = com.google.cloud.dataproc.v1.SearchSparkApplicationsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationsRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationsResponse>
      getSearchSparkApplicationsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSparkApplicationsRequest,
            com.google.cloud.dataproc.v1.SearchSparkApplicationsResponse>
        getSearchSparkApplicationsMethod;
    if ((getSearchSparkApplicationsMethod = BatchControllerGrpc.getSearchSparkApplicationsMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getSearchSparkApplicationsMethod =
                BatchControllerGrpc.getSearchSparkApplicationsMethod)
            == null) {
          BatchControllerGrpc.getSearchSparkApplicationsMethod =
              getSearchSparkApplicationsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SearchSparkApplicationsRequest,
                          com.google.cloud.dataproc.v1.SearchSparkApplicationsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "SearchSparkApplications"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SearchSparkApplicationsRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SearchSparkApplicationsResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier("SearchSparkApplications"))
                      .build();
        }
      }
    }
    return getSearchSparkApplicationsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationResponse>
      getAccessSparkApplicationMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSparkApplication",
      requestType = com.google.cloud.dataproc.v1.AccessSparkApplicationRequest.class,
      responseType = com.google.cloud.dataproc.v1.AccessSparkApplicationResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationResponse>
      getAccessSparkApplicationMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSparkApplicationRequest,
            com.google.cloud.dataproc.v1.AccessSparkApplicationResponse>
        getAccessSparkApplicationMethod;
    if ((getAccessSparkApplicationMethod = BatchControllerGrpc.getAccessSparkApplicationMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getAccessSparkApplicationMethod = BatchControllerGrpc.getAccessSparkApplicationMethod)
            == null) {
          BatchControllerGrpc.getAccessSparkApplicationMethod =
              getAccessSparkApplicationMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.AccessSparkApplicationRequest,
                          com.google.cloud.dataproc.v1.AccessSparkApplicationResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "AccessSparkApplication"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.AccessSparkApplicationRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.AccessSparkApplicationResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier("AccessSparkApplication"))
                      .build();
        }
      }
    }
    return getAccessSparkApplicationMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationJobsRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationJobsResponse>
      getSearchSparkApplicationJobsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSparkApplicationJobs",
      requestType = com.google.cloud.dataproc.v1.SearchSparkApplicationJobsRequest.class,
      responseType = com.google.cloud.dataproc.v1.SearchSparkApplicationJobsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationJobsRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationJobsResponse>
      getSearchSparkApplicationJobsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSparkApplicationJobsRequest,
            com.google.cloud.dataproc.v1.SearchSparkApplicationJobsResponse>
        getSearchSparkApplicationJobsMethod;
    if ((getSearchSparkApplicationJobsMethod =
            BatchControllerGrpc.getSearchSparkApplicationJobsMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getSearchSparkApplicationJobsMethod =
                BatchControllerGrpc.getSearchSparkApplicationJobsMethod)
            == null) {
          BatchControllerGrpc.getSearchSparkApplicationJobsMethod =
              getSearchSparkApplicationJobsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SearchSparkApplicationJobsRequest,
                          com.google.cloud.dataproc.v1.SearchSparkApplicationJobsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "SearchSparkApplicationJobs"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SearchSparkApplicationJobsRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SearchSparkApplicationJobsResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier("SearchSparkApplicationJobs"))
                      .build();
        }
      }
    }
    return getSearchSparkApplicationJobsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationJobRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationJobResponse>
      getAccessSparkApplicationJobMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSparkApplicationJob",
      requestType = com.google.cloud.dataproc.v1.AccessSparkApplicationJobRequest.class,
      responseType = com.google.cloud.dataproc.v1.AccessSparkApplicationJobResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationJobRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationJobResponse>
      getAccessSparkApplicationJobMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSparkApplicationJobRequest,
            com.google.cloud.dataproc.v1.AccessSparkApplicationJobResponse>
        getAccessSparkApplicationJobMethod;
    if ((getAccessSparkApplicationJobMethod =
            BatchControllerGrpc.getAccessSparkApplicationJobMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getAccessSparkApplicationJobMethod =
                BatchControllerGrpc.getAccessSparkApplicationJobMethod)
            == null) {
          BatchControllerGrpc.getAccessSparkApplicationJobMethod =
              getAccessSparkApplicationJobMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.AccessSparkApplicationJobRequest,
                          com.google.cloud.dataproc.v1.AccessSparkApplicationJobResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "AccessSparkApplicationJob"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.AccessSparkApplicationJobRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.AccessSparkApplicationJobResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier("AccessSparkApplicationJob"))
                      .build();
        }
      }
    }
    return getAccessSparkApplicationJobMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationStagesRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationStagesResponse>
      getSearchSparkApplicationStagesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSparkApplicationStages",
      requestType = com.google.cloud.dataproc.v1.SearchSparkApplicationStagesRequest.class,
      responseType = com.google.cloud.dataproc.v1.SearchSparkApplicationStagesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationStagesRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationStagesResponse>
      getSearchSparkApplicationStagesMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSparkApplicationStagesRequest,
            com.google.cloud.dataproc.v1.SearchSparkApplicationStagesResponse>
        getSearchSparkApplicationStagesMethod;
    if ((getSearchSparkApplicationStagesMethod =
            BatchControllerGrpc.getSearchSparkApplicationStagesMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getSearchSparkApplicationStagesMethod =
                BatchControllerGrpc.getSearchSparkApplicationStagesMethod)
            == null) {
          BatchControllerGrpc.getSearchSparkApplicationStagesMethod =
              getSearchSparkApplicationStagesMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SearchSparkApplicationStagesRequest,
                          com.google.cloud.dataproc.v1.SearchSparkApplicationStagesResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "SearchSparkApplicationStages"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SearchSparkApplicationStagesRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SearchSparkApplicationStagesResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "SearchSparkApplicationStages"))
                      .build();
        }
      }
    }
    return getSearchSparkApplicationStagesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsResponse>
      getSearchSparkApplicationStageAttemptsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSparkApplicationStageAttempts",
      requestType = com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsRequest.class,
      responseType = com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsResponse>
      getSearchSparkApplicationStageAttemptsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsRequest,
            com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsResponse>
        getSearchSparkApplicationStageAttemptsMethod;
    if ((getSearchSparkApplicationStageAttemptsMethod =
            BatchControllerGrpc.getSearchSparkApplicationStageAttemptsMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getSearchSparkApplicationStageAttemptsMethod =
                BatchControllerGrpc.getSearchSparkApplicationStageAttemptsMethod)
            == null) {
          BatchControllerGrpc.getSearchSparkApplicationStageAttemptsMethod =
              getSearchSparkApplicationStageAttemptsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsRequest,
                          com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "SearchSparkApplicationStageAttempts"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSparkApplicationStageAttemptsRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSparkApplicationStageAttemptsResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "SearchSparkApplicationStageAttempts"))
                      .build();
        }
      }
    }
    return getSearchSparkApplicationStageAttemptsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptResponse>
      getAccessSparkApplicationStageAttemptMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSparkApplicationStageAttempt",
      requestType = com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptRequest.class,
      responseType = com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptResponse>
      getAccessSparkApplicationStageAttemptMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptRequest,
            com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptResponse>
        getAccessSparkApplicationStageAttemptMethod;
    if ((getAccessSparkApplicationStageAttemptMethod =
            BatchControllerGrpc.getAccessSparkApplicationStageAttemptMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getAccessSparkApplicationStageAttemptMethod =
                BatchControllerGrpc.getAccessSparkApplicationStageAttemptMethod)
            == null) {
          BatchControllerGrpc.getAccessSparkApplicationStageAttemptMethod =
              getAccessSparkApplicationStageAttemptMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptRequest,
                          com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "AccessSparkApplicationStageAttempt"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSparkApplicationStageAttemptResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "AccessSparkApplicationStageAttempt"))
                      .build();
        }
      }
    }
    return getAccessSparkApplicationStageAttemptMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksResponse>
      getSearchSparkApplicationStageAttemptTasksMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSparkApplicationStageAttemptTasks",
      requestType =
          com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksResponse>
      getSearchSparkApplicationStageAttemptTasksMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksRequest,
            com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksResponse>
        getSearchSparkApplicationStageAttemptTasksMethod;
    if ((getSearchSparkApplicationStageAttemptTasksMethod =
            BatchControllerGrpc.getSearchSparkApplicationStageAttemptTasksMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getSearchSparkApplicationStageAttemptTasksMethod =
                BatchControllerGrpc.getSearchSparkApplicationStageAttemptTasksMethod)
            == null) {
          BatchControllerGrpc.getSearchSparkApplicationStageAttemptTasksMethod =
              getSearchSparkApplicationStageAttemptTasksMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksRequest,
                          com.google.cloud.dataproc.v1
                              .SearchSparkApplicationStageAttemptTasksResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "SearchSparkApplicationStageAttemptTasks"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSparkApplicationStageAttemptTasksRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSparkApplicationStageAttemptTasksResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "SearchSparkApplicationStageAttemptTasks"))
                      .build();
        }
      }
    }
    return getSearchSparkApplicationStageAttemptTasksMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsResponse>
      getSearchSparkApplicationExecutorsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSparkApplicationExecutors",
      requestType = com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsRequest.class,
      responseType = com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsResponse>
      getSearchSparkApplicationExecutorsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsRequest,
            com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsResponse>
        getSearchSparkApplicationExecutorsMethod;
    if ((getSearchSparkApplicationExecutorsMethod =
            BatchControllerGrpc.getSearchSparkApplicationExecutorsMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getSearchSparkApplicationExecutorsMethod =
                BatchControllerGrpc.getSearchSparkApplicationExecutorsMethod)
            == null) {
          BatchControllerGrpc.getSearchSparkApplicationExecutorsMethod =
              getSearchSparkApplicationExecutorsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsRequest,
                          com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "SearchSparkApplicationExecutors"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "SearchSparkApplicationExecutors"))
                      .build();
        }
      }
    }
    return getSearchSparkApplicationExecutorsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryResponse>
      getSearchSparkApplicationExecutorStageSummaryMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSparkApplicationExecutorStageSummary",
      requestType =
          com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryResponse>
      getSearchSparkApplicationExecutorStageSummaryMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryRequest,
            com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryResponse>
        getSearchSparkApplicationExecutorStageSummaryMethod;
    if ((getSearchSparkApplicationExecutorStageSummaryMethod =
            BatchControllerGrpc.getSearchSparkApplicationExecutorStageSummaryMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getSearchSparkApplicationExecutorStageSummaryMethod =
                BatchControllerGrpc.getSearchSparkApplicationExecutorStageSummaryMethod)
            == null) {
          BatchControllerGrpc.getSearchSparkApplicationExecutorStageSummaryMethod =
              getSearchSparkApplicationExecutorStageSummaryMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1
                              .SearchSparkApplicationExecutorStageSummaryRequest,
                          com.google.cloud.dataproc.v1
                              .SearchSparkApplicationExecutorStageSummaryResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "SearchSparkApplicationExecutorStageSummary"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSparkApplicationExecutorStageSummaryRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSparkApplicationExecutorStageSummaryResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "SearchSparkApplicationExecutorStageSummary"))
                      .build();
        }
      }
    }
    return getSearchSparkApplicationExecutorStageSummaryMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesResponse>
      getSearchSparkApplicationSqlQueriesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSparkApplicationSqlQueries",
      requestType = com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesRequest.class,
      responseType = com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesResponse>
      getSearchSparkApplicationSqlQueriesMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesRequest,
            com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesResponse>
        getSearchSparkApplicationSqlQueriesMethod;
    if ((getSearchSparkApplicationSqlQueriesMethod =
            BatchControllerGrpc.getSearchSparkApplicationSqlQueriesMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getSearchSparkApplicationSqlQueriesMethod =
                BatchControllerGrpc.getSearchSparkApplicationSqlQueriesMethod)
            == null) {
          BatchControllerGrpc.getSearchSparkApplicationSqlQueriesMethod =
              getSearchSparkApplicationSqlQueriesMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesRequest,
                          com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "SearchSparkApplicationSqlQueries"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "SearchSparkApplicationSqlQueries"))
                      .build();
        }
      }
    }
    return getSearchSparkApplicationSqlQueriesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryResponse>
      getAccessSparkApplicationSqlQueryMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSparkApplicationSqlQuery",
      requestType = com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryRequest.class,
      responseType = com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryResponse>
      getAccessSparkApplicationSqlQueryMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryRequest,
            com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryResponse>
        getAccessSparkApplicationSqlQueryMethod;
    if ((getAccessSparkApplicationSqlQueryMethod =
            BatchControllerGrpc.getAccessSparkApplicationSqlQueryMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getAccessSparkApplicationSqlQueryMethod =
                BatchControllerGrpc.getAccessSparkApplicationSqlQueryMethod)
            == null) {
          BatchControllerGrpc.getAccessSparkApplicationSqlQueryMethod =
              getAccessSparkApplicationSqlQueryMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryRequest,
                          com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "AccessSparkApplicationSqlQuery"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "AccessSparkApplicationSqlQuery"))
                      .build();
        }
      }
    }
    return getAccessSparkApplicationSqlQueryMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphResponse>
      getAccessSparkApplicationSqlSparkPlanGraphMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSparkApplicationSqlSparkPlanGraph",
      requestType =
          com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphResponse>
      getAccessSparkApplicationSqlSparkPlanGraphMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphRequest,
            com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphResponse>
        getAccessSparkApplicationSqlSparkPlanGraphMethod;
    if ((getAccessSparkApplicationSqlSparkPlanGraphMethod =
            BatchControllerGrpc.getAccessSparkApplicationSqlSparkPlanGraphMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getAccessSparkApplicationSqlSparkPlanGraphMethod =
                BatchControllerGrpc.getAccessSparkApplicationSqlSparkPlanGraphMethod)
            == null) {
          BatchControllerGrpc.getAccessSparkApplicationSqlSparkPlanGraphMethod =
              getAccessSparkApplicationSqlSparkPlanGraphMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphRequest,
                          com.google.cloud.dataproc.v1
                              .AccessSparkApplicationSqlSparkPlanGraphResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "AccessSparkApplicationSqlSparkPlanGraph"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSparkApplicationSqlSparkPlanGraphRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSparkApplicationSqlSparkPlanGraphResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "AccessSparkApplicationSqlSparkPlanGraph"))
                      .build();
        }
      }
    }
    return getAccessSparkApplicationSqlSparkPlanGraphMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphResponse>
      getAccessSparkApplicationStageRddOperationGraphMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSparkApplicationStageRddOperationGraph",
      requestType =
          com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphResponse>
      getAccessSparkApplicationStageRddOperationGraphMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphRequest,
            com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphResponse>
        getAccessSparkApplicationStageRddOperationGraphMethod;
    if ((getAccessSparkApplicationStageRddOperationGraphMethod =
            BatchControllerGrpc.getAccessSparkApplicationStageRddOperationGraphMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getAccessSparkApplicationStageRddOperationGraphMethod =
                BatchControllerGrpc.getAccessSparkApplicationStageRddOperationGraphMethod)
            == null) {
          BatchControllerGrpc.getAccessSparkApplicationStageRddOperationGraphMethod =
              getAccessSparkApplicationStageRddOperationGraphMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1
                              .AccessSparkApplicationStageRddOperationGraphRequest,
                          com.google.cloud.dataproc.v1
                              .AccessSparkApplicationStageRddOperationGraphResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "AccessSparkApplicationStageRddOperationGraph"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSparkApplicationStageRddOperationGraphRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSparkApplicationStageRddOperationGraphResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "AccessSparkApplicationStageRddOperationGraph"))
                      .build();
        }
      }
    }
    return getAccessSparkApplicationStageRddOperationGraphMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoResponse>
      getAccessSparkApplicationEnvironmentInfoMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSparkApplicationEnvironmentInfo",
      requestType = com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoResponse>
      getAccessSparkApplicationEnvironmentInfoMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoRequest,
            com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoResponse>
        getAccessSparkApplicationEnvironmentInfoMethod;
    if ((getAccessSparkApplicationEnvironmentInfoMethod =
            BatchControllerGrpc.getAccessSparkApplicationEnvironmentInfoMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getAccessSparkApplicationEnvironmentInfoMethod =
                BatchControllerGrpc.getAccessSparkApplicationEnvironmentInfoMethod)
            == null) {
          BatchControllerGrpc.getAccessSparkApplicationEnvironmentInfoMethod =
              getAccessSparkApplicationEnvironmentInfoMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoRequest,
                          com.google.cloud.dataproc.v1
                              .AccessSparkApplicationEnvironmentInfoResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "AccessSparkApplicationEnvironmentInfo"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSparkApplicationEnvironmentInfoRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSparkApplicationEnvironmentInfoResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "AccessSparkApplicationEnvironmentInfo"))
                      .build();
        }
      }
    }
    return getAccessSparkApplicationEnvironmentInfoMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsRequest,
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsResponse>
      getSummarizeSparkApplicationJobsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SummarizeSparkApplicationJobs",
      requestType = com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsRequest.class,
      responseType = com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsRequest,
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsResponse>
      getSummarizeSparkApplicationJobsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsRequest,
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsResponse>
        getSummarizeSparkApplicationJobsMethod;
    if ((getSummarizeSparkApplicationJobsMethod =
            BatchControllerGrpc.getSummarizeSparkApplicationJobsMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getSummarizeSparkApplicationJobsMethod =
                BatchControllerGrpc.getSummarizeSparkApplicationJobsMethod)
            == null) {
          BatchControllerGrpc.getSummarizeSparkApplicationJobsMethod =
              getSummarizeSparkApplicationJobsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsRequest,
                          com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "SummarizeSparkApplicationJobs"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "SummarizeSparkApplicationJobs"))
                      .build();
        }
      }
    }
    return getSummarizeSparkApplicationJobsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesRequest,
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesResponse>
      getSummarizeSparkApplicationStagesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SummarizeSparkApplicationStages",
      requestType = com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesRequest.class,
      responseType = com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesRequest,
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesResponse>
      getSummarizeSparkApplicationStagesMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesRequest,
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesResponse>
        getSummarizeSparkApplicationStagesMethod;
    if ((getSummarizeSparkApplicationStagesMethod =
            BatchControllerGrpc.getSummarizeSparkApplicationStagesMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getSummarizeSparkApplicationStagesMethod =
                BatchControllerGrpc.getSummarizeSparkApplicationStagesMethod)
            == null) {
          BatchControllerGrpc.getSummarizeSparkApplicationStagesMethod =
              getSummarizeSparkApplicationStagesMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesRequest,
                          com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "SummarizeSparkApplicationStages"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "SummarizeSparkApplicationStages"))
                      .build();
        }
      }
    }
    return getSummarizeSparkApplicationStagesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksRequest,
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksResponse>
      getSummarizeSparkApplicationStageAttemptTasksMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SummarizeSparkApplicationStageAttemptTasks",
      requestType =
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksRequest,
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksResponse>
      getSummarizeSparkApplicationStageAttemptTasksMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksRequest,
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksResponse>
        getSummarizeSparkApplicationStageAttemptTasksMethod;
    if ((getSummarizeSparkApplicationStageAttemptTasksMethod =
            BatchControllerGrpc.getSummarizeSparkApplicationStageAttemptTasksMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getSummarizeSparkApplicationStageAttemptTasksMethod =
                BatchControllerGrpc.getSummarizeSparkApplicationStageAttemptTasksMethod)
            == null) {
          BatchControllerGrpc.getSummarizeSparkApplicationStageAttemptTasksMethod =
              getSummarizeSparkApplicationStageAttemptTasksMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1
                              .SummarizeSparkApplicationStageAttemptTasksRequest,
                          com.google.cloud.dataproc.v1
                              .SummarizeSparkApplicationStageAttemptTasksResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "SummarizeSparkApplicationStageAttemptTasks"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SummarizeSparkApplicationStageAttemptTasksRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SummarizeSparkApplicationStageAttemptTasksResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "SummarizeSparkApplicationStageAttemptTasks"))
                      .build();
        }
      }
    }
    return getSummarizeSparkApplicationStageAttemptTasksMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsRequest,
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsResponse>
      getSummarizeSparkApplicationExecutorsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SummarizeSparkApplicationExecutors",
      requestType = com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsRequest.class,
      responseType = com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsRequest,
          com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsResponse>
      getSummarizeSparkApplicationExecutorsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsRequest,
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsResponse>
        getSummarizeSparkApplicationExecutorsMethod;
    if ((getSummarizeSparkApplicationExecutorsMethod =
            BatchControllerGrpc.getSummarizeSparkApplicationExecutorsMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getSummarizeSparkApplicationExecutorsMethod =
                BatchControllerGrpc.getSummarizeSparkApplicationExecutorsMethod)
            == null) {
          BatchControllerGrpc.getSummarizeSparkApplicationExecutorsMethod =
              getSummarizeSparkApplicationExecutorsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsRequest,
                          com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "SummarizeSparkApplicationExecutors"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SummarizeSparkApplicationExecutorsResponse.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "SummarizeSparkApplicationExecutors"))
                      .build();
        }
      }
    }
    return getSummarizeSparkApplicationExecutorsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesResponse>
      getSearchSparkApplicationNativeSqlQueriesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSparkApplicationNativeSqlQueries",
      requestType =
          com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesRequest,
          com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesResponse>
      getSearchSparkApplicationNativeSqlQueriesMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesRequest,
            com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesResponse>
        getSearchSparkApplicationNativeSqlQueriesMethod;
    if ((getSearchSparkApplicationNativeSqlQueriesMethod =
            BatchControllerGrpc.getSearchSparkApplicationNativeSqlQueriesMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getSearchSparkApplicationNativeSqlQueriesMethod =
                BatchControllerGrpc.getSearchSparkApplicationNativeSqlQueriesMethod)
            == null) {
          BatchControllerGrpc.getSearchSparkApplicationNativeSqlQueriesMethod =
              getSearchSparkApplicationNativeSqlQueriesMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesRequest,
                          com.google.cloud.dataproc.v1
                              .SearchSparkApplicationNativeSqlQueriesResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "SearchSparkApplicationNativeSqlQueries"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSparkApplicationNativeSqlQueriesRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSparkApplicationNativeSqlQueriesResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "SearchSparkApplicationNativeSqlQueries"))
                      .build();
        }
      }
    }
    return getSearchSparkApplicationNativeSqlQueriesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryResponse>
      getAccessSparkApplicationNativeSqlQueryMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSparkApplicationNativeSqlQuery",
      requestType = com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryResponse>
      getAccessSparkApplicationNativeSqlQueryMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryRequest,
            com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryResponse>
        getAccessSparkApplicationNativeSqlQueryMethod;
    if ((getAccessSparkApplicationNativeSqlQueryMethod =
            BatchControllerGrpc.getAccessSparkApplicationNativeSqlQueryMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getAccessSparkApplicationNativeSqlQueryMethod =
                BatchControllerGrpc.getAccessSparkApplicationNativeSqlQueryMethod)
            == null) {
          BatchControllerGrpc.getAccessSparkApplicationNativeSqlQueryMethod =
              getAccessSparkApplicationNativeSqlQueryMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryRequest,
                          com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "AccessSparkApplicationNativeSqlQuery"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSparkApplicationNativeSqlQueryRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSparkApplicationNativeSqlQueryResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "AccessSparkApplicationNativeSqlQuery"))
                      .build();
        }
      }
    }
    return getAccessSparkApplicationNativeSqlQueryMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoResponse>
      getAccessSparkApplicationNativeBuildInfoMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSparkApplicationNativeBuildInfo",
      requestType = com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoRequest,
          com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoResponse>
      getAccessSparkApplicationNativeBuildInfoMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoRequest,
            com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoResponse>
        getAccessSparkApplicationNativeBuildInfoMethod;
    if ((getAccessSparkApplicationNativeBuildInfoMethod =
            BatchControllerGrpc.getAccessSparkApplicationNativeBuildInfoMethod)
        == null) {
      synchronized (BatchControllerGrpc.class) {
        if ((getAccessSparkApplicationNativeBuildInfoMethod =
                BatchControllerGrpc.getAccessSparkApplicationNativeBuildInfoMethod)
            == null) {
          BatchControllerGrpc.getAccessSparkApplicationNativeBuildInfoMethod =
              getAccessSparkApplicationNativeBuildInfoMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoRequest,
                          com.google.cloud.dataproc.v1
                              .AccessSparkApplicationNativeBuildInfoResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "AccessSparkApplicationNativeBuildInfo"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSparkApplicationNativeBuildInfoRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSparkApplicationNativeBuildInfoResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new BatchControllerMethodDescriptorSupplier(
                              "AccessSparkApplicationNativeBuildInfo"))
                      .build();
        }
      }
    }
    return getAccessSparkApplicationNativeBuildInfoMethod;
  }

  /** Creates a new async stub that supports all call types for the service */
  public static BatchControllerStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<BatchControllerStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<BatchControllerStub>() {
          @java.lang.Override
          public BatchControllerStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new BatchControllerStub(channel, callOptions);
          }
        };
    return BatchControllerStub.newStub(factory, channel);
  }

  /** Creates a new blocking-style stub that supports all types of calls on the service */
  public static BatchControllerBlockingV2Stub newBlockingV2Stub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<BatchControllerBlockingV2Stub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<BatchControllerBlockingV2Stub>() {
          @java.lang.Override
          public BatchControllerBlockingV2Stub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new BatchControllerBlockingV2Stub(channel, callOptions);
          }
        };
    return BatchControllerBlockingV2Stub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static BatchControllerBlockingStub newBlockingStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<BatchControllerBlockingStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<BatchControllerBlockingStub>() {
          @java.lang.Override
          public BatchControllerBlockingStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new BatchControllerBlockingStub(channel, callOptions);
          }
        };
    return BatchControllerBlockingStub.newStub(factory, channel);
  }

  /** Creates a new ListenableFuture-style stub that supports unary calls on the service */
  public static BatchControllerFutureStub newFutureStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<BatchControllerFutureStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<BatchControllerFutureStub>() {
          @java.lang.Override
          public BatchControllerFutureStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new BatchControllerFutureStub(channel, callOptions);
          }
        };
    return BatchControllerFutureStub.newStub(factory, channel);
  }

  /**
   *
   *
   * <pre>
   * The BatchController provides methods to manage batch workloads.
   * </pre>
   */
  public interface AsyncService {

    /**
     *
     *
     * <pre>
     * Creates a batch workload that executes asynchronously.
     * </pre>
     */
    default void createBatch(
        com.google.cloud.dataproc.v1.CreateBatchRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCreateBatchMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Gets the batch workload resource representation.
     * </pre>
     */
    default void getBatch(
        com.google.cloud.dataproc.v1.GetBatchRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.Batch> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetBatchMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists batch workloads.
     * </pre>
     */
    default void listBatches(
        com.google.cloud.dataproc.v1.ListBatchesRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.ListBatchesResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListBatchesMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes the batch workload resource. If the batch is not in a
     * `CANCELLED`, `SUCCEEDED` or `FAILED`
     * [`State`][google.cloud.dataproc.v1.Batch.State], the delete operation fails
     * and the response returns `FAILED_PRECONDITION`.
     * </pre>
     */
    default void deleteBatch(
        com.google.cloud.dataproc.v1.DeleteBatchRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getDeleteBatchMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information and list of Spark Applications corresponding
     * to a batch
     * </pre>
     */
    default void searchSparkApplications(
        com.google.cloud.dataproc.v1.SearchSparkApplicationsRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.SearchSparkApplicationsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSparkApplicationsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information corresponding to a single Spark Application.
     * </pre>
     */
    default void accessSparkApplication(
        com.google.cloud.dataproc.v1.AccessSparkApplicationRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.AccessSparkApplicationResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSparkApplicationMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain list of spark jobs corresponding to a Spark Application.
     * </pre>
     */
    default void searchSparkApplicationJobs(
        com.google.cloud.dataproc.v1.SearchSparkApplicationJobsRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.SearchSparkApplicationJobsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSparkApplicationJobsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark job for a Spark Application.
     * </pre>
     */
    default void accessSparkApplicationJob(
        com.google.cloud.dataproc.v1.AccessSparkApplicationJobRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.AccessSparkApplicationJobResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSparkApplicationJobMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to stages for a Spark Application.
     * </pre>
     */
    default void searchSparkApplicationStages(
        com.google.cloud.dataproc.v1.SearchSparkApplicationStagesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSparkApplicationStagesResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSparkApplicationStagesMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark stage attempts for a Spark
     * Application.
     * </pre>
     */
    default void searchSparkApplicationStageAttempts(
        com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSparkApplicationStageAttemptsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark stage attempt for a Spark Application.
     * </pre>
     */
    default void accessSparkApplicationStageAttempt(
        com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSparkApplicationStageAttemptMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to tasks for a spark stage attempt for a Spark
     * Application.
     * </pre>
     */
    default void searchSparkApplicationStageAttemptTasks(
        com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSparkApplicationStageAttemptTasksMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to executors for a Spark Application.
     * </pre>
     */
    default void searchSparkApplicationExecutors(
        com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSparkApplicationExecutorsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain executor summary with respect to a spark stage attempt.
     * </pre>
     */
    default void searchSparkApplicationExecutorStageSummary(
        com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSparkApplicationExecutorStageSummaryMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to SQL Queries for a Spark Application.
     * </pre>
     */
    default void searchSparkApplicationSqlQueries(
        com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSparkApplicationSqlQueriesMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a particular SQL Query for a Spark
     * Application.
     * </pre>
     */
    default void accessSparkApplicationSqlQuery(
        com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSparkApplicationSqlQueryMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain Spark Plan Graph for a Spark Application SQL execution. Limits
     * the number of clusters returned as part of the graph to 10000.
     * </pre>
     */
    default void accessSparkApplicationSqlSparkPlanGraph(
        com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSparkApplicationSqlSparkPlanGraphMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain RDD operation graph for a Spark Application Stage. Limits
     * the number of clusters returned as part of the graph to 10000.
     * </pre>
     */
    default void accessSparkApplicationStageRddOperationGraph(
        com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSparkApplicationStageRddOperationGraphMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain environment details for a Spark Application
     * </pre>
     */
    default void accessSparkApplicationEnvironmentInfo(
        com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSparkApplicationEnvironmentInfoMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Jobs for a Spark Application
     * </pre>
     */
    default void summarizeSparkApplicationJobs(
        com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSummarizeSparkApplicationJobsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Stages for a Spark Application
     * </pre>
     */
    default void summarizeSparkApplicationStages(
        com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSummarizeSparkApplicationStagesMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Tasks for a Spark Application Stage Attempt
     * </pre>
     */
    default void summarizeSparkApplicationStageAttemptTasks(
        com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSummarizeSparkApplicationStageAttemptTasksMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Executor Summary for a Spark Application
     * </pre>
     */
    default void summarizeSparkApplicationExecutors(
        com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSummarizeSparkApplicationExecutorsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to Native SQL Queries for a Spark Application.
     * </pre>
     */
    default void searchSparkApplicationNativeSqlQueries(
        com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSparkApplicationNativeSqlQueriesMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a particular Native SQL Query for a Spark
     * Application.
     * </pre>
     */
    default void accessSparkApplicationNativeSqlQuery(
        com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSparkApplicationNativeSqlQueryMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain build data for Native Job
     * </pre>
     */
    default void accessSparkApplicationNativeBuildInfo(
        com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSparkApplicationNativeBuildInfoMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service BatchController.
   *
   * <pre>
   * The BatchController provides methods to manage batch workloads.
   * </pre>
   */
  public abstract static class BatchControllerImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override
    public final io.grpc.ServerServiceDefinition bindService() {
      return BatchControllerGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service BatchController.
   *
   * <pre>
   * The BatchController provides methods to manage batch workloads.
   * </pre>
   */
  public static final class BatchControllerStub
      extends io.grpc.stub.AbstractAsyncStub<BatchControllerStub> {
    private BatchControllerStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected BatchControllerStub build(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new BatchControllerStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Creates a batch workload that executes asynchronously.
     * </pre>
     */
    public void createBatch(
        com.google.cloud.dataproc.v1.CreateBatchRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreateBatchMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Gets the batch workload resource representation.
     * </pre>
     */
    public void getBatch(
        com.google.cloud.dataproc.v1.GetBatchRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.Batch> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetBatchMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists batch workloads.
     * </pre>
     */
    public void listBatches(
        com.google.cloud.dataproc.v1.ListBatchesRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.ListBatchesResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListBatchesMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes the batch workload resource. If the batch is not in a
     * `CANCELLED`, `SUCCEEDED` or `FAILED`
     * [`State`][google.cloud.dataproc.v1.Batch.State], the delete operation fails
     * and the response returns `FAILED_PRECONDITION`.
     * </pre>
     */
    public void deleteBatch(
        com.google.cloud.dataproc.v1.DeleteBatchRequest request,
        io.grpc.stub.StreamObserver<com.google.protobuf.Empty> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDeleteBatchMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information and list of Spark Applications corresponding
     * to a batch
     * </pre>
     */
    public void searchSparkApplications(
        com.google.cloud.dataproc.v1.SearchSparkApplicationsRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.SearchSparkApplicationsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSearchSparkApplicationsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information corresponding to a single Spark Application.
     * </pre>
     */
    public void accessSparkApplication(
        com.google.cloud.dataproc.v1.AccessSparkApplicationRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.AccessSparkApplicationResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAccessSparkApplicationMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain list of spark jobs corresponding to a Spark Application.
     * </pre>
     */
    public void searchSparkApplicationJobs(
        com.google.cloud.dataproc.v1.SearchSparkApplicationJobsRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.SearchSparkApplicationJobsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSearchSparkApplicationJobsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark job for a Spark Application.
     * </pre>
     */
    public void accessSparkApplicationJob(
        com.google.cloud.dataproc.v1.AccessSparkApplicationJobRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.AccessSparkApplicationJobResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAccessSparkApplicationJobMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to stages for a Spark Application.
     * </pre>
     */
    public void searchSparkApplicationStages(
        com.google.cloud.dataproc.v1.SearchSparkApplicationStagesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSparkApplicationStagesResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSearchSparkApplicationStagesMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark stage attempts for a Spark
     * Application.
     * </pre>
     */
    public void searchSparkApplicationStageAttempts(
        com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSearchSparkApplicationStageAttemptsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark stage attempt for a Spark Application.
     * </pre>
     */
    public void accessSparkApplicationStageAttempt(
        com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAccessSparkApplicationStageAttemptMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to tasks for a spark stage attempt for a Spark
     * Application.
     * </pre>
     */
    public void searchSparkApplicationStageAttemptTasks(
        com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(getSearchSparkApplicationStageAttemptTasksMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to executors for a Spark Application.
     * </pre>
     */
    public void searchSparkApplicationExecutors(
        com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSearchSparkApplicationExecutorsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain executor summary with respect to a spark stage attempt.
     * </pre>
     */
    public void searchSparkApplicationExecutorStageSummary(
        com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(getSearchSparkApplicationExecutorStageSummaryMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to SQL Queries for a Spark Application.
     * </pre>
     */
    public void searchSparkApplicationSqlQueries(
        com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSearchSparkApplicationSqlQueriesMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a particular SQL Query for a Spark
     * Application.
     * </pre>
     */
    public void accessSparkApplicationSqlQuery(
        com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAccessSparkApplicationSqlQueryMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain Spark Plan Graph for a Spark Application SQL execution. Limits
     * the number of clusters returned as part of the graph to 10000.
     * </pre>
     */
    public void accessSparkApplicationSqlSparkPlanGraph(
        com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(getAccessSparkApplicationSqlSparkPlanGraphMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain RDD operation graph for a Spark Application Stage. Limits
     * the number of clusters returned as part of the graph to 10000.
     * </pre>
     */
    public void accessSparkApplicationStageRddOperationGraph(
        com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(getAccessSparkApplicationStageRddOperationGraphMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain environment details for a Spark Application
     * </pre>
     */
    public void accessSparkApplicationEnvironmentInfo(
        com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAccessSparkApplicationEnvironmentInfoMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Jobs for a Spark Application
     * </pre>
     */
    public void summarizeSparkApplicationJobs(
        com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSummarizeSparkApplicationJobsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Stages for a Spark Application
     * </pre>
     */
    public void summarizeSparkApplicationStages(
        com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSummarizeSparkApplicationStagesMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Tasks for a Spark Application Stage Attempt
     * </pre>
     */
    public void summarizeSparkApplicationStageAttemptTasks(
        com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(getSummarizeSparkApplicationStageAttemptTasksMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Executor Summary for a Spark Application
     * </pre>
     */
    public void summarizeSparkApplicationExecutors(
        com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSummarizeSparkApplicationExecutorsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to Native SQL Queries for a Spark Application.
     * </pre>
     */
    public void searchSparkApplicationNativeSqlQueries(
        com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSearchSparkApplicationNativeSqlQueriesMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a particular Native SQL Query for a Spark
     * Application.
     * </pre>
     */
    public void accessSparkApplicationNativeSqlQuery(
        com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAccessSparkApplicationNativeSqlQueryMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain build data for Native Job
     * </pre>
     */
    public void accessSparkApplicationNativeBuildInfo(
        com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAccessSparkApplicationNativeBuildInfoMethod(), getCallOptions()),
          request,
          responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service BatchController.
   *
   * <pre>
   * The BatchController provides methods to manage batch workloads.
   * </pre>
   */
  public static final class BatchControllerBlockingV2Stub
      extends io.grpc.stub.AbstractBlockingStub<BatchControllerBlockingV2Stub> {
    private BatchControllerBlockingV2Stub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected BatchControllerBlockingV2Stub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new BatchControllerBlockingV2Stub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Creates a batch workload that executes asynchronously.
     * </pre>
     */
    public com.google.longrunning.Operation createBatch(
        com.google.cloud.dataproc.v1.CreateBatchRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCreateBatchMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Gets the batch workload resource representation.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.Batch getBatch(
        com.google.cloud.dataproc.v1.GetBatchRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetBatchMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists batch workloads.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.ListBatchesResponse listBatches(
        com.google.cloud.dataproc.v1.ListBatchesRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListBatchesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes the batch workload resource. If the batch is not in a
     * `CANCELLED`, `SUCCEEDED` or `FAILED`
     * [`State`][google.cloud.dataproc.v1.Batch.State], the delete operation fails
     * and the response returns `FAILED_PRECONDITION`.
     * </pre>
     */
    public com.google.protobuf.Empty deleteBatch(
        com.google.cloud.dataproc.v1.DeleteBatchRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getDeleteBatchMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information and list of Spark Applications corresponding
     * to a batch
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationsResponse searchSparkApplications(
        com.google.cloud.dataproc.v1.SearchSparkApplicationsRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSearchSparkApplicationsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information corresponding to a single Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationResponse accessSparkApplication(
        com.google.cloud.dataproc.v1.AccessSparkApplicationRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getAccessSparkApplicationMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain list of spark jobs corresponding to a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationJobsResponse
        searchSparkApplicationJobs(
            com.google.cloud.dataproc.v1.SearchSparkApplicationJobsRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSearchSparkApplicationJobsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark job for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationJobResponse accessSparkApplicationJob(
        com.google.cloud.dataproc.v1.AccessSparkApplicationJobRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getAccessSparkApplicationJobMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to stages for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationStagesResponse
        searchSparkApplicationStages(
            com.google.cloud.dataproc.v1.SearchSparkApplicationStagesRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSearchSparkApplicationStagesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark stage attempts for a Spark
     * Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsResponse
        searchSparkApplicationStageAttempts(
            com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSearchSparkApplicationStageAttemptsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark stage attempt for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptResponse
        accessSparkApplicationStageAttempt(
            com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getAccessSparkApplicationStageAttemptMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to tasks for a spark stage attempt for a Spark
     * Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksResponse
        searchSparkApplicationStageAttemptTasks(
            com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getSearchSparkApplicationStageAttemptTasksMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to executors for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsResponse
        searchSparkApplicationExecutors(
            com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSearchSparkApplicationExecutorsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain executor summary with respect to a spark stage attempt.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryResponse
        searchSparkApplicationExecutorStageSummary(
            com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getSearchSparkApplicationExecutorStageSummaryMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to SQL Queries for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesResponse
        searchSparkApplicationSqlQueries(
            com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSearchSparkApplicationSqlQueriesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a particular SQL Query for a Spark
     * Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryResponse
        accessSparkApplicationSqlQuery(
            com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getAccessSparkApplicationSqlQueryMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain Spark Plan Graph for a Spark Application SQL execution. Limits
     * the number of clusters returned as part of the graph to 10000.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphResponse
        accessSparkApplicationSqlSparkPlanGraph(
            com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getAccessSparkApplicationSqlSparkPlanGraphMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain RDD operation graph for a Spark Application Stage. Limits
     * the number of clusters returned as part of the graph to 10000.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphResponse
        accessSparkApplicationStageRddOperationGraph(
            com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphRequest
                request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getAccessSparkApplicationStageRddOperationGraphMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain environment details for a Spark Application
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoResponse
        accessSparkApplicationEnvironmentInfo(
            com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getAccessSparkApplicationEnvironmentInfoMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Jobs for a Spark Application
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsResponse
        summarizeSparkApplicationJobs(
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSummarizeSparkApplicationJobsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Stages for a Spark Application
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesResponse
        summarizeSparkApplicationStages(
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSummarizeSparkApplicationStagesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Tasks for a Spark Application Stage Attempt
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksResponse
        summarizeSparkApplicationStageAttemptTasks(
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getSummarizeSparkApplicationStageAttemptTasksMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Executor Summary for a Spark Application
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsResponse
        summarizeSparkApplicationExecutors(
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSummarizeSparkApplicationExecutorsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to Native SQL Queries for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesResponse
        searchSparkApplicationNativeSqlQueries(
            com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getSearchSparkApplicationNativeSqlQueriesMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a particular Native SQL Query for a Spark
     * Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryResponse
        accessSparkApplicationNativeSqlQuery(
            com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getAccessSparkApplicationNativeSqlQueryMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain build data for Native Job
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoResponse
        accessSparkApplicationNativeBuildInfo(
            com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getAccessSparkApplicationNativeBuildInfoMethod(),
          getCallOptions(),
          request);
    }
  }

  /**
   * A stub to allow clients to do limited synchronous rpc calls to service BatchController.
   *
   * <pre>
   * The BatchController provides methods to manage batch workloads.
   * </pre>
   */
  public static final class BatchControllerBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<BatchControllerBlockingStub> {
    private BatchControllerBlockingStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected BatchControllerBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new BatchControllerBlockingStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Creates a batch workload that executes asynchronously.
     * </pre>
     */
    public com.google.longrunning.Operation createBatch(
        com.google.cloud.dataproc.v1.CreateBatchRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreateBatchMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Gets the batch workload resource representation.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.Batch getBatch(
        com.google.cloud.dataproc.v1.GetBatchRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetBatchMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists batch workloads.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.ListBatchesResponse listBatches(
        com.google.cloud.dataproc.v1.ListBatchesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListBatchesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes the batch workload resource. If the batch is not in a
     * `CANCELLED`, `SUCCEEDED` or `FAILED`
     * [`State`][google.cloud.dataproc.v1.Batch.State], the delete operation fails
     * and the response returns `FAILED_PRECONDITION`.
     * </pre>
     */
    public com.google.protobuf.Empty deleteBatch(
        com.google.cloud.dataproc.v1.DeleteBatchRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDeleteBatchMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information and list of Spark Applications corresponding
     * to a batch
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationsResponse searchSparkApplications(
        com.google.cloud.dataproc.v1.SearchSparkApplicationsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSearchSparkApplicationsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information corresponding to a single Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationResponse accessSparkApplication(
        com.google.cloud.dataproc.v1.AccessSparkApplicationRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getAccessSparkApplicationMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain list of spark jobs corresponding to a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationJobsResponse
        searchSparkApplicationJobs(
            com.google.cloud.dataproc.v1.SearchSparkApplicationJobsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSearchSparkApplicationJobsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark job for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationJobResponse accessSparkApplicationJob(
        com.google.cloud.dataproc.v1.AccessSparkApplicationJobRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getAccessSparkApplicationJobMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to stages for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationStagesResponse
        searchSparkApplicationStages(
            com.google.cloud.dataproc.v1.SearchSparkApplicationStagesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSearchSparkApplicationStagesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark stage attempts for a Spark
     * Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsResponse
        searchSparkApplicationStageAttempts(
            com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSearchSparkApplicationStageAttemptsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark stage attempt for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptResponse
        accessSparkApplicationStageAttempt(
            com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getAccessSparkApplicationStageAttemptMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to tasks for a spark stage attempt for a Spark
     * Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksResponse
        searchSparkApplicationStageAttemptTasks(
            com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getSearchSparkApplicationStageAttemptTasksMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to executors for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsResponse
        searchSparkApplicationExecutors(
            com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSearchSparkApplicationExecutorsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain executor summary with respect to a spark stage attempt.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryResponse
        searchSparkApplicationExecutorStageSummary(
            com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryRequest
                request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getSearchSparkApplicationExecutorStageSummaryMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to SQL Queries for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesResponse
        searchSparkApplicationSqlQueries(
            com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSearchSparkApplicationSqlQueriesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a particular SQL Query for a Spark
     * Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryResponse
        accessSparkApplicationSqlQuery(
            com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getAccessSparkApplicationSqlQueryMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain Spark Plan Graph for a Spark Application SQL execution. Limits
     * the number of clusters returned as part of the graph to 10000.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphResponse
        accessSparkApplicationSqlSparkPlanGraph(
            com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getAccessSparkApplicationSqlSparkPlanGraphMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain RDD operation graph for a Spark Application Stage. Limits
     * the number of clusters returned as part of the graph to 10000.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphResponse
        accessSparkApplicationStageRddOperationGraph(
            com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphRequest
                request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getAccessSparkApplicationStageRddOperationGraphMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain environment details for a Spark Application
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoResponse
        accessSparkApplicationEnvironmentInfo(
            com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getAccessSparkApplicationEnvironmentInfoMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Jobs for a Spark Application
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsResponse
        summarizeSparkApplicationJobs(
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSummarizeSparkApplicationJobsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Stages for a Spark Application
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesResponse
        summarizeSparkApplicationStages(
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSummarizeSparkApplicationStagesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Tasks for a Spark Application Stage Attempt
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksResponse
        summarizeSparkApplicationStageAttemptTasks(
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksRequest
                request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getSummarizeSparkApplicationStageAttemptTasksMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Executor Summary for a Spark Application
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsResponse
        summarizeSparkApplicationExecutors(
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSummarizeSparkApplicationExecutorsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to Native SQL Queries for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesResponse
        searchSparkApplicationNativeSqlQueries(
            com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getSearchSparkApplicationNativeSqlQueriesMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a particular Native SQL Query for a Spark
     * Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryResponse
        accessSparkApplicationNativeSqlQuery(
            com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getAccessSparkApplicationNativeSqlQueryMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain build data for Native Job
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoResponse
        accessSparkApplicationNativeBuildInfo(
            com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getAccessSparkApplicationNativeBuildInfoMethod(),
          getCallOptions(),
          request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service BatchController.
   *
   * <pre>
   * The BatchController provides methods to manage batch workloads.
   * </pre>
   */
  public static final class BatchControllerFutureStub
      extends io.grpc.stub.AbstractFutureStub<BatchControllerFutureStub> {
    private BatchControllerFutureStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected BatchControllerFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new BatchControllerFutureStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Creates a batch workload that executes asynchronously.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        createBatch(com.google.cloud.dataproc.v1.CreateBatchRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreateBatchMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Gets the batch workload resource representation.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.cloud.dataproc.v1.Batch>
        getBatch(com.google.cloud.dataproc.v1.GetBatchRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetBatchMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists batch workloads.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.ListBatchesResponse>
        listBatches(com.google.cloud.dataproc.v1.ListBatchesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListBatchesMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes the batch workload resource. If the batch is not in a
     * `CANCELLED`, `SUCCEEDED` or `FAILED`
     * [`State`][google.cloud.dataproc.v1.Batch.State], the delete operation fails
     * and the response returns `FAILED_PRECONDITION`.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.protobuf.Empty>
        deleteBatch(com.google.cloud.dataproc.v1.DeleteBatchRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDeleteBatchMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information and list of Spark Applications corresponding
     * to a batch
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.SearchSparkApplicationsResponse>
        searchSparkApplications(
            com.google.cloud.dataproc.v1.SearchSparkApplicationsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSearchSparkApplicationsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information corresponding to a single Spark Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.AccessSparkApplicationResponse>
        accessSparkApplication(com.google.cloud.dataproc.v1.AccessSparkApplicationRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAccessSparkApplicationMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain list of spark jobs corresponding to a Spark Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.SearchSparkApplicationJobsResponse>
        searchSparkApplicationJobs(
            com.google.cloud.dataproc.v1.SearchSparkApplicationJobsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSearchSparkApplicationJobsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark job for a Spark Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.AccessSparkApplicationJobResponse>
        accessSparkApplicationJob(
            com.google.cloud.dataproc.v1.AccessSparkApplicationJobRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAccessSparkApplicationJobMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to stages for a Spark Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.SearchSparkApplicationStagesResponse>
        searchSparkApplicationStages(
            com.google.cloud.dataproc.v1.SearchSparkApplicationStagesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSearchSparkApplicationStagesMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark stage attempts for a Spark
     * Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsResponse>
        searchSparkApplicationStageAttempts(
            com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSearchSparkApplicationStageAttemptsMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark stage attempt for a Spark Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptResponse>
        accessSparkApplicationStageAttempt(
            com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAccessSparkApplicationStageAttemptMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to tasks for a spark stage attempt for a Spark
     * Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksResponse>
        searchSparkApplicationStageAttemptTasks(
            com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(getSearchSparkApplicationStageAttemptTasksMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to executors for a Spark Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsResponse>
        searchSparkApplicationExecutors(
            com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSearchSparkApplicationExecutorsMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain executor summary with respect to a spark stage attempt.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryResponse>
        searchSparkApplicationExecutorStageSummary(
            com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryRequest
                request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(getSearchSparkApplicationExecutorStageSummaryMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to SQL Queries for a Spark Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesResponse>
        searchSparkApplicationSqlQueries(
            com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSearchSparkApplicationSqlQueriesMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a particular SQL Query for a Spark
     * Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryResponse>
        accessSparkApplicationSqlQuery(
            com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAccessSparkApplicationSqlQueryMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain Spark Plan Graph for a Spark Application SQL execution. Limits
     * the number of clusters returned as part of the graph to 10000.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphResponse>
        accessSparkApplicationSqlSparkPlanGraph(
            com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(getAccessSparkApplicationSqlSparkPlanGraphMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain RDD operation graph for a Spark Application Stage. Limits
     * the number of clusters returned as part of the graph to 10000.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphResponse>
        accessSparkApplicationStageRddOperationGraph(
            com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphRequest
                request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(getAccessSparkApplicationStageRddOperationGraphMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain environment details for a Spark Application
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoResponse>
        accessSparkApplicationEnvironmentInfo(
            com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAccessSparkApplicationEnvironmentInfoMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Jobs for a Spark Application
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsResponse>
        summarizeSparkApplicationJobs(
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSummarizeSparkApplicationJobsMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Stages for a Spark Application
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesResponse>
        summarizeSparkApplicationStages(
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSummarizeSparkApplicationStagesMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Tasks for a Spark Application Stage Attempt
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksResponse>
        summarizeSparkApplicationStageAttemptTasks(
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksRequest
                request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(getSummarizeSparkApplicationStageAttemptTasksMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Executor Summary for a Spark Application
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsResponse>
        summarizeSparkApplicationExecutors(
            com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSummarizeSparkApplicationExecutorsMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to Native SQL Queries for a Spark Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesResponse>
        searchSparkApplicationNativeSqlQueries(
            com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSearchSparkApplicationNativeSqlQueriesMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a particular Native SQL Query for a Spark
     * Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryResponse>
        accessSparkApplicationNativeSqlQuery(
            com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAccessSparkApplicationNativeSqlQueryMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain build data for Native Job
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoResponse>
        accessSparkApplicationNativeBuildInfo(
            com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAccessSparkApplicationNativeBuildInfoMethod(), getCallOptions()),
          request);
    }
  }

  private static final int METHODID_CREATE_BATCH = 0;
  private static final int METHODID_GET_BATCH = 1;
  private static final int METHODID_LIST_BATCHES = 2;
  private static final int METHODID_DELETE_BATCH = 3;
  private static final int METHODID_SEARCH_SPARK_APPLICATIONS = 4;
  private static final int METHODID_ACCESS_SPARK_APPLICATION = 5;
  private static final int METHODID_SEARCH_SPARK_APPLICATION_JOBS = 6;
  private static final int METHODID_ACCESS_SPARK_APPLICATION_JOB = 7;
  private static final int METHODID_SEARCH_SPARK_APPLICATION_STAGES = 8;
  private static final int METHODID_SEARCH_SPARK_APPLICATION_STAGE_ATTEMPTS = 9;
  private static final int METHODID_ACCESS_SPARK_APPLICATION_STAGE_ATTEMPT = 10;
  private static final int METHODID_SEARCH_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS = 11;
  private static final int METHODID_SEARCH_SPARK_APPLICATION_EXECUTORS = 12;
  private static final int METHODID_SEARCH_SPARK_APPLICATION_EXECUTOR_STAGE_SUMMARY = 13;
  private static final int METHODID_SEARCH_SPARK_APPLICATION_SQL_QUERIES = 14;
  private static final int METHODID_ACCESS_SPARK_APPLICATION_SQL_QUERY = 15;
  private static final int METHODID_ACCESS_SPARK_APPLICATION_SQL_SPARK_PLAN_GRAPH = 16;
  private static final int METHODID_ACCESS_SPARK_APPLICATION_STAGE_RDD_OPERATION_GRAPH = 17;
  private static final int METHODID_ACCESS_SPARK_APPLICATION_ENVIRONMENT_INFO = 18;
  private static final int METHODID_SUMMARIZE_SPARK_APPLICATION_JOBS = 19;
  private static final int METHODID_SUMMARIZE_SPARK_APPLICATION_STAGES = 20;
  private static final int METHODID_SUMMARIZE_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS = 21;
  private static final int METHODID_SUMMARIZE_SPARK_APPLICATION_EXECUTORS = 22;
  private static final int METHODID_SEARCH_SPARK_APPLICATION_NATIVE_SQL_QUERIES = 23;
  private static final int METHODID_ACCESS_SPARK_APPLICATION_NATIVE_SQL_QUERY = 24;
  private static final int METHODID_ACCESS_SPARK_APPLICATION_NATIVE_BUILD_INFO = 25;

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
        case METHODID_CREATE_BATCH:
          serviceImpl.createBatch(
              (com.google.cloud.dataproc.v1.CreateBatchRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_GET_BATCH:
          serviceImpl.getBatch(
              (com.google.cloud.dataproc.v1.GetBatchRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.Batch>) responseObserver);
          break;
        case METHODID_LIST_BATCHES:
          serviceImpl.listBatches(
              (com.google.cloud.dataproc.v1.ListBatchesRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.ListBatchesResponse>)
                  responseObserver);
          break;
        case METHODID_DELETE_BATCH:
          serviceImpl.deleteBatch(
              (com.google.cloud.dataproc.v1.DeleteBatchRequest) request,
              (io.grpc.stub.StreamObserver<com.google.protobuf.Empty>) responseObserver);
          break;
        case METHODID_SEARCH_SPARK_APPLICATIONS:
          serviceImpl.searchSparkApplications(
              (com.google.cloud.dataproc.v1.SearchSparkApplicationsRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SearchSparkApplicationsResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SPARK_APPLICATION:
          serviceImpl.accessSparkApplication(
              (com.google.cloud.dataproc.v1.AccessSparkApplicationRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.AccessSparkApplicationResponse>)
                  responseObserver);
          break;
        case METHODID_SEARCH_SPARK_APPLICATION_JOBS:
          serviceImpl.searchSparkApplicationJobs(
              (com.google.cloud.dataproc.v1.SearchSparkApplicationJobsRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SearchSparkApplicationJobsResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SPARK_APPLICATION_JOB:
          serviceImpl.accessSparkApplicationJob(
              (com.google.cloud.dataproc.v1.AccessSparkApplicationJobRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.AccessSparkApplicationJobResponse>)
                  responseObserver);
          break;
        case METHODID_SEARCH_SPARK_APPLICATION_STAGES:
          serviceImpl.searchSparkApplicationStages(
              (com.google.cloud.dataproc.v1.SearchSparkApplicationStagesRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SearchSparkApplicationStagesResponse>)
                  responseObserver);
          break;
        case METHODID_SEARCH_SPARK_APPLICATION_STAGE_ATTEMPTS:
          serviceImpl.searchSparkApplicationStageAttempts(
              (com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SPARK_APPLICATION_STAGE_ATTEMPT:
          serviceImpl.accessSparkApplicationStageAttempt(
              (com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptResponse>)
                  responseObserver);
          break;
        case METHODID_SEARCH_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS:
          serviceImpl.searchSparkApplicationStageAttemptTasks(
              (com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksResponse>)
                  responseObserver);
          break;
        case METHODID_SEARCH_SPARK_APPLICATION_EXECUTORS:
          serviceImpl.searchSparkApplicationExecutors(
              (com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsResponse>)
                  responseObserver);
          break;
        case METHODID_SEARCH_SPARK_APPLICATION_EXECUTOR_STAGE_SUMMARY:
          serviceImpl.searchSparkApplicationExecutorStageSummary(
              (com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryRequest)
                  request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1
                          .SearchSparkApplicationExecutorStageSummaryResponse>)
                  responseObserver);
          break;
        case METHODID_SEARCH_SPARK_APPLICATION_SQL_QUERIES:
          serviceImpl.searchSparkApplicationSqlQueries(
              (com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SPARK_APPLICATION_SQL_QUERY:
          serviceImpl.accessSparkApplicationSqlQuery(
              (com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SPARK_APPLICATION_SQL_SPARK_PLAN_GRAPH:
          serviceImpl.accessSparkApplicationSqlSparkPlanGraph(
              (com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SPARK_APPLICATION_STAGE_RDD_OPERATION_GRAPH:
          serviceImpl.accessSparkApplicationStageRddOperationGraph(
              (com.google.cloud.dataproc.v1.AccessSparkApplicationStageRddOperationGraphRequest)
                  request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1
                          .AccessSparkApplicationStageRddOperationGraphResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SPARK_APPLICATION_ENVIRONMENT_INFO:
          serviceImpl.accessSparkApplicationEnvironmentInfo(
              (com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoResponse>)
                  responseObserver);
          break;
        case METHODID_SUMMARIZE_SPARK_APPLICATION_JOBS:
          serviceImpl.summarizeSparkApplicationJobs(
              (com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsResponse>)
                  responseObserver);
          break;
        case METHODID_SUMMARIZE_SPARK_APPLICATION_STAGES:
          serviceImpl.summarizeSparkApplicationStages(
              (com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesResponse>)
                  responseObserver);
          break;
        case METHODID_SUMMARIZE_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS:
          serviceImpl.summarizeSparkApplicationStageAttemptTasks(
              (com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksRequest)
                  request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1
                          .SummarizeSparkApplicationStageAttemptTasksResponse>)
                  responseObserver);
          break;
        case METHODID_SUMMARIZE_SPARK_APPLICATION_EXECUTORS:
          serviceImpl.summarizeSparkApplicationExecutors(
              (com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsResponse>)
                  responseObserver);
          break;
        case METHODID_SEARCH_SPARK_APPLICATION_NATIVE_SQL_QUERIES:
          serviceImpl.searchSparkApplicationNativeSqlQueries(
              (com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SPARK_APPLICATION_NATIVE_SQL_QUERY:
          serviceImpl.accessSparkApplicationNativeSqlQuery(
              (com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SPARK_APPLICATION_NATIVE_BUILD_INFO:
          serviceImpl.accessSparkApplicationNativeBuildInfo(
              (com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoResponse>)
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
            getCreateBatchMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.CreateBatchRequest,
                    com.google.longrunning.Operation>(service, METHODID_CREATE_BATCH)))
        .addMethod(
            getGetBatchMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.GetBatchRequest,
                    com.google.cloud.dataproc.v1.Batch>(service, METHODID_GET_BATCH)))
        .addMethod(
            getListBatchesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.ListBatchesRequest,
                    com.google.cloud.dataproc.v1.ListBatchesResponse>(
                    service, METHODID_LIST_BATCHES)))
        .addMethod(
            getDeleteBatchMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.DeleteBatchRequest, com.google.protobuf.Empty>(
                    service, METHODID_DELETE_BATCH)))
        .addMethod(
            getSearchSparkApplicationsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SearchSparkApplicationsRequest,
                    com.google.cloud.dataproc.v1.SearchSparkApplicationsResponse>(
                    service, METHODID_SEARCH_SPARK_APPLICATIONS)))
        .addMethod(
            getAccessSparkApplicationMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.AccessSparkApplicationRequest,
                    com.google.cloud.dataproc.v1.AccessSparkApplicationResponse>(
                    service, METHODID_ACCESS_SPARK_APPLICATION)))
        .addMethod(
            getSearchSparkApplicationJobsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SearchSparkApplicationJobsRequest,
                    com.google.cloud.dataproc.v1.SearchSparkApplicationJobsResponse>(
                    service, METHODID_SEARCH_SPARK_APPLICATION_JOBS)))
        .addMethod(
            getAccessSparkApplicationJobMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.AccessSparkApplicationJobRequest,
                    com.google.cloud.dataproc.v1.AccessSparkApplicationJobResponse>(
                    service, METHODID_ACCESS_SPARK_APPLICATION_JOB)))
        .addMethod(
            getSearchSparkApplicationStagesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SearchSparkApplicationStagesRequest,
                    com.google.cloud.dataproc.v1.SearchSparkApplicationStagesResponse>(
                    service, METHODID_SEARCH_SPARK_APPLICATION_STAGES)))
        .addMethod(
            getSearchSparkApplicationStageAttemptsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsRequest,
                    com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptsResponse>(
                    service, METHODID_SEARCH_SPARK_APPLICATION_STAGE_ATTEMPTS)))
        .addMethod(
            getAccessSparkApplicationStageAttemptMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptRequest,
                    com.google.cloud.dataproc.v1.AccessSparkApplicationStageAttemptResponse>(
                    service, METHODID_ACCESS_SPARK_APPLICATION_STAGE_ATTEMPT)))
        .addMethod(
            getSearchSparkApplicationStageAttemptTasksMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksRequest,
                    com.google.cloud.dataproc.v1.SearchSparkApplicationStageAttemptTasksResponse>(
                    service, METHODID_SEARCH_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS)))
        .addMethod(
            getSearchSparkApplicationExecutorsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsRequest,
                    com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorsResponse>(
                    service, METHODID_SEARCH_SPARK_APPLICATION_EXECUTORS)))
        .addMethod(
            getSearchSparkApplicationExecutorStageSummaryMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SearchSparkApplicationExecutorStageSummaryRequest,
                    com.google.cloud.dataproc.v1
                        .SearchSparkApplicationExecutorStageSummaryResponse>(
                    service, METHODID_SEARCH_SPARK_APPLICATION_EXECUTOR_STAGE_SUMMARY)))
        .addMethod(
            getSearchSparkApplicationSqlQueriesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesRequest,
                    com.google.cloud.dataproc.v1.SearchSparkApplicationSqlQueriesResponse>(
                    service, METHODID_SEARCH_SPARK_APPLICATION_SQL_QUERIES)))
        .addMethod(
            getAccessSparkApplicationSqlQueryMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryRequest,
                    com.google.cloud.dataproc.v1.AccessSparkApplicationSqlQueryResponse>(
                    service, METHODID_ACCESS_SPARK_APPLICATION_SQL_QUERY)))
        .addMethod(
            getAccessSparkApplicationSqlSparkPlanGraphMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphRequest,
                    com.google.cloud.dataproc.v1.AccessSparkApplicationSqlSparkPlanGraphResponse>(
                    service, METHODID_ACCESS_SPARK_APPLICATION_SQL_SPARK_PLAN_GRAPH)))
        .addMethod(
            getAccessSparkApplicationStageRddOperationGraphMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1
                        .AccessSparkApplicationStageRddOperationGraphRequest,
                    com.google.cloud.dataproc.v1
                        .AccessSparkApplicationStageRddOperationGraphResponse>(
                    service, METHODID_ACCESS_SPARK_APPLICATION_STAGE_RDD_OPERATION_GRAPH)))
        .addMethod(
            getAccessSparkApplicationEnvironmentInfoMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoRequest,
                    com.google.cloud.dataproc.v1.AccessSparkApplicationEnvironmentInfoResponse>(
                    service, METHODID_ACCESS_SPARK_APPLICATION_ENVIRONMENT_INFO)))
        .addMethod(
            getSummarizeSparkApplicationJobsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsRequest,
                    com.google.cloud.dataproc.v1.SummarizeSparkApplicationJobsResponse>(
                    service, METHODID_SUMMARIZE_SPARK_APPLICATION_JOBS)))
        .addMethod(
            getSummarizeSparkApplicationStagesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesRequest,
                    com.google.cloud.dataproc.v1.SummarizeSparkApplicationStagesResponse>(
                    service, METHODID_SUMMARIZE_SPARK_APPLICATION_STAGES)))
        .addMethod(
            getSummarizeSparkApplicationStageAttemptTasksMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SummarizeSparkApplicationStageAttemptTasksRequest,
                    com.google.cloud.dataproc.v1
                        .SummarizeSparkApplicationStageAttemptTasksResponse>(
                    service, METHODID_SUMMARIZE_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS)))
        .addMethod(
            getSummarizeSparkApplicationExecutorsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsRequest,
                    com.google.cloud.dataproc.v1.SummarizeSparkApplicationExecutorsResponse>(
                    service, METHODID_SUMMARIZE_SPARK_APPLICATION_EXECUTORS)))
        .addMethod(
            getSearchSparkApplicationNativeSqlQueriesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesRequest,
                    com.google.cloud.dataproc.v1.SearchSparkApplicationNativeSqlQueriesResponse>(
                    service, METHODID_SEARCH_SPARK_APPLICATION_NATIVE_SQL_QUERIES)))
        .addMethod(
            getAccessSparkApplicationNativeSqlQueryMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryRequest,
                    com.google.cloud.dataproc.v1.AccessSparkApplicationNativeSqlQueryResponse>(
                    service, METHODID_ACCESS_SPARK_APPLICATION_NATIVE_SQL_QUERY)))
        .addMethod(
            getAccessSparkApplicationNativeBuildInfoMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoRequest,
                    com.google.cloud.dataproc.v1.AccessSparkApplicationNativeBuildInfoResponse>(
                    service, METHODID_ACCESS_SPARK_APPLICATION_NATIVE_BUILD_INFO)))
        .build();
  }

  private abstract static class BatchControllerBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier,
          io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    BatchControllerBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.google.cloud.dataproc.v1.BatchesProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("BatchController");
    }
  }

  private static final class BatchControllerFileDescriptorSupplier
      extends BatchControllerBaseDescriptorSupplier {
    BatchControllerFileDescriptorSupplier() {}
  }

  private static final class BatchControllerMethodDescriptorSupplier
      extends BatchControllerBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    BatchControllerMethodDescriptorSupplier(java.lang.String methodName) {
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
      synchronized (BatchControllerGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor =
              result =
                  io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
                      .setSchemaDescriptor(new BatchControllerFileDescriptorSupplier())
                      .addMethod(getCreateBatchMethod())
                      .addMethod(getGetBatchMethod())
                      .addMethod(getListBatchesMethod())
                      .addMethod(getDeleteBatchMethod())
                      .addMethod(getSearchSparkApplicationsMethod())
                      .addMethod(getAccessSparkApplicationMethod())
                      .addMethod(getSearchSparkApplicationJobsMethod())
                      .addMethod(getAccessSparkApplicationJobMethod())
                      .addMethod(getSearchSparkApplicationStagesMethod())
                      .addMethod(getSearchSparkApplicationStageAttemptsMethod())
                      .addMethod(getAccessSparkApplicationStageAttemptMethod())
                      .addMethod(getSearchSparkApplicationStageAttemptTasksMethod())
                      .addMethod(getSearchSparkApplicationExecutorsMethod())
                      .addMethod(getSearchSparkApplicationExecutorStageSummaryMethod())
                      .addMethod(getSearchSparkApplicationSqlQueriesMethod())
                      .addMethod(getAccessSparkApplicationSqlQueryMethod())
                      .addMethod(getAccessSparkApplicationSqlSparkPlanGraphMethod())
                      .addMethod(getAccessSparkApplicationStageRddOperationGraphMethod())
                      .addMethod(getAccessSparkApplicationEnvironmentInfoMethod())
                      .addMethod(getSummarizeSparkApplicationJobsMethod())
                      .addMethod(getSummarizeSparkApplicationStagesMethod())
                      .addMethod(getSummarizeSparkApplicationStageAttemptTasksMethod())
                      .addMethod(getSummarizeSparkApplicationExecutorsMethod())
                      .addMethod(getSearchSparkApplicationNativeSqlQueriesMethod())
                      .addMethod(getAccessSparkApplicationNativeSqlQueryMethod())
                      .addMethod(getAccessSparkApplicationNativeBuildInfoMethod())
                      .build();
        }
      }
    }
    return result;
  }
}
