package bin.cnpcplus.smelting;

import bin.cnpcplus.CnpcPlus;
import java.io.File;
import java.io.FileInputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import noppes.npcs.CustomNpcs;
import top.cnpcplus.craftingview.RecipeDiskWrites;

public final class SmeltingRecipeRegistry {
   private static final Object LOCK = new Object();
   private static Map<Integer, SmeltingRecipeData> entries;
   private static int nextId = 1;

   private SmeltingRecipeRegistry() {
   }

   private static File file() {
      File dir = CustomNpcs.Dir == null ? new File("customnpcs") : CustomNpcs.Dir;
      if (!dir.exists()) {
         dir.mkdirs();
      }

      return new File(dir, "smelting_recipes.dat");
   }

   private static Map<Integer, SmeltingRecipeData> entries(Provider registries) {
      if (entries != null) {
         return entries;
      }

      entries = new LinkedHashMap<>();
      File file = file();
      if (file.isFile()) {
         try (FileInputStream in = new FileInputStream(file)) {
            ListTag list = NbtIo.readCompressed(in, NbtAccounter.create(4194304L)).getList("Data", 10);

            for (int i = 0; i < Math.min(list.size(), 256); i++) {
               SmeltingRecipeData data = SmeltingRecipeData.load(registries, list.getCompound(i));
               if (data.id >= 0 && !data.input.isEmpty() && !data.output.isEmpty()) {
                  entries.put(data.id, data);
               }
            }
         } catch (Exception ex) {
            CnpcPlus.LOGGER.error("Unable to read smelting recipes", ex);
         }
      }

      nextId = entries.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
      return entries;
   }

   private static void write(Provider registries) {
      CompoundTag root = new CompoundTag();
      synchronized (LOCK) {
         ListTag list = new ListTag();

         for (SmeltingRecipeData data : entries.values()) {
            list.add(data.save(registries));
         }

         root.put("Data", list);
      }

      RecipeDiskWrites.save(file().toPath(), root, false);
   }

   public static void clear() {
      synchronized (LOCK) {
         entries = null;
         nextId = 1;
      }
   }

   public static List<SmeltingRecipeData> list(Provider r) {
      synchronized (LOCK) {
         return entries(r).values().stream().map(d -> d.copy(r)).toList();
      }
   }

   public static SmeltingRecipeData get(Provider r, int id) {
      synchronized (LOCK) {
         SmeltingRecipeData d = entries(r).get(id);
         return d == null ? null : d.copy(r);
      }
   }

   public static SmeltingRecipeData create(Provider r, SmeltingRecipeData data) {
      synchronized (LOCK) {
         data.id = nextId++;
         entries(r).put(data.id, data.copy(r));
         write(r);
         return data.copy(r);
      }
   }

   public static boolean update(Provider r, SmeltingRecipeData data) {
      synchronized (LOCK) {
         if (!entries(r).containsKey(data.id)) {
            return false;
         }

         entries(r).put(data.id, data.copy(r));
         write(r);
         return true;
      }
   }

   public static boolean remove(Provider r, int id) {
      synchronized (LOCK) {
         if (entries(r).remove(id) == null) {
            return false;
         }

         write(r);
         return true;
      }
   }
}
