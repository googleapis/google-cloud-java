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

package com.google.ads.admanager.v1;

import com.google.api.pathtemplate.PathTemplate;
import com.google.api.resourcenames.ResourceName;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Generated;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

// AUTO-GENERATED DOCUMENTATION AND CLASS.
@NullMarked
@Generated("by gapic-generator-java")
public class ProposalLineItemName implements ResourceName {
  private static final PathTemplate NETWORK_CODE_PROPOSAL_LINE_ITEM =
      PathTemplate.createWithoutUrlEncoding(
          "networks/{network_code}/proposalLineItems/{proposal_line_item}");
  private volatile Map<String, String> fieldValuesMap;
  private final String networkCode;
  private final String proposalLineItem;

  @Deprecated
  protected ProposalLineItemName() {
    networkCode = null;
    proposalLineItem = null;
  }

  private ProposalLineItemName(Builder builder) {
    networkCode = Preconditions.checkNotNull(builder.getNetworkCode());
    proposalLineItem = Preconditions.checkNotNull(builder.getProposalLineItem());
  }

  public String getNetworkCode() {
    return networkCode;
  }

  public String getProposalLineItem() {
    return proposalLineItem;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public Builder toBuilder() {
    return new Builder(this);
  }

  public static ProposalLineItemName of(String networkCode, String proposalLineItem) {
    return newBuilder().setNetworkCode(networkCode).setProposalLineItem(proposalLineItem).build();
  }

  public static String format(String networkCode, String proposalLineItem) {
    return newBuilder()
        .setNetworkCode(networkCode)
        .setProposalLineItem(proposalLineItem)
        .build()
        .toString();
  }

  public static @Nullable ProposalLineItemName parse(String formattedString) {
    if (formattedString.isEmpty()) {
      return null;
    }
    Map<String, String> matchMap =
        NETWORK_CODE_PROPOSAL_LINE_ITEM.validatedMatch(
            formattedString, "ProposalLineItemName.parse: formattedString not in valid format");
    return of(matchMap.get("network_code"), matchMap.get("proposal_line_item"));
  }

  public static List<ProposalLineItemName> parseList(List<String> formattedStrings) {
    List<ProposalLineItemName> list = new ArrayList<>(formattedStrings.size());
    for (String formattedString : formattedStrings) {
      list.add(parse(formattedString));
    }
    return list;
  }

  public static List<String> toStringList(List<@Nullable ProposalLineItemName> values) {
    List<String> list = new ArrayList<>(values.size());
    for (ProposalLineItemName value : values) {
      if (value == null) {
        list.add("");
      } else {
        list.add(value.toString());
      }
    }
    return list;
  }

  public static boolean isParsableFrom(String formattedString) {
    return NETWORK_CODE_PROPOSAL_LINE_ITEM.matches(formattedString);
  }

  @Override
  public Map<String, String> getFieldValuesMap() {
    if (fieldValuesMap == null) {
      synchronized (this) {
        if (fieldValuesMap == null) {
          ImmutableMap.Builder<String, String> fieldMapBuilder = ImmutableMap.builder();
          if (networkCode != null) {
            fieldMapBuilder.put("network_code", networkCode);
          }
          if (proposalLineItem != null) {
            fieldMapBuilder.put("proposal_line_item", proposalLineItem);
          }
          fieldValuesMap = fieldMapBuilder.build();
        }
      }
    }
    return fieldValuesMap;
  }

  public String getFieldValue(String fieldName) {
    return getFieldValuesMap().get(fieldName);
  }

  @Override
  public String toString() {
    return NETWORK_CODE_PROPOSAL_LINE_ITEM.instantiate(
        "network_code", networkCode, "proposal_line_item", proposalLineItem);
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (o == this) {
      return true;
    }
    if (o != null && getClass() == o.getClass()) {
      ProposalLineItemName that = ((ProposalLineItemName) o);
      return Objects.equals(this.networkCode, that.networkCode)
          && Objects.equals(this.proposalLineItem, that.proposalLineItem);
    }
    return false;
  }

  @Override
  public int hashCode() {
    int h = 1;
    h *= 1000003;
    h ^= Objects.hashCode(networkCode);
    h *= 1000003;
    h ^= Objects.hashCode(proposalLineItem);
    return h;
  }

  /** Builder for networks/{network_code}/proposalLineItems/{proposal_line_item}. */
  public static class Builder {
    private String networkCode;
    private String proposalLineItem;

    protected Builder() {}

    public String getNetworkCode() {
      return networkCode;
    }

    public String getProposalLineItem() {
      return proposalLineItem;
    }

    public Builder setNetworkCode(String networkCode) {
      this.networkCode = networkCode;
      return this;
    }

    public Builder setProposalLineItem(String proposalLineItem) {
      this.proposalLineItem = proposalLineItem;
      return this;
    }

    private Builder(ProposalLineItemName proposalLineItemName) {
      this.networkCode = proposalLineItemName.networkCode;
      this.proposalLineItem = proposalLineItemName.proposalLineItem;
    }

    public ProposalLineItemName build() {
      return new ProposalLineItemName(this);
    }
  }
}
