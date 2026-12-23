package com.raiiiden.packengine.pack.resource;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PackResources.ResourceOutput;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jetbrains.annotations.Nullable;

public class PackEngineExternalResourcePack implements PackResources {
   private final PackLocationInfo location;
   private final Map<String, Path> roots;
   private final PackType type;

   public PackEngineExternalResourcePack(String packId, Map<String, Path> roots) {
      this(packId, roots, PackType.CLIENT_RESOURCES);
   }

   public PackEngineExternalResourcePack(String packId, Map<String, Path> roots, PackType type) {
      this(location(packId), roots, type);
   }

   public PackEngineExternalResourcePack(PackLocationInfo location, Map<String, Path> roots) {
      this(location, roots, PackType.CLIENT_RESOURCES);
   }

   public PackEngineExternalResourcePack(PackLocationInfo location, Map<String, Path> roots, PackType type) {
      this.location = location;
      this.roots = roots;
      this.type = type;
   }

   public static PackLocationInfo location(String packId) {
      return new PackLocationInfo(packId, Component.literal(packId), PackSource.DEFAULT, Optional.empty());
   }

   @Nullable
   public IoSupplier<InputStream> getRootResource(String... elements) {
      return null;
   }

   @Nullable
   public IoSupplier<InputStream> getResource(PackType packType, ResourceLocation location) {
      if (packType != this.type) {
         return null;
      } else {
         Path root = this.roots.get(location.getNamespace());
         if (root == null) {
            return null;
         } else {
            Path file = resolve(root, location.getPath());
            if (this.type == PackType.CLIENT_RESOURCES && "sounds.json".equals(location.getPath()) && !Files.isRegularFile(file)) {
               byte[] synthesized = synthesizeSoundsJson(root, location.getNamespace());
               return synthesized == null ? null : () -> new ByteArrayInputStream(synthesized);
            } else {
               return !Files.isRegularFile(file) ? null : () -> Files.newInputStream(file);
            }
         }
      }
   }

   @Nullable
   private static byte[] synthesizeSoundsJson(Path root, String namespace) {
      Path soundsDir = resolve(root, "sounds");
      if (!Files.isDirectory(soundsDir)) {
         return null;
      }

      JsonObject doc = new JsonObject();

      try (Stream<Path> files = Files.walk(soundsDir)) {
         files.filter(x$0 -> Files.isRegularFile(x$0)).filter(p -> p.getFileName().toString().toLowerCase().endsWith(".ogg")).forEach(p -> {
            String relative = soundsDir.relativize(p).toString().replace('\\', '/');
            String event = relative.substring(0, relative.length() - ".ogg".length());
            JsonArray soundList = new JsonArray();
            soundList.add(namespace + ":" + event);
            JsonObject entry = new JsonObject();
            entry.add("sounds", soundList);
            doc.add(event, entry);
         });
      } catch (IOException e) {
         System.err.println("[PackEngine] Error generating sounds.json for '" + namespace + "': " + e.getMessage());
         return null;
      }

      return doc.size() == 0 ? null : doc.toString().getBytes(StandardCharsets.UTF_8);
   }

   public void listResources(PackType packType, String namespace, String path, ResourceOutput output) {
      if (packType == this.type) {
         Path root = this.roots.get(namespace);
         if (root != null) {
            Path searchDir = resolve(root, path);
            if (Files.isDirectory(searchDir)) {
               try (Stream<Path> files = Files.walk(searchDir)) {
                  files.filter(x$0 -> Files.isRegularFile(x$0)).forEach(file -> {
                     String relative = root.relativize(file).toString().replace('\\', '/');
                     output.accept(ResourceLocation.fromNamespaceAndPath(namespace, relative), (IoSupplier)() -> Files.newInputStream(file));
                  });
               } catch (IOException e) {
                  System.err.println("[PackEngine] Error listing resources for '" + namespace + "': " + e.getMessage());
               }
            }
         }
      }
   }

   public Set<String> getNamespaces(PackType packType) {
      return packType != this.type ? Set.of() : this.roots.keySet();
   }

   @Nullable
   public <T> T getMetadataSection(MetadataSectionSerializer<T> deserializer) {
      return null;
   }

   public PackLocationInfo location() {
      return this.location;
   }

   public void close() {
   }

   private static Path resolve(Path root, String resourcePath) {
      Path result = root;

      for (String segment : resourcePath.split("/")) {
         if (!segment.isEmpty()) {
            result = result.resolve(segment);
         }
      }

      return result;
   }
}
