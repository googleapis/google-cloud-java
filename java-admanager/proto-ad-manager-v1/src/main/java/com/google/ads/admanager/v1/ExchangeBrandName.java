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
public class ExchangeBrandName implements ResourceName {
  private static final PathTemplate NETWORK_CODE_EXCHANGE_BRAND =
      PathTemplate.createWithoutUrlEncoding(
          "networks/{network_code}/exchangeBrands/{exchange_brand}");
  private volatile Map<String, String> fieldValuesMap;
  private final String networkCode;
  private final String exchangeBrand;

  @Deprecated
  protected ExchangeBrandName() {
    networkCode = null;
    exchangeBrand = null;
  }

  private ExchangeBrandName(Builder builder) {
    networkCode = Preconditions.checkNotNull(builder.getNetworkCode());
    exchangeBrand = Preconditions.checkNotNull(builder.getExchangeBrand());
  }

  public String getNetworkCode() {
    return networkCode;
  }

  public String getExchangeBrand() {
    return exchangeBrand;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public Builder toBuilder() {
    return new Builder(this);
  }

  public static ExchangeBrandName of(String networkCode, String exchangeBrand) {
    return newBuilder().setNetworkCode(networkCode).setExchangeBrand(exchangeBrand).build();
  }

  public static String format(String networkCode, String exchangeBrand) {
    return newBuilder()
        .setNetworkCode(networkCode)
        .setExchangeBrand(exchangeBrand)
        .build()
        .toString();
  }

  public static @Nullable ExchangeBrandName parse(String formattedString) {
    if (formattedString.isEmpty()) {
      return null;
    }
    Map<String, String> matchMap =
        NETWORK_CODE_EXCHANGE_BRAND.validatedMatch(
            formattedString, "ExchangeBrandName.parse: formattedString not in valid format");
    return of(matchMap.get("network_code"), matchMap.get("exchange_brand"));
  }

  public static List<ExchangeBrandName> parseList(List<String> formattedStrings) {
    List<ExchangeBrandName> list = new ArrayList<>(formattedStrings.size());
    for (String formattedString : formattedStrings) {
      list.add(parse(formattedString));
    }
    return list;
  }

  public static List<String> toStringList(List<@Nullable ExchangeBrandName> values) {
    List<String> list = new ArrayList<>(values.size());
    for (ExchangeBrandName value : values) {
      if (value == null) {
        list.add("");
      } else {
        list.add(value.toString());
      }
    }
    return list;
  }

  public static boolean isParsableFrom(String formattedString) {
    return NETWORK_CODE_EXCHANGE_BRAND.matches(formattedString);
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
          if (exchangeBrand != null) {
            fieldMapBuilder.put("exchange_brand", exchangeBrand);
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
    return NETWORK_CODE_EXCHANGE_BRAND.instantiate(
        "network_code", networkCode, "exchange_brand", exchangeBrand);
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (o == this) {
      return true;
    }
    if (o != null && getClass() == o.getClass()) {
      ExchangeBrandName that = ((ExchangeBrandName) o);
      return Objects.equals(this.networkCode, that.networkCode)
          && Objects.equals(this.exchangeBrand, that.exchangeBrand);
    }
    return false;
  }

  @Override
  public int hashCode() {
    int h = 1;
    h *= 1000003;
    h ^= Objects.hashCode(networkCode);
    h *= 1000003;
    h ^= Objects.hashCode(exchangeBrand);
    return h;
  }

  /** Builder for networks/{network_code}/exchangeBrands/{exchange_brand}. */
  public static class Builder {
    private String networkCode;
    private String exchangeBrand;

    protected Builder() {}

    public String getNetworkCode() {
      return networkCode;
    }

    public String getExchangeBrand() {
      return exchangeBrand;
    }

    public Builder setNetworkCode(String networkCode) {
      this.networkCode = networkCode;
      return this;
    }

    public Builder setExchangeBrand(String exchangeBrand) {
      this.exchangeBrand = exchangeBrand;
      return this;
    }

    private Builder(ExchangeBrandName exchangeBrandName) {
      this.networkCode = exchangeBrandName.networkCode;
      this.exchangeBrand = exchangeBrandName.exchangeBrand;
    }

    public ExchangeBrandName build() {
      return new ExchangeBrandName(this);
    }
  }
}
