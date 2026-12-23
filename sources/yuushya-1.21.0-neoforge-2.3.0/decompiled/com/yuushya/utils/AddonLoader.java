package com.yuushya.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.yuushya.collision.CollisionFileReader;
import com.yuushya.collision.data.CollisionItem;
import com.yuushya.registries.YuushyaRegistryConfig;
import com.yuushya.registries.YuushyaRegistryData;
import dev.architectury.platform.Platform;
import java.io.BufferedReader;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.CodeSource;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.FilePackResources.FileResourcesSupplier;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.FallbackResourceManager;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AddonLoader {
   private static final Predicate<Path> ADDON_FILTER = path -> !Files.isDirectory(path) && path.getFileName().toString().endsWith(".yuushya.jar");
   private static final Predicate<ResourceLocation> JSON_FILTER = resourceLocation -> resourceLocation.getPath().endsWith(".json");
   private static final FallbackResourceManager YUUSHYA_MANAGER = new FallbackResourceManager(PackType.SERVER_DATA, "yuushya");

   private static Path classJarPath(String modId, Class<?>... clazz) {
      if (modId != null && Platform.getModIds().contains(modId)) {
         List<Path> paths = Platform.getMod(modId).getFilePaths();
         if (paths != null && !paths.isEmpty()) {
            for (Path res : paths) {
               if (!res.toString().isEmpty() && Files.isRegularFile(res)) {
                  return res;
               }
            }
         }
      }

      for (Class<?> cls : clazz) {
         CodeSource codeSource = cls.getProtectionDomain().getCodeSource();
         if (codeSource != null) {
            try {
               URL jarPath = codeSource.getLocation();
               return Paths.get(jarPath.toURI());
            } catch (URISyntaxException e) {
               e.printStackTrace();
            }
         }
      }

      return null;
   }

   public static void loadResource(String modId, Class<?>... clazz) {
      Path path = classJarPath(modId, clazz);
      if (path != null && Files.exists(path)) {
         PackResources packResource = (PackResources)(Files.isDirectory(path)
            ? new PathPackResources(new PackLocationInfo(path.getFileName().toString(), Component.empty(), PackSource.DEFAULT, Optional.empty()), path)
            : new FileResourcesSupplier(path)
               .openPrimary(new PackLocationInfo(path.getFileName().toString(), Component.empty(), PackSource.DEFAULT, Optional.empty())));

         try {
            YUUSHYA_MANAGER.push(packResource);
         } catch (Throwable var7) {
            if (packResource != null) {
               try {
                  packResource.close();
               } catch (Throwable var6) {
                  var7.addSuppressed(var6);
               }
            }

            throw var7;
         }

         if (packResource != null) {
            packResource.close();
         }
      }
   }

   public static void loadPackResource(Path folder) {
      try (Stream<Path> files = Files.list(folder).filter(ADDON_FILTER).sorted(Comparator.comparing(Path::toString))) {
         for (Path path : files.toList()) {
            PackResources packResource = new FileResourcesSupplier(path)
               .openPrimary(new PackLocationInfo(path.getFileName().toString(), Component.empty(), PackSource.DEFAULT, Optional.empty()));

            try {
               YUUSHYA_MANAGER.push(packResource);
            } catch (Throwable var10) {
               if (packResource != null) {
                  try {
                     packResource.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if (packResource != null) {
               packResource.close();
            }
         }
      } catch (IOException e) {
         e.printStackTrace();
      }
   }

   private static <V> List<Entry<ResourceLocation, V>> sortMapEntry(Set<Entry<ResourceLocation, V>> entrySet) {
      return entrySet.stream()
         .sorted(Comparator.<Entry<ResourceLocation, V>, String>comparing(a -> a.getKey().getPath()).thenComparing(a -> a.getKey().getNamespace()))
         .toList();
   }

   public static void getRegister() {
      for (Entry<ResourceLocation, Resource> entry : sortMapEntry(YUUSHYA_MANAGER.listResources("register", JSON_FILTER).entrySet())) {
         try {
            Resource resource = entry.getValue();

            try (BufferedReader reader = new BufferedReader(resource.openAsReader())) {
               JsonElement innerJson = JsonParser.parseReader(reader);
               YuushyaRegistryConfig.mergeYuushyaRegistryBlockClass(innerJson);
               YuushyaRegistryData YuushyaData = (YuushyaRegistryData)GsonTools.NormalGSON.fromJson(innerJson, YuushyaRegistryData.class);
               YuushyaRegistryConfig.addResultToRawMap(YuushyaData);
            }
         } catch (IOException e) {
            e.printStackTrace();
         }
      }
   }

   public static void getCollision() {
      for (Entry<ResourceLocation, Resource> entry : sortMapEntry(YUUSHYA_MANAGER.listResources("collision", JSON_FILTER).entrySet())) {
         try {
            ResourceLocation file = entry.getKey();
            ResourceLocation namespaceId1 = ResourceLocation.fromNamespaceAndPath(
               "yuushya", file.getPath().substring("collision/".length(), file.getPath().length() - ".json".length())
            );
            Resource resource = entry.getValue();

            try (BufferedReader reader = new BufferedReader(resource.openAsReader())) {
               JsonElement jsonElement = JsonParser.parseReader(reader);
               CollisionItem collision = (CollisionItem)GsonTools.NormalGSON.fromJson(jsonElement, CollisionItem.class);
               Map<String, VoxelShape> map = new HashMap<>();

               for (CollisionItem.Model variant : collision.blockstates) {
                  map.put(variant.variant, CollisionFileReader.getVoxelShape(variant));
               }

               CollisionFileReader.getCollisionMap().put(namespaceId1.toString(), map);
               if (collision.children != null) {
                  for (String namespaceId : collision.children) {
                     CollisionFileReader.getCollisionMap().put(namespaceId, map);
                  }
               }
            }
         } catch (IOException e) {
            e.printStackTrace();
         }
      }
   }
}
