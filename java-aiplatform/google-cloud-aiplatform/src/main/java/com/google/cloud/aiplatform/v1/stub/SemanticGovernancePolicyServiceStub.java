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
import com.google.api.gax.rpc.OperationCallable;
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
import com.google.longrunning.stub.OperationsStub;
import com.google.protobuf.Empty;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Base stub class for the SemanticGovernancePolicyService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public abstract class SemanticGovernancePolicyServiceStub implements BackgroundResource {

  public @Nullable OperationsStub getOperationsStub() {
    throw new UnsupportedOperationException("Not implemented: getOperationsStub()");
  }

  public OperationCallable<
          CreateSemanticGovernancePolicyRequest,
          SemanticGovernancePolicy,
          CreateSemanticGovernancePolicyOperationMetadata>
      createSemanticGovernancePolicyOperationCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: createSemanticGovernancePolicyOperationCallable()");
  }

  public UnaryCallable<CreateSemanticGovernancePolicyRequest, Operation>
      createSemanticGovernancePolicyCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: createSemanticGovernancePolicyCallable()");
  }

  public UnaryCallable<GetSemanticGovernancePolicyRequest, SemanticGovernancePolicy>
      getSemanticGovernancePolicyCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: getSemanticGovernancePolicyCallable()");
  }

  public UnaryCallable<
          ListSemanticGovernancePoliciesRequest, ListSemanticGovernancePoliciesPagedResponse>
      listSemanticGovernancePoliciesPagedCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: listSemanticGovernancePoliciesPagedCallable()");
  }

  public UnaryCallable<
          ListSemanticGovernancePoliciesRequest, ListSemanticGovernancePoliciesResponse>
      listSemanticGovernancePoliciesCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: listSemanticGovernancePoliciesCallable()");
  }

  public OperationCallable<
          UpdateSemanticGovernancePolicyRequest,
          SemanticGovernancePolicy,
          UpdateSemanticGovernancePolicyOperationMetadata>
      updateSemanticGovernancePolicyOperationCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: updateSemanticGovernancePolicyOperationCallable()");
  }

  public UnaryCallable<UpdateSemanticGovernancePolicyRequest, Operation>
      updateSemanticGovernancePolicyCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: updateSemanticGovernancePolicyCallable()");
  }

  public OperationCallable<
          DeleteSemanticGovernancePolicyRequest,
          Empty,
          DeleteSemanticGovernancePolicyOperationMetadata>
      deleteSemanticGovernancePolicyOperationCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: deleteSemanticGovernancePolicyOperationCallable()");
  }

  public UnaryCallable<DeleteSemanticGovernancePolicyRequest, Operation>
      deleteSemanticGovernancePolicyCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: deleteSemanticGovernancePolicyCallable()");
  }

  public UnaryCallable<ListLocationsRequest, ListLocationsPagedResponse>
      listLocationsPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listLocationsPagedCallable()");
  }

  public UnaryCallable<ListLocationsRequest, ListLocationsResponse> listLocationsCallable() {
    throw new UnsupportedOperationException("Not implemented: listLocationsCallable()");
  }

  public UnaryCallable<GetLocationRequest, Location> getLocationCallable() {
    throw new UnsupportedOperationException("Not implemented: getLocationCallable()");
  }

  public UnaryCallable<SetIamPolicyRequest, Policy> setIamPolicyCallable() {
    throw new UnsupportedOperationException("Not implemented: setIamPolicyCallable()");
  }

  public UnaryCallable<GetIamPolicyRequest, Policy> getIamPolicyCallable() {
    throw new UnsupportedOperationException("Not implemented: getIamPolicyCallable()");
  }

  public UnaryCallable<TestIamPermissionsRequest, TestIamPermissionsResponse>
      testIamPermissionsCallable() {
    throw new UnsupportedOperationException("Not implemented: testIamPermissionsCallable()");
  }

  @Override
  public abstract void close();
}
