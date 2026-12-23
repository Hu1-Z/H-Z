package com.raiiiden.packengine.client.geo;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.raiiiden.packengine.engine.anim.AnimationClip;
import com.raiiiden.packengine.engine.anim.AnimationLoader;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.engine.geo.GeoModelLoader;
import java.io.Reader;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public final class GeoAssets {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Map<ResourceLocation, Optional<GeoModel>> MODELS = new ConcurrentHashMap<>();
   private static final Map<ResourceLocation, Map<String, AnimationClip>> ANIMATIONS = new ConcurrentHashMap<>();

   private GeoAssets() {
   }

   @Nullable
   public static GeoModel model(ResourceLocation location) {
      return location == null ? null : MODELS.computeIfAbsent(location, GeoAssets::loadModel).orElse(null);
   }

   public static Map<String, AnimationClip> animations(@Nullable ResourceLocation location) {
      return location == null ? Map.of() : ANIMATIONS.computeIfAbsent(location, GeoAssets::loadAnimations);
   }

   public static void clear() {
      MODELS.clear();
      ANIMATIONS.clear();
   }

   private static Optional<GeoModel> loadModel(ResourceLocation location) {
      JsonObject json = read(location);
      if (json == null) {
         return Optional.empty();
      }

      try {
         return Optional.of(GeoModelLoader.load(json));
      } catch (RuntimeException e) {
         LOGGER.error("PackEngine: could not bake geometry {}", location, e);
         return Optional.empty();
      }
   }

   private static Map<String, AnimationClip> loadAnimations(ResourceLocation location) {
      JsonObject json = read(location);
      if (json == null) {
         return Map.of();
      }

      try {
         return AnimationLoader.load(json, warning -> LOGGER.warn("PackEngine: {} ({})", warning, location));
      } catch (RuntimeException e) {
         LOGGER.error("PackEngine: could not load animations {}", location, e);
         return Map.of();
      }
   }

   @Nullable
   private static JsonObject read(ResourceLocation location) {
      Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(location);
      if (resource.isEmpty()) {
         LOGGER.error("PackEngine: missing resource {}", location);
         return null;
      }

      try (Reader reader = resource.get().openAsReader()) {
         return JsonParser.parseReader(reader).getAsJsonObject();
      } catch (Exception e) {
         LOGGER.error("PackEngine: could not read {}", location, e);
         return null;
      }
   }
}
