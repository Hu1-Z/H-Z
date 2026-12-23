package org.admany.quantified.api.builders;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;

public interface QuantifiedTaskBuilder {
   QuantifiedTaskBuilder priority(QuantifiedTaskBuilder.Priority var1);

   QuantifiedTaskBuilder timeout(Duration var1);

   QuantifiedTaskBuilder retry(int var1);

   QuantifiedTaskBuilder resourceEstimate(long var1, int var3);

   QuantifiedTaskBuilder onProgress(Consumer<Double> var1);

   QuantifiedTaskBuilder onFailure(Consumer<Throwable> var1);

   QuantifiedTaskBuilder allowMainThreadRerouting(boolean var1);

   <T> CompletableFuture<T> submit(Supplier<T> var1);

   enum Priority {
      AUTO,
      FOREGROUND,
      BACKGROUND,
      CRITICAL;
   }
}
