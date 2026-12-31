/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.bigquery.jdbc;

import com.google.cloud.bigquery.Field;
import com.google.cloud.bigquery.FieldList;
import com.google.cloud.bigquery.FieldValue;
import com.google.cloud.bigquery.StandardSQLTypeName;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.exception.BigQueryJdbcSqlFeatureNotSupportedException;
import com.google.cloud.bigquery.storage.v1.BigDecimalByteStringEncoder;
import com.google.cloud.bigquery.storage.v1.BigQuerySchemaUtil;
import com.google.cloud.bigquery.storage.v1.CivilTimeEncoder;
import com.google.common.collect.ImmutableMap;
import com.google.protobuf.ByteString;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FieldDescriptor;
import com.google.protobuf.DynamicMessage;
import java.math.BigDecimal;
import java.sql.Array;
import java.sql.Date;
import java.sql.Struct;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import org.apache.arrow.vector.PeriodDuration;

/**
 * A central, bidirectional engine for resolving and coercing types between JDBC, Java, and
 * BigQuery.
 */
final class BigQueryTypeRegistry {

  private static final TypeDescriptor<?>[] DESCRIPTORS_BY_ORDINAL;
  private static final Map<Class<?>, TypeDescriptor<?>> DESCRIPTORS_BY_CLASS;
  private static final Map<Integer, TypeDescriptor<?>> DESCRIPTORS_BY_JDBC_TYPE;

  private static final DateTimeFormatter TIMESTAMP_FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS");
  static final DateTimeFormatter DATE_DIGITS = strictFormatter("uuuu-MM-dd");
  static final DateTimeFormatter TIME_MICROS = strictFormatter("HH:mm:ss.SSSSSS");
  static final DateTimeFormatter DATETIME_MICROS = strictFormatter("uuuu-MM-dd HH:mm:ss.SSSSSS");
  private static final DateTimeFormatter TIMESTAMP_MICROS_UTC =
      strictFormatter("uuuu-MM-dd HH:mm:ss.SSSSSSXXX");
  private static final DateTimeFormatter TIMESTAMP_NANOS_UTC =
      strictFormatter("uuuu-MM-dd HH:mm:ss.SSSSSSSSSXXX");
  private static final BigDecimal NUMERIC_MAX =
      new BigDecimal("99999999999999999999999999999.999999999");
  private static final BigDecimal NUMERIC_MIN = NUMERIC_MAX.negate();
  private static final BigDecimal BIGNUMERIC_MAX =
      new BigDecimal(
          "578960446186580977117854925043439539266.34992332820282019728792003956564819967");
  private static final BigDecimal BIGNUMERIC_MIN =
      new BigDecimal(
          "-578960446186580977117854925043439539266.34992332820282019728792003956564819968");
  private static final Instant MIN_INSTANT = Instant.parse("0001-01-01T00:00:00Z");
  private static final Instant MAX_INSTANT = Instant.parse("9999-12-31T23:59:59.999999999Z");
  private static final TypeDescriptor.ProtoFieldEncoder TO_STRING_PROTO_ENCODER =
      (val, fd) -> val.toString();

  static {
    DESCRIPTORS_BY_ORDINAL = new TypeDescriptor<?>[StandardSQLTypeName.values().length];
    DESCRIPTORS_BY_CLASS = new ConcurrentHashMap<>();
    DESCRIPTORS_BY_JDBC_TYPE = new ConcurrentHashMap<>();

    register(createBoolDescriptor());
    register(createStringDescriptor());
    register(createInt64Descriptor());
    register(createFloat64Descriptor());
    register(createNumericDescriptor());
    register(createDateDescriptor());
    register(createTimestampDescriptor());
    register(createDatetimeDescriptor());
    register(createTimeDescriptor());
    register(createBytesDescriptor());
    register(createArrayDescriptor());
    register(createStructDescriptor());
    register(createJsonDescriptor());
    register(createBignumericDescriptor());
    register(createGeographyDescriptor());
    register(createIntervalDescriptor());
    register(createRangeDescriptor());
  }

  static TypeDescriptor<?> createBoolDescriptor() {
    return new TypeDescriptor<>(
        Types.BOOLEAN,
        Boolean.class,
        StandardSQLTypeName.BOOL,
        Arrays.asList(Boolean.class),
        (val, targetClass, zone) -> {
          if (val instanceof Boolean) {
            return val;
          }
          if (val instanceof Number) {
            return ((Number) val).longValue() != 0;
          }
          if (val instanceof String) {
            return Boolean.parseBoolean((String) val);
          }
          throw new BigQueryJdbcException("Cannot convert to BOOL: " + val);
        },
        (val, fd) -> (Boolean) val);
  }

  static TypeDescriptor<?> createStringDescriptor() {
    return new TypeDescriptor<>(
        Types.NVARCHAR,
        String.class,
        StandardSQLTypeName.STRING,
        Arrays.asList(String.class),
        (val, targetClass, zone) -> {
          if (val == null) {
            return null;
          }
          if (val instanceof byte[]) {
            return Base64.getEncoder().encodeToString((byte[]) val);
          }
          if (val instanceof Timestamp) {
            return TIMESTAMP_FORMATTER.format(((Timestamp) val).toLocalDateTime());
          }
          if (val instanceof Time) {
            return BigQueryTemporalUtility.TIME_FORMATTER.format(
                Instant.ofEpochMilli(((Time) val).getTime())
                    .atZone(ZoneId.systemDefault())
                    .toLocalTime());
          }
          return String.valueOf(val);
        },
        TO_STRING_PROTO_ENCODER);
  }

  static TypeDescriptor<?> createInt64Descriptor() {
    return new TypeDescriptor<>(
        Types.BIGINT,
        Long.class,
        StandardSQLTypeName.INT64,
        Arrays.asList(Long.class, Integer.class, Short.class, Byte.class),
        (val, targetClass, zone) -> {
          long longVal;
          if (val instanceof Number) {
            if (val instanceof BigDecimal) {
              BigDecimal bd = (BigDecimal) val;
              if (bd.compareTo(new BigDecimal(Long.MAX_VALUE)) > 0
                  || bd.compareTo(new BigDecimal(Long.MIN_VALUE)) < 0) {
                throw new BigQueryJdbcException("Value out of range for Long: " + bd);
              }
            }
            longVal = ((Number) val).longValue();
          } else if (val instanceof String) {
            longVal = Long.parseLong((String) val);
          } else if (val instanceof Boolean) {
            longVal = (Boolean) val ? 1L : 0L;
          } else {
            throw new BigQueryJdbcException("Cannot convert to INT64: " + val);
          }

          if (targetClass == Integer.class) {
            if (longVal > Integer.MAX_VALUE || longVal < Integer.MIN_VALUE) {
              throw new BigQueryJdbcException("Value out of range for Integer: " + longVal);
            }
            return (int) longVal;
          }
          if (targetClass == Short.class) {
            if (longVal > Short.MAX_VALUE || longVal < Short.MIN_VALUE) {
              throw new BigQueryJdbcException("Value out of range for Short: " + longVal);
            }
            return (short) longVal;
          }
          if (targetClass == Byte.class) {
            if (longVal > Byte.MAX_VALUE || longVal < Byte.MIN_VALUE) {
              throw new BigQueryJdbcException("Value out of range for Byte: " + longVal);
            }
            return (byte) longVal;
          }
          return longVal;
        },
        (val, fd) -> ((Number) val).longValue());
  }

  static TypeDescriptor<?> createFloat64Descriptor() {
    return new TypeDescriptor<>(
        Types.DOUBLE,
        Double.class,
        StandardSQLTypeName.FLOAT64,
        Arrays.asList(Double.class, Float.class),
        (val, targetClass, zone) -> {
          double doubleVal;
          if (val instanceof Number) doubleVal = ((Number) val).doubleValue();
          else if (val instanceof String) doubleVal = Double.parseDouble((String) val);
          else if (val instanceof Boolean) doubleVal = (Boolean) val ? 1.0 : 0.0;
          else throw new BigQueryJdbcException("Cannot convert to FLOAT64: " + val);

          if (targetClass == Float.class) {
            return (float) doubleVal;
          }
          return doubleVal;
        },
        EnumSet.of(
            StandardSQLTypeName.INT64, StandardSQLTypeName.NUMERIC, StandardSQLTypeName.BIGNUMERIC),
        BigQueryTypeRegistry::isValidWriteApiFloat64,
        (val, fd) -> ((Number) val).doubleValue());
  }

  static TypeDescriptor<?> createNumericDescriptor() {
    return new TypeDescriptor<>(
        Types.NUMERIC,
        BigDecimal.class,
        StandardSQLTypeName.NUMERIC,
        Arrays.asList(BigDecimal.class),
        (val, targetClass, zone) -> {
          if (val instanceof BigDecimal) {
            return val;
          }
          if (val instanceof ByteString) {
            return decodeDecimalByteString((ByteString) val, false);
          }
          if (val instanceof Number) {
            return new BigDecimal(val.toString());
          }
          if (val instanceof String) {
            return new BigDecimal((String) val);
          }
          if (val instanceof Boolean) {
            return (Boolean) val ? BigDecimal.ONE : BigDecimal.ZERO;
          }
          throw new BigQueryJdbcException("Cannot convert to NUMERIC: " + val);
        },
        Collections.singleton(StandardSQLTypeName.INT64),
        (val, pt, f) -> isValidWriteApiDecimal(val, pt, f, StandardSQLTypeName.NUMERIC),
        (val, fd) -> encodeDecimalByteString(val, false));
  }

  static TypeDescriptor<?> createDateDescriptor() {
    return new TypeDescriptor<>(
        Types.DATE,
        Date.class,
        StandardSQLTypeName.DATE,
        Arrays.asList(Date.class, LocalDate.class),
        (val, targetClass, zone) -> {
          // Modern fast-path: Bypass intermediate object creation for JSR-310 targets
          if (targetClass == LocalDate.class
              || targetClass == String.class
              || targetClass == LocalDateTime.class
              || isInstantView(targetClass)) {
            LocalDate localDate;
            if (val instanceof LocalDate) {
              localDate = (LocalDate) val;
            } else if (val instanceof Date) {
              localDate = ((Date) val).toLocalDate();
            } else if (val instanceof Timestamp) {
              localDate = ((Timestamp) val).toLocalDateTime().toLocalDate();
            } else if (val instanceof java.sql.Time) {
              throw new BigQueryJdbcException("Cannot convert to DATE: " + val);
            } else if (val instanceof java.util.Date) {
              localDate = new Date(((java.util.Date) val).getTime()).toLocalDate();
            } else if (val instanceof LocalDateTime) {
              localDate = ((LocalDateTime) val).toLocalDate();
            } else if (val instanceof Integer) {
              localDate = LocalDate.ofEpochDay(((Integer) val).longValue());
            } else if (val instanceof String) {
              localDate = LocalDate.parse((String) val);
            } else {
              throw new BigQueryJdbcException("Cannot convert to DATE: " + val);
            }
            if (targetClass == LocalDate.class) {
              return localDate;
            }
            if (targetClass == String.class) {
              return localDate.toString();
            }
            if (targetClass == LocalDateTime.class) {
              return localDate.atStartOfDay();
            }
            return anchorCivil(localDate.atStartOfDay(), targetClass, zone);
          }

          // Legacy path: Box values into java.sql.Date
          Date sqlDate;
          if (val instanceof Date) {
            sqlDate = (Date) val;
          } else if (val instanceof Timestamp) {
            LocalDate localDate =
                BigQueryTemporalUtility.unboxDateTime((Timestamp) val, zone).toLocalDate();
            sqlDate = BigQueryTemporalUtility.boxDate(localDate, zone);
          } else if (val instanceof java.sql.Time) {
            throw new BigQueryJdbcException("Cannot convert to DATE: " + val);
          } else if (val instanceof java.util.Date) {
            sqlDate = new Date(((java.util.Date) val).getTime());
          } else if (val instanceof LocalDate) {
            sqlDate = BigQueryTemporalUtility.boxDate((LocalDate) val, zone);
          } else if (val instanceof LocalDateTime) {
            sqlDate = BigQueryTemporalUtility.boxDate(((LocalDateTime) val).toLocalDate(), zone);
          } else if (val instanceof Integer) {
            LocalDate localDate = LocalDate.ofEpochDay(((Integer) val).longValue());
            sqlDate = BigQueryTemporalUtility.boxDate(localDate, zone);
          } else if (val instanceof String) {
            sqlDate = BigQueryTemporalUtility.boxDate((String) val, zone);
          } else {
            throw new BigQueryJdbcException("Cannot convert to DATE: " + val);
          }

          return sqlDate;
        },
        Collections.emptySet(),
        (val, pt, f) -> toWriteApiLocalDate(val) != null,
        (val, fd) -> (int) Objects.requireNonNull(toWriteApiLocalDate(val)).toEpochDay());
  }

  static TypeDescriptor<?> createDatetimeDescriptor() {
    return new TypeDescriptor<>(
        Types.TIMESTAMP,
        Timestamp.class,
        StandardSQLTypeName.DATETIME,
        Arrays.asList(Timestamp.class, LocalDateTime.class),
        (val, targetClass, zone) -> {
          if (val instanceof Timestamp && targetClass == Timestamp.class && zone == null) {
            return val;
          }
          if (val instanceof java.util.Date
              && !(val instanceof Timestamp)
              && targetClass == Timestamp.class
              && zone == null) {
            return new Timestamp(((java.util.Date) val).getTime());
          }

          LocalDateTime localDateTime;
          if (val instanceof LocalDateTime) {
            localDateTime = (LocalDateTime) val;
          } else if (val instanceof Timestamp) {
            localDateTime = BigQueryTemporalUtility.unboxDateTime((Timestamp) val, zone);
          } else if (val instanceof java.util.Date) {
            localDateTime =
                BigQueryTemporalUtility.unboxDateTime(
                    new Timestamp(((java.util.Date) val).getTime()), zone);
          } else if (val instanceof Long) {
            localDateTime = CivilTimeEncoder.decodePacked64DatetimeMicrosLocalDateTime((Long) val);
          } else if (val instanceof String) {
            String isoString =
                BigQueryTemporalUtility.truncateFractionalSeconds(
                    ((String) val).replace(' ', 'T'), 9);
            localDateTime = LocalDateTime.parse(isoString);
          } else {
            throw new BigQueryJdbcException("Cannot convert to DATETIME: " + val);
          }

          if (targetClass == LocalDateTime.class) {
            return localDateTime;
          }
          if (targetClass == String.class) {
            return TIMESTAMP_FORMATTER.format(localDateTime);
          }
          if (targetClass == LocalDate.class) {
            return localDateTime.toLocalDate();
          }
          if (targetClass == LocalTime.class) {
            return localDateTime.toLocalTime();
          }
          if (targetClass == Date.class) {
            return BigQueryTemporalUtility.boxDate(localDateTime.toLocalDate(), zone);
          }
          if (targetClass == Time.class) {
            return BigQueryTemporalUtility.boxTime(localDateTime.toLocalTime(), zone);
          }
          if (isInstantView(targetClass)) {
            return anchorCivil(localDateTime, targetClass, zone);
          }
          return BigQueryTemporalUtility.boxDateTime(localDateTime, zone);
        },
        Collections.singleton(StandardSQLTypeName.STRING),
        (val, pt, f) -> toWriteApiLocalDateTime(val, pt) != null,
        BigQueryTypeRegistry::encodeDatetimeProto);
  }

  static TypeDescriptor<?> createTimestampDescriptor() {
    return new TypeDescriptor<>(
        Types.TIMESTAMP,
        Timestamp.class,
        StandardSQLTypeName.TIMESTAMP,
        Arrays.asList(Timestamp.class, OffsetDateTime.class, Instant.class, ZonedDateTime.class),
        (val, targetClass, zone) -> {
          // Modern fast-path: Bypass intermediate object creation for JSR-310 targets
          if (isInstantView(targetClass)
              || targetClass == String.class
              || targetClass == LocalDateTime.class
              || targetClass == LocalDate.class
              || targetClass == LocalTime.class
              || targetClass == Date.class
              || targetClass == Time.class) {
            Instant instant;
            if (val instanceof Instant) {
              instant = (Instant) val;
            } else if (val instanceof OffsetDateTime) {
              instant = ((OffsetDateTime) val).toInstant();
            } else if (val instanceof ZonedDateTime) {
              instant = ((ZonedDateTime) val).toInstant();
            } else if (val instanceof Timestamp) {
              instant = ((Timestamp) val).toInstant();
            } else if (val instanceof java.util.Date) {
              instant = Instant.ofEpochMilli(((java.util.Date) val).getTime());
            } else if (val instanceof LocalDateTime) {
              instant = ((LocalDateTime) val).toInstant(ZoneOffset.UTC);
            } else if (val instanceof Long) {
              instant = Instant.EPOCH.plus((Long) val, java.time.temporal.ChronoUnit.MICROS);
            } else if (val instanceof String) {
              instant = BigQueryTemporalUtility.boxTimestamp((String) val).toInstant();
            } else {
              throw new BigQueryJdbcException("Cannot convert to TIMESTAMP: " + val);
            }

            if (isInstantView(targetClass)) {
              return renderInstant(instant, targetClass);
            }
            if (targetClass == String.class) {
              return TIMESTAMP_FORMATTER.format(instant.atOffset(ZoneOffset.UTC));
            }
            // java.time, not Timestamp.toLocalDateTime(), which shifts dates before 1582.
            ZonedDateTime local = instant.atZone(zone != null ? zone : ZoneId.systemDefault());
            if (targetClass == LocalDateTime.class) {
              return local.toLocalDateTime();
            }
            if (targetClass == LocalDate.class) {
              return local.toLocalDate();
            }
            if (targetClass == LocalTime.class) {
              return local.toLocalTime();
            }
            if (targetClass == Date.class) {
              return BigQueryTemporalUtility.boxDate(local.toLocalDate(), zone);
            }
            return BigQueryTemporalUtility.boxTime(local.toLocalTime(), zone);
          }

          // Legacy path: Box values into java.sql.Timestamp
          Timestamp ts;
          if (val instanceof Timestamp) {
            ts = (Timestamp) val;
          } else if (val instanceof java.util.Date) {
            ts = new Timestamp(((java.util.Date) val).getTime());
          } else if (val instanceof Instant) {
            ts = Timestamp.from((Instant) val);
          } else if (val instanceof OffsetDateTime) {
            ts = Timestamp.from(((OffsetDateTime) val).toInstant());
          } else if (val instanceof ZonedDateTime) {
            ts = Timestamp.from(((ZonedDateTime) val).toInstant());
          } else if (val instanceof LocalDateTime) {
            ts = Timestamp.from(((LocalDateTime) val).toInstant(ZoneOffset.UTC));
          } else if (val instanceof Long) {
            ts =
                Timestamp.from(
                    Instant.EPOCH.plus((Long) val, java.time.temporal.ChronoUnit.MICROS));
          } else if (val instanceof String) {
            ts = BigQueryTemporalUtility.boxTimestamp((String) val);
          } else {
            throw new BigQueryJdbcException("Cannot convert to TIMESTAMP: " + val);
          }

          return ts;
        },
        Collections.emptySet(),
        (val, pt, f) -> {
          Instant inst = extractInstant(val);
          return inst != null && !inst.isBefore(MIN_INSTANT) && !inst.isAfter(MAX_INSTANT);
        },
        BigQueryTypeRegistry::encodeTimestampProto);
  }

  static TypeDescriptor<?> createTimeDescriptor() {
    return new TypeDescriptor<>(
        Types.TIME,
        Time.class,
        StandardSQLTypeName.TIME,
        Arrays.asList(Time.class, LocalTime.class),
        (val, targetClass, zone) -> {
          if (targetClass == LocalTime.class || targetClass == String.class) {
            LocalTime localTime = null;
            if (val instanceof LocalTime) {
              localTime = (LocalTime) val;
            } else if (val instanceof String) {
              // Fast Path: Parse directly to LocalTime to preserve microsecond precision
              localTime =
                  LocalTime.parse(
                      BigQueryTemporalUtility.truncateFractionalSeconds((String) val, 9));
            } else if (val instanceof Long) {
              localTime = LocalTime.ofNanoOfDay((Long) val * 1_000L);
            } else if (val instanceof LocalDateTime) {
              localTime = ((LocalDateTime) val).toLocalTime();
            } else if (val instanceof Timestamp) {
              localTime = ((Timestamp) val).toLocalDateTime().toLocalTime();
            } else if (val instanceof Time) {
              localTime =
                  Instant.ofEpochMilli(((Time) val).getTime())
                      .atZone(ZoneId.systemDefault())
                      .toLocalTime();
            }
            if (localTime != null) {
              return targetClass == String.class
                  ? BigQueryTemporalUtility.TIME_FORMATTER.format(localTime)
                  : localTime;
            }
          }

          Time sqlTime;
          if (val instanceof Time) sqlTime = (Time) val;
          else if (val instanceof Timestamp) {
            LocalTime localTime =
                BigQueryTemporalUtility.unboxDateTime((Timestamp) val, zone).toLocalTime();
            sqlTime = BigQueryTemporalUtility.boxTime(localTime, zone);
          } else if (val instanceof Date) {
            throw new BigQueryJdbcException("Cannot convert to TIME: " + val);
          } else if (val instanceof java.util.Date)
            sqlTime = new Time(((java.util.Date) val).getTime());
          else if (val instanceof LocalTime) {
            sqlTime = BigQueryTemporalUtility.boxTime((LocalTime) val, zone);
          } else if (val instanceof LocalDateTime) {
            long millisOfDay = ((LocalDateTime) val).toLocalTime().toNanoOfDay() / 1_000_000;
            sqlTime = new Time(BigQueryTemporalUtility.getLocalMillis(millisOfDay, zone));
          } else if (val instanceof Long) {
            long millisOfDay = (Long) val / 1000;
            // Align with civil time anchoring
            sqlTime = new Time(BigQueryTemporalUtility.getLocalMillis(millisOfDay, zone));
          } else if (val instanceof String)
            sqlTime = BigQueryTemporalUtility.boxTime((String) val, zone);
          else throw new BigQueryJdbcException("Cannot convert to TIME: " + val);

          if (targetClass == LocalTime.class) {
            // java.sql.Time.toLocalTime() drops milliseconds (JDK bug).
            // We manually convert it using the JVM offset to preserve millisecond precision.
            long epochMillis = sqlTime.getTime();
            return Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalTime();
          }
          return sqlTime;
        },
        (val, fd) ->
            CivilTimeEncoder.encodePacked64TimeMicrosLocalTime(
                val instanceof LocalTime
                    ? ((LocalTime) val).truncatedTo(ChronoUnit.MICROS)
                    : LocalTime.parse(val.toString())));
  }

  static TypeDescriptor<?> createBytesDescriptor() {
    return new TypeDescriptor<>(
        Types.VARBINARY,
        byte[].class,
        StandardSQLTypeName.BYTES,
        Arrays.asList(byte[].class),
        (val, targetClass, zone) -> {
          if (val instanceof byte[]) {
            return val;
          } else if (val instanceof ByteString) {
            return ((ByteString) val).toByteArray();
          } else if (val instanceof String) {
            return Base64.getDecoder().decode((String) val);
          }
          throw new BigQueryJdbcException("Cannot convert to BYTES: " + val);
        },
        (val, fd) -> ByteString.copyFrom((byte[]) val));
  }

  static TypeDescriptor<?> createArrayDescriptor() {
    return new TypeDescriptor<>(
        Types.ARRAY,
        Array.class,
        StandardSQLTypeName.ARRAY,
        Arrays.asList(Array.class),
        (val, targetClass, zone) -> {
          if (val instanceof Array) {
            return val;
          }
          throw new BigQueryJdbcException("Cannot convert to ARRAY: " + val);
        });
  }

  static TypeDescriptor<?> createStructDescriptor() {
    return new TypeDescriptor<>(
        Types.STRUCT,
        Struct.class,
        StandardSQLTypeName.STRUCT,
        Arrays.asList(Struct.class),
        (val, targetClass, zone) -> {
          if (val instanceof Struct) {
            return val;
          }
          throw new BigQueryJdbcException("Cannot convert to STRUCT: " + val);
        });
  }

  static TypeDescriptor<?> createJsonDescriptor() {
    return new TypeDescriptor<>(
        Types.OTHER,
        String.class,
        StandardSQLTypeName.JSON,
        Arrays.asList(com.google.gson.JsonObject.class),
        (val, targetClass, zone) -> String.valueOf(val),
        TO_STRING_PROTO_ENCODER);
  }

  static TypeDescriptor<?> createBignumericDescriptor() {
    return new TypeDescriptor<>(
        Types.NUMERIC,
        BigDecimal.class,
        StandardSQLTypeName.BIGNUMERIC,
        Arrays.asList(BigDecimal.class),
        (val, targetClass, zone) -> {
          if (val instanceof BigDecimal) {
            return val;
          }
          if (val instanceof ByteString) {
            return decodeDecimalByteString((ByteString) val, true);
          }
          if (val instanceof Number) {
            return new BigDecimal(val.toString());
          }
          if (val instanceof String) {
            return new BigDecimal((String) val);
          }
          throw new BigQueryJdbcException("Cannot convert to BIGNUMERIC: " + val);
        },
        EnumSet.of(StandardSQLTypeName.INT64, StandardSQLTypeName.NUMERIC),
        (val, pt, f) -> isValidWriteApiDecimal(val, pt, f, StandardSQLTypeName.BIGNUMERIC),
        (val, fd) -> encodeDecimalByteString(val, true));
  }

  static TypeDescriptor<?> createGeographyDescriptor() {
    return new TypeDescriptor<>(
        Types.OTHER,
        String.class,
        StandardSQLTypeName.GEOGRAPHY,
        Arrays.asList(String.class),
        (val, targetClass, zone) -> String.valueOf(val),
        TO_STRING_PROTO_ENCODER);
  }

  static TypeDescriptor<?> createIntervalDescriptor() {
    return new TypeDescriptor<>(
        Types.OTHER,
        String.class,
        StandardSQLTypeName.INTERVAL,
        Arrays.asList(String.class),
        (val, targetClass, zone) -> {
          if (val == null) return null;
          if (val instanceof PeriodDuration) {
            PeriodDuration pd = (PeriodDuration) val;
            Period period = pd.getPeriod().normalized();
            StringBuilder builder = new StringBuilder();
            builder
                .append(period.getYears())
                .append("-")
                .append(period.getMonths())
                .append(" ")
                .append(period.getDays())
                .append(" ");
            Duration duration = pd.getDuration();
            if (duration.isNegative()) {
              builder.append("-");
              duration = duration.negated();
            }
            long hours = duration.toHours();
            duration = duration.minusHours(hours);
            long minutes = duration.toMinutes();
            duration = duration.minusMinutes(minutes);
            long seconds = duration.getSeconds();
            duration = duration.minusSeconds(seconds);
            long microseconds = duration.toNanos() / 1000;
            builder
                .append(hours)
                .append(":")
                .append(minutes)
                .append(":")
                .append(seconds)
                .append(".");

            if (microseconds == 0) {
              builder.append("0");
            } else {
              // Left pad to 6 digits to preserve mathematical correctness
              // e.g. 50 microseconds -> "000050" (so it prints .000050, not .50)
              String microsStr = String.format("%06d", microseconds);

              // Strip trailing zeroes to cleanly format the fraction
              // e.g. 1000 microseconds -> "001000" -> "001" (prints .001)
              int lastNonZero = microsStr.length() - 1;
              while (lastNonZero >= 0 && microsStr.charAt(lastNonZero) == '0') {
                lastNonZero--;
              }
              builder.append(microsStr.substring(0, lastNonZero + 1));
            }
            return builder.toString().replaceFirst("--", "-");
          }
          return String.valueOf(val);
        },
        TO_STRING_PROTO_ENCODER);
  }

  static TypeDescriptor<?> createRangeDescriptor() {
    return new TypeDescriptor<>(
        Types.OTHER,
        String.class,
        StandardSQLTypeName.RANGE,
        Arrays.asList(String.class),
        (val, targetClass, zone) -> val == null ? null : String.valueOf(val));
  }

  private static void register(TypeDescriptor<?> descriptor) {
    if (DESCRIPTORS_BY_ORDINAL[descriptor.getBqType().ordinal()] != null) {
      throw new IllegalStateException(
          "Error: Duplicate TypeDescriptor registration attempted for BigQuery type '"
              + descriptor.getBqType()
              + "'. A StandardSQLTypeName can only be registered once.");
    }
    DESCRIPTORS_BY_ORDINAL[descriptor.getBqType().ordinal()] = descriptor;
    DESCRIPTORS_BY_JDBC_TYPE.putIfAbsent(descriptor.getJdbcType(), descriptor);
    for (Class<?> clazz : descriptor.getSupportedJavaTypes()) {
      DESCRIPTORS_BY_CLASS.putIfAbsent(clazz, descriptor);
    }
  }

  private static boolean isInstantView(Class<?> targetClass) {
    return targetClass == Instant.class
        || targetClass == OffsetDateTime.class
        || targetClass == ZonedDateTime.class;
  }

  private static Object renderInstant(Instant instant, Class<?> targetClass) {
    if (targetClass == OffsetDateTime.class) {
      return instant.atOffset(ZoneOffset.UTC);
    }
    if (targetClass == ZonedDateTime.class) {
      return instant.atZone(ZoneOffset.UTC);
    }
    return instant;
  }

  private static Object anchorCivil(LocalDateTime civil, Class<?> targetClass, ZoneId zone) {
    ZoneId targetZone = zone != null ? zone : ZoneId.systemDefault();
    return renderInstant(civil.atZone(targetZone).toInstant(), targetClass);
  }

  private BigQueryTypeRegistry() {}

  /**
   * Returns the exact BigQuery StandardSQLTypeName for a given Java class. If no mapping is found,
   * returns StandardSQLTypeName.STRING as a fallback to preserve backward compatibility.
   */
  public static StandardSQLTypeName toBigQueryType(Class<?> clazz) {
    TypeDescriptor<?> descriptor = getDescriptorForClass(clazz);
    if (descriptor != null) {
      return descriptor.getBqType();
    }
    return StandardSQLTypeName.STRING; // Legacy fallback
  }

  /** Returns the JDBC Type constant for a given BigQuery type. */
  public static int toJdbcType(StandardSQLTypeName bqType) {
    if (bqType == null) {
      return java.sql.Types.OTHER;
    }
    int ordinal = bqType.ordinal();
    if (ordinal >= DESCRIPTORS_BY_ORDINAL.length || DESCRIPTORS_BY_ORDINAL[ordinal] == null) {
      return java.sql.Types.OTHER;
    }
    return DESCRIPTORS_BY_ORDINAL[ordinal].getJdbcType();
  }

  /**
   * Explicit mapping to resolve lossy reverse-lookups. Since multiple JDBC types (e.g., TINYINT,
   * INTEGER) map to a single BigQuery type (INT64), this map ensures strict JDBC compliance by
   * returning the exact Java class (e.g., Integer.class) expected for PreparedStatement binding.
   */
  private static final Map<Integer, Class<?>> JDBC_TO_JAVA_CLASS_MAP =
      ImmutableMap.<Integer, Class<?>>builder()
          .put(Types.BIGINT, Long.class)
          .put(Types.INTEGER, Integer.class)
          .put(Types.SMALLINT, Short.class)
          .put(Types.TINYINT, Byte.class)
          .put(Types.BOOLEAN, Boolean.class)
          .put(Types.DOUBLE, Double.class)
          .put(Types.FLOAT, Float.class)
          .put(Types.NUMERIC, BigDecimal.class)
          .put(Types.DECIMAL, BigDecimal.class)
          .put(Types.VARCHAR, String.class)
          .put(Types.CHAR, String.class)
          .put(Types.LONGVARCHAR, String.class)
          .put(Types.NVARCHAR, String.class)
          .put(Types.NCHAR, String.class)
          .put(Types.LONGNVARCHAR, String.class)
          .put(Types.TIMESTAMP, Timestamp.class)
          .put(Types.DATE, Date.class)
          .put(Types.TIME, Time.class)
          .put(Types.OTHER, String.class)
          .put(Types.BINARY, byte[].class)
          .put(Types.VARBINARY, byte[].class)
          .put(Types.LONGVARBINARY, byte[].class)
          .put(Types.STRUCT, Struct.class)
          .put(Types.BIT, Boolean.class)
          .put(Types.ARRAY, Array.class)
          .put(Types.NULL, String.class)
          .put(Types.REAL, Float.class)
          .put(Types.CLOB, String.class)
          .put(Types.NCLOB, String.class)
          .put(Types.BLOB, byte[].class)
          .build();

  /** Returns the exact default Java Class for a given BigQuery type, avoiding lossy mappings. */
  public static Class<?> toJavaClass(StandardSQLTypeName bqType) {
    if (bqType == null) {
      return String.class;
    }
    int ordinal = bqType.ordinal();
    if (ordinal >= DESCRIPTORS_BY_ORDINAL.length || DESCRIPTORS_BY_ORDINAL[ordinal] == null) {
      return String.class;
    }
    return DESCRIPTORS_BY_ORDINAL[ordinal].getDefaultJavaClass();
  }

  /**
   * Returns the standard Java Class equivalent for a given JDBC SQL type.
   *
   * @param jdbcType the generic JDBC SQL type (e.g., {@link Types#INTEGER})
   * @return the corresponding Java Class (e.g., {@link Integer})
   * @throws BigQueryJdbcSqlFeatureNotSupportedException if the given SQL type is not supported
   */
  public static Class<?> toJavaClass(int jdbcType)
      throws BigQueryJdbcSqlFeatureNotSupportedException {
    Class<?> clazz = JDBC_TO_JAVA_CLASS_MAP.get(jdbcType);
    if (clazz == null) {
      throw new BigQueryJdbcSqlFeatureNotSupportedException(
          "Unsupported Java type for SQL type: " + jdbcType);
    }
    return clazz;
  }

  /**
   * Converts the input value to the target class type by looking up the target class descriptor.
   */
  @SuppressWarnings("unchecked")
  public static <T> T convert(Object input, Class<T> targetClass) throws BigQueryJdbcException {
    if (input == null) {
      return null;
    }
    if (input instanceof FieldValue) {
      FieldValue fv = (FieldValue) input;
      if (fv.isNull()) return null;
      input = fv.getValue();
    }
    if (targetClass.isInstance(input)) {
      return (T) input;
    }
    TypeDescriptor<?> descriptor = getDescriptorForClass(targetClass);
    if (descriptor == null) {
      throw new BigQueryJdbcException("Unsupported target class: " + targetClass.getName());
    }
    try {
      return (T) descriptor.convert(input, targetClass, null);
    } catch (Exception e) {
      throw new BigQueryJdbcException(
          String.format("Failed to coerce value '%s' to %s", input, targetClass.getName()), e);
    }
  }

  /**
   * High-performance hotpath convert for ResultSets. Converts the input value using the default
   * mapping for the given BigQuery type via O(1) array indexing.
   */
  public static Object convert(Object input, StandardSQLTypeName bqType, ZoneId zoneId)
      throws BigQueryJdbcException {
    if (input == null) {
      return null;
    }
    if (input instanceof FieldValue) {
      FieldValue fv = (FieldValue) input;
      if (fv.isNull()) {
        return null;
      }
      input = unwrap(fv, bqType);
    }
    int ordinal = bqType.ordinal();
    if (ordinal >= DESCRIPTORS_BY_ORDINAL.length || DESCRIPTORS_BY_ORDINAL[ordinal] == null) {
      throw new BigQueryJdbcException("No type descriptor registered for BigQuery type: " + bqType);
    }
    TypeDescriptor<?> descriptor = DESCRIPTORS_BY_ORDINAL[ordinal];
    try {
      return descriptor.convert(input, descriptor.getDefaultJavaClass(), zoneId);
    } catch (Exception e) {
      throw new BigQueryJdbcException(
          String.format("Failed to coerce value '%s' from BigQuery %s", input, bqType), e);
    }
  }

  /**
   * High-performance hotpath convert for ResultSets. Converts the input value to the target class
   * using the descriptor for the given BigQuery type via O(1) array indexing.
   */
  @SuppressWarnings("unchecked")
  public static <T> T convert(
      Object input, StandardSQLTypeName bqType, Class<T> targetClass, ZoneId zoneId)
      throws BigQueryJdbcException {
    if (input == null) {
      return null;
    }
    if (input instanceof FieldValue) {
      FieldValue fv = (FieldValue) input;
      if (fv.isNull()) {
        return null;
      }
      input = unwrap(fv, bqType);
    }
    int ordinal = bqType.ordinal();
    if (ordinal >= DESCRIPTORS_BY_ORDINAL.length || DESCRIPTORS_BY_ORDINAL[ordinal] == null) {
      throw new BigQueryJdbcException("No type descriptor registered for BigQuery type: " + bqType);
    }
    ZoneId effectiveZone = (bqType == StandardSQLTypeName.TIMESTAMP) ? null : zoneId;
    try {
      Object result = DESCRIPTORS_BY_ORDINAL[ordinal].convert(input, targetClass, effectiveZone);
      if (!targetClass.isInstance(result)) {
        TypeDescriptor<?> targetDescriptor = getDescriptorForClass(targetClass);
        if (targetDescriptor == null) {
          throw new BigQueryJdbcException("Unsupported target class: " + targetClass.getName());
        }
        result = targetDescriptor.convert(result, targetClass, effectiveZone);
      }
      return (T) result;
    } catch (Exception e) {
      throw new BigQueryJdbcException(
          String.format(
              "Failed to coerce value '%s' from BigQuery %s to %s",
              input, bqType, targetClass.getName()),
          e);
    }
  }

  /**
   * Formats a raw civil temporal value ({@code DATE}, {@code TIME}, or {@code DATETIME}) as a
   * string for complex types ({@code ARRAY} and {@code STRUCT}) without boxing through {@code
   * java.sql} types.
   */
  static String formatCivilTemporalElement(StandardSQLTypeName type, Object rawValue)
      throws BigQueryJdbcException {
    if (type == StandardSQLTypeName.DATETIME) {
      LocalDateTime ldt =
          convert(rawValue, StandardSQLTypeName.DATETIME, LocalDateTime.class, null);
      return ldt == null
          ? null
          : BigQueryTemporalUtility.UTC_TIMESTAMP_TO_STRING_FORMATTER.format(ldt);
    }
    return convert(rawValue, type, String.class, null);
  }

  /** Returns int64-encoded TIMESTAMP values as epoch micros, as the Arrow path delivers them. */
  private static Object unwrap(FieldValue fv, StandardSQLTypeName bqType)
      throws BigQueryJdbcException {
    if (bqType == StandardSQLTypeName.TIMESTAMP
        && Boolean.TRUE.equals(fv.getUseInt64Timestamps())) {
      try {
        return Long.valueOf(fv.getStringValue());
      } catch (NumberFormatException e) {
        throw new BigQueryJdbcException("Invalid int64 TIMESTAMP value: " + fv.getValue(), e);
      }
    }
    return fv.getValue();
  }

  private static TypeDescriptor<?> getDescriptorForClass(Class<?> clazz) {
    TypeDescriptor<?> descriptor = DESCRIPTORS_BY_CLASS.get(clazz);
    if (descriptor != null) {
      return descriptor;
    }
    // Fallback logic for subclasses/interfaces (O(N) initial lookup)
    for (Map.Entry<Class<?>, TypeDescriptor<?>> entry : DESCRIPTORS_BY_CLASS.entrySet()) {
      if (entry.getKey().isAssignableFrom(clazz)) {
        TypeDescriptor<?> matchedDescriptor = entry.getValue();
        // Cache the result in the ConcurrentHashMap to turn subsequent subclass lookups into O(1)
        DESCRIPTORS_BY_CLASS.putIfAbsent(clazz, matchedDescriptor);
        return matchedDescriptor;
      }
    }
    return null;
  }

  static class ColumnTypeInfo {
    final int jdbcType;
    final String typeName;
    final Integer columnSize;
    final Integer decimalDigits;
    final Integer numPrecRadix;

    ColumnTypeInfo(
        int jdbcType,
        String typeName,
        Integer columnSize,
        Integer decimalDigits,
        Integer numPrecRadix) {
      this.jdbcType = jdbcType;
      this.typeName = typeName;
      this.columnSize = columnSize;
      this.decimalDigits = decimalDigits;
      this.numPrecRadix = numPrecRadix;
    }

    ColumnTypeInfo withColumnSize(int columnSize) {
      return new ColumnTypeInfo(jdbcType, typeName, columnSize, decimalDigits, numPrecRadix);
    }

    ColumnTypeInfo withDecimalDigits(int decimalDigits) {
      return new ColumnTypeInfo(jdbcType, typeName, columnSize, decimalDigits, numPrecRadix);
    }
  }

  private static final Map<StandardSQLTypeName, ColumnTypeInfo> STANDARD_TYPE_INFO =
      ImmutableMap.<StandardSQLTypeName, ColumnTypeInfo>builder()
          .put(StandardSQLTypeName.INT64, new ColumnTypeInfo(Types.BIGINT, "INT64", 19, 0, 10))
          .put(StandardSQLTypeName.BOOL, new ColumnTypeInfo(Types.BOOLEAN, "BOOL", 1, null, null))
          .put(
              StandardSQLTypeName.FLOAT64,
              new ColumnTypeInfo(Types.DOUBLE, "FLOAT64", 15, null, 10))
          .put(StandardSQLTypeName.NUMERIC, new ColumnTypeInfo(Types.NUMERIC, "NUMERIC", 38, 9, 10))
          .put(
              StandardSQLTypeName.BIGNUMERIC,
              new ColumnTypeInfo(Types.NUMERIC, "BIGNUMERIC", 77, 38, 10))
          .put(
              StandardSQLTypeName.STRING,
              new ColumnTypeInfo(Types.NVARCHAR, "STRING", null, null, null))
          .put(
              StandardSQLTypeName.TIMESTAMP,
              new ColumnTypeInfo(Types.TIMESTAMP, "TIMESTAMP", 26, 6, null))
          .put(
              StandardSQLTypeName.DATETIME,
              new ColumnTypeInfo(Types.TIMESTAMP, "DATETIME", 26, 6, null))
          .put(StandardSQLTypeName.DATE, new ColumnTypeInfo(Types.DATE, "DATE", 10, 0, null))
          .put(StandardSQLTypeName.TIME, new ColumnTypeInfo(Types.TIME, "TIME", 15, 6, null))
          .put(
              StandardSQLTypeName.GEOGRAPHY,
              new ColumnTypeInfo(Types.OTHER, "GEOGRAPHY", null, null, null))
          .put(StandardSQLTypeName.JSON, new ColumnTypeInfo(Types.OTHER, "JSON", null, null, null))
          .put(
              StandardSQLTypeName.INTERVAL,
              new ColumnTypeInfo(Types.OTHER, "INTERVAL", null, null, null))
          .put(
              StandardSQLTypeName.RANGE, new ColumnTypeInfo(Types.OTHER, "RANGE", null, null, null))
          .put(
              StandardSQLTypeName.BYTES,
              new ColumnTypeInfo(Types.VARBINARY, "BYTES", null, null, null))
          .put(
              StandardSQLTypeName.STRUCT,
              new ColumnTypeInfo(Types.STRUCT, "STRUCT", null, null, null))
          .put(
              StandardSQLTypeName.ARRAY, new ColumnTypeInfo(Types.ARRAY, "ARRAY", null, null, null))
          .build();

  public static ColumnTypeInfo getColumnTypeInfo(StandardSQLTypeName bqType) {
    return STANDARD_TYPE_INFO.get(bqType);
  }

  static final class ResolvedWriteColumn {
    final FieldDescriptor fieldDescriptor;
    final TypeDescriptor<?> typeDescriptor;

    private ResolvedWriteColumn(FieldDescriptor fieldDescriptor, TypeDescriptor<?> typeDescriptor) {
      this.fieldDescriptor = fieldDescriptor;
      this.typeDescriptor = typeDescriptor;
    }
  }

  private static DateTimeFormatter strictFormatter(String pattern) {
    return DateTimeFormatter.ofPattern(pattern, Locale.ROOT)
        .withResolverStyle(ResolverStyle.STRICT);
  }

  private static TypeDescriptor<?> descriptorFor(StandardSQLTypeName bqType) {
    return bqType != null && bqType.ordinal() < DESCRIPTORS_BY_ORDINAL.length
        ? DESCRIPTORS_BY_ORDINAL[bqType.ordinal()]
        : null;
  }

  static String formatInstantUtc(Instant instant, boolean enableTimestampPicos) {
    return (enableTimestampPicos ? TIMESTAMP_NANOS_UTC : TIMESTAMP_MICROS_UTC)
        .format(instant.atOffset(ZoneOffset.UTC));
  }

  static Instant extractInstant(Object value) {
    if (value instanceof Timestamp) {
      return ((Timestamp) value).toInstant();
    }
    if (value instanceof Instant) {
      return (Instant) value;
    }
    if (value instanceof OffsetDateTime) {
      return ((OffsetDateTime) value).toInstant();
    }
    if (value instanceof ZonedDateTime) {
      return ((ZonedDateTime) value).toInstant();
    }
    return null;
  }

  static boolean isSupportedWriteApiField(Field field) {
    if (field == null
        || field.getMode() == Field.Mode.REPEATED
        || field.getType() == null
        || (field.getSubFields() != null && !field.getSubFields().isEmpty())) {
      return false;
    }
    TypeDescriptor<?> descriptor = descriptorFor(field.getType().getStandardType());
    return descriptor != null && descriptor.supportsWriteApi();
  }

  static boolean isSupportedJavaValue(StandardSQLTypeName targetType, Object value) {
    if (targetType == null || value == null) {
      return false;
    }
    if (targetType == StandardSQLTypeName.TIMESTAMP) {
      return extractInstant(value) != null;
    }
    TypeDescriptor<?> descriptor = descriptorFor(targetType);
    return descriptor != null && descriptor.isSupportedJavaInstance(value);
  }

  static boolean isCompatibleWithWriteApi(Field field, BigQueryJdbcParameter parameter) {
    if (field == null || field.getType() == null || parameter == null || !parameter.isBound()) {
      return false;
    }
    TypeDescriptor<?> descriptor = descriptorFor(field.getType().getStandardType());
    if (descriptor == null || !descriptor.supportsWriteApi()) {
      return false;
    }
    Object value = parameter.getValue();
    StandardSQLTypeName paramType = parameter.getSqlType();
    if (value == null) {
      return field.getMode() != Field.Mode.REQUIRED && descriptor.isSqlTypeAssignable(paramType);
    }
    return descriptor.isValidWriteApiValue(value, paramType, field);
  }

  static String toProtoFieldName(String columnName) {
    String lower = columnName.toLowerCase(Locale.ROOT);
    return BigQuerySchemaUtil.isProtoCompatible(lower)
        ? lower
        : BigQuerySchemaUtil.generatePlaceholderFieldName(lower);
  }

  static ResolvedWriteColumn[] resolveWriteApiColumns(Descriptor descriptor, FieldList insertFields)
      throws BigQueryJdbcException {
    if (descriptor == null
        || insertFields == null
        || descriptor.getFields().size() != insertFields.size()) {
      throw new BigQueryJdbcException("Mismatched ProtoSchema descriptor for Storage Write API.");
    }
    ResolvedWriteColumn[] resolved = new ResolvedWriteColumn[insertFields.size()];
    for (int i = 0; i < insertFields.size(); i++) {
      Field field = insertFields.get(i);
      FieldDescriptor fd = descriptor.findFieldByName(toProtoFieldName(field.getName()));
      TypeDescriptor<?> td =
          field.getType() == null ? null : descriptorFor(field.getType().getStandardType());
      if (fd == null || td == null || !td.supportsWriteApi()) {
        throw new BigQueryJdbcException(
            "Missing or unsupported ProtoSchema field descriptor for column: " + field.getName());
      }
      resolved[i] = new ResolvedWriteColumn(fd, td);
    }
    return resolved;
  }

  static ByteString encodeWriteApiRow(
      Descriptor descriptor, ResolvedWriteColumn[] columns, List<BigQueryJdbcParameter> params)
      throws BigQueryJdbcException {
    DynamicMessage.Builder row = DynamicMessage.newBuilder(descriptor);
    for (int j = 0; j < params.size(); j++) {
      ResolvedWriteColumn col = columns[j];
      Object val = params.get(j).getValue();
      if (val == null) {
        if (col.fieldDescriptor.isRequired()) {
          throw new BigQueryJdbcException(
              "Null value for REQUIRED Storage Write API column: " + col.fieldDescriptor.getName());
        }
        continue;
      }
      row.setField(col.fieldDescriptor, col.typeDescriptor.toProtoValue(val, col.fieldDescriptor));
    }
    return row.build().toByteString();
  }

  private static BigDecimal toWriteApiBigDecimal(Object val) {
    if (val instanceof BigDecimal) {
      return (BigDecimal) val;
    }
    return isSupportedJavaValue(StandardSQLTypeName.INT64, val)
        ? BigDecimal.valueOf(((Number) val).longValue())
        : null;
  }

  private static boolean isValidWriteApiFloat64(
      Object val, StandardSQLTypeName paramType, Field field) {
    if (paramType == StandardSQLTypeName.FLOAT64) {
      return isSupportedJavaValue(StandardSQLTypeName.FLOAT64, val)
          && Double.isFinite(((Number) val).doubleValue());
    }
    if (paramType == StandardSQLTypeName.INT64) {
      return isSupportedJavaValue(StandardSQLTypeName.INT64, val);
    }
    return val instanceof BigDecimal
        && isValidBigDecimalBounds(
            (BigDecimal) val, paramType == StandardSQLTypeName.NUMERIC, null, null);
  }

  private static boolean isValidWriteApiDecimal(
      Object val, StandardSQLTypeName paramType, Field field, StandardSQLTypeName columnType) {
    if (paramType != StandardSQLTypeName.INT64 && !(val instanceof BigDecimal)) {
      return false;
    }
    BigDecimal bd = toWriteApiBigDecimal(val);
    boolean useNumeric =
        paramType == StandardSQLTypeName.NUMERIC
            || (paramType == StandardSQLTypeName.INT64
                && columnType == StandardSQLTypeName.NUMERIC);
    return bd != null
        && isValidBigDecimalBounds(bd, useNumeric, field.getPrecision(), field.getScale());
  }

  private static boolean isValidBigDecimalBounds(
      BigDecimal value, boolean numeric, Long columnPrecision, Long columnScale) {
    BigDecimal minValue = numeric ? NUMERIC_MIN : BIGNUMERIC_MIN;
    BigDecimal maxValue = numeric ? NUMERIC_MAX : BIGNUMERIC_MAX;
    int maxScale =
        getColumnTypeInfo(numeric ? StandardSQLTypeName.NUMERIC : StandardSQLTypeName.BIGNUMERIC)
            .decimalDigits;
    long intDigits =
        value.signum() == 0 ? 0L : Math.max(0L, (long) value.precision() - (long) value.scale());
    if (intDigits > maxValue.precision() - maxValue.scale()) {
      return false;
    }
    BigDecimal normalized = value.signum() == 0 ? BigDecimal.ZERO : value.stripTrailingZeros();
    if (normalized.scale() > maxScale
        || (columnScale != null && normalized.scale() > columnScale)) {
      return false;
    }
    if (columnPrecision != null) {
      long effectiveScale = columnScale != null ? columnScale : 0L;
      if (normalized.scale() > effectiveScale || intDigits > columnPrecision - effectiveScale) {
        return false;
      }
    }
    return normalized.compareTo(minValue) >= 0 && normalized.compareTo(maxValue) <= 0;
  }

  private static ByteString encodeDecimalByteString(Object val, boolean bigNumeric) {
    BigDecimal bd = Objects.requireNonNull(toWriteApiBigDecimal(val));
    BigDecimal norm = bd.signum() == 0 ? BigDecimal.ZERO : bd.stripTrailingZeros();
    return bigNumeric
        ? BigDecimalByteStringEncoder.encodeToBigNumericByteString(norm)
        : BigDecimalByteStringEncoder.encodeToNumericByteString(norm);
  }

  private static BigDecimal decodeDecimalByteString(ByteString bytes, boolean bigNumeric) {
    BigDecimal stripped =
        (bigNumeric
                ? BigDecimalByteStringEncoder.decodeBigNumericByteString(bytes)
                : BigDecimalByteStringEncoder.decodeNumericByteString(bytes))
            .stripTrailingZeros();
    return stripped.scale() < 0 ? stripped.setScale(0) : stripped;
  }

  private static LocalDate toWriteApiLocalDate(Object val) {
    LocalDate ld = null;
    if (val instanceof LocalDate) {
      ld = (LocalDate) val;
    } else if (val instanceof Date && val.toString().length() == 10) {
      try {
        ld = LocalDate.parse(val.toString(), DATE_DIGITS);
      } catch (DateTimeParseException ignored) {
        return null;
      }
    }
    return ld != null && ld.getYear() >= 1 && ld.getYear() <= 9999 ? ld : null;
  }

  private static LocalDateTime toWriteApiLocalDateTime(
      Object val, StandardSQLTypeName paramSqlType) {
    LocalDateTime ldt = null;
    if (paramSqlType == StandardSQLTypeName.DATETIME && val instanceof LocalDateTime) {
      ldt = ((LocalDateTime) val).truncatedTo(ChronoUnit.MICROS);
    } else if (paramSqlType == StandardSQLTypeName.STRING
        && val instanceof String
        && ((String) val).length() == 26) {
      try {
        ldt = LocalDateTime.parse((String) val, DATETIME_MICROS);
      } catch (DateTimeParseException ignored) {
        return null;
      }
    }
    return ldt != null && ldt.getYear() >= 1 && ldt.getYear() <= 9999 ? ldt : null;
  }

  private static Object encodeDatetimeProto(Object val, FieldDescriptor fd) {
    StandardSQLTypeName pt =
        val instanceof LocalDateTime ? StandardSQLTypeName.DATETIME : StandardSQLTypeName.STRING;
    return CivilTimeEncoder.encodePacked64DatetimeMicrosLocalDateTime(
        Objects.requireNonNull(toWriteApiLocalDateTime(val, pt)));
  }

  private static Object encodeTimestampProto(Object val, FieldDescriptor fd) {
    Instant inst = Objects.requireNonNull(extractInstant(val));
    if (fd.getType() == FieldDescriptor.Type.STRING) {
      // BigQuery's SQL backend truncates TIMESTAMP query parameters to microseconds even on
      // TIMESTAMP(12) columns (b/419328655; see ITJdbcTimestampPicosTest).
      return formatInstantUtc(inst, false);
    }
    return Math.addExact(
        Math.multiplyExact(inst.getEpochSecond(), 1_000_000L), inst.getNano() / 1_000L);
  }
}
