package top.cnpcplus.stats;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import noppes.npcs.entity.data.DataStats;
import top.cnpcplus.drop.fx.DropFxCaps;
import top.cnpcplus.drop.fx.DropFxConfig;

public final class DeathFxStore {
   public static final String NBT_KEY = "CNPCPlusDeathFx";
   private static final String SOURCE = "NPC 死亡粒子";
   private static final Map<DataStats, List<DropFxConfig>> FXS = new WeakHashMap<>();
   private static final Object LOCK = new Object();

   private DeathFxStore() {
   }

   public static List<DropFxConfig> get(DataStats stats) {
      if (stats == null) {
         return DropFxCaps.newList();
      }

      synchronized (LOCK) {
         return FXS.computeIfAbsent(stats, k -> DropFxCaps.newList());
      }
   }

   public static List<DropFxConfig> peek(DataStats stats) {
      if (stats == null) {
         return null;
      }

      synchronized (LOCK) {
         return FXS.get(stats);
      }
   }

   public static int size(DataStats stats) {
      synchronized (LOCK) {
         List<DropFxConfig> list = peek(stats);
         return list == null ? 0 : list.size();
      }
   }

   public static void put(DataStats stats, List<DropFxConfig> fxs) {
      if (stats != null) {
         List<DropFxConfig> copy = new ArrayList<>();
         if (fxs != null) {
            for (DropFxConfig c : fxs) {
               if (c != null) {
                  copy.add(c.copy());
               }
            }
         }

         DropFxCaps.sanitize(copy, "NPC 死亡粒子");
         synchronized (LOCK) {
            if (copy.isEmpty()) {
               FXS.remove(stats);
            } else {
               FXS.put(stats, copy);
            }
         }
      }
   }

   public static void clear(DataStats stats) {
      if (stats != null) {
         synchronized (LOCK) {
            FXS.remove(stats);
         }
      }
   }

   public static void write(DataStats stats, CompoundTag compound) {
      if (compound != null) {
         synchronized (LOCK) {
            List<DropFxConfig> list = peek(stats);
            if (list != null && !list.isEmpty()) {
               ListTag tags = new ListTag();

               for (DropFxConfig c : list) {
                  tags.add(c.toNBT());
               }

               compound.put("CNPCPlusDeathFx", tags);
            } else {
               compound.remove("CNPCPlusDeathFx");
            }
         }
      }
   }

   public static void read(DataStats stats, CompoundTag compound) {
      if (stats != null && compound != null) {
         List<DropFxConfig> list = new ArrayList<>();
         if (compound.contains("CNPCPlusDeathFx", 9)) {
            ListTag tags = compound.getList("CNPCPlusDeathFx", 10);

            for (int i = 0; i < tags.size(); i++) {
               list.add(DropFxConfig.fromNBT(tags.getCompound(i)));
            }
         }

         DropFxCaps.sanitize(list, "NPC 死亡粒子");
         synchronized (LOCK) {
            if (list.isEmpty()) {
               FXS.remove(stats);
            } else {
               FXS.put(stats, list);
            }
         }
      }
   }
}
