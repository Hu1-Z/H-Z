package net.geforcemods.securitycraft.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.ListBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import java.util.stream.Stream.Builder;

public record NullableListCodec<E>(Codec<E> elementCodec, int minSize, int maxSize) implements Codec<List<E>> {
   private <R> DataResult<R> createTooShortError(int size) {
      return DataResult.error(() -> "List is too short: " + size + ", expected range [" + this.minSize + "-" + this.maxSize + "]");
   }

   private <R> DataResult<R> createTooLongError(int size) {
      return DataResult.error(() -> "List is too long: " + size + ", expected range [" + this.minSize + "-" + this.maxSize + "]");
   }

   public <T> DataResult<T> encode(List<E> input, DynamicOps<T> ops, T prefix) {
      if (input.size() < this.minSize) {
         return this.createTooShortError(input.size());
      }

      if (input.size() > this.maxSize) {
         return this.createTooLongError(input.size());
      }

      ListBuilder<T> builder = ops.listBuilder();

      for (E element : input) {
         builder.add(this.elementCodec.encodeStart(ops, element));
      }

      return builder.build(prefix);
   }

   public <T> DataResult<Pair<List<E>, T>> decode(DynamicOps<T> ops, T input) {
      return ops.getList(input).setLifecycle(Lifecycle.stable()).flatMap(stream -> {
         NullableListCodec<E>.DecoderState<T> decoder = new NullableListCodec.DecoderState<>(ops);
         stream.accept(decoder::accept);
         return decoder.build();
      });
   }

   @Override
   public String toString() {
      return "NullableListCodec[" + this.elementCodec + "]";
   }

   private class DecoderState<T> {
      private static final DataResult<Unit> INITIAL_RESULT = DataResult.success(Unit.INSTANCE, Lifecycle.stable());
      private final DynamicOps<T> ops;
      private final List<E> elements = new ArrayList<>();
      private final Builder<T> failed = Stream.builder();
      private DataResult<Unit> result = INITIAL_RESULT;
      private int totalCount;

      private DecoderState(final DynamicOps<T> ops) {
         this.ops = ops;
      }

      public void accept(T value) {
         this.totalCount++;
         if (this.elements.size() >= NullableListCodec.this.maxSize) {
            this.failed.add(value);
         } else {
            DataResult<Pair<E, T>> elementResult = NullableListCodec.this.elementCodec.decode(this.ops, value);
            elementResult.error().ifPresent(error -> this.failed.add(value));
            elementResult.resultOrPartial().ifPresent(pair -> this.elements.add((E)pair.getFirst()));
            this.result = this.result.apply2stable((result, element) -> result, elementResult);
         }
      }

      public DataResult<Pair<List<E>, T>> build() {
         if (this.elements.size() < NullableListCodec.this.minSize) {
            return NullableListCodec.this.createTooShortError(this.elements.size());
         }

         T errors = (T)this.ops.createList(this.failed.build());
         Pair<List<E>, T> pair = Pair.of(new ArrayList<>(this.elements), errors);
         if (this.totalCount > NullableListCodec.this.maxSize) {
            this.result = NullableListCodec.this.createTooLongError(this.totalCount);
         }

         return this.result.map(ignored -> pair).setPartial(pair);
      }
   }
}
