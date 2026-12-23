package com.raiiiden.packengine.pack.resource;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PackResources.ResourceOutput;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.resources.IoSupplier;
import org.jetbrains.annotations.Nullable;

public class PackEngineVirtualPack implements PackResources {
   private final PackLocationInfo location;
   private final PackType type;
   private final Map<ResourceLocation, byte[]> files;

   public PackEngineVirtualPack(String packId, PackType type, Supplier<Map<ResourceLocation, byte[]>> files) {
      this(PackEngineExternalResourcePack.location(packId), type, files);
   }

   public PackEngineVirtualPack(PackLocationInfo location, PackType type, Supplier<Map<ResourceLocation, byte[]>> files) {
      this.location = location;
      this.type = type;
      this.files = Map.copyOf(files.get());
   }

   @Nullable
   public IoSupplier<InputStream> getRootResource(String... elements) {
      return null;
   }

   @Nullable
   public IoSupplier<InputStream> getResource(PackType packType, ResourceLocation location) {
      if (packType != this.type) {
         return null;
      }

      byte[] data = this.files.get(location);
      return data == null ? null : () -> new ByteArrayInputStream(data);
   }

   public void listResources(PackType packType, String namespace, String path, ResourceOutput output) {
      if (packType == this.type) {
         String dir = !path.isEmpty() && !path.endsWith("/") ? path + "/" : path;
         this.files.forEach((location, data) -> {
            if (location.getNamespace().equals(namespace)) {
               if (location.getPath().startsWith(dir)) {
                  output.accept(location, (IoSupplier)() -> new ByteArrayInputStream(data));
               }
            }
         });
      }
   }

   public Set<String> getNamespaces(PackType packType) {
      if (packType != this.type) {
         return Set.of();
      }

      Set<String> namespaces = new HashSet<>();

      for (ResourceLocation location : this.files.keySet()) {
         namespaces.add(location.getNamespace());
      }

      return namespaces;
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
}
