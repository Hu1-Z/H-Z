package snownee.kiwi.util.codec;

import com.mojang.serialization.Codec;
import java.util.List;

public final class KCodecs {
   public static <T> Codec<List<T>> compactList(Codec<T> elementCodec) {
      return Codec.withAlternative(elementCodec.listOf(), elementCodec, List::of);
   }
}
