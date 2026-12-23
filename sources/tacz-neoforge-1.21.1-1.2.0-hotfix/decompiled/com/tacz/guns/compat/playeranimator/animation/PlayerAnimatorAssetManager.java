package com.tacz.guns.compat.playeranimator.animation;

import com.google.common.collect.Maps;
import com.google.gson.JsonParseException;
import com.tacz.guns.GunMod;
import dev.kosmx.playerAnim.api.IPlayable;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import dev.kosmx.playerAnim.minecraftApi.codec.AnimationCodecs;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

public class PlayerAnimatorAssetManager extends SimplePreparableReloadListener<Map<ResourceLocation, HashMap<String, KeyframeAnimation>>> {
   private static PlayerAnimatorAssetManager INSTANCE;
   private final FileToIdConverter filetoidconverter = new FileToIdConverter("player_animator", ".json");
   private final HashMap<ResourceLocation, HashMap<String, KeyframeAnimation>> animations = new HashMap<>();

   public static PlayerAnimatorAssetManager get() {
      if (INSTANCE == null) {
         INSTANCE = new PlayerAnimatorAssetManager();
      }

      return INSTANCE;
   }

   void putAnimation(ResourceLocation id, InputStream stream) throws IOException {
      for (IPlayable playable : AnimationCodecs.deserialize("json", stream)) {
         if (playable instanceof KeyframeAnimation animation && animation.extraData.get("name") instanceof String text) {
            String name = PlayerAnimationRegistry.serializeTextToString(text).toLowerCase(Locale.ENGLISH);
            this.animations.computeIfAbsent(id, k -> Maps.newHashMap()).put(name, PlayerAnimatorEasing.restoreLegacyEasing(animation));
         }
      }
   }

   Optional<KeyframeAnimation> getAnimations(ResourceLocation id, String name) {
      HashMap<String, KeyframeAnimation> animationHashMap = this.animations.get(id);
      return animationHashMap == null ? Optional.empty() : Optional.ofNullable(animationHashMap.get(name));
   }

   public boolean containsKey(ResourceLocation id) {
      return this.animations.containsKey(id);
   }

   public void clearAll() {
      this.animations.clear();
   }

   protected Map<ResourceLocation, HashMap<String, KeyframeAnimation>> prepare(ResourceManager manager, ProfilerFiller profiler) {
      Map<ResourceLocation, HashMap<String, KeyframeAnimation>> output = Maps.newHashMap();

      for (Entry<ResourceLocation, Resource> entry : this.filetoidconverter.listMatchingResources(manager).entrySet()) {
         ResourceLocation resourcelocation = entry.getKey();
         ResourceLocation resourcelocation1 = this.filetoidconverter.fileToId(resourcelocation);

         try (InputStream stream = entry.getValue().open()) {
            for (IPlayable playable : AnimationCodecs.deserialize("json", stream)) {
               if (playable instanceof KeyframeAnimation animation && animation.extraData.get("name") instanceof String text) {
                  String name = PlayerAnimationRegistry.serializeTextToString(text).toLowerCase(Locale.ENGLISH);
                  output.computeIfAbsent(resourcelocation1, k -> Maps.newHashMap()).put(name, PlayerAnimatorEasing.restoreLegacyEasing(animation));
               }
            }
         } catch (IllegalArgumentException | IOException | JsonParseException jsonparseexception) {
            GunMod.LOGGER.warn("Failed to player animation file: {}, entry: {}", resourcelocation, entry);
         }
      }

      return output;
   }

   protected void apply(Map<ResourceLocation, HashMap<String, KeyframeAnimation>> map, ResourceManager manager, ProfilerFiller profiler) {
      this.animations.clear();
      this.animations.putAll(map);
   }
}
