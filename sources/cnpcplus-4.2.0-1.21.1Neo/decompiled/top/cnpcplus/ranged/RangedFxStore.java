package top.cnpcplus.ranged;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import noppes.npcs.entity.data.DataRanged;
import top.cnpcplus.drop.fx.DropFxCaps;
import top.cnpcplus.drop.fx.DropFxConfig;

public final class RangedFxStore {
   public static final String NBT_KEY = "CNPCPlusProjectileFx";
   public static final String FOLLOW_KEY = "CNPCPlusProjectileFxFollow";
   private static final String SOURCE = "NPC 弹射物特效";
   private static final Map<DataRanged, List<DropFxConfig>> FXS = new WeakHashMap<>();
   private static final Map<DataRanged, Boolean> FOLLOW = new WeakHashMap<>();
   private static final Object LOCK = new Object();

   private RangedFxStore() {
   }

   public static List<DropFxConfig> get(DataRanged ranged) {
      if (ranged == null) {
         return DropFxCaps.newList();
      }

      synchronized (LOCK) {
         return FXS.computeIfAbsent(ranged, k -> DropFxCaps.newList());
      }
   }

   public static List<DropFxConfig> peek(DataRanged ranged) {
      if (ranged == null) {
         return null;
      }

      synchronized (LOCK) {
         return FXS.get(ranged);
      }
   }

   public static int size(DataRanged ranged) {
      List<DropFxConfig> list = peek(ranged);
      synchronized (LOCK) {
         return list == null ? 0 : list.size();
      }
   }

   public static boolean follows(DataRanged ranged) {
      synchronized (LOCK) {
         return FOLLOW.getOrDefault(ranged, false);
      }
   }

   public static void setFollows(DataRanged ranged, boolean follow) {
      if (ranged != null) {
         synchronized (LOCK) {
            if (follow) {
               FOLLOW.put(ranged, true);
            } else {
               FOLLOW.remove(ranged);
            }
         }
      }
   }

   public static void put(DataRanged ranged, List<DropFxConfig> fxs) {
      if (ranged != null) {
         List<DropFxConfig> copy = new ArrayList<>();
         if (fxs != null) {
            for (DropFxConfig c : fxs) {
               if (c != null) {
                  copy.add(c.copy());
               }
            }
         }

         DropFxCaps.sanitize(copy, "NPC 弹射物特效");
         synchronized (LOCK) {
            if (copy.isEmpty()) {
               FXS.remove(ranged);
            } else {
               FXS.put(ranged, copy);
            }
         }
      }
   }

   public static void clear(DataRanged ranged) {
      if (ranged != null) {
         synchronized (LOCK) {
            FXS.remove(ranged);
            FOLLOW.remove(ranged);
         }
      }
   }

   public static void write(DataRanged ranged, CompoundTag compound) {
      if (compound != null) {
         List<DropFxConfig> list = peek(ranged);
         synchronized (LOCK) {
            if (follows(ranged)) {
               compound.putBoolean("CNPCPlusProjectileFxFollow", true);
            } else {
               compound.remove("CNPCPlusProjectileFxFollow");
            }

            if (list != null && !list.isEmpty()) {
               ListTag tags = new ListTag();

               for (DropFxConfig c : list) {
                  tags.add(c.toNBT());
               }

               compound.put("CNPCPlusProjectileFx", tags);
            } else {
               compound.remove("CNPCPlusProjectileFx");
            }
         }
      }
   }

   public static void read(DataRanged ranged, CompoundTag compound) {
      if (ranged != null && compound != null) {
         List<DropFxConfig> list = new ArrayList<>();
         if (compound.contains("CNPCPlusProjectileFx", 9)) {
            ListTag tags = compound.getList("CNPCPlusProjectileFx", 10);

            for (int i = 0; i < tags.size(); i++) {
               list.add(DropFxConfig.fromNBT(tags.getCompound(i)));
            }
         }

         DropFxCaps.sanitize(list, "NPC 弹射物特效");
         synchronized (LOCK) {
            setFollows(ranged, compound.getBoolean("CNPCPlusProjectileFxFollow"));
            if (list.isEmpty()) {
               FXS.remove(ranged);
            } else {
               FXS.put(ranged, list);
            }
         }
      }
   }
}
