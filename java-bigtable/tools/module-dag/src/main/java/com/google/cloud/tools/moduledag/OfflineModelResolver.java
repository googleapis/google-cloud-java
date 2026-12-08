/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.cloud.tools.moduledag;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.apache.maven.model.Dependency;
import org.apache.maven.model.Parent;
import org.apache.maven.model.Repository;
import org.apache.maven.model.building.FileModelSource;
import org.apache.maven.model.building.ModelCache;
import org.apache.maven.model.building.ModelSource2;
import org.apache.maven.model.resolution.ModelResolver;

/**
 * Offline {@link ModelResolver} that resolves monorepo POMs from disk and serves lightweight empty
 * POM stubs for external artifacts so no network or {@code ~/.m2} access is required.
 */
final class OfflineModelResolver implements ModelResolver {
  private final Map<VersionedCoordinate, Path> pomFileByVersionedCoordinate;

  OfflineModelResolver(Map<VersionedCoordinate, Path> pomFileByVersionedCoordinate) {
    this.pomFileByVersionedCoordinate = Objects.requireNonNull(pomFileByVersionedCoordinate);
  }

  /** Registers an additional resolved versioned coordinate mapping for on-disk monorepo POMs. */
  void register(VersionedCoordinate coordinate, Path pomFile) {
    pomFileByVersionedCoordinate.put(
        Objects.requireNonNull(coordinate, "coordinate"),
        Objects.requireNonNull(pomFile, "pomFile"));
  }

  /** Returns the on-disk monorepo POM matching the exact versioned coordinate, or {@code null}. */
  Path findMonorepoPom(String groupId, String artifactId, String version) {
    if (isInvalidCoordinatePart(groupId) || isInvalidCoordinatePart(artifactId)) {
      return null;
    }
    Path pomFile =
        pomFileByVersionedCoordinate.get(new VersionedCoordinate(groupId, artifactId, version));
    return (pomFile != null && Files.isRegularFile(pomFile)) ? pomFile : null;
  }

  private static boolean isInvalidCoordinatePart(String value) {
    return value == null
        || value.trim().isEmpty()
        || !value.equals(value.trim())
        || value.indexOf(':') >= 0;
  }

  @Override
  public ModelSource2 resolveModel(String groupId, String artifactId, String version) {
    Path pomFile = findMonorepoPom(groupId, artifactId, version);
    if (pomFile != null) {
      return new FileModelSource(pomFile.toFile());
    }
    return new StubModelSource(
        groupId == null ? "" : groupId, artifactId == null ? "" : artifactId, version);
  }

  @Override
  public ModelSource2 resolveModel(Parent parent) {
    return resolveModel(parent.getGroupId(), parent.getArtifactId(), parent.getVersion());
  }

  @Override
  public ModelSource2 resolveModel(Dependency dependency) {
    return resolveModel(
        dependency.getGroupId(), dependency.getArtifactId(), dependency.getVersion());
  }

  @Override
  public void addRepository(Repository repository) {}

  @Override
  public void addRepository(Repository repository, boolean replace) {}

  @Override
  public ModelResolver newCopy() {
    return this;
  }

  /** Immutable Maven coordinate with a resolved version ({@code groupId:artifactId:version}). */
  static final class VersionedCoordinate {
    final MavenCoordinate coordinate;
    final String version;

    VersionedCoordinate(MavenCoordinate coordinate, String version) {
      this.coordinate = Objects.requireNonNull(coordinate, "coordinate");
      this.version = version;
    }

    VersionedCoordinate(String groupId, String artifactId, String version) {
      this(new MavenCoordinate(groupId, artifactId), version);
    }

    @Override
    public boolean equals(Object otherObject) {
      if (this == otherObject) {
        return true;
      }
      if (!(otherObject instanceof VersionedCoordinate)) {
        return false;
      }
      VersionedCoordinate other = (VersionedCoordinate) otherObject;
      return coordinate.equals(other.coordinate) && Objects.equals(version, other.version);
    }

    @Override
    public int hashCode() {
      return Objects.hash(coordinate, version);
    }

    @Override
    public String toString() {
      return coordinate + ":" + version;
    }
  }

  /** In-memory {@link ModelCache} avoiding repeated parsing of shared parent/BOM POMs. */
  static final class InMemoryModelCache implements ModelCache {
    private final Map<CacheKey, Object> entries = new HashMap<>();

    @Override
    public void put(String groupId, String artifactId, String version, String tag, Object data) {
      entries.put(new CacheKey(groupId, artifactId, version, tag), data);
    }

    @Override
    public Object get(String groupId, String artifactId, String version, String tag) {
      return entries.get(new CacheKey(groupId, artifactId, version, tag));
    }

    private static final class CacheKey {
      final String groupId;
      final String artifactId;
      final String version;
      final String tag;

      CacheKey(String groupId, String artifactId, String version, String tag) {
        this.groupId = groupId;
        this.artifactId = artifactId;
        this.version = version;
        this.tag = tag;
      }

      @Override
      public boolean equals(Object otherObject) {
        if (this == otherObject) {
          return true;
        }
        if (!(otherObject instanceof CacheKey)) {
          return false;
        }
        CacheKey other = (CacheKey) otherObject;
        return Objects.equals(groupId, other.groupId)
            && Objects.equals(artifactId, other.artifactId)
            && Objects.equals(version, other.version)
            && Objects.equals(tag, other.tag);
      }

      @Override
      public int hashCode() {
        return Objects.hash(groupId, artifactId, version, tag);
      }
    }
  }

  /** Minimal POM stub implementing {@link ModelSource2} for external parents and BOMs. */
  private static final class StubModelSource implements ModelSource2 {
    private final URI locationUri;
    private final String location;
    private final byte[] bytes;

    StubModelSource(String groupId, String artifactId, String version) {
      String effectiveVersion = (version == null || version.trim().isEmpty()) ? "0" : version;
      this.location = "stub://" + groupId + ":" + artifactId + ":" + effectiveVersion;
      this.locationUri = buildSafeUri(groupId, artifactId, effectiveVersion);
      String xml =
          "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
              + "<project xmlns=\"http://maven.apache.org/POM/4.0.0\">\n"
              + "  <modelVersion>4.0.0</modelVersion>\n"
              + "  <groupId>"
              + escapeXml(groupId)
              + "</groupId>\n"
              + "  <artifactId>"
              + escapeXml(artifactId)
              + "</artifactId>\n"
              + "  <version>"
              + escapeXml(effectiveVersion)
              + "</version>\n"
              + "  <packaging>pom</packaging>\n"
              + "</project>\n";
      this.bytes = xml.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public InputStream getInputStream() {
      return new ByteArrayInputStream(bytes);
    }

    @Override
    public String getLocation() {
      return location;
    }

    @Override
    public ModelSource2 getRelatedSource(String relPath) {
      return null;
    }

    @Override
    public URI getLocationURI() {
      return locationUri;
    }

    private static URI buildSafeUri(String groupId, String artifactId, String version) {
      try {
        return new URI("stub", null, "/" + groupId + "/" + artifactId + "/" + version, null);
      } catch (URISyntaxException e) {
        return URI.create("stub:///invalid");
      }
    }

    private static String escapeXml(String value) {
      return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
  }
}
