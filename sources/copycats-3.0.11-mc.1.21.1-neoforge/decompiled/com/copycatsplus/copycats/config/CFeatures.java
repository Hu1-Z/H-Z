package com.copycatsplus.copycats.config;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import org.jetbrains.annotations.ApiStatus.Internal;

public class CFeatures extends SyncConfigBase {
   final Map<ResourceLocation, ConfigValue<Boolean>> toggles = new HashMap<>();
   Map<ResourceLocation, Boolean> synchronizedToggles;

   public String getName() {
      return "features";
   }

   public void registerAll(Builder builder) {
      FeatureToggle.TOGGLEABLE_FEATURES.forEach(r -> this.toggles.put(r, builder.define(r.getPath(), true)));
   }

   @Internal
   public boolean hasToggle(ResourceLocation key) {
      return this.synchronizedToggles != null && this.synchronizedToggles.containsKey(key) || this.toggles.containsKey(key);
   }

   @Internal
   public boolean isEnabled(ResourceLocation key) {
      if (this.synchronizedToggles != null) {
         Boolean synced = this.synchronizedToggles.get(key);
         if (synced != null) {
            return synced;
         }
      }

      ConfigValue<Boolean> value = this.toggles.get(key);
      return value != null ? (Boolean)value.get() : true;
   }

   @Override
   public void onLoad() {
      super.onLoad();
      FeatureToggle.refreshItemVisibility();
   }

   @Override
   public void onReload() {
      super.onReload();
      FeatureToggle.refreshItemVisibility();
   }

   @Override
   protected void readSyncConfig(CompoundTag nbt) {
      this.synchronizedToggles = new HashMap<>();

      for (String key : nbt.getAllKeys()) {
         ResourceLocation location = ResourceLocation.parse(key);
         this.synchronizedToggles.put(location, nbt.getBoolean(key));
      }

      FeatureToggle.refreshItemVisibility();
   }

   @Override
   protected Type type() {
      return Type.COMMON;
   }

   @Override
   protected void writeSyncConfig(CompoundTag nbt) {
      this.toggles.forEach((key, value) -> nbt.putBoolean(key.toString(), (Boolean)value.get()));
   }
}
