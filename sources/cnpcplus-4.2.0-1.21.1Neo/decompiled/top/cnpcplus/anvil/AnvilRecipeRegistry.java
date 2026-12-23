package top.cnpcplus.anvil;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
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
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import noppes.npcs.CustomNpcs;
import org.slf4j.LoggerFactory;
import top.cnpcplus.anvil.network.PacketAnvilSync;

public final class AnvilRecipeRegistry {
   private static final String FILE_NAME = "anvil_recipes.dat";
   private static final Object LOCK = new Object();
   private static Map<Integer, AnvilRecipeData> cache;
   private static int nextId = 1;
   private static final ExecutorService DISK_EXEC = Executors.newSingleThreadExecutor(r -> {
      Thread t = new Thread(r, "cnpcplus-anvil-disk");
      t.setDaemon(true);
      return t;
   });

   private AnvilRecipeRegistry() {
   }

   public static File file() {
      File dir = CustomNpcs.Dir != null ? CustomNpcs.Dir : new File("customnpcs");
      if (!dir.exists()) {
         dir.mkdirs();
      }

      return new File(dir, "anvil_recipes.dat");
   }

   private static Map<Integer, AnvilRecipeData> ensure(Provider registries) {
      synchronized (LOCK) {
         if (cache == null) {
            cache = readDisk(registries);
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

   private static Map<Integer, AnvilRecipeData> readDisk(Provider registries) {
      Map<Integer, AnvilRecipeData> map = new LinkedHashMap<>();
      File f = file();
      if (!f.isFile()) {
         return map;
      }

      try (FileInputStream in = new FileInputStream(f)) {
         CompoundTag root = NbtIo.readCompressed(in, NbtAccounter.create(16777216L));
         if (root == null) {
            return map;
         }

         ListTag list = root.getList("Data", 10);

         for (int i = 0; i < Math.min(list.size(), 256); i++) {
            AnvilRecipeData d = AnvilRecipeData.load(registries, list.getCompound(i));
            if (d.id >= 0 && !d.inputA.isEmpty() && !d.inputB.isEmpty() && !d.result.isEmpty()) {
               map.put(d.id, d);
            }
         }

         LoggerFactory.getLogger("cnpcplus").debug("[anvil] 载入自定义铁砧配方 {} 条", map.size());
      } catch (Exception e) {
         LoggerFactory.getLogger("cnpcplus").error("读取自定义铁砧配方文件失败", e);
      }

      return map;
   }

   private static void writeDisk(Provider registries) {
      try {
         CompoundTag root = buildRoot(registries);
         File target = file();
         DISK_EXEC.execute(() -> writeRoot(root, target));
      } catch (Exception e) {
         LoggerFactory.getLogger("cnpcplus").error("写入自定义铁砧配方文件失败（构造阶段）", e);
      }
   }

   private static CompoundTag buildRoot(Provider registries) {
      ListTag list = new ListTag();

      for (AnvilRecipeData d : ensure(registries).values()) {
         list.add(d.save(registries));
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

         File tmp = new File(f.getPath() + ".tmp");

         try (FileOutputStream out = new FileOutputStream(tmp)) {
            NbtIo.writeCompressed(root, out);
         }

         try {
            Files.move(tmp.toPath(), f.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (IOException ignored) {
            Files.move(tmp.toPath(), f.toPath(), StandardCopyOption.REPLACE_EXISTING);
         }
      } catch (Exception e) {
         LoggerFactory.getLogger("cnpcplus").error("写入自定义铁砧配方文件失败（异步写阶段）", e);
      }
   }

   public static void awaitDiskPending() {
      try {
         DISK_EXEC.submit(() -> {}).get(10L, TimeUnit.SECONDS);
      } catch (Exception e) {
         LoggerFactory.getLogger("cnpcplus").error("等待铁砧配方异步落盘超时/失败", e);
      }
   }

   public static AnvilRecipeData create(Provider registries, AnvilRecipeData data) {
      if (data == null) {
         return null;
      }

      synchronized (LOCK) {
         Map<Integer, AnvilRecipeData> map = ensure(registries);
         if (map.size() >= 256) {
            return null;
         }

         data.id = nextId++;
         map.put(data.id, data.copy());
         writeDisk(registries);
         return data.copy();
      }
   }

   public static boolean update(Provider registries, AnvilRecipeData data) {
      if (data != null && data.id >= 0) {
         synchronized (LOCK) {
            Map<Integer, AnvilRecipeData> map = ensure(registries);
            if (!map.containsKey(data.id)) {
               LoggerFactory.getLogger("cnpcplus").debug("[anvil] Registry更新失败(不存在) id={}", data.id);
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
         Map<Integer, AnvilRecipeData> map = ensure(registries);
         if (map.remove(id) == null) {
            LoggerFactory.getLogger("cnpcplus").debug("[anvil] Registry删除失败(不存在) id={}", id);
            return false;
         } else {
            writeDisk(registries);
            return true;
         }
      }
   }

   public static AnvilRecipeData get(Provider registries, int id) {
      synchronized (LOCK) {
         AnvilRecipeData d = ensure(registries).get(id);
         return d == null ? null : d.copy();
      }
   }

   public static List<AnvilRecipeData> list(Provider registries) {
      synchronized (LOCK) {
         List<AnvilRecipeData> out = new ArrayList<>(ensure(registries).size());

         for (AnvilRecipeData d : ensure(registries).values()) {
            out.add(d.copy());
         }

         return out;
      }
   }

   public static void syncToPlayers(MinecraftServer server) {
      if (server != null) {
         for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            syncToPlayers(server, p);
         }
      }
   }

   public static void syncToPlayers(MinecraftServer server, ServerPlayer target) {
      if (target != null && server != null) {
         PacketDistributor.sendToPlayer(target, new PacketAnvilSync(list(server.registryAccess())), new CustomPacketPayload[0]);
      }
   }

   @SubscribeEvent
   public static void onServerStopped(ServerStoppedEvent event) {
      awaitDiskPending();
      clearCache();
   }
}
