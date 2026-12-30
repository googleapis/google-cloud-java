/*
 * Copyright 2015 Google LLC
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

package com.google.cloud.bigquery;

import com.google.api.core.ObsoleteApi;
import com.google.api.gax.retrying.ResultRetryAlgorithm;
import com.google.cloud.ServiceDefaults;
import com.google.cloud.ServiceOptions;
import com.google.cloud.ServiceRpc;
import com.google.cloud.TransportOptions;
import com.google.cloud.bigquery.QueryJobConfiguration.JobCreationMode;
import com.google.cloud.bigquery.spi.BigQueryRpcFactory;
import com.google.cloud.bigquery.spi.v2.HttpBigQueryRpc;
import com.google.cloud.http.HttpTransportOptions;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableSet;
import io.opentelemetry.api.trace.Tracer;
import java.util.Set;

/**
 * Configuration options for creating a {@link BigQuery} client.
 *
 * <p>Retry and timeout configuration for BigQuery REST RPCs has three layers:
 *
 * <ul>
 *   <li>Client-wide defaults on this builder (preferred for most retry configuration): retry
 *       attempts, backoff delays, and total timeout via {@link
 *       Builder#setRetrySettings(com.google.api.gax.retrying.RetrySettings)} (see {@link
 *       ServiceOptions#getDefaultRetrySettings()}), per-attempt HTTP connect and read timeouts via
 *       {@link Builder#setTransportOptions(TransportOptions)} with {@link HttpTransportOptions}
 *       (see {@link #getDefaultHttpTransportOptions()}), and exception retry rules via {@link
 *       Builder#setResultRetryAlgorithm(com.google.api.gax.retrying.ResultRetryAlgorithm)}.
 *   <li>Per-call submission overrides on job creation and initial query submission via {@link
 *       BigQuery.JobOption}, for individual calls on a shared client needing custom bounds or
 *       message rules.
 *   <li>Job completion polling via {@link Job#waitFor(BigQueryRetryConfig,
 *       com.google.cloud.RetryOption...)} ({@link BigQueryRetryConfig} applies to query jobs only).
 * </ul>
 *
 * <p>Interaction rules:
 *
 * <ul>
 *   <li>{@link BigQuery.JobOption#retryOptions(com.google.cloud.RetryOption...)} merges specified
 *       timing fields onto {@link #getRetrySettings()} for that submission call only.
 *   <li>{@link Builder#setResultRetryAlgorithm(com.google.api.gax.retrying.ResultRetryAlgorithm)}
 *       and {@link BigQueryRetryConfig} combine with logical OR. An empty {@link
 *       BigQueryRetryConfig} disables only message-based retries, and a custom {@link
 *       ResultRetryAlgorithm} alone does not disable default rate-limit message retries on
 *       submissions. Under the default handler, HTTP 5xx responses are retried on read, lookup, and
 *       polling RPCs, not job creation or initial query submission.
 *   <li>{@link HttpTransportOptions} caps each HTTP attempt. BigQuery REST RPCs ignore per-attempt
 *       RPC timeout fields on {@link com.google.api.gax.retrying.RetrySettings}, and total timeouts
 *       are checked between attempts without interrupting an in-flight read.
 *   <li>{@link Job#waitFor(BigQueryRetryConfig, com.google.cloud.RetryOption...)} controls outer
 *       polling independently of {@link BigQuery.JobOption}, while inner poll RPCs inherit {@link
 *       #getRetrySettings()}, {@link #getTransportOptions()}, and {@link
 *       #getResultRetryAlgorithm()} (inner {@code jobs.getQueryResults} RPCs also keep default
 *       rate-limit message retries).
 * </ul>
 *
 * <p>For backoff, jitter, and retry bound concepts, see <a
 * href="https://docs.cloud.google.com/java/docs/client-retries">Configure client-side retries</a>
 * (BigQuery REST RPCs use {@link HttpTransportOptions} instead of {@link
 * com.google.api.gax.retrying.RetrySettings} RPC timeouts, and Arrow Storage Read API streams do
 * not inherit these REST settings).
 */
public class BigQueryOptions extends ServiceOptions<BigQuery, BigQueryOptions> {

  private static final String API_SHORT_NAME = "BigQuery";
  private static final int DEFAULT_READ_API_TIME_OUT = 60000;
  private static final String BIGQUERY_SCOPE = "https://www.googleapis.com/auth/bigquery";
  private static final Set<String> SCOPES = ImmutableSet.of(BIGQUERY_SCOPE);
  private static final long serialVersionUID = -2437598817433266048L;
  private final String location;
  // set the option ThrowNotFound when you want to throw the exception when the value not found
  private boolean setThrowNotFound;
  private boolean useInt64Timestamps;
  private DataFormatOptions dataFormatOptions;
  private JobCreationMode defaultJobCreationMode = JobCreationMode.JOB_CREATION_MODE_UNSPECIFIED;
  private boolean enableOpenTelemetryTracing;
  private Tracer openTelemetryTracer;
  private ResultRetryAlgorithm<?> resultRetryAlgorithm;

  public static class DefaultBigQueryFactory implements BigQueryFactory {

    private static final BigQueryFactory INSTANCE = new DefaultBigQueryFactory();

    @Override
    public BigQuery create(BigQueryOptions options) {
      return new BigQueryImpl(options);
    }
  }

  public static class DefaultBigQueryRpcFactory implements BigQueryRpcFactory {

    private static final BigQueryRpcFactory INSTANCE = new DefaultBigQueryRpcFactory();

    @Override
    public ServiceRpc create(BigQueryOptions options) {
      return new HttpBigQueryRpc(options);
    }
  }

  public static class Builder extends ServiceOptions.Builder<BigQuery, BigQueryOptions, Builder> {

    private String location;
    private boolean useInt64Timestamps;
    private DataFormatOptions dataFormatOptions;
    private boolean enableOpenTelemetryTracing;
    private Tracer openTelemetryTracer;
    private ResultRetryAlgorithm<?> resultRetryAlgorithm;

    private Builder() {
      setUseJwtAccessWithScope(false);
    }

    private Builder(BigQueryOptions options) {
      super(options);
    }

    /**
     * Sets the HTTP transport options, including per-attempt connect and read timeouts.
     *
     * <p>BigQuery supports only {@link HttpTransportOptions}. Passing any other {@link
     * TransportOptions} implementation throws {@link IllegalArgumentException}.
     */
    @Override
    public Builder setTransportOptions(TransportOptions transportOptions) {
      if (!(transportOptions instanceof HttpTransportOptions)) {
        throw new IllegalArgumentException(
            "Only http transport is allowed for " + API_SHORT_NAME + ".");
      }
      return super.setTransportOptions(transportOptions);
    }

    public Builder setLocation(String location) {
      this.location = location;
      return this;
    }

    /**
     * This setter is marked as Obsolete. Prefer {@link #setDataFormatOptions(DataFormatOptions)} to
     * set the int64timestamp configuration instead.
     *
     * <p>If useInt64Timestamps value is set in here and via DataFormatOptions, the
     * DataFormatOptions configuration value is used.
     *
     * <p>{@code DataFormatOptions.newBuilder().setUseInt64Timestamp(...).build()}
     */
    @ObsoleteApi("Use setDataFormatOptions(DataFormatOptions) instead")
    public Builder setUseInt64Timestamps(boolean useInt64Timestamps) {
      this.useInt64Timestamps = useInt64Timestamps;
      return this;
    }

    /**
     * Set the format options for the BigQuery data types
     *
     * @param dataFormatOptions Configuration of the formatting options
     */
    public Builder setDataFormatOptions(DataFormatOptions dataFormatOptions) {
      Preconditions.checkNotNull(dataFormatOptions, "DataFormatOptions cannot be null");
      this.dataFormatOptions = dataFormatOptions;
      return this;
    }

    /**
     * Enables OpenTelemetry tracing functionality for this BigQuery instance
     *
     * <p><div class="warning"> Traces may contain sensitive data such as resource names, full URLs,
     * and error messages.
     *
     * <p>Before configuring subscribers or exporters for traces, review the contents of the spans
     * and consult the <a
     * href="https://opentelemetry.io/docs/security/handling-sensitive-data/">OpenTelemetry
     * documentation</a> to set up filters and formatters to prevent leaking sensitive information,
     * depending on your intended use case.
     *
     * <p>See also: <a
     * href="https://opentelemetry.io/docs/concepts/semantic-conventions/">OpenTelemetry Semantic
     * Conventions</a> </div>
     *
     * @param enableOpenTelemetryTracing enables OpenTelemetry tracing if true
     */
    public Builder setEnableOpenTelemetryTracing(boolean enableOpenTelemetryTracing) {
      this.enableOpenTelemetryTracing = enableOpenTelemetryTracing;
      return this;
    }

    /**
     * Sets the OpenTelemetry tracer for this BigQuery instance to be tracer.
     *
     * @param tracer OpenTelemetry tracer to be used
     */
    public Builder setOpenTelemetryTracer(Tracer tracer) {
      this.openTelemetryTracer = tracer;
      return this;
    }

    /**
     * Sets a custom {@link ResultRetryAlgorithm} to determine which exceptions or responses are
     * retried on eligible REST RPCs.
     *
     * <p>If unset, uses BigQuery's default retry handler, which retries transient network
     * exceptions and, on read, lookup, and polling RPCs (not job creation or initial query
     * submission), HTTP 5xx responses (see {@link BigQueryException#isRetryable()}). Supplying a
     * custom algorithm replaces that default.
     */
    public Builder setResultRetryAlgorithm(ResultRetryAlgorithm<?> resultRetryAlgorithm) {
      this.resultRetryAlgorithm = resultRetryAlgorithm;
      return this;
    }

    @Override
    public BigQueryOptions build() {
      return new BigQueryOptions(this);
    }
  }

  private BigQueryOptions(Builder builder) {
    super(BigQueryFactory.class, BigQueryRpcFactory.class, builder, new BigQueryDefaults());
    this.location = builder.location;
    this.useInt64Timestamps = builder.useInt64Timestamps;
    this.enableOpenTelemetryTracing = builder.enableOpenTelemetryTracing;
    this.openTelemetryTracer = builder.openTelemetryTracer;
    if (builder.resultRetryAlgorithm != null) {
      this.resultRetryAlgorithm = builder.resultRetryAlgorithm;
    } else {
      this.resultRetryAlgorithm = BigQueryBaseService.DEFAULT_BIGQUERY_EXCEPTION_HANDLER;
    }

    // If dataFormatOptions is not set, then create a new instance and set it with the
    // useInt64Timestamps configured in BigQueryOptions
    if (builder.dataFormatOptions == null) {
      this.dataFormatOptions =
          DataFormatOptions.newBuilder().useInt64Timestamp(builder.useInt64Timestamps).build();
    } else {
      this.dataFormatOptions = builder.dataFormatOptions;
    }
  }

  private static class BigQueryDefaults implements ServiceDefaults<BigQuery, BigQueryOptions> {

    private static final long serialVersionUID = -4551722608999107711L;

    @Override
    public BigQueryFactory getDefaultServiceFactory() {
      return DefaultBigQueryFactory.INSTANCE;
    }

    @Override
    public BigQueryRpcFactory getDefaultRpcFactory() {
      return DefaultBigQueryRpcFactory.INSTANCE;
    }

    @Override
    public TransportOptions getDefaultTransportOptions() {
      return getDefaultHttpTransportOptions();
    }
  }

  /** Returns the default {@link HttpTransportOptions} with a 60-second read timeout. */
  public static HttpTransportOptions getDefaultHttpTransportOptions() {
    return HttpTransportOptions.newBuilder().setReadTimeout(DEFAULT_READ_API_TIME_OUT).build();
  }

  @Override
  protected Set<String> getScopes() {
    return SCOPES;
  }

  protected HttpBigQueryRpc getBigQueryRpcV2() {
    return (HttpBigQueryRpc) getRpc();
  }

  public String getLocation() {
    return location;
  }

  @Deprecated
  public boolean isQueryPreviewEnabled() {
    return false;
  }

  public void setThrowNotFound(boolean setThrowNotFound) {
    this.setThrowNotFound = setThrowNotFound;
  }

  /**
   * This setter is marked as Obsolete. Prefer {@link
   * BigQueryOptions.Builder#setDataFormatOptions(DataFormatOptions)} to set the int64timestamp
   * configuration instead.
   *
   * <p>If useInt64Timestamps is set via DataFormatOptions, then the value in DataFormatOptions will
   * be used. Otherwise, this value will be passed to DataFormatOptions.
   *
   * <p>Alternative: {@code DataFormatOptions.newBuilder().setUseInt64Timestamp(...).build()}
   */
  @ObsoleteApi("Use Builder#setDataFormatOptions(DataFormatOptions) instead")
  public void setUseInt64Timestamps(boolean useInt64Timestamps) {
    this.useInt64Timestamps = useInt64Timestamps;
    // Because this setter exists outside the Builder, DataFormatOptions needs be rebuilt to
    // account for this setting.
    this.dataFormatOptions =
        dataFormatOptions.toBuilder().useInt64Timestamp(useInt64Timestamps).build();
  }

  @Deprecated
  public void setQueryPreviewEnabled(String queryPreviewEnabled) {}

  public void setDefaultJobCreationMode(JobCreationMode jobCreationMode) {
    this.defaultJobCreationMode = jobCreationMode;
  }

  public boolean getThrowNotFound() {
    return setThrowNotFound;
  }

  /**
   * This getter is marked as Obsolete. Prefer {@link
   * DataFormatOptions.Builder#useInt64Timestamp(boolean)} to set the int64timestamp configuration
   * instead.
   *
   * <p>Warning: DataFormatOptions values have precedence. Use {@link
   * DataFormatOptions#useInt64Timestamp()} to get `useInt64Timestamp` value used by the BigQuery
   * client.
   */
  @ObsoleteApi("Use getDataFormatOptions().isUseInt64Timestamp() instead")
  public boolean getUseInt64Timestamps() {
    return dataFormatOptions.useInt64Timestamp();
  }

  public DataFormatOptions getDataFormatOptions() {
    return dataFormatOptions;
  }

  public JobCreationMode getDefaultJobCreationMode() {
    return defaultJobCreationMode;
  }

  /**
   * Returns whether this BigQuery instance has OpenTelemetry tracing enabled
   *
   * @return true if tracing is enabled, false if not
   */
  public boolean isOpenTelemetryTracingEnabled() {
    return enableOpenTelemetryTracing;
  }

  /**
   * Returns the OpenTelemetry tracer used by this BigQuery instance
   *
   * @return OpenTelemetry tracer object or {@code null} if not set
   */
  public Tracer getOpenTelemetryTracer() {
    return openTelemetryTracer;
  }

  /**
   * Returns the {@link ResultRetryAlgorithm} used on eligible REST RPCs, defaulting to BigQuery's
   * default exception retry handler when unset.
   */
  public ResultRetryAlgorithm<?> getResultRetryAlgorithm() {
    return resultRetryAlgorithm;
  }

  @SuppressWarnings("unchecked")
  @Override
  public Builder toBuilder() {
    return new Builder(this);
  }

  @Override
  public int hashCode() {
    return baseHashCode();
  }

  @Override
  public boolean equals(Object obj) {
    if (!(obj instanceof BigQueryOptions)) {
      return false;
    }
    BigQueryOptions other = (BigQueryOptions) obj;
    return baseEquals(other);
  }

  public static BigQueryOptions getDefaultInstance() {
    return newBuilder().build();
  }

  public static Builder newBuilder() {
    return new Builder();
  }
}
