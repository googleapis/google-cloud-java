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

package com.google.cloud.spanner;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.api.core.ApiFuture;
import com.google.api.core.SettableApiFuture;
import com.google.cloud.spanner.AbstractResultSet.CloseableIterator;
import com.google.spanner.v1.PartialResultSet;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class StreamingUtilTest {

  @Test
  public void testInitiateStreamingOnStreamingResultSet() {
    StreamingResultSet streamingResultSet = mock(StreamingResultSet.class);
    AsyncResultSet.StreamMessageListener listener =
        mock(AsyncResultSet.StreamMessageListener.class);
    when(streamingResultSet.initiateStreaming(listener)).thenReturn(true);

    assertTrue(StreamingUtil.initiateStreaming(streamingResultSet, listener));
    verify(streamingResultSet).initiateStreaming(listener);
  }

  @Test
  public void testInitiateStreamingOnNonStreamingResultSetReturnsFalse() {
    ResultSet nonStreamingResultSet = mock(ResultSet.class);
    AsyncResultSet.StreamMessageListener listener =
        mock(AsyncResultSet.StreamMessageListener.class);

    assertFalse(StreamingUtil.initiateStreaming(nonStreamingResultSet, listener));
  }

  @Test
  public void testIsDataAvailableOnStreamingResultSet() {
    StreamingResultSet streamingResultSet = mock(StreamingResultSet.class);
    when(streamingResultSet.isDataAvailable()).thenReturn(false, true);

    assertFalse(StreamingUtil.isDataAvailable(streamingResultSet));
    assertTrue(StreamingUtil.isDataAvailable(streamingResultSet));
  }

  @Test
  public void testDefaultIsDataAvailableOnStreamingResultSet() {
    StreamingResultSet streamingResultSet = mock(StreamingResultSet.class, CALLS_REAL_METHODS);
    assertTrue(streamingResultSet.isDataAvailable());
  }

  @Test
  public void testIsDataAvailableOnNonStreamingResultSetReturnsTrue() {
    ResultSet nonStreamingResultSet = mock(ResultSet.class);
    assertTrue(StreamingUtil.isDataAvailable(nonStreamingResultSet));
  }

  @Test
  public void testIsDataAvailableOnNestedForwardingResultSet() {
    StreamingResultSet underlyingStreamingResultSet = mock(StreamingResultSet.class);
    try (ForwardingResultSet innerForwarder =
            new ForwardingResultSet(underlyingStreamingResultSet);
        ForwardingResultSet outerForwarder = new ForwardingResultSet(innerForwarder)) {
      when(underlyingStreamingResultSet.isDataAvailable()).thenReturn(false);
      assertFalse(StreamingUtil.isDataAvailable(outerForwarder));

      when(underlyingStreamingResultSet.isDataAvailable()).thenReturn(true);
      assertTrue(StreamingUtil.isDataAvailable(outerForwarder));
    }
  }

  @Test
  public void testInitiateStreamingOnForwardingResultSet() {
    StreamingResultSet underlyingStreamingResultSet = mock(StreamingResultSet.class);
    AsyncResultSet.StreamMessageListener listener =
        mock(AsyncResultSet.StreamMessageListener.class);
    try (ForwardingResultSet forwarder = new ForwardingResultSet(underlyingStreamingResultSet)) {
      when(underlyingStreamingResultSet.initiateStreaming(listener)).thenReturn(true);
      assertTrue(StreamingUtil.initiateStreaming(forwarder, listener));
      verify(underlyingStreamingResultSet).initiateStreaming(listener);
    }
  }

  @Test
  public void testIsDataAvailableOnForwardingResultSetSubclassOverridingIsDataAvailable() {
    ResultSet nonStreamingDelegate = mock(ResultSet.class);
    try (ForwardingResultSet customForwarder =
        new ForwardingResultSet(nonStreamingDelegate) {
          @Override
          public boolean isDataAvailable() {
            return false;
          }
        }) {
      assertFalse(StreamingUtil.isDataAvailable(customForwarder));
    }
  }

  @Test
  public void testIsDataAvailableWithNullResultSetThrows() {
    assertThrows(NullPointerException.class, () -> StreamingUtil.isDataAvailable(null));
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testInitiateStreamingAsyncOnGrpcResultSetDelegatesAsync() {
    CloseableIterator<PartialResultSet> iterator = mock(CloseableIterator.class);
    AsyncResultSet.StreamMessageListener listener = (chunk, full) -> {};
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
    SettableApiFuture<Boolean> expectedFuture = SettableApiFuture.create();
    when(iterator.initiateStreamingAsync(listener, scheduler)).thenReturn(expectedFuture);

    try (GrpcResultSet grpcResultSet =
        new GrpcResultSet(iterator, mock(AbstractResultSet.Listener.class))) {
      ApiFuture<Boolean> actualFuture =
          StreamingUtil.initiateStreamingAsync(grpcResultSet, listener, scheduler);
      assertSame(expectedFuture, actualFuture);
      verify(iterator).initiateStreamingAsync(listener, scheduler);
      verify(iterator, never()).initiateStreaming(listener);
    }
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testInitiateStreamingAsyncUnwrapsForwardingResultSetToGrpcResultSet() {
    CloseableIterator<PartialResultSet> iterator = mock(CloseableIterator.class);
    AsyncResultSet.StreamMessageListener listener = (chunk, full) -> {};
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
    SettableApiFuture<Boolean> expectedFuture = SettableApiFuture.create();
    when(iterator.initiateStreamingAsync(listener, scheduler)).thenReturn(expectedFuture);

    try (GrpcResultSet grpcResultSet =
            new GrpcResultSet(iterator, mock(AbstractResultSet.Listener.class));
        ForwardingResultSet innerForwarder = new ForwardingResultSet(grpcResultSet);
        ForwardingResultSet outerForwarder = new ForwardingResultSet(innerForwarder)) {
      ApiFuture<Boolean> actualFuture =
          StreamingUtil.initiateStreamingAsync(outerForwarder, listener, scheduler);
      assertSame(expectedFuture, actualFuture);
      verify(iterator).initiateStreamingAsync(listener, scheduler);
    }
  }

  @Test
  public void testInitiateStreamingAsyncFallsBackToStreamingResultSet() throws Exception {
    StreamingResultSet streamingResultSet = mock(StreamingResultSet.class);
    AsyncResultSet.StreamMessageListener listener = (chunk, full) -> {};
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
    when(streamingResultSet.initiateStreaming(listener)).thenReturn(true);

    ApiFuture<Boolean> future =
        StreamingUtil.initiateStreamingAsync(streamingResultSet, listener, scheduler);
    assertTrue(future.isDone());
    assertTrue(future.get(1, TimeUnit.SECONDS));
    verify(streamingResultSet).initiateStreaming(listener);
  }

  @Test
  public void
      testInitiateStreamingAsyncOnCustomForwardingResultSetWrappingNonGrpcPreservesOverride()
          throws Exception {
    ResultSet nonStreamingDelegate = mock(ResultSet.class);
    AsyncResultSet.StreamMessageListener listener = (chunk, full) -> {};
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
    try (ForwardingResultSet customForwarder =
        new ForwardingResultSet(nonStreamingDelegate) {
          @Override
          public boolean initiateStreaming(AsyncResultSet.StreamMessageListener ignored) {
            return true;
          }
        }) {
      ApiFuture<Boolean> future =
          StreamingUtil.initiateStreamingAsync(customForwarder, listener, scheduler);
      assertTrue(future.isDone());
      assertTrue(future.get(1, TimeUnit.SECONDS));
    }
  }

  @Test
  public void testInitiateStreamingAsyncOnNonStreamingResultSetReturnsFalse() throws Exception {
    ResultSet nonStreamingResultSet = mock(ResultSet.class);
    AsyncResultSet.StreamMessageListener listener = (chunk, full) -> {};
    ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);

    ApiFuture<Boolean> future =
        StreamingUtil.initiateStreamingAsync(nonStreamingResultSet, listener, scheduler);
    assertTrue(future.isDone());
    assertFalse(future.get(1, TimeUnit.SECONDS));
  }
}
