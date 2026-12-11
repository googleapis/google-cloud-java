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
package com.google.cloud.bigquery.storage.v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FieldDescriptor;
import com.google.protobuf.DynamicMessage;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.api.parallel.Isolated;

@Isolated("Changes the JVM default locale")
@Execution(ExecutionMode.SAME_THREAD)
class LocaleIndependentFieldNamesTest {
  private static final Locale[] LOCALES = {
    Locale.ROOT, Locale.US, Locale.forLanguageTag("tr-TR"), Locale.forLanguageTag("az-AZ")
  };
  private static final String[] SHAPES = {"flat", "nested", "repeated"};

  @TestFactory
  List<DynamicTest> descriptorNames() {
    List<DynamicTest> tests = new ArrayList<>();
    for (Locale locale : LOCALES) {
      for (String shape : SHAPES) {
        tests.add(
            DynamicTest.dynamicTest(
                locale + ": " + shape,
                () ->
                    withDefaultLocale(
                        locale,
                        () -> {
                          Descriptor descriptor =
                              BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(
                                  schema(shape, "userId", "Items"));
                          FieldDescriptor field = descriptor.getFields().get(0);
                          assertEquals(1, field.getNumber());
                          assertEquals(shape.equals("repeated"), field.isRepeated());
                          assertFalse(field.isRequired());
                          assertEquals(!shape.equals("repeated"), field.isOptional());
                          if (!shape.equals("flat")) {
                            assertEquals("items", field.getName());
                            assertEquals("items", BigQuerySchemaUtil.getFieldName(field));
                            field = field.getMessageType().getFields().get(0);
                          }
                          assertEquals("userid", field.getName());
                          assertEquals("userid", BigQuerySchemaUtil.getFieldName(field));
                          assertEquals(1, field.getNumber());
                          assertEquals(FieldDescriptor.Type.INT64, field.getType());
                          assertTrue(field.isOptional());
                          assertFalse(field.getOptions().hasExtension(AnnotationsProto.columnName));
                        })));
      }
    }
    return tests;
  }

  @TestFactory
  List<DynamicTest> jsonValues() {
    List<DynamicTest> tests = new ArrayList<>();
    for (Locale locale : LOCALES) {
      for (String shape : SHAPES) {
        for (boolean ignoreUnknownFields : new boolean[] {false, true}) {
          tests.add(
              DynamicTest.dynamicTest(
                  locale + ": " + shape + ": ignoreUnknownFields=" + ignoreUnknownFields,
                  () ->
                      withDefaultLocale(
                          locale,
                          () -> {
                            // A canonical descriptor also exercises JSON lookup independently of
                            // descriptor name normalization.
                            Descriptor descriptor =
                                BQTableSchemaToProtoDescriptor
                                    .convertBQTableSchemaToProtoDescriptor(
                                        schema(shape, "userid", "items"));
                            JSONObject json = new JSONObject().put("userId", 42L);
                            if (!shape.equals("flat")) {
                              json =
                                  new JSONObject()
                                      .put(
                                          "Items",
                                          shape.equals("repeated")
                                              ? new JSONArray().put(json)
                                              : json);
                            }
                            DynamicMessage message =
                                JsonToProtoMessage.INSTANCE.convertToProtoMessage(
                                    descriptor,
                                    schema(shape, "userId", "Items"),
                                    json,
                                    ignoreUnknownFields);
                            if (!shape.equals("flat")) {
                              FieldDescriptor items = descriptor.findFieldByName("items");
                              if (shape.equals("repeated")) {
                                assertEquals(1, message.getRepeatedFieldCount(items));
                                message = (DynamicMessage) message.getRepeatedField(items, 0);
                              } else {
                                message = (DynamicMessage) message.getField(items);
                              }
                            }
                            assertEquals(
                                42L,
                                message.getField(
                                    message.getDescriptorForType().findFieldByName("userid")));
                          })));
        }
      }
    }
    return tests;
  }

  @TestFactory
  List<DynamicTest> schemaNamesAndUnicodeControls() {
    List<DynamicTest> tests = new ArrayList<>();
    for (Locale locale : LOCALES) {
      for (boolean ignoreUnknownFields : new boolean[] {false, true}) {
        tests.add(
            DynamicTest.dynamicTest(
                locale + ": schema comparison: ignoreUnknownFields=" + ignoreUnknownFields,
                () ->
                    withDefaultLocale(
                        locale,
                        () -> {
                          Descriptor descriptor =
                              BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(
                                  schema("flat", "userid", "items"));
                          DynamicMessage message =
                              JsonToProtoMessage.INSTANCE.convertToProtoMessage(
                                  descriptor,
                                  schema("flat", "userId", "Items"),
                                  new JSONObject().put("userid", 42L),
                                  ignoreUnknownFields);
                          assertEquals(42L, message.getField(descriptor.findFieldByName("userid")));
                        })));
        tests.add(
            DynamicTest.dynamicTest(
                locale + ": Unicode placeholders: ignoreUnknownFields=" + ignoreUnknownFields,
                () ->
                    withDefaultLocale(
                        locale,
                        () -> {
                          TableSchema.Builder schema = TableSchema.newBuilder();
                          for (String name : new String[] {"I-列", "İD", "ıd"}) {
                            schema.addFields(
                                TableFieldSchema.newBuilder()
                                    .setName(name)
                                    .setType(TableFieldSchema.Type.INT64)
                                    .setMode(TableFieldSchema.Mode.NULLABLE));
                          }
                          TableSchema tableSchema = schema.build();
                          Descriptor descriptor =
                              BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(
                                  tableSchema);
                          JSONObject json =
                              new JSONObject().put("I-列", 1L).put("İD", 2L).put("ıd", 3L);
                          DynamicMessage message =
                              JsonToProtoMessage.INSTANCE.convertToProtoMessage(
                                  descriptor, tableSchema, json, ignoreUnknownFields);
                          String[] names = {"i-列", "i\u0307d", "ıd"};
                          for (int i = 0; i < names.length; i++) {
                            FieldDescriptor field = descriptor.getFields().get(i);
                            assertEquals(
                                BigQuerySchemaUtil.generatePlaceholderFieldName(names[i]),
                                field.getName());
                            assertEquals(
                                names[i],
                                field.getOptions().getExtension(AnnotationsProto.columnName));
                            assertEquals(names[i], BigQuerySchemaUtil.getFieldName(field));
                            assertEquals(i + 1, field.getNumber());
                            assertEquals((long) i + 1, message.getField(field));
                          }
                        })));
        tests.add(
            DynamicTest.dynamicTest(
                locale + ": unknown keys: ignoreUnknownFields=" + ignoreUnknownFields,
                () ->
                    withDefaultLocale(
                        locale,
                        () -> {
                          TableSchema tableSchema = schema("flat", "id", "items");
                          Descriptor descriptor =
                              BQTableSchemaToProtoDescriptor.convertBQTableSchemaToProtoDescriptor(
                                  tableSchema);
                          // ROOT lowercasing must not equate dotted or dotless I with ASCII i.
                          for (String unknownKey : new String[] {"İD", "ıd", "unexpected"}) {
                            JSONObject json = new JSONObject().put("id", 42L).put(unknownKey, 99L);
                            if (ignoreUnknownFields) {
                              DynamicMessage message =
                                  JsonToProtoMessage.INSTANCE.convertToProtoMessage(
                                      descriptor, tableSchema, json, true);
                              assertEquals(42L, message.getField(descriptor.findFieldByName("id")));
                              assertEquals(1, message.getAllFields().size());
                            } else {
                              Exceptions.RowIndexToErrorException exception =
                                  assertThrows(
                                      Exceptions.RowIndexToErrorException.class,
                                      () ->
                                          JsonToProtoMessage.INSTANCE.convertToProtoMessage(
                                              descriptor, tableSchema, json, false));
                              assertTrue(
                                  exception
                                      .getMessage()
                                      .contains("fields unknown to BigQuery: root." + unknownKey));
                            }
                          }
                        })));
      }
    }
    return tests;
  }

  private static TableSchema schema(String shape, String fieldName, String structName) {
    TableFieldSchema.Builder field =
        TableFieldSchema.newBuilder()
            .setName(fieldName)
            .setType(TableFieldSchema.Type.INT64)
            .setMode(TableFieldSchema.Mode.NULLABLE);
    if (!shape.equals("flat")) {
      field =
          TableFieldSchema.newBuilder()
              .setName(structName)
              .setType(TableFieldSchema.Type.STRUCT)
              .setMode(
                  shape.equals("repeated")
                      ? TableFieldSchema.Mode.REPEATED
                      : TableFieldSchema.Mode.NULLABLE)
              .addFields(field);
    }
    return TableSchema.newBuilder().addFields(field).build();
  }

  private static void withDefaultLocale(Locale locale, Executable test) throws Throwable {
    Locale original = Locale.getDefault();
    Locale display = Locale.getDefault(Locale.Category.DISPLAY);
    Locale format = Locale.getDefault(Locale.Category.FORMAT);
    try {
      Locale.setDefault(locale);
      test.execute();
      assertEquals(locale, Locale.getDefault());
    } finally {
      Locale.setDefault(original);
      Locale.setDefault(Locale.Category.DISPLAY, display);
      Locale.setDefault(Locale.Category.FORMAT, format);
    }
  }
}
