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

import com.google.cloud.tools.moduledag.model.MavenCoordinate;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.apache.maven.model.Dependency;
import org.apache.maven.model.Parent;
import org.apache.maven.model.Repository;
import org.apache.maven.model.building.DefaultModelBuilderFactory;
import org.apache.maven.model.building.FileModelSource;
import org.apache.maven.model.building.ModelBuilder;
import org.apache.maven.model.building.ModelCache;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelSource2;
import org.apache.maven.model.profile.ProfileSelector;
import org.apache.maven.model.resolution.ModelResolver;
import org.apache.maven.model.validation.DefaultModelValidator;
import org.apache.maven.model.validation.ModelValidator;

/**
 * Offline Maven model-building plumbing: serves monorepo POMs from disk, stubs external parents and
 * BOMs, disables host-dependent profile activation, and skips external dependency-version
 * validation so imported monorepo BOMs are never discarded when external BOMs are stubbed.
 */
final class OfflineModelResolver implements ModelResolver {
  private final Map<List<String>, Path> pomFileByVersionedCoordinate;

  OfflineModelResolver(Map<List<String>, Path> pomFileByVersionedCoordinate) {
    this.pomFileByVersionedCoordinate = Objects.requireNonNull(pomFileByVersionedCoordinate);
  }

  static List<String> versionedKey(MavenCoordinate coordinate, String version) {
    return Arrays.asList(coordinate.groupId(), coordinate.artifactId(), version);
  }

  static ModelBuilder createOfflineModelBuilder() {
    return new DefaultModelBuilderFactory() {
      @Override
      protected ModelValidator newModelValidator() {
        return new DefaultModelValidator(newModelVersionPropertiesProcessor()) {
          @Override
          protected void validateDependencyVersion(
              ModelProblemCollector problems, Dependency dependency, String prefix) {
            // External BOMs are stubbed offline, so unversioned external dependencies are expected.
          }
        };
      }

      @Override
      protected ProfileSelector newProfileSelector() {
        return (profiles, context, problems) -> Collections.emptyList();
      }
    }.newInstance();
  }

  @Override
  public ModelSource2 resolveModel(String groupId, String artifactId, String version) {
    Path pomFile = pomFileByVersionedCoordinate.get(Arrays.asList(groupId, artifactId, version));
    if (pomFile != null && Files.isRegularFile(pomFile)) {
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

  /** In-memory {@link ModelCache} avoiding repeated parsing of shared parent/BOM POMs. */
  static final class InMemoryModelCache implements ModelCache {
    private final Map<List<String>, Object> entries = new HashMap<>();

    @Override
    public void put(String groupId, String artifactId, String version, String tag, Object data) {
      entries.put(Arrays.asList(groupId, artifactId, version, tag), data);
    }

    @Override
    public Object get(String groupId, String artifactId, String version, String tag) {
      return entries.get(Arrays.asList(groupId, artifactId, version, tag));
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
