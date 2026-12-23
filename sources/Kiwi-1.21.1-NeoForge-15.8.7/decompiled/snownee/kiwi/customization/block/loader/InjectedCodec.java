package snownee.kiwi.customization.block.loader;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;

public record InjectedCodec<I>(Codec<I> delegate, ThreadLocal<I> threadLocal) implements Codec<I> {
   public <T> DataResult<Pair<I, T>> decode(DynamicOps<T> ops, T input) {
      DataResult<Pair<I, T>> result = this.delegate.decode(ops, input);
      I properties = this.threadLocal.get();
      if (properties != null) {
         this.threadLocal.remove();
         return result.map(pair -> Pair.of(properties, pair.getSecond()));
      } else {
         return result;
      }
   }

   public <T> DataResult<T> encode(I input, DynamicOps<T> ops, T prefix) {
      return this.delegate.encode(input, ops, prefix);
   }
}
