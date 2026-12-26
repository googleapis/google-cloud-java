/*
 * Copyright 2023 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.bigquery.jdbc;

import com.google.cloud.bigquery.Field;
import com.google.cloud.bigquery.Field.Mode;
import com.google.cloud.bigquery.FieldList;
import com.google.cloud.bigquery.StandardSQLTypeName;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import java.sql.Array;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;

/** This class returns ResultSetMetadata for the JSON and the Arrow ResultSets */
public class BigQueryResultSetMetadata implements ResultSetMetaData {
  private static final BigQueryJdbcResultSetLogger LOG =
      BigQueryJdbcResultSetLogger.getLogger(BigQueryResultSetMetadata.class);
  private final FieldList schemaFieldList;
  private final BigQueryStatement statement;
  private final int columnCount;
  private final boolean enableTimestampPicos;
  private final boolean isArrayResultSet;

  private static final int DEFAULT_DISPLAY_SIZE = 50;

  private BigQueryResultSetMetadata(
      FieldList schemaFieldList,
      BigQueryStatement statement,
      boolean enableTimestampPicos,
      boolean isArrayResultSet) {
    LOG.finestTrace("<init>");
    this.schemaFieldList = schemaFieldList;
    this.columnCount = schemaFieldList.size();
    this.statement = statement;
    this.enableTimestampPicos = enableTimestampPicos;
    this.isArrayResultSet = isArrayResultSet;
  }

  static BigQueryResultSetMetadata of(FieldList schemaFieldList, BigQueryStatement statement) {
    return new BigQueryResultSetMetadata(
        schemaFieldList, statement, statement != null && statement.isEnableTimestampPicos(), false);
  }

  static BigQueryResultSetMetadata of(BigQueryBaseResultSet resultSet) {
    return new BigQueryResultSetMetadata(
        resultSet.schemaFieldList,
        resultSet.statement,
        resultSet.enableTimestampPicos,
        resultSet.isNested);
  }

  BigQueryStatement getStatement() {
    return this.statement;
  }

  /**
   * Returns the BigQuery {@link Field} schema definition for the given 1-based SQL column index.
   *
   * @param sqlColumn the first column is 1, the second is 2, ...
   * @return the {@link Field} for the specified column
   * @throws SQLException if the column index is out of bounds
   */
  public Field getField(int sqlColumn) throws SQLException {
    if (sqlColumn < 1 || sqlColumn > this.columnCount) {
      throw new BigQueryJdbcException("Column index out of bounds: " + sqlColumn);
    }
    return this.schemaFieldList.get(sqlColumn - 1);
  }

  private boolean isPicosecondTimestampColumn(int sqlColumn) throws SQLException {
    if (!this.enableTimestampPicos) {
      return false;
    }
    Field field = getField(sqlColumn);
    return field.getMode() != Mode.REPEATED && BigQueryTemporalUtility.isPicosecondTimestamp(field);
  }

  @Override
  public int getColumnCount() {
    return this.columnCount;
  }

  @Override
  public boolean isAutoIncrement(int column) {
    // BQ doesn't support auto increment
    return false;
  }

  @Override
  public boolean isCaseSensitive(int column) throws SQLException {
    int colType = getColumnType(column);
    return colType == Types.NVARCHAR;
  }

  @Override
  public boolean isSearchable(int column) {
    return true;
  }

  @Override
  public boolean isCurrency(int column) {
    return false;
  }

  @Override
  public int isNullable(int column) throws SQLException {
    Mode colMode = getField(column).getMode();
    if (colMode == null) {
      return ResultSetMetaData.columnNullableUnknown;
    }
    return colMode == Mode.NULLABLE
        ? ResultSetMetaData.columnNullable
        : ResultSetMetaData.columnNoNulls;
  }

  @Override
  public boolean isSigned(int column) throws SQLException {
    int colType = getColumnType(column);
    return colType == Types.FLOAT
        || colType == Types.DOUBLE
        || colType == Types.BIGINT
        || colType == Types.NUMERIC;
  }

  @Override
  public int getColumnDisplaySize(int column) throws SQLException {
    if (isPicosecondTimestampColumn(column)) {
      return 32;
    }
    int colType = getColumnType(column);
    switch (colType) {
      case Types.BOOLEAN:
        return 5;
      case Types.DATE:
      case Types.BIGINT:
        return 10;
      case Types.DOUBLE:
      case Types.DECIMAL:
      case Types.NUMERIC:
        return 14;
      case Types.TIMESTAMP:
        return 26;
      default:
        return DEFAULT_DISPLAY_SIZE;
    }
  }

  @Override
  public String getColumnLabel(int column) throws SQLException {
    return getField(column).getName();
  }

  @Override
  public String getColumnName(int column) throws SQLException {
    return getField(column).getName();
  }

  @Override
  public int getPrecision(int column) throws SQLException {
    Long precision = getField(column).getPrecision();
    if (precision != null) {
      return precision.intValue();
    }
    if (isPicosecondTimestampColumn(column)) {
      return 32;
    }
    StandardSQLTypeName type = getStandardSQLTypeName(column);
    BigQueryTypeRegistry.ColumnTypeInfo typeInfo = BigQueryTypeRegistry.getColumnTypeInfo(type);
    if (typeInfo != null && typeInfo.columnSize != null) {
      return typeInfo.columnSize;
    }
    return 0;
  }

  @Override
  public int getScale(int column) throws SQLException {
    Long scale = getField(column).getScale();
    if (scale != null) {
      return scale.intValue();
    }
    if (isPicosecondTimestampColumn(column)) {
      return 12;
    }
    StandardSQLTypeName type = getStandardSQLTypeName(column);
    BigQueryTypeRegistry.ColumnTypeInfo typeInfo = BigQueryTypeRegistry.getColumnTypeInfo(type);
    if (typeInfo != null && typeInfo.decimalDigits != null) {
      return typeInfo.decimalDigits;
    }
    return 0;
  }

  @Override
  public String getTableName(int column) {
    // returning "" as per the specs as there might be multiple tables involved, or we
    // might be reading from the temp table
    return "";
  }

  @Override
  public String getCatalogName(int column) {
    return ""; // not applicable
  }

  @Override
  public String getSchemaName(int column) {
    return ""; // not applicable
  }

  private StandardSQLTypeName getStandardSQLTypeName(int column) throws SQLException {
    Field field = getField(column);
    if (field.getMode() == Mode.REPEATED) {
      return StandardSQLTypeName.ARRAY;
    }
    return getField(column).getType().getStandardType();
  }

  @Override
  public int getColumnType(int column) throws SQLException {
    if (isPicosecondTimestampColumn(column)) {
      return Types.VARCHAR;
    }
    return BigQueryTypeRegistry.toJdbcType(getStandardSQLTypeName(column));
  }

  @Override
  public String getColumnTypeName(int column) throws SQLException {
    if (isPicosecondTimestampColumn(column)) {
      return BigQueryTemporalUtility.TIMESTAMP_PICOSECONDS_TYPE_NAME;
    }
    return getStandardSQLTypeName(column).name();
  }

  @Override
  public boolean isReadOnly(int column) {
    return false;
  }

  @Override
  public boolean isWritable(int column) {
    return !isReadOnly(column);
  }

  @Override
  public boolean isDefinitelyWritable(int column) {
    return false;
  }

  @Override
  public String getColumnClassName(int column) throws SQLException {
    if (isArrayResultSet && column == 1) {
      // Both array readers return an Integer from getObject for the index.
      return Integer.class.getName();
    }
    if (isPicosecondTimestampColumn(column)) {
      return String.class.getName();
    }
    Field field = getField(column);
    if (field.getMode() == Mode.REPEATED) {
      return Array.class.getName();
    }
    return BigQueryTypeRegistry.toJavaClass(getStandardSQLTypeName(column)).getName();
  }

  // Wrapper methods:
  @Override
  public <T> T unwrap(Class<T> iface) throws SQLException {
    if (iface.isInstance(this)) {
      return iface.cast(this);
    }
    throw new BigQueryJdbcException("Cannot unwrap to " + iface.getName());
  }

  @Override
  public boolean isWrapperFor(Class<?> iface) throws SQLException {
    return iface != null && iface.isInstance(this);
  }
}
