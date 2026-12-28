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

package com.google.shopping.merchant.accounts.v1;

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
public class LoyaltyProgramName implements ResourceName {
  private static final PathTemplate ACCOUNT_PROGRAM_LOYALTY_PROGRAM =
      PathTemplate.createWithoutUrlEncoding(
          "accounts/{account}/programs/{program}/loyaltyPrograms/{loyalty_program}");
  private volatile Map<String, String> fieldValuesMap;
  private final String account;
  private final String program;
  private final String loyaltyProgram;

  @Deprecated
  protected LoyaltyProgramName() {
    account = null;
    program = null;
    loyaltyProgram = null;
  }

  private LoyaltyProgramName(Builder builder) {
    account = Preconditions.checkNotNull(builder.getAccount());
    program = Preconditions.checkNotNull(builder.getProgram());
    loyaltyProgram = Preconditions.checkNotNull(builder.getLoyaltyProgram());
  }

  public String getAccount() {
    return account;
  }

  public String getProgram() {
    return program;
  }

  public String getLoyaltyProgram() {
    return loyaltyProgram;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public Builder toBuilder() {
    return new Builder(this);
  }

  public static LoyaltyProgramName of(String account, String program, String loyaltyProgram) {
    return newBuilder()
        .setAccount(account)
        .setProgram(program)
        .setLoyaltyProgram(loyaltyProgram)
        .build();
  }

  public static String format(String account, String program, String loyaltyProgram) {
    return newBuilder()
        .setAccount(account)
        .setProgram(program)
        .setLoyaltyProgram(loyaltyProgram)
        .build()
        .toString();
  }

  public static @Nullable LoyaltyProgramName parse(String formattedString) {
    if (formattedString.isEmpty()) {
      return null;
    }
    Map<String, String> matchMap =
        ACCOUNT_PROGRAM_LOYALTY_PROGRAM.validatedMatch(
            formattedString, "LoyaltyProgramName.parse: formattedString not in valid format");
    return of(matchMap.get("account"), matchMap.get("program"), matchMap.get("loyalty_program"));
  }

  public static List<LoyaltyProgramName> parseList(List<String> formattedStrings) {
    List<LoyaltyProgramName> list = new ArrayList<>(formattedStrings.size());
    for (String formattedString : formattedStrings) {
      list.add(parse(formattedString));
    }
    return list;
  }

  public static List<String> toStringList(List<@Nullable LoyaltyProgramName> values) {
    List<String> list = new ArrayList<>(values.size());
    for (LoyaltyProgramName value : values) {
      if (value == null) {
        list.add("");
      } else {
        list.add(value.toString());
      }
    }
    return list;
  }

  public static boolean isParsableFrom(String formattedString) {
    return ACCOUNT_PROGRAM_LOYALTY_PROGRAM.matches(formattedString);
  }

  @Override
  public Map<String, String> getFieldValuesMap() {
    if (fieldValuesMap == null) {
      synchronized (this) {
        if (fieldValuesMap == null) {
          ImmutableMap.Builder<String, String> fieldMapBuilder = ImmutableMap.builder();
          if (account != null) {
            fieldMapBuilder.put("account", account);
          }
          if (program != null) {
            fieldMapBuilder.put("program", program);
          }
          if (loyaltyProgram != null) {
            fieldMapBuilder.put("loyalty_program", loyaltyProgram);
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
    return ACCOUNT_PROGRAM_LOYALTY_PROGRAM.instantiate(
        "account", account, "program", program, "loyalty_program", loyaltyProgram);
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (o == this) {
      return true;
    }
    if (o != null && getClass() == o.getClass()) {
      LoyaltyProgramName that = ((LoyaltyProgramName) o);
      return Objects.equals(this.account, that.account)
          && Objects.equals(this.program, that.program)
          && Objects.equals(this.loyaltyProgram, that.loyaltyProgram);
    }
    return false;
  }

  @Override
  public int hashCode() {
    int h = 1;
    h *= 1000003;
    h ^= Objects.hashCode(account);
    h *= 1000003;
    h ^= Objects.hashCode(program);
    h *= 1000003;
    h ^= Objects.hashCode(loyaltyProgram);
    return h;
  }

  /** Builder for accounts/{account}/programs/{program}/loyaltyPrograms/{loyalty_program}. */
  public static class Builder {
    private String account;
    private String program;
    private String loyaltyProgram;

    protected Builder() {}

    public String getAccount() {
      return account;
    }

    public String getProgram() {
      return program;
    }

    public String getLoyaltyProgram() {
      return loyaltyProgram;
    }

    public Builder setAccount(String account) {
      this.account = account;
      return this;
    }

    public Builder setProgram(String program) {
      this.program = program;
      return this;
    }

    public Builder setLoyaltyProgram(String loyaltyProgram) {
      this.loyaltyProgram = loyaltyProgram;
      return this;
    }

    private Builder(LoyaltyProgramName loyaltyProgramName) {
      this.account = loyaltyProgramName.account;
      this.program = loyaltyProgramName.program;
      this.loyaltyProgram = loyaltyProgramName.loyaltyProgram;
    }

    public LoyaltyProgramName build() {
      return new LoyaltyProgramName(this);
    }
  }
}
