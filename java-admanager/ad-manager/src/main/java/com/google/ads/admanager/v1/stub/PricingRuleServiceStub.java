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

package com.google.ads.admanager.v1.stub;

import static com.google.ads.admanager.v1.PricingRuleServiceClient.ListPricingRulesPagedResponse;

import com.google.ads.admanager.v1.BatchActivatePricingRulesRequest;
import com.google.ads.admanager.v1.BatchActivatePricingRulesResponse;
import com.google.ads.admanager.v1.BatchDeactivatePricingRulesRequest;
import com.google.ads.admanager.v1.BatchDeactivatePricingRulesResponse;
import com.google.ads.admanager.v1.BatchEnableTargetCpmPricingRulesRequest;
import com.google.ads.admanager.v1.BatchEnableTargetCpmPricingRulesResponse;
import com.google.ads.admanager.v1.CreatePricingRuleRequest;
import com.google.ads.admanager.v1.GetPricingRuleRequest;
import com.google.ads.admanager.v1.ListPricingRulesRequest;
import com.google.ads.admanager.v1.ListPricingRulesResponse;
import com.google.ads.admanager.v1.PricingRule;
import com.google.ads.admanager.v1.UpdatePricingRuleRequest;
import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.rpc.UnaryCallable;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
/**
 * Base stub class for the PricingRuleService service API.
 *
 * <p>This class is for advanced usage and reflects the underlying API directly.
 */
@NullMarked
@Generated("by gapic-generator-java")
public abstract class PricingRuleServiceStub implements BackgroundResource {

  public UnaryCallable<GetPricingRuleRequest, PricingRule> getPricingRuleCallable() {
    throw new UnsupportedOperationException("Not implemented: getPricingRuleCallable()");
  }

  public UnaryCallable<ListPricingRulesRequest, ListPricingRulesPagedResponse>
      listPricingRulesPagedCallable() {
    throw new UnsupportedOperationException("Not implemented: listPricingRulesPagedCallable()");
  }

  public UnaryCallable<ListPricingRulesRequest, ListPricingRulesResponse>
      listPricingRulesCallable() {
    throw new UnsupportedOperationException("Not implemented: listPricingRulesCallable()");
  }

  public UnaryCallable<CreatePricingRuleRequest, PricingRule> createPricingRuleCallable() {
    throw new UnsupportedOperationException("Not implemented: createPricingRuleCallable()");
  }

  public UnaryCallable<UpdatePricingRuleRequest, PricingRule> updatePricingRuleCallable() {
    throw new UnsupportedOperationException("Not implemented: updatePricingRuleCallable()");
  }

  public UnaryCallable<BatchActivatePricingRulesRequest, BatchActivatePricingRulesResponse>
      batchActivatePricingRulesCallable() {
    throw new UnsupportedOperationException("Not implemented: batchActivatePricingRulesCallable()");
  }

  public UnaryCallable<BatchDeactivatePricingRulesRequest, BatchDeactivatePricingRulesResponse>
      batchDeactivatePricingRulesCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: batchDeactivatePricingRulesCallable()");
  }

  public UnaryCallable<
          BatchEnableTargetCpmPricingRulesRequest, BatchEnableTargetCpmPricingRulesResponse>
      batchEnableTargetCpmPricingRulesCallable() {
    throw new UnsupportedOperationException(
        "Not implemented: batchEnableTargetCpmPricingRulesCallable()");
  }

  @Override
  public abstract void close();
}
