package top.cnpcplus.villagertrade;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.slf4j.LoggerFactory;
import top.cnpcplus.roles.TradeData;

public class TradeDataStore {
   private static final Map<Integer, CompoundTag> SERVER_DATA = new ConcurrentHashMap<>();
   private static final Map<Integer, CompoundTag> CLIENT_CACHE = new ConcurrentHashMap<>();
   private static final Set<Integer> RESERVED = ConcurrentHashMap.newKeySet();
   private static File storageFile;

   public static boolean isReady() {
      return storageFile != null;
   }

   public static void reserve(int id) {
      RESERVED.add(id);
   }

   public static void setStoragePath(File file) {
      storageFile = file;
      loadFromFile();
   }

   public static void save(Provider registries, int id, List<TradeData> trades) {
      CompoundTag tag = encodeTrades(registries, trades);
      SERVER_DATA.put(id, tag);
      CLIENT_CACHE.put(id, tag);
      saveToFile();
   }

   public static List<TradeData> load(Provider registries, int id) {
      return parseTrades(registries, SERVER_DATA.get(id));
   }

   public static List<TradeData> loadClient(Provider registries, int id) {
      CompoundTag tag = CLIENT_CACHE.get(id);
      if (tag == null) {
         tag = SERVER_DATA.get(id);
         if (tag != null) {
            CLIENT_CACHE.put(id, tag);
         }
      }

      return parseTrades(registries, tag);
   }

   public static void updateClientCache(int id, CompoundTag tag) {
      CLIENT_CACHE.put(id, tag);
   }

   public static void clearClientCache() {
      CLIENT_CACHE.clear();
   }

   public static CompoundTag encodeTrades(Provider registries, List<TradeData> trades) {
      CompoundTag tag = new CompoundTag();
      ListTag list = new ListTag();

      for (TradeData trade : trades) {
         list.add(trade.save(registries, new CompoundTag()));
      }

      tag.put("Trades", list);
      return tag;
   }

   public static List<TradeData> parseTrades(Provider registries, CompoundTag tag) {
      List<TradeData> trades = new ArrayList<>();
      if (tag != null && tag.contains("Trades")) {
         ListTag list = tag.getList("Trades", 10);

         for (int i = 0; i < list.size(); i++) {
            trades.add(TradeData.load(registries, list.getCompound(i)));
         }
      }

      return trades;
   }

   private static void saveToFile() {
      if (storageFile != null) {
         try {
            CompoundTag fileTag = new CompoundTag();

            for (Entry<Integer, CompoundTag> e : SERVER_DATA.entrySet()) {
               fileTag.put(String.valueOf(e.getKey()), (Tag)e.getValue());
            }

            storageFile.getParentFile().mkdirs();

            try (FileOutputStream fos = new FileOutputStream(storageFile)) {
               NbtIo.writeCompressed(fileTag, fos);
            }
         } catch (IOException e) {
            LoggerFactory.getLogger("cnpcplus").error("[vt] store save failed", e);
         }
      }
   }

   private static void loadFromFile() {
      if (storageFile != null && storageFile.exists()) {
         try (FileInputStream fis = new FileInputStream(storageFile)) {
            CompoundTag fileTag = NbtIo.readCompressed(fis, NbtAccounter.unlimitedHeap());
            SERVER_DATA.clear();

            for (String key : fileTag.getAllKeys()) {
               SERVER_DATA.put(Integer.parseInt(key), fileTag.getCompound(key));
            }
         } catch (IOException e) {
            LoggerFactory.getLogger("cnpcplus").error("[vt] store load failed", e);
         }
      }
   }

   public static int nextId() {
      int id = 1;

      while (SERVER_DATA.containsKey(id) || RESERVED.contains(id)) {
         id++;
      }

      RESERVED.add(id);
      return id;
   }

   @SubscribeEvent
   public static void onStarting(ServerStartingEvent event) {
      SERVER_DATA.clear();
      CLIENT_CACHE.clear();
      setStoragePath(event.getServer().getServerDirectory().resolve("data/cnpcplus/villager_trades.dat").toFile());
   }

   @SubscribeEvent
   public static void onStopped(ServerStoppedEvent event) {
      storageFile = null;
      SERVER_DATA.clear();
      CLIENT_CACHE.clear();
      RESERVED.clear();
   }
}
