/*
 * Copyright 2026 Google LLC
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

package com.google.cloud.spanner.omni;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import io.grpc.netty.shaded.io.netty.handler.ssl.util.SelfSignedCertificate;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class DynamicKeyManagerTest {

  private static X509Certificate certificate1;
  private static PrivateKey certificate1Key;
  private static byte[] certificate1Bytes;
  private static byte[] privateKey1Bytes;
  private static X509Certificate certificate2;
  private static byte[] certificate2Bytes;
  private static byte[] privateKey2Bytes;

  @Rule public TemporaryFolder tempFolder = new TemporaryFolder();

  @BeforeClass
  public static void generateCertificates() throws Exception {
    SelfSignedCertificate generated1 = new SelfSignedCertificate("spanner.test.1");
    try {
      certificate1 = generated1.cert();
      certificate1Key = generated1.key();
      certificate1Bytes = Files.readAllBytes(generated1.certificate().toPath());
      privateKey1Bytes = Files.readAllBytes(generated1.privateKey().toPath());
    } finally {
      generated1.delete();
    }

    SelfSignedCertificate generated2 = new SelfSignedCertificate("spanner.test.2");
    try {
      certificate2 = generated2.cert();
      certificate2Bytes = Files.readAllBytes(generated2.certificate().toPath());
      privateKey2Bytes = Files.readAllBytes(generated2.privateKey().toPath());
    } finally {
      generated2.delete();
    }
  }

  private static void writeAndAdvanceLastModified(File file, byte[] content) throws IOException {
    long previousLastModified = file.lastModified();
    Files.write(file.toPath(), content);
    long updatedLastModified = Math.max(previousLastModified, file.lastModified()) + 2000L;
    assertTrue(file.setLastModified(updatedLastModified));
  }

  @Test
  public void testInitialLoadAndDynamicRotation() throws Exception {
    File certFile = tempFolder.newFile("client.crt");
    File keyFile = tempFolder.newFile("client.key");

    Files.write(certFile.toPath(), certificate1Bytes);
    Files.write(keyFile.toPath(), privateKey1Bytes);

    DynamicKeyManager keyManager = new DynamicKeyManager(certFile, keyFile, 0L);

    String alias1 = keyManager.chooseClientAlias(new String[] {"RSA"}, null, null);
    assertNotNull(alias1);
    assertEquals(alias1, keyManager.chooseEngineClientAlias(new String[] {"RSA"}, null, null));

    X509Certificate[] chain1 = keyManager.getCertificateChain(alias1);
    assertNotNull(chain1);
    assertEquals(1, chain1.length);
    assertEquals(certificate1.getSubjectDN(), chain1[0].getSubjectDN());

    PrivateKey privateKey1 = keyManager.getPrivateKey(alias1);
    assertNotNull(privateKey1);
    assertEquals(certificate1Key.getAlgorithm(), privateKey1.getAlgorithm());

    String[] aliases1 = keyManager.getClientAliases("RSA", null);
    assertNotNull(aliases1);
    assertEquals(1, aliases1.length);
    assertEquals(alias1, aliases1[0]);

    writeAndAdvanceLastModified(certFile, certificate2Bytes);
    writeAndAdvanceLastModified(keyFile, privateKey2Bytes);

    String alias2 = keyManager.chooseClientAlias(new String[] {"RSA"}, null, null);
    assertNotNull(alias2);

    X509Certificate[] chain2 = keyManager.getCertificateChain(alias2);
    assertNotNull(chain2);
    assertEquals(certificate2.getSubjectDN(), chain2[0].getSubjectDN());

    PrivateKey privateKey2 = keyManager.getPrivateKey(alias2);
    assertNotNull(privateKey2);
  }

  @Test
  public void testDeterministicAliasEviction() throws Exception {
    File certFile = tempFolder.newFile("client-eviction.crt");
    File keyFile = tempFolder.newFile("client-eviction.key");

    Files.write(certFile.toPath(), certificate1Bytes);
    Files.write(keyFile.toPath(), privateKey1Bytes);

    DynamicKeyManager keyManager = new DynamicKeyManager(certFile, keyFile, 0L);
    String firstAlias = keyManager.chooseClientAlias(new String[] {"RSA"}, null, null);
    assertEquals("client-1", firstAlias);
    assertNotNull(keyManager.getCertificateChain(firstAlias));

    // Trigger 14 rotations (versions 2 through 15) with strictly increasing timestamps.
    long baseLastModified = Math.max(certFile.lastModified(), keyFile.lastModified());
    for (int iteration = 2; iteration <= 15; iteration++) {
      long nextLastModified = baseLastModified + iteration * 2000L;
      assertTrue(certFile.setLastModified(nextLastModified));
      assertTrue(keyFile.setLastModified(nextLastModified));
      assertEquals(
          "client-" + iteration, keyManager.chooseClientAlias(new String[] {"RSA"}, null, null));
    }

    String latestAlias = keyManager.chooseClientAlias(new String[] {"RSA"}, null, null);
    assertEquals("client-15", latestAlias);
    assertNotNull(keyManager.getCertificateChain(latestAlias));

    // Oldest alias "client-1" should have been evicted (oldest kept is 15 - 10 = 5)
    assertNull(keyManager.getCertificateChain("client-1"));
    assertNull(keyManager.getPrivateKey("client-1"));
    assertNull(keyManager.getCertificateChain("client-4"));
    assertNull(keyManager.getPrivateKey("client-4"));
    assertNotNull(keyManager.getCertificateChain("client-5"));
    assertTrue(keyManager.getCertificateChain("client-5").length > 0);
    assertNotNull(keyManager.getPrivateKey("client-5"));
    assertNotNull(keyManager.getCertificateChain("client-15"));
    assertTrue(keyManager.getCertificateChain("client-15").length > 0);
    assertNotNull(keyManager.getPrivateKey("client-15"));
  }

  @Test
  public void testRotationWithNonZeroCheckInterval() throws Exception {
    File certFile = tempFolder.newFile("client-nonzero.crt");
    File keyFile = tempFolder.newFile("client-nonzero.key");

    Files.write(certFile.toPath(), certificate1Bytes);
    Files.write(keyFile.toPath(), privateKey1Bytes);

    AtomicLong currentTimeNs = new AtomicLong();
    // 50ms check interval
    DynamicKeyManager keyManager =
        new DynamicKeyManager(certFile, keyFile, 50L, currentTimeNs::get);
    String alias1 = keyManager.chooseClientAlias(new String[] {"RSA"}, null, null);
    assertEquals(
        certificate1.getSubjectDN(), keyManager.getCertificateChain(alias1)[0].getSubjectDN());

    writeAndAdvanceLastModified(certFile, certificate2Bytes);
    writeAndAdvanceLastModified(keyFile, privateKey2Bytes);

    // Just before the check interval elapses, reload should still be throttled.
    currentTimeNs.addAndGet(TimeUnit.MILLISECONDS.toNanos(49L));
    assertEquals(alias1, keyManager.chooseClientAlias(new String[] {"RSA"}, null, null));

    // Once the check interval elapses, reload should pick up certificate2.
    currentTimeNs.addAndGet(TimeUnit.MILLISECONDS.toNanos(1L));
    String alias2 = keyManager.chooseClientAlias(new String[] {"RSA"}, null, null);
    assertEquals(
        certificate2.getSubjectDN(), keyManager.getCertificateChain(alias2)[0].getSubjectDN());
  }

  @Test
  public void testFileCheckThrottling() throws Exception {
    File certFile = tempFolder.newFile("client-throttle.crt");
    File keyFile = tempFolder.newFile("client-throttle.key");

    Files.write(certFile.toPath(), certificate1Bytes);
    Files.write(keyFile.toPath(), privateKey1Bytes);

    AtomicLong currentTimeNs = new AtomicLong();
    // 60-second check interval
    DynamicKeyManager keyManager =
        new DynamicKeyManager(certFile, keyFile, 60000L, currentTimeNs::get);
    String alias1 = keyManager.chooseClientAlias(new String[] {"RSA"}, null, null);
    assertEquals(
        certificate1.getSubjectDN(), keyManager.getCertificateChain(alias1)[0].getSubjectDN());

    // Rotate files immediately on disk
    writeAndAdvanceLastModified(certFile, certificate2Bytes);
    writeAndAdvanceLastModified(keyFile, privateKey2Bytes);

    // Within the throttle interval, the manager should retain and return previous certificate
    currentTimeNs.addAndGet(TimeUnit.SECONDS.toNanos(59L));
    String aliasThrottled = keyManager.chooseClientAlias(new String[] {"RSA"}, null, null);
    assertEquals(alias1, aliasThrottled);
    assertEquals(
        certificate1.getSubjectDN(),
        keyManager.getCertificateChain(aliasThrottled)[0].getSubjectDN());

    // Once the throttle interval elapses, the manager should reload certificate2
    currentTimeNs.addAndGet(TimeUnit.SECONDS.toNanos(1L));
    String aliasAfterInterval = keyManager.chooseClientAlias(new String[] {"RSA"}, null, null);
    assertEquals(
        certificate2.getSubjectDN(),
        keyManager.getCertificateChain(aliasAfterInterval)[0].getSubjectDN());
  }

  @Test
  public void testCorruptRotationFallsBackToPrevious() throws Exception {
    File certFile = tempFolder.newFile("client-fallback.crt");
    File keyFile = tempFolder.newFile("client-fallback.key");

    Files.write(certFile.toPath(), certificate1Bytes);
    Files.write(keyFile.toPath(), privateKey1Bytes);

    DynamicKeyManager keyManager = new DynamicKeyManager(certFile, keyFile, 0L);
    String aliasBefore = keyManager.chooseClientAlias(new String[] {"RSA"}, null, null);
    assertNotNull(aliasBefore);

    // Overwrite certFile with corrupt bytes
    writeAndAdvanceLastModified(
        certFile, "NOT A CERTIFICATE CONTENT".getBytes(StandardCharsets.UTF_8));

    // DynamicKeyManager should catch reload error and retain previous material
    String aliasAfter = keyManager.chooseClientAlias(new String[] {"RSA"}, null, null);
    assertEquals(aliasBefore, aliasAfter);
    assertNotNull(keyManager.getCertificateChain(aliasAfter));
    assertNotNull(keyManager.getPrivateKey(aliasAfter));
  }

  @Test
  public void testPkcs1KeyThrowsIllegalArgumentException() throws Exception {
    File certFile = tempFolder.newFile("client-pkcs1.crt");
    File keyFile = tempFolder.newFile("client-pkcs1.key");

    Files.write(certFile.toPath(), certificate1Bytes);
    Files.write(
        keyFile.toPath(),
        ("-----BEGIN RSA PRIVATE KEY-----\n"
                + "MIIEowIBAAKCAQEA0Y3...\n"
                + "-----END RSA PRIVATE KEY-----\n")
            .getBytes(StandardCharsets.UTF_8));

    IllegalArgumentException exception =
        assertThrows(
            IllegalArgumentException.class, () -> new DynamicKeyManager(certFile, keyFile));
    assertTrue(exception.getMessage().contains("PKCS#1 private keys are not supported"));
    assertTrue(exception.getMessage().contains("openssl pkcs8"));
  }

  @Test
  public void testNonExistentFileFailsInitialization() {
    File nonExistentCert = new File(tempFolder.getRoot(), "missing.crt");
    File nonExistentKey = new File(tempFolder.getRoot(), "missing.key");

    assertThrows(
        RuntimeException.class, () -> new DynamicKeyManager(nonExistentCert, nonExistentKey));
  }

  @Test
  public void testServerAliasesReturnNull() throws Exception {
    File certFile = tempFolder.newFile("server-test.crt");
    File keyFile = tempFolder.newFile("server-test.key");

    Files.write(certFile.toPath(), certificate1Bytes);
    Files.write(keyFile.toPath(), privateKey1Bytes);

    DynamicKeyManager keyManager = new DynamicKeyManager(certFile, keyFile);
    assertNull(keyManager.getServerAliases("RSA", null));
    assertNull(keyManager.chooseServerAlias("RSA", null, null));
    assertNull(keyManager.chooseEngineServerAlias("RSA", null, null));
  }

  @Test
  public void testMismatchedCertificateAndKeyFailsInitialization() throws Exception {
    File certFile = tempFolder.newFile("mismatched-init.crt");
    File keyFile = tempFolder.newFile("mismatched-init.key");

    // Pair cert from certificate1 with key from certificate2
    Files.write(certFile.toPath(), certificate1Bytes);
    Files.write(keyFile.toPath(), privateKey2Bytes);

    RuntimeException exception =
        assertThrows(RuntimeException.class, () -> new DynamicKeyManager(certFile, keyFile));
    assertTrue(
        exception
            .getCause()
            .getMessage()
            .contains("Private key does not match the certificate public key"));
  }

  @Test
  public void testMismatchedRotationFallsBackToPrevious() throws Exception {
    File certFile = tempFolder.newFile("mismatched-rotate.crt");
    File keyFile = tempFolder.newFile("mismatched-rotate.key");

    Files.write(certFile.toPath(), certificate1Bytes);
    Files.write(keyFile.toPath(), privateKey1Bytes);

    DynamicKeyManager keyManager = new DynamicKeyManager(certFile, keyFile, 0L);
    String alias1 = keyManager.chooseClientAlias(new String[] {"RSA"}, null, null);
    assertEquals(
        certificate1.getSubjectDN(), keyManager.getCertificateChain(alias1)[0].getSubjectDN());

    // Rotate only cert file (e.g., intermediate state during rotation)
    writeAndAdvanceLastModified(certFile, certificate2Bytes);

    // Key manager should detect mismatch and retain certificate1 credentials
    String aliasAfter = keyManager.chooseClientAlias(new String[] {"RSA"}, null, null);
    assertEquals(
        certificate1.getSubjectDN(), keyManager.getCertificateChain(aliasAfter)[0].getSubjectDN());
  }

  @Test
  public void testBinaryDerKeySupported() throws Exception {
    File certFile = tempFolder.newFile("client-der.crt");
    File keyFile = tempFolder.newFile("client-der.key");

    Files.write(certFile.toPath(), certificate1Bytes);
    Files.write(keyFile.toPath(), certificate1Key.getEncoded());

    DynamicKeyManager keyManager = new DynamicKeyManager(certFile, keyFile);
    String alias = keyManager.chooseClientAlias(new String[] {"RSA"}, null, null);
    assertNotNull(alias);
    assertNotNull(keyManager.getCertificateChain(alias));
    assertNotNull(keyManager.getPrivateKey(alias));
  }

  @Test
  public void testHeaderlessBase64KeySupported() throws Exception {
    File certFile = tempFolder.newFile("client-b64.crt");
    File keyFile = tempFolder.newFile("client-b64.key");

    Files.write(certFile.toPath(), certificate1Bytes);
    String base64Key = Base64.getEncoder().encodeToString(certificate1Key.getEncoded());
    Files.write(keyFile.toPath(), base64Key.getBytes(StandardCharsets.UTF_8));

    DynamicKeyManager keyManager = new DynamicKeyManager(certFile, keyFile);
    String alias = keyManager.chooseClientAlias(new String[] {"RSA"}, null, null);
    assertNotNull(alias);
    assertNotNull(keyManager.getCertificateChain(alias));
    assertNotNull(keyManager.getPrivateKey(alias));
  }

  @Test
  public void testConcurrentHandshakesDuringRotation() throws Exception {
    File certFile = tempFolder.newFile("client-concurrent.crt");
    File keyFile = tempFolder.newFile("client-concurrent.key");

    Files.write(certFile.toPath(), certificate1Bytes);
    Files.write(keyFile.toPath(), privateKey1Bytes);

    DynamicKeyManager keyManager = new DynamicKeyManager(certFile, keyFile, 0L);

    int threadCount = 16;
    ExecutorService executor = Executors.newFixedThreadPool(threadCount);
    try {
      CountDownLatch startLatch = new CountDownLatch(1);
      CountDownLatch doneLatch = new CountDownLatch(threadCount);
      AtomicInteger errors = new AtomicInteger(0);

      // Rotate file on disk
      writeAndAdvanceLastModified(certFile, certificate2Bytes);
      writeAndAdvanceLastModified(keyFile, privateKey2Bytes);

      for (int threadIndex = 0; threadIndex < threadCount; threadIndex++) {
        executor.submit(
            () -> {
              try {
                startLatch.await();
                String alias = keyManager.chooseClientAlias(new String[] {"RSA"}, null, null);
                if (alias == null) {
                  errors.incrementAndGet();
                  return;
                }
                X509Certificate[] chain = keyManager.getCertificateChain(alias);
                PrivateKey key = keyManager.getPrivateKey(alias);
                if (chain == null || chain.length == 0 || key == null) {
                  errors.incrementAndGet();
                }
              } catch (Exception e) {
                errors.incrementAndGet();
              } finally {
                doneLatch.countDown();
              }
            });
      }

      startLatch.countDown();
      assertTrue(doneLatch.await(10, TimeUnit.SECONDS));
      assertEquals(0, errors.get());
    } finally {
      executor.shutdownNow();
      try {
        executor.awaitTermination(5, TimeUnit.SECONDS);
      } catch (InterruptedException interruptedException) {
        Thread.currentThread().interrupt();
      }
    }
  }
}
