package org.admany.quantified.api;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import org.admany.quantified.api.parallel.ParallelCompute;
import org.admany.quantified.core.common.parallel.policy.ParallelFailurePolicy;

public final class ParallelRequest {
   private final String modId;
   private final String taskName;
   private long taskKey;
   private boolean explicitKey;
   private int maxParallelism = Math.max(2, Runtime.getRuntime().availableProcessors());
   private ParallelFailurePolicy failurePolicy = ParallelFailurePolicy.FAIL_FAST;

   ParallelRequest(String modId, String taskName) {
      this.modId = Objects.requireNonNull(modId, "modId");
      this.taskName = Objects.requireNonNull(taskName, "taskName");
      this.taskKey = StableTaskKeys.of("parallel", modId, taskName);
   }

   public ParallelRequest key(long taskKey) {
      this.taskKey = taskKey;
      this.explicitKey = true;
      return this;
   }

   public ParallelRequest key(String taskKey) {
      this.taskKey = StableTaskKeys.named("parallel", this.modId, this.taskName, taskKey);
      this.explicitKey = true;
      return this;
   }

   public ParallelRequest maxParallelism(int maxParallelism) {
      this.maxParallelism = Math.max(1, maxParallelism);
      return this;
   }

   public ParallelRequest failurePolicy(ParallelFailurePolicy failurePolicy) {
      this.failurePolicy = Objects.requireNonNull(failurePolicy, "failurePolicy");
      return this;
   }

   public <S> ParallelRequest.ItemPlan<S> items(Collection<S> items) {
      return this.items(() -> List.copyOf(items));
   }

   public <S> ParallelRequest.ItemPlan<S> items(Supplier<List<S>> itemsSupplier) {
      return new ParallelRequest.ItemPlan<>(this, itemsSupplier);
   }

   public ParallelRequest.RangePlan range(int startInclusive, int endExclusive) {
      return new ParallelRequest.RangePlan(this, startInclusive, endExclusive);
   }

   private long resolveKey(String qualifier) {
      return this.explicitKey ? this.taskKey : StableTaskKeys.of("parallel", this.modId, this.taskName, qualifier);
   }

   public static final class ItemPlan<S> {
      private final ParallelRequest owner;
      private final Supplier<List<S>> itemsSupplier;

      private ItemPlan(ParallelRequest owner, Supplier<List<S>> itemsSupplier) {
         this.owner = owner;
         this.itemsSupplier = Objects.requireNonNull(itemsSupplier, "itemsSupplier");
      }

      public <R> ParallelRequest.MappingPlan<S, R> map(Function<S, R> mapper) {
         Objects.requireNonNull(mapper, "mapper");
         return new ParallelRequest.MappingPlan<>(this.owner, this.itemsSupplier, slice -> CompletableFuture.completedFuture(mapper.apply(slice)), mapper);
      }

      public <R> ParallelRequest.MappingPlan<S, R> mapAsync(Function<S, CompletableFuture<R>> mapper) {
         Objects.requireNonNull(mapper, "mapper");
         return new ParallelRequest.MappingPlan<>(this.owner, this.itemsSupplier, mapper, null);
      }

      public CompletableFuture<Void> forEach(Consumer<S> consumer) {
         return this.map(slice -> {
            consumer.accept((S)slice);
            return null;
         }).discardResults();
      }
   }

   public static final class MappingPlan<S, R> {
      private final ParallelRequest owner;
      private final Supplier<List<S>> itemsSupplier;
      private final Function<S, CompletableFuture<R>> asyncMapper;
      private final Function<S, R> directMapper;
      private Consumer<R> streamListener;
      private Function<List<R>, ?> reducer;

      private MappingPlan(ParallelRequest owner, Supplier<List<S>> itemsSupplier, Function<S, CompletableFuture<R>> asyncMapper, Function<S, R> directMapper) {
         this.owner = owner;
         this.itemsSupplier = itemsSupplier;
         this.asyncMapper = asyncMapper;
         this.directMapper = directMapper;
      }

      public ParallelRequest.MappingPlan<S, R> stream(Consumer<R> listener) {
         this.streamListener = listener;
         return this;
      }

      public <O> ParallelRequest.MappingPlan<S, R> reduce(Function<List<R>, O> reducer) {
         this.reducer = Objects.requireNonNull(reducer, "reducer");
         return this;
      }

      public CompletableFuture<List<R>> submit() {
         return this.submitInternal(results -> List.copyOf(results));
      }

      public CompletableFuture<Void> discardResults() {
         return this.submitInternal(results -> null);
      }

      public <O> CompletableFuture<O> collect(Function<List<R>, O> reducer) {
         this.reducer = Objects.requireNonNull(reducer, "reducer");
         return this.submitInternal(reducer);
      }

      private <O> CompletableFuture<O> submitInternal(Function<List<R>, ?> fallbackReducer) {
         Function<List<R>, ?> finalReducer = this.reducer != null ? this.reducer : fallbackReducer;
         Function<List<R>, Object> typedReducer = (Function<List<R>, Object>)finalReducer;
         ParallelCompute.Builder<S, R, Object> builder = ParallelCompute.<S, R>builder(this.owner.modId, this.owner.taskName, this.owner.resolveKey("map"))
            .slices(this.itemsSupplier)
            .maxParallelism(this.owner.maxParallelism)
            .failurePolicy(this.owner.failurePolicy)
            .sliceListener(this.streamListener);
         if (this.directMapper != null) {
            builder.sliceExecutor(this.directMapper);
         } else {
            builder.asyncSliceExecutor(this.asyncMapper);
         }

         builder.reducer(typedReducer);
         return (CompletableFuture<O>)builder.submit();
      }
   }

   public static final class RangePlan {
      private final ParallelRequest owner;
      private final int startInclusive;
      private final int endExclusive;

      private RangePlan(ParallelRequest owner, int startInclusive, int endExclusive) {
         this.owner = owner;
         this.startInclusive = startInclusive;
         this.endExclusive = endExclusive;
      }

      public <R> ParallelRequest.MappingPlan<Integer, R> map(IntFunction<R> mapper) {
         Objects.requireNonNull(mapper, "mapper");
         return new ParallelRequest.MappingPlan<>(this.owner, this::indexes, index -> CompletableFuture.completedFuture(mapper.apply(index)), mapper::apply);
      }

      public <R> ParallelRequest.MappingPlan<Integer, R> mapAsync(Function<Integer, CompletableFuture<R>> mapper) {
         Objects.requireNonNull(mapper, "mapper");
         return new ParallelRequest.MappingPlan<>(this.owner, this::indexes, mapper, null);
      }

      public CompletableFuture<Void> forEach(IntConsumer consumer) {
         return this.map(index -> {
            consumer.accept(index);
            return null;
         }).discardResults();
      }

      private List<Integer> indexes() {
         if (this.endExclusive <= this.startInclusive) {
            return List.of();
         }

         List<Integer> indexes = new ArrayList<>(this.endExclusive - this.startInclusive);

         for (int i = this.startInclusive; i < this.endExclusive; i++) {
            indexes.add(i);
         }

         return indexes;
      }
   }
}
