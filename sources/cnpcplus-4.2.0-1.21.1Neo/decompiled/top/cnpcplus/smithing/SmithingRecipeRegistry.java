package top.cnpcplus.smithing;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import noppes.npcs.CustomNpcs;
import org.slf4j.LoggerFactory;

public final class SmithingRecipeRegistry {
   private static final String FILE_NAME = "smithing_recipes.dat";
   private static final Object LOCK = new Object();
   private static Map<Integer, SmithingRecipeData> cache;
   private static int nextId = 1;
   private static final ExecutorService DISK_EXEC = Executors.newSingleThreadExecutor(r -> {
      Thread t = new Thread(r, "cnpcplus-smithing-disk");
      t.setDaemon(true);
      return t;
   });

   private SmithingRecipeRegistry() {
   }

   public static File file() {
      File dir = CustomNpcs.Dir != null ? CustomNpcs.Dir : new File("customnpcs");
      if (!dir.exists()) {
         dir.mkdirs();
      }

      return new File(dir, "smithing_recipes.dat");
   }

   private static boolean hasServer() {
      return ServerLifecycleHooks.getCurrentServer() != null;
   }

   private static Map<Integer, SmithingRecipeData> ensure() {
      synchronized (LOCK) {
         if (cache == null) {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server == null) {
               return new LinkedHashMap<>();
            }

            cache = readDisk(server.registryAccess());
            nextId = cache.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
         }

         return cache;
      }
   }

   public static void clearCache() {
      synchronized (LOCK) {
         cache = null;
         nextId = 1;
      }
   }

   private static Map<Integer, SmithingRecipeData> readDisk(Provider registries) {
      Map<Integer, SmithingRecipeData> map = new LinkedHashMap<>();
      File f = file();
      if (!f.isFile()) {
         return map;
      }

      try (FileInputStream in = new FileInputStream(f)) {
         CompoundTag root = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
         if (root != null) {
            ListTag list = root.getList("Data", 10);

            for (int i = 0; i < list.size(); i++) {
               SmithingRecipeData d = SmithingRecipeData.fromNBT(registries, list.getCompound(i));
               if (d != null && d.id >= 0) {
                  map.put(d.id, d);
               }
            }

            return map;
         } else {
            return map;
         }
      } catch (Exception e) {
         LoggerFactory.getLogger("cnpcplus").error("读取自定义锻造配方文件失败", e);
         return map;
      }
   }

   private static void writeDisk(Provider registries) {
      try {
         CompoundTag root = buildRoot(registries);
         File target = file();
         DISK_EXEC.execute(() -> writeRoot(root, target));
      } catch (Exception e) {
         LoggerFactory.getLogger("cnpcplus").error("写入自定义锻造配方文件失败（构造阶段）", e);
      }
   }

   private static CompoundTag buildRoot(Provider registries) {
      ListTag list = new ListTag();

      for (SmithingRecipeData d : ensure().values()) {
         list.add(d.toNBT(registries));
      }

      CompoundTag root = new CompoundTag();
      root.put("Data", list);
      return root;
   }

   private static void writeRoot(CompoundTag root, File f) {
      try {
         File parent = f.getParentFile();
         if (parent != null && !parent.exists()) {
            parent.mkdirs();
         }

         File tmp = new File(f.getParentFile(), "smithing_recipes.dat.tmp");
         FileOutputStream out = new FileOutputStream(tmp);

         try {
            NbtIo.writeCompressed(root, out);
         } catch (Throwable var13) {
            try {
               out.close();
            } catch (Throwable var10) {
               var13.addSuppressed(var10);
            }

            throw var13;
         }

         out.close();
         if (f.exists() && !f.delete()) {
            return;
         }

         if (!tmp.renameTo(f)) {
            try (
               FileInputStream in = new FileInputStream(tmp);
               FileOutputStream outx = new FileOutputStream(f);
            ) {
               in.transferTo(outx);
            }

            tmp.delete();
         }
      } catch (Exception e) {
         LoggerFactory.getLogger("cnpcplus").error("写入自定义锻造配方文件失败（异步写阶段）", e);
      }
   }

   public static void awaitDiskPending() {
      try {
         DISK_EXEC.submit(() -> {}).get(10L, TimeUnit.SECONDS);
      } catch (Exception e) {
         LoggerFactory.getLogger("cnpcplus").error("等待锻造配方异步落盘超时/失败", e);
      }
   }

   public static SmithingRecipeData create(Provider registries, SmithingRecipeData data) {
      if (data == null) {
         return null;
      }

      synchronized (LOCK) {
         Map<Integer, SmithingRecipeData> map = ensure();
         data.id = nextId++;
         map.put(data.id, data.copy());
         writeDisk(registries);
         return data;
      }
   }

   public static boolean update(Provider registries, SmithingRecipeData data) {
      if (data != null && data.id >= 0) {
         synchronized (LOCK) {
            Map<Integer, SmithingRecipeData> map = ensure();
            if (!map.containsKey(data.id)) {
               LoggerFactory.getLogger("cnpcplus").debug("[smithing] Registry更新失败(不存在) id={}", data.id);
               return false;
            } else {
               map.put(data.id, data.copy());
               writeDisk(registries);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public static boolean remove(Provider registries, int id) {
      synchronized (LOCK) {
         Map<Integer, SmithingRecipeData> map = ensure();
         if (map.remove(id) == null) {
            LoggerFactory.getLogger("cnpcplus").debug("[smithing] Registry删除失败(不存在) id={}", id);
            return false;
         } else {
            writeDisk(registries);
            return true;
         }
      }
   }

   public static SmithingRecipeData get(int id) {
      if (!hasServer()) {
         return null;
      }

      synchronized (LOCK) {
         SmithingRecipeData d = ensure().get(id);
         return d == null ? null : d.copy();
      }
   }

   public static List<SmithingRecipeData> list() {
      if (!hasServer()) {
         return new ArrayList<>();
      }

      synchronized (LOCK) {
         List<SmithingRecipeData> out = new ArrayList<>(ensure().size());

         for (SmithingRecipeData d : ensure().values()) {
            out.add(d.copy());
         }

         return out;
      }
   }
}
