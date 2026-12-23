package top.cnpcplus.stats;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.entity.data.DataStats;

public final class HideDelayStore {
   public static final int DEFAULT_DELAY = 5;
   public static final int MAX_DELAY = 1200;
   private static final Map<DataStats, Integer> DELAYS = new WeakHashMap<>();
   private static final Object LOCK = new Object();

   private HideDelayStore() {
   }

   public static int get(DataStats stats) {
      if (stats == null) {
         return 5;
      }

      synchronized (LOCK) {
         return DELAYS.getOrDefault(stats, 5);
      }
   }

   public static void put(DataStats stats, int delay) {
      if (stats != null) {
         synchronized (LOCK) {
            DELAYS.put(stats, Math.max(0, Math.min(1200, delay)));
         }
      }
   }

   public static void clear(DataStats stats) {
      if (stats != null) {
         synchronized (LOCK) {
            DELAYS.remove(stats);
         }
      }
   }

   public static void read(DataStats stats, CompoundTag tag) {
      put(stats, tag.contains("CNPCPlusHideDelay", 99) ? tag.getInt("CNPCPlusHideDelay") : 5);
   }
}
