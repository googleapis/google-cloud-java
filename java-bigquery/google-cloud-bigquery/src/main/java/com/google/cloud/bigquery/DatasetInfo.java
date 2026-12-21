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

import static com.google.common.base.MoreObjects.firstNonNull;
import static com.google.common.base.Preconditions.checkNotNull;

import com.google.api.client.util.Data;
import com.google.api.services.bigquery.model.Dataset;
import com.google.api.services.bigquery.model.RoutineReference;
import com.google.api.services.bigquery.model.TableReference;
import com.google.common.base.Function;
import com.google.common.base.MoreObjects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import io.opentelemetry.api.common.Attributes;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Google BigQuery Dataset information. A dataset is a grouping mechanism that holds zero or more
 * tables. Access controls can be configured at the dataset level as well as on individual resources
 * such as tables and views.
 *
 * @see <a href="https://docs.cloud.google.com/bigquery/docs/control-access-to-resources-iam">
 *     Control access to resources with IAM</a>
 * @see <a href="https://cloud.google.com/bigquery/docs/managing_jobs_datasets_projects#datasets">
 *     Managing Jobs, Datasets, and Projects</a>
 */
public class DatasetInfo implements Serializable {

  static final Function<Dataset, DatasetInfo> FROM_PB_FUNCTION =
      new Function<Dataset, DatasetInfo>() {
        @Override
        public DatasetInfo apply(Dataset pb) {
          return DatasetInfo.fromPb(pb);
        }
      };
  static final Function<DatasetInfo, Dataset> TO_PB_FUNCTION =
      new Function<DatasetInfo, Dataset>() {
        @Override
        public Dataset apply(DatasetInfo datasetInfo) {
          return datasetInfo.toPb();
        }
      };
  private static final long serialVersionUID = 8469473744160758489L;

  private final DatasetId datasetId;
  private final List<Acl> acl;
  private final Long creationTime;
  private final Long defaultTableLifetime;
  private final String description;
  private final String etag;
  private final String friendlyName;
  private final String generatedId;
  private final Long lastModified;
  private final String location;
  private final String selfLink;
  private final Annotations labels;
  private final EncryptionConfiguration defaultEncryptionConfiguration;
  private final Long defaultPartitionExpirationMs;
  private final String defaultCollation;
  private final ExternalDatasetReference externalDatasetReference;
  private final String storageBillingModel;
  private final Long maxTimeTravelHours;
  private final Annotations resourceTags;
  private final @Nullable Boolean isCaseInsensitive;

  /** A builder for {@code DatasetInfo} objects. */
  public abstract static class Builder {

    /** Sets the dataset identity. */
    public abstract Builder setDatasetId(DatasetId datasetId);

    /**
     * Sets the dataset's access control configuration.
     *
     * @see <a href="https://docs.cloud.google.com/bigquery/docs/access-control">Access Control</a>
     */
    public abstract Builder setAcl(List<Acl> acl);

    abstract Builder setCreationTime(Long creationTime);

    /**
     * Sets the default lifetime of all tables in the dataset, in milliseconds. The minimum value is
     * 3600000 milliseconds (one hour). Once this property is set, all newly-created tables in the
     * dataset will have an expirationTime property set to the creation time plus the value in this
     * property, and changing the value will only affect new tables, not existing ones. When the
     * expirationTime for a given table is reached, that table will be deleted automatically. If a
     * table's expirationTime is modified or removed before the table expires, or if you provide an
     * explicit expirationTime when creating a table, that value takes precedence over the default
     * expiration time indicated by this property. This property is experimental and might be
     * subject to change or removed.
     */
    public abstract Builder setDefaultTableLifetime(Long defaultTableLifetime);

    /** Sets a user-friendly description for the dataset. */
    public abstract Builder setDescription(String description);

    abstract Builder setEtag(String etag);

    /** Sets a user-friendly name for the dataset. */
    public abstract Builder setFriendlyName(String friendlyName);

    abstract Builder setGeneratedId(String generatedId);

    abstract Builder setLastModified(Long lastModified);

    /**
     * Sets the geographic location where the dataset should reside. This property is experimental
     * and might be subject to change or removed.
     *
     * @see <a
     *     href="https://docs.cloud.google.com/bigquery/docs/reference/rest/v2/datasets#Dataset.FIELDS.location">Dataset
     *     Location</a>
     */
    public abstract Builder setLocation(String location);

    abstract Builder setSelfLink(String selfLink);

    public abstract Builder setLabels(Map<String, String> labels);

    /**
     * Optional. Information about the external metadata storage where the dataset is defined.
     * Filled out when the dataset type is EXTERNAL
     */
    public abstract Builder setExternalDatasetReference(
        ExternalDatasetReference externalDatasetReference);

    /**
     * Optional. Storage billing model to be used for all tables in the dataset. Can be set to
     * PHYSICAL. Default is LOGICAL.
     */
    public abstract Builder setStorageBillingModel(String storageBillingModel);

    /**
     * Optional. Defines the time travel window in hours. The value can be from 48 to 168 hours (2
     * to 7 days). The default value is 168 hours if this is not set. The value may be {@code null}.
     */
    public abstract Builder setMaxTimeTravelHours(Long maxTimeTravelHours);

    /**
     * The default encryption key for all tables in the dataset. Once this property is set, all
     * newly-created partitioned tables in the dataset will have encryption key set to this value,
     * unless table creation request (or query) overrides the key.
     */
    public abstract Builder setDefaultEncryptionConfiguration(
        EncryptionConfiguration defaultEncryptionConfiguration);

    /**
     * [Optional] The default partition expiration time for all partitioned tables in the dataset,
     * in milliseconds. Once this property is set, all newly-created partitioned tables in the
     * dataset will has an expirationMs property in the timePartitioning settings set to this value.
     * Changing the value only affect new tables, not existing ones. The storage in a partition will
     * have an expiration time of its partition time plus this value. Setting this property
     * overrides the use of defaultTableExpirationMs for partitioned tables: only one of
     * defaultTableExpirationMs and defaultPartitionExpirationMs will be used for any new
     * partitioned table. If you provide an explicit timePartitioning.expirationMs when creating or
     * updating a partitioned table, that value takes precedence over the default partition
     * expiration time indicated by this property. The value may be {@code null}.
     */
    public abstract Builder setDefaultPartitionExpirationMs(Long defaultPartitionExpirationMs);

    /**
     * Optional. Defines the default collation specification of future tables created in the
     * dataset. If a table is created in this dataset without table-level default collation, then
     * the table inherits the dataset default collation, which is applied to the string fields that
     * do not have explicit collation specified. A change to this field affects only tables created
     * afterwards, and does not alter the existing tables. The following values are supported:
     *
     * <ul>
     *   <li>{@code 'und:ci'}: undetermined locale, case insensitive.
     *   <li>{@code ''}: empty string. Default to case-sensitive behavior.
     * </ul>
     */
    public abstract Builder setDefaultCollation(String defaultCollation);

    /**
     * Optional. The <a href="https://docs.cloud.google.com/bigquery/docs/tags">tags</a> attached to
     * this dataset. Tag keys are globally unique. Tag key is expected to be in the namespaced
     * format, for example "123456789012/environment" where 123456789012 is the ID of the parent
     * organization or project resource for this tag key. Tag value is expected to be the short
     * name, for example "Production".
     *
     * @see <a href="https://docs.cloud.google.com/iam/docs/tags-access-control#definitions">Tag
     *     definitions</a> for more details.
     * @param resourceTags resourceTags or {@code null} for none
     */
    public abstract Builder setResourceTags(Map<String, String> resourceTags);

    /**
     * Optional. Sets whether the dataset and its table names are case-insensitive. By default,
     * BigQuery treats dataset and table names as case-sensitive ({@code false}). This field does
     * not affect routine references.
     *
     * <p>Passing {@code null} clears any value previously set on this builder (so {@link
     * DatasetInfo#getIsCaseInsensitive()} returns {@code null}) and omits the field from requests.
     * With {@link BigQuery#create(DatasetInfo, BigQuery.DatasetOption[])}, omitting the field uses
     * BigQuery's default ({@code false}).
     *
     * <p>With {@link BigQuery#update(DatasetInfo, BigQuery.DatasetOption[])} or {@link
     * com.google.cloud.bigquery.Dataset#update(BigQuery.DatasetOption[])}, omitting it leaves the
     * dataset's existing setting in BigQuery unchanged. Pass {@code false} to explicitly request
     * case-sensitive behavior.
     *
     * @param isCaseInsensitive {@code true} for case-insensitive, {@code false} for case-sensitive,
     *     or {@code null} to clear the value on this builder and omit the field from requests
     * @return this builder
     */
    public abstract Builder setIsCaseInsensitive(@Nullable Boolean isCaseInsensitive);

    /** Creates a {@code DatasetInfo} object. */
    public abstract DatasetInfo build();
  }

  static final class BuilderImpl extends Builder {

    private DatasetId datasetId;
    private List<Acl> acl;
    private Long creationTime;
    private Long defaultTableLifetime;
    private String description;
    private String etag;
    private String friendlyName;
    private String generatedId;
    private Long lastModified;
    private String location;
    private String selfLink;
    private Annotations labels = Annotations.ZERO;
    private EncryptionConfiguration defaultEncryptionConfiguration;
    private Long defaultPartitionExpirationMs;
    private String defaultCollation;
    private ExternalDatasetReference externalDatasetReference;
    private String storageBillingModel;
    private Long maxTimeTravelHours;
    private Annotations resourceTags = Annotations.ZERO;
    private @Nullable Boolean isCaseInsensitive;

    BuilderImpl() {}

    BuilderImpl(DatasetInfo datasetInfo) {
      this.datasetId = datasetInfo.datasetId;
      this.acl = datasetInfo.acl;
      this.creationTime = datasetInfo.creationTime;
      this.defaultTableLifetime = datasetInfo.defaultTableLifetime;
      this.description = datasetInfo.description;
      this.etag = datasetInfo.etag;
      this.friendlyName = datasetInfo.friendlyName;
      this.generatedId = datasetInfo.generatedId;
      this.lastModified = datasetInfo.lastModified;
      this.location = datasetInfo.location;
      this.selfLink = datasetInfo.selfLink;
      this.labels = datasetInfo.labels;
      this.defaultEncryptionConfiguration = datasetInfo.defaultEncryptionConfiguration;
      this.defaultPartitionExpirationMs = datasetInfo.defaultPartitionExpirationMs;
      this.defaultCollation = datasetInfo.defaultCollation;
      this.externalDatasetReference = datasetInfo.externalDatasetReference;
      this.storageBillingModel = datasetInfo.storageBillingModel;
      this.maxTimeTravelHours = datasetInfo.maxTimeTravelHours;
      this.resourceTags = datasetInfo.resourceTags;
      this.isCaseInsensitive = datasetInfo.isCaseInsensitive;
    }

    BuilderImpl(com.google.api.services.bigquery.model.Dataset datasetPb) {
      if (datasetPb.getDatasetReference() != null) {
        this.datasetId = DatasetId.fromPb(datasetPb.getDatasetReference());
      }
      if (datasetPb.getAccess() != null) {
        this.acl =
            Lists.transform(
                datasetPb.getAccess(),
                new Function<Dataset.Access, Acl>() {
                  @Override
                  public Acl apply(Dataset.Access accessPb) {
                    return Acl.fromPb(accessPb);
                  }
                });
      }
      this.creationTime = datasetPb.getCreationTime();
      this.defaultTableLifetime = datasetPb.getDefaultTableExpirationMs();
      this.description = datasetPb.getDescription();
      this.etag = datasetPb.getEtag();
      this.friendlyName = datasetPb.getFriendlyName();
      this.generatedId = datasetPb.getId();
      this.lastModified = datasetPb.getLastModifiedTime();
      this.location = datasetPb.getLocation();
      this.selfLink = datasetPb.getSelfLink();
      this.labels = Annotations.fromPb(datasetPb.getLabels());
      if (datasetPb.getDefaultEncryptionConfiguration() != null) {
        this.defaultEncryptionConfiguration =
            new EncryptionConfiguration.Builder(datasetPb.getDefaultEncryptionConfiguration())
                .build();
      }
      this.defaultPartitionExpirationMs = datasetPb.getDefaultPartitionExpirationMs();
      this.defaultCollation = datasetPb.getDefaultCollation();
      if (datasetPb.getExternalDatasetReference() != null) {
        this.externalDatasetReference =
            ExternalDatasetReference.fromPb(datasetPb.getExternalDatasetReference());
      }
      this.storageBillingModel = datasetPb.getStorageBillingModel();
      this.maxTimeTravelHours = datasetPb.getMaxTimeTravelHours();
      this.resourceTags = Annotations.fromPb(datasetPb.getResourceTags());
      this.isCaseInsensitive = datasetPb.getIsCaseInsensitive();
    }

    @Override
    public Builder setDatasetId(DatasetId datasetId) {
      this.datasetId = checkNotNull(datasetId);
      return this;
    }

    @Override
    public Builder setAcl(List<Acl> acl) {
      this.acl = acl != null ? ImmutableList.copyOf(acl) : null;
      return this;
    }

    @Override
    Builder setCreationTime(Long creationTime) {
      this.creationTime = creationTime;
      return this;
    }

    @Override
    public Builder setDefaultTableLifetime(Long defaultTableLifetime) {
      this.defaultTableLifetime = firstNonNull(defaultTableLifetime, Data.<Long>nullOf(Long.class));
      return this;
    }

    @Override
    public Builder setDescription(String description) {
      this.description = firstNonNull(description, Data.<String>nullOf(String.class));
      return this;
    }

    @Override
    Builder setEtag(String etag) {
      this.etag = etag;
      return this;
    }

    @Override
    public Builder setFriendlyName(String friendlyName) {
      this.friendlyName = firstNonNull(friendlyName, Data.<String>nullOf(String.class));
      return this;
    }

    @Override
    Builder setGeneratedId(String generatedId) {
      this.generatedId = generatedId;
      return this;
    }

    @Override
    Builder setLastModified(Long lastModified) {
      this.lastModified = lastModified;
      return this;
    }

    @Override
    public Builder setLocation(String location) {
      this.location = firstNonNull(location, Data.<String>nullOf(String.class));
      return this;
    }

    @Override
    Builder setSelfLink(String selfLink) {
      this.selfLink = selfLink;
      return this;
    }

    /**
     * Sets the labels applied to this dataset.
     *
     * <p>When used with {@link BigQuery#update(DatasetInfo, DatasetOption...)}, setting {@code
     * labels} to {@code null} removes all labels; otherwise all keys that are mapped to {@code
     * null} values are removed and other keys are updated to their respective values.
     */
    @Override
    public Builder setLabels(Map<String, String> labels) {
      this.labels = Annotations.fromUser(labels);
      return this;
    }

    @Override
    public Builder setDefaultEncryptionConfiguration(
        EncryptionConfiguration defaultEncryptionConfiguration) {
      this.defaultEncryptionConfiguration = defaultEncryptionConfiguration;
      return this;
    }

    @Override
    public Builder setDefaultPartitionExpirationMs(Long defaultPartitionExpirationMs) {
      this.defaultPartitionExpirationMs = defaultPartitionExpirationMs;
      return this;
    }

    @Override
    public Builder setDefaultCollation(String defaultCollation) {
      this.defaultCollation = defaultCollation;
      return this;
    }

    @Override
    public Builder setExternalDatasetReference(ExternalDatasetReference externalDatasetReference) {
      this.externalDatasetReference = externalDatasetReference;
      return this;
    }

    @Override
    public Builder setStorageBillingModel(String storageBillingModel) {
      this.storageBillingModel = storageBillingModel;
      return this;
    }

    @Override
    public Builder setMaxTimeTravelHours(Long maxTimeTravelHours) {
      this.maxTimeTravelHours = maxTimeTravelHours;
      return this;
    }

    @Override
    public Builder setResourceTags(Map<String, String> resourceTags) {
      this.resourceTags = Annotations.fromUser(resourceTags);
      return this;
    }

    @Override
    public Builder setIsCaseInsensitive(@Nullable Boolean isCaseInsensitive) {
      this.isCaseInsensitive = isCaseInsensitive;
      return this;
    }

    @Override
    public DatasetInfo build() {
      return new DatasetInfo(this);
    }
  }

  DatasetInfo(BuilderImpl builder) {
    datasetId = checkNotNull(builder.datasetId);
    acl = builder.acl;
    creationTime = builder.creationTime;
    defaultTableLifetime = builder.defaultTableLifetime;
    description = builder.description;
    etag = builder.etag;
    friendlyName = builder.friendlyName;
    generatedId = builder.generatedId;
    lastModified = builder.lastModified;
    location = builder.location;
    selfLink = builder.selfLink;
    labels = builder.labels;
    defaultEncryptionConfiguration = builder.defaultEncryptionConfiguration;
    defaultPartitionExpirationMs = builder.defaultPartitionExpirationMs;
    defaultCollation = builder.defaultCollation;
    externalDatasetReference = builder.externalDatasetReference;
    storageBillingModel = builder.storageBillingModel;
    maxTimeTravelHours = builder.maxTimeTravelHours;
    resourceTags = builder.resourceTags;
    isCaseInsensitive = builder.isCaseInsensitive;
  }

  /** Returns the dataset identity. */
  public DatasetId getDatasetId() {
    return datasetId;
  }

  /**
   * Returns the dataset's access control configuration.
   *
   * <p>Each {@link Acl} entry is immutable. Calling {@code acls.add(...)} appends a new entry to
   * the dataset's access list; to modify an existing {@link Acl} (for example, to change its {@link
   * Acl.Role} or {@link Acl.Expr} condition), remove the existing entry from the copied list and
   * add a new {@link Acl}.
   *
   * <p>Apply the updated list via {@link BigQuery#update(DatasetInfo, BigQuery.DatasetOption[])}.
   * When reading or updating conditional ACLs ({@link Acl.Expr}), pass {@link
   * BigQuery.DatasetOption#accessPolicyVersion(Integer)} to {@code getDataset} and {@code update}.
   *
   * <p>Append a new ACL entry to a dataset:
   *
   * <pre>{@code
   * Dataset dataset = bigquery.getDataset(DatasetId.of("my_dataset"));
   * List<Acl> beforeAcls = dataset.getAcl();
   *
   * // Make a copy of the ACLs so that they can be modified.
   * ArrayList<Acl> acls = new ArrayList<>(beforeAcls);
   * acls.add(Acl.of(new Acl.User("sample.bigquery.dev@gmail.com"), Acl.Role.READER));
   * Dataset.Builder builder = dataset.toBuilder();
   * builder.setAcl(acls);
   *
   * bigquery.update(builder.build());  // API request.
   * }</pre>
   *
   * @see <a href="https://docs.cloud.google.com/bigquery/docs/access-control">Access Control</a>
   * @see <a href="https://docs.cloud.google.com/bigquery/docs/conditions">Control access with IAM
   *     Conditions</a>
   */
  public List<Acl> getAcl() {
    return acl;
  }

  /** Returns the time when this dataset was created, in milliseconds since the epoch. */
  public Long getCreationTime() {
    return creationTime;
  }

  /**
   * Returns the default lifetime of all tables in the dataset, in milliseconds. Once this property
   * is set, all newly-created tables in the dataset will have an expirationTime property set to the
   * creation time plus the value in this property, and changing the value will only affect new
   * tables, not existing ones. When the expirationTime for a given table is reached, that table
   * will be deleted automatically. If a table's expirationTime is modified or removed before the
   * table expires, or if you provide an explicit expirationTime when creating a table, that value
   * takes precedence over the default expiration time indicated by this property.
   *
   * <p>Update the default table expiration time for a dataset.
   *
   * <pre>{@code
   * Dataset dataset = bigquery.getDataset(DatasetId.of("my_dataset"));
   * Long beforeExpiration = dataset.getDefaultTableLifetime();
   *
   * Long oneDayMilliseconds = 24 * 60 * 60 * 1000L;
   * Dataset.Builder builder = dataset.toBuilder();
   * builder.setDefaultTableLifetime(oneDayMilliseconds);
   * bigquery.update(builder.build());  // API request.
   * }</pre>
   */
  public Long getDefaultTableLifetime() {
    return defaultTableLifetime;
  }

  /** Returns a user-friendly description for the dataset. */
  public String getDescription() {
    return description;
  }

  /** Returns the hash of the dataset resource. */
  public String getEtag() {
    return etag;
  }

  /** Returns a user-friendly name for the dataset. */
  public String getFriendlyName() {
    return friendlyName;
  }

  /** Returns the service-generated id for the dataset. */
  public String getGeneratedId() {
    return generatedId;
  }

  /**
   * Returns the time when this dataset or any of its tables was last modified, in milliseconds
   * since the epoch.
   */
  public Long getLastModified() {
    return lastModified;
  }

  /**
   * Returns the geographic location where the dataset should reside.
   *
   * @see <a href="https://docs.cloud.google.com/bigquery/docs/locations">Dataset Location</a>
   */
  public String getLocation() {
    return location;
  }

  /**
   * Returns an URL that can be used to access the resource again. The returned URL can be used for
   * get or update requests.
   */
  public String getSelfLink() {
    return selfLink;
  }

  /**
   * Return a map for labels applied to the dataset.
   *
   * @see <a href="https://docs.cloud.google.com/bigquery/docs/adding-labels#adding_dataset_labels">
   *     Labeling Datasets</a>
   */
  public Map<String, String> getLabels() {
    return labels.userMap();
  }

  public EncryptionConfiguration getDefaultEncryptionConfiguration() {
    return defaultEncryptionConfiguration;
  }

  public Long getDefaultPartitionExpirationMs() {
    return defaultPartitionExpirationMs;
  }

  public String getDefaultCollation() {
    return defaultCollation;
  }

  public String getStorageBillingModel() {
    return storageBillingModel;
  }

  /**
   * Returns the number of hours that deleted or updated data will be available to be queried for
   * all tables in the dataset.
   */
  public Long getMaxTimeTravelHours() {
    return maxTimeTravelHours;
  }

  /**
   * Optional. The <a href="https://docs.cloud.google.com/bigquery/docs/tags">tags</a> attached to
   * this dataset. Tag keys are globally unique. Tag key is expected to be in the namespaced format,
   * for example "123456789012/environment" where 123456789012 is the ID of the parent organization
   * or project resource for this tag key. Tag value is expected to be the short name, for example
   * "Production".
   *
   * @see <a href="https://docs.cloud.google.com/iam/docs/tags-access-control#definitions">Tag
   *     definitions</a> for more details.
   * @return value or {@code null} for none
   */
  public Map<String, String> getResourceTags() {
    return resourceTags.userMap();
  }

  /**
   * Returns whether the dataset and its table names are case-insensitive. Defaults to {@code false}
   * in BigQuery. This field does not affect routine references.
   *
   * <p>Callers that require this value should fetch the dataset with {@link BigQuery#getDataset}
   * (including {@link BigQuery.DatasetField#IS_CASE_INSENSITIVE} when projecting fields).
   *
   * @return {@code true} if case-insensitive, {@code false} if case-sensitive, or {@code null} if
   *     unset or not returned by the service (for example, when excluded by a field projection or
   *     returned by {@link BigQuery#listDatasets})
   */
  public @Nullable Boolean getIsCaseInsensitive() {
    return isCaseInsensitive;
  }

  /**
   * Returns information about the external metadata storage where the dataset is defined. Filled
   * out when the dataset type is EXTERNAL.
   */
  public ExternalDatasetReference getExternalDatasetReference() {
    return externalDatasetReference;
  }

  /** Returns a builder for the dataset object. */
  public Builder toBuilder() {
    return new BuilderImpl(this);
  }

  @Override
  public String toString() {
    return MoreObjects.toStringHelper(this)
        .add("datasetId", datasetId)
        .add("creationTime", creationTime)
        .add("defaultTableLifetime", defaultTableLifetime)
        .add("description", description)
        .add("etag", etag)
        .add("friendlyName", friendlyName)
        .add("generatedId", generatedId)
        .add("lastModified", lastModified)
        .add("location", location)
        .add("selfLink", selfLink)
        .add("acl", acl)
        .add("labels", labels)
        .add("defaultEncryptionConfiguration", defaultEncryptionConfiguration)
        .add("defaultPartitionExpirationMs", defaultPartitionExpirationMs)
        .add("defaultCollation", defaultCollation)
        .add("externalDatasetReference", externalDatasetReference)
        .add("storageBillingModel", storageBillingModel)
        .add("maxTimeTravelHours", maxTimeTravelHours)
        .add("resourceTags", resourceTags)
        .add("isCaseInsensitive", isCaseInsensitive)
        .toString();
  }

  @Override
  public int hashCode() {
    return Objects.hash(datasetId);
  }

  @Override
  public boolean equals(Object obj) {
    return obj == this
        || obj != null
            && obj.getClass().equals(DatasetInfo.class)
            && Objects.equals(toPb(), ((DatasetInfo) obj).toPb());
  }

  DatasetInfo setProjectId(String projectId) {
    Builder builder = toBuilder();
    builder.setDatasetId(getDatasetId().setProjectId(projectId));
    if (getAcl() != null) {
      List<Acl> acls = Lists.newArrayListWithCapacity(getAcl().size());
      for (Acl acl : getAcl()) {
        if (acl.getEntity().getType() == Acl.Entity.Type.VIEW) {
          Dataset.Access accessPb = acl.toPb();
          TableReference viewReferencePb = accessPb.getView();
          if (viewReferencePb.getProjectId() == null) {
            viewReferencePb.setProjectId(projectId);
          }
          acls.add(Acl.of(new Acl.View(TableId.fromPb(viewReferencePb))));
        } else if (acl.getEntity().getType() == Acl.Entity.Type.ROUTINE) {
          Dataset.Access accessPb = acl.toPb();
          RoutineReference routineReferencePb = accessPb.getRoutine();
          if (routineReferencePb.getProjectId() == null) {
            routineReferencePb.setProjectId(projectId);
          }
          acls.add(Acl.of(new Acl.Routine(RoutineId.fromPb(routineReferencePb))));
        } else {
          acls.add(acl);
        }
      }
      builder.setAcl(acls);
    }
    return builder.build();
  }

  Dataset toPb() {
    Dataset datasetPb = new Dataset();
    datasetPb.setDatasetReference(datasetId.toPb());
    datasetPb.setCreationTime(creationTime);
    datasetPb.setDefaultTableExpirationMs(defaultTableLifetime);
    datasetPb.setDescription(description);
    datasetPb.setEtag(etag);
    datasetPb.setFriendlyName(friendlyName);
    datasetPb.setId(generatedId);
    datasetPb.setLastModifiedTime(lastModified);
    datasetPb.setLocation(location);
    datasetPb.setSelfLink(selfLink);
    if (acl != null) {
      datasetPb.setAccess(
          Lists.transform(
              acl,
              new Function<Acl, Dataset.Access>() {
                @Override
                public Dataset.Access apply(Acl acl) {
                  return acl.toPb();
                }
              }));
    }
    datasetPb.setLabels(labels.toPb());
    if (defaultEncryptionConfiguration != null) {
      datasetPb.setDefaultEncryptionConfiguration(defaultEncryptionConfiguration.toPb());
    }
    if (defaultPartitionExpirationMs != null) {
      datasetPb.setDefaultPartitionExpirationMs(defaultPartitionExpirationMs);
    }
    if (defaultCollation != null) {
      datasetPb.setDefaultCollation(defaultCollation);
    }
    if (externalDatasetReference != null) {
      datasetPb.setExternalDatasetReference(externalDatasetReference.toPb());
    }
    if (storageBillingModel != null) {
      datasetPb.setStorageBillingModel(storageBillingModel);
    }
    if (maxTimeTravelHours != null) {
      datasetPb.setMaxTimeTravelHours(maxTimeTravelHours);
    }
    datasetPb.setResourceTags(resourceTags.toPb());
    if (isCaseInsensitive != null) {
      datasetPb.setIsCaseInsensitive(isCaseInsensitive);
    }
    return datasetPb;
  }

  /** Returns a builder for a {@code DatasetInfo} object given it's identity. */
  public static Builder newBuilder(DatasetId datasetId) {
    return new BuilderImpl().setDatasetId(datasetId);
  }

  /** Returns a builder for a {@code DatasetInfo} object given it's user-defined id. */
  public static Builder newBuilder(String datasetId) {
    return newBuilder(DatasetId.of(datasetId));
  }

  /**
   * Returns a builder for the DatasetInfo object given it's user-defined project and dataset ids.
   */
  public static Builder newBuilder(String projectId, String datasetId) {
    return newBuilder(DatasetId.of(projectId, datasetId));
  }

  /** Returns a {@code DatasetInfo} object given it's identity. */
  public static DatasetInfo of(DatasetId datasetId) {
    return newBuilder(datasetId).build();
  }

  /** Returns a {@code DatasetInfo} object given it's user-defined id. */
  public static DatasetInfo of(String datasetId) {
    return newBuilder(datasetId).build();
  }

  private static String getFieldAsString(Object field) {
    return field == null ? "null" : field.toString();
  }

  protected Attributes getOtelAttributes() {
    return Attributes.builder()
        .putAll(this.getDatasetId().getOtelAttributes())
        .put("bq.dataset.last_modified", getFieldAsString(this.getLastModified()))
        .put("bq.dataset.location", getFieldAsString(this.getLocation()))
        .build();
  }

  static DatasetInfo fromPb(Dataset datasetPb) {
    return new BuilderImpl(datasetPb).build();
  }
}
