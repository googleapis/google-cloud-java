/*
 * Copyright 2020 Google LLC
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
package com.google.cloud.bigquery.storage.v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.cloud.bigquery.storage.test.JsonTest;
import com.google.cloud.bigquery.storage.test.SchemaTest;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.protobuf.DescriptorProtos;
import com.google.protobuf.Descriptors;
import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FieldDescriptor;
import com.google.protobuf.DynamicMessage;
import com.google.protobuf.Int64Value;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

class BQTableSchemaToProtoDescriptorTest {
  // This is a map between the TableFieldSchema.Type and the descriptor it is supposed to
  // produce. The produced descriptor will be used to check against the entry values here.
  private static Map<TableFieldSchema.Type, Descriptor> BQTableTypeToCorrectProtoDescriptorTest =
      new ImmutableMap.Builder<TableFieldSchema.Type, Descriptor>()
          .put(TableFieldSchema.Type.BOOL, SchemaTest.BoolType.getDescriptor())
          .put(TableFieldSchema.Type.BYTES, SchemaTest.BytesType.getDescriptor())
          .put(TableFieldSchema.Type.DATE, SchemaTest.Int32Type.getDescriptor())
          .put(TableFieldSchema.Type.DATETIME, SchemaTest.Int64Type.getDescriptor())
          .put(TableFieldSchema.Type.DOUBLE, SchemaTest.DoubleType.getDescriptor())
          .put(TableFieldSchema.Type.GEOGRAPHY, SchemaTest.StringType.getDescriptor())
          .put(TableFieldSchema.Type.INT64, SchemaTest.Int64Type.getDescriptor())
          .put(TableFieldSchema.Type.NUMERIC, SchemaTest.BytesType.getDescriptor())
          .put(TableFieldSchema.Type.STRING, SchemaTest.StringType.getDescriptor())
          .put(TableFieldSchema.Type.TIME, SchemaTest.Int64Type.getDescriptor())
          .put(TableFieldSchema.Type.TIMESTAMP, SchemaTest.Int64Type.getDescriptor())
          .build();

  // Creates mapping from descriptor to how many times it was reused.
  private void mapDescriptorToCount(Descriptor descriptor, HashMap<String, Integer> map) {
    for (FieldDescriptor field : descriptor.getFields()) {
      if (field.getType() == FieldDescriptor.Type.MESSAGE) {
        Descriptor subDescriptor = field.getMessageType();
        String messageName = subDescriptor.getName();
        if (map.containsKey(messageName)) {
          map.put(messageName, map.get(messageName) + 1);
        } else {
          map.put(messageName, 1);
        }
        mapDescriptorToCount(subDescriptor, map);
      }
    }
  }

  // Checks that two descriptors are the same by the check the fields inside the descriptors.
  // Checks that each descriptor has the same number of fields and that each field has the same
  // type and mode on the message. If a field is a nested message, then it recursively checks the
  // fields inside each nested message.
  private void assertDescriptorsAreEqual(Descriptor expected, Descriptor actual) {
    // Check same number of fields
    assertEquals(actual.getFields().size(), expected.getFields().size());
    for (FieldDescriptor convertedField : actual.getFields()) {
      // Check field name
      FieldDescriptor expectedField = expected.findFieldByName(convertedField.getName());
      assertNotNull(expectedField);
      // Check type
      FieldDescriptor.Type convertedType = convertedField.getType();
      FieldDescriptor.Type originalType = expectedField.getType();
      assertEquals(convertedType, originalType, convertedField.getName());
      // Check mode
      assertEquals(expectedField.isRepeated(), convertedField.isRepeated());
      assertEquals(expectedField.isRequired(), convertedField.isRequired());
      assertEquals(expectedField.isOptional(), convertedField.isOptional());
      // Recursively check nested messages
      if (convertedType == FieldDescriptor.Type.MESSAGE) {
        assertDescriptorsAreEqual(expectedField.getMessageType(), convertedField.getMessageType());
      }
    }
  }

  @Test
  void testSimpleTypes() throws Exception {
    for (Map.Entry<TableFieldSchema.Type, Descriptor> entry :
        BQTableTypeToCorrectProtoDescriptorTest.entrySet()) {
      final TableFieldSchema tableFieldSchema =
          TableFieldSchema.newBuilder()
              .setType(entry.getKey())
              .setMode(TableFieldSchema.Mode.NULLABLE)
              .setName("test_field_type")
              .build();
      final TableSchema tableSchema =
          TableSchema.newBuilder().addFields(0, tableFieldSchema).build();
      final Descriptor descriptor =
          BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(tableSchema);
      assertDescriptorsAreEqual(entry.getValue(), descriptor);
    }
  }

  // BQ Timestamp field with higher precision (12) is mapped to a String protobuf type (not int64)
  @Test
  void testTimestampType_higherTimestampPrecision()
      throws Descriptors.DescriptorValidationException {
    TableFieldSchema tableFieldSchema =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.TIMESTAMP)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setTimestampPrecision(Int64Value.newBuilder().setValue(12).build())
            .setName("test_field_type")
            .build();
    TableSchema tableSchema = TableSchema.newBuilder().addFields(0, tableFieldSchema).build();
    Descriptor descriptor =
        BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(tableSchema);
    assertDescriptorsAreEqual(SchemaTest.StringType.getDescriptor(), descriptor);
  }

  @Test
  void testRange() throws Exception {
    final TableSchema tableSchema =
        TableSchema.newBuilder()
            .addFields(
                TableFieldSchema.newBuilder()
                    .setName("range_date")
                    .setType(TableFieldSchema.Type.RANGE)
                    .setMode(TableFieldSchema.Mode.NULLABLE)
                    .setRangeElementType(
                        TableFieldSchema.FieldElementType.newBuilder()
                            .setType(TableFieldSchema.Type.DATE)
                            .build())
                    .build())
            .addFields(
                TableFieldSchema.newBuilder()
                    .setName("range_datetime")
                    .setType(TableFieldSchema.Type.RANGE)
                    .setMode(TableFieldSchema.Mode.NULLABLE)
                    .setRangeElementType(
                        TableFieldSchema.FieldElementType.newBuilder()
                            .setType(TableFieldSchema.Type.DATETIME)
                            .build())
                    .build())
            .addFields(
                TableFieldSchema.newBuilder()
                    .setName("range_timestamp")
                    .setType(TableFieldSchema.Type.RANGE)
                    .setMode(TableFieldSchema.Mode.NULLABLE)
                    .setRangeElementType(
                        TableFieldSchema.FieldElementType.newBuilder()
                            .setType(TableFieldSchema.Type.TIMESTAMP)
                            .build())
                    .build())
            .addFields(
                TableFieldSchema.newBuilder()
                    .setName("range_date_miXEd_caSE")
                    .setType(TableFieldSchema.Type.RANGE)
                    .setMode(TableFieldSchema.Mode.NULLABLE)
                    .setRangeElementType(
                        TableFieldSchema.FieldElementType.newBuilder()
                            .setType(TableFieldSchema.Type.DATE)
                            .build())
                    .build())
            .addFields(
                TableFieldSchema.newBuilder()
                    .setName("range_datetime_miXEd_caSE")
                    .setType(TableFieldSchema.Type.RANGE)
                    .setMode(TableFieldSchema.Mode.NULLABLE)
                    .setRangeElementType(
                        TableFieldSchema.FieldElementType.newBuilder()
                            .setType(TableFieldSchema.Type.DATETIME)
                            .build())
                    .build())
            .addFields(
                TableFieldSchema.newBuilder()
                    .setName("range_timestamp_miXEd_caSE")
                    .setType(TableFieldSchema.Type.RANGE)
                    .setMode(TableFieldSchema.Mode.NULLABLE)
                    .setRangeElementType(
                        TableFieldSchema.FieldElementType.newBuilder()
                            .setType(TableFieldSchema.Type.TIMESTAMP)
                            .build())
                    .build())
            .build();
    final Descriptor descriptor =
        BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(tableSchema);
    assertDescriptorsAreEqual(JsonTest.TestRange.getDescriptor(), descriptor);
  }

  @Test
  void testStructSimple() throws Exception {
    final TableFieldSchema stringType =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.STRING)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_field_type")
            .build();
    final TableFieldSchema tableFieldSchema =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.STRUCT)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_field_type")
            .addFields(0, stringType)
            .build();
    final TableSchema tableSchema = TableSchema.newBuilder().addFields(0, tableFieldSchema).build();
    final Descriptor descriptor =
        BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(tableSchema);
    assertDescriptorsAreEqual(SchemaTest.MessageType.getDescriptor(), descriptor);
  }

  @Test
  void testStructComplex() throws Exception {
    final TableFieldSchema test_int =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.INT64)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_int")
            .build();
    final TableFieldSchema test_string =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.STRING)
            .setMode(TableFieldSchema.Mode.REPEATED)
            .setName("test_string")
            .build();
    final TableFieldSchema test_bytes =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.BYTES)
            .setMode(TableFieldSchema.Mode.REQUIRED)
            .setName("test_bytes")
            .build();
    final TableFieldSchema test_bool =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.BOOL)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_bool")
            .build();
    final TableFieldSchema test_double =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.DOUBLE)
            .setMode(TableFieldSchema.Mode.REPEATED)
            .setName("test_double")
            .build();
    final TableFieldSchema test_date =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.DATE)
            .setMode(TableFieldSchema.Mode.REQUIRED)
            .setName("test_date")
            .build();
    final TableFieldSchema test_datetime =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.DATETIME)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_datetime")
            .build();
    final TableFieldSchema test_datetime_str =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.DATETIME)
            .setMode(TableFieldSchema.Mode.REPEATED)
            .setName("test_datetime_str")
            .build();
    final TableFieldSchema ComplexLvl2 =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.STRUCT)
            .setMode(TableFieldSchema.Mode.REQUIRED)
            .addFields(0, test_int)
            .setName("complex_lvl2")
            .build();
    final TableFieldSchema ComplexLvl1 =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.STRUCT)
            .setMode(TableFieldSchema.Mode.REQUIRED)
            .addFields(0, test_int)
            .addFields(1, ComplexLvl2)
            .setName("complex_lvl1")
            .build();
    final TableFieldSchema TEST_NUMERIC =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.NUMERIC)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_numeric")
            .build();
    final TableFieldSchema TEST_GEO =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.GEOGRAPHY)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_geo")
            .build();
    final TableFieldSchema TEST_TIMESTAMP =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.TIMESTAMP)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_timestamp")
            .build();
    final TableFieldSchema TEST_TIME =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.TIME)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_time")
            .build();
    final TableFieldSchema TEST_TIME_STR =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.TIME)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_time_str")
            .build();
    final TableFieldSchema TEST_NUMERIC_REPEATED =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.NUMERIC)
            .setMode(TableFieldSchema.Mode.REPEATED)
            .setName("test_numeric_repeated")
            .build();
    final TableFieldSchema TEST_NUMERIC_STR =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.NUMERIC)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_numeric_str")
            .build();
    final TableFieldSchema TEST_NUMERIC_SHORT =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.NUMERIC)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_numeric_short")
            .build();
    final TableFieldSchema TEST_NUMERIC_INT =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.NUMERIC)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_numeric_int")
            .build();
    final TableFieldSchema TEST_NUMERIC_LONG =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.NUMERIC)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_numeric_long")
            .build();
    final TableFieldSchema TEST_NUMERIC_FLOAT =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.NUMERIC)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_numeric_float")
            .build();
    final TableFieldSchema TEST_NUMERIC_DOUBLE =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.NUMERIC)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_numeric_double")
            .build();
    final TableFieldSchema TEST_BIGNUMERIC =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.BIGNUMERIC)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_bignumeric")
            .build();
    final TableFieldSchema TEST_BIGNUMERIC_STR =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.BIGNUMERIC)
            .setMode(TableFieldSchema.Mode.REPEATED)
            .setName("test_bignumeric_str")
            .build();
    final TableFieldSchema TEST_BIGNUMERIC_SHORT =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.BIGNUMERIC)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_bignumeric_short")
            .build();
    final TableFieldSchema TEST_BIGNUMERIC_INT =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.BIGNUMERIC)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_bignumeric_int")
            .build();
    final TableFieldSchema TEST_BIGNUMERIC_LONG =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.BIGNUMERIC)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_bignumeric_long")
            .build();
    final TableFieldSchema TEST_BIGNUMERIC_FLOAT =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.BIGNUMERIC)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_bignumeric_float")
            .build();
    final TableFieldSchema TEST_BIGNUMERIC_DOUBLE =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.BIGNUMERIC)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_bignumeric_double")
            .build();
    final TableFieldSchema TEST_INTERVAL =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.INTERVAL)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_interval")
            .build();
    final TableFieldSchema TEST_JSON =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.JSON)
            .setMode(TableFieldSchema.Mode.REPEATED)
            .setName("test_json")
            .build();
    final TableFieldSchema TEST_TIMESTAMP_HIGHER_PRECISION =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.TIMESTAMP)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_timestamp_higher_precision")
            .setTimestampPrecision(Int64Value.newBuilder().setValue(12).build())
            .build();
    final TableFieldSchema TEST_TIMESTAMP_HIGHER_PRECISION_REPEATED =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.TIMESTAMP)
            .setMode(TableFieldSchema.Mode.REPEATED)
            .setName("test_timestamp_higher_precision_repeated")
            .setTimestampPrecision(Int64Value.newBuilder().setValue(12).build())
            .build();
    final TableSchema tableSchema =
        TableSchema.newBuilder()
            .addFields(0, test_int)
            .addFields(1, test_string)
            .addFields(2, test_bytes)
            .addFields(3, test_bool)
            .addFields(4, test_double)
            .addFields(5, test_date)
            .addFields(6, test_datetime)
            .addFields(7, test_datetime_str)
            .addFields(8, ComplexLvl1)
            .addFields(9, ComplexLvl2)
            .addFields(10, TEST_NUMERIC)
            .addFields(11, TEST_GEO)
            .addFields(12, TEST_TIMESTAMP)
            .addFields(13, TEST_TIME)
            .addFields(14, TEST_TIME_STR)
            .addFields(15, TEST_NUMERIC_REPEATED)
            .addFields(16, TEST_NUMERIC_STR)
            .addFields(17, TEST_NUMERIC_SHORT)
            .addFields(18, TEST_NUMERIC_INT)
            .addFields(19, TEST_NUMERIC_LONG)
            .addFields(20, TEST_NUMERIC_FLOAT)
            .addFields(21, TEST_NUMERIC_DOUBLE)
            .addFields(22, TEST_BIGNUMERIC)
            .addFields(23, TEST_BIGNUMERIC_STR)
            .addFields(24, TEST_BIGNUMERIC_SHORT)
            .addFields(25, TEST_BIGNUMERIC_INT)
            .addFields(26, TEST_BIGNUMERIC_LONG)
            .addFields(27, TEST_BIGNUMERIC_FLOAT)
            .addFields(28, TEST_BIGNUMERIC_DOUBLE)
            .addFields(29, TEST_INTERVAL)
            .addFields(30, TEST_JSON)
            .addFields(31, TEST_TIMESTAMP_HIGHER_PRECISION)
            .addFields(32, TEST_TIMESTAMP_HIGHER_PRECISION_REPEATED)
            .build();
    final Descriptor descriptor =
        BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(tableSchema);
    assertDescriptorsAreEqual(JsonTest.ComplexRoot.getDescriptor(), descriptor);
  }

  @Test
  void testCasingComplexStruct() throws Exception {
    final TableFieldSchema required =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.INT64)
            .setMode(TableFieldSchema.Mode.REQUIRED)
            .setName("tEsT_ReQuIrEd")
            .build();
    final TableFieldSchema repeated =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.INT64)
            .setMode(TableFieldSchema.Mode.REPEATED)
            .setName("tESt_repEATed")
            .build();
    final TableFieldSchema optional =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.INT64)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_opTIONal")
            .build();
    final TableFieldSchema test_int =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.INT64)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("TEST_INT")
            .build();
    final TableFieldSchema test_string =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.STRING)
            .setMode(TableFieldSchema.Mode.REPEATED)
            .setName("TEST_STRING")
            .build();
    final TableFieldSchema test_bytes =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.BYTES)
            .setMode(TableFieldSchema.Mode.REQUIRED)
            .setName("TEST_BYTES")
            .build();
    final TableFieldSchema test_bool =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.BOOL)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("TEST_BOOL")
            .build();
    final TableFieldSchema test_double =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.DOUBLE)
            .setMode(TableFieldSchema.Mode.REPEATED)
            .setName("TEST_DOUBLE")
            .build();
    final TableFieldSchema test_date =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.DATE)
            .setMode(TableFieldSchema.Mode.REQUIRED)
            .setName("TEST_DATE")
            .build();
    final TableFieldSchema option_test =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.STRUCT)
            .setMode(TableFieldSchema.Mode.REQUIRED)
            .addFields(0, required)
            .addFields(1, repeated)
            .addFields(2, optional)
            .setName("option_test")
            .build();
    final TableSchema tableSchema =
        TableSchema.newBuilder()
            .addFields(0, test_int)
            .addFields(1, test_string)
            .addFields(2, test_bytes)
            .addFields(3, test_bool)
            .addFields(4, test_double)
            .addFields(5, test_date)
            .addFields(6, option_test)
            .build();
    final Descriptor descriptor =
        BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(tableSchema);
    assertDescriptorsAreEqual(JsonTest.CasingComplex.getDescriptor(), descriptor);
  }

  @Test
  void testOptions() throws Exception {
    final TableFieldSchema required =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.INT64)
            .setMode(TableFieldSchema.Mode.REQUIRED)
            .setName("test_required")
            .build();
    final TableFieldSchema repeated =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.INT64)
            .setMode(TableFieldSchema.Mode.REPEATED)
            .setName("test_repeated")
            .build();
    final TableFieldSchema optional =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.INT64)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_optional")
            .build();
    final TableSchema tableSchema =
        TableSchema.newBuilder()
            .addFields(0, required)
            .addFields(1, repeated)
            .addFields(2, optional)
            .build();
    final Descriptor descriptor =
        BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(tableSchema);
    assertDescriptorsAreEqual(JsonTest.OptionTest.getDescriptor(), descriptor);
  }

  @Test
  void testCollidingStructNamesPreserveWriterLayout() throws Exception {
    for (boolean reverseSiblings : new boolean[] {false, true}) {
      for (boolean reverseFields : new boolean[] {false, true}) {
        TableFieldSchema p = scalarField("p", TableFieldSchema.Type.INT64);
        TableFieldSchema q = scalarField("q", TableFieldSchema.Type.INT64);
        TableFieldSchema flat = structField("a__b", p, q);
        TableFieldSchema nested =
            structField("a", structField("b", reverseFields ? q : p, reverseFields ? p : q));
        TableSchema schema =
            TableSchema.newBuilder()
                .addFields(reverseSiblings ? nested : flat)
                .addFields(reverseSiblings ? flat : nested)
                .build();
        Descriptor descriptor =
            BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(schema);
        Descriptor b = childDescriptor(childDescriptor(descriptor, "a"), "b");
        assertEquals("root__a", childDescriptor(descriptor, "a").getName());
        if (!reverseFields) {
          assertSame(childDescriptor(descriptor, "a__b"), b);
          assertEquals("root__a__b", b.getName());
        }
        assertEquals(reverseFields ? 2 : 1, b.findFieldByName("p").getNumber());
        assertEquals(reverseFields ? 1 : 2, b.findFieldByName("q").getNumber());
        assertWriterRoundTrip(
            descriptor, "{\"a__b\":{\"p\":1,\"q\":2},\"a\":{\"b\":{\"q\":3,\"p\":4}}}");
      }
    }
  }

  @Test
  void testCollidingStructNamesWithDescriptorReuse() throws Exception {
    TableFieldSchema x = scalarField("x", TableFieldSchema.Type.INT64);
    TableSchema schema =
        TableSchema.newBuilder()
            .addFields(structField("a__b", x))
            .addFields(
                structField(
                    "a",
                    structField("b", scalarField("y", TableFieldSchema.Type.STRING)),
                    structField("c", x)))
            .build();
    int misresolvedFields = 0;
    for (int i = 0; i < 200; i++) {
      Descriptor descriptor =
          BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(schema);
      Descriptor a = childDescriptor(descriptor, "a");
      Descriptor b = childDescriptor(a, "b");
      if (b.findFieldByName("y") == null) {
        misresolvedFields++;
      }
    }
    assertEquals(0, misresolvedFields, "a.b must resolve to its own layout in all 200 derivations");
    Descriptor descriptor =
        BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(schema);
    Descriptor a = childDescriptor(descriptor, "a");
    assertSame(childDescriptor(descriptor, "a__b"), childDescriptor(a, "c"));
    HashMap<String, Integer> counts = new HashMap<>();
    mapDescriptorToCount(descriptor, counts);
    assertEquals(3, counts.size());
    assertEquals(2, counts.get(childDescriptor(a, "c").getName()).intValue());
    assertWriterRoundTrip(
        descriptor, "{\"a__b\":{\"x\":1},\"a\":{\"b\":{\"y\":\"value\"},\"c\":{\"x\":2}}}");
  }

  @Test
  void testCollidingStructNamesWithSuffixLikePaths() throws Exception {
    for (boolean suffixFirst : new boolean[] {false, true}) {
      TableFieldSchema suffix =
          structField("a__b__1", scalarField("z", TableFieldSchema.Type.STRING));
      TableSchema.Builder schema = TableSchema.newBuilder();
      if (suffixFirst) {
        schema.addFields(suffix);
      }
      schema
          .addFields(structField("a__b", scalarField("x", TableFieldSchema.Type.INT64)))
          .addFields(
              structField(
                  "a",
                  structField(
                      "b",
                      scalarField("y", TableFieldSchema.Type.INT64),
                      structField("leaf", scalarField("value", TableFieldSchema.Type.STRING)))));
      if (!suffixFirst) {
        schema.addFields(suffix);
      }
      Descriptor descriptor =
          BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(schema.build());
      assertWriterRoundTrip(
          descriptor,
          "{\"a__b\":{\"x\":1},\"a\":{\"b\":{\"y\":2,\"leaf\":{\"value\":\"nested\"}}},\"a__b__1\":{\"z\":\"value\"}}");
      assertEquals(
          "root__a__b__leaf",
          childDescriptor(childDescriptor(childDescriptor(descriptor, "a"), "b"), "leaf")
              .getName());
      assertEquals(
          ProtoSchemaConverter.convert(descriptor),
          ProtoSchemaConverter.convert(
              BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(
                  schema.build())));
    }
  }

  @Test
  void testHoistedStructNamesAvoidRootFields() throws Exception {
    TableFieldSchema p = scalarField("p", TableFieldSchema.Type.INT64);
    TableFieldSchema q = scalarField("q", TableFieldSchema.Type.INT64);
    // Different descriptions require distinct cache entries even though the wire layouts match.
    TableFieldSchema nestedP = p.toBuilder().setDescription("nested p").build();
    TableSchema schema =
        TableSchema.newBuilder()
            .addFields(structField("a__b__2", q))
            .addFields(structField("a__b", p, q))
            .addFields(structField("a", structField("b", nestedP, q)))
            .addFields(scalarField("ROOT__a__b__1", TableFieldSchema.Type.INT64))
            .addFields(scalarField("root", TableFieldSchema.Type.INT64))
            .addFields(scalarField("extra-value", TableFieldSchema.Type.INT64))
            .build();
    Descriptor descriptor =
        BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(schema);
    assertEquals("root", descriptor.getName());
    assertWriterRoundTrip(
        descriptor,
        "{\"a__b__2\":{\"q\":6},\"a__b\":{\"p\":1,\"q\":2},\"a\":{\"b\":{\"p\":4,\"q\":3}},"
            + "\"ROOT__a__b__1\":5,\"root\":7,\"extra-value\":8}");
  }

  @Test
  void testCollidingRangeNames() throws Exception {
    for (boolean reverseSiblings : new boolean[] {false, true}) {
      TableFieldSchema range =
          TableFieldSchema.newBuilder()
              .setName("b")
              .setType(TableFieldSchema.Type.RANGE)
              .setMode(TableFieldSchema.Mode.NULLABLE)
              .setRangeElementType(
                  TableFieldSchema.FieldElementType.newBuilder()
                      .setType(TableFieldSchema.Type.DATE))
              .build();
      TableFieldSchema flat = structField("a__b", scalarField("x", TableFieldSchema.Type.INT64));
      TableFieldSchema nested = structField("a", range);
      Descriptor descriptor =
          BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(
              TableSchema.newBuilder()
                  .addFields(reverseSiblings ? nested : flat)
                  .addFields(reverseSiblings ? flat : nested)
                  .addFields(range.toBuilder().setName("other_range"))
                  .build());
      Descriptor rangeDescriptor = childDescriptor(childDescriptor(descriptor, "a"), "b");
      assertSame(rangeDescriptor, childDescriptor(descriptor, "other_range"));
      assertEquals(1, rangeDescriptor.findFieldByName("start").getNumber());
      assertEquals(2, rangeDescriptor.findFieldByName("end").getNumber());
      assertWriterRoundTrip(
          descriptor, "{\"a__b\":{\"x\":1},\"a\":{\"b\":{\"start\":18262,\"end\":18263}}}");
    }
  }

  @Test
  void testCollidingPlaceholderNames() throws Exception {
    for (boolean reverseSiblings : new boolean[] {false, true}) {
      TableFieldSchema flat =
          structField("a__col_Yi1j", scalarField("x", TableFieldSchema.Type.INT64));
      TableFieldSchema nested =
          structField("a", structField("b-c", scalarField("y", TableFieldSchema.Type.INT64)));
      Descriptor descriptor =
          BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(
              TableSchema.newBuilder()
                  .addFields(reverseSiblings ? nested : flat)
                  .addFields(reverseSiblings ? flat : nested)
                  .build());
      assertEquals(
          "b-c",
          BigQuerySchemaUtil.getFieldName(childDescriptor(descriptor, "a").getFields().get(0)));
      assertWriterRoundTrip(descriptor, "{\"a__col_Yi1j\":{\"x\":1},\"a\":{\"b-c\":{\"y\":2}}}");
    }
  }

  private static TableFieldSchema scalarField(String name, TableFieldSchema.Type type) {
    return TableFieldSchema.newBuilder()
        .setName(name)
        .setType(type)
        .setMode(TableFieldSchema.Mode.NULLABLE)
        .build();
  }

  private static TableFieldSchema structField(String name, TableFieldSchema... fields) {
    return scalarField(name, TableFieldSchema.Type.STRUCT).toBuilder()
        .addAllFields(ImmutableList.copyOf(fields))
        .build();
  }

  private static Descriptor childDescriptor(Descriptor descriptor, String name) {
    return descriptor.findFieldByName(name).getMessageType();
  }

  private void assertWriterRoundTrip(Descriptor descriptor, String json) throws Exception {
    DynamicMessage row =
        JsonToProtoMessage.convertJsonToProtoMessage(descriptor, new JSONObject(json));
    Descriptor writer =
        Descriptors.FileDescriptor.buildFrom(
                DescriptorProtos.FileDescriptorProto.newBuilder()
                    .addMessageType(ProtoSchemaConverter.convert(descriptor).getProtoDescriptor())
                    .build(),
                new Descriptors.FileDescriptor[0])
            .getMessageTypes()
            .get(0);
    assertDescriptorsAreEqual(descriptor, writer);
    DynamicMessage decoded = DynamicMessage.parseFrom(writer, row.toByteString());
    // Includes field names and their values: a name-only check misses silent p/q swaps.
    assertEquals(row.toString(), decoded.toString());
  }

  @Test
  void testDescriptorReuseDuringCreation() throws Exception {
    final TableFieldSchema test_int =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.INT64)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("test_int")
            .build();
    final TableFieldSchema reuse_lvl2 =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.STRUCT)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("reuse_lvl2")
            .addFields(0, test_int)
            .build();
    final TableFieldSchema reuse_lvl1 =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.STRUCT)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("reuse_lvl1")
            .addFields(0, test_int)
            .addFields(0, reuse_lvl2)
            .build();
    final TableFieldSchema reuse_lvl1_1 =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.STRUCT)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("reuse_lvl1_1")
            .addFields(0, test_int)
            .addFields(0, reuse_lvl2)
            .build();
    final TableFieldSchema reuse_lvl1_2 =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.STRUCT)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("reuse_lvl1_2")
            .addFields(0, test_int)
            .addFields(0, reuse_lvl2)
            .build();
    final TableSchema tableSchema =
        TableSchema.newBuilder()
            .addFields(0, reuse_lvl1)
            .addFields(1, reuse_lvl1_1)
            .addFields(2, reuse_lvl1_2)
            .build();
    final Descriptor descriptor =
        BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(tableSchema);
    HashMap<String, Integer> descriptorToCount = new HashMap<String, Integer>();
    mapDescriptorToCount(descriptor, descriptorToCount);
    assertEquals(descriptorToCount.size(), 2);
    assertTrue(descriptorToCount.containsKey("root__reuse_lvl1"));
    assertEquals(descriptorToCount.get("root__reuse_lvl1").intValue(), 3);
    assertTrue(descriptorToCount.containsKey("root__reuse_lvl1__reuse_lvl2"));
    assertEquals(descriptorToCount.get("root__reuse_lvl1__reuse_lvl2").intValue(), 3);
    assertDescriptorsAreEqual(JsonTest.ReuseRoot.getDescriptor(), descriptor);
  }

  @Test
  void testNestedFlexibleFieldName() throws Exception {
    final TableFieldSchema stringField =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.STRING)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("str-列")
            .build();
    final TableFieldSchema intField =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.INT64)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("int-列")
            .build();
    final TableFieldSchema nestedField =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.STRUCT)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .setName("nested-列")
            .addFields(0, intField)
            .build();
    final TableSchema tableSchema =
        TableSchema.newBuilder().addFields(0, stringField).addFields(1, nestedField).build();
    final Descriptor descriptor =
        BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(tableSchema);
    assertDescriptorsAreEqual(SchemaTest.TestNestedFlexibleFieldName.getDescriptor(), descriptor);
  }

  @Test
  void timestampField_defaultPrecision() throws Exception {
    TableFieldSchema timestampField =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.TIMESTAMP)
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .build();
    DescriptorProtos.FieldDescriptorProto fieldDescriptorProto =
        BQTableSchemaToProtoDescriptor.convertBQTableFieldToProtoField(timestampField, 0, null);
    assertEquals(
        DescriptorProtos.FieldDescriptorProto.Type.TYPE_INT64, fieldDescriptorProto.getType());
  }

  @Test
  void timestampField_picosecondPrecision() throws Exception {
    TableFieldSchema timestampField =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.TIMESTAMP)
            .setTimestampPrecision(Int64Value.newBuilder().setValue(12).build())
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .build();
    DescriptorProtos.FieldDescriptorProto fieldDescriptorProto =
        BQTableSchemaToProtoDescriptor.convertBQTableFieldToProtoField(timestampField, 0, null);
    assertEquals(
        DescriptorProtos.FieldDescriptorProto.Type.TYPE_STRING, fieldDescriptorProto.getType());
  }

  @Test
  void timestampField_unexpectedPrecision() throws Exception {
    TableFieldSchema timestampField =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.TIMESTAMP)
            .setTimestampPrecision(Int64Value.newBuilder().setValue(13).build())
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .build();
    DescriptorProtos.FieldDescriptorProto fieldDescriptorProto =
        BQTableSchemaToProtoDescriptor.convertBQTableFieldToProtoField(timestampField, 0, null);
    assertEquals(
        DescriptorProtos.FieldDescriptorProto.Type.TYPE_INT64, fieldDescriptorProto.getType());

    TableFieldSchema timestampField1 =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.TIMESTAMP)
            .setTimestampPrecision(Int64Value.newBuilder().setValue(7).build())
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .build();
    DescriptorProtos.FieldDescriptorProto fieldDescriptorProto1 =
        BQTableSchemaToProtoDescriptor.convertBQTableFieldToProtoField(timestampField1, 0, null);
    assertEquals(
        DescriptorProtos.FieldDescriptorProto.Type.TYPE_INT64, fieldDescriptorProto1.getType());

    TableFieldSchema timestampField2 =
        TableFieldSchema.newBuilder()
            .setType(TableFieldSchema.Type.TIMESTAMP)
            .setTimestampPrecision(Int64Value.newBuilder().setValue(-1).build())
            .setMode(TableFieldSchema.Mode.NULLABLE)
            .build();
    DescriptorProtos.FieldDescriptorProto fieldDescriptorProto2 =
        BQTableSchemaToProtoDescriptor.convertBQTableFieldToProtoField(timestampField2, 0, null);
    assertEquals(
        DescriptorProtos.FieldDescriptorProto.Type.TYPE_INT64, fieldDescriptorProto2.getType());
  }
}
