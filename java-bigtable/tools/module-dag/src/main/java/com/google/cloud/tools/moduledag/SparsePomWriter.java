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

import com.google.cloud.tools.moduledag.model.ModuleDag;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/**
 * Rewrites the root aggregator {@code pom.xml} using DOM so only {@code <project>/<modules>}
 * entries belonging to {@code keepTopLevelDirs} are retained.
 *
 * <p>Writes via a sibling temp file and atomic rename so in-place rewrites are safe.
 */
final class SparsePomWriter {
  private SparsePomWriter() {}

  static void write(Path repoRoot, Path outputPom, Set<Path> keepTopLevelDirs) throws IOException {
    Objects.requireNonNull(repoRoot, "repoRoot");
    Objects.requireNonNull(outputPom, "outputPom");
    Objects.requireNonNull(keepTopLevelDirs, "keepTopLevelDirs");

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

    Document doc = parseXml(rootPom);
    filterTopLevelModules(doc, normalizedKeepDirs);
    byte[] rewrittenBytes = serializeXml(doc);

    Path tempFile = Files.createTempFile(outputParent, ".sparse-pom-", ".tmp");
    try {
      Files.write(tempFile, rewrittenBytes);
      Files.move(tempFile, normalizedOutput, StandardCopyOption.REPLACE_EXISTING);
    } finally {
      Files.deleteIfExists(tempFile);
    }
  }

  private static Document parseXml(Path pomFile) throws IOException {
    try (InputStream input = Files.newInputStream(pomFile)) {
      DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
      factory.setNamespaceAware(true);
      factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
      factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
      return factory.newDocumentBuilder().parse(input);
    } catch (ParserConfigurationException | SAXException e) {
      throw new IOException("Failed to parse root POM XML: " + pomFile, e);
    }
  }

  private static void filterTopLevelModules(Document doc, Set<Path> keepTopLevelDirs) {
    Element project = doc.getDocumentElement();
    if (project == null) {
      return;
    }
    NodeList projectChildren = project.getChildNodes();
    for (int i = 0; i < projectChildren.getLength(); i++) {
      Node child = projectChildren.item(i);
      if (child.getNodeType() != Node.ELEMENT_NODE || !"modules".equals(child.getLocalName())) {
        continue;
      }
      Node moduleNode = child.getFirstChild();
      while (moduleNode != null) {
        Node next = moduleNode.getNextSibling();
        if (moduleNode.getNodeType() == Node.ELEMENT_NODE
            && "module".equals(moduleNode.getLocalName())) {
          String text = moduleNode.getTextContent().trim();
          boolean keep =
              !text.isEmpty()
                  && keepTopLevelDirs.contains(
                      ModuleDag.topLevelDir(ModuleDag.normalizeModuleDir(text)));
          if (!keep) {
            removePrecedingWhitespace(child, moduleNode);
            next = removeTrailingSameLineComment(child, next);
            child.removeChild(moduleNode);
          }
        }
        moduleNode = next;
      }
    }
  }

  private static void removePrecedingWhitespace(Node parent, Node moduleNode) {
    Node prev = moduleNode.getPreviousSibling();
    if (prev != null
        && prev.getNodeType() == Node.TEXT_NODE
        && prev.getTextContent().trim().isEmpty()) {
      parent.removeChild(prev);
    }
  }

  private static Node removeTrailingSameLineComment(Node parent, Node candidate) {
    Node current = candidate;
    while (current != null) {
      if (current.getNodeType() == Node.TEXT_NODE) {
        String text = current.getTextContent();
        if (text.trim().isEmpty() && !text.contains("\n") && !text.contains("\r")) {
          Node after = current.getNextSibling();
          if (after != null && after.getNodeType() == Node.COMMENT_NODE) {
            Node nextAfterComment = after.getNextSibling();
            parent.removeChild(current);
            parent.removeChild(after);
            current = nextAfterComment;
            continue;
          }
        }
        break;
      }
      if (current.getNodeType() == Node.COMMENT_NODE) {
        Node after = current.getNextSibling();
        parent.removeChild(current);
        current = after;
        continue;
      }
      break;
    }
    return current;
  }

  private static byte[] serializeXml(Document doc) throws IOException {
    try {
      TransformerFactory factory = TransformerFactory.newInstance();
      factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
      Transformer transformer = factory.newTransformer();
      transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
      ByteArrayOutputStream output = new ByteArrayOutputStream();
      transformer.transform(new DOMSource(doc), new StreamResult(output));
      return output.toByteArray();
    } catch (TransformerException e) {
      throw new IOException("Failed to serialize sparse POM XML", e);
    }
  }
}
