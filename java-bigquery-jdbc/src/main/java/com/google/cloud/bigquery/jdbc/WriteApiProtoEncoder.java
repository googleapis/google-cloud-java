/*
 * Copyright 2026 Google LLC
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

import com.google.cloud.bigquery.Field;
import com.google.cloud.bigquery.FieldList;
import com.google.cloud.bigquery.StandardSQLTypeName;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import com.google.cloud.bigquery.storage.v1.BQTableSchemaToProtoDescriptor;
import com.google.cloud.bigquery.storage.v1.BigDecimalByteStringEncoder;
import com.google.cloud.bigquery.storage.v1.BigQuerySchemaUtil;
import com.google.cloud.bigquery.storage.v1.CivilTimeEncoder;
import com.google.cloud.bigquery.storage.v1.ProtoSchema;
import com.google.cloud.bigquery.storage.v1.ProtoSchemaConverter;
import com.google.cloud.bigquery.storage.v1.TableFieldSchema;
import com.google.cloud.bigquery.storage.v1.TableSchema;
import com.google.gson.JsonObject;
import com.google.protobuf.ByteString;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.DescriptorValidationException;
import com.google.protobuf.Descriptors.FieldDescriptor;
import com.google.protobuf.DynamicMessage;
import com.google.protobuf.UninitializedMessageException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Encodes Storage Write API batch rows into protobuf messages matching a WriteStream schema. */
final class WriteApiProtoEncoder {
  static final int MAX_DECIMAL_UNSCALED_BITS = 430;
  private static final DateTimeFormatter STRICT_DATE =
      BigQueryParameterHandler.DATE_DIGITS.withResolverStyle(ResolverStyle.STRICT);
  private static final DateTimeFormatter STRICT_DATETIME =
      BigQueryParameterHandler.DATETIME_MICROS.withResolverStyle(ResolverStyle.STRICT);
  private static final Instant MIN_TIMESTAMP = Instant.parse("0001-01-01T00:00:00Z");
  private static final Instant MAX_TIMESTAMP = Instant.parse("9999-12-31T23:59:59.999999999Z");

  private WriteApiProtoEncoder() {}

  static final class ResolvedColumn {
    final FieldDescriptor fieldDescriptor;
    final StandardSQLTypeName bqType;
    final long precision;
    final long scale;

    ResolvedColumn(
        FieldDescriptor fieldDescriptor, StandardSQLTypeName bqType, long precision, long scale) {
      this.fieldDescriptor = fieldDescriptor;
      this.bqType = bqType;
      this.precision = precision;
      this.scale = scale;
    }
  }

  static final class PreparedSchema {
    final Descriptor descriptor;
    final ProtoSchema protoSchema;
    final ResolvedColumn[] columns;

    PreparedSchema(Descriptor descriptor, ResolvedColumn[] columns) {
      this.descriptor = descriptor;
      this.protoSchema = ProtoSchemaConverter.convert(descriptor);
      this.columns = columns;
    }
  }

  static boolean isBatchCompatible(
      FieldList insertFields, List<ArrayList<BigQueryJdbcParameter>> batch) {
    if (insertFields == null || insertFields.isEmpty()) {
      return false;
    }
    for (ArrayList<BigQueryJdbcParameter> row : batch) {
      if (row.size() != insertFields.size()) {
        return false;
      }
      for (int i = 0; i < row.size(); i++) {
        BigQueryJdbcParameter param = row.get(i);
        Field field = insertFields.get(i);
        if (param == null
            || !param.isBound()
            || field.getMode() == Field.Mode.REPEATED
            || field.getType() == null) {
          return false;
        }
        StandardSQLTypeName colType = field.getType().getStandardType();
        StandardSQLTypeName paramType = param.getSqlType();
        Object value = param.getValue();
        if (colType == null || paramType == null) {
          return false;
        }
        if (value == null) {
          if (field.getMode() == Field.Mode.REQUIRED || !isNullAssignable(colType, paramType)) {
            return false;
          }
        } else if (convertValue(colType, null, 0L, 0L, paramType, value, false) == null) {
          return false;
        }
      }
    }
    return true;
  }

  static PreparedSchema prepareSchema(TableSchema streamSchema, FieldList insertFields) {
    if (streamSchema == null
        || insertFields == null
        || streamSchema.getFieldsCount() != insertFields.size()) {
      return null;
    }
    Locale defaultLocale = Locale.getDefault();
    int count = streamSchema.getFieldsCount();
    Map<String, TableFieldSchema> lowerToField = new HashMap<>(count);
    Set<String> seenProtoNames = new HashSet<>(count);
    TableSchema.Builder normalized = TableSchema.newBuilder();
    for (TableFieldSchema sf : streamSchema.getFieldsList()) {
      String orig = sf.getName();
      String lower = orig.toLowerCase(Locale.ROOT);
      if (orig.isEmpty()
          || lower.length() != orig.length()
          || !lower.equals(lower.toLowerCase(defaultLocale))
          || (!BigQuerySchemaUtil.isProtoCompatible(orig) && !orig.equals(lower))
          || lowerToField.put(lower, sf) != null) {
        return null;
      }
      String protoName =
          BigQuerySchemaUtil.isProtoCompatible(lower)
              ? lower
              : BigQuerySchemaUtil.generatePlaceholderFieldName(lower);
      if (!seenProtoNames.add(protoName.toLowerCase(Locale.ROOT))) {
        return null;
      }
      if ((sf.getType() == TableFieldSchema.Type.NUMERIC
              && !isValidDecimalSpec(StandardSQLTypeName.NUMERIC, sf.getPrecision(), sf.getScale()))
          || (sf.getType() == TableFieldSchema.Type.BIGNUMERIC
              && !isValidDecimalSpec(
                  StandardSQLTypeName.BIGNUMERIC, sf.getPrecision(), sf.getScale()))) {
        return null;
      }
      // Pre-lowercase with Locale.ROOT because BQTableSchemaToProtoDescriptor uses default locale.
      normalized.addFields(sf.toBuilder().setName(lower).build());
    }

    Descriptor descriptor;
    try {
      descriptor =
          BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(normalized.build());
    } catch (DescriptorValidationException | IllegalArgumentException ex) {
      return null;
    }
    if (descriptor.getFields().size() != count) {
      return null;
    }
    Map<String, FieldDescriptor> byFieldName = new HashMap<>(count);
    for (FieldDescriptor fd : descriptor.getFields()) {
      if (byFieldName.put(BigQuerySchemaUtil.getFieldName(fd), fd) != null) {
        return null;
      }
    }

    ResolvedColumn[] columns = new ResolvedColumn[count];
    Set<FieldDescriptor> used = new HashSet<>(count);
    for (int i = 0; i < count; i++) {
      Field insertField = insertFields.get(i);
      String lower = insertField.getName().toLowerCase(Locale.ROOT);
      TableFieldSchema sf = lowerToField.get(lower);
      FieldDescriptor fd = byFieldName.get(lower);
      StandardSQLTypeName bqType =
          insertField.getType() == null ? null : insertField.getType().getStandardType();
      if (sf == null || fd == null || bqType == null || !used.add(fd)) {
        return null;
      }
      columns[i] = new ResolvedColumn(fd, bqType, sf.getPrecision(), sf.getScale());
    }
    return new PreparedSchema(descriptor, columns);
  }

  static boolean areStreamDecimalsCompatible(
      PreparedSchema schema, List<ArrayList<BigQueryJdbcParameter>> batch) {
    for (int i = 0; i < schema.columns.length; i++) {
      ResolvedColumn col = schema.columns[i];
      if ((col.bqType != StandardSQLTypeName.NUMERIC
              && col.bqType != StandardSQLTypeName.BIGNUMERIC)
          || (col.precision == 0L && col.scale == 0L)) {
        continue;
      }
      for (ArrayList<BigQueryJdbcParameter> row : batch) {
        BigQueryJdbcParameter param = row.get(i);
        Object value = param.getValue();
        if (value == null) {
          continue;
        }
        if (convertValue(
                col.bqType, null, col.precision, col.scale, param.getSqlType(), value, false)
            == null) {
          return false;
        }
      }
    }
    return true;
  }

  static ByteString encodeRow(PreparedSchema schema, List<BigQueryJdbcParameter> params)
      throws BigQueryJdbcException {
    DynamicMessage.Builder row = DynamicMessage.newBuilder(schema.descriptor);
    for (int i = 0; i < schema.columns.length; i++) {
      BigQueryJdbcParameter param = params.get(i);
      Object value = param.getValue();
      if (value == null) {
        continue;
      }
      ResolvedColumn col = schema.columns[i];
      Object encoded =
          convertValue(
              col.bqType,
              col.fieldDescriptor.getType(),
              col.precision,
              col.scale,
              param.getSqlType(),
              value,
              true);
      if (encoded == null) {
        throw new BigQueryJdbcException(
            String.format(
                "Unsupported Write API parameter value for column %d (%s).", i + 1, col.bqType));
      }
      row.setField(col.fieldDescriptor, encoded);
    }
    try {
      return row.build().toByteString();
    } catch (UninitializedMessageException ex) {
      throw new BigQueryJdbcException("Missing required Write API column value.", ex);
    }
  }

  private static boolean isNullAssignable(
      StandardSQLTypeName colType, StandardSQLTypeName paramType) {
    switch (colType) {
      case BOOL:
      case STRING:
      case BYTES:
      case INT64:
      case DATE:
      case TIME:
      case TIMESTAMP:
        return paramType == colType;
      case FLOAT64:
        return paramType == StandardSQLTypeName.FLOAT64
            || paramType == StandardSQLTypeName.INT64
            || paramType == StandardSQLTypeName.NUMERIC;
      case NUMERIC:
        return paramType == StandardSQLTypeName.NUMERIC || paramType == StandardSQLTypeName.INT64;
      case BIGNUMERIC:
        return paramType == StandardSQLTypeName.BIGNUMERIC
            || paramType == StandardSQLTypeName.NUMERIC
            || paramType == StandardSQLTypeName.INT64;
      case DATETIME:
      case JSON:
      case GEOGRAPHY:
      case INTERVAL:
        return paramType == colType || paramType == StandardSQLTypeName.STRING;
      default:
        return false;
    }
  }

  // Shared by compatibility checks (encode=false, avoiding wire allocations) and encodeRow.
  private static Object convertValue(
      StandardSQLTypeName colType,
      FieldDescriptor.Type protoType,
      long precision,
      long scale,
      StandardSQLTypeName paramType,
      Object value,
      boolean encode) {
    switch (colType) {
      case BOOL:
        return paramType == StandardSQLTypeName.BOOL && value instanceof Boolean ? value : null;
      case STRING:
      case GEOGRAPHY:
      case INTERVAL:
        return paramType == StandardSQLTypeName.STRING && value instanceof String ? value : null;
      case JSON:
        if (paramType == StandardSQLTypeName.JSON
            && (value instanceof JsonObject || value instanceof String)) {
          return encode ? value.toString() : Boolean.TRUE;
        }
        return paramType == StandardSQLTypeName.STRING && value instanceof String ? value : null;
      case BYTES:
        if (paramType != StandardSQLTypeName.BYTES || !(value instanceof byte[])) {
          return null;
        }
        return encode ? ByteString.copyFrom((byte[]) value) : Boolean.TRUE;
      case INT64:
        return paramType == StandardSQLTypeName.INT64
                && BigQueryPreparedStatement.isWholeInt64(value)
            ? (encode ? ((Number) value).longValue() : Boolean.TRUE)
            : null;
      case FLOAT64:
        boolean ok =
            (paramType == StandardSQLTypeName.FLOAT64
                    && (value instanceof Double || value instanceof Float)
                    && Double.isFinite(((Number) value).doubleValue()))
                || (paramType == StandardSQLTypeName.INT64
                    && BigQueryPreparedStatement.isWholeInt64(value))
                || (paramType == StandardSQLTypeName.NUMERIC
                    && value instanceof BigDecimal
                    && normalizeIfValidDecimal(
                            (BigDecimal) value,
                            StandardSQLTypeName.NUMERIC,
                            StandardSQLTypeName.NUMERIC,
                            0L,
                            0L)
                        != null);
        return ok ? (encode ? ((Number) value).doubleValue() : Boolean.TRUE) : null;
      case NUMERIC:
      case BIGNUMERIC:
        BigDecimal bd = toDecimalSource(paramType, value);
        BigDecimal normalized =
            bd == null ? null : normalizeIfValidDecimal(bd, paramType, colType, precision, scale);
        if (normalized == null || !encode) {
          return normalized;
        }
        return colType == StandardSQLTypeName.NUMERIC
            ? BigDecimalByteStringEncoder.encodeToNumericByteString(normalized)
            : BigDecimalByteStringEncoder.encodeToBigNumericByteString(normalized);
      case DATE:
        LocalDate date = paramType == StandardSQLTypeName.DATE ? parseDate(value) : null;
        return date == null ? null : (encode ? (int) date.toEpochDay() : date);
      case TIME:
        LocalTime time = paramType == StandardSQLTypeName.TIME ? parseTime(value) : null;
        return time == null
            ? null
            : (encode ? CivilTimeEncoder.encodePacked64TimeMicrosLocalTime(time) : time);
      case DATETIME:
        LocalDateTime dt = paramType == StandardSQLTypeName.STRING ? parseDateTime(value) : null;
        return dt == null
            ? null
            : (encode ? CivilTimeEncoder.encodePacked64DatetimeMicrosLocalDateTime(dt) : dt);
      case TIMESTAMP:
        Instant inst =
            paramType == StandardSQLTypeName.TIMESTAMP && value instanceof Timestamp
                ? ((Timestamp) value).toInstant()
                : null;
        if (inst == null || inst.isBefore(MIN_TIMESTAMP) || inst.isAfter(MAX_TIMESTAMP)) {
          return null;
        }
        if (!encode) {
          return inst;
        }
        if (protoType == FieldDescriptor.Type.STRING) {
          return BigQueryParameterHandler.formatInstantUtc(inst, false);
        }
        if (protoType == FieldDescriptor.Type.INT64) {
          return Math.addExact(
              Math.multiplyExact(inst.getEpochSecond(), 1_000_000L), inst.getNano() / 1_000L);
        }
        return null;
      default:
        return null;
    }
  }

  private static boolean isValidDecimalSpec(
      StandardSQLTypeName colType, long precision, long scale) {
    if (precision < 0L) {
      return false;
    }
    if (precision == 0L) {
      return scale == 0L;
    }
    long dstTypeScale = colType == StandardSQLTypeName.NUMERIC ? 9L : 38L;
    long dstTypeInt = colType == StandardSQLTypeName.NUMERIC ? 29L : 38L;
    long dstInt = precision - scale;
    return scale >= 0L && scale <= dstTypeScale && dstInt >= 1L && dstInt <= dstTypeInt;
  }

  private static BigDecimal toDecimalSource(StandardSQLTypeName paramType, Object value) {
    if (paramType == StandardSQLTypeName.NUMERIC && value instanceof BigDecimal) {
      return (BigDecimal) value;
    }
    if (paramType == StandardSQLTypeName.INT64 && BigQueryPreparedStatement.isWholeInt64(value)) {
      return BigDecimal.valueOf(((Number) value).longValue());
    }
    return null;
  }

  static BigDecimal normalizeIfValidDecimal(
      BigDecimal bd,
      StandardSQLTypeName srcType,
      StandardSQLTypeName colType,
      long precision,
      long scale) {
    if (!isValidDecimalSpec(colType, precision, scale)) {
      return null;
    }
    if (bd.signum() == 0) {
      return BigDecimal.ZERO;
    }
    if (bd.unscaledValue().bitLength() > MAX_DECIMAL_UNSCALED_BITS) {
      return null;
    }
    long srcScale = srcType == StandardSQLTypeName.NUMERIC ? 9L : 38L;
    long srcInt = srcType == StandardSQLTypeName.NUMERIC ? 29L : 39L;
    long dstScale = precision > 0L ? scale : (colType == StandardSQLTypeName.NUMERIC ? 9L : 38L);
    long dstInt =
        precision > 0L ? precision - scale : (colType == StandardSQLTypeName.NUMERIC ? 29L : 39L);
    long maxScale = Math.min(srcScale, dstScale);
    long maxIntDigits = Math.min(srcInt, dstInt);
    long intDigits = (long) bd.precision() - (long) bd.scale();
    if (intDigits > maxIntDigits || intDigits <= -maxScale) {
      return null;
    }
    BigDecimal normalized = bd.stripTrailingZeros();
    return normalized.scale() <= maxScale ? normalized : null;
  }

  private static LocalDate parseDate(Object value) {
    LocalDate date;
    if (value instanceof LocalDate) {
      date = (LocalDate) value;
    } else if (value instanceof Date) {
      String text = value.toString();
      if (text.length() != 10) {
        return null;
      }
      try {
        date = LocalDate.parse(text, STRICT_DATE);
      } catch (DateTimeParseException ex) {
        return null;
      }
    } else {
      return null;
    }
    return date.getYear() >= 1 && date.getYear() <= 9999 ? date : null;
  }

  private static LocalTime parseTime(Object value) {
    if (value instanceof LocalTime) {
      return ((LocalTime) value).truncatedTo(ChronoUnit.MICROS);
    }
    if (value instanceof Time) {
      try {
        return LocalTime.parse(value.toString());
      } catch (DateTimeParseException ex) {
        return null;
      }
    }
    return null;
  }

  private static LocalDateTime parseDateTime(Object value) {
    if (!(value instanceof String) || ((String) value).length() != 26) {
      return null;
    }
    try {
      LocalDateTime dt = LocalDateTime.parse((String) value, STRICT_DATETIME);
      return dt.getYear() >= 1 && dt.getYear() <= 9999 ? dt : null;
    } catch (DateTimeParseException ex) {
      return null;
    }
  }
}
