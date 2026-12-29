/*
 * Copyright 2024 Google LLC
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

package com.google.cloud.bigquery.jdbc;

import com.google.cloud.Tuple;
import com.google.cloud.bigquery.QueryJobConfiguration;
import com.google.cloud.bigquery.QueryParameterValue;
import com.google.cloud.bigquery.StandardSQLTypeName;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.exception.BigQueryJdbcSqlFeatureNotSupportedException;
import com.google.cloud.bigquery.jdbc.telemetry.v1.DriverFeature;
import com.google.cloud.bigquery.jdbc.telemetry.v1.TelemetryManager;
import java.math.BigInteger;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

class BigQueryParameterHandler {
  private static final BigQueryJdbcCustomLogger LOG =
      new BigQueryJdbcCustomLogger(BigQueryParameterHandler.class.getName());
  private final int parametersArraySize;
  private final boolean enableTimestampPicos;
  private final boolean recordTelemetry;

  /**
   * DRIVER_FEATURE_PARAMETER_BINDING is an adoption signal, recorded once per handler (i.e. per
   * prepared statement) rather than once per setX call. Handlers are confined to one statement,
   * which JDBC defines as single-threaded, so a plain field is sufficient.
   */
  private boolean bindingRecorded;

  private void recordBinding() {
    if (this.recordTelemetry && !this.bindingRecorded) {
      this.bindingRecorded = true;
      TelemetryManager.recordFeatureUsage(DriverFeature.DRIVER_FEATURE_PARAMETER_BINDING);
    }
  }

  final ArrayList<BigQueryJdbcParameter> parametersList;
  // TIMESTAMP is rendered in UTC with a trailing 'Z': the instant is preserved, the output does not
  // depend on the JVM zone, and QueryParameterValue's validator accepts 'Z' but rejects "-05:00".
  // Locale.ROOT marks these as wire formats; the patterns are numeric-only, so it is a guard, not
  // a fix.
  private static final DateTimeFormatter TIMESTAMP_MICROS_UTC =
      DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss.SSSSSSXXX", Locale.ROOT);
  private static final DateTimeFormatter TIMESTAMP_NANOS_UTC =
      DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss.SSSSSSSSSXXX", Locale.ROOT);
  // DATETIME is a zone-less wall clock; the validator requires six fraction digits and no offset.
  private static final DateTimeFormatter DATETIME_MICROS =
      DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss.SSSSSS", Locale.ROOT);
  private static final DateTimeFormatter DATE_DIGITS =
      DateTimeFormatter.ofPattern("uuuu-MM-dd", Locale.ROOT);
  private static final DateTimeFormatter TIME_MICROS =
      DateTimeFormatter.ofPattern("HH:mm:ss.SSSSSS", Locale.ROOT);

  /** Wall-clock digits for DATETIME (read as UTC if sent to TIMESTAMP). Nanos are truncated. */
  static String formatDateTimeDigits(LocalDateTime value) {
    return DATETIME_MICROS.format(value);
  }

  /**
   * The value and declared class a java.time object is bound with by {@code setObject}, or null if
   * {@code value} is not a supported java.time type. LocalDate and LocalTime stay unboxed so their
   * digits are sent as-is; LocalDateTime is bound as STRING so both DATETIME and TIMESTAMP columns
   * accept it.
   */
  static Tuple<Object, Class<?>> bindingForJavaTime(Object value) {
    if (value instanceof LocalDate) {
      return Tuple.of(value, Date.class);
    }
    if (value instanceof LocalTime) {
      return Tuple.of(value, Time.class);
    }
    if (value instanceof LocalDateTime) {
      return Tuple.of(formatDateTimeDigits((LocalDateTime) value), String.class);
    }
    if (value instanceof OffsetDateTime) {
      return Tuple.of(Timestamp.from(((OffsetDateTime) value).toInstant()), Timestamp.class);
    }
    if (value instanceof ZonedDateTime) {
      return Tuple.of(Timestamp.from(((ZonedDateTime) value).toInstant()), Timestamp.class);
    }
    if (value instanceof Instant) {
      return Tuple.of(Timestamp.from((Instant) value), Timestamp.class);
    }
    return null;
  }

  BigQueryParameterHandler(int parameterCount) {
    this(parameterCount, false);
  }

  BigQueryParameterHandler(int parameterCount, boolean enableTimestampPicos) {
    this(parameterCount, enableTimestampPicos, true);
  }

  BigQueryParameterHandler(
      int parameterCount, boolean enableTimestampPicos, boolean recordTelemetry) {
    this(parameterCount, new ArrayList<>(parameterCount), enableTimestampPicos, recordTelemetry);
  }

  BigQueryParameterHandler(
      int parameterCount,
      ArrayList<BigQueryJdbcParameter> parametersList,
      boolean enableTimestampPicos) {
    this(parameterCount, parametersList, enableTimestampPicos, true);
  }

  BigQueryParameterHandler(
      int parameterCount,
      ArrayList<BigQueryJdbcParameter> parametersList,
      boolean enableTimestampPicos,
      boolean recordTelemetry) {
    this.parametersArraySize = parameterCount;
    this.parametersList = parametersList;
    this.enableTimestampPicos = enableTimestampPicos;
    this.recordTelemetry = recordTelemetry;
  }

  // Indicates whether the parameter is input, output or both
  // Default is UNSPECIFIED
  // Used by CallableStatement
  enum BigQueryStatementParameterType {
    UNSPECIFIED,
    IN,
    OUT,
    INOUT
  };

  QueryJobConfiguration.Builder configureParameters(
      QueryJobConfiguration.Builder jobConfigurationBuilder) throws SQLException {
    LOG.finest("++enter++");
    for (int i = 1; i <= this.parametersArraySize; i++) {

      int arrayIndex = i - 1;
      if (this.parametersList.size() <= arrayIndex
          || this.parametersList.get(arrayIndex) == null
          || !this.parametersList.get(arrayIndex).isBound()) {
        throw new BigQueryJdbcException(
            String.format(
                "One or more parameters missing in Prepared statement. No value was set for"
                    + " parameter %d of %d.",
                i, this.parametersArraySize));
      }

      BigQueryJdbcParameter parameter = this.parametersList.get(arrayIndex);
      QueryParameterValue queryParam =
          toQueryParameterValue(i, parameter, this.enableTimestampPicos);
      LOG.finest(
          "Parameter of type %s (isNull=%s) at index %d added to QueryJobConfiguration",
          parameter.getSqlType(), parameter.getValue() == null, i);
      jobConfigurationBuilder.addPositionalParameter(queryParam);
    }
    return jobConfigurationBuilder;
  }

  static QueryParameterValue toQueryParameterValue(
      int index, BigQueryJdbcParameter parameter, boolean enableTimestampPicos)
      throws BigQueryJdbcException {
    StandardSQLTypeName sqlType = parameter.getSqlType();
    if (sqlType == StandardSQLTypeName.RANGE && parameter.getValue() == null) {
      // QueryParameterValue.toValuePb() dereferences getRangeValues() unconditionally on RANGE.
      throw new BigQueryJdbcException(
          String.format(
              "Failed to convert parameter %d for type RANGE (null RANGE without element type is"
                  + " not supported).",
              index));
    }
    try {
      Object formatted =
          formatValueForQueryParameter(parameter.getValue(), sqlType, enableTimestampPicos);
      return QueryParameterValue.of(formatted, sqlType);
    } catch (IllegalArgumentException
        | ArithmeticException
        | DateTimeException
        | UnsupportedOperationException ex) {
      // Deliberately omit chaining ex: QueryParameterValue quotes raw input (for example in
      // DateTimeParseException), which BigQueryJdbcContextProxy logs at SEVERE.
      throw new BigQueryJdbcException(
          String.format(
              "Failed to convert parameter %d for type %s (%s).",
              index, sqlType, ex.getClass().getSimpleName()));
    }
  }

  static Object formatValueForQueryParameter(
      Object parameterValue, StandardSQLTypeName sqlType, boolean enableTimestampPicos) {
    if (parameterValue == null) {
      return null;
    }
    if (sqlType == StandardSQLTypeName.INT64) {
      if (parameterValue instanceof BigInteger) {
        return ((BigInteger) parameterValue).longValueExact();
      }
      if (parameterValue instanceof Short || parameterValue instanceof Byte) {
        return ((Number) parameterValue).longValue();
      }
    }
    if (sqlType == StandardSQLTypeName.FLOAT64
        && (parameterValue instanceof Float
            || BigQueryPreparedStatement.isWholeInt64(parameterValue))) {
      return ((Number) parameterValue).doubleValue();
    }
    if (sqlType == StandardSQLTypeName.TIMESTAMP) {
      // Reduce to an Instant and render in UTC so digits and 'Z' can never disagree.
      if (parameterValue instanceof Timestamp) {
        return formatInstantUtc(((Timestamp) parameterValue).toInstant(), enableTimestampPicos);
      }
      if (parameterValue instanceof OffsetDateTime) {
        return formatInstantUtc(
            ((OffsetDateTime) parameterValue).toInstant(), enableTimestampPicos);
      }
      if (parameterValue instanceof ZonedDateTime) {
        return formatInstantUtc(((ZonedDateTime) parameterValue).toInstant(), enableTimestampPicos);
      }
      if (parameterValue instanceof Instant) {
        return formatInstantUtc((Instant) parameterValue, enableTimestampPicos);
      }
      if (parameterValue instanceof String) {
        String str = ((String) parameterValue).trim();
        if (str.length() > 10 && str.charAt(10) == 'T') {
          str = str.substring(0, 10) + ' ' + str.substring(11);
        }
        return BigQueryTemporalUtility.truncateFractionalSeconds(
            str, enableTimestampPicos ? 12 : 6);
      }
    }

    // Civil java.time values are sent as their digits. Boxing into java.sql would shift
    // 1582-10-05..14 (no such days in its calendar) and drop sub-second TIME digits.
    if (parameterValue instanceof LocalDate) {
      return DATE_DIGITS.format((LocalDate) parameterValue);
    }
    if (parameterValue instanceof LocalTime) {
      return TIME_MICROS.format((LocalTime) parameterValue);
    }
    if (parameterValue instanceof LocalDateTime) {
      return DATETIME_MICROS.format((LocalDateTime) parameterValue);
    }

    if (parameterValue instanceof Timestamp) {
      // DATETIME slot: JVM-local wall-clock digits, six-digit fraction, no offset (prior
      // behaviour).
      return DATETIME_MICROS.format(((Timestamp) parameterValue).toLocalDateTime());
    }

    if (parameterValue instanceof Time) {
      String timeStr = parameterValue.toString();
      if (timeStr.length() == 8) {
        return timeStr + ".000000";
      }
      return timeStr;
    }
    if (parameterValue instanceof Date || parameterValue instanceof java.util.Date) {
      return parameterValue.toString();
    }
    return parameterValue;
  }

  /** Renders an absolute instant as UTC wall-clock digits with a trailing 'Z'. */
  private static String formatInstantUtc(Instant instant, boolean enableTimestampPicos) {
    // Fixed-width 'S' truncates (does not round), matching the legacy nanos/1000*1000 behaviour.
    return (enableTimestampPicos ? TIMESTAMP_NANOS_UTC : TIMESTAMP_MICROS_UTC)
        .format(instant.atOffset(ZoneOffset.UTC));
  }

  private BigQueryJdbcParameter getOrCreateParameter(int parameterIndex) {
    int arrayIndex = parameterIndex - 1;
    parametersList.ensureCapacity(parameterIndex);
    while (parametersList.size() < parameterIndex) {
      parametersList.add(null);
    }
    BigQueryJdbcParameter parameter = parametersList.get(arrayIndex);
    if (parameter == null) {
      parameter = new BigQueryJdbcParameter();
      parameter.setIndex(parameterIndex);
      parametersList.set(arrayIndex, parameter);
    }
    return parameter;
  }

  // A null still needs a type, since BigQuery rejects an untyped one. Preference order is the type
  // the caller named, the dry-run inferred type, the slot's last bound type, then STRING.
  void setNullParameter(int parameterIndex, Class<?> declaredJavaType) {
    LOG.finest("++enter++");
    checkValidIndex(parameterIndex);

    BigQueryJdbcParameter parameter = getOrCreateParameter(parameterIndex);
    Class<?> javaType = declaredJavaType;
    StandardSQLTypeName sqlType;
    if (javaType != null) {
      // Keep the caller's class instead of round-tripping it through BigQuery, which would report
      // an Integer back as a Long.
      sqlType = BigQueryTypeRegistry.toBigQueryType(javaType);
    } else {
      sqlType = parameter.getInferredSqlType();
      if (sqlType == null) {
        sqlType = parameter.getSqlType();
      }
      if (sqlType == null) {
        sqlType = StandardSQLTypeName.STRING;
      }
      javaType = BigQueryTypeRegistry.toJavaClass(sqlType);
    }

    parameter.setIndex(parameterIndex);
    parameter.setValue(null);
    parameter.bindType(javaType, sqlType);
    parameter.setUntypedNull(declaredJavaType == null);
    parameter.setParamName("");
    parameter.setParamType(preserveOutRegistration(parameter.getParamType()));
    parameter.setScale(-1);

    recordBinding();

    LOG.finest("Parameter set { %s }", parameter);
  }

  void setParameter(int parameterIndex, Object value, Class type) {
    LOG.finest("++enter++");
    LOG.finest("setParameter called by : %s", type.getName());
    checkValidIndex(parameterIndex);

    BigQueryJdbcParameter parameter = getOrCreateParameter(parameterIndex);
    parameter.setIndex(parameterIndex);
    parameter.setValue(value);
    parameter.bindType(type, BigQueryTypeRegistry.toBigQueryType(type));
    parameter.setParamName("");
    parameter.setParamType(preserveOutRegistration(parameter.getParamType()));
    parameter.setScale(-1);

    recordBinding();

    LOG.finest("Parameter set { %s }", parameter);
  }

  private static BigQueryStatementParameterType preserveOutRegistration(
      BigQueryStatementParameterType current) {
    return current == BigQueryStatementParameterType.OUT
            || current == BigQueryStatementParameterType.INOUT
        ? BigQueryStatementParameterType.INOUT
        : BigQueryStatementParameterType.UNSPECIFIED;
  }

  // Records the type BigQuery inferred for a placeholder. Subordinate to the caller: a bound value
  // keeps its own type.
  boolean setInferredParameterType(int parameterIndex, StandardSQLTypeName sqlTypeName) {
    checkValidIndex(parameterIndex);
    BigQueryJdbcParameter parameter = getOrCreateParameter(parameterIndex);
    parameter.setIndex(parameterIndex);
    return parameter.suggestType(BigQueryTypeRegistry.toJavaClass(sqlTypeName), sqlTypeName);
  }

  private void checkValidIndex(int parameterIndex) {
    if (parameterIndex > this.parametersArraySize) {
      IndexOutOfBoundsException ex =
          new IndexOutOfBoundsException("All parameters already provided.");
      LOG.severe("All parameters already provided.", ex);
      throw ex;
    }
  }

  Object getParameter(int index) {
    // Index is 1-based. Converting to 0 based for java.
    int arrayIndex = index - 1;
    if (parametersList.size() <= arrayIndex || parametersList.get(arrayIndex) == null) {
      return null;
    }
    return parametersList.get(arrayIndex).getValue();
  }

  Class<?> getType(int index) {
    // Index is 1-based. Converting to 0 based for java.
    int arrayIndex = index - 1;
    if (parametersList.size() <= arrayIndex || parametersList.get(arrayIndex) == null) {
      return null;
    }
    return parametersList.get(arrayIndex).getType();
  }

  StandardSQLTypeName getSqlType(int index) {
    // Index is 1-based. Converting to 0 based for java.
    int arrayIndex = index - 1;
    if (parametersList.size() <= arrayIndex || parametersList.get(arrayIndex) == null) {
      return null;
    }
    return parametersList.get(arrayIndex).getSqlType();
  }

  void clearParameters() {
    LOG.finest("++enter++");
    for (BigQueryJdbcParameter param : this.parametersList) {
      if (param != null) {
        param.clearValue();
      }
    }
  }

  // set parameter by name and type
  void setParameter(
      String paramName,
      Object value,
      Class<?> type,
      BigQueryStatementParameterType paramType,
      int scale) {
    LOG.finest("++enter++");
    LOG.finest("setParameter called by : %s", type.getName());
    if (paramName == null || paramName.isEmpty()) {
      IllegalArgumentException ex =
          new IllegalArgumentException("paramName cannot be null or empty");
      LOG.severe("paramName cannot be null or empty", ex);
      throw ex;
    }
    BigQueryJdbcParameter parameter = null;
    for (BigQueryJdbcParameter p : parametersList) {
      if (paramName.equals(p.getParamName())) {
        parameter = p;
        break;
      }
    }
    if (parameter == null) {
      // Add new parameter.
      parameter = new BigQueryJdbcParameter();
      parameter.setIndex(-1);
    }
    parameter.setValue(value);
    parameter.bindType(type, BigQueryTypeRegistry.toBigQueryType(type));
    parameter.setParamName(paramName);
    parameter.setParamType(paramType);
    parameter.setScale(scale);

    if (parameter.getIndex() == -1) {
      parametersList.add(parameter);
    }

    recordBinding();

    LOG.finest("Parameter set { %s }", parameter);
  }

  // set parameter by index and type
  void setParameter(
      int parameterIndex,
      Object value,
      Class<?> type,
      BigQueryStatementParameterType paramType,
      int scale)
      throws BigQueryJdbcSqlFeatureNotSupportedException {
    LOG.finest("++enter++");
    LOG.finest("setParameter called by : %s", type.getName());
    checkValidIndex(parameterIndex);

    BigQueryJdbcParameter parameter = getOrCreateParameter(parameterIndex);

    parameter.setIndex(parameterIndex);
    parameter.setValue(value);
    parameter.bindType(type, BigQueryTypeRegistry.toBigQueryType(type));
    parameter.setParamName("");
    parameter.setParamType(paramType);
    parameter.setScale(scale);

    recordBinding();

    LOG.finest("Parameter set { %s }", parameter);
  }

  // Get Parameter by name
  Object getParameter(String name) {
    for (BigQueryJdbcParameter p : parametersList) {
      if (name.equals(p.getParamName())) {
        return p.getValue();
      }
    }
    return null;
  }

  // Get parameter type by index
  BigQueryStatementParameterType getParameterType(int index) {
    // Index is 1-based. Converting to 0 based for java.
    int arrayIndex = index - 1;
    if (parametersList.size() <= arrayIndex || parametersList.get(arrayIndex) == null) {
      return null;
    }
    return parametersList.get(arrayIndex).getParamType();
  }

  // Get parameter type by name
  BigQueryStatementParameterType getParameterType(String name) {
    for (BigQueryJdbcParameter p : parametersList) {
      if (name.equals(p.getParamName())) {
        return p.getParamType();
      }
    }
    return null;
  }

  // Get scale type by index
  int getParameterScale(int index) {
    // Index is 1-based. Converting to 0 based for java.
    int arrayIndex = index - 1;
    if (parametersList.size() <= arrayIndex || parametersList.get(arrayIndex) == null) {
      return -1;
    }
    return parametersList.get(arrayIndex).getScale();
  }

  // Get parameter scale by name
  int getParameterScale(String name) {
    for (BigQueryJdbcParameter p : parametersList) {
      if (name.equals(p.getParamName())) {
        return p.getScale();
      }
    }
    return -1;
  }

  Class<?> getType(String name) {
    for (BigQueryJdbcParameter p : parametersList) {
      if (name.equals(p.getParamName())) {
        return p.getType();
      }
    }
    return null;
  }

  StandardSQLTypeName getSqlType(String name) {
    for (BigQueryJdbcParameter p : parametersList) {
      if (name.equals(p.getParamName())) {
        return p.getSqlType();
      }
    }
    return null;
  }

  int getParametersArraySize() {
    return this.parametersArraySize;
  }
}
