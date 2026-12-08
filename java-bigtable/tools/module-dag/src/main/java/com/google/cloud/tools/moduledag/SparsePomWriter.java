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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.xml.stream.XMLEventFactory;
import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLEventWriter;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.XMLEvent;

/**
 * Rewrites the root aggregator {@code pom.xml} using StAX so only {@code <project>/<modules>}
 * entries belonging to {@code keepTopLevelDirs} are retained.
 *
 * <p>Buffers the rewritten XML before writing via an atomic sibling temp-file rename, so in-place
 * rewriting ({@code outputPom == <repoRoot>/pom.xml}) is safe and never leaves a truncated file.
 */
final class SparsePomWriter {
  private SparsePomWriter() {}

  static void write(Path repoRoot, Path outputPom, Set<Path> keepTopLevelDirs) throws IOException {
    if (repoRoot == null || outputPom == null || keepTopLevelDirs == null) {
      throw new NullPointerException("repoRoot, outputPom, and keepTopLevelDirs must not be null");
    }
    Set<Path> normalizedKeepDirs = new HashSet<>();
    for (Path dir : keepTopLevelDirs) {
      normalizedKeepDirs.add(ModuleDag.topLevelDir(dir));
    }

    Path rootPom = repoRoot.toAbsolutePath().normalize().resolve("pom.xml");
    Path normalizedOutput = outputPom.toAbsolutePath().normalize();
    Path outputParent = normalizedOutput.getParent();
    if (outputParent == null) {
      throw new IllegalArgumentException(
          "Output POM path must have a parent directory: " + outputPom);
    }
    Files.createDirectories(outputParent);

    byte[] rewrittenBytes = rewriteToBytes(rootPom, normalizedKeepDirs);
    Path tempFile = Files.createTempFile(outputParent, ".sparse-pom-", ".tmp");
    try {
      Files.write(tempFile, rewrittenBytes);
      Files.move(tempFile, normalizedOutput, StandardCopyOption.REPLACE_EXISTING);
    } finally {
      Files.deleteIfExists(tempFile);
    }
  }

  private static byte[] rewriteToBytes(Path rootPom, Set<Path> keepTopLevelDirs)
      throws IOException {
    XMLInputFactory inputFactory = XMLInputFactory.newInstance();
    inputFactory.setProperty(XMLInputFactory.SUPPORT_DTD, Boolean.FALSE);
    inputFactory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, Boolean.FALSE);
    XMLOutputFactory outputFactory = XMLOutputFactory.newInstance();
    XMLEventFactory eventFactory = XMLEventFactory.newInstance();

    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    try (InputStream input = Files.newInputStream(rootPom)) {
      XMLEventReader reader = inputFactory.createXMLEventReader(input, "UTF-8");
      try {
        XMLEventWriter writer = outputFactory.createXMLEventWriter(buffer, "UTF-8");
        try {
          filterRootModules(reader, writer, eventFactory, keepTopLevelDirs);
          writer.flush();
        } finally {
          closeQuietly(writer);
        }
      } finally {
        closeQuietly(reader);
      }
    } catch (XMLStreamException e) {
      throw new IOException("Failed to rewrite root POM XML: " + rootPom, e);
    }
    return buffer.toByteArray();
  }

  private static void filterRootModules(
      XMLEventReader reader,
      XMLEventWriter writer,
      XMLEventFactory eventFactory,
      Set<Path> keepTopLevelDirs)
      throws XMLStreamException {
    List<String> elementPath = new ArrayList<>();
    List<XMLEvent> pendingWhitespace = new ArrayList<>();
    boolean skipTrailingInlineComment = false;

    while (reader.hasNext()) {
      XMLEvent event = reader.nextEvent();

      if (isInsideRootModules(elementPath)) {
        if (skipTrailingInlineComment) {
          if (event.getEventType() == XMLStreamConstants.COMMENT) {
            continue;
          }
          if (event.isCharacters() && event.asCharacters().isWhiteSpace()) {
            String data = event.asCharacters().getData();
            int newlineIndex = findLineBreakIndex(data);
            if (newlineIndex < 0) {
              continue;
            }
            skipTrailingInlineComment = false;
            pendingWhitespace.add(eventFactory.createCharacters(data.substring(newlineIndex)));
            continue;
          }
          skipTrailingInlineComment = false;
        }

        if (event.isCharacters() && event.asCharacters().isWhiteSpace()) {
          pendingWhitespace.add(event);
          continue;
        }
        if (event.isStartElement()
            && "module".equals(event.asStartElement().getName().getLocalPart())) {
          List<XMLEvent> moduleEvents = new ArrayList<>();
          StringBuilder moduleText = new StringBuilder();
          moduleEvents.add(event);
          int depth = 1;
          while (depth > 0 && reader.hasNext()) {
            XMLEvent childEvent = reader.nextEvent();
            moduleEvents.add(childEvent);
            if (childEvent.isStartElement()) {
              depth++;
            } else if (childEvent.isEndElement()) {
              depth--;
            } else if (childEvent.isCharacters()) {
              moduleText.append(childEvent.asCharacters().getData());
            }
          }
          String trimmedModule = moduleText.toString().trim();
          boolean keep =
              !trimmedModule.isEmpty()
                  && keepTopLevelDirs.contains(
                      ModuleDag.topLevelDir(ModuleDag.normalizeModuleDir(trimmedModule)));
          if (keep) {
            flushEvents(writer, pendingWhitespace);
            flushEvents(writer, moduleEvents);
          } else {
            pendingWhitespace.clear();
            skipTrailingInlineComment = true;
          }
          continue;
        }
        flushEvents(writer, pendingWhitespace);
      }

      if (event.isStartElement()) {
        elementPath.add(event.asStartElement().getName().getLocalPart());
      } else if (event.isEndElement() && !elementPath.isEmpty()) {
        elementPath.remove(elementPath.size() - 1);
      }
      writer.add(event);
    }
  }

  private static int findLineBreakIndex(String text) {
    for (int i = 0; i < text.length(); i++) {
      char ch = text.charAt(i);
      if (ch == '\n' || ch == '\r') {
        return i;
      }
    }
    return -1;
  }

  private static boolean isInsideRootModules(List<String> elementPath) {
    return elementPath.size() == 2
        && "project".equals(elementPath.get(0))
        && "modules".equals(elementPath.get(1));
  }

  private static void flushEvents(XMLEventWriter writer, List<XMLEvent> events)
      throws XMLStreamException {
    for (XMLEvent buffered : events) {
      writer.add(buffered);
    }
    events.clear();
  }

  private static void closeQuietly(XMLEventWriter writer) {
    try {
      writer.close();
    } catch (XMLStreamException ignored) {
      // Buffered output already flushed; ignore secondary close failures.
    }
  }

  private static void closeQuietly(XMLEventReader reader) {
    try {
      reader.close();
    } catch (XMLStreamException ignored) {
      // Underlying InputStream is closed by try-with-resources.
    }
  }
}
