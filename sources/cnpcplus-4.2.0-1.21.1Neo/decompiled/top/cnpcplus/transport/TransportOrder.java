package top.cnpcplus.transport;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;

public final class TransportOrder {
   public static final String KEY = "EntryOrder";

   private TransportOrder() {
   }

   public static Comparator<String> comparator(CompoundTag panel, Function<String, CompoundTag> metadata, Function<String, String> name) {
      Map<Integer, Integer> ranks = new HashMap<>();
      int[] ids = panel.getIntArray("EntryOrder");

      for (int i = 0; i < ids.length; i++) {
         ranks.putIfAbsent(ids[i], i);
      }

      return Comparator.<String>comparingInt(key -> {
         CompoundTag meta = metadata.apply(key);
         return meta == null ? Integer.MAX_VALUE : ranks.getOrDefault(meta.getInt("Id"), Integer.MAX_VALUE);
      }).thenComparing(name, String.CASE_INSENSITIVE_ORDER).thenComparing(String::compareTo);
   }
}
