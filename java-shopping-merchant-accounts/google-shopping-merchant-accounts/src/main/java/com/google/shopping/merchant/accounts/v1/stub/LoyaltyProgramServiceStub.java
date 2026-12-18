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

package com.google.shopping.merchant.accounts.v1.stub;

import static com.google.shopping.merchant.accounts.v1.LoyaltyProgramServiceClient.ListLoyaltyProgramsPagedResponse;

import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.rpc.UnaryCallable;
import com.google.protobuf.Empty;
import com.google.shopping.merchant.accounts.v1.CreateLoyaltyProgramRequest;
import com.google.shopping.merchant.accounts.v1.DeleteLoyaltyProgramRequest;
import com.google.shopping.merchant.accounts.v1.GetLoyaltyProgramRequest;
import com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsRequest;
import com.google.shopping.merchant.accounts.v1.ListLoyaltyProgramsResponse;
import com.google.shopping.merchant.accounts.v1.LoyaltyProgram;
import com.google.shopping.merchant.accounts.v1.UpdateLoyaltyProgramRequest;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Base stub class for the LoyaltyProgramService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public abstract class LoyaltyProgramServiceStub implements BackgroundResource {

  public UnaryCallable<CreateLoyaltyProgramRequest, LoyaltyProgram> createLoyaltyProgramCallable() {
    throw new UnsupportedOperationException("Not implemented: createLoyaltyProgramCallable()");
  }

  public UnaryCallable<GetLoyaltyProgramRequest, LoyaltyProgram> getLoyaltyProgramCallable() {
    throw new UnsupportedOperationException("Not implemented: getLoyaltyProgramCallable()");
  }

  public UnaryCallable<ListLoyaltyProgramsRequest, ListLoyaltyProgramsPagedResponse>
      listLoyaltyProgramsPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listLoyaltyProgramsPagedCallable()");
  }

  public UnaryCallable<ListLoyaltyProgramsRequest, ListLoyaltyProgramsResponse>
      listLoyaltyProgramsCallable() {
    throw new UnsupportedOperationException("Not implemented: listLoyaltyProgramsCallable()");
  }

  public UnaryCallable<UpdateLoyaltyProgramRequest, LoyaltyProgram> updateLoyaltyProgramCallable() {
    throw new UnsupportedOperationException("Not implemented: updateLoyaltyProgramCallable()");
  }

  public UnaryCallable<DeleteLoyaltyProgramRequest, Empty> deleteLoyaltyProgramCallable() {
    throw new UnsupportedOperationException("Not implemented: deleteLoyaltyProgramCallable()");
  }

  @Override
  public abstract void close();
}
