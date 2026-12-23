package com.copycatsplus.copycats.config;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import org.jetbrains.annotations.ApiStatus.Internal;

public class CFeatureCategories extends SyncConfigBase {
   final Map<FeatureCategory, ConfigValue<Boolean>> toggles = new HashMap<>();
   Map<FeatureCategory, Boolean> synchronizedToggles;

   public String getName() {
      return "feature_categories";
   }

   public void registerAll(Builder builder) {
      for (FeatureCategory r : FeatureCategory.values()) {
         builder.comment(new String[]{".", r.getDescription()});
         this.toggles.put(r, builder.define(r.getSerializedName(), true));
      }
   }

   @Internal
   public boolean isEnabled(FeatureCategory category) {
      if (this.synchronizedToggles != null) {
         Boolean synced = this.synchronizedToggles.get(category);
         if (synced != null) {
            return synced;
         }
      }

      ConfigValue<Boolean> value = this.toggles.get(category);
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
         FeatureCategory category = FeatureCategory.byName(key);
         this.synchronizedToggles.put(category, nbt.getBoolean(key));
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
