package com.tacz.guns.resource.pojo.data.attachment;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.tacz.guns.api.modifier.JsonProperty;
import com.tacz.guns.resource.pojo.data.SmokeDirectionData;
import java.util.Map;
import javax.annotation.Nullable;

public class AttachmentData {
   @Expose(serialize = false, deserialize = false)
   private Map<String, JsonProperty<?>> modifier = Maps.newHashMap();
   @SerializedName("weight")
   private float weight = 0.0F;
   @SerializedName("extended_mag_level")
   private int extendedMagLevel = 0;
   @SerializedName("flash_hider")
   @Nullable
   private Float flashHider = null;
   @SerializedName("smoke_hider")
   @Nullable
   private Float smokeHider = null;
   @SerializedName("smoke_speed_scale")
   @Nullable
   private Float smokeSpeedScale = null;
   @SerializedName("smoke_count_scale")
   @Nullable
   private Float smokeCountScale = null;
   @SerializedName("smoke_direction")
   @Nullable
   private JsonElement smokeDirection = null;
   @SerializedName("smoke_directions")
   @Nullable
   private JsonElement smokeDirections = null;
   @SerializedName("smoke_spread_angle")
   @Nullable
   private Float smokeSpreadAngle = null;
   @SerializedName("smoke_spread")
   @Nullable
   private Float smokeSpread = null;
   @SerializedName("melee")
   @Nullable
   private MeleeData meleeData = null;

   public float getWeight() {
      return this.weight;
   }

   public int getExtendedMagLevel() {
      return this.extendedMagLevel;
   }

   public boolean hasFlashHider() {
      return this.flashHider != null && Float.isFinite(this.flashHider) && this.flashHider >= 0.0F;
   }

   public float getFlashHider() {
      return this.hasFlashHider() ? this.flashHider : 1.0F;
   }

   public boolean hasSmokeHider() {
      return this.smokeHider != null && Float.isFinite(this.smokeHider) && this.smokeHider >= 0.0F;
   }

   public float getSmokeHider() {
      return this.hasSmokeHider() ? this.smokeHider : 1.0F;
   }

   public boolean hasSmokeSpeedScale() {
      return this.smokeSpeedScale != null && Float.isFinite(this.smokeSpeedScale) && this.smokeSpeedScale >= 0.0F;
   }

   public float getSmokeSpeedScale() {
      return this.hasSmokeSpeedScale() ? this.smokeSpeedScale : 1.0F;
   }

   public boolean hasSmokeCountScale() {
      return this.smokeCountScale != null && Float.isFinite(this.smokeCountScale) && this.smokeCountScale >= 0.0F;
   }

   public float getSmokeCountScale() {
      return this.hasSmokeCountScale() ? this.smokeCountScale : 1.0F;
   }

   @Nullable
   public float[][] getSmokeDirections() {
      return SmokeDirectionData.parseDirections(this.smokeDirection);
   }

   public float getSmokeSpread() {
      return SmokeDirectionData.parseSpread(this.smokeSpread);
   }

   @Nullable
   public SmokeDirectionData.Config getSmokeDirectionConfig() {
      return SmokeDirectionData.parse(this.smokeDirections, this.smokeSpreadAngle, this.smokeDirection, this.smokeSpread);
   }

   @Nullable
   public MeleeData getMeleeData() {
      return this.meleeData;
   }

   public void addModifier(String id, JsonProperty<?> jsonProperty) {
      this.modifier.put(id, jsonProperty);
   }

   public Map<String, JsonProperty<?>> getModifier() {
      return this.modifier;
   }
}
