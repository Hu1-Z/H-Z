package top.cnpcplus.ranged;

import bin.cnpcplus.melee.BuffTable;
import bin.cnpcplus.melee.MeleeBuff;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import noppes.npcs.entity.data.DataRanged;

public final class RangedBuffStore {
   public static final String NBT_KEY = "CNPCPlusRangedBuffs";
   private static final Map<DataRanged, Map<String, int[]>> BUFFS = new WeakHashMap<>();
   private static final Object LOCK = new Object();

   private RangedBuffStore() {
   }

   public static Map<String, int[]> get(DataRanged ranged) {
      if (ranged == null) {
         return new LinkedHashMap<>();
      }

      synchronized (LOCK) {
         return BUFFS.computeIfAbsent(ranged, k -> new LinkedHashMap<>());
      }
   }

   public static Map<String, int[]> peek(DataRanged ranged) {
      if (ranged == null) {
         return null;
      }

      synchronized (LOCK) {
         return BUFFS.get(ranged);
      }
   }

   public static int size(DataRanged ranged) {
      Map<String, int[]> map = peek(ranged);
      synchronized (LOCK) {
         return map == null ? 0 : map.size();
      }
   }

   public static void put(DataRanged ranged, String registryName, int amplifier, int seconds) {
      if (ranged != null && registryName != null && !registryName.isEmpty()) {
         Map<String, int[]> map = get(ranged);
         synchronized (LOCK) {
            if (map.containsKey(registryName) || map.size() < 32) {
               map.put(registryName, new int[]{MeleeBuff.clampAmp(amplifier), MeleeBuff.clampSeconds(seconds)});
            }
         }
      }
   }

   public static void remove(DataRanged ranged, String registryName) {
      Map<String, int[]> map = peek(ranged);
      if (map != null && registryName != null) {
         synchronized (LOCK) {
            map.remove(registryName);
         }
      }
   }

   public static void clear(DataRanged ranged) {
      Map<String, int[]> map = peek(ranged);
      if (map != null) {
         synchronized (LOCK) {
            map.clear();
         }
      }
   }

   public static BuffTable tableFor(final DataRanged ranged) {
      return new BuffTable() {
         @Override
         public Map<String, int[]> get() {
            return RangedBuffStore.get(ranged);
         }

         @Override
         public void put(String registryName, int amplifier, int seconds) {
            RangedBuffStore.put(ranged, registryName, amplifier, seconds);
         }

         @Override
         public void remove(String registryName) {
            RangedBuffStore.remove(ranged, registryName);
         }

         @Override
         public void clear() {
            RangedBuffStore.clear(ranged);
         }
      };
   }

   public static void write(DataRanged ranged, CompoundTag compound) {
      if (compound != null) {
         Map<String, int[]> map = peek(ranged);
         synchronized (LOCK) {
            if (map != null && !map.isEmpty()) {
               ListTag list = new ListTag();

               for (Entry<String, int[]> entry : map.entrySet()) {
                  if (entry.getKey() != null && entry.getValue() != null) {
                     CompoundTag tag = new CompoundTag();
                     tag.putString("Effect", entry.getKey());
                     tag.putInt("Amp", MeleeBuff.clampAmp(entry.getValue()[0]));
                     tag.putInt("Seconds", MeleeBuff.clampSeconds(entry.getValue()[1]));
                     list.add(tag);
                  }
               }

               compound.put("CNPCPlusRangedBuffs", list);
            } else {
               compound.remove("CNPCPlusRangedBuffs");
            }
         }
      }
   }

   public static void read(DataRanged ranged, CompoundTag compound) {
      if (ranged != null && compound != null) {
         Map<String, int[]> map = get(ranged);
         synchronized (LOCK) {
            map.clear();
            if (compound.contains("CNPCPlusRangedBuffs", 9)) {
               ListTag list = compound.getList("CNPCPlusRangedBuffs", 10);

               for (int i = 0; i < list.size() && map.size() < 32; i++) {
                  CompoundTag tag = list.getCompound(i);
                  String name = tag.getString("Effect");
                  if (name != null && !name.isEmpty()) {
                     map.put(name, new int[]{MeleeBuff.clampAmp(tag.getInt("Amp")), MeleeBuff.clampSeconds(tag.getInt("Seconds"))});
                  }
               }
            }
         }
      }
   }
}
