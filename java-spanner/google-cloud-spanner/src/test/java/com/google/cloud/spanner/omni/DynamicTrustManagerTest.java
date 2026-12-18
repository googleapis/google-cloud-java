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
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import io.grpc.netty.shaded.io.netty.handler.ssl.util.SelfSignedCertificate;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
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
public class DynamicTrustManagerTest {

  private static X509Certificate ca1;
  private static X509Certificate ca2;
  private static byte[] ca1Bytes;
  private static byte[] ca2Bytes;

  @Rule public TemporaryFolder tempFolder = new TemporaryFolder();

  @BeforeClass
  public static void generateCertificates() throws Exception {
    SelfSignedCertificate generated1 = new SelfSignedCertificate("spanner.ca.1");
    try {
      ca1 = generated1.cert();
      ca1Bytes = Files.readAllBytes(generated1.certificate().toPath());
    } finally {
      generated1.delete();
    }

    SelfSignedCertificate generated2 = new SelfSignedCertificate("spanner.ca.2");
    try {
      ca2 = generated2.cert();
      ca2Bytes = Files.readAllBytes(generated2.certificate().toPath());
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
  public void testDefaultTrustManagerWithNull() throws Exception {
    DynamicTrustManager trustManager = new DynamicTrustManager((File) null);
    X509Certificate[] issuers = trustManager.getAcceptedIssuers();
    assertNotNull(issuers);
    assertTrue(issuers.length > 0);
  }

  @Test
  public void testCustomTrustManagerAndDynamicRotation() throws Exception {
    File caFile = tempFolder.newFile("ca.crt");
    Files.write(caFile.toPath(), ca1Bytes);

    DynamicTrustManager trustManager = new DynamicTrustManager(caFile, 0L);

    X509Certificate[] issuers1 = trustManager.getAcceptedIssuers();
    assertNotNull(issuers1);
    assertEquals(1, issuers1.length);
    assertEquals(ca1.getSubjectDN(), issuers1[0].getSubjectDN());

    // Validating ca1 cert should succeed
    trustManager.checkServerTrusted(new X509Certificate[] {ca1}, "RSA");

    // Validating ca2 cert with ca1 trusted should fail
    assertThrows(
        CertificateException.class,
        () -> trustManager.checkServerTrusted(new X509Certificate[] {ca2}, "RSA"));

    // Rotate CA file on disk to ca2
    writeAndAdvanceLastModified(caFile, ca2Bytes);

    // Now ca2 should be accepted and ca1 should be rejected
    X509Certificate[] issuers2 = trustManager.getAcceptedIssuers();
    assertNotNull(issuers2);
    assertEquals(1, issuers2.length);
    assertEquals(ca2.getSubjectDN(), issuers2[0].getSubjectDN());

    trustManager.checkServerTrusted(new X509Certificate[] {ca2}, "RSA");

    assertThrows(
        CertificateException.class,
        () -> trustManager.checkServerTrusted(new X509Certificate[] {ca1}, "RSA"));
  }

  @Test
  public void testFileCheckThrottling() throws Exception {
    File caFile = tempFolder.newFile("ca-throttle.crt");
    Files.write(caFile.toPath(), ca1Bytes);

    AtomicLong currentTimeNs = new AtomicLong();
    // 60-second check interval
    DynamicTrustManager trustManager = new DynamicTrustManager(caFile, 60000L, currentTimeNs::get);
    X509Certificate[] issuers1 = trustManager.getAcceptedIssuers();
    assertEquals(1, issuers1.length);
    assertEquals(ca1.getSubjectDN(), issuers1[0].getSubjectDN());

    // Rotate CA on disk immediately
    writeAndAdvanceLastModified(caFile, ca2Bytes);

    // Within throttle interval, trust manager should retain previous CA
    currentTimeNs.addAndGet(TimeUnit.SECONDS.toNanos(59L));
    assertEquals(ca1.getSubjectDN(), trustManager.getAcceptedIssuers()[0].getSubjectDN());
    trustManager.checkServerTrusted(new X509Certificate[] {ca1}, "RSA");

    // Once the throttle interval elapses, trust manager should reload ca2
    currentTimeNs.addAndGet(TimeUnit.SECONDS.toNanos(1L));
    assertEquals(ca2.getSubjectDN(), trustManager.getAcceptedIssuers()[0].getSubjectDN());
    trustManager.checkServerTrusted(new X509Certificate[] {ca2}, "RSA");
  }

  @Test
  public void testRotationWithNonZeroCheckInterval() throws Exception {
    File caFile = tempFolder.newFile("ca-nonzero.crt");
    Files.write(caFile.toPath(), ca1Bytes);

    AtomicLong currentTimeNs = new AtomicLong();
    // 50ms check interval
    DynamicTrustManager trustManager = new DynamicTrustManager(caFile, 50L, currentTimeNs::get);
    X509Certificate[] issuers1 = trustManager.getAcceptedIssuers();
    assertEquals(1, issuers1.length);
    assertEquals(ca1.getSubjectDN(), issuers1[0].getSubjectDN());

    // Rotate CA on disk
    writeAndAdvanceLastModified(caFile, ca2Bytes);

    // Just before the check interval elapses, reload should still be throttled.
    currentTimeNs.addAndGet(TimeUnit.MILLISECONDS.toNanos(49L));
    assertEquals(ca1.getSubjectDN(), trustManager.getAcceptedIssuers()[0].getSubjectDN());

    // Once the check interval elapses, reload should pick up ca2.
    currentTimeNs.addAndGet(TimeUnit.MILLISECONDS.toNanos(1L));
    X509Certificate[] issuers2 = trustManager.getAcceptedIssuers();
    assertEquals(1, issuers2.length);
    assertEquals(ca2.getSubjectDN(), issuers2[0].getSubjectDN());
    trustManager.checkServerTrusted(new X509Certificate[] {ca2}, "RSA");
  }

  @Test
  public void testMultipleCAsInFile() throws Exception {
    File caFile = tempFolder.newFile("multi-ca.crt");
    byte[] bundle =
        (new String(ca1Bytes, StandardCharsets.UTF_8)
                + "\n"
                + new String(ca2Bytes, StandardCharsets.UTF_8))
            .getBytes(StandardCharsets.UTF_8);
    Files.write(caFile.toPath(), bundle);

    DynamicTrustManager trustManager = new DynamicTrustManager(caFile);
    X509Certificate[] issuers = trustManager.getAcceptedIssuers();
    assertNotNull(issuers);
    assertEquals(2, issuers.length);

    trustManager.checkServerTrusted(new X509Certificate[] {ca1}, "RSA");
    trustManager.checkServerTrusted(new X509Certificate[] {ca2}, "RSA");
  }

  @Test
  public void testCorruptRotationFallsBackToPrevious() throws Exception {
    File caFile = tempFolder.newFile("ca-fallback.crt");
    Files.write(caFile.toPath(), ca1Bytes);

    DynamicTrustManager trustManager = new DynamicTrustManager(caFile, 0L);
    trustManager.checkServerTrusted(new X509Certificate[] {ca1}, "RSA");

    // Corrupt the file
    writeAndAdvanceLastModified(caFile, "CORRUPT CERT DATA".getBytes(StandardCharsets.UTF_8));

    // Trust manager should retain previous CA
    trustManager.checkServerTrusted(new X509Certificate[] {ca1}, "RSA");
    assertEquals(1, trustManager.getAcceptedIssuers().length);
  }

  @Test
  public void testNonExistentFileFailsInitialization() {
    File nonExistent = new File(tempFolder.getRoot(), "missing-ca.crt");
    assertThrows(RuntimeException.class, () -> new DynamicTrustManager(nonExistent));
  }

  @Test
  public void testConcurrentValidationDuringRotation() throws Exception {
    File caFile = tempFolder.newFile("ca-concurrent.crt");
    Files.write(caFile.toPath(), ca1Bytes);

    DynamicTrustManager trustManager = new DynamicTrustManager(caFile, 0L);

    int threadCount = 16;
    ExecutorService executor = Executors.newFixedThreadPool(threadCount);
    try {
      CountDownLatch startLatch = new CountDownLatch(1);
      CountDownLatch doneLatch = new CountDownLatch(threadCount);
      AtomicInteger errors = new AtomicInteger(0);

      // Rotate file on disk to ca2
      writeAndAdvanceLastModified(caFile, ca2Bytes);

      for (int threadIndex = 0; threadIndex < threadCount; threadIndex++) {
        executor.submit(
            () -> {
              try {
                startLatch.await();
                X509Certificate[] issuers = trustManager.getAcceptedIssuers();
                if (issuers == null || issuers.length == 0) {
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
