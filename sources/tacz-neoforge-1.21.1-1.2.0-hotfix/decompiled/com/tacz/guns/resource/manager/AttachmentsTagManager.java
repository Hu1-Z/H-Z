package com.tacz.guns.resource.manager;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.tacz.guns.GunMod;
import com.tacz.guns.resource.CommonAssetsManager;
import com.tacz.guns.resource.network.DataType;
import com.tacz.guns.util.ResourceScanner;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.jetbrains.annotations.NotNull;

public class AttachmentsTagManager extends SimplePreparableReloadListener<Map<ResourceLocation, List<JsonElement>>> implements INetworkCacheReloadListener {
   private final Map<ResourceLocation, Set<String>> tags = Maps.newHashMap();
   private final Map<ResourceLocation, Set<String>> allowAttachments = Maps.newHashMap();
   private final Gson gson = CommonAssetsManager.GSON;
   private final Marker marker = MarkerManager.getMarker("AllowTagManager");
   private final FileToIdConverter fileToIdConverter = FileToIdConverter.json("tacz_tags/attachments");
   protected Map<ResourceLocation, String> networkCache;

   @NotNull
   protected Map<ResourceLocation, List<JsonElement>> prepare(ResourceManager pResourceManager, ProfilerFiller pProfiler) {
      return ResourceScanner.scanDirectoryAll(pResourceManager, this.fileToIdConverter, this.gson);
   }

   protected void apply(Map<ResourceLocation, List<JsonElement>> pObject, ResourceManager pResourceManager, ProfilerFiller pProfiler) {
      this.tags.clear();
      this.allowAttachments.clear();
      Builder<ResourceLocation, String> builder = ImmutableMap.builder();

      for (Entry<ResourceLocation, List<JsonElement>> entry : pObject.entrySet()) {
         ResourceLocation id = entry.getKey();
         LinkedHashSet<String> merged = new LinkedHashSet<>();

         for (JsonElement element : entry.getValue()) {
            try {
               List<String> data = this.parseJson(element);
               if (data != null) {
                  if (data.stream().anyMatch(Objects::isNull)) {
                     throw new JsonParseException("Null value found in JSON data");
                  }

                  merged.addAll(data);
               }
            } catch (JsonParseException e) {
               GunMod.LOGGER.error(this.marker, "Failed to load data file {}", id, e);
            }
         }

         Set<String> ordered = Collections.unmodifiableSet(new LinkedHashSet<>(merged));
         if (id.getPath().startsWith("allow_attachments/") && id.getPath().length() > 18) {
            ResourceLocation gunId = id.withPath(id.getPath().substring(18));
            this.allowAttachments.put(gunId, ordered);
         } else {
            this.tags.put(id, ordered);
         }

         builder.put(entry.getKey(), this.gson.toJson(ordered));
      }

      this.networkCache = builder.build();
   }

   private List<String> parseJson(JsonElement element) {
      return (List<String>)this.gson.fromJson(element, new TypeToken<List<String>>() {});
   }

   @Override
   public Map<ResourceLocation, String> getNetworkCache() {
      return this.networkCache;
   }

   @Override
   public DataType getType() {
      return DataType.ATTACHMENT_TAGS;
   }

   public Set<String> getAttachmentTags(ResourceLocation registryName) {
      return this.tags.get(registryName);
   }

   public Set<String> getAllowAttachmentTags(ResourceLocation registryName) {
      return this.allowAttachments.get(registryName);
   }
}
