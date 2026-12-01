/*
 * Copyright 2026 Google LLC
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

import com.google.cloud.bigquery.Acl;
import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.BigQueryException;
import com.google.cloud.bigquery.Dataset;
import com.google.cloud.bigquery.DatasetId;
import com.google.cloud.bigquery.DatasetInfo;
import com.google.cloud.bigquery.StandardTableDefinition;
import com.google.cloud.bigquery.TableId;
import com.google.cloud.bigquery.TableInfo;
import com.google.cloud.bigquery.exception.BigQueryJdbcException;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Coordinates destination dataset provisioning and lifecycle management for {@code
 * LargeResultDataset} queries.
 */
final class LargeResultDestinations {

  private static final BigQueryJdbcCustomLogger LOG =
      new BigQueryJdbcCustomLogger(LargeResultDestinations.class.getName());

  static final long MIN_DATASET_DEFAULT_TABLE_LIFETIME_MS = 3_600_000L;
  private static final int MAX_CLEANUP_THREADS = 4;
  private static final int MAX_PENDING_CLEANUPS = 1024;
  private static final long CLEANUP_KEEP_ALIVE_SECONDS = 60L;

  static final ExecutorService CLEANUP_EXECUTOR = createCleanupExecutor();

  private static ExecutorService createCleanupExecutor() {
    AtomicInteger threadCounter = new AtomicInteger(1);
    ThreadPoolExecutor executor =
        new ThreadPoolExecutor(
            MAX_CLEANUP_THREADS,
            MAX_CLEANUP_THREADS,
            CLEANUP_KEEP_ALIVE_SECONDS,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(MAX_PENDING_CLEANUPS),
            runnable -> {
              Thread thread =
                  new Thread(
                      runnable, "bq-jdbc-temp-table-cleanup-" + threadCounter.getAndIncrement());
              thread.setDaemon(true);
              return thread;
            },
            (runnable, pool) ->
                LOG.warning(
                    "Temporary destination table cleanup queue is full (%d pending); relying on"
                        + " table expiration.",
                    MAX_PENDING_CLEANUPS));
    executor.allowCoreThreadTimeOut(true);
    return executor;
  }

  // BigQuery's default special-group ACLs added automatically on datasets.insert when no explicit
  // ACL list is supplied.
  private static final Set<Acl.Entity> DEFAULT_DATASET_SPECIAL_GROUPS =
      Collections.unmodifiableSet(
          new HashSet<>(
              Arrays.asList(
                  Acl.Group.ofProjectOwners(),
                  Acl.Group.ofProjectWriters(),
                  Acl.Group.ofProjectReaders())));

  @FunctionalInterface
  interface AbortCheck {
    void check() throws BigQueryJdbcException;
  }

  static final class TempTablePlan {
    static final TempTablePlan NONE = new TempTablePlan(null, false);

    final TableId tempTableId;
    final boolean needsTableExpiration;

    TempTablePlan(TableId tempTableId, boolean needsTableExpiration) {
      this.tempTableId = tempTableId;
      this.needsTableExpiration = needsTableExpiration;
    }
  }

  private final Executor cleanupExecutor;
  private final AtomicBoolean tempTableUpdateForbidden = new AtomicBoolean(false);
  private final AtomicBoolean tempTableDeleteForbidden = new AtomicBoolean(false);

  LargeResultDestinations() {
    this(CLEANUP_EXECUTOR);
  }

  LargeResultDestinations(Executor cleanupExecutor) {
    this.cleanupExecutor = cleanupExecutor;
  }

  void resetForReuse() {
    this.tempTableUpdateForbidden.set(false);
    this.tempTableDeleteForbidden.set(false);
  }

  boolean isTempTableUpdateForbidden() {
    return this.tempTableUpdateForbidden.get();
  }

  boolean isTempTableDeleteForbidden() {
    return this.tempTableDeleteForbidden.get();
  }

  void deleteTempTableAsync(
      BigQuery bigQuery,
      String connectionId,
      TableId tableId,
      boolean applyExpirationFallbackOnFailure,
      long expirationTtlMs) {
    if (bigQuery == null || tableId == null) {
      return;
    }
    if (this.tempTableDeleteForbidden.get()
        && (!applyExpirationFallbackOnFailure || this.tempTableUpdateForbidden.get())) {
      return;
    }
    this.cleanupExecutor.execute(
        () ->
            runTempTableCleanup(
                bigQuery,
                connectionId,
                tableId,
                applyExpirationFallbackOnFailure,
                expirationTtlMs));
  }

  private void runTempTableCleanup(
      BigQuery bigQuery,
      String connectionId,
      TableId tableId,
      boolean applyExpirationFallbackOnFailure,
      long expirationTtlMs) {
    if (connectionId != null) {
      try (BigQueryJdbcMdc.MdcCloseable mdc = BigQueryJdbcMdc.registerInstance(connectionId)) {
        deleteTempTableOnce(bigQuery, tableId, applyExpirationFallbackOnFailure, expirationTtlMs);
      }
      return;
    }
    deleteTempTableOnce(bigQuery, tableId, applyExpirationFallbackOnFailure, expirationTtlMs);
  }

  private void deleteTempTableOnce(
      BigQuery bigQuery,
      TableId tableId,
      boolean applyExpirationFallbackOnFailure,
      long expirationTtlMs) {
    boolean deleted = false;
    if (!this.tempTableDeleteForbidden.get()) {
      try {
        bigQuery.delete(tableId);
        LOG.fine("Deleted temporary destination table %s.", tableId);
        deleted = true;
      } catch (RuntimeException ex) {
        if (isAccessDeniedException(ex)) {
          if (this.tempTableDeleteForbidden.compareAndSet(false, true)) {
            LOG.warning(
                "Permission denied deleting temporary destination table %s; skipping further temp"
                    + " table deletions on this connection: %s",
                tableId, ex.getMessage());
          }
        } else {
          LOG.warning(
              "Failed to delete temporary destination table %s: %s", tableId, ex.getMessage());
        }
      }
    }
    if (!deleted && applyExpirationFallbackOnFailure) {
      applyTempTableExpirationBestEffort(bigQuery, tableId, expirationTtlMs);
    }
  }

  static boolean needsPerTableExpiration(Dataset dataset) {
    if (dataset == null) {
      return true;
    }
    Long datasetDefaultTtlMs = dataset.getDefaultTableLifetime();
    return datasetDefaultTtlMs == null || datasetDefaultTtlMs <= 0;
  }

  void applyTempTableExpirationBestEffort(BigQuery bigQuery, TableId tableId, long ttlMs) {
    if (this.tempTableUpdateForbidden.get()) {
      return;
    }
    long nowMs = System.currentTimeMillis();
    long expirationTimeMs = (Long.MAX_VALUE - nowMs < ttlMs) ? Long.MAX_VALUE : nowMs + ttlMs;
    try {
      TableInfo tableInfo =
          TableInfo.newBuilder(tableId, StandardTableDefinition.newBuilder().build())
              .setExpirationTime(expirationTimeMs)
              .build();
      bigQuery.update(tableInfo);
      LOG.fine(
          "Set expirationTime=%d on temporary destination table %s.", expirationTimeMs, tableId);
    } catch (RuntimeException ex) {
      if (isAccessDeniedException(ex)) {
        if (this.tempTableUpdateForbidden.compareAndSet(false, true)) {
          LOG.warning(
              "Permission denied setting expirationTime on temporary destination table %s;"
                  + " skipping further temp table expiration updates on this connection: %s",
              tableId, ex.getMessage());
        }
      } else {
        LOG.warning(
            "Failed to set expirationTime on temporary destination table %s: %s",
            tableId, ex.getMessage());
      }
    }
  }

  static boolean isAccessDeniedException(RuntimeException ex) {
    if (!(ex instanceof BigQueryException)) {
      return false;
    }
    BigQueryException bqEx = (BigQueryException) ex;
    if (bqEx.getCode() != HttpURLConnection.HTTP_FORBIDDEN) {
      return false;
    }
    String reason =
        bqEx.getReason() != null
            ? bqEx.getReason()
            : (bqEx.getError() != null ? bqEx.getError().getReason() : null);
    return "accessDenied".equalsIgnoreCase(reason);
  }

  private static final class DatasetAclInspection {
    private final List<Acl> nonDefaultGroupAcls;
    private final boolean hasDefaultSpecialGroupAcl;
    private final boolean hasNonDefaultGroupOwner;

    private DatasetAclInspection(
        List<Acl> nonDefaultGroupAcls,
        boolean hasDefaultSpecialGroupAcl,
        boolean hasNonDefaultGroupOwner) {
      this.nonDefaultGroupAcls = nonDefaultGroupAcls;
      this.hasDefaultSpecialGroupAcl = hasDefaultSpecialGroupAcl;
      this.hasNonDefaultGroupOwner = hasNonDefaultGroupOwner;
    }
  }

  boolean ensureDatasetAndCheckNeedsTableExpiration(
      BigQuery bigQuery,
      BigQueryConnection conn,
      String datasetName,
      long configuredExpirationMs,
      AbortCheck abortCheck)
      throws BigQueryJdbcException {
    Dataset dataset;
    try {
      dataset = bigQuery.getDataset(DatasetId.of(datasetName));
    } catch (BigQueryException ex) {
      throw new BigQueryJdbcException("Failed to check destination dataset: " + datasetName, ex);
    }
    if (dataset != null) {
      return needsPerTableExpiration(dataset);
    }
    abortCheck.check();
    return createDatasetAndCheckNeedsTableExpiration(
        bigQuery, conn, datasetName, configuredExpirationMs);
  }

  private boolean createDatasetAndCheckNeedsTableExpiration(
      BigQuery bigQuery, BigQueryConnection conn, String datasetName, long configuredExpirationMs)
      throws BigQueryJdbcException {
    String sanitizedDatasetName = BigQueryConnection.sanitizeForLog(datasetName);
    LOG.info("Auto-creating destination dataset: %s", sanitizedDatasetName);
    long datasetDefaultTableLifetimeMs =
        Math.max(configuredExpirationMs, MIN_DATASET_DEFAULT_TABLE_LIFETIME_MS);
    if (configuredExpirationMs < MIN_DATASET_DEFAULT_TABLE_LIFETIME_MS) {
      LOG.warning(
          "Clamping auto-created dataset %s defaultTableLifetime from %d ms to BigQuery minimum"
              + " %d ms.",
          sanitizedDatasetName, configuredExpirationMs, MIN_DATASET_DEFAULT_TABLE_LIFETIME_MS);
    }

    DatasetInfo.Builder datasetInfoBuilder =
        DatasetInfo.newBuilder(datasetName).setDefaultTableLifetime(datasetDefaultTableLifetimeMs);
    String location = conn.getLocation();
    if (location != null && !location.isEmpty()) {
      datasetInfoBuilder.setLocation(location);
    }
    String ownerEmail = conn.resolveOwnerEmail();
    if (ownerEmail != null) {
      datasetInfoBuilder.setAcl(
          Collections.singletonList(Acl.of(new Acl.User(ownerEmail), Acl.Role.OWNER)));
    }

    Dataset createdDataset;
    try {
      createdDataset = bigQuery.create(datasetInfoBuilder.build());
    } catch (BigQueryException ex) {
      if (isDatasetConflict(ex)) {
        Dataset existingDataset = handleDatasetCreationConflict(bigQuery, datasetName, ownerEmail);
        return needsPerTableExpiration(existingDataset);
      }
      throw new BigQueryJdbcException("Failed to create destination dataset: " + datasetName, ex);
    }

    if (ownerEmail != null) {
      return false;
    }

    try {
      restrictAutoCreatedDatasetAclToCreator(bigQuery, datasetName, createdDataset);
      return false;
    } catch (BigQueryJdbcException ex) {
      deleteEmptyDatasetBestEffort(bigQuery, datasetName);
      throw ex;
    } catch (RuntimeException ex) {
      deleteEmptyDatasetBestEffort(bigQuery, datasetName);
      throw new BigQueryJdbcException(
          "Failed to restrict ACLs on auto-created destination dataset: " + datasetName, ex);
    }
  }

  private Dataset handleDatasetCreationConflict(
      BigQuery bigQuery, String datasetName, String ownerEmail) throws BigQueryJdbcException {
    LOG.fine(
        "Destination dataset %s already exists (concurrent creation race).",
        BigQueryConnection.sanitizeForLog(datasetName));
    Dataset existingDataset;
    try {
      existingDataset = bigQuery.getDataset(DatasetId.of(datasetName));
    } catch (BigQueryException reloadEx) {
      if (ownerEmail == null) {
        throw new BigQueryJdbcException(
            "Failed to verify ACLs on concurrently created destination dataset: " + datasetName,
            reloadEx);
      }
      LOG.fine(
          "Could not reload concurrently created dataset %s: %s",
          BigQueryConnection.sanitizeForLog(datasetName), reloadEx.getMessage());
      return null;
    }
    if (ownerEmail == null) {
      verifyConcurrentlyCreatedDatasetAclRestricted(datasetName, existingDataset);
    }
    return existingDataset;
  }

  private static boolean isDatasetConflict(BigQueryException ex) {
    return ex.getCode() == HttpURLConnection.HTTP_CONFLICT
        || "duplicate".equalsIgnoreCase(ex.getReason());
  }

  private static DatasetAclInspection inspectDatasetAcl(List<Acl> currentAcl) {
    List<Acl> nonDefaultGroupAcls = new ArrayList<>();
    boolean hasDefaultSpecialGroupAcl = false;
    boolean hasNonDefaultGroupOwner = false;
    for (Acl acl : currentAcl) {
      if (DEFAULT_DATASET_SPECIAL_GROUPS.contains(acl.getEntity())) {
        hasDefaultSpecialGroupAcl = true;
      } else {
        nonDefaultGroupAcls.add(acl);
        if (Acl.Role.OWNER.equals(acl.getRole())) {
          hasNonDefaultGroupOwner = true;
        }
      }
    }
    return new DatasetAclInspection(
        nonDefaultGroupAcls, hasDefaultSpecialGroupAcl, hasNonDefaultGroupOwner);
  }

  /**
   * For non-service-account credentials (whose email/principal is not known before {@code
   * datasets.insert}), strips BigQuery's default project-wide special-group ACLs via {@code
   * datasets.patch} before any query job writes to the dataset, failing closed if an explicit
   * creator {@code OWNER} entry cannot be verified.
   */
  private void restrictAutoCreatedDatasetAclToCreator(
      BigQuery bigQuery, String datasetName, Dataset createdDataset) throws BigQueryJdbcException {
    if (createdDataset == null || createdDataset.getAcl() == null) {
      throw new BigQueryJdbcException(
          "Could not verify creator-only ACLs on auto-created destination dataset: " + datasetName);
    }
    DatasetAclInspection inspection = inspectDatasetAcl(createdDataset.getAcl());
    if (!inspection.hasNonDefaultGroupOwner) {
      throw new BigQueryJdbcException(
          "Auto-created destination dataset does not contain a verifiable creator OWNER ACL: "
              + datasetName);
    }
    if (!inspection.hasDefaultSpecialGroupAcl) {
      return;
    }
    try {
      bigQuery.update(
          DatasetInfo.newBuilder(datasetName).setAcl(inspection.nonDefaultGroupAcls).build());
    } catch (BigQueryException ex) {
      throw new BigQueryJdbcException(
          "Failed to restrict ACLs on auto-created destination dataset: " + datasetName, ex);
    }
  }

  /**
   * Fails closed on a {@code 409 Conflict} race for non-service-account credentials without
   * mutating ACLs on a dataset that may have been created by another actor.
   */
  private static void verifyConcurrentlyCreatedDatasetAclRestricted(
      String datasetName, Dataset existingDataset) throws BigQueryJdbcException {
    if (existingDataset == null || existingDataset.getAcl() == null) {
      throw new BigQueryJdbcException(
          "Could not verify ACLs on concurrently created destination dataset: "
              + datasetName
              + ". Pre-create LargeResultDataset with the desired ACLs.");
    }
    DatasetAclInspection inspection = inspectDatasetAcl(existingDataset.getAcl());
    if (inspection.hasDefaultSpecialGroupAcl || !inspection.hasNonDefaultGroupOwner) {
      throw new BigQueryJdbcException(
          "Concurrently created destination dataset does not have verified creator-only ACLs: "
              + datasetName
              + ". Pre-create LargeResultDataset with the desired ACLs.");
    }
  }

  private void deleteEmptyDatasetBestEffort(BigQuery bigQuery, String datasetName) {
    try {
      bigQuery.delete(DatasetId.of(datasetName));
    } catch (RuntimeException ex) {
      LOG.warning(
          "Failed to clean up empty destination dataset %s after ACL restriction failure: %s",
          BigQueryConnection.sanitizeForLog(datasetName), ex.getMessage());
    }
  }
}
