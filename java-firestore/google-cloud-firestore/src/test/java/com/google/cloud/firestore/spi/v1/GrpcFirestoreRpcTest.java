/*
 * Copyright 2024 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.firestore.spi.v1;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

import com.google.api.gax.core.BackgroundResource;
import com.google.api.gax.core.ExecutorAsBackgroundResource;
import com.google.api.gax.grpc.GrpcCallContext;
import com.google.api.gax.grpc.GrpcTransportChannel;
import com.google.api.gax.grpc.InstantiatingGrpcChannelProvider;
import com.google.api.gax.retrying.ExponentialRetryAlgorithm;
import com.google.api.gax.retrying.RetryAlgorithm;
import com.google.api.gax.retrying.RetrySettings;
import com.google.api.gax.retrying.ScheduledRetryingExecutor;
import com.google.api.gax.rpc.ApiCallContext;
import com.google.api.gax.rpc.ClientContext;
import com.google.api.gax.rpc.PagedCallSettings;
import com.google.api.gax.rpc.ResponseObserver;
import com.google.api.gax.rpc.ServerStreamingCallSettings;
import com.google.api.gax.rpc.StatusCode.Code;
import com.google.api.gax.rpc.StreamController;
import com.google.api.gax.rpc.TransportChannel;
import com.google.api.gax.rpc.UnaryCallSettings;
import com.google.api.gax.rpc.UnauthenticatedException;
import com.google.auth.Credentials;
import com.google.cloud.firestore.FirestoreOpenTelemetryOptions;
import com.google.cloud.firestore.FirestoreOptions;
import com.google.cloud.firestore.v1.FirestoreClient.ListDocumentsPagedResponse;
import com.google.cloud.firestore.v1.FirestoreClient.PartitionQueryPagedResponse;
import com.google.cloud.firestore.v1.FirestoreSettings;
import com.google.cloud.firestore.v1.stub.FirestoreStub;
import com.google.cloud.firestore.v1.stub.FirestoreStubSettings;
import com.google.cloud.grpc.GrpcTransportOptions;
import com.google.cloud.grpc.GrpcTransportOptions.ExecutorFactory;
import com.google.firestore.v1.BatchGetDocumentsRequest;
import com.google.firestore.v1.BatchGetDocumentsResponse;
import com.google.firestore.v1.BatchWriteRequest;
import com.google.firestore.v1.BatchWriteResponse;
import com.google.firestore.v1.BeginTransactionRequest;
import com.google.firestore.v1.BeginTransactionResponse;
import com.google.firestore.v1.CommitRequest;
import com.google.firestore.v1.CommitResponse;
import com.google.firestore.v1.ExecutePipelineRequest;
import com.google.firestore.v1.ExecutePipelineResponse;
import com.google.firestore.v1.FirestoreGrpc;
import com.google.firestore.v1.ListDocumentsRequest;
import com.google.firestore.v1.ListDocumentsResponse;
import com.google.firestore.v1.PartitionQueryRequest;
import com.google.firestore.v1.PartitionQueryResponse;
import com.google.firestore.v1.RollbackRequest;
import com.google.firestore.v1.RunAggregationQueryRequest;
import com.google.firestore.v1.RunAggregationQueryResponse;
import com.google.firestore.v1.RunQueryRequest;
import com.google.firestore.v1.RunQueryResponse;
import com.google.protobuf.Empty;
import io.grpc.Server;
import io.grpc.Status;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import io.grpc.stub.StreamObserver;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nullable;
import org.junit.Assume;
import org.junit.BeforeClass;
import org.junit.Test;

public class GrpcFirestoreRpcTest {

  private static final String PROJECT_ID = "test-project";
  private static final String CUSTOM_UNIVERSE_DOMAIN = "s3nsapis.fr";
  private static final String UNIVERSE_DOMAIN_ENV_VAR = "GOOGLE_CLOUD_UNIVERSE_DOMAIN";

  private static FirestoreStubSettings defaultStubSettings;

  private final FirestoreOptions firestoreOptionsWithoutOverride =
      FirestoreOptions.newBuilder().setProjectId("test-project").build();

  @BeforeClass
  public static void beforeClass() throws IOException {
    defaultStubSettings = FirestoreStubSettings.newBuilder().build();
  }

  static <T> T getViaReflection(Object o, String fieldName)
      throws NoSuchFieldException, IllegalAccessException {
    return getViaReflection(o.getClass(), fieldName, o);
  }

  static <T> T getViaReflection(Class clazz, String fieldName, Object o)
      throws NoSuchFieldException, IllegalAccessException {
    Field field = clazz.getDeclaredField(fieldName);
    field.setAccessible(true);
    return (T) field.get(o);
  }

  @Test
  public void retrySettingsOverride() throws Exception {
    RetrySettings retrySettings = RetrySettings.newBuilder().setMaxAttempts(2).build();
    FirestoreOptions firestoreOptions =
        FirestoreOptions.newBuilder()
            .setProjectId("test-project")
            .setRetrySettings(retrySettings)
            .build();
    GrpcFirestoreRpc grpcFirestoreRpc = new GrpcFirestoreRpc(firestoreOptions);

    CallableRetryData commit = getRetryData(grpcFirestoreRpc.commitCallable());
    assertThat(commit.retrySettings).isEqualTo(retrySettings);
    assertThat(commit.retryableCodes)
        .containsExactlyElementsIn(defaultStubSettings.commitSettings().getRetryableCodes());

    CallableRetryData batchWrite = getRetryData(grpcFirestoreRpc.batchWriteCallable());
    assertThat(batchWrite.retrySettings).isEqualTo(retrySettings);
    assertThat(batchWrite.retryableCodes)
        .containsExactlyElementsIn(defaultStubSettings.batchWriteSettings().getRetryableCodes());

    CallableRetryData batchGetDocuments =
        getRetryData(grpcFirestoreRpc.batchGetDocumentsCallable());
    assertThat(batchGetDocuments.retrySettings).isEqualTo(retrySettings);
    assertThat(batchGetDocuments.retryableCodes)
        .containsExactlyElementsIn(
            defaultStubSettings.batchGetDocumentsSettings().getRetryableCodes());

    CallableRetryData runQuery = getRetryData(grpcFirestoreRpc.runQueryCallable());
    assertThat(runQuery.retrySettings).isEqualTo(retrySettings);
    assertThat(runQuery.retryableCodes)
        .containsExactlyElementsIn(defaultStubSettings.runQuerySettings().getRetryableCodes());

    CallableRetryData runAggregationQuery =
        getRetryData(grpcFirestoreRpc.runAggregationQueryCallable());
    assertThat(runAggregationQuery.retrySettings).isEqualTo(retrySettings);
    assertThat(runAggregationQuery.retryableCodes)
        .containsExactlyElementsIn(
            defaultStubSettings.runAggregationQuerySettings().getRetryableCodes());

    CallableRetryData beginTransaction = getRetryData(grpcFirestoreRpc.beginTransactionCallable());
    assertThat(beginTransaction.retrySettings).isEqualTo(retrySettings);
    assertThat(beginTransaction.retryableCodes)
        .containsExactlyElementsIn(
            defaultStubSettings.beginTransactionSettings().getRetryableCodes());

    CallableRetryData rollback = getRetryData(grpcFirestoreRpc.rollbackCallable());
    assertThat(rollback.retrySettings).isEqualTo(retrySettings);
    assertThat(rollback.retryableCodes)
        .containsExactlyElementsIn(defaultStubSettings.rollbackSettings().getRetryableCodes());

    CallableRetryData listCollectionIdsPaged =
        getRetryData(grpcFirestoreRpc.listCollectionIdsPagedCallable());
    assertThat(listCollectionIdsPaged.retrySettings).isEqualTo(retrySettings);
    assertThat(listCollectionIdsPaged.retryableCodes)
        .containsExactlyElementsIn(
            defaultStubSettings.listCollectionIdsSettings().getRetryableCodes());

    CallableRetryData partitionQueryPaged =
        getRetryData(grpcFirestoreRpc.partitionQueryPagedCallable());
    assertThat(partitionQueryPaged.retrySettings).isEqualTo(retrySettings);
    assertThat(partitionQueryPaged.retryableCodes)
        .containsExactlyElementsIn(
            defaultStubSettings.partitionQuerySettings().getRetryableCodes());

    CallableRetryData listDocumentsPaged =
        getRetryData(grpcFirestoreRpc.listDocumentsPagedCallable());
    assertThat(listDocumentsPaged.retrySettings).isEqualTo(retrySettings);
    assertThat(listDocumentsPaged.retryableCodes)
        .containsExactlyElementsIn(defaultStubSettings.listDocumentsSettings().getRetryableCodes());
  }

  private static RetrySettings withMaxAttempt5(RetrySettings retrySettings) {
    return retrySettings.toBuilder().setMaxAttempts(5).build();
  }

  @Test
  public void commitCallableFollowsServiceConfig() throws Exception {
    GrpcFirestoreRpc grpcFirestoreRpc = new GrpcFirestoreRpc(firestoreOptionsWithoutOverride);
    CallableRetryData actual = getRetryData(grpcFirestoreRpc.commitCallable());
    UnaryCallSettings<CommitRequest, CommitResponse> expectedSettings =
        defaultStubSettings.commitSettings();
    assertThat(actual.retrySettings)
        .isEqualTo(withMaxAttempt5(expectedSettings.getRetrySettings()));
    assertThat(actual.retryableCodes)
        .containsExactlyElementsIn(expectedSettings.getRetryableCodes());
  }

  @Test
  public void batchWriteCallableFollowsServiceConfig() throws Exception {
    GrpcFirestoreRpc grpcFirestoreRpc = new GrpcFirestoreRpc(firestoreOptionsWithoutOverride);
    CallableRetryData actual = getRetryData(grpcFirestoreRpc.batchWriteCallable());
    UnaryCallSettings<BatchWriteRequest, BatchWriteResponse> expectedSettings =
        defaultStubSettings.batchWriteSettings();
    assertThat(actual.retrySettings)
        .isEqualTo(withMaxAttempt5(expectedSettings.getRetrySettings()));
    assertThat(actual.retryableCodes)
        .containsExactlyElementsIn(expectedSettings.getRetryableCodes());
  }

  @Test
  public void batchGetDocumentsCallableFollowsServiceConfig() throws Exception {
    GrpcFirestoreRpc grpcFirestoreRpc = new GrpcFirestoreRpc(firestoreOptionsWithoutOverride);
    CallableRetryData actual = getRetryData(grpcFirestoreRpc.batchGetDocumentsCallable());
    ServerStreamingCallSettings<BatchGetDocumentsRequest, BatchGetDocumentsResponse>
        expectedSettings = defaultStubSettings.batchGetDocumentsSettings();
    assertThat(actual.retrySettings)
        .isEqualTo(withMaxAttempt5(expectedSettings.getRetrySettings()));
    assertThat(actual.retryableCodes)
        .containsExactlyElementsIn(expectedSettings.getRetryableCodes());
  }

  @Test
  public void runQueryCallableFollowsServiceConfig() throws Exception {
    GrpcFirestoreRpc grpcFirestoreRpc = new GrpcFirestoreRpc(firestoreOptionsWithoutOverride);
    CallableRetryData actual = getRetryData(grpcFirestoreRpc.runQueryCallable());
    ServerStreamingCallSettings<RunQueryRequest, RunQueryResponse> expectedSettings =
        defaultStubSettings.runQuerySettings();
    assertThat(actual.retrySettings)
        .isEqualTo(withMaxAttempt5(expectedSettings.getRetrySettings()));
    assertThat(actual.retryableCodes)
        .containsExactlyElementsIn(expectedSettings.getRetryableCodes());
  }

  @Test
  public void runAggregationQueryCallableFollowsServiceConfig() throws Exception {
    GrpcFirestoreRpc grpcFirestoreRpc = new GrpcFirestoreRpc(firestoreOptionsWithoutOverride);
    CallableRetryData actual = getRetryData(grpcFirestoreRpc.runAggregationQueryCallable());
    ServerStreamingCallSettings<RunAggregationQueryRequest, RunAggregationQueryResponse>
        expectedSettings = defaultStubSettings.runAggregationQuerySettings();
    assertThat(actual.retrySettings)
        .isEqualTo(withMaxAttempt5(expectedSettings.getRetrySettings()));
    assertThat(actual.retryableCodes)
        .containsExactlyElementsIn(expectedSettings.getRetryableCodes());
  }

  @Test
  public void executePipelineCallableFollowsServiceConfig() throws Exception {
    GrpcFirestoreRpc grpcFirestoreRpc = new GrpcFirestoreRpc(firestoreOptionsWithoutOverride);
    CallableRetryData actual = getRetryData(grpcFirestoreRpc.executePipelineCallable());
    ServerStreamingCallSettings<ExecutePipelineRequest, ExecutePipelineResponse> expectedSettings =
        defaultStubSettings.executePipelineSettings();
    assertThat(actual.retrySettings)
        .isEqualTo(withMaxAttempt5(expectedSettings.getRetrySettings()));
    assertThat(actual.retryableCodes)
        .containsExactlyElementsIn(expectedSettings.getRetryableCodes());
  }

  @Test
  public void beginTransactionCallableFollowsServiceConfig() throws Exception {
    GrpcFirestoreRpc grpcFirestoreRpc = new GrpcFirestoreRpc(firestoreOptionsWithoutOverride);
    CallableRetryData actual = getRetryData(grpcFirestoreRpc.beginTransactionCallable());
    UnaryCallSettings<BeginTransactionRequest, BeginTransactionResponse> expectedSettings =
        defaultStubSettings.beginTransactionSettings();
    assertThat(actual.retrySettings)
        .isEqualTo(withMaxAttempt5(expectedSettings.getRetrySettings()));
    assertThat(actual.retryableCodes)
        .containsExactlyElementsIn(expectedSettings.getRetryableCodes());
  }

  @Test
  public void rollbackCallableFollowsServiceConfig() throws Exception {
    GrpcFirestoreRpc grpcFirestoreRpc = new GrpcFirestoreRpc(firestoreOptionsWithoutOverride);
    CallableRetryData actual = getRetryData(grpcFirestoreRpc.rollbackCallable());
    UnaryCallSettings<RollbackRequest, Empty> expectedSettings =
        defaultStubSettings.rollbackSettings();
    assertThat(actual.retrySettings)
        .isEqualTo(withMaxAttempt5(expectedSettings.getRetrySettings()));
    assertThat(actual.retryableCodes)
        .containsExactlyElementsIn(expectedSettings.getRetryableCodes());
  }

  @Test
  public void listCollectionIdsPagedCallableFollowsServiceConfig() throws Exception {
    GrpcFirestoreRpc grpcFirestoreRpc = new GrpcFirestoreRpc(firestoreOptionsWithoutOverride);
    CallableRetryData actual = getRetryData(grpcFirestoreRpc.listCollectionIdsPagedCallable());
    PagedCallSettings<ListDocumentsRequest, ListDocumentsResponse, ListDocumentsPagedResponse>
        expectedSettings = defaultStubSettings.listDocumentsSettings();
    assertThat(actual.retrySettings)
        .isEqualTo(withMaxAttempt5(expectedSettings.getRetrySettings()));
    assertThat(actual.retryableCodes)
        .containsExactlyElementsIn(expectedSettings.getRetryableCodes());
  }

  @Test
  public void partitionQueryPagedCallableFollowsServiceConfig() throws Exception {
    GrpcFirestoreRpc grpcFirestoreRpc = new GrpcFirestoreRpc(firestoreOptionsWithoutOverride);
    CallableRetryData actual = getRetryData(grpcFirestoreRpc.partitionQueryPagedCallable());
    PagedCallSettings<PartitionQueryRequest, PartitionQueryResponse, PartitionQueryPagedResponse>
        expectedSettings = defaultStubSettings.partitionQuerySettings();
    assertThat(actual.retrySettings)
        .isEqualTo(withMaxAttempt5(expectedSettings.getRetrySettings()));
    assertThat(actual.retryableCodes)
        .containsExactlyElementsIn(expectedSettings.getRetryableCodes());
  }

  @Test
  public void listDocumentsPagedCallableFollowsServiceConfig() throws Exception {
    GrpcFirestoreRpc grpcFirestoreRpc = new GrpcFirestoreRpc(firestoreOptionsWithoutOverride);
    CallableRetryData actual = getRetryData(grpcFirestoreRpc.listDocumentsPagedCallable());
    PagedCallSettings<ListDocumentsRequest, ListDocumentsResponse, ListDocumentsPagedResponse>
        expectedSettings = defaultStubSettings.listDocumentsSettings();
    assertThat(actual.retrySettings)
        .isEqualTo(withMaxAttempt5(expectedSettings.getRetrySettings()));
    assertThat(actual.retryableCodes)
        .containsExactlyElementsIn(expectedSettings.getRetryableCodes());
  }

  private static CallableRetryData getRetryData(Object callable) throws Exception {
    String aClassName = callable.getClass().getName();
    switch (aClassName) {
      case "com.google.api.gax.tracing.TracedUnaryCallable":
      case "com.google.api.gax.tracing.TracedServerStreamingCallable":
        return getRetryData(getViaReflection(callable, "innerCallable"));
      case "com.google.api.gax.rpc.UnaryCallable$1":
      case "com.google.api.gax.rpc.ServerStreamingCallable$1":
        return getRetryData(getViaReflection(callable, "this$0"));
      case "com.google.api.gax.rpc.RetryingCallable":
        return new CallableRetryData(
            getRetrySettings(getViaReflection(callable, "executor")),
            getRetryableCodes(getViaReflection(callable, "callable")));
      case "com.google.api.gax.rpc.RetryingServerStreamingCallable":
        return new CallableRetryData(
            getRetrySettings(getViaReflection(callable, "executor")),
            getRetryableCodes(getViaReflection(callable, "innerCallable")));
      case "com.google.api.gax.rpc.PagedCallable":
        return getRetryData(getViaReflection(callable, "callable"));
      default:
        throw new Exception("Unexpected class " + aClassName);
    }
  }

  private static Set<Code> getRetryableCodes(Object o)
      throws NoSuchFieldException, IllegalAccessException {
    switch (o.getClass().getName()) {
      case "com.google.api.gax.rpc.ServerStreamingCallable$1":
        return getRetryableCodes(getViaReflection(o, "this$0"));
      case "com.google.api.gax.rpc.WatchdogServerStreamingCallable":
        return getRetryableCodes(getViaReflection(o, "inner"));
    }
    Object exceptionFactory = getViaReflection(o, "exceptionFactory");
    return getViaReflection(exceptionFactory, "retryableCodes");
  }

  private static RetrySettings getRetrySettings(Object o) throws Exception {
    String aClassName = o.getClass().getName();
    switch (aClassName) {
      case "com.google.api.gax.retrying.ScheduledRetryingExecutor":
        {
          Object retryAlgorithm =
              getViaReflection(ScheduledRetryingExecutor.class, "retryAlgorithm", o);
          Object exponentialRetryAlgorithm =
              getViaReflection(RetryAlgorithm.class, "timedAlgorithmWithContext", retryAlgorithm);
          return getViaReflection(
              ExponentialRetryAlgorithm.class, "globalSettings", exponentialRetryAlgorithm);
        }
      default:
        throw new Exception("Unexpected class " + aClassName);
    }
  }

  private static void assumeNoEmulatorHostEnv() {
    Assume.assumeTrue(
        "FIRESTORE_EMULATOR_HOST must be unset", System.getenv("FIRESTORE_EMULATOR_HOST") == null);
  }

  @Test
  public void universeDomainResolvesEndpointViaGax() throws Exception {
    assumeNoEmulatorHostEnv();
    FirestoreOptions options =
        FirestoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(new FakeUniverseCredentials(CUSTOM_UNIVERSE_DOMAIN))
            .setUniverseDomain(CUSTOM_UNIVERSE_DOMAIN)
            .build();

    FirestoreSettings settings = GrpcFirestoreRpc.createFirestoreSettings(options);
    assertThat(settings.getUniverseDomain()).isEqualTo(CUSTOM_UNIVERSE_DOMAIN);
    assertThat(settings.getEndpoint()).isEqualTo("firestore." + CUSTOM_UNIVERSE_DOMAIN + ":443");
    InstantiatingGrpcChannelProvider channelProvider =
        (InstantiatingGrpcChannelProvider) settings.getTransportChannelProvider();
    assertThat(channelProvider.needsEndpoint()).isTrue();
    assertThat(channelProvider.getEndpoint()).isNull();

    GrpcFirestoreRpc rpc = new GrpcFirestoreRpc(options);
    try {
      ClientContext clientContext = rpc.getClientContext();
      assertThat(clientContext.getUniverseDomain()).isEqualTo(CUSTOM_UNIVERSE_DOMAIN);
      assertThat(clientContext.getEndpoint())
          .isEqualTo("firestore." + CUSTOM_UNIVERSE_DOMAIN + ":443");
      GrpcTransportChannel transportChannel =
          (GrpcTransportChannel) clientContext.getTransportChannel();
      assertThat(transportChannel.getChannel().authority())
          .isEqualTo("firestore." + CUSTOM_UNIVERSE_DOMAIN + ":443");

      FirestoreStubSettings stubSettings = FirestoreStubSettings.newBuilder(clientContext).build();
      assertThat(stubSettings.getUniverseDomain()).isEqualTo(CUSTOM_UNIVERSE_DOMAIN);
      assertThat(stubSettings.getEndpoint())
          .isEqualTo("firestore." + CUSTOM_UNIVERSE_DOMAIN + ":443");

      // Matching credentials pass universe domain validation cleanly without network calls.
      ((GrpcCallContext) clientContext.getDefaultCallContext()).validateUniverseDomain();
    } finally {
      rpc.close();
    }
  }

  @Test
  public void defaultUniverseDomainAndEndpointWhenEnvUnset() throws Exception {
    assumeNoEmulatorHostEnv();
    Assume.assumeTrue(
        UNIVERSE_DOMAIN_ENV_VAR + " must be unset for default resolution test",
        System.getenv(UNIVERSE_DOMAIN_ENV_VAR) == null);

    FirestoreOptions options =
        FirestoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(new FakeUniverseCredentials(Credentials.GOOGLE_DEFAULT_UNIVERSE))
            .build();

    FirestoreSettings settings = GrpcFirestoreRpc.createFirestoreSettings(options);
    assertThat(settings.getUniverseDomain()).isEqualTo(Credentials.GOOGLE_DEFAULT_UNIVERSE);
    assertThat(settings.getEndpoint()).isEqualTo("firestore.googleapis.com:443");

    GrpcFirestoreRpc rpc = new GrpcFirestoreRpc(options);
    try {
      ClientContext clientContext = rpc.getClientContext();
      assertThat(clientContext.getUniverseDomain()).isEqualTo(Credentials.GOOGLE_DEFAULT_UNIVERSE);
      GrpcTransportChannel transportChannel =
          (GrpcTransportChannel) clientContext.getTransportChannel();
      assertThat(transportChannel.getChannel().authority())
          .isEqualTo("firestore.googleapis.com:443");

      FirestoreStubSettings stubSettings = FirestoreStubSettings.newBuilder(clientContext).build();
      assertThat(stubSettings.getUniverseDomain()).isEqualTo(Credentials.GOOGLE_DEFAULT_UNIVERSE);
      assertThat(stubSettings.getEndpoint()).isEqualTo("firestore.googleapis.com:443");
    } finally {
      rpc.close();
    }
  }

  @Test
  public void customHostOverridesDefaultEndpointWithUniverseDomain() throws Exception {
    assumeNoEmulatorHostEnv();
    String customHost = "custom-firestore.example.com:443";
    FirestoreOptions options =
        FirestoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(new FakeUniverseCredentials(CUSTOM_UNIVERSE_DOMAIN))
            .setUniverseDomain(CUSTOM_UNIVERSE_DOMAIN)
            .setHost(customHost)
            .build();

    FirestoreSettings settings = GrpcFirestoreRpc.createFirestoreSettings(options);
    assertThat(settings.getUniverseDomain()).isEqualTo(CUSTOM_UNIVERSE_DOMAIN);
    assertThat(settings.getEndpoint()).isEqualTo(customHost);

    GrpcFirestoreRpc rpc = new GrpcFirestoreRpc(options);
    try {
      ClientContext clientContext = rpc.getClientContext();
      assertThat(clientContext.getUniverseDomain()).isEqualTo(CUSTOM_UNIVERSE_DOMAIN);
      GrpcTransportChannel transportChannel =
          (GrpcTransportChannel) clientContext.getTransportChannel();
      assertThat(transportChannel.getChannel().authority()).isEqualTo(customHost);

      FirestoreStubSettings stubSettings = FirestoreStubSettings.newBuilder(clientContext).build();
      assertThat(stubSettings.getUniverseDomain()).isEqualTo(CUSTOM_UNIVERSE_DOMAIN);
      assertThat(stubSettings.getEndpoint()).isEqualTo(customHost);
    } finally {
      rpc.close();
    }
  }

  @Test
  public void toBuilderSetHostUpdatesChannelAuthority() throws Exception {
    assumeNoEmulatorHostEnv();
    String customHostA = "custom-a.example.com:443";
    String customHostB = "custom-b.example.com:8443";
    FirestoreOptions optionsA =
        FirestoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(new FakeUniverseCredentials(CUSTOM_UNIVERSE_DOMAIN))
            .setUniverseDomain(CUSTOM_UNIVERSE_DOMAIN)
            .setHost(customHostA)
            .build();
    FirestoreOptions optionsB = optionsA.toBuilder().setHost(customHostB).build();
    FirestoreOptions resetToDefault =
        optionsA.toBuilder().setHost(FirestoreSettings.getDefaultEndpoint()).build();

    GrpcFirestoreRpc rpcB = new GrpcFirestoreRpc(optionsB);
    try {
      ClientContext clientContext = rpcB.getClientContext();
      GrpcTransportChannel transportChannel =
          (GrpcTransportChannel) clientContext.getTransportChannel();
      assertThat(clientContext.getUniverseDomain()).isEqualTo(CUSTOM_UNIVERSE_DOMAIN);
      assertThat(transportChannel.getChannel().authority()).isEqualTo(customHostB);
    } finally {
      rpcB.close();
    }

    GrpcFirestoreRpc rpcDefault = new GrpcFirestoreRpc(resetToDefault);
    try {
      ClientContext clientContext = rpcDefault.getClientContext();
      GrpcTransportChannel transportChannel =
          (GrpcTransportChannel) clientContext.getTransportChannel();
      assertThat(clientContext.getUniverseDomain()).isEqualTo(CUSTOM_UNIVERSE_DOMAIN);
      assertThat(transportChannel.getChannel().authority())
          .isEqualTo("firestore." + CUSTOM_UNIVERSE_DOMAIN + ":443");
    } finally {
      rpcDefault.close();
    }
  }

  @Test
  public void emptyUniverseDomainThrowsIllegalArgumentWrappedInIoException() {
    assumeNoEmulatorHostEnv();
    FirestoreOptions options =
        FirestoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(new FakeUniverseCredentials(CUSTOM_UNIVERSE_DOMAIN))
            .setUniverseDomain("")
            .build();

    assertThrows(
        IllegalArgumentException.class, () -> GrpcFirestoreRpc.createFirestoreSettings(options));
    IOException thrown = assertThrows(IOException.class, () -> new GrpcFirestoreRpc(options));
    assertThat(thrown).hasCauseThat().isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  public void mismatchedCredentialsUniverseDomainThrowsUnauthenticated() throws Exception {
    assumeNoEmulatorHostEnv();
    FirestoreOptions options =
        FirestoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(new FakeUniverseCredentials(Credentials.GOOGLE_DEFAULT_UNIVERSE))
            .setUniverseDomain(CUSTOM_UNIVERSE_DOMAIN)
            .build();

    GrpcFirestoreRpc rpc = new GrpcFirestoreRpc(options);
    try {
      GrpcCallContext callContext =
          (GrpcCallContext) rpc.getClientContext().getDefaultCallContext();
      UnauthenticatedException contextException =
          assertThrows(UnauthenticatedException.class, callContext::validateUniverseDomain);
      assertThat(contextException.getStatusCode().getCode()).isEqualTo(Code.UNAUTHENTICATED);
      assertThat(contextException.getMessage()).contains(CUSTOM_UNIVERSE_DOMAIN);
      assertThat(contextException.getMessage()).contains(Credentials.GOOGLE_DEFAULT_UNIVERSE);

      // Verify the live stub enforces universe domain validation before making a network call.
      UnauthenticatedException callException =
          assertThrows(
              UnauthenticatedException.class,
              () -> rpc.commitCallable().call(CommitRequest.getDefaultInstance()));
      assertThat(callException.getStatusCode().getCode()).isEqualTo(Code.UNAUTHENTICATED);
      assertThat(callException.getMessage()).contains(CUSTOM_UNIVERSE_DOMAIN);
      assertThat(callException.getMessage()).contains(Credentials.GOOGLE_DEFAULT_UNIVERSE);
    } finally {
      rpc.close();
    }
  }

  @Test
  public void endpointLessChannelProviderUsesCustomHost() throws Exception {
    assumeNoEmulatorHostEnv();
    String customHost = "custom-firestore.example.com:443";
    InstantiatingGrpcChannelProvider endpointLessProvider =
        FirestoreSettings.defaultGrpcTransportProviderBuilder().build();
    FirestoreOptions options =
        FirestoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(new FakeUniverseCredentials(CUSTOM_UNIVERSE_DOMAIN))
            .setUniverseDomain(CUSTOM_UNIVERSE_DOMAIN)
            .setChannelProvider(endpointLessProvider)
            .setHost(customHost)
            .build();

    FirestoreSettings settings = GrpcFirestoreRpc.createFirestoreSettings(options);
    assertThat(settings.getUniverseDomain()).isEqualTo(CUSTOM_UNIVERSE_DOMAIN);
    assertThat(settings.getEndpoint()).isEqualTo(customHost);

    GrpcFirestoreRpc rpc = new GrpcFirestoreRpc(options);
    try {
      ClientContext clientContext = rpc.getClientContext();
      GrpcTransportChannel transportChannel =
          (GrpcTransportChannel) clientContext.getTransportChannel();
      assertThat(clientContext.getUniverseDomain()).isEqualTo(CUSTOM_UNIVERSE_DOMAIN);
      assertThat(transportChannel.getChannel().authority()).isEqualTo(customHost);
    } finally {
      rpc.close();
    }
  }

  @Test
  public void explicitChannelProviderEndpointOverridesSetHost() throws Exception {
    assumeNoEmulatorHostEnv();
    String providerEndpoint = "provider-endpoint.example.com:8443";
    InstantiatingGrpcChannelProvider customProvider =
        FirestoreSettings.defaultGrpcTransportProviderBuilder()
            .setEndpoint(providerEndpoint)
            .build();
    FirestoreOptions options =
        FirestoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(new FakeUniverseCredentials(CUSTOM_UNIVERSE_DOMAIN))
            .setUniverseDomain(CUSTOM_UNIVERSE_DOMAIN)
            .setChannelProvider(customProvider)
            .setHost("ignored-host.example.com:443")
            .build();

    FirestoreSettings settings = GrpcFirestoreRpc.createFirestoreSettings(options);
    assertThat(settings.getUniverseDomain()).isEqualTo(CUSTOM_UNIVERSE_DOMAIN);
    assertThat(settings.getEndpoint()).isEqualTo(providerEndpoint);

    GrpcFirestoreRpc rpc = new GrpcFirestoreRpc(options);
    try {
      ClientContext clientContext = rpc.getClientContext();
      GrpcTransportChannel transportChannel =
          (GrpcTransportChannel) clientContext.getTransportChannel();
      assertThat(clientContext.getUniverseDomain()).isEqualTo(CUSTOM_UNIVERSE_DOMAIN);
      assertThat(transportChannel.getChannel().authority()).isEqualTo(providerEndpoint);
    } finally {
      rpc.close();
    }
  }

  @Test
  public void tracingEnabledToBuilderPreservesChannelConfiguratorAndResolvesUniverseDomain()
      throws Exception {
    assumeNoEmulatorHostEnv();
    SdkTracerProvider tracerProvider = SdkTracerProvider.builder().build();
    try {
      OpenTelemetrySdk openTelemetry =
          OpenTelemetrySdk.builder().setTracerProvider(tracerProvider).build();
      FirestoreOptions baseOptions =
          FirestoreOptions.newBuilder()
              .setProjectId(PROJECT_ID)
              .setCredentials(new FakeUniverseCredentials(CUSTOM_UNIVERSE_DOMAIN))
              .setUniverseDomain(CUSTOM_UNIVERSE_DOMAIN)
              .build();
      FirestoreOptions tracedOptions =
          baseOptions.toBuilder()
              .setOpenTelemetryOptions(
                  FirestoreOpenTelemetryOptions.newBuilder()
                      .setOpenTelemetry(openTelemetry)
                      .build())
              .build();

      FirestoreSettings settings = GrpcFirestoreRpc.createFirestoreSettings(tracedOptions);
      InstantiatingGrpcChannelProvider provider =
          (InstantiatingGrpcChannelProvider) settings.getTransportChannelProvider();
      assertThat(provider.needsEndpoint()).isTrue();
      assertThat(provider.toBuilder().getChannelConfigurator()).isNotNull();
      assertThat(settings.getUniverseDomain()).isEqualTo(CUSTOM_UNIVERSE_DOMAIN);
      assertThat(settings.getEndpoint()).isEqualTo("firestore." + CUSTOM_UNIVERSE_DOMAIN + ":443");

      GrpcFirestoreRpc rpc = new GrpcFirestoreRpc(tracedOptions);
      try {
        GrpcTransportChannel transportChannel =
            (GrpcTransportChannel) rpc.getClientContext().getTransportChannel();
        assertThat(transportChannel.getChannel().authority())
            .isEqualTo("firestore." + CUSTOM_UNIVERSE_DOMAIN + ":443");
      } finally {
        rpc.close();
      }
    } finally {
      tracerProvider.close();
    }
  }

  @Test
  public void constructorFailureReleasesExecutor() {
    assumeNoEmulatorHostEnv();
    ScheduledExecutorService backingExecutor = Executors.newSingleThreadScheduledExecutor();
    AtomicInteger getCount = new AtomicInteger();
    AtomicInteger releaseCount = new AtomicInteger();
    AtomicReference<ScheduledExecutorService> released = new AtomicReference<>();
    ExecutorFactory<ScheduledExecutorService> spyFactory =
        new ExecutorFactory<ScheduledExecutorService>() {
          @Override
          public ScheduledExecutorService get() {
            getCount.incrementAndGet();
            return backingExecutor;
          }

          @Override
          public void release(ScheduledExecutorService executor) {
            releaseCount.incrementAndGet();
            released.set(executor);
          }
        };
    try {
      FirestoreOptions options =
          FirestoreOptions.newBuilder()
              .setProjectId(PROJECT_ID)
              .setCredentials(new FakeUniverseCredentials(CUSTOM_UNIVERSE_DOMAIN))
              .setTransportOptions(
                  GrpcTransportOptions.newBuilder().setExecutorFactory(spyFactory).build())
              .setUniverseDomain("")
              .build();

      IOException thrown = assertThrows(IOException.class, () -> new GrpcFirestoreRpc(options));
      assertThat(thrown).hasCauseThat().isInstanceOf(IllegalArgumentException.class);
      assertThat(getCount.get()).isEqualTo(1);
      assertThat(releaseCount.get()).isEqualTo(1);
      assertThat(released.get()).isSameInstanceAs(backingExecutor);
    } finally {
      backingExecutor.shutdownNow();
    }
  }

  @Test
  public void shutdownNowCompletesInFlightStreamingRpcWithoutHanging() throws Exception {
    assumeNoEmulatorHostEnv();
    for (int i = 0; i < 30; i++) {
      String serverName = InProcessServerBuilder.generateName();
      CountDownLatch rpcReceived = new CountDownLatch(1);
      AtomicReference<StreamObserver<RunAggregationQueryResponse>> heldObserver =
          new AtomicReference<>();
      Server server =
          InProcessServerBuilder.forName(serverName)
              .addService(
                  new FirestoreGrpc.FirestoreImplBase() {
                    @Override
                    public void runAggregationQuery(
                        RunAggregationQueryRequest request,
                        StreamObserver<RunAggregationQueryResponse> responseObserver) {
                      heldObserver.set(responseObserver);
                      rpcReceived.countDown();
                    }
                  })
              .build()
              .start();
      GrpcFirestoreRpc rpc = null;
      try {
        rpc = new GrpcFirestoreRpc(createInProcessOptions(serverName, null, null));
        CountDownLatch rpcFinished = new CountDownLatch(1);
        AtomicReference<Throwable> receivedError = new AtomicReference<>();
        rpc.runAggregationQueryCallable()
            .call(
                RunAggregationQueryRequest.getDefaultInstance(),
                completionObserver(rpcFinished, receivedError));

        assertThat(rpcReceived.await(5, TimeUnit.SECONDS)).isTrue();

        rpc.shutdownNow();

        assertThat(rpcFinished.await(5, TimeUnit.SECONDS)).isTrue();
        assertThat(receivedError.get()).isNotNull();
      } finally {
        try {
          if (rpc != null) {
            rpc.shutdownNow();
          }
        } finally {
          server.shutdownNow();
          try {
            if (rpc != null) {
              awaitBackgroundResourcesTerminated(rpc);
            }
          } finally {
            server.awaitTermination(5, TimeUnit.SECONDS);
          }
        }
      }
    }
  }

  @Test
  public void shutdownNowCompletesQueuedRetryRpcWithoutHanging() throws Exception {
    assumeNoEmulatorHostEnv();
    RetrySettings retrySettings =
        RetrySettings.newBuilder()
            .setMaxAttempts(5)
            .setInitialRetryDelayDuration(Duration.ofMillis(100))
            .setMaxRetryDelayDuration(Duration.ofMillis(100))
            .setRetryDelayMultiplier(1.0)
            .setInitialRpcTimeoutDuration(Duration.ofSeconds(5))
            .setMaxRpcTimeoutDuration(Duration.ofSeconds(5))
            .setRpcTimeoutMultiplier(1.0)
            .setTotalTimeoutDuration(Duration.ofSeconds(30))
            .build();
    int queuedBeforeShutdownCount = 0;

    for (int i = 0; i < 30; i++) {
      String serverName = InProcessServerBuilder.generateName();
      CountDownLatch firstAttemptReceived = new CountDownLatch(1);
      Server server =
          InProcessServerBuilder.forName(serverName)
              .addService(
                  new FirestoreGrpc.FirestoreImplBase() {
                    @Override
                    public void runAggregationQuery(
                        RunAggregationQueryRequest request,
                        StreamObserver<RunAggregationQueryResponse> responseObserver) {
                      responseObserver.onError(
                          Status.UNAVAILABLE.withDescription("transient").asRuntimeException());
                      firstAttemptReceived.countDown();
                    }
                  })
              .build()
              .start();
      GrpcFirestoreRpc rpc = null;
      try {
        rpc = new GrpcFirestoreRpc(createInProcessOptions(serverName, retrySettings, null));
        ScheduledThreadPoolExecutor scheduler =
            (ScheduledThreadPoolExecutor) rpc.getClientContext().getExecutor();
        int baselineQueueSize = scheduler.getQueue().size();

        CountDownLatch rpcFinished = new CountDownLatch(1);
        AtomicReference<Throwable> receivedError = new AtomicReference<>();
        rpc.runAggregationQueryCallable()
            .call(
                RunAggregationQueryRequest.getDefaultInstance(),
                completionObserver(rpcFinished, receivedError));

        assertThat(firstAttemptReceived.await(5, TimeUnit.SECONDS)).isTrue();
        long waitDeadlineNanos = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(500);
        while (rpcFinished.getCount() > 0
            && scheduler.getQueue().size() <= baselineQueueSize
            && System.nanoTime() < waitDeadlineNanos) {
          Thread.sleep(1);
        }
        if (rpcFinished.getCount() > 0 && scheduler.getQueue().size() > baselineQueueSize) {
          queuedBeforeShutdownCount++;
        }

        rpc.shutdownNow();

        assertThat(rpcFinished.await(5, TimeUnit.SECONDS)).isTrue();
        assertThat(receivedError.get()).isNotNull();
      } finally {
        try {
          if (rpc != null) {
            rpc.shutdownNow();
          }
        } finally {
          server.shutdownNow();
          try {
            if (rpc != null) {
              awaitBackgroundResourcesTerminated(rpc);
            }
          } finally {
            server.awaitTermination(5, TimeUnit.SECONDS);
          }
        }
      }
    }

    assertThat(queuedBeforeShutdownCount).isGreaterThan(0);
  }

  @Test
  public void shutdownThenShutdownNowEscalatesForceShutdownAndReleasesExecutorOnce()
      throws Exception {
    assumeNoEmulatorHostEnv();
    ScheduledExecutorService backingExecutor = Executors.newSingleThreadScheduledExecutor();
    AtomicInteger releaseCount = new AtomicInteger();
    ExecutorFactory<ScheduledExecutorService> spyFactory =
        createSpyExecutorFactory(backingExecutor, releaseCount);
    String serverName = InProcessServerBuilder.generateName();
    CountDownLatch rpcReceived = new CountDownLatch(1);
    AtomicReference<StreamObserver<RunAggregationQueryResponse>> heldObserver =
        new AtomicReference<>();
    Server server =
        InProcessServerBuilder.forName(serverName)
            .addService(
                new FirestoreGrpc.FirestoreImplBase() {
                  @Override
                  public void runAggregationQuery(
                      RunAggregationQueryRequest request,
                      StreamObserver<RunAggregationQueryResponse> responseObserver) {
                    heldObserver.set(responseObserver);
                    rpcReceived.countDown();
                  }
                })
            .build()
            .start();
    GrpcFirestoreRpc rpc = null;
    try {
      rpc = new GrpcFirestoreRpc(createInProcessOptions(serverName, null, spyFactory));
      CountDownLatch rpcFinished = new CountDownLatch(1);
      AtomicReference<Throwable> receivedError = new AtomicReference<>();
      rpc.runAggregationQueryCallable()
          .call(
              RunAggregationQueryRequest.getDefaultInstance(),
              completionObserver(rpcFinished, receivedError));

      assertThat(rpcReceived.await(5, TimeUnit.SECONDS)).isTrue();

      rpc.shutdown();
      assertThat(releaseCount.get()).isEqualTo(1);
      assertThat(rpcFinished.await(50, TimeUnit.MILLISECONDS)).isFalse();

      rpc.shutdownNow();
      assertThat(rpcFinished.await(5, TimeUnit.SECONDS)).isTrue();
      assertThat(receivedError.get()).isNotNull();
      assertThat(releaseCount.get()).isEqualTo(1);

      rpc.shutdownNow();
      rpc.shutdown();
      rpc.close();
      assertThat(releaseCount.get()).isEqualTo(1);
    } finally {
      if (rpc != null) {
        rpc.shutdownNow();
      }
      server.shutdownNow();
      server.awaitTermination(5, TimeUnit.SECONDS);
      backingExecutor.shutdownNow();
    }
  }

  @Test
  public void shutdownNowIsIdempotentAndReleasesExecutorOnce() throws Exception {
    assumeNoEmulatorHostEnv();
    ScheduledExecutorService backingExecutor = Executors.newSingleThreadScheduledExecutor();
    AtomicInteger releaseCount = new AtomicInteger();
    ExecutorFactory<ScheduledExecutorService> spyFactory =
        createSpyExecutorFactory(backingExecutor, releaseCount);
    FirestoreOptions options =
        FirestoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(new FakeUniverseCredentials(CUSTOM_UNIVERSE_DOMAIN))
            .setUniverseDomain(CUSTOM_UNIVERSE_DOMAIN)
            .setTransportOptions(
                GrpcTransportOptions.newBuilder().setExecutorFactory(spyFactory).build())
            .build();
    GrpcFirestoreRpc rpc = null;
    int threadCount = 8;
    CountDownLatch ready = new CountDownLatch(threadCount);
    CountDownLatch start = new CountDownLatch(1);
    CountDownLatch done = new CountDownLatch(threadCount);
    AtomicReference<Throwable> threadError = new AtomicReference<>();
    Thread[] threads = new Thread[threadCount];
    try {
      final GrpcFirestoreRpc rpcInstance = new GrpcFirestoreRpc(options);
      rpc = rpcInstance;
      for (int i = 0; i < threadCount; i++) {
        final boolean forceShutdown = (i % 2 == 0);
        threads[i] =
            new Thread(
                () -> {
                  ready.countDown();
                  try {
                    if (!start.await(5, TimeUnit.SECONDS)) {
                      threadError.compareAndSet(
                          null, new AssertionError("Timed out waiting for start barrier"));
                      return;
                    }
                    if (forceShutdown) {
                      rpcInstance.shutdownNow();
                    } else {
                      rpcInstance.shutdown();
                    }
                  } catch (Throwable t) {
                    threadError.compareAndSet(null, t);
                  } finally {
                    done.countDown();
                  }
                });
        threads[i].start();
      }

      assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
      start.countDown();
      assertThat(done.await(5, TimeUnit.SECONDS)).isTrue();
      assertThat(threadError.get()).isNull();
      assertThat(releaseCount.get()).isEqualTo(1);

      rpcInstance.shutdown();
      rpcInstance.shutdownNow();
      rpcInstance.close();
      assertThat(releaseCount.get()).isEqualTo(1);
    } finally {
      start.countDown();
      for (Thread thread : threads) {
        if (thread != null) {
          thread.join(5_000);
        }
      }
      if (rpc != null) {
        rpc.shutdownNow();
      }
      backingExecutor.shutdownNow();
    }
  }

  @Test
  public void closeThenShutdownNowEscalatesForceShutdownAndReleasesExecutorOnce() throws Exception {
    assumeNoEmulatorHostEnv();
    ScheduledExecutorService backingExecutor = Executors.newSingleThreadScheduledExecutor();
    AtomicInteger releaseCount = new AtomicInteger();
    ExecutorFactory<ScheduledExecutorService> spyFactory =
        createSpyExecutorFactory(backingExecutor, releaseCount);
    String serverName = InProcessServerBuilder.generateName();
    CountDownLatch rpcReceived = new CountDownLatch(1);
    AtomicReference<StreamObserver<RunAggregationQueryResponse>> heldObserver =
        new AtomicReference<>();
    Server server =
        InProcessServerBuilder.forName(serverName)
            .addService(
                new FirestoreGrpc.FirestoreImplBase() {
                  @Override
                  public void runAggregationQuery(
                      RunAggregationQueryRequest request,
                      StreamObserver<RunAggregationQueryResponse> responseObserver) {
                    heldObserver.set(responseObserver);
                    rpcReceived.countDown();
                  }
                })
            .build()
            .start();
    GrpcFirestoreRpc rpc = null;
    Thread closeThread = null;
    try {
      final GrpcFirestoreRpc rpcInstance =
          new GrpcFirestoreRpc(createInProcessOptions(serverName, null, spyFactory));
      rpc = rpcInstance;
      CountDownLatch rpcFinished = new CountDownLatch(1);
      AtomicReference<Throwable> receivedError = new AtomicReference<>();
      rpcInstance
          .runAggregationQueryCallable()
          .call(
              RunAggregationQueryRequest.getDefaultInstance(),
              completionObserver(rpcFinished, receivedError));

      assertThat(rpcReceived.await(5, TimeUnit.SECONDS)).isTrue();

      // GrpcTransportChannel.close() blocks waiting for active RPCs; run close() on another thread
      // and escalate via shutdownNow() once graceful shutdown has begun.
      CountDownLatch closeFinished = new CountDownLatch(1);
      AtomicReference<Throwable> closeError = new AtomicReference<>();
      closeThread =
          new Thread(
              () -> {
                try {
                  rpcInstance.close();
                } catch (Throwable t) {
                  closeError.set(t);
                } finally {
                  closeFinished.countDown();
                }
              });
      closeThread.start();

      long shutdownDeadlineNanos = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
      while (!rpcInstance.getClientContext().getTransportChannel().isShutdown()
          && System.nanoTime() < shutdownDeadlineNanos) {
        Thread.sleep(1);
      }
      assertThat(rpcInstance.getClientContext().getTransportChannel().isShutdown()).isTrue();
      assertThat(closeFinished.await(50, TimeUnit.MILLISECONDS)).isFalse();
      assertThat(rpcFinished.getCount()).isEqualTo(1);

      rpcInstance.shutdownNow();
      assertThat(rpcFinished.await(5, TimeUnit.SECONDS)).isTrue();
      assertThat(receivedError.get()).isNotNull();
      assertThat(closeFinished.await(5, TimeUnit.SECONDS)).isTrue();
      assertThat(closeError.get()).isNull();
      assertThat(releaseCount.get()).isEqualTo(1);

      rpcInstance.shutdownNow();
      rpcInstance.shutdown();
      rpcInstance.close();
      assertThat(releaseCount.get()).isEqualTo(1);
    } finally {
      try {
        try {
          if (rpc != null) {
            rpc.shutdownNow();
          }
        } finally {
          server.shutdownNow();
          try {
            if (closeThread != null) {
              closeThread.join(5_000);
            }
            if (rpc != null) {
              awaitBackgroundResourcesTerminated(rpc);
            }
          } finally {
            server.awaitTermination(5, TimeUnit.SECONDS);
          }
        }
      } finally {
        backingExecutor.shutdownNow();
      }
    }
  }

  @Test
  public void shutdownNowIsolatesPhase1ExceptionsAndCompletesPhase2AndRelease() {
    ScheduledExecutorService backingExecutor = Executors.newSingleThreadScheduledExecutor();
    ScheduledExecutorService bgExecutor = Executors.newSingleThreadScheduledExecutor();
    AtomicInteger releaseCount = new AtomicInteger();
    ExecutorFactory<ScheduledExecutorService> spyFactory =
        createSpyExecutorFactory(backingExecutor, releaseCount);
    List<String> callLog = new ArrayList<>();
    RuntimeException phase1Failure = new RuntimeException("phase1-failure");
    RuntimeException stubFailure = new RuntimeException("stub-failure");
    BackgroundResource failingPhase1Resource =
        new RecordingBackgroundResource("phase1", callLog).onShutdownNowThrow(phase1Failure);
    ExecutorAsBackgroundResource executorResource =
        new RecordingExecutorAsBackgroundResource("executor", callLog, bgExecutor);
    FirestoreStub firestoreStub =
        new RecordingFirestoreStub("stub", callLog).onShutdownNowThrow(stubFailure);
    TransportChannel transportChannel = new RecordingTransportChannel("transport", callLog);

    ClientContext clientContext =
        ClientContext.newBuilder()
            .setExecutor(backingExecutor)
            .setDefaultCallContext(GrpcCallContext.createDefault())
            .setBackgroundResources(
                Arrays.asList(transportChannel, failingPhase1Resource, executorResource))
            .build();
    GrpcFirestoreRpc rpc =
        new GrpcFirestoreRpc(firestoreStub, backingExecutor, spyFactory, clientContext);

    try {
      RuntimeException thrown = assertThrows(RuntimeException.class, rpc::shutdownNow);
      assertThat(thrown).isSameInstanceAs(phase1Failure);
      assertThat(thrown).hasMessageThat().isEqualTo("phase1-failure");
      assertThat(thrown.getSuppressed()).asList().containsExactly(stubFailure);

      assertThat(callLog)
          .containsExactly(
              "phase1.shutdownNow",
              "executor.shutdown",
              "stub.shutdownNow",
              "transport.shutdownNow")
          .inOrder();
      assertThat(bgExecutor.isShutdown()).isTrue();
      assertThat(releaseCount.get()).isEqualTo(1);
    } finally {
      bgExecutor.shutdownNow();
      backingExecutor.shutdownNow();
    }
  }

  @Test
  public void shutdownIsolatesResourceFailuresAndReleasesExecutorOnce() {
    ScheduledExecutorService backingExecutor = Executors.newSingleThreadScheduledExecutor();
    AtomicInteger releaseCount = new AtomicInteger();
    RuntimeException releaseFailure = new RuntimeException("release-failure");
    ExecutorFactory<ScheduledExecutorService> failingReleaseFactory =
        new ExecutorFactory<ScheduledExecutorService>() {
          @Override
          public ScheduledExecutorService get() {
            return backingExecutor;
          }

          @Override
          public void release(ScheduledExecutorService executor) {
            releaseCount.incrementAndGet();
            throw releaseFailure;
          }
        };
    List<String> callLog = new ArrayList<>();
    RuntimeException stubFailure = new RuntimeException("stub-shutdown-failure");
    RuntimeException resourceFailure = new RuntimeException("resource-shutdown-failure");
    FirestoreStub firestoreStub =
        new RecordingFirestoreStub("stub", callLog).onShutdownThrow(stubFailure);
    BackgroundResource failingResource =
        new RecordingBackgroundResource("failing", callLog).onShutdownThrow(resourceFailure);
    BackgroundResource healthyResource = new RecordingBackgroundResource("healthy", callLog);

    ClientContext clientContext =
        ClientContext.newBuilder()
            .setExecutor(backingExecutor)
            .setDefaultCallContext(GrpcCallContext.createDefault())
            .setBackgroundResources(Arrays.asList(failingResource, healthyResource))
            .build();
    GrpcFirestoreRpc rpc =
        new GrpcFirestoreRpc(firestoreStub, backingExecutor, failingReleaseFactory, clientContext);

    try {
      RuntimeException thrown = assertThrows(RuntimeException.class, rpc::shutdown);
      assertThat(thrown).isSameInstanceAs(stubFailure);
      assertThat(thrown.getSuppressed())
          .asList()
          .containsExactly(resourceFailure, releaseFailure)
          .inOrder();

      assertThat(callLog)
          .containsExactly("stub.shutdown", "failing.shutdown", "healthy.shutdown")
          .inOrder();
      assertThat(releaseCount.get()).isEqualTo(1);

      rpc.shutdown();
      assertThat(releaseCount.get()).isEqualTo(1);
    } finally {
      backingExecutor.shutdownNow();
    }
  }

  @Test
  public void closeIsolatesResourceFailuresAndReleasesExecutorOnce() {
    ScheduledExecutorService backingExecutor = Executors.newSingleThreadScheduledExecutor();
    AtomicInteger releaseCount = new AtomicInteger();
    ExecutorFactory<ScheduledExecutorService> spyFactory =
        createSpyExecutorFactory(backingExecutor, releaseCount);
    List<String> callLog = new ArrayList<>();
    RuntimeException stubFailure = new RuntimeException("stub-close-failure");
    IOException resourceFailure = new IOException("resource-close-failure");
    RuntimeException awaitFailure = new RuntimeException("await-failure");
    FirestoreStub firestoreStub =
        new RecordingFirestoreStub("stub", callLog).onCloseThrow(stubFailure);
    BackgroundResource failingResource =
        new RecordingBackgroundResource("failing", callLog)
            .onCloseThrow(resourceFailure)
            .onAwaitThrow(awaitFailure);
    BackgroundResource healthyResource = new RecordingBackgroundResource("healthy", callLog);

    ClientContext clientContext =
        ClientContext.newBuilder()
            .setExecutor(backingExecutor)
            .setDefaultCallContext(GrpcCallContext.createDefault())
            .setBackgroundResources(Arrays.asList(failingResource, healthyResource))
            .build();
    GrpcFirestoreRpc rpc =
        new GrpcFirestoreRpc(firestoreStub, backingExecutor, spyFactory, clientContext);

    try {
      RuntimeException thrown = assertThrows(RuntimeException.class, rpc::close);
      assertThat(thrown).isSameInstanceAs(stubFailure);
      assertThat(thrown.getSuppressed())
          .asList()
          .containsExactly(resourceFailure, awaitFailure)
          .inOrder();

      assertThat(callLog)
          .containsExactly(
              "stub.close",
              "failing.close",
              "healthy.close",
              "failing.awaitTermination",
              "healthy.awaitTermination")
          .inOrder();
      assertThat(releaseCount.get()).isEqualTo(1);
    } finally {
      backingExecutor.shutdownNow();
    }
  }

  @Test
  public void closeRestoresInterruptStatusWhenInterruptedAfterPriorFailure() {
    ScheduledExecutorService backingExecutor = Executors.newSingleThreadScheduledExecutor();
    AtomicInteger releaseCount = new AtomicInteger();
    ExecutorFactory<ScheduledExecutorService> spyFactory =
        createSpyExecutorFactory(backingExecutor, releaseCount);
    List<String> callLog = new ArrayList<>();
    IOException closeFailure = new IOException("resource-close-failure");
    InterruptedException interrupted = new InterruptedException("await-interrupted");
    FirestoreStub firestoreStub = new RecordingFirestoreStub("stub", callLog);
    BackgroundResource failingResource =
        new RecordingBackgroundResource("failing", callLog)
            .onCloseThrow(closeFailure)
            .onAwaitThrow(interrupted);
    BackgroundResource secondResource = new RecordingBackgroundResource("second", callLog);

    ClientContext clientContext =
        ClientContext.newBuilder()
            .setExecutor(backingExecutor)
            .setDefaultCallContext(GrpcCallContext.createDefault())
            .setBackgroundResources(Arrays.asList(failingResource, secondResource))
            .build();
    GrpcFirestoreRpc rpc =
        new GrpcFirestoreRpc(firestoreStub, backingExecutor, spyFactory, clientContext);

    try {
      IOException thrown = assertThrows(IOException.class, rpc::close);
      assertThat(thrown).isSameInstanceAs(closeFailure);
      assertThat(thrown.getSuppressed()).asList().containsExactly(interrupted);
      assertThat(Thread.interrupted()).isTrue();
      assertThat(callLog)
          .containsExactly(
              "stub.close", "failing.close", "second.close", "failing.awaitTermination")
          .inOrder();
      assertThat(releaseCount.get()).isEqualTo(1);
    } finally {
      Thread.interrupted();
      backingExecutor.shutdownNow();
    }
  }

  @Test
  public void closeRestoresInterruptStatusWhenResourceCloseThrowsInterruptedAfterPriorFailure() {
    ScheduledExecutorService backingExecutor = Executors.newSingleThreadScheduledExecutor();
    AtomicInteger releaseCount = new AtomicInteger();
    ExecutorFactory<ScheduledExecutorService> spyFactory =
        createSpyExecutorFactory(backingExecutor, releaseCount);
    List<String> callLog = new ArrayList<>();
    RuntimeException stubFailure = new RuntimeException("stub-close-failure");
    InterruptedException interrupted = new InterruptedException("resource-close-interrupted");
    FirestoreStub firestoreStub =
        new RecordingFirestoreStub("stub", callLog).onCloseThrow(stubFailure);
    BackgroundResource failingResource =
        new RecordingBackgroundResource("failing", callLog).onCloseThrow(interrupted);

    ClientContext clientContext =
        ClientContext.newBuilder()
            .setExecutor(backingExecutor)
            .setDefaultCallContext(GrpcCallContext.createDefault())
            .setBackgroundResources(Collections.singletonList(failingResource))
            .build();
    GrpcFirestoreRpc rpc =
        new GrpcFirestoreRpc(firestoreStub, backingExecutor, spyFactory, clientContext);

    try {
      RuntimeException thrown = assertThrows(RuntimeException.class, rpc::close);
      assertThat(thrown).isSameInstanceAs(stubFailure);
      assertThat(thrown.getSuppressed()).asList().containsExactly(interrupted);
      assertThat(Thread.interrupted()).isTrue();
      assertThat(callLog)
          .containsExactly("stub.close", "failing.close", "failing.awaitTermination")
          .inOrder();
      assertThat(releaseCount.get()).isEqualTo(1);
    } finally {
      Thread.interrupted();
      backingExecutor.shutdownNow();
    }
  }

  private static void awaitBackgroundResourcesTerminated(GrpcFirestoreRpc rpc)
      throws InterruptedException {
    for (BackgroundResource resource : rpc.getClientContext().getBackgroundResources()) {
      resource.awaitTermination(5, TimeUnit.SECONDS);
    }
  }

  private static FirestoreOptions createInProcessOptions(
      String serverName,
      RetrySettings retrySettings,
      ExecutorFactory<ScheduledExecutorService> executorFactory) {
    InstantiatingGrpcChannelProvider channelProvider =
        FirestoreSettings.defaultGrpcTransportProviderBuilder()
            .setChannelConfigurator(ignored -> InProcessChannelBuilder.forName(serverName))
            .build();
    FirestoreOptions.Builder builder =
        FirestoreOptions.newBuilder()
            .setProjectId(PROJECT_ID)
            .setCredentials(new FakeUniverseCredentials(CUSTOM_UNIVERSE_DOMAIN))
            .setUniverseDomain(CUSTOM_UNIVERSE_DOMAIN)
            .setChannelProvider(channelProvider);
    if (retrySettings != null) {
      builder.setRetrySettings(retrySettings);
    }
    if (executorFactory != null) {
      builder.setTransportOptions(
          GrpcTransportOptions.newBuilder().setExecutorFactory(executorFactory).build());
    }
    return builder.build();
  }

  private static ExecutorFactory<ScheduledExecutorService> createSpyExecutorFactory(
      ScheduledExecutorService backingExecutor, AtomicInteger releaseCount) {
    return new ExecutorFactory<ScheduledExecutorService>() {
      @Override
      public ScheduledExecutorService get() {
        return backingExecutor;
      }

      @Override
      public void release(ScheduledExecutorService executor) {
        releaseCount.incrementAndGet();
      }
    };
  }

  private static ResponseObserver<RunAggregationQueryResponse> completionObserver(
      CountDownLatch finished, AtomicReference<Throwable> receivedError) {
    return new ResponseObserver<RunAggregationQueryResponse>() {
      @Override
      public void onStart(StreamController controller) {}

      @Override
      public void onResponse(RunAggregationQueryResponse response) {}

      @Override
      public void onError(Throwable t) {
        receivedError.set(t);
        finished.countDown();
      }

      @Override
      public void onComplete() {
        finished.countDown();
      }
    };
  }

  /** Minimal Credentials implementation with a configurable universe domain for unit testing. */
  private static final class FakeUniverseCredentials extends Credentials {
    private final String universeDomain;

    private FakeUniverseCredentials(String universeDomain) {
      this.universeDomain = universeDomain;
    }

    @Override
    public String getAuthenticationType() {
      return "Fake";
    }

    @Override
    public Map<String, List<String>> getRequestMetadata(URI uri) {
      return Collections.emptyMap();
    }

    @Override
    public boolean hasRequestMetadata() {
      return false;
    }

    @Override
    public boolean hasRequestMetadataOnly() {
      return true;
    }

    @Override
    public void refresh() {}

    @Override
    public String getUniverseDomain() {
      return universeDomain;
    }
  }

  private static class RecordingBackgroundResource implements BackgroundResource {
    private final String name;
    private final List<String> callLog;
    @Nullable private RuntimeException shutdownFailure;
    @Nullable private RuntimeException shutdownNowFailure;
    @Nullable private Exception closeFailure;
    @Nullable private Exception awaitFailure;
    private boolean shutdown;

    RecordingBackgroundResource(String name, List<String> callLog) {
      this.name = name;
      this.callLog = callLog;
    }

    RecordingBackgroundResource onShutdownThrow(RuntimeException failure) {
      this.shutdownFailure = failure;
      return this;
    }

    RecordingBackgroundResource onShutdownNowThrow(RuntimeException failure) {
      this.shutdownNowFailure = failure;
      return this;
    }

    RecordingBackgroundResource onCloseThrow(Exception failure) {
      this.closeFailure = failure;
      return this;
    }

    RecordingBackgroundResource onAwaitThrow(InterruptedException failure) {
      this.awaitFailure = failure;
      return this;
    }

    RecordingBackgroundResource onAwaitThrow(RuntimeException failure) {
      this.awaitFailure = failure;
      return this;
    }

    @Override
    public void shutdown() {
      callLog.add(name + ".shutdown");
      shutdown = true;
      if (shutdownFailure != null) {
        throw shutdownFailure;
      }
    }

    @Override
    public boolean isShutdown() {
      return shutdown;
    }

    @Override
    public boolean isTerminated() {
      return shutdown;
    }

    @Override
    public void shutdownNow() {
      callLog.add(name + ".shutdownNow");
      shutdown = true;
      if (shutdownNowFailure != null) {
        throw shutdownNowFailure;
      }
    }

    @Override
    public boolean awaitTermination(long duration, TimeUnit unit) throws InterruptedException {
      callLog.add(name + ".awaitTermination");
      if (awaitFailure instanceof InterruptedException) {
        throw (InterruptedException) awaitFailure;
      }
      if (awaitFailure instanceof RuntimeException) {
        throw (RuntimeException) awaitFailure;
      }
      return true;
    }

    @Override
    public void close() throws Exception {
      callLog.add(name + ".close");
      shutdown = true;
      if (closeFailure != null) {
        throw closeFailure;
      }
    }
  }

  private static final class RecordingTransportChannel extends RecordingBackgroundResource
      implements TransportChannel {
    RecordingTransportChannel(String name, List<String> callLog) {
      super(name, callLog);
    }

    @Override
    public String getTransportName() {
      return "recording";
    }

    @Override
    public ApiCallContext getEmptyCallContext() {
      return GrpcCallContext.createDefault();
    }
  }

  private static final class RecordingExecutorAsBackgroundResource
      extends ExecutorAsBackgroundResource {
    private final String name;
    private final List<String> callLog;

    RecordingExecutorAsBackgroundResource(
        String name, List<String> callLog, ExecutorService executor) {
      super(executor);
      this.name = name;
      this.callLog = callLog;
    }

    @Override
    public void shutdown() {
      callLog.add(name + ".shutdown");
      super.shutdown();
    }

    @Override
    public void shutdownNow() {
      callLog.add(name + ".shutdownNow");
      super.shutdownNow();
    }

    @Override
    public void close() throws Exception {
      callLog.add(name + ".close");
      super.close();
    }
  }

  private static final class RecordingFirestoreStub extends FirestoreStub {
    private final String name;
    private final List<String> callLog;
    @Nullable private RuntimeException shutdownFailure;
    @Nullable private RuntimeException shutdownNowFailure;
    @Nullable private RuntimeException closeFailure;
    private boolean shutdown;

    RecordingFirestoreStub(String name, List<String> callLog) {
      this.name = name;
      this.callLog = callLog;
    }

    RecordingFirestoreStub onShutdownThrow(RuntimeException failure) {
      this.shutdownFailure = failure;
      return this;
    }

    RecordingFirestoreStub onShutdownNowThrow(RuntimeException failure) {
      this.shutdownNowFailure = failure;
      return this;
    }

    RecordingFirestoreStub onCloseThrow(RuntimeException failure) {
      this.closeFailure = failure;
      return this;
    }

    @Override
    public void shutdown() {
      callLog.add(name + ".shutdown");
      shutdown = true;
      if (shutdownFailure != null) {
        throw shutdownFailure;
      }
    }

    @Override
    public boolean isShutdown() {
      return shutdown;
    }

    @Override
    public boolean isTerminated() {
      return shutdown;
    }

    @Override
    public void shutdownNow() {
      callLog.add(name + ".shutdownNow");
      shutdown = true;
      if (shutdownNowFailure != null) {
        throw shutdownNowFailure;
      }
    }

    @Override
    public boolean awaitTermination(long duration, TimeUnit unit) {
      callLog.add(name + ".awaitTermination");
      return true;
    }

    @Override
    public void close() {
      callLog.add(name + ".close");
      shutdown = true;
      if (closeFailure != null) {
        throw closeFailure;
      }
    }
  }

  static class CallableRetryData {
    final RetrySettings retrySettings;
    final Set<Code> retryableCodes;

    CallableRetryData(RetrySettings retrySettings, Set<Code> retryableCodes) {
      this.retrySettings = retrySettings;
      this.retryableCodes = retryableCodes;
    }
  }
}
