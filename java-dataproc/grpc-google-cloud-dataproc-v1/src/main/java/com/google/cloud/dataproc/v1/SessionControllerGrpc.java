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
 * The `SessionController` provides methods to manage interactive sessions.
 * </pre>
 */
@io.grpc.stub.annotations.GrpcGenerated
public final class SessionControllerGrpc {

  private SessionControllerGrpc() {}

  public static final java.lang.String SERVICE_NAME = "google.cloud.dataproc.v1.SessionController";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.CreateSessionRequest, com.google.longrunning.Operation>
      getCreateSessionMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CreateSession",
      requestType = com.google.cloud.dataproc.v1.CreateSessionRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.CreateSessionRequest, com.google.longrunning.Operation>
      getCreateSessionMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.CreateSessionRequest, com.google.longrunning.Operation>
        getCreateSessionMethod;
    if ((getCreateSessionMethod = SessionControllerGrpc.getCreateSessionMethod) == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getCreateSessionMethod = SessionControllerGrpc.getCreateSessionMethod) == null) {
          SessionControllerGrpc.getCreateSessionMethod =
              getCreateSessionMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.CreateSessionRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CreateSession"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.CreateSessionRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier("CreateSession"))
                      .build();
        }
      }
    }
    return getCreateSessionMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.GetSessionRequest, com.google.cloud.dataproc.v1.Session>
      getGetSessionMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetSession",
      requestType = com.google.cloud.dataproc.v1.GetSessionRequest.class,
      responseType = com.google.cloud.dataproc.v1.Session.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.GetSessionRequest, com.google.cloud.dataproc.v1.Session>
      getGetSessionMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.GetSessionRequest, com.google.cloud.dataproc.v1.Session>
        getGetSessionMethod;
    if ((getGetSessionMethod = SessionControllerGrpc.getGetSessionMethod) == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getGetSessionMethod = SessionControllerGrpc.getGetSessionMethod) == null) {
          SessionControllerGrpc.getGetSessionMethod =
              getGetSessionMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.GetSessionRequest,
                          com.google.cloud.dataproc.v1.Session>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetSession"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.GetSessionRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.Session.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier("GetSession"))
                      .build();
        }
      }
    }
    return getGetSessionMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.ListSessionsRequest,
          com.google.cloud.dataproc.v1.ListSessionsResponse>
      getListSessionsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ListSessions",
      requestType = com.google.cloud.dataproc.v1.ListSessionsRequest.class,
      responseType = com.google.cloud.dataproc.v1.ListSessionsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.ListSessionsRequest,
          com.google.cloud.dataproc.v1.ListSessionsResponse>
      getListSessionsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.ListSessionsRequest,
            com.google.cloud.dataproc.v1.ListSessionsResponse>
        getListSessionsMethod;
    if ((getListSessionsMethod = SessionControllerGrpc.getListSessionsMethod) == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getListSessionsMethod = SessionControllerGrpc.getListSessionsMethod) == null) {
          SessionControllerGrpc.getListSessionsMethod =
              getListSessionsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.ListSessionsRequest,
                          com.google.cloud.dataproc.v1.ListSessionsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ListSessions"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.ListSessionsRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.ListSessionsResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier("ListSessions"))
                      .build();
        }
      }
    }
    return getListSessionsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.TerminateSessionRequest, com.google.longrunning.Operation>
      getTerminateSessionMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "TerminateSession",
      requestType = com.google.cloud.dataproc.v1.TerminateSessionRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.TerminateSessionRequest, com.google.longrunning.Operation>
      getTerminateSessionMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.TerminateSessionRequest, com.google.longrunning.Operation>
        getTerminateSessionMethod;
    if ((getTerminateSessionMethod = SessionControllerGrpc.getTerminateSessionMethod) == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getTerminateSessionMethod = SessionControllerGrpc.getTerminateSessionMethod) == null) {
          SessionControllerGrpc.getTerminateSessionMethod =
              getTerminateSessionMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.TerminateSessionRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "TerminateSession"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.TerminateSessionRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier("TerminateSession"))
                      .build();
        }
      }
    }
    return getTerminateSessionMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.DeleteSessionRequest, com.google.longrunning.Operation>
      getDeleteSessionMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "DeleteSession",
      requestType = com.google.cloud.dataproc.v1.DeleteSessionRequest.class,
      responseType = com.google.longrunning.Operation.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.DeleteSessionRequest, com.google.longrunning.Operation>
      getDeleteSessionMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.DeleteSessionRequest, com.google.longrunning.Operation>
        getDeleteSessionMethod;
    if ((getDeleteSessionMethod = SessionControllerGrpc.getDeleteSessionMethod) == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getDeleteSessionMethod = SessionControllerGrpc.getDeleteSessionMethod) == null) {
          SessionControllerGrpc.getDeleteSessionMethod =
              getDeleteSessionMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.DeleteSessionRequest,
                          com.google.longrunning.Operation>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(generateFullMethodName(SERVICE_NAME, "DeleteSession"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.DeleteSessionRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.longrunning.Operation.getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier("DeleteSession"))
                      .build();
        }
      }
    }
    return getDeleteSessionMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsResponse>
      getSearchSessionSparkApplicationsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSessionSparkApplications",
      requestType = com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsRequest.class,
      responseType = com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsResponse>
      getSearchSessionSparkApplicationsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsRequest,
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsResponse>
        getSearchSessionSparkApplicationsMethod;
    if ((getSearchSessionSparkApplicationsMethod =
            SessionControllerGrpc.getSearchSessionSparkApplicationsMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getSearchSessionSparkApplicationsMethod =
                SessionControllerGrpc.getSearchSessionSparkApplicationsMethod)
            == null) {
          SessionControllerGrpc.getSearchSessionSparkApplicationsMethod =
              getSearchSessionSparkApplicationsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsRequest,
                          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "SearchSessionSparkApplications"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "SearchSessionSparkApplications"))
                      .build();
        }
      }
    }
    return getSearchSessionSparkApplicationsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationResponse>
      getAccessSessionSparkApplicationMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSessionSparkApplication",
      requestType = com.google.cloud.dataproc.v1.AccessSessionSparkApplicationRequest.class,
      responseType = com.google.cloud.dataproc.v1.AccessSessionSparkApplicationResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationResponse>
      getAccessSessionSparkApplicationMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationRequest,
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationResponse>
        getAccessSessionSparkApplicationMethod;
    if ((getAccessSessionSparkApplicationMethod =
            SessionControllerGrpc.getAccessSessionSparkApplicationMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getAccessSessionSparkApplicationMethod =
                SessionControllerGrpc.getAccessSessionSparkApplicationMethod)
            == null) {
          SessionControllerGrpc.getAccessSessionSparkApplicationMethod =
              getAccessSessionSparkApplicationMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.AccessSessionSparkApplicationRequest,
                          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "AccessSessionSparkApplication"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.AccessSessionSparkApplicationRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.AccessSessionSparkApplicationResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "AccessSessionSparkApplication"))
                      .build();
        }
      }
    }
    return getAccessSessionSparkApplicationMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsResponse>
      getSearchSessionSparkApplicationJobsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSessionSparkApplicationJobs",
      requestType = com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsRequest.class,
      responseType = com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsResponse>
      getSearchSessionSparkApplicationJobsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsRequest,
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsResponse>
        getSearchSessionSparkApplicationJobsMethod;
    if ((getSearchSessionSparkApplicationJobsMethod =
            SessionControllerGrpc.getSearchSessionSparkApplicationJobsMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getSearchSessionSparkApplicationJobsMethod =
                SessionControllerGrpc.getSearchSessionSparkApplicationJobsMethod)
            == null) {
          SessionControllerGrpc.getSearchSessionSparkApplicationJobsMethod =
              getSearchSessionSparkApplicationJobsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsRequest,
                          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "SearchSessionSparkApplicationJobs"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "SearchSessionSparkApplicationJobs"))
                      .build();
        }
      }
    }
    return getSearchSessionSparkApplicationJobsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobResponse>
      getAccessSessionSparkApplicationJobMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSessionSparkApplicationJob",
      requestType = com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobRequest.class,
      responseType = com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobResponse>
      getAccessSessionSparkApplicationJobMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobRequest,
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobResponse>
        getAccessSessionSparkApplicationJobMethod;
    if ((getAccessSessionSparkApplicationJobMethod =
            SessionControllerGrpc.getAccessSessionSparkApplicationJobMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getAccessSessionSparkApplicationJobMethod =
                SessionControllerGrpc.getAccessSessionSparkApplicationJobMethod)
            == null) {
          SessionControllerGrpc.getAccessSessionSparkApplicationJobMethod =
              getAccessSessionSparkApplicationJobMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobRequest,
                          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(SERVICE_NAME, "AccessSessionSparkApplicationJob"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "AccessSessionSparkApplicationJob"))
                      .build();
        }
      }
    }
    return getAccessSessionSparkApplicationJobMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesResponse>
      getSearchSessionSparkApplicationStagesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSessionSparkApplicationStages",
      requestType = com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesRequest.class,
      responseType = com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesResponse>
      getSearchSessionSparkApplicationStagesMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesRequest,
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesResponse>
        getSearchSessionSparkApplicationStagesMethod;
    if ((getSearchSessionSparkApplicationStagesMethod =
            SessionControllerGrpc.getSearchSessionSparkApplicationStagesMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getSearchSessionSparkApplicationStagesMethod =
                SessionControllerGrpc.getSearchSessionSparkApplicationStagesMethod)
            == null) {
          SessionControllerGrpc.getSearchSessionSparkApplicationStagesMethod =
              getSearchSessionSparkApplicationStagesMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesRequest,
                          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "SearchSessionSparkApplicationStages"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSessionSparkApplicationStagesRequest.getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSessionSparkApplicationStagesResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "SearchSessionSparkApplicationStages"))
                      .build();
        }
      }
    }
    return getSearchSessionSparkApplicationStagesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsResponse>
      getSearchSessionSparkApplicationStageAttemptsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSessionSparkApplicationStageAttempts",
      requestType =
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsResponse>
      getSearchSessionSparkApplicationStageAttemptsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsRequest,
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsResponse>
        getSearchSessionSparkApplicationStageAttemptsMethod;
    if ((getSearchSessionSparkApplicationStageAttemptsMethod =
            SessionControllerGrpc.getSearchSessionSparkApplicationStageAttemptsMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getSearchSessionSparkApplicationStageAttemptsMethod =
                SessionControllerGrpc.getSearchSessionSparkApplicationStageAttemptsMethod)
            == null) {
          SessionControllerGrpc.getSearchSessionSparkApplicationStageAttemptsMethod =
              getSearchSessionSparkApplicationStageAttemptsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1
                              .SearchSessionSparkApplicationStageAttemptsRequest,
                          com.google.cloud.dataproc.v1
                              .SearchSessionSparkApplicationStageAttemptsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "SearchSessionSparkApplicationStageAttempts"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSessionSparkApplicationStageAttemptsRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSessionSparkApplicationStageAttemptsResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "SearchSessionSparkApplicationStageAttempts"))
                      .build();
        }
      }
    }
    return getSearchSessionSparkApplicationStageAttemptsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptResponse>
      getAccessSessionSparkApplicationStageAttemptMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSessionSparkApplicationStageAttempt",
      requestType =
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptResponse>
      getAccessSessionSparkApplicationStageAttemptMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptRequest,
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptResponse>
        getAccessSessionSparkApplicationStageAttemptMethod;
    if ((getAccessSessionSparkApplicationStageAttemptMethod =
            SessionControllerGrpc.getAccessSessionSparkApplicationStageAttemptMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getAccessSessionSparkApplicationStageAttemptMethod =
                SessionControllerGrpc.getAccessSessionSparkApplicationStageAttemptMethod)
            == null) {
          SessionControllerGrpc.getAccessSessionSparkApplicationStageAttemptMethod =
              getAccessSessionSparkApplicationStageAttemptMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1
                              .AccessSessionSparkApplicationStageAttemptRequest,
                          com.google.cloud.dataproc.v1
                              .AccessSessionSparkApplicationStageAttemptResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "AccessSessionSparkApplicationStageAttempt"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSessionSparkApplicationStageAttemptRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSessionSparkApplicationStageAttemptResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "AccessSessionSparkApplicationStageAttempt"))
                      .build();
        }
      }
    }
    return getAccessSessionSparkApplicationStageAttemptMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksResponse>
      getSearchSessionSparkApplicationStageAttemptTasksMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSessionSparkApplicationStageAttemptTasks",
      requestType =
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksResponse>
      getSearchSessionSparkApplicationStageAttemptTasksMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksRequest,
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksResponse>
        getSearchSessionSparkApplicationStageAttemptTasksMethod;
    if ((getSearchSessionSparkApplicationStageAttemptTasksMethod =
            SessionControllerGrpc.getSearchSessionSparkApplicationStageAttemptTasksMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getSearchSessionSparkApplicationStageAttemptTasksMethod =
                SessionControllerGrpc.getSearchSessionSparkApplicationStageAttemptTasksMethod)
            == null) {
          SessionControllerGrpc.getSearchSessionSparkApplicationStageAttemptTasksMethod =
              getSearchSessionSparkApplicationStageAttemptTasksMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1
                              .SearchSessionSparkApplicationStageAttemptTasksRequest,
                          com.google.cloud.dataproc.v1
                              .SearchSessionSparkApplicationStageAttemptTasksResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "SearchSessionSparkApplicationStageAttemptTasks"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSessionSparkApplicationStageAttemptTasksRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSessionSparkApplicationStageAttemptTasksResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "SearchSessionSparkApplicationStageAttemptTasks"))
                      .build();
        }
      }
    }
    return getSearchSessionSparkApplicationStageAttemptTasksMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsResponse>
      getSearchSessionSparkApplicationExecutorsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSessionSparkApplicationExecutors",
      requestType =
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsResponse>
      getSearchSessionSparkApplicationExecutorsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsRequest,
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsResponse>
        getSearchSessionSparkApplicationExecutorsMethod;
    if ((getSearchSessionSparkApplicationExecutorsMethod =
            SessionControllerGrpc.getSearchSessionSparkApplicationExecutorsMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getSearchSessionSparkApplicationExecutorsMethod =
                SessionControllerGrpc.getSearchSessionSparkApplicationExecutorsMethod)
            == null) {
          SessionControllerGrpc.getSearchSessionSparkApplicationExecutorsMethod =
              getSearchSessionSparkApplicationExecutorsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsRequest,
                          com.google.cloud.dataproc.v1
                              .SearchSessionSparkApplicationExecutorsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "SearchSessionSparkApplicationExecutors"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSessionSparkApplicationExecutorsRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSessionSparkApplicationExecutorsResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "SearchSessionSparkApplicationExecutors"))
                      .build();
        }
      }
    }
    return getSearchSessionSparkApplicationExecutorsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryResponse>
      getSearchSessionSparkApplicationExecutorStageSummaryMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSessionSparkApplicationExecutorStageSummary",
      requestType =
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryRequest
              .class,
      responseType =
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryResponse
              .class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryResponse>
      getSearchSessionSparkApplicationExecutorStageSummaryMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryRequest,
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryResponse>
        getSearchSessionSparkApplicationExecutorStageSummaryMethod;
    if ((getSearchSessionSparkApplicationExecutorStageSummaryMethod =
            SessionControllerGrpc.getSearchSessionSparkApplicationExecutorStageSummaryMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getSearchSessionSparkApplicationExecutorStageSummaryMethod =
                SessionControllerGrpc.getSearchSessionSparkApplicationExecutorStageSummaryMethod)
            == null) {
          SessionControllerGrpc.getSearchSessionSparkApplicationExecutorStageSummaryMethod =
              getSearchSessionSparkApplicationExecutorStageSummaryMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1
                              .SearchSessionSparkApplicationExecutorStageSummaryRequest,
                          com.google.cloud.dataproc.v1
                              .SearchSessionSparkApplicationExecutorStageSummaryResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "SearchSessionSparkApplicationExecutorStageSummary"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSessionSparkApplicationExecutorStageSummaryRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSessionSparkApplicationExecutorStageSummaryResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "SearchSessionSparkApplicationExecutorStageSummary"))
                      .build();
        }
      }
    }
    return getSearchSessionSparkApplicationExecutorStageSummaryMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesResponse>
      getSearchSessionSparkApplicationSqlQueriesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSessionSparkApplicationSqlQueries",
      requestType =
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesResponse>
      getSearchSessionSparkApplicationSqlQueriesMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesRequest,
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesResponse>
        getSearchSessionSparkApplicationSqlQueriesMethod;
    if ((getSearchSessionSparkApplicationSqlQueriesMethod =
            SessionControllerGrpc.getSearchSessionSparkApplicationSqlQueriesMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getSearchSessionSparkApplicationSqlQueriesMethod =
                SessionControllerGrpc.getSearchSessionSparkApplicationSqlQueriesMethod)
            == null) {
          SessionControllerGrpc.getSearchSessionSparkApplicationSqlQueriesMethod =
              getSearchSessionSparkApplicationSqlQueriesMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesRequest,
                          com.google.cloud.dataproc.v1
                              .SearchSessionSparkApplicationSqlQueriesResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "SearchSessionSparkApplicationSqlQueries"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSessionSparkApplicationSqlQueriesRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSessionSparkApplicationSqlQueriesResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "SearchSessionSparkApplicationSqlQueries"))
                      .build();
        }
      }
    }
    return getSearchSessionSparkApplicationSqlQueriesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryResponse>
      getAccessSessionSparkApplicationSqlQueryMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSessionSparkApplicationSqlQuery",
      requestType = com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryResponse>
      getAccessSessionSparkApplicationSqlQueryMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryRequest,
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryResponse>
        getAccessSessionSparkApplicationSqlQueryMethod;
    if ((getAccessSessionSparkApplicationSqlQueryMethod =
            SessionControllerGrpc.getAccessSessionSparkApplicationSqlQueryMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getAccessSessionSparkApplicationSqlQueryMethod =
                SessionControllerGrpc.getAccessSessionSparkApplicationSqlQueryMethod)
            == null) {
          SessionControllerGrpc.getAccessSessionSparkApplicationSqlQueryMethod =
              getAccessSessionSparkApplicationSqlQueryMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryRequest,
                          com.google.cloud.dataproc.v1
                              .AccessSessionSparkApplicationSqlQueryResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "AccessSessionSparkApplicationSqlQuery"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSessionSparkApplicationSqlQueryRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSessionSparkApplicationSqlQueryResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "AccessSessionSparkApplicationSqlQuery"))
                      .build();
        }
      }
    }
    return getAccessSessionSparkApplicationSqlQueryMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
      getAccessSessionSparkApplicationSqlSparkPlanGraphMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSessionSparkApplicationSqlSparkPlanGraph",
      requestType =
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
      getAccessSessionSparkApplicationSqlSparkPlanGraphMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
        getAccessSessionSparkApplicationSqlSparkPlanGraphMethod;
    if ((getAccessSessionSparkApplicationSqlSparkPlanGraphMethod =
            SessionControllerGrpc.getAccessSessionSparkApplicationSqlSparkPlanGraphMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getAccessSessionSparkApplicationSqlSparkPlanGraphMethod =
                SessionControllerGrpc.getAccessSessionSparkApplicationSqlSparkPlanGraphMethod)
            == null) {
          SessionControllerGrpc.getAccessSessionSparkApplicationSqlSparkPlanGraphMethod =
              getAccessSessionSparkApplicationSqlSparkPlanGraphMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1
                              .AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
                          com.google.cloud.dataproc.v1
                              .AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "AccessSessionSparkApplicationSqlSparkPlanGraph"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSessionSparkApplicationSqlSparkPlanGraphRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSessionSparkApplicationSqlSparkPlanGraphResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "AccessSessionSparkApplicationSqlSparkPlanGraph"))
                      .build();
        }
      }
    }
    return getAccessSessionSparkApplicationSqlSparkPlanGraphMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageRddOperationGraphRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageRddOperationGraphResponse>
      getAccessSessionSparkApplicationStageRddOperationGraphMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSessionSparkApplicationStageRddOperationGraph",
      requestType =
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageRddOperationGraphRequest
              .class,
      responseType =
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageRddOperationGraphResponse
              .class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageRddOperationGraphRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageRddOperationGraphResponse>
      getAccessSessionSparkApplicationStageRddOperationGraphMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageRddOperationGraphRequest,
            com.google.cloud.dataproc.v1
                .AccessSessionSparkApplicationStageRddOperationGraphResponse>
        getAccessSessionSparkApplicationStageRddOperationGraphMethod;
    if ((getAccessSessionSparkApplicationStageRddOperationGraphMethod =
            SessionControllerGrpc.getAccessSessionSparkApplicationStageRddOperationGraphMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getAccessSessionSparkApplicationStageRddOperationGraphMethod =
                SessionControllerGrpc.getAccessSessionSparkApplicationStageRddOperationGraphMethod)
            == null) {
          SessionControllerGrpc.getAccessSessionSparkApplicationStageRddOperationGraphMethod =
              getAccessSessionSparkApplicationStageRddOperationGraphMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1
                              .AccessSessionSparkApplicationStageRddOperationGraphRequest,
                          com.google.cloud.dataproc.v1
                              .AccessSessionSparkApplicationStageRddOperationGraphResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "AccessSessionSparkApplicationStageRddOperationGraph"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSessionSparkApplicationStageRddOperationGraphRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSessionSparkApplicationStageRddOperationGraphResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "AccessSessionSparkApplicationStageRddOperationGraph"))
                      .build();
        }
      }
    }
    return getAccessSessionSparkApplicationStageRddOperationGraphMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoResponse>
      getAccessSessionSparkApplicationEnvironmentInfoMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSessionSparkApplicationEnvironmentInfo",
      requestType =
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoResponse>
      getAccessSessionSparkApplicationEnvironmentInfoMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoRequest,
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoResponse>
        getAccessSessionSparkApplicationEnvironmentInfoMethod;
    if ((getAccessSessionSparkApplicationEnvironmentInfoMethod =
            SessionControllerGrpc.getAccessSessionSparkApplicationEnvironmentInfoMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getAccessSessionSparkApplicationEnvironmentInfoMethod =
                SessionControllerGrpc.getAccessSessionSparkApplicationEnvironmentInfoMethod)
            == null) {
          SessionControllerGrpc.getAccessSessionSparkApplicationEnvironmentInfoMethod =
              getAccessSessionSparkApplicationEnvironmentInfoMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1
                              .AccessSessionSparkApplicationEnvironmentInfoRequest,
                          com.google.cloud.dataproc.v1
                              .AccessSessionSparkApplicationEnvironmentInfoResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "AccessSessionSparkApplicationEnvironmentInfo"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSessionSparkApplicationEnvironmentInfoRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSessionSparkApplicationEnvironmentInfoResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "AccessSessionSparkApplicationEnvironmentInfo"))
                      .build();
        }
      }
    }
    return getAccessSessionSparkApplicationEnvironmentInfoMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsRequest,
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsResponse>
      getSummarizeSessionSparkApplicationJobsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SummarizeSessionSparkApplicationJobs",
      requestType = com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsRequest,
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsResponse>
      getSummarizeSessionSparkApplicationJobsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsRequest,
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsResponse>
        getSummarizeSessionSparkApplicationJobsMethod;
    if ((getSummarizeSessionSparkApplicationJobsMethod =
            SessionControllerGrpc.getSummarizeSessionSparkApplicationJobsMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getSummarizeSessionSparkApplicationJobsMethod =
                SessionControllerGrpc.getSummarizeSessionSparkApplicationJobsMethod)
            == null) {
          SessionControllerGrpc.getSummarizeSessionSparkApplicationJobsMethod =
              getSummarizeSessionSparkApplicationJobsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsRequest,
                          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "SummarizeSessionSparkApplicationJobs"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SummarizeSessionSparkApplicationJobsRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SummarizeSessionSparkApplicationJobsResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "SummarizeSessionSparkApplicationJobs"))
                      .build();
        }
      }
    }
    return getSummarizeSessionSparkApplicationJobsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesRequest,
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesResponse>
      getSummarizeSessionSparkApplicationStagesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SummarizeSessionSparkApplicationStages",
      requestType =
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesRequest,
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesResponse>
      getSummarizeSessionSparkApplicationStagesMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesRequest,
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesResponse>
        getSummarizeSessionSparkApplicationStagesMethod;
    if ((getSummarizeSessionSparkApplicationStagesMethod =
            SessionControllerGrpc.getSummarizeSessionSparkApplicationStagesMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getSummarizeSessionSparkApplicationStagesMethod =
                SessionControllerGrpc.getSummarizeSessionSparkApplicationStagesMethod)
            == null) {
          SessionControllerGrpc.getSummarizeSessionSparkApplicationStagesMethod =
              getSummarizeSessionSparkApplicationStagesMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesRequest,
                          com.google.cloud.dataproc.v1
                              .SummarizeSessionSparkApplicationStagesResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "SummarizeSessionSparkApplicationStages"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SummarizeSessionSparkApplicationStagesRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SummarizeSessionSparkApplicationStagesResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "SummarizeSessionSparkApplicationStages"))
                      .build();
        }
      }
    }
    return getSummarizeSessionSparkApplicationStagesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksRequest,
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksResponse>
      getSummarizeSessionSparkApplicationStageAttemptTasksMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SummarizeSessionSparkApplicationStageAttemptTasks",
      requestType =
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksRequest
              .class,
      responseType =
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksResponse
              .class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksRequest,
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksResponse>
      getSummarizeSessionSparkApplicationStageAttemptTasksMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksRequest,
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksResponse>
        getSummarizeSessionSparkApplicationStageAttemptTasksMethod;
    if ((getSummarizeSessionSparkApplicationStageAttemptTasksMethod =
            SessionControllerGrpc.getSummarizeSessionSparkApplicationStageAttemptTasksMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getSummarizeSessionSparkApplicationStageAttemptTasksMethod =
                SessionControllerGrpc.getSummarizeSessionSparkApplicationStageAttemptTasksMethod)
            == null) {
          SessionControllerGrpc.getSummarizeSessionSparkApplicationStageAttemptTasksMethod =
              getSummarizeSessionSparkApplicationStageAttemptTasksMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1
                              .SummarizeSessionSparkApplicationStageAttemptTasksRequest,
                          com.google.cloud.dataproc.v1
                              .SummarizeSessionSparkApplicationStageAttemptTasksResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "SummarizeSessionSparkApplicationStageAttemptTasks"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SummarizeSessionSparkApplicationStageAttemptTasksRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SummarizeSessionSparkApplicationStageAttemptTasksResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "SummarizeSessionSparkApplicationStageAttemptTasks"))
                      .build();
        }
      }
    }
    return getSummarizeSessionSparkApplicationStageAttemptTasksMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsRequest,
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsResponse>
      getSummarizeSessionSparkApplicationExecutorsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SummarizeSessionSparkApplicationExecutors",
      requestType =
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsRequest,
          com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsResponse>
      getSummarizeSessionSparkApplicationExecutorsMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsRequest,
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsResponse>
        getSummarizeSessionSparkApplicationExecutorsMethod;
    if ((getSummarizeSessionSparkApplicationExecutorsMethod =
            SessionControllerGrpc.getSummarizeSessionSparkApplicationExecutorsMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getSummarizeSessionSparkApplicationExecutorsMethod =
                SessionControllerGrpc.getSummarizeSessionSparkApplicationExecutorsMethod)
            == null) {
          SessionControllerGrpc.getSummarizeSessionSparkApplicationExecutorsMethod =
              getSummarizeSessionSparkApplicationExecutorsMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1
                              .SummarizeSessionSparkApplicationExecutorsRequest,
                          com.google.cloud.dataproc.v1
                              .SummarizeSessionSparkApplicationExecutorsResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "SummarizeSessionSparkApplicationExecutors"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SummarizeSessionSparkApplicationExecutorsRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SummarizeSessionSparkApplicationExecutorsResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "SummarizeSessionSparkApplicationExecutors"))
                      .build();
        }
      }
    }
    return getSummarizeSessionSparkApplicationExecutorsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesResponse>
      getSearchSessionSparkApplicationNativeSqlQueriesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SearchSessionSparkApplicationNativeSqlQueries",
      requestType =
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesRequest,
          com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesResponse>
      getSearchSessionSparkApplicationNativeSqlQueriesMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesRequest,
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesResponse>
        getSearchSessionSparkApplicationNativeSqlQueriesMethod;
    if ((getSearchSessionSparkApplicationNativeSqlQueriesMethod =
            SessionControllerGrpc.getSearchSessionSparkApplicationNativeSqlQueriesMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getSearchSessionSparkApplicationNativeSqlQueriesMethod =
                SessionControllerGrpc.getSearchSessionSparkApplicationNativeSqlQueriesMethod)
            == null) {
          SessionControllerGrpc.getSearchSessionSparkApplicationNativeSqlQueriesMethod =
              getSearchSessionSparkApplicationNativeSqlQueriesMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1
                              .SearchSessionSparkApplicationNativeSqlQueriesRequest,
                          com.google.cloud.dataproc.v1
                              .SearchSessionSparkApplicationNativeSqlQueriesResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "SearchSessionSparkApplicationNativeSqlQueries"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSessionSparkApplicationNativeSqlQueriesRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .SearchSessionSparkApplicationNativeSqlQueriesResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "SearchSessionSparkApplicationNativeSqlQueries"))
                      .build();
        }
      }
    }
    return getSearchSessionSparkApplicationNativeSqlQueriesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryResponse>
      getAccessSessionSparkApplicationNativeSqlQueryMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSessionSparkApplicationNativeSqlQuery",
      requestType =
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryResponse>
      getAccessSessionSparkApplicationNativeSqlQueryMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryRequest,
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryResponse>
        getAccessSessionSparkApplicationNativeSqlQueryMethod;
    if ((getAccessSessionSparkApplicationNativeSqlQueryMethod =
            SessionControllerGrpc.getAccessSessionSparkApplicationNativeSqlQueryMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getAccessSessionSparkApplicationNativeSqlQueryMethod =
                SessionControllerGrpc.getAccessSessionSparkApplicationNativeSqlQueryMethod)
            == null) {
          SessionControllerGrpc.getAccessSessionSparkApplicationNativeSqlQueryMethod =
              getAccessSessionSparkApplicationNativeSqlQueryMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1
                              .AccessSessionSparkApplicationNativeSqlQueryRequest,
                          com.google.cloud.dataproc.v1
                              .AccessSessionSparkApplicationNativeSqlQueryResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "AccessSessionSparkApplicationNativeSqlQuery"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSessionSparkApplicationNativeSqlQueryRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSessionSparkApplicationNativeSqlQueryResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "AccessSessionSparkApplicationNativeSqlQuery"))
                      .build();
        }
      }
    }
    return getAccessSessionSparkApplicationNativeSqlQueryMethod;
  }

  private static volatile io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoResponse>
      getAccessSessionSparkApplicationNativeBuildInfoMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AccessSessionSparkApplicationNativeBuildInfo",
      requestType =
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoRequest.class,
      responseType =
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoRequest,
          com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoResponse>
      getAccessSessionSparkApplicationNativeBuildInfoMethod() {
    io.grpc.MethodDescriptor<
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoRequest,
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoResponse>
        getAccessSessionSparkApplicationNativeBuildInfoMethod;
    if ((getAccessSessionSparkApplicationNativeBuildInfoMethod =
            SessionControllerGrpc.getAccessSessionSparkApplicationNativeBuildInfoMethod)
        == null) {
      synchronized (SessionControllerGrpc.class) {
        if ((getAccessSessionSparkApplicationNativeBuildInfoMethod =
                SessionControllerGrpc.getAccessSessionSparkApplicationNativeBuildInfoMethod)
            == null) {
          SessionControllerGrpc.getAccessSessionSparkApplicationNativeBuildInfoMethod =
              getAccessSessionSparkApplicationNativeBuildInfoMethod =
                  io.grpc.MethodDescriptor
                      .<com.google.cloud.dataproc.v1
                              .AccessSessionSparkApplicationNativeBuildInfoRequest,
                          com.google.cloud.dataproc.v1
                              .AccessSessionSparkApplicationNativeBuildInfoResponse>
                          newBuilder()
                      .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
                      .setFullMethodName(
                          generateFullMethodName(
                              SERVICE_NAME, "AccessSessionSparkApplicationNativeBuildInfo"))
                      .setSampledToLocalTracing(true)
                      .setRequestMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSessionSparkApplicationNativeBuildInfoRequest
                                  .getDefaultInstance()))
                      .setResponseMarshaller(
                          io.grpc.protobuf.ProtoUtils.marshaller(
                              com.google.cloud.dataproc.v1
                                  .AccessSessionSparkApplicationNativeBuildInfoResponse
                                  .getDefaultInstance()))
                      .setSchemaDescriptor(
                          new SessionControllerMethodDescriptorSupplier(
                              "AccessSessionSparkApplicationNativeBuildInfo"))
                      .build();
        }
      }
    }
    return getAccessSessionSparkApplicationNativeBuildInfoMethod;
  }

  /** Creates a new async stub that supports all call types for the service */
  public static SessionControllerStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<SessionControllerStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<SessionControllerStub>() {
          @java.lang.Override
          public SessionControllerStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new SessionControllerStub(channel, callOptions);
          }
        };
    return SessionControllerStub.newStub(factory, channel);
  }

  /** Creates a new blocking-style stub that supports all types of calls on the service */
  public static SessionControllerBlockingV2Stub newBlockingV2Stub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<SessionControllerBlockingV2Stub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<SessionControllerBlockingV2Stub>() {
          @java.lang.Override
          public SessionControllerBlockingV2Stub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new SessionControllerBlockingV2Stub(channel, callOptions);
          }
        };
    return SessionControllerBlockingV2Stub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static SessionControllerBlockingStub newBlockingStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<SessionControllerBlockingStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<SessionControllerBlockingStub>() {
          @java.lang.Override
          public SessionControllerBlockingStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new SessionControllerBlockingStub(channel, callOptions);
          }
        };
    return SessionControllerBlockingStub.newStub(factory, channel);
  }

  /** Creates a new ListenableFuture-style stub that supports unary calls on the service */
  public static SessionControllerFutureStub newFutureStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<SessionControllerFutureStub> factory =
        new io.grpc.stub.AbstractStub.StubFactory<SessionControllerFutureStub>() {
          @java.lang.Override
          public SessionControllerFutureStub newStub(
              io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
            return new SessionControllerFutureStub(channel, callOptions);
          }
        };
    return SessionControllerFutureStub.newStub(factory, channel);
  }

  /**
   *
   *
   * <pre>
   * The `SessionController` provides methods to manage interactive sessions.
   * </pre>
   */
  public interface AsyncService {

    /**
     *
     *
     * <pre>
     * Create an interactive session asynchronously.
     * </pre>
     */
    default void createSession(
        com.google.cloud.dataproc.v1.CreateSessionRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getCreateSessionMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Gets the resource representation for an interactive session.
     * </pre>
     */
    default void getSession(
        com.google.cloud.dataproc.v1.GetSessionRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.Session> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetSessionMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists interactive sessions.
     * </pre>
     */
    default void listSessions(
        com.google.cloud.dataproc.v1.ListSessionsRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.ListSessionsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getListSessionsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Terminates the interactive session.
     * </pre>
     */
    default void terminateSession(
        com.google.cloud.dataproc.v1.TerminateSessionRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getTerminateSessionMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes the interactive session resource. If the session is not in terminal
     * state, it is terminated, and then deleted.
     * </pre>
     */
    default void deleteSession(
        com.google.cloud.dataproc.v1.DeleteSessionRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getDeleteSessionMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information and list of Spark Applications corresponding
     * to a session
     * </pre>
     */
    default void searchSessionSparkApplications(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSessionSparkApplicationsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information corresponding to a single Spark Application.
     * </pre>
     */
    default void accessSessionSparkApplication(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSessionSparkApplicationResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSessionSparkApplicationMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain list of spark jobs corresponding to a Spark Application.
     * </pre>
     */
    default void searchSessionSparkApplicationJobs(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSessionSparkApplicationJobsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark job for a Spark Application.
     * </pre>
     */
    default void accessSessionSparkApplicationJob(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSessionSparkApplicationJobMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to stages for a Spark Application.
     * </pre>
     */
    default void searchSessionSparkApplicationStages(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSessionSparkApplicationStagesMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark stage attempts for a Spark
     * Application.
     * </pre>
     */
    default void searchSessionSparkApplicationStageAttempts(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSessionSparkApplicationStageAttemptsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark stage attempt for a Spark Application.
     * </pre>
     */
    default void accessSessionSparkApplicationStageAttempt(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSessionSparkApplicationStageAttemptMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to tasks for a spark stage attempt for a Spark
     * Application.
     * </pre>
     */
    default void searchSessionSparkApplicationStageAttemptTasks(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSessionSparkApplicationStageAttemptTasksMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to executors for a Spark Application.
     * </pre>
     */
    default void searchSessionSparkApplicationExecutors(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSessionSparkApplicationExecutorsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain executor summary with respect to a spark stage attempt.
     * </pre>
     */
    default void searchSessionSparkApplicationExecutorStageSummary(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryRequest
            request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1
                    .SearchSessionSparkApplicationExecutorStageSummaryResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSessionSparkApplicationExecutorStageSummaryMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to SQL Queries for a Spark Application.
     * </pre>
     */
    default void searchSessionSparkApplicationSqlQueries(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSessionSparkApplicationSqlQueriesMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a particular SQL Query for a Spark
     * Application.
     * </pre>
     */
    default void accessSessionSparkApplicationSqlQuery(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSessionSparkApplicationSqlQueryMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain Spark Plan Graph for a Spark Application SQL execution. Limits
     * the number of clusters returned as part of the graph to 10000.
     * </pre>
     */
    default void accessSessionSparkApplicationSqlSparkPlanGraph(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSessionSparkApplicationSqlSparkPlanGraphMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain RDD operation graph for a Spark Application Stage. Limits
     * the number of clusters returned as part of the graph to 10000.
     * </pre>
     */
    default void accessSessionSparkApplicationStageRddOperationGraph(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageRddOperationGraphRequest
            request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1
                    .AccessSessionSparkApplicationStageRddOperationGraphResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSessionSparkApplicationStageRddOperationGraphMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain environment details for a Spark Application
     * </pre>
     */
    default void accessSessionSparkApplicationEnvironmentInfo(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSessionSparkApplicationEnvironmentInfoMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Jobs for a Spark Application
     * </pre>
     */
    default void summarizeSessionSparkApplicationJobs(
        com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSummarizeSessionSparkApplicationJobsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Stages for a Spark Application
     * </pre>
     */
    default void summarizeSessionSparkApplicationStages(
        com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSummarizeSessionSparkApplicationStagesMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Tasks for a Spark Application Stage Attempt
     * </pre>
     */
    default void summarizeSessionSparkApplicationStageAttemptTasks(
        com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksRequest
            request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1
                    .SummarizeSessionSparkApplicationStageAttemptTasksResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSummarizeSessionSparkApplicationStageAttemptTasksMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Executor Summary for a Spark Application
     * </pre>
     */
    default void summarizeSessionSparkApplicationExecutors(
        com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSummarizeSessionSparkApplicationExecutorsMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to Native SQL Queries for a Spark Application.
     * </pre>
     */
    default void searchSessionSparkApplicationNativeSqlQueries(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getSearchSessionSparkApplicationNativeSqlQueriesMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a particular Native SQL Query for a Spark
     * Application.
     * </pre>
     */
    default void accessSessionSparkApplicationNativeSqlQuery(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSessionSparkApplicationNativeSqlQueryMethod(), responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to Native Build Information for a Spark
     * Application.
     * </pre>
     */
    default void accessSessionSparkApplicationNativeBuildInfo(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoResponse>
            responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
          getAccessSessionSparkApplicationNativeBuildInfoMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service SessionController.
   *
   * <pre>
   * The `SessionController` provides methods to manage interactive sessions.
   * </pre>
   */
  public abstract static class SessionControllerImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override
    public final io.grpc.ServerServiceDefinition bindService() {
      return SessionControllerGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service SessionController.
   *
   * <pre>
   * The `SessionController` provides methods to manage interactive sessions.
   * </pre>
   */
  public static final class SessionControllerStub
      extends io.grpc.stub.AbstractAsyncStub<SessionControllerStub> {
    private SessionControllerStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected SessionControllerStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new SessionControllerStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Create an interactive session asynchronously.
     * </pre>
     */
    public void createSession(
        com.google.cloud.dataproc.v1.CreateSessionRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCreateSessionMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Gets the resource representation for an interactive session.
     * </pre>
     */
    public void getSession(
        com.google.cloud.dataproc.v1.GetSessionRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.Session> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetSessionMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Lists interactive sessions.
     * </pre>
     */
    public void listSessions(
        com.google.cloud.dataproc.v1.ListSessionsRequest request,
        io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.ListSessionsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getListSessionsMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Terminates the interactive session.
     * </pre>
     */
    public void terminateSession(
        com.google.cloud.dataproc.v1.TerminateSessionRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getTerminateSessionMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Deletes the interactive session resource. If the session is not in terminal
     * state, it is terminated, and then deleted.
     * </pre>
     */
    public void deleteSession(
        com.google.cloud.dataproc.v1.DeleteSessionRequest request,
        io.grpc.stub.StreamObserver<com.google.longrunning.Operation> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getDeleteSessionMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information and list of Spark Applications corresponding
     * to a session
     * </pre>
     */
    public void searchSessionSparkApplications(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSearchSessionSparkApplicationsMethod(), getCallOptions()),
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
    public void accessSessionSparkApplication(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSessionSparkApplicationResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAccessSessionSparkApplicationMethod(), getCallOptions()),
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
    public void searchSessionSparkApplicationJobs(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSearchSessionSparkApplicationJobsMethod(), getCallOptions()),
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
    public void accessSessionSparkApplicationJob(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAccessSessionSparkApplicationJobMethod(), getCallOptions()),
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
    public void searchSessionSparkApplicationStages(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSearchSessionSparkApplicationStagesMethod(), getCallOptions()),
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
    public void searchSessionSparkApplicationStageAttempts(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(getSearchSessionSparkApplicationStageAttemptsMethod(), getCallOptions()),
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
    public void accessSessionSparkApplicationStageAttempt(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(getAccessSessionSparkApplicationStageAttemptMethod(), getCallOptions()),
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
    public void searchSessionSparkApplicationStageAttemptTasks(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(getSearchSessionSparkApplicationStageAttemptTasksMethod(), getCallOptions()),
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
    public void searchSessionSparkApplicationExecutors(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSearchSessionSparkApplicationExecutorsMethod(), getCallOptions()),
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
    public void searchSessionSparkApplicationExecutorStageSummary(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryRequest
            request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1
                    .SearchSessionSparkApplicationExecutorStageSummaryResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(
                  getSearchSessionSparkApplicationExecutorStageSummaryMethod(), getCallOptions()),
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
    public void searchSessionSparkApplicationSqlQueries(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(getSearchSessionSparkApplicationSqlQueriesMethod(), getCallOptions()),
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
    public void accessSessionSparkApplicationSqlQuery(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAccessSessionSparkApplicationSqlQueryMethod(), getCallOptions()),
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
    public void accessSessionSparkApplicationSqlSparkPlanGraph(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(getAccessSessionSparkApplicationSqlSparkPlanGraphMethod(), getCallOptions()),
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
    public void accessSessionSparkApplicationStageRddOperationGraph(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageRddOperationGraphRequest
            request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1
                    .AccessSessionSparkApplicationStageRddOperationGraphResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(
                  getAccessSessionSparkApplicationStageRddOperationGraphMethod(), getCallOptions()),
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
    public void accessSessionSparkApplicationEnvironmentInfo(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(getAccessSessionSparkApplicationEnvironmentInfoMethod(), getCallOptions()),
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
    public void summarizeSessionSparkApplicationJobs(
        com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSummarizeSessionSparkApplicationJobsMethod(), getCallOptions()),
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
    public void summarizeSessionSparkApplicationStages(
        com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSummarizeSessionSparkApplicationStagesMethod(), getCallOptions()),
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
    public void summarizeSessionSparkApplicationStageAttemptTasks(
        com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksRequest
            request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1
                    .SummarizeSessionSparkApplicationStageAttemptTasksResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(
                  getSummarizeSessionSparkApplicationStageAttemptTasksMethod(), getCallOptions()),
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
    public void summarizeSessionSparkApplicationExecutors(
        com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(getSummarizeSessionSparkApplicationExecutorsMethod(), getCallOptions()),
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
    public void searchSessionSparkApplicationNativeSqlQueries(
        com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(getSearchSessionSparkApplicationNativeSqlQueriesMethod(), getCallOptions()),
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
    public void accessSessionSparkApplicationNativeSqlQuery(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(getAccessSessionSparkApplicationNativeSqlQueryMethod(), getCallOptions()),
          request,
          responseObserver);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to Native Build Information for a Spark
     * Application.
     * </pre>
     */
    public void accessSessionSparkApplicationNativeBuildInfo(
        com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoRequest request,
        io.grpc.stub.StreamObserver<
                com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoResponse>
            responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel()
              .newCall(getAccessSessionSparkApplicationNativeBuildInfoMethod(), getCallOptions()),
          request,
          responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service SessionController.
   *
   * <pre>
   * The `SessionController` provides methods to manage interactive sessions.
   * </pre>
   */
  public static final class SessionControllerBlockingV2Stub
      extends io.grpc.stub.AbstractBlockingStub<SessionControllerBlockingV2Stub> {
    private SessionControllerBlockingV2Stub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected SessionControllerBlockingV2Stub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new SessionControllerBlockingV2Stub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Create an interactive session asynchronously.
     * </pre>
     */
    public com.google.longrunning.Operation createSession(
        com.google.cloud.dataproc.v1.CreateSessionRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getCreateSessionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Gets the resource representation for an interactive session.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.Session getSession(
        com.google.cloud.dataproc.v1.GetSessionRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getGetSessionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists interactive sessions.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.ListSessionsResponse listSessions(
        com.google.cloud.dataproc.v1.ListSessionsRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getListSessionsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Terminates the interactive session.
     * </pre>
     */
    public com.google.longrunning.Operation terminateSession(
        com.google.cloud.dataproc.v1.TerminateSessionRequest request)
        throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getTerminateSessionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes the interactive session resource. If the session is not in terminal
     * state, it is terminated, and then deleted.
     * </pre>
     */
    public com.google.longrunning.Operation deleteSession(
        com.google.cloud.dataproc.v1.DeleteSessionRequest request) throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getDeleteSessionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information and list of Spark Applications corresponding
     * to a session
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsResponse
        searchSessionSparkApplications(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSearchSessionSparkApplicationsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information corresponding to a single Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationResponse
        accessSessionSparkApplication(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getAccessSessionSparkApplicationMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain list of spark jobs corresponding to a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsResponse
        searchSessionSparkApplicationJobs(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSearchSessionSparkApplicationJobsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark job for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobResponse
        accessSessionSparkApplicationJob(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getAccessSessionSparkApplicationJobMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to stages for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesResponse
        searchSessionSparkApplicationStages(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSearchSessionSparkApplicationStagesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark stage attempts for a Spark
     * Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsResponse
        searchSessionSparkApplicationStageAttempts(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getSearchSessionSparkApplicationStageAttemptsMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark stage attempt for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptResponse
        accessSessionSparkApplicationStageAttempt(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getAccessSessionSparkApplicationStageAttemptMethod(),
          getCallOptions(),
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
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksResponse
        searchSessionSparkApplicationStageAttemptTasks(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksRequest
                request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getSearchSessionSparkApplicationStageAttemptTasksMethod(),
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
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsResponse
        searchSessionSparkApplicationExecutors(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getSearchSessionSparkApplicationExecutorsMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain executor summary with respect to a spark stage attempt.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryResponse
        searchSessionSparkApplicationExecutorStageSummary(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryRequest
                request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getSearchSessionSparkApplicationExecutorStageSummaryMethod(),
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
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesResponse
        searchSessionSparkApplicationSqlQueries(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getSearchSessionSparkApplicationSqlQueriesMethod(),
          getCallOptions(),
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
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryResponse
        accessSessionSparkApplicationSqlQuery(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getAccessSessionSparkApplicationSqlQueryMethod(),
          getCallOptions(),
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
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphResponse
        accessSessionSparkApplicationSqlSparkPlanGraph(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphRequest
                request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getAccessSessionSparkApplicationSqlSparkPlanGraphMethod(),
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
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageRddOperationGraphResponse
        accessSessionSparkApplicationStageRddOperationGraph(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageRddOperationGraphRequest
                request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getAccessSessionSparkApplicationStageRddOperationGraphMethod(),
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
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoResponse
        accessSessionSparkApplicationEnvironmentInfo(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoRequest
                request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getAccessSessionSparkApplicationEnvironmentInfoMethod(),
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
    public com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsResponse
        summarizeSessionSparkApplicationJobs(
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(), getSummarizeSessionSparkApplicationJobsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Stages for a Spark Application
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesResponse
        summarizeSessionSparkApplicationStages(
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getSummarizeSessionSparkApplicationStagesMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Tasks for a Spark Application Stage Attempt
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksResponse
        summarizeSessionSparkApplicationStageAttemptTasks(
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksRequest
                request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getSummarizeSessionSparkApplicationStageAttemptTasksMethod(),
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
    public com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsResponse
        summarizeSessionSparkApplicationExecutors(
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getSummarizeSessionSparkApplicationExecutorsMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to Native SQL Queries for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesResponse
        searchSessionSparkApplicationNativeSqlQueries(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesRequest
                request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getSearchSessionSparkApplicationNativeSqlQueriesMethod(),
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
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryResponse
        accessSessionSparkApplicationNativeSqlQuery(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryRequest request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getAccessSessionSparkApplicationNativeSqlQueryMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to Native Build Information for a Spark
     * Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoResponse
        accessSessionSparkApplicationNativeBuildInfo(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoRequest
                request)
            throws io.grpc.StatusException {
      return io.grpc.stub.ClientCalls.blockingV2UnaryCall(
          getChannel(),
          getAccessSessionSparkApplicationNativeBuildInfoMethod(),
          getCallOptions(),
          request);
    }
  }

  /**
   * A stub to allow clients to do limited synchronous rpc calls to service SessionController.
   *
   * <pre>
   * The `SessionController` provides methods to manage interactive sessions.
   * </pre>
   */
  public static final class SessionControllerBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<SessionControllerBlockingStub> {
    private SessionControllerBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected SessionControllerBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new SessionControllerBlockingStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Create an interactive session asynchronously.
     * </pre>
     */
    public com.google.longrunning.Operation createSession(
        com.google.cloud.dataproc.v1.CreateSessionRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCreateSessionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Gets the resource representation for an interactive session.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.Session getSession(
        com.google.cloud.dataproc.v1.GetSessionRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetSessionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Lists interactive sessions.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.ListSessionsResponse listSessions(
        com.google.cloud.dataproc.v1.ListSessionsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getListSessionsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Terminates the interactive session.
     * </pre>
     */
    public com.google.longrunning.Operation terminateSession(
        com.google.cloud.dataproc.v1.TerminateSessionRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getTerminateSessionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes the interactive session resource. If the session is not in terminal
     * state, it is terminated, and then deleted.
     * </pre>
     */
    public com.google.longrunning.Operation deleteSession(
        com.google.cloud.dataproc.v1.DeleteSessionRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getDeleteSessionMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information and list of Spark Applications corresponding
     * to a session
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsResponse
        searchSessionSparkApplications(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSearchSessionSparkApplicationsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information corresponding to a single Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationResponse
        accessSessionSparkApplication(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getAccessSessionSparkApplicationMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain list of spark jobs corresponding to a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsResponse
        searchSessionSparkApplicationJobs(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSearchSessionSparkApplicationJobsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark job for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobResponse
        accessSessionSparkApplicationJob(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getAccessSessionSparkApplicationJobMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to stages for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesResponse
        searchSessionSparkApplicationStages(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSearchSessionSparkApplicationStagesMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark stage attempts for a Spark
     * Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsResponse
        searchSessionSparkApplicationStageAttempts(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsRequest
                request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getSearchSessionSparkApplicationStageAttemptsMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark stage attempt for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptResponse
        accessSessionSparkApplicationStageAttempt(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getAccessSessionSparkApplicationStageAttemptMethod(),
          getCallOptions(),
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
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksResponse
        searchSessionSparkApplicationStageAttemptTasks(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksRequest
                request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getSearchSessionSparkApplicationStageAttemptTasksMethod(),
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
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsResponse
        searchSessionSparkApplicationExecutors(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getSearchSessionSparkApplicationExecutorsMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain executor summary with respect to a spark stage attempt.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryResponse
        searchSessionSparkApplicationExecutorStageSummary(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryRequest
                request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getSearchSessionSparkApplicationExecutorStageSummaryMethod(),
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
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesResponse
        searchSessionSparkApplicationSqlQueries(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getSearchSessionSparkApplicationSqlQueriesMethod(),
          getCallOptions(),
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
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryResponse
        accessSessionSparkApplicationSqlQuery(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getAccessSessionSparkApplicationSqlQueryMethod(),
          getCallOptions(),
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
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphResponse
        accessSessionSparkApplicationSqlSparkPlanGraph(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphRequest
                request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getAccessSessionSparkApplicationSqlSparkPlanGraphMethod(),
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
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageRddOperationGraphResponse
        accessSessionSparkApplicationStageRddOperationGraph(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageRddOperationGraphRequest
                request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getAccessSessionSparkApplicationStageRddOperationGraphMethod(),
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
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoResponse
        accessSessionSparkApplicationEnvironmentInfo(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoRequest
                request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getAccessSessionSparkApplicationEnvironmentInfoMethod(),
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
    public com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsResponse
        summarizeSessionSparkApplicationJobs(
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSummarizeSessionSparkApplicationJobsMethod(), getCallOptions(), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Stages for a Spark Application
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesResponse
        summarizeSessionSparkApplicationStages(
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getSummarizeSessionSparkApplicationStagesMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain summary of Tasks for a Spark Application Stage Attempt
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksResponse
        summarizeSessionSparkApplicationStageAttemptTasks(
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksRequest
                request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getSummarizeSessionSparkApplicationStageAttemptTasksMethod(),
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
    public com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsResponse
        summarizeSessionSparkApplicationExecutors(
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getSummarizeSessionSparkApplicationExecutorsMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to Native SQL Queries for a Spark Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesResponse
        searchSessionSparkApplicationNativeSqlQueries(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesRequest
                request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getSearchSessionSparkApplicationNativeSqlQueriesMethod(),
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
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryResponse
        accessSessionSparkApplicationNativeSqlQuery(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryRequest
                request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getAccessSessionSparkApplicationNativeSqlQueryMethod(),
          getCallOptions(),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to Native Build Information for a Spark
     * Application.
     * </pre>
     */
    public com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoResponse
        accessSessionSparkApplicationNativeBuildInfo(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoRequest
                request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(),
          getAccessSessionSparkApplicationNativeBuildInfoMethod(),
          getCallOptions(),
          request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service SessionController.
   *
   * <pre>
   * The `SessionController` provides methods to manage interactive sessions.
   * </pre>
   */
  public static final class SessionControllerFutureStub
      extends io.grpc.stub.AbstractFutureStub<SessionControllerFutureStub> {
    private SessionControllerFutureStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected SessionControllerFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new SessionControllerFutureStub(channel, callOptions);
    }

    /**
     *
     *
     * <pre>
     * Create an interactive session asynchronously.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        createSession(com.google.cloud.dataproc.v1.CreateSessionRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCreateSessionMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Gets the resource representation for an interactive session.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.cloud.dataproc.v1.Session>
        getSession(com.google.cloud.dataproc.v1.GetSessionRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetSessionMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Lists interactive sessions.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.ListSessionsResponse>
        listSessions(com.google.cloud.dataproc.v1.ListSessionsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getListSessionsMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Terminates the interactive session.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        terminateSession(com.google.cloud.dataproc.v1.TerminateSessionRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getTerminateSessionMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Deletes the interactive session resource. If the session is not in terminal
     * state, it is terminated, and then deleted.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.google.longrunning.Operation>
        deleteSession(com.google.cloud.dataproc.v1.DeleteSessionRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getDeleteSessionMethod(), getCallOptions()), request);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information and list of Spark Applications corresponding
     * to a session
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsResponse>
        searchSessionSparkApplications(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSearchSessionSparkApplicationsMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain high level information corresponding to a single Spark Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationResponse>
        accessSessionSparkApplication(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAccessSessionSparkApplicationMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain list of spark jobs corresponding to a Spark Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsResponse>
        searchSessionSparkApplicationJobs(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSearchSessionSparkApplicationJobsMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to a spark job for a Spark Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobResponse>
        accessSessionSparkApplicationJob(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAccessSessionSparkApplicationJobMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to stages for a Spark Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesResponse>
        searchSessionSparkApplicationStages(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSearchSessionSparkApplicationStagesMethod(), getCallOptions()),
          request);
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
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsResponse>
        searchSessionSparkApplicationStageAttempts(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsRequest
                request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(getSearchSessionSparkApplicationStageAttemptsMethod(), getCallOptions()),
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
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptResponse>
        accessSessionSparkApplicationStageAttempt(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(getAccessSessionSparkApplicationStageAttemptMethod(), getCallOptions()),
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
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksResponse>
        searchSessionSparkApplicationStageAttemptTasks(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksRequest
                request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(getSearchSessionSparkApplicationStageAttemptTasksMethod(), getCallOptions()),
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
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsResponse>
        searchSessionSparkApplicationExecutors(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSearchSessionSparkApplicationExecutorsMethod(), getCallOptions()),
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
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryResponse>
        searchSessionSparkApplicationExecutorStageSummary(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorStageSummaryRequest
                request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(
                  getSearchSessionSparkApplicationExecutorStageSummaryMethod(), getCallOptions()),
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
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesResponse>
        searchSessionSparkApplicationSqlQueries(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(getSearchSessionSparkApplicationSqlQueriesMethod(), getCallOptions()),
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
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryResponse>
        accessSessionSparkApplicationSqlQuery(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAccessSessionSparkApplicationSqlQueryMethod(), getCallOptions()),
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
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphResponse>
        accessSessionSparkApplicationSqlSparkPlanGraph(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphRequest
                request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(getAccessSessionSparkApplicationSqlSparkPlanGraphMethod(), getCallOptions()),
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
            com.google.cloud.dataproc.v1
                .AccessSessionSparkApplicationStageRddOperationGraphResponse>
        accessSessionSparkApplicationStageRddOperationGraph(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageRddOperationGraphRequest
                request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(
                  getAccessSessionSparkApplicationStageRddOperationGraphMethod(), getCallOptions()),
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
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoResponse>
        accessSessionSparkApplicationEnvironmentInfo(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoRequest
                request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(getAccessSessionSparkApplicationEnvironmentInfoMethod(), getCallOptions()),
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
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsResponse>
        summarizeSessionSparkApplicationJobs(
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSummarizeSessionSparkApplicationJobsMethod(), getCallOptions()),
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
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesResponse>
        summarizeSessionSparkApplicationStages(
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSummarizeSessionSparkApplicationStagesMethod(), getCallOptions()),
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
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksResponse>
        summarizeSessionSparkApplicationStageAttemptTasks(
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStageAttemptTasksRequest
                request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(
                  getSummarizeSessionSparkApplicationStageAttemptTasksMethod(), getCallOptions()),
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
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsResponse>
        summarizeSessionSparkApplicationExecutors(
            com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(getSummarizeSessionSparkApplicationExecutorsMethod(), getCallOptions()),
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
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesResponse>
        searchSessionSparkApplicationNativeSqlQueries(
            com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesRequest
                request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(getSearchSessionSparkApplicationNativeSqlQueriesMethod(), getCallOptions()),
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
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryResponse>
        accessSessionSparkApplicationNativeSqlQuery(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryRequest
                request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(getAccessSessionSparkApplicationNativeSqlQueryMethod(), getCallOptions()),
          request);
    }

    /**
     *
     *
     * <pre>
     * Obtain data corresponding to Native Build Information for a Spark
     * Application.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoResponse>
        accessSessionSparkApplicationNativeBuildInfo(
            com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoRequest
                request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel()
              .newCall(getAccessSessionSparkApplicationNativeBuildInfoMethod(), getCallOptions()),
          request);
    }
  }

  private static final int METHODID_CREATE_SESSION = 0;
  private static final int METHODID_GET_SESSION = 1;
  private static final int METHODID_LIST_SESSIONS = 2;
  private static final int METHODID_TERMINATE_SESSION = 3;
  private static final int METHODID_DELETE_SESSION = 4;
  private static final int METHODID_SEARCH_SESSION_SPARK_APPLICATIONS = 5;
  private static final int METHODID_ACCESS_SESSION_SPARK_APPLICATION = 6;
  private static final int METHODID_SEARCH_SESSION_SPARK_APPLICATION_JOBS = 7;
  private static final int METHODID_ACCESS_SESSION_SPARK_APPLICATION_JOB = 8;
  private static final int METHODID_SEARCH_SESSION_SPARK_APPLICATION_STAGES = 9;
  private static final int METHODID_SEARCH_SESSION_SPARK_APPLICATION_STAGE_ATTEMPTS = 10;
  private static final int METHODID_ACCESS_SESSION_SPARK_APPLICATION_STAGE_ATTEMPT = 11;
  private static final int METHODID_SEARCH_SESSION_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS = 12;
  private static final int METHODID_SEARCH_SESSION_SPARK_APPLICATION_EXECUTORS = 13;
  private static final int METHODID_SEARCH_SESSION_SPARK_APPLICATION_EXECUTOR_STAGE_SUMMARY = 14;
  private static final int METHODID_SEARCH_SESSION_SPARK_APPLICATION_SQL_QUERIES = 15;
  private static final int METHODID_ACCESS_SESSION_SPARK_APPLICATION_SQL_QUERY = 16;
  private static final int METHODID_ACCESS_SESSION_SPARK_APPLICATION_SQL_SPARK_PLAN_GRAPH = 17;
  private static final int METHODID_ACCESS_SESSION_SPARK_APPLICATION_STAGE_RDD_OPERATION_GRAPH = 18;
  private static final int METHODID_ACCESS_SESSION_SPARK_APPLICATION_ENVIRONMENT_INFO = 19;
  private static final int METHODID_SUMMARIZE_SESSION_SPARK_APPLICATION_JOBS = 20;
  private static final int METHODID_SUMMARIZE_SESSION_SPARK_APPLICATION_STAGES = 21;
  private static final int METHODID_SUMMARIZE_SESSION_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS = 22;
  private static final int METHODID_SUMMARIZE_SESSION_SPARK_APPLICATION_EXECUTORS = 23;
  private static final int METHODID_SEARCH_SESSION_SPARK_APPLICATION_NATIVE_SQL_QUERIES = 24;
  private static final int METHODID_ACCESS_SESSION_SPARK_APPLICATION_NATIVE_SQL_QUERY = 25;
  private static final int METHODID_ACCESS_SESSION_SPARK_APPLICATION_NATIVE_BUILD_INFO = 26;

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
        case METHODID_CREATE_SESSION:
          serviceImpl.createSession(
              (com.google.cloud.dataproc.v1.CreateSessionRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_GET_SESSION:
          serviceImpl.getSession(
              (com.google.cloud.dataproc.v1.GetSessionRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.Session>) responseObserver);
          break;
        case METHODID_LIST_SESSIONS:
          serviceImpl.listSessions(
              (com.google.cloud.dataproc.v1.ListSessionsRequest) request,
              (io.grpc.stub.StreamObserver<com.google.cloud.dataproc.v1.ListSessionsResponse>)
                  responseObserver);
          break;
        case METHODID_TERMINATE_SESSION:
          serviceImpl.terminateSession(
              (com.google.cloud.dataproc.v1.TerminateSessionRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_DELETE_SESSION:
          serviceImpl.deleteSession(
              (com.google.cloud.dataproc.v1.DeleteSessionRequest) request,
              (io.grpc.stub.StreamObserver<com.google.longrunning.Operation>) responseObserver);
          break;
        case METHODID_SEARCH_SESSION_SPARK_APPLICATIONS:
          serviceImpl.searchSessionSparkApplications(
              (com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SESSION_SPARK_APPLICATION:
          serviceImpl.accessSessionSparkApplication(
              (com.google.cloud.dataproc.v1.AccessSessionSparkApplicationRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.AccessSessionSparkApplicationResponse>)
                  responseObserver);
          break;
        case METHODID_SEARCH_SESSION_SPARK_APPLICATION_JOBS:
          serviceImpl.searchSessionSparkApplicationJobs(
              (com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SESSION_SPARK_APPLICATION_JOB:
          serviceImpl.accessSessionSparkApplicationJob(
              (com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobResponse>)
                  responseObserver);
          break;
        case METHODID_SEARCH_SESSION_SPARK_APPLICATION_STAGES:
          serviceImpl.searchSessionSparkApplicationStages(
              (com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesResponse>)
                  responseObserver);
          break;
        case METHODID_SEARCH_SESSION_SPARK_APPLICATION_STAGE_ATTEMPTS:
          serviceImpl.searchSessionSparkApplicationStageAttempts(
              (com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsRequest)
                  request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1
                          .SearchSessionSparkApplicationStageAttemptsResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SESSION_SPARK_APPLICATION_STAGE_ATTEMPT:
          serviceImpl.accessSessionSparkApplicationStageAttempt(
              (com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptRequest)
                  request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1
                          .AccessSessionSparkApplicationStageAttemptResponse>)
                  responseObserver);
          break;
        case METHODID_SEARCH_SESSION_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS:
          serviceImpl.searchSessionSparkApplicationStageAttemptTasks(
              (com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptTasksRequest)
                  request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1
                          .SearchSessionSparkApplicationStageAttemptTasksResponse>)
                  responseObserver);
          break;
        case METHODID_SEARCH_SESSION_SPARK_APPLICATION_EXECUTORS:
          serviceImpl.searchSessionSparkApplicationExecutors(
              (com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsResponse>)
                  responseObserver);
          break;
        case METHODID_SEARCH_SESSION_SPARK_APPLICATION_EXECUTOR_STAGE_SUMMARY:
          serviceImpl.searchSessionSparkApplicationExecutorStageSummary(
              (com.google.cloud.dataproc.v1
                      .SearchSessionSparkApplicationExecutorStageSummaryRequest)
                  request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1
                          .SearchSessionSparkApplicationExecutorStageSummaryResponse>)
                  responseObserver);
          break;
        case METHODID_SEARCH_SESSION_SPARK_APPLICATION_SQL_QUERIES:
          serviceImpl.searchSessionSparkApplicationSqlQueries(
              (com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SESSION_SPARK_APPLICATION_SQL_QUERY:
          serviceImpl.accessSessionSparkApplicationSqlQuery(
              (com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SESSION_SPARK_APPLICATION_SQL_SPARK_PLAN_GRAPH:
          serviceImpl.accessSessionSparkApplicationSqlSparkPlanGraph(
              (com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlSparkPlanGraphRequest)
                  request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1
                          .AccessSessionSparkApplicationSqlSparkPlanGraphResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SESSION_SPARK_APPLICATION_STAGE_RDD_OPERATION_GRAPH:
          serviceImpl.accessSessionSparkApplicationStageRddOperationGraph(
              (com.google.cloud.dataproc.v1
                      .AccessSessionSparkApplicationStageRddOperationGraphRequest)
                  request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1
                          .AccessSessionSparkApplicationStageRddOperationGraphResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SESSION_SPARK_APPLICATION_ENVIRONMENT_INFO:
          serviceImpl.accessSessionSparkApplicationEnvironmentInfo(
              (com.google.cloud.dataproc.v1.AccessSessionSparkApplicationEnvironmentInfoRequest)
                  request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1
                          .AccessSessionSparkApplicationEnvironmentInfoResponse>)
                  responseObserver);
          break;
        case METHODID_SUMMARIZE_SESSION_SPARK_APPLICATION_JOBS:
          serviceImpl.summarizeSessionSparkApplicationJobs(
              (com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsResponse>)
                  responseObserver);
          break;
        case METHODID_SUMMARIZE_SESSION_SPARK_APPLICATION_STAGES:
          serviceImpl.summarizeSessionSparkApplicationStages(
              (com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesRequest) request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesResponse>)
                  responseObserver);
          break;
        case METHODID_SUMMARIZE_SESSION_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS:
          serviceImpl.summarizeSessionSparkApplicationStageAttemptTasks(
              (com.google.cloud.dataproc.v1
                      .SummarizeSessionSparkApplicationStageAttemptTasksRequest)
                  request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1
                          .SummarizeSessionSparkApplicationStageAttemptTasksResponse>)
                  responseObserver);
          break;
        case METHODID_SUMMARIZE_SESSION_SPARK_APPLICATION_EXECUTORS:
          serviceImpl.summarizeSessionSparkApplicationExecutors(
              (com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsRequest)
                  request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1
                          .SummarizeSessionSparkApplicationExecutorsResponse>)
                  responseObserver);
          break;
        case METHODID_SEARCH_SESSION_SPARK_APPLICATION_NATIVE_SQL_QUERIES:
          serviceImpl.searchSessionSparkApplicationNativeSqlQueries(
              (com.google.cloud.dataproc.v1.SearchSessionSparkApplicationNativeSqlQueriesRequest)
                  request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1
                          .SearchSessionSparkApplicationNativeSqlQueriesResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SESSION_SPARK_APPLICATION_NATIVE_SQL_QUERY:
          serviceImpl.accessSessionSparkApplicationNativeSqlQuery(
              (com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryRequest)
                  request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1
                          .AccessSessionSparkApplicationNativeSqlQueryResponse>)
                  responseObserver);
          break;
        case METHODID_ACCESS_SESSION_SPARK_APPLICATION_NATIVE_BUILD_INFO:
          serviceImpl.accessSessionSparkApplicationNativeBuildInfo(
              (com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeBuildInfoRequest)
                  request,
              (io.grpc.stub.StreamObserver<
                      com.google.cloud.dataproc.v1
                          .AccessSessionSparkApplicationNativeBuildInfoResponse>)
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
            getCreateSessionMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.CreateSessionRequest,
                    com.google.longrunning.Operation>(service, METHODID_CREATE_SESSION)))
        .addMethod(
            getGetSessionMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.GetSessionRequest,
                    com.google.cloud.dataproc.v1.Session>(service, METHODID_GET_SESSION)))
        .addMethod(
            getListSessionsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.ListSessionsRequest,
                    com.google.cloud.dataproc.v1.ListSessionsResponse>(
                    service, METHODID_LIST_SESSIONS)))
        .addMethod(
            getTerminateSessionMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.TerminateSessionRequest,
                    com.google.longrunning.Operation>(service, METHODID_TERMINATE_SESSION)))
        .addMethod(
            getDeleteSessionMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.DeleteSessionRequest,
                    com.google.longrunning.Operation>(service, METHODID_DELETE_SESSION)))
        .addMethod(
            getSearchSessionSparkApplicationsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsRequest,
                    com.google.cloud.dataproc.v1.SearchSessionSparkApplicationsResponse>(
                    service, METHODID_SEARCH_SESSION_SPARK_APPLICATIONS)))
        .addMethod(
            getAccessSessionSparkApplicationMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.AccessSessionSparkApplicationRequest,
                    com.google.cloud.dataproc.v1.AccessSessionSparkApplicationResponse>(
                    service, METHODID_ACCESS_SESSION_SPARK_APPLICATION)))
        .addMethod(
            getSearchSessionSparkApplicationJobsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsRequest,
                    com.google.cloud.dataproc.v1.SearchSessionSparkApplicationJobsResponse>(
                    service, METHODID_SEARCH_SESSION_SPARK_APPLICATION_JOBS)))
        .addMethod(
            getAccessSessionSparkApplicationJobMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobRequest,
                    com.google.cloud.dataproc.v1.AccessSessionSparkApplicationJobResponse>(
                    service, METHODID_ACCESS_SESSION_SPARK_APPLICATION_JOB)))
        .addMethod(
            getSearchSessionSparkApplicationStagesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesRequest,
                    com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStagesResponse>(
                    service, METHODID_SEARCH_SESSION_SPARK_APPLICATION_STAGES)))
        .addMethod(
            getSearchSessionSparkApplicationStageAttemptsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SearchSessionSparkApplicationStageAttemptsRequest,
                    com.google.cloud.dataproc.v1
                        .SearchSessionSparkApplicationStageAttemptsResponse>(
                    service, METHODID_SEARCH_SESSION_SPARK_APPLICATION_STAGE_ATTEMPTS)))
        .addMethod(
            getAccessSessionSparkApplicationStageAttemptMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptRequest,
                    com.google.cloud.dataproc.v1.AccessSessionSparkApplicationStageAttemptResponse>(
                    service, METHODID_ACCESS_SESSION_SPARK_APPLICATION_STAGE_ATTEMPT)))
        .addMethod(
            getSearchSessionSparkApplicationStageAttemptTasksMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1
                        .SearchSessionSparkApplicationStageAttemptTasksRequest,
                    com.google.cloud.dataproc.v1
                        .SearchSessionSparkApplicationStageAttemptTasksResponse>(
                    service, METHODID_SEARCH_SESSION_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS)))
        .addMethod(
            getSearchSessionSparkApplicationExecutorsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsRequest,
                    com.google.cloud.dataproc.v1.SearchSessionSparkApplicationExecutorsResponse>(
                    service, METHODID_SEARCH_SESSION_SPARK_APPLICATION_EXECUTORS)))
        .addMethod(
            getSearchSessionSparkApplicationExecutorStageSummaryMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1
                        .SearchSessionSparkApplicationExecutorStageSummaryRequest,
                    com.google.cloud.dataproc.v1
                        .SearchSessionSparkApplicationExecutorStageSummaryResponse>(
                    service, METHODID_SEARCH_SESSION_SPARK_APPLICATION_EXECUTOR_STAGE_SUMMARY)))
        .addMethod(
            getSearchSessionSparkApplicationSqlQueriesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesRequest,
                    com.google.cloud.dataproc.v1.SearchSessionSparkApplicationSqlQueriesResponse>(
                    service, METHODID_SEARCH_SESSION_SPARK_APPLICATION_SQL_QUERIES)))
        .addMethod(
            getAccessSessionSparkApplicationSqlQueryMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryRequest,
                    com.google.cloud.dataproc.v1.AccessSessionSparkApplicationSqlQueryResponse>(
                    service, METHODID_ACCESS_SESSION_SPARK_APPLICATION_SQL_QUERY)))
        .addMethod(
            getAccessSessionSparkApplicationSqlSparkPlanGraphMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1
                        .AccessSessionSparkApplicationSqlSparkPlanGraphRequest,
                    com.google.cloud.dataproc.v1
                        .AccessSessionSparkApplicationSqlSparkPlanGraphResponse>(
                    service, METHODID_ACCESS_SESSION_SPARK_APPLICATION_SQL_SPARK_PLAN_GRAPH)))
        .addMethod(
            getAccessSessionSparkApplicationStageRddOperationGraphMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1
                        .AccessSessionSparkApplicationStageRddOperationGraphRequest,
                    com.google.cloud.dataproc.v1
                        .AccessSessionSparkApplicationStageRddOperationGraphResponse>(
                    service, METHODID_ACCESS_SESSION_SPARK_APPLICATION_STAGE_RDD_OPERATION_GRAPH)))
        .addMethod(
            getAccessSessionSparkApplicationEnvironmentInfoMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1
                        .AccessSessionSparkApplicationEnvironmentInfoRequest,
                    com.google.cloud.dataproc.v1
                        .AccessSessionSparkApplicationEnvironmentInfoResponse>(
                    service, METHODID_ACCESS_SESSION_SPARK_APPLICATION_ENVIRONMENT_INFO)))
        .addMethod(
            getSummarizeSessionSparkApplicationJobsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsRequest,
                    com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationJobsResponse>(
                    service, METHODID_SUMMARIZE_SESSION_SPARK_APPLICATION_JOBS)))
        .addMethod(
            getSummarizeSessionSparkApplicationStagesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesRequest,
                    com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationStagesResponse>(
                    service, METHODID_SUMMARIZE_SESSION_SPARK_APPLICATION_STAGES)))
        .addMethod(
            getSummarizeSessionSparkApplicationStageAttemptTasksMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1
                        .SummarizeSessionSparkApplicationStageAttemptTasksRequest,
                    com.google.cloud.dataproc.v1
                        .SummarizeSessionSparkApplicationStageAttemptTasksResponse>(
                    service, METHODID_SUMMARIZE_SESSION_SPARK_APPLICATION_STAGE_ATTEMPT_TASKS)))
        .addMethod(
            getSummarizeSessionSparkApplicationExecutorsMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsRequest,
                    com.google.cloud.dataproc.v1.SummarizeSessionSparkApplicationExecutorsResponse>(
                    service, METHODID_SUMMARIZE_SESSION_SPARK_APPLICATION_EXECUTORS)))
        .addMethod(
            getSearchSessionSparkApplicationNativeSqlQueriesMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1
                        .SearchSessionSparkApplicationNativeSqlQueriesRequest,
                    com.google.cloud.dataproc.v1
                        .SearchSessionSparkApplicationNativeSqlQueriesResponse>(
                    service, METHODID_SEARCH_SESSION_SPARK_APPLICATION_NATIVE_SQL_QUERIES)))
        .addMethod(
            getAccessSessionSparkApplicationNativeSqlQueryMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1.AccessSessionSparkApplicationNativeSqlQueryRequest,
                    com.google.cloud.dataproc.v1
                        .AccessSessionSparkApplicationNativeSqlQueryResponse>(
                    service, METHODID_ACCESS_SESSION_SPARK_APPLICATION_NATIVE_SQL_QUERY)))
        .addMethod(
            getAccessSessionSparkApplicationNativeBuildInfoMethod(),
            io.grpc.stub.ServerCalls.asyncUnaryCall(
                new MethodHandlers<
                    com.google.cloud.dataproc.v1
                        .AccessSessionSparkApplicationNativeBuildInfoRequest,
                    com.google.cloud.dataproc.v1
                        .AccessSessionSparkApplicationNativeBuildInfoResponse>(
                    service, METHODID_ACCESS_SESSION_SPARK_APPLICATION_NATIVE_BUILD_INFO)))
        .build();
  }

  private abstract static class SessionControllerBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier,
          io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    SessionControllerBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.google.cloud.dataproc.v1.SessionsProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("SessionController");
    }
  }

  private static final class SessionControllerFileDescriptorSupplier
      extends SessionControllerBaseDescriptorSupplier {
    SessionControllerFileDescriptorSupplier() {}
  }

  private static final class SessionControllerMethodDescriptorSupplier
      extends SessionControllerBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    SessionControllerMethodDescriptorSupplier(java.lang.String methodName) {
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
      synchronized (SessionControllerGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor =
              result =
                  io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
                      .setSchemaDescriptor(new SessionControllerFileDescriptorSupplier())
                      .addMethod(getCreateSessionMethod())
                      .addMethod(getGetSessionMethod())
                      .addMethod(getListSessionsMethod())
                      .addMethod(getTerminateSessionMethod())
                      .addMethod(getDeleteSessionMethod())
                      .addMethod(getSearchSessionSparkApplicationsMethod())
                      .addMethod(getAccessSessionSparkApplicationMethod())
                      .addMethod(getSearchSessionSparkApplicationJobsMethod())
                      .addMethod(getAccessSessionSparkApplicationJobMethod())
                      .addMethod(getSearchSessionSparkApplicationStagesMethod())
                      .addMethod(getSearchSessionSparkApplicationStageAttemptsMethod())
                      .addMethod(getAccessSessionSparkApplicationStageAttemptMethod())
                      .addMethod(getSearchSessionSparkApplicationStageAttemptTasksMethod())
                      .addMethod(getSearchSessionSparkApplicationExecutorsMethod())
                      .addMethod(getSearchSessionSparkApplicationExecutorStageSummaryMethod())
                      .addMethod(getSearchSessionSparkApplicationSqlQueriesMethod())
                      .addMethod(getAccessSessionSparkApplicationSqlQueryMethod())
                      .addMethod(getAccessSessionSparkApplicationSqlSparkPlanGraphMethod())
                      .addMethod(getAccessSessionSparkApplicationStageRddOperationGraphMethod())
                      .addMethod(getAccessSessionSparkApplicationEnvironmentInfoMethod())
                      .addMethod(getSummarizeSessionSparkApplicationJobsMethod())
                      .addMethod(getSummarizeSessionSparkApplicationStagesMethod())
                      .addMethod(getSummarizeSessionSparkApplicationStageAttemptTasksMethod())
                      .addMethod(getSummarizeSessionSparkApplicationExecutorsMethod())
                      .addMethod(getSearchSessionSparkApplicationNativeSqlQueriesMethod())
                      .addMethod(getAccessSessionSparkApplicationNativeSqlQueryMethod())
                      .addMethod(getAccessSessionSparkApplicationNativeBuildInfoMethod())
                      .build();
        }
      }
    }
    return result;
  }
}
