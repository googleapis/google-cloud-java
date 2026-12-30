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

package com.google.cloud.aiplatform.v1.stub;

import static com.google.cloud.aiplatform.v1.SemanticGovernancePolicyServiceClient.ListLocationsPagedResponse;
import static com.google.cloud.aiplatform.v1.SemanticGovernancePolicyServiceClient.ListSemanticGovernancePoliciesPagedResponse;

import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.core.BackgroundResourceAggregation;
import com.google.api.gax.grpc.GrpcCallSettings;
import com.google.api.gax.grpc.GrpcStubCallableFactory;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.OperationCallable;
import com.google.api.gax.rpc.RequestParamsBuilder;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyOperationMetadata;
import com.google.cloud.aiplatform.v1.CreateSemanticGovernancePolicyRequest;
import com.google.cloud.aiplatform.v1.DeleteSemanticGovernancePolicyOperationMetadata;
import com.google.cloud.aiplatform.v1.DeleteSemanticGovernancePolicyRequest;
import com.google.cloud.aiplatform.v1.GetSemanticGovernancePolicyRequest;
import com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesRequest;
import com.google.cloud.aiplatform.v1.ListSemanticGovernancePoliciesResponse;
import com.google.cloud.aiplatform.v1.SemanticGovernancePolicy;
import com.google.cloud.aiplatform.v1.UpdateSemanticGovernancePolicyOperationMetadata;
import com.google.cloud.aiplatform.v1.UpdateSemanticGovernancePolicyRequest;
import com.google.cloud.location.GetLocationRequest;
import com.google.cloud.location.ListLocationsRequest;
import com.google.cloud.location.ListLocationsResponse;
import com.google.cloud.location.Location;
import com.google.iam.v1.GetIamPolicyRequest;
import com.google.iam.v1.Policy;
import com.google.iam.v1.SetIamPolicyRequest;
import com.google.iam.v1.TestIamPermissionsRequest;
import com.google.iam.v1.TestIamPermissionsResponse;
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
 * gRPC stub implementation for the SemanticGovernancePolicyService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public class GrpcSemanticGovernancePolicyServiceStub extends SemanticGovernancePolicyServiceStub {
  private static final MethodDescriptor<CreateSemanticGovernancePolicyRequest, Operation>
      createSemanticGovernancePolicyMethodDescriptor =
          MethodDescriptor.<CreateSemanticGovernancePolicyRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.aiplatform.v1.SemanticGovernancePolicyService/CreateSemanticGovernancePolicy")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(CreateSemanticGovernancePolicyRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          GetSemanticGovernancePolicyRequest, SemanticGovernancePolicy>
      getSemanticGovernancePolicyMethodDescriptor =
          MethodDescriptor
              .<GetSemanticGovernancePolicyRequest, SemanticGovernancePolicy>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.aiplatform.v1.SemanticGovernancePolicyService/GetSemanticGovernancePolicy")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(GetSemanticGovernancePolicyRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(SemanticGovernancePolicy.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<
          ListSemanticGovernancePoliciesRequest, ListSemanticGovernancePoliciesResponse>
      listSemanticGovernancePoliciesMethodDescriptor =
          MethodDescriptor
              .<ListSemanticGovernancePoliciesRequest, ListSemanticGovernancePoliciesResponse>
                  newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.aiplatform.v1.SemanticGovernancePolicyService/ListSemanticGovernancePolicies")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListSemanticGovernancePoliciesRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(
                      ListSemanticGovernancePoliciesResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<UpdateSemanticGovernancePolicyRequest, Operation>
      updateSemanticGovernancePolicyMethodDescriptor =
          MethodDescriptor.<UpdateSemanticGovernancePolicyRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.aiplatform.v1.SemanticGovernancePolicyService/UpdateSemanticGovernancePolicy")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(UpdateSemanticGovernancePolicyRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<DeleteSemanticGovernancePolicyRequest, Operation>
      deleteSemanticGovernancePolicyMethodDescriptor =
          MethodDescriptor.<DeleteSemanticGovernancePolicyRequest, Operation>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(
                  "google.cloud.aiplatform.v1.SemanticGovernancePolicyService/DeleteSemanticGovernancePolicy")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(DeleteSemanticGovernancePolicyRequest.getDefaultInstance()))
              .setResponseMarshaller(ProtoUtils.marshaller(Operation.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<ListLocationsRequest, ListLocationsResponse>
      listLocationsMethodDescriptor =
          MethodDescriptor.<ListLocationsRequest, ListLocationsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.cloud.location.Locations/ListLocations")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(ListLocationsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(ListLocationsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private static final MethodDescriptor<GetLocationRequest, Location> getLocationMethodDescriptor =
      MethodDescriptor.<GetLocationRequest, Location>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.cloud.location.Locations/GetLocation")
          .setRequestMarshaller(ProtoUtils.marshaller(GetLocationRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Location.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<SetIamPolicyRequest, Policy> setIamPolicyMethodDescriptor =
      MethodDescriptor.<SetIamPolicyRequest, Policy>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.iam.v1.IAMPolicy/SetIamPolicy")
          .setRequestMarshaller(ProtoUtils.marshaller(SetIamPolicyRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Policy.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<GetIamPolicyRequest, Policy> getIamPolicyMethodDescriptor =
      MethodDescriptor.<GetIamPolicyRequest, Policy>newBuilder()
          .setType(MethodDescriptor.MethodType.UNARY)
          .setFullMethodName("google.iam.v1.IAMPolicy/GetIamPolicy")
          .setRequestMarshaller(ProtoUtils.marshaller(GetIamPolicyRequest.getDefaultInstance()))
          .setResponseMarshaller(ProtoUtils.marshaller(Policy.getDefaultInstance()))
          .setSampledToLocalTracing(true)
          .build();

  private static final MethodDescriptor<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsMethodDescriptor =
          MethodDescriptor.<TestIamPermissionsRequest, TestIamPermissionsResponse>newBuilder()
              .setType(MethodDescriptor.MethodType.UNARY)
              .setFullMethodName("google.iam.v1.IAMPolicy/TestIamPermissions")
              .setRequestMarshaller(
                  ProtoUtils.marshaller(TestIamPermissionsRequest.getDefaultInstance()))
              .setResponseMarshaller(
                  ProtoUtils.marshaller(TestIamPermissionsResponse.getDefaultInstance()))
              .setSampledToLocalTracing(true)
              .build();

  private final UnaryCallable<CreateSemanticGovernancePolicyRequest, Operation>
      createSemanticGovernancePolicyCallable;
  private final OperationCallable<
          CreateSemanticGovernancePolicyRequest,
          SemanticGovernancePolicy,
          CreateSemanticGovernancePolicyOperationMetadata>
      createSemanticGovernancePolicyOperationCallable;
  private final UnaryCallable<GetSemanticGovernancePolicyRequest, SemanticGovernancePolicy>
      getSemanticGovernancePolicyCallable;
  private final UnaryCallable<
          ListSemanticGovernancePoliciesRequest, ListSemanticGovernancePoliciesResponse>
      listSemanticGovernancePoliciesCallable;
  private final UnaryCallable<
          ListSemanticGovernancePoliciesRequest, ListSemanticGovernancePoliciesPagedResponse>
      listSemanticGovernancePoliciesPagedCallable;
  private final UnaryCallable<UpdateSemanticGovernancePolicyRequest, Operation>
      updateSemanticGovernancePolicyCallable;
  private final OperationCallable<
          UpdateSemanticGovernancePolicyRequest,
          SemanticGovernancePolicy,
          UpdateSemanticGovernancePolicyOperationMetadata>
      updateSemanticGovernancePolicyOperationCallable;
  private final UnaryCallable<DeleteSemanticGovernancePolicyRequest, Operation>
      deleteSemanticGovernancePolicyCallable;
  private final OperationCallable<
          DeleteSemanticGovernancePolicyRequest,
          Empty,
          DeleteSemanticGovernancePolicyOperationMetadata>
      deleteSemanticGovernancePolicyOperationCallable;
  private final UnaryCallable<ListLocationsRequest, ListLocationsResponse> listLocationsCallable;
  private final UnaryCallable<ListLocationsRequest, ListLocationsPagedResponse>
      listLocationsPagedCallable;
  private final UnaryCallable<GetLocationRequest, Location> getLocationCallable;
  private final UnaryCallable<SetIamPolicyRequest, Policy> setIamPolicyCallable;
  private final UnaryCallable<GetIamPolicyRequest, Policy> getIamPolicyCallable;
  private final UnaryCallable<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsCallable;

  private final BackgroundResource backgroundResources;
  private final GrpcOperationsStub operationsStub;
  private final GrpcStubCallableFactory callableFactory;

  public static final GrpcSemanticGovernancePolicyServiceStub create(
      SemanticGovernancePolicyServiceStubSettings settings) throws IOException {
    return new GrpcSemanticGovernancePolicyServiceStub(settings, ClientContext.create(settings));
  }

  public static final GrpcSemanticGovernancePolicyServiceStub create(ClientContext clientContext)
      throws IOException {
    return new GrpcSemanticGovernancePolicyServiceStub(
        SemanticGovernancePolicyServiceStubSettings.newBuilder().build(), clientContext);
  }

  public static final GrpcSemanticGovernancePolicyServiceStub create(
      ClientContext clientContext, GrpcStubCallableFactory callableFactory) throws IOException {
    return new GrpcSemanticGovernancePolicyServiceStub(
        SemanticGovernancePolicyServiceStubSettings.newBuilder().build(),
        clientContext,
        callableFactory);
  }

  /**
   * Constructs an instance of GrpcSemanticGovernancePolicyServiceStub, using the given settings.
   * This is protected so that it is easy to make a subclass, but otherwise, the static factory
   * methods should be preferred.
   */
  protected GrpcSemanticGovernancePolicyServiceStub(
      SemanticGovernancePolicyServiceStubSettings settings, ClientContext clientContext)
      throws IOException {
    this(settings, clientContext, new GrpcSemanticGovernancePolicyServiceCallableFactory());
  }

  /**
   * Constructs an instance of GrpcSemanticGovernancePolicyServiceStub, using the given settings.
   * This is protected so that it is easy to make a subclass, but otherwise, the static factory
   * methods should be preferred.
   */
  protected GrpcSemanticGovernancePolicyServiceStub(
      SemanticGovernancePolicyServiceStubSettings settings,
      ClientContext clientContext,
      GrpcStubCallableFactory callableFactory)
      throws IOException {
    this.callableFactory = callableFactory;
    this.operationsStub = GrpcOperationsStub.create(clientContext, callableFactory);

    GrpcCallSettings<CreateSemanticGovernancePolicyRequest, Operation>
        createSemanticGovernancePolicyTransportSettings =
            GrpcCallSettings.<CreateSemanticGovernancePolicyRequest, Operation>newBuilder()
                .setMethodDescriptor(createSemanticGovernancePolicyMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<GetSemanticGovernancePolicyRequest, SemanticGovernancePolicy>
        getSemanticGovernancePolicyTransportSettings =
            GrpcCallSettings
                .<GetSemanticGovernancePolicyRequest, SemanticGovernancePolicy>newBuilder()
                .setMethodDescriptor(getSemanticGovernancePolicyMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<ListSemanticGovernancePoliciesRequest, ListSemanticGovernancePoliciesResponse>
        listSemanticGovernancePoliciesTransportSettings =
            GrpcCallSettings
                .<ListSemanticGovernancePoliciesRequest, ListSemanticGovernancePoliciesResponse>
                    newBuilder()
                .setMethodDescriptor(listSemanticGovernancePoliciesMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("parent", String.valueOf(request.getParent()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getParent())
                .build();
    GrpcCallSettings<UpdateSemanticGovernancePolicyRequest, Operation>
        updateSemanticGovernancePolicyTransportSettings =
            GrpcCallSettings.<UpdateSemanticGovernancePolicyRequest, Operation>newBuilder()
                .setMethodDescriptor(updateSemanticGovernancePolicyMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add(
                          "semantic_governance_policy.name",
                          String.valueOf(request.getSemanticGovernancePolicy().getName()));
                      return builder.build();
                    })
                .build();
    GrpcCallSettings<DeleteSemanticGovernancePolicyRequest, Operation>
        deleteSemanticGovernancePolicyTransportSettings =
            GrpcCallSettings.<DeleteSemanticGovernancePolicyRequest, Operation>newBuilder()
                .setMethodDescriptor(deleteSemanticGovernancePolicyMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("name", String.valueOf(request.getName()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getName())
                .build();
    GrpcCallSettings<ListLocationsRequest, ListLocationsResponse> listLocationsTransportSettings =
        GrpcCallSettings.<ListLocationsRequest, ListLocationsResponse>newBuilder()
            .setMethodDescriptor(listLocationsMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .build();
    GrpcCallSettings<GetLocationRequest, Location> getLocationTransportSettings =
        GrpcCallSettings.<GetLocationRequest, Location>newBuilder()
            .setMethodDescriptor(getLocationMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("name", String.valueOf(request.getName()));
                  return builder.build();
                })
            .build();
    GrpcCallSettings<SetIamPolicyRequest, Policy> setIamPolicyTransportSettings =
        GrpcCallSettings.<SetIamPolicyRequest, Policy>newBuilder()
            .setMethodDescriptor(setIamPolicyMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("resource", String.valueOf(request.getResource()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getResource())
            .build();
    GrpcCallSettings<GetIamPolicyRequest, Policy> getIamPolicyTransportSettings =
        GrpcCallSettings.<GetIamPolicyRequest, Policy>newBuilder()
            .setMethodDescriptor(getIamPolicyMethodDescriptor)
            .setParamsExtractor(
                request -> {
                  RequestParamsBuilder builder = RequestParamsBuilder.create();
                  builder.add("resource", String.valueOf(request.getResource()));
                  return builder.build();
                })
            .setResourceNameExtractor(request -> request.getResource())
            .build();
    GrpcCallSettings<TestIamPermissionsRequest, TestIamPermissionsResponse>
        testIamPermissionsTransportSettings =
            GrpcCallSettings.<TestIamPermissionsRequest, TestIamPermissionsResponse>newBuilder()
                .setMethodDescriptor(testIamPermissionsMethodDescriptor)
                .setParamsExtractor(
                    request -> {
                      RequestParamsBuilder builder = RequestParamsBuilder.create();
                      builder.add("resource", String.valueOf(request.getResource()));
                      return builder.build();
                    })
                .setResourceNameExtractor(request -> request.getResource())
                .build();

    this.createSemanticGovernancePolicyCallable =
        callableFactory.createUnaryCallable(
            createSemanticGovernancePolicyTransportSettings,
            settings.createSemanticGovernancePolicySettings(),
            clientContext);
    this.createSemanticGovernancePolicyOperationCallable =
        callableFactory.createOperationCallable(
            createSemanticGovernancePolicyTransportSettings,
            settings.createSemanticGovernancePolicyOperationSettings(),
            clientContext,
            operationsStub);
    this.getSemanticGovernancePolicyCallable =
        callableFactory.createUnaryCallable(
            getSemanticGovernancePolicyTransportSettings,
            settings.getSemanticGovernancePolicySettings(),
            clientContext);
    this.listSemanticGovernancePoliciesCallable =
        callableFactory.createUnaryCallable(
            listSemanticGovernancePoliciesTransportSettings,
            settings.listSemanticGovernancePoliciesSettings(),
            clientContext);
    this.listSemanticGovernancePoliciesPagedCallable =
        callableFactory.createPagedCallable(
            listSemanticGovernancePoliciesTransportSettings,
            settings.listSemanticGovernancePoliciesSettings(),
            clientContext);
    this.updateSemanticGovernancePolicyCallable =
        callableFactory.createUnaryCallable(
            updateSemanticGovernancePolicyTransportSettings,
            settings.updateSemanticGovernancePolicySettings(),
            clientContext);
    this.updateSemanticGovernancePolicyOperationCallable =
        callableFactory.createOperationCallable(
            updateSemanticGovernancePolicyTransportSettings,
            settings.updateSemanticGovernancePolicyOperationSettings(),
            clientContext,
            operationsStub);
    this.deleteSemanticGovernancePolicyCallable =
        callableFactory.createUnaryCallable(
            deleteSemanticGovernancePolicyTransportSettings,
            settings.deleteSemanticGovernancePolicySettings(),
            clientContext);
    this.deleteSemanticGovernancePolicyOperationCallable =
        callableFactory.createOperationCallable(
            deleteSemanticGovernancePolicyTransportSettings,
            settings.deleteSemanticGovernancePolicyOperationSettings(),
            clientContext,
            operationsStub);
    this.listLocationsCallable =
        callableFactory.createUnaryCallable(
            listLocationsTransportSettings, settings.listLocationsSettings(), clientContext);
    this.listLocationsPagedCallable =
        callableFactory.createPagedCallable(
            listLocationsTransportSettings, settings.listLocationsSettings(), clientContext);
    this.getLocationCallable =
        callableFactory.createUnaryCallable(
            getLocationTransportSettings, settings.getLocationSettings(), clientContext);
    this.setIamPolicyCallable =
        callableFactory.createUnaryCallable(
            setIamPolicyTransportSettings, settings.setIamPolicySettings(), clientContext);
    this.getIamPolicyCallable =
        callableFactory.createUnaryCallable(
            getIamPolicyTransportSettings, settings.getIamPolicySettings(), clientContext);
    this.testIamPermissionsCallable =
        callableFactory.createUnaryCallable(
            testIamPermissionsTransportSettings,
            settings.testIamPermissionsSettings(),
            clientContext);

    this.backgroundResources =
        new BackgroundResourceAggregation(clientContext.getBackgroundResources());
  }

  public GrpcOperationsStub getOperationsStub() {
    return operationsStub;
  }

  @Override
  public UnaryCallable<CreateSemanticGovernancePolicyRequest, Operation>
      createSemanticGovernancePolicyCallable() {
    return createSemanticGovernancePolicyCallable;
  }

  @Override
  public OperationCallable<
          CreateSemanticGovernancePolicyRequest,
          SemanticGovernancePolicy,
          CreateSemanticGovernancePolicyOperationMetadata>
      createSemanticGovernancePolicyOperationCallable() {
    return createSemanticGovernancePolicyOperationCallable;
  }

  @Override
  public UnaryCallable<GetSemanticGovernancePolicyRequest, SemanticGovernancePolicy>
      getSemanticGovernancePolicyCallable() {
    return getSemanticGovernancePolicyCallable;
  }

  @Override
  public UnaryCallable<
          ListSemanticGovernancePoliciesRequest, ListSemanticGovernancePoliciesResponse>
      listSemanticGovernancePoliciesCallable() {
    return listSemanticGovernancePoliciesCallable;
  }

  @Override
  public UnaryCallable<
          ListSemanticGovernancePoliciesRequest, ListSemanticGovernancePoliciesPagedResponse>
      listSemanticGovernancePoliciesPagedCallable() {
    return listSemanticGovernancePoliciesPagedCallable;
  }

  @Override
  public UnaryCallable<UpdateSemanticGovernancePolicyRequest, Operation>
      updateSemanticGovernancePolicyCallable() {
    return updateSemanticGovernancePolicyCallable;
  }

  @Override
  public OperationCallable<
          UpdateSemanticGovernancePolicyRequest,
          SemanticGovernancePolicy,
          UpdateSemanticGovernancePolicyOperationMetadata>
      updateSemanticGovernancePolicyOperationCallable() {
    return updateSemanticGovernancePolicyOperationCallable;
  }

  @Override
  public UnaryCallable<DeleteSemanticGovernancePolicyRequest, Operation>
      deleteSemanticGovernancePolicyCallable() {
    return deleteSemanticGovernancePolicyCallable;
  }

  @Override
  public OperationCallable<
          DeleteSemanticGovernancePolicyRequest,
          Empty,
          DeleteSemanticGovernancePolicyOperationMetadata>
      deleteSemanticGovernancePolicyOperationCallable() {
    return deleteSemanticGovernancePolicyOperationCallable;
  }

  @Override
  public UnaryCallable<ListLocationsRequest, ListLocationsResponse> listLocationsCallable() {
    return listLocationsCallable;
  }

  @Override
  public UnaryCallable<ListLocationsRequest, ListLocationsPagedResponse>
      listLocationsPagedCallable() {
    return listLocationsPagedCallable;
  }

  @Override
  public UnaryCallable<GetLocationRequest, Location> getLocationCallable() {
    return getLocationCallable;
  }

  @Override
  public UnaryCallable<SetIamPolicyRequest, Policy> setIamPolicyCallable() {
    return setIamPolicyCallable;
  }

  @Override
  public UnaryCallable<GetIamPolicyRequest, Policy> getIamPolicyCallable() {
    return getIamPolicyCallable;
  }

  @Override
  public UnaryCallable<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsCallable() {
    return testIamPermissionsCallable;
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
