package com.tacz.guns.client.resource.pojo.display.gun;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;
import com.tacz.guns.resource.pojo.data.SmokeDirectionData;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;

public class MuzzleFlash {
   public static final ResourceLocation DEFAULT_FIRST_PERSON_FLASH = ResourceLocation.fromNamespaceAndPath("tacz", "muzzle_flash");
   public static final ResourceLocation DEFAULT_FIRST_PERSON_SMOKE = ResourceLocation.fromNamespaceAndPath("tacz", "muzzle_flash_smoke");
   public static final ResourceLocation DEFAULT_THIRD_PERSON_FLASH = ResourceLocation.fromNamespaceAndPath("tacz", "muzzle_flash");
   public static final ResourceLocation DEFAULT_THIRD_PERSON_SMOKE = ResourceLocation.fromNamespaceAndPath("tacz", "muzzle_flash_smoke");
   @SerializedName("type")
   private MuzzleFlash.Type type = MuzzleFlash.Type.DEFAULT;
   @SerializedName("texture")
   protected ResourceLocation texture = null;
   @SerializedName("scale")
   private float scale = 1.0F;
   @SerializedName("flash_light_level")
   private int flashLightLevel = 15;
   @SerializedName("first_person_flash")
   private ResourceLocation firstPersonFlash = DEFAULT_FIRST_PERSON_FLASH;
   @SerializedName("first_person_smoke")
   private ResourceLocation firstPersonSmoke = DEFAULT_FIRST_PERSON_SMOKE;
   @SerializedName("third_person_flash")
   private ResourceLocation thirdPersonFlash = DEFAULT_THIRD_PERSON_FLASH;
   @SerializedName("third_person_smoke")
   private ResourceLocation thirdPersonSmoke = DEFAULT_THIRD_PERSON_SMOKE;
   @SerializedName("initial_speed_scale")
   private float initialSpeedScale = 1.0F;
   @SerializedName("smoke_particle_count")
   private float smokeParticleCount = 0.0F;
   @SerializedName("smoke_scale")
   private float smokeScale = 0.0F;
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

   public MuzzleFlash.Type getType() {
      return this.type == null ? MuzzleFlash.Type.DEFAULT : this.type;
   }

   public boolean isRenew() {
      return this.getType() == MuzzleFlash.Type.RENEW;
   }

   public ResourceLocation getTexture() {
      return this.texture;
   }

   public float getScale() {
      return this.scale;
   }

   public int getFlashLightLevel() {
      return Math.max(0, Math.min(15, this.flashLightLevel));
   }

   @Nullable
   public ResourceLocation getFirstPersonFlashId() {
      return this.firstPersonFlash;
   }

   @Nullable
   public ResourceLocation getFirstPersonSmokeId() {
      return this.firstPersonSmoke;
   }

   @Nullable
   public ResourceLocation getThirdPersonFlashId() {
      return this.thirdPersonFlash;
   }

   @Nullable
   public ResourceLocation getThirdPersonSmokeId() {
      return this.thirdPersonSmoke;
   }

   public float getInitialSpeedScale() {
      return Float.isFinite(this.initialSpeedScale) ? this.initialSpeedScale : 1.0F;
   }

   public float getSmokeParticleCount() {
      return Float.isFinite(this.smokeParticleCount) ? this.smokeParticleCount : 0.0F;
   }

   public float getSmokeScale() {
      return Float.isFinite(this.smokeScale) && this.smokeScale > 0.0F ? this.smokeScale : 0.0F;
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

   public enum Type {
      @SerializedName("default")
      DEFAULT,
      @SerializedName("renew")
      RENEW;
   }
}
