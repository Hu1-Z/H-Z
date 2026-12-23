package org.admany.quantified.api.builders;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public interface QuantifiedNetworkBuilder {
   QuantifiedNetworkBuilder chunkSize(int var1);

   QuantifiedNetworkBuilder timeout(Duration var1);

   QuantifiedNetworkBuilder retryPolicy(QuantifiedNetworkBuilder.RetryPolicy var1);

   QuantifiedNetworkBuilder callback(Consumer<Object> var1);

   QuantifiedNetworkBuilder withQoS(QuantifiedNetworkBuilder.QoS var1);

   CompletableFuture<Void> send(Object var1);

   CompletableFuture<Void> sendToAll(Object var1);

   <T> CompletableFuture<T> sendAndReceive(Object var1);

   enum QoS {
      REALTIME,
      HIGH,
      NORMAL,
      BULK;
   }

   enum RetryPolicy {
      NONE,
      LINEAR_BACKOFF,
      EXPONENTIAL_BACKOFF;
   }
}
