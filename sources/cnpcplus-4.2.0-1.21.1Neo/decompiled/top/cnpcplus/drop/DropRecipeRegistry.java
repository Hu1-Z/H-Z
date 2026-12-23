package top.cnpcplus.drop;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Comparator;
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
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import noppes.npcs.CustomNpcs;
import org.slf4j.LoggerFactory;
import top.cnpcplus.drop.network.PacketDropSync;

public final class DropRecipeRegistry {
   private static final String FILE_NAME = "drop_recipes.dat";
   private static final Object LOCK = new Object();
   private static Map<Integer, DropRecipeData> cache;
   private static int nextId = 1;
   private static final ExecutorService DISK_EXEC = Executors.newSingleThreadExecutor(r -> {
      Thread t = new Thread(r, "cnpcplus-drop-disk");
      t.setDaemon(true);
      return t;
   });

   private DropRecipeRegistry() {
   }

   public static File file() {
      File dir = CustomNpcs.Dir != null ? CustomNpcs.Dir : new File("customnpcs");
      if (!dir.exists()) {
         dir.mkdirs();
      }

      return new File(dir, "drop_recipes.dat");
   }

   private static boolean hasServer() {
      return ServerLifecycleHooks.getCurrentServer() != null;
   }

   private static Map<Integer, DropRecipeData> ensure() {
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

   private static Map<Integer, DropRecipeData> readDisk(Provider registries) {
      Map<Integer, DropRecipeData> map = new LinkedHashMap<>();
      File f = file();
      if (!f.isFile()) {
         return map;
      }

      try (FileInputStream in = new FileInputStream(f)) {
         CompoundTag root = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
         if (root == null) {
            return map;
         }

         ListTag list = root.getList("Data", 10);

         for (int i = 0; i < list.size(); i++) {
            DropRecipeData d = DropRecipeData.fromNBT(registries, list.getCompound(i));
            if (d != null && d.id >= 0) {
               map.put(d.id, d);
            }
         }

         LoggerFactory.getLogger("cnpcplus").debug("[drop] 载入自定义掉落物配方 {} 条", map.size());
      } catch (Exception e) {
         LoggerFactory.getLogger("cnpcplus").error("读取自定义掉落物配方文件失败", e);
      }

      return map;
   }

   private static void writeDisk(Provider registries) {
      try {
         CompoundTag root = buildRoot(registries);
         File target = file();
         DISK_EXEC.execute(() -> writeRoot(root, target));
      } catch (Exception e) {
         LoggerFactory.getLogger("cnpcplus").error("写入自定义掉落物配方文件失败（构造阶段）", e);
      }
   }

   private static CompoundTag buildRoot(Provider registries) {
      ListTag list = new ListTag();

      for (DropRecipeData d : ensure().values()) {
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

         File tmp = new File(f.getParentFile(), "drop_recipes.dat.tmp");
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
         LoggerFactory.getLogger("cnpcplus").error("写入自定义掉落物配方文件失败（异步写阶段）", e);
      }
   }

   public static void awaitDiskPending() {
      try {
         DISK_EXEC.submit(() -> {}).get(10L, TimeUnit.SECONDS);
      } catch (Exception e) {
         LoggerFactory.getLogger("cnpcplus").error("等待掉落物配方异步落盘超时/失败", e);
      }
   }

   public static DropRecipeData create(Provider registries, DropRecipeData data) {
      if (data == null) {
         return null;
      }

      synchronized (LOCK) {
         Map<Integer, DropRecipeData> map = ensure();
         data.id = nextId++;
         map.put(data.id, data.copy());
         writeDisk(registries);
         return data;
      }
   }

   public static boolean update(Provider registries, DropRecipeData data) {
      if (data != null && data.id >= 0) {
         synchronized (LOCK) {
            Map<Integer, DropRecipeData> map = ensure();
            if (!map.containsKey(data.id)) {
               LoggerFactory.getLogger("cnpcplus").debug("[drop] Registry更新失败(不存在) id={}", data.id);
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
         Map<Integer, DropRecipeData> map = ensure();
         if (map.remove(id) == null) {
            LoggerFactory.getLogger("cnpcplus").debug("[drop] Registry删除失败(不存在) id={}", id);
            return false;
         } else {
            writeDisk(registries);
            return true;
         }
      }
   }

   public static DropRecipeData get(int id) {
      if (!hasServer()) {
         return null;
      }

      synchronized (LOCK) {
         DropRecipeData d = ensure().get(id);
         return d == null ? null : d.copy();
      }
   }

   public static List<DropRecipeData> list() {
      if (!hasServer()) {
         return new ArrayList<>();
      }

      synchronized (LOCK) {
         List<DropRecipeData> out = new ArrayList<>(ensure().size());

         for (DropRecipeData d : ensure().values()) {
            out.add(d.copy());
         }

         return out;
      }
   }

   public static List<DropRecipeData> listSortedById() {
      List<DropRecipeData> out = list();
      out.sort(Comparator.comparingInt(d -> d.id));
      return out;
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
         List<DropRecipeData> list = list();
         PacketDistributor.sendToPlayer(target, new PacketDropSync(list), new CustomPacketPayload[0]);
      }
   }

   @SubscribeEvent
   public static void onDatapackSync(OnDatapackSyncEvent event) {
      MinecraftServer server = event.getPlayerList().getServer();
      if (event.getPlayer() == null) {
         syncToPlayers(server);
      } else {
         syncToPlayers(server, event.getPlayer());
      }
   }

   @SubscribeEvent
   public static void onServerStopped(ServerStoppedEvent event) {
      awaitDiskPending();
      clearCache();
      DropCraftHandler.clearStatics();
   }
}
