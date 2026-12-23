package com.tacz.guns.resource.manager;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.tacz.guns.GunMod;
import com.tacz.guns.resource.CommonAssetsManager;
import com.tacz.guns.resource.pojo.data.loot.LootTableInjection;
import com.tacz.guns.util.ResourceScanner;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.jetbrains.annotations.NotNull;

public class LootInjectionManager extends SimplePreparableReloadListener<Map<ResourceLocation, List<JsonElement>>> {
   private final Map<ResourceLocation, List<LootTableInjection>> injections = Maps.newHashMap();
   private final Gson gson = CommonAssetsManager.GSON;
   private final Marker marker = MarkerManager.getMarker("LootInjection");
   private final FileToIdConverter fileToIdConverter = FileToIdConverter.json("tacz_loot_injectors");

   @NotNull
   protected Map<ResourceLocation, List<JsonElement>> prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
      return ResourceScanner.scanDirectoryAll(resourceManager, this.fileToIdConverter, this.gson);
   }

   protected void apply(Map<ResourceLocation, List<JsonElement>> object, ResourceManager resourceManager, ProfilerFiller profiler) {
      this.injections.clear();

      for (Entry<ResourceLocation, List<JsonElement>> entry : object.entrySet()) {
         ResourceLocation id = entry.getKey();

         for (JsonElement element : entry.getValue()) {
            try {
               LootTableInjection injection = LootTableInjection.fromJson(id, element);

               for (ResourceLocation lootTable : injection.lootTables()) {
                  this.injections.computeIfAbsent(lootTable, key -> new ArrayList<>()).add(injection);
               }
            } catch (RuntimeException e) {
               GunMod.LOGGER.error(this.marker, "Failed to load loot injection {}; skipping", id, e);
            }
         }
      }
   }

   public List<LootTableInjection> getInjections(ResourceLocation lootTable) {
      return this.injections.getOrDefault(lootTable, Collections.emptyList());
   }
}
