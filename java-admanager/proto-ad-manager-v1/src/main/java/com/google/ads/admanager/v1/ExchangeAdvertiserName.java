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
public class ExchangeAdvertiserName implements ResourceName {
  private static final PathTemplate NETWORK_CODE_EXCHANGE_ADVERTISER =
      PathTemplate.createWithoutUrlEncoding(
          "networks/{network_code}/exchangeAdvertisers/{exchange_advertiser}");
  private volatile Map<String, String> fieldValuesMap;
  private final String networkCode;
  private final String exchangeAdvertiser;

  @Deprecated
  protected ExchangeAdvertiserName() {
    networkCode = null;
    exchangeAdvertiser = null;
  }

  private ExchangeAdvertiserName(Builder builder) {
    networkCode = Preconditions.checkNotNull(builder.getNetworkCode());
    exchangeAdvertiser = Preconditions.checkNotNull(builder.getExchangeAdvertiser());
  }

  public String getNetworkCode() {
    return networkCode;
  }

  public String getExchangeAdvertiser() {
    return exchangeAdvertiser;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public Builder toBuilder() {
    return new Builder(this);
  }

  public static ExchangeAdvertiserName of(String networkCode, String exchangeAdvertiser) {
    return newBuilder()
        .setNetworkCode(networkCode)
        .setExchangeAdvertiser(exchangeAdvertiser)
        .build();
  }

  public static String format(String networkCode, String exchangeAdvertiser) {
    return newBuilder()
        .setNetworkCode(networkCode)
        .setExchangeAdvertiser(exchangeAdvertiser)
        .build()
        .toString();
  }

  public static @Nullable ExchangeAdvertiserName parse(String formattedString) {
    if (formattedString.isEmpty()) {
      return null;
    }
    Map<String, String> matchMap =
        NETWORK_CODE_EXCHANGE_ADVERTISER.validatedMatch(
            formattedString, "ExchangeAdvertiserName.parse: formattedString not in valid format");
    return of(matchMap.get("network_code"), matchMap.get("exchange_advertiser"));
  }

  public static List<ExchangeAdvertiserName> parseList(List<String> formattedStrings) {
    List<ExchangeAdvertiserName> list = new ArrayList<>(formattedStrings.size());
    for (String formattedString : formattedStrings) {
      list.add(parse(formattedString));
    }
    return list;
  }

  public static List<String> toStringList(List<@Nullable ExchangeAdvertiserName> values) {
    List<String> list = new ArrayList<>(values.size());
    for (ExchangeAdvertiserName value : values) {
      if (value == null) {
        list.add("");
      } else {
        list.add(value.toString());
      }
    }
    return list;
  }

  public static boolean isParsableFrom(String formattedString) {
    return NETWORK_CODE_EXCHANGE_ADVERTISER.matches(formattedString);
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
          if (exchangeAdvertiser != null) {
            fieldMapBuilder.put("exchange_advertiser", exchangeAdvertiser);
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
    return NETWORK_CODE_EXCHANGE_ADVERTISER.instantiate(
        "network_code", networkCode, "exchange_advertiser", exchangeAdvertiser);
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (o == this) {
      return true;
    }
    if (o != null && getClass() == o.getClass()) {
      ExchangeAdvertiserName that = ((ExchangeAdvertiserName) o);
      return Objects.equals(this.networkCode, that.networkCode)
          && Objects.equals(this.exchangeAdvertiser, that.exchangeAdvertiser);
    }
    return false;
  }

  @Override
  public int hashCode() {
    int h = 1;
    h *= 1000003;
    h ^= Objects.hashCode(networkCode);
    h *= 1000003;
    h ^= Objects.hashCode(exchangeAdvertiser);
    return h;
  }

  /** Builder for networks/{network_code}/exchangeAdvertisers/{exchange_advertiser}. */
  public static class Builder {
    private String networkCode;
    private String exchangeAdvertiser;

    protected Builder() {}

    public String getNetworkCode() {
      return networkCode;
    }

    public String getExchangeAdvertiser() {
      return exchangeAdvertiser;
    }

    public Builder setNetworkCode(String networkCode) {
      this.networkCode = networkCode;
      return this;
    }

    public Builder setExchangeAdvertiser(String exchangeAdvertiser) {
      this.exchangeAdvertiser = exchangeAdvertiser;
      return this;
    }

    private Builder(ExchangeAdvertiserName exchangeAdvertiserName) {
      this.networkCode = exchangeAdvertiserName.networkCode;
      this.exchangeAdvertiser = exchangeAdvertiserName.exchangeAdvertiser;
    }

    public ExchangeAdvertiserName build() {
      return new ExchangeAdvertiserName(this);
    }
  }
}
