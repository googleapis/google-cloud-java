// Copyright 2026 Google LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//      http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package com.google.api.generator.gapic.composer.comment;

import static com.google.common.truth.Truth.assertThat;

import com.google.api.generator.engine.ast.CommentStatement;
import com.google.api.generator.engine.ast.JavaDocComment;
import com.google.api.generator.engine.ast.TypeNode;
import com.google.api.generator.engine.ast.VaporReference;
import com.google.api.generator.gapic.composer.comment.ServiceClientCommentComposer.CallableKind;
import com.google.api.generator.gapic.model.LongrunningOperation;
import com.google.api.generator.gapic.model.Method;
import com.google.api.generator.gapic.model.Service;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ServiceClientCommentComposerTest {
  private static final TypeNode REQUEST_TYPE =
      TypeNode.withReference(
          VaporReference.builder().setName("TestRequest").setPakkage("com.example.v1").build());
  private static final TypeNode RESPONSE_TYPE =
      TypeNode.withReference(
          VaporReference.builder().setName("TestResponse").setPakkage("com.example.v1").build());
  private static final TypeNode METADATA_TYPE =
      TypeNode.withReference(
          VaporReference.builder().setName("TestMetadata").setPakkage("com.example.v1").build());

  @Test
  void createRpcMethodHeaderComment_lroAsyncOmitsThrowsAndDocumentsContract() {
    Method method = lroMethod("CreateWidget", "Creates a widget.");

    String javadoc =
        extractJavaDoc(
            ServiceClientCommentComposer.createRpcMethodHeaderComment(method, Optional.empty()));

    assertThat(javadoc).contains("<p> Creates a widget.");
    assertThat(javadoc)
        .contains(
            "<p> Starts this long-running operation asynchronously and returns an <a"
                + " href=\"https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.longrunning.OperationFuture\">OperationFuture</a>");
    assertThat(javadoc).contains("ExecutionException");
    assertThat(javadoc).contains("CancellationException");
    assertThat(javadoc)
        .contains(
            "Calling {@code get(timeout, unit)} stops only local waiting, and {@code"
                + " cancel(boolean)} stops only local polling without cancelling the server-side"
                + " operation.");
    assertThat(javadoc).doesNotContain("@throws");
    assertThat(javadoc).doesNotContain("long-running-operations");
  }

  @Test
  void createRpcMethodHeaderComment_lroAsyncWhitespaceDescriptionDoesNotEmitEmptyParagraph() {
    Method method = lroMethod("Wait", "   \n  ");

    String javadoc =
        extractJavaDoc(
            ServiceClientCommentComposer.createRpcMethodHeaderComment(method, Optional.empty()));

    assertThat(javadoc).startsWith("Starts this long-running operation asynchronously");
    assertThat(javadoc).doesNotContain("<p>    ");
    assertThat(javadoc).doesNotContain("@throws");
  }

  @Test
  void createRpcMethodHeaderComment_nonLroKeepsStandardThrows() {
    Method method = unaryMethod("GetWidget", "Gets a widget.");

    String javadoc =
        extractJavaDoc(
            ServiceClientCommentComposer.createRpcMethodHeaderComment(method, Optional.empty()));

    assertThat(javadoc).contains("<p> Gets a widget.");
    assertThat(javadoc)
        .contains("@throws com.google.api.gax.rpc.ApiException if the remote call fails");
  }

  @Test
  void createRpcCallableMethodHeaderComment_operationCallableLeadsBeforeProtoDescription() {
    Method method = lroMethod("CreateWidget", "Creates a widget.");

    String javadoc =
        extractJavaDoc(
            ServiceClientCommentComposer.createRpcCallableMethodHeaderComment(
                method, Optional.empty(), CallableKind.LRO, "WidgetSettings"));

    assertThat(javadoc)
        .startsWith(
            "Returns an immutable <a"
                + " href=\"https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable\">OperationCallable</a>");
    assertThat(javadoc)
        .contains(
            "For most use cases, prefer {@code createWidgetAsync(...)} on this client, configure <a"
                + " href=\"https://docs.cloud.google.com/java/docs/long-running-operations\">polling</a>"
                + " or <a"
                + " href=\"https://docs.cloud.google.com/java/docs/client-retries\">retries</a>"
                + " through {@link WidgetSettings}, and keep this client open until the operation"
                + " completes.");
    assertThat(javadoc).contains("\n<p> Creates a widget.");
  }

  @Test
  void createRpcCallableMethodHeaderComment_operationCallableWithoutDescription() {
    Method method = lroMethod("Wait", null);

    String javadoc =
        extractJavaDoc(
            ServiceClientCommentComposer.createRpcCallableMethodHeaderComment(
                method, Optional.empty(), CallableKind.LRO, "EchoSettings"));

    assertThat(javadoc)
        .startsWith(
            "Returns an immutable <a"
                + " href=\"https://docs.cloud.google.com/java/docs/reference/gax/latest/com.google.api.gax.rpc.OperationCallable\">OperationCallable</a>");
    assertThat(javadoc).contains("{@link EchoSettings}");
    assertThat(javadoc).doesNotContain("<p> ");
  }

  @Test
  void createClassHeaderComments_includesLroGuideOnlyWhenServiceHasLroMethods() {
    Method lro = lroMethod("CreateWidget", "Creates a widget.");
    Method unary = unaryMethod("GetWidget", "Gets a widget.");

    String withLroJavadoc =
        extractJavaDoc(createClassHeader(serviceWithMethods(Collections.singletonList(lro))));
    String withoutLroJavadoc =
        extractJavaDoc(createClassHeader(serviceWithMethods(Collections.singletonList(unary))));

    assertThat(withLroJavadoc)
        .contains(
            "<p> For long-running operation polling and timeout configuration, see the <a"
                + " href=\"https://docs.cloud.google.com/java/docs/long-running-operations\">Long-Running"
                + " Operations guide</a>.");
    assertThat(withoutLroJavadoc).doesNotContain("long-running-operations");
  }

  private static List<CommentStatement> createClassHeader(Service service) {
    Map<String, List<String>> variants = new HashMap<>();
    for (Method method : service.methods()) {
      variants.put(method.name(), new ArrayList<>(Collections.singletonList("call(request)")));
    }
    return ServiceClientCommentComposer.createClassHeaderComments(
        variants, service, "sample();", "creds();", "endpoint();", null, null, null);
  }

  private static Service serviceWithMethods(List<Method> methods) {
    return Service.builder()
        .setName("WidgetService")
        .setOverriddenName("WidgetService")
        .setDefaultHost("widget.googleapis.com:443")
        .setOauthScopes(Collections.emptyList())
        .setPakkage("com.example.v1")
        .setProtoPakkage("example.v1")
        .setOriginalJavaPackage("com.example.v1")
        .setMethods(methods)
        .build();
  }

  private static Method unaryMethod(String name, String description) {
    Method.Builder builder =
        Method.builder().setName(name).setInputType(REQUEST_TYPE).setOutputType(RESPONSE_TYPE);
    if (description != null) {
      builder.setDescription(description);
    }
    return builder.build();
  }

  private static Method lroMethod(String name, String description) {
    Method.Builder builder =
        Method.builder()
            .setName(name)
            .setInputType(REQUEST_TYPE)
            .setOutputType(RESPONSE_TYPE)
            .setLro(
                LongrunningOperation.builder()
                    .setResponseType(RESPONSE_TYPE)
                    .setMetadataType(METADATA_TYPE)
                    .build());
    if (description != null) {
      builder.setDescription(description);
    }
    return builder.build();
  }

  private static String extractJavaDoc(List<CommentStatement> statements) {
    for (CommentStatement statement : statements) {
      if (statement.comment() instanceof JavaDocComment) {
        return ((JavaDocComment) statement.comment()).comment();
      }
    }
    throw new AssertionError("No JavaDocComment found in " + statements);
  }
}
