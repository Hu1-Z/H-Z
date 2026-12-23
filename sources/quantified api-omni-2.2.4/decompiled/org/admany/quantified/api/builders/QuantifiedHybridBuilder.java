package org.admany.quantified.api.builders;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public interface QuantifiedHybridBuilder {
   QuantifiedHybridBuilder priority(QuantifiedTaskBuilder.Priority var1);

   QuantifiedHybridBuilder timeout(Duration var1);

   QuantifiedHybridBuilder ttl(Duration var1);

   QuantifiedHybridBuilder maxSize(long var1);

   QuantifiedHybridBuilder compression(boolean var1);

   QuantifiedHybridBuilder conditional(Supplier<Boolean> var1);

   QuantifiedHybridBuilder allowMainThreadRerouting(boolean var1);

   <T> CompletableFuture<T> submit(Supplier<T> var1);
}
