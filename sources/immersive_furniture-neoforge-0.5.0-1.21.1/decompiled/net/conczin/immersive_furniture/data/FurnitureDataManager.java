package net.conczin.immersive_furniture.data;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.TimeUnit;
import net.conczin.immersive_furniture.Common;
import net.conczin.immersive_furniture.data.api.API;
import net.conczin.immersive_furniture.data.api.responses.ContentResponse;
import net.conczin.immersive_furniture.network.Network;
import net.conczin.immersive_furniture.network.c2s.FurnitureDataRequest;
import net.minecraft.ReportedException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;

public class FurnitureDataManager {
   public static final Path gameRoot = Path.of("./immersive_furniture");
   public static Path worldRoot = Path.of("./immersive_furniture");
   public static final Map<ResourceLocation, FurnitureData> DATA = new ConcurrentHashMap<>();
   public static final Map<ResourceLocation, Object> REQUESTED_DATA = new ConcurrentHashMap<>();
   private static final Set<String> alreadySaved = new ConcurrentSkipListSet<>();

   public static void setWorldRoot(Path worldPath) {
      worldRoot = worldPath.resolve("immersive_furniture").normalize();
      alreadySaved.clear();
   }

   public static void setWorldRoot() {
      worldRoot = gameRoot;
      alreadySaved.clear();
   }

   private static File getFile(ResourceLocation id) {
      String path = id.getNamespace() + "/" + id.getPath() + ".nbt";
      File oldFile = gameRoot.resolve(path).toFile();
      if (oldFile.exists()) {
         return oldFile;
      }

      File file = oldFile;
      if (id.getNamespace().equals("hash")) {
         file = worldRoot.resolve(path).toFile();
      }

      file.getParentFile().mkdirs();
      return file;
   }

   private static void delete(File file) {
      file.delete();
   }

   public static String toSafeName(String input) {
      String safe = input.replaceAll("[^a-z0-9_\\-.]", "_");

      try {
         MessageDigest digest = MessageDigest.getInstance("SHA-256");
         byte[] hash = digest.digest(input.getBytes());
         StringBuilder hex = new StringBuilder();

         for (byte b : hash) {
            hex.append(String.format("%02x", b));
         }

         return safe + "_" + hex;
      } catch (NoSuchAlgorithmException e) {
         throw new RuntimeException(e);
      }
   }

   public static List<ResourceLocation> getLocalFiles() {
      File cache = new File("./immersive_furniture/local");
      File[] files = cache.listFiles();
      return files == null
         ? List.of()
         : Arrays.stream(files)
            .filter(p -> p.getPath().endsWith(".nbt"))
            .sorted((a, b) -> Long.compare(b.lastModified(), a.lastModified()))
            .map(p -> ResourceLocation.fromNamespaceAndPath("local", p.getName().replace(".nbt", "")))
            .toList();
   }

   public static ResourceLocation getSafeLocalLocation(FurnitureData data) {
      return ResourceLocation.fromNamespaceAndPath("local", toSafeName(data.name.toLowerCase(Locale.ROOT)));
   }

   public static boolean localFileExists(FurnitureData data) {
      return getFile(getSafeLocalLocation(data)).exists();
   }

   public static void deleteLocalFile(ResourceLocation location) {
      delete(getFile(location));
   }

   public static void saveLocalFile(FurnitureData data) {
      save(data, getSafeLocalLocation(data));
   }

   public static void save(FurnitureData data, ResourceLocation id) {
      File cache = getFile(id);

      try {
         NbtIo.writeCompressed(data.toTag(), cache.toPath());
      } catch (IOException e) {
         Common.logger.error("Failed to save local file: {}", cache.getPath(), e);
      }

      DATA.put(id, data);
   }

   public static void saveHashData(FurnitureData data) {
      String hash = data.getHash();
      if (!alreadySaved.contains(hash)) {
         alreadySaved.add(hash);
         save(data, ResourceLocation.fromNamespaceAndPath("hash", data.getHash()));
      }
   }

   public static FurnitureData getData(String hash) {
      ResourceLocation cachedLocation = ResourceLocation.fromNamespaceAndPath("cache", hash);
      return DATA.containsKey(cachedLocation) ? DATA.get(cachedLocation) : getHashData(hash);
   }

   public static FurnitureData getCachedData(String hash) {
      return getData(ResourceLocation.fromNamespaceAndPath("cache", hash));
   }

   public static FurnitureData getHashData(String hash) {
      return getData(ResourceLocation.fromNamespaceAndPath("hash", hash));
   }

   public static FurnitureData getData(ResourceLocation id) {
      if (!DATA.containsKey(id) && !REQUESTED_DATA.containsKey(id)) {
         Object request = new Object();
         if (REQUESTED_DATA.putIfAbsent(id, request) != null) {
            return DATA.get(id);
         }

         File cache = getFile(id);
         if (cache.exists()) {
            try {
               CompoundTag tag = NbtIo.readCompressed(cache.toPath(), NbtAccounter.unlimitedHeap());
               FurnitureData data = new FurnitureData(tag);
               DATA.put(id, data);
            } catch (IOException | ReportedException e) {
               delete(cache);
               Common.logger.error("Failed to read file: {}", cache, e);
            }
         }

         if (id.getNamespace().equals("library")) {
            int contentid;
            Map<String, String> params;
            try {
               String[] split = id.getPath().split("\\.");
               contentid = Integer.parseInt(split[0]);
               params = split.length > 1 ? Map.of("version", String.valueOf(Integer.parseInt(split[1]))) : Map.of();
            } catch (NumberFormatException e) {
               Common.logger.error("Failed to parse content id and version from: {}", id, e);
               return null;
            }

            CompletableFuture.runAsync(
               () -> {
                  try {
                     if (API.request(API.HttpMethod.GET, ContentResponse.class, "v3/content/furniture/" + contentid, params) instanceof ContentResponse contentResponse
                        )
                      {
                        ByteArrayInputStream in = new ByteArrayInputStream(Base64.getDecoder().decode(contentResponse.content().data()));
                        FurnitureData data = new FurnitureData(NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap()));
                        data.contentid = contentid;
                        data.author = contentResponse.content().username();
                        save(data, id);
                     }
                  } catch (Exception e) {
                     Common.logger.error("Failed to load furniture: {}", id, ex);
                  } finally {
                     if (DATA.containsKey(id)) {
                        REQUESTED_DATA.remove(id, request);
                     } else {
                        CompletableFuture.delayedExecutor(5L, TimeUnit.SECONDS).execute(() -> REQUESTED_DATA.remove(id, request));
                     }
                  }
               }
            );
         } else if (id.getNamespace().equals("cache")) {
            Network.sendToServer(new FurnitureDataRequest(id.getPath()));
         }
      }

      return DATA.get(id);
   }
}
