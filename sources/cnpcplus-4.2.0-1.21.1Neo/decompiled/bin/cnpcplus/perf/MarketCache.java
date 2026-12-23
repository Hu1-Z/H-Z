package bin.cnpcplus.perf;

import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.CustomNpcs;
import noppes.npcs.util.NBTJsonUtil;

public final class MarketCache {
   private static final Map<String, CompoundTag> CACHE = new ConcurrentHashMap<>();
   private static final Map<String, File> FILES = new ConcurrentHashMap<>();
   private static volatile File marketDir;

   private MarketCache() {
   }

   public static CompoundTag load(String name) {
      if (name != null && !name.isEmpty()) {
         String key = name.toLowerCase();
         CompoundTag cached = CACHE.get(key);
         if (cached != null) {
            return cached.copy();
         }

         File file = fileFor(key);
         if (!file.exists()) {
            return null;
         }

         try {
            CompoundTag parsed = NBTJsonUtil.LoadFile(file);
            if (parsed == null) {
               return null;
            }

            CACHE.put(key, parsed);
            return parsed.copy();
         } catch (Exception e) {
            return null;
         }
      } else {
         return null;
      }
   }

   public static void store(String name, CompoundTag tag) {
      if (name != null && !name.isEmpty() && tag != null) {
         String key = name.toLowerCase();
         CACHE.put(key, tag.copy());
         File target = fileFor(key);
         File temp = new File(target.getParentFile(), key + "_new.json");

         try {
            NBTJsonUtil.SaveFile(temp, tag);
            if (target.exists() && !target.delete()) {
               return;
            }

            temp.renameTo(target);
         } catch (Exception var6) {
         }
      }
   }

   public static boolean exists(String name) {
      if (name != null && !name.isEmpty()) {
         String key = name.toLowerCase();
         return CACHE.containsKey(key) || fileFor(key).exists();
      } else {
         return false;
      }
   }

   public static void clear() {
      CACHE.clear();
      FILES.clear();
      marketDir = null;
   }

   private static File fileFor(String lowerKey) {
      File cached = FILES.get(lowerKey);
      if (cached != null) {
         return cached;
      }

      File file = new File(dir(), lowerKey + ".json");
      FILES.put(lowerKey, file);
      return file;
   }

   private static File dir() {
      File d = marketDir;
      if (d != null) {
         return d;
      }

      d = new File(CustomNpcs.getLevelSaveDirectory(), "markets");
      if (!d.exists()) {
         d.mkdirs();
      }

      marketDir = d;
      return d;
   }
}
