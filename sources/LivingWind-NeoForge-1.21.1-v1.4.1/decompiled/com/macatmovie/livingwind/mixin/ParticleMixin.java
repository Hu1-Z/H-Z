package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.AtmosphericsDustCompat;
import com.macatmovie.livingwind.client.BiomeParticleWeatherWindCompat;
import com.macatmovie.livingwind.client.JadensNetherExpansionParticleCompat;
import com.macatmovie.livingwind.client.ParticleShelterContinuity;
import com.macatmovie.livingwind.client.ParticleWaterProtection;
import com.macatmovie.livingwind.client.ParticleWindFilter;
import com.macatmovie.livingwind.client.ScorchfulDustCompat;
import com.macatmovie.livingwind.client.SkyLandsParticleWindCompat;
import com.macatmovie.livingwind.client.access.WindParticleAccess;
import net.minecraft.client.particle.Particle;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Particle.class)
public abstract class ParticleMixin implements WindParticleAccess {
   @Shadow
   protected double x;
   @Shadow
   protected double y;
   @Shadow
   protected double z;
   @Shadow
   protected double xd;
   @Shadow
   protected double zd;
   @Shadow
   protected boolean onGround;
   @Unique
   @Nullable
   private ResourceLocation livingwind$particleType;
   @Unique
   private boolean livingwind$skylandsSourceAnchored;
   @Unique
   private boolean livingwind$scorchfulStormDust;
   @Unique
   private boolean livingwind$particularLeafSettled;
   @Unique
   private int livingwind$lastShelteredTick = -1;
   @Unique
   private int livingwind$lastShelteredX;
   @Unique
   private int livingwind$lastShelteredY;
   @Unique
   private int livingwind$lastShelteredZ;
   @Unique
   private int livingwind$exposureTick = -1;
   @Unique
   private double livingwind$exposureX;
   @Unique
   private double livingwind$exposureY;
   @Unique
   private double livingwind$exposureZ;
   @Unique
   private float livingwind$exposureValue;
   @Unique
   private float livingwind$visualExposure = Float.NaN;
   @Unique
   private int livingwind$visualExposureTick = -1;

   @Override
   public void livingwind$setSkylandsSourceAnchored(boolean anchored) {
      this.livingwind$skylandsSourceAnchored = anchored;
   }

   @Override
   public void livingwind$setScorchfulStormDust(boolean value) {
      this.livingwind$scorchfulStormDust = value;
   }

   @Override
   public boolean livingwind$isScorchfulStormDust() {
      return this.livingwind$scorchfulStormDust;
   }

   @Override
   public boolean livingwind$isSkylandsSourceAnchored() {
      return this.livingwind$skylandsSourceAnchored;
   }

   @Override
   public void livingwind$setParticleType(@Nullable ResourceLocation id) {
      this.livingwind$particleType = id;
   }

   @Nullable
   @Override
   public ResourceLocation livingwind$getParticleType() {
      return this.livingwind$particleType;
   }

   @Override
   public double livingwind$getPositionX() {
      return this.x;
   }

   @Override
   public double livingwind$getPositionY() {
      return this.y;
   }

   @Override
   public double livingwind$getPositionZ() {
      return this.z;
   }

   @Override
   public double livingwind$getVelocityX() {
      return this.xd;
   }

   @Override
   public double livingwind$getVelocityZ() {
      return this.zd;
   }

   @Override
   public boolean livingwind$isOnGround() {
      return this.onGround;
   }

   @Override
   public void livingwind$setHorizontalVelocity(double x, double z) {
      this.xd = x;
      this.zd = z;
   }

   @Override
   public int livingwind$getLastShelteredTick() {
      return this.livingwind$lastShelteredTick;
   }

   @Override
   public int livingwind$getLastShelteredX() {
      return this.livingwind$lastShelteredX;
   }

   @Override
   public int livingwind$getLastShelteredY() {
      return this.livingwind$lastShelteredY;
   }

   @Override
   public int livingwind$getLastShelteredZ() {
      return this.livingwind$lastShelteredZ;
   }

   @Override
   public void livingwind$rememberSheltered(int tick, int x, int y, int z) {
      this.livingwind$lastShelteredTick = tick;
      this.livingwind$lastShelteredX = x;
      this.livingwind$lastShelteredY = y;
      this.livingwind$lastShelteredZ = z;
   }

   @Override
   public float livingwind$cachedExposure(int tick, double px, double py, double pz) {
      return this.livingwind$exposureTick == tick && this.livingwind$exposureX == px && this.livingwind$exposureY == py && this.livingwind$exposureZ == pz
         ? this.livingwind$exposureValue
         : Float.NaN;
   }

   @Override
   public void livingwind$storeExposure(int tick, double px, double py, double pz, float exposure) {
      this.livingwind$exposureTick = tick;
      this.livingwind$exposureX = px;
      this.livingwind$exposureY = py;
      this.livingwind$exposureZ = pz;
      this.livingwind$exposureValue = exposure;
   }

   @Override
   public float livingwind$easeExposure(float target, int tick) {
      if (this.livingwind$visualExposureTick == tick) {
         return this.livingwind$visualExposure;
      }

      if (this.livingwind$visualExposureTick >= 0 && tick >= this.livingwind$visualExposureTick && tick - this.livingwind$visualExposureTick <= 20) {
         this.livingwind$visualExposure = ParticleShelterContinuity.easeVisualExposure(this.livingwind$visualExposure, target);
      } else {
         this.livingwind$visualExposure = target;
      }

      this.livingwind$visualExposureTick = tick;
      return this.livingwind$visualExposure;
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void livingwind$applyPrettyRainVelocity(CallbackInfo ci) {
      if (!ParticleWindFilter.usesPrettyRainVelocityCompat(this.livingwind$particleType)
            && !ParticleWindFilter.usesPrettyRainDirectionOnlyCompat(this.livingwind$particleType)
         || !ParticleWaterProtection.isSubmerged(this.x, this.y, this.z)) {
         if (ParticleWindFilter.usesPrettyRainVelocityCompat(this.livingwind$particleType)) {
            this.xd = ParticleWindFilter.prettyRainVelocityX(this.x, this.y, this.z);
            this.zd = ParticleWindFilter.prettyRainVelocityZ(this.x, this.y, this.z);
         } else if (ParticleWindFilter.usesLegacyParticleRainSnowCompat(this.livingwind$particleType, (Particle)this)) {
            this.xd = ParticleWindFilter.legacyParticleRainSnowVelocityX(this.x, this.y, this.z);
            this.zd = ParticleWindFilter.legacyParticleRainSnowVelocityZ(this.x, this.y, this.z);
         } else if (ParticleWindFilter.usesPrettyRainDirectionOnlyCompat(this.livingwind$particleType)) {
            ParticleWindFilter.orientPrettyRainDirectionOnly(this);
         }
      }
   }

   @Unique
   private boolean livingwind$skipGroundedParticularLeafWind() {
      if (this.livingwind$particularLeafSettled) {
         return true;
      } else if (this.onGround && ParticleWindFilter.isParticularLeaf(this.livingwind$particleType)) {
         this.livingwind$particularLeafSettled = true;
         return true;
      } else {
         return false;
      }
   }

   @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private double livingwind$applyWindX(double movementX) {
      if (this.livingwind$skipGroundedParticularLeafWind()) {
         return movementX;
      }

      if (this.livingwind$particleType != null && "fallingleavesplus".equals(this.livingwind$particleType.getNamespace())) {
         return movementX;
      }

      double skylands = SkyLandsParticleWindCompat.replacementX(this.livingwind$particleType, (Particle)this);
      if (!Double.isNaN(skylands)) {
         return skylands;
      }

      double biomeWeather = BiomeParticleWeatherWindCompat.replacementX(this.livingwind$particleType, (Particle)this);
      if (!Double.isNaN(biomeWeather)) {
         return biomeWeather;
      }

      double scorchful = ScorchfulDustCompat.replacementX(this.livingwind$particleType, (Particle)this);
      if (!Double.isNaN(scorchful)) {
         return scorchful;
      }

      double atmospherics = AtmosphericsDustCompat.replacementX(this.livingwind$particleType, (Particle)this);
      if (!Double.isNaN(atmospherics)) {
         return atmospherics;
      }

      double jne = JadensNetherExpansionParticleCompat.replacementX(this.livingwind$particleType, (Particle)this);
      return !Double.isNaN(jne) ? jne : movementX + ParticleWindFilter.offsetX(this.livingwind$particleType, (Particle)this);
   }

   @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true, ordinal = 2)
   private double livingwind$applyWindZ(double movementZ) {
      if (this.livingwind$skipGroundedParticularLeafWind()) {
         return movementZ;
      }

      if (this.livingwind$particleType != null && "fallingleavesplus".equals(this.livingwind$particleType.getNamespace())) {
         return movementZ;
      }

      double skylands = SkyLandsParticleWindCompat.replacementZ(this.livingwind$particleType, (Particle)this);
      if (!Double.isNaN(skylands)) {
         return skylands;
      }

      double biomeWeather = BiomeParticleWeatherWindCompat.replacementZ(this.livingwind$particleType, (Particle)this);
      if (!Double.isNaN(biomeWeather)) {
         return biomeWeather;
      }

      double scorchful = ScorchfulDustCompat.replacementZ(this.livingwind$particleType, (Particle)this);
      if (!Double.isNaN(scorchful)) {
         return scorchful;
      }

      double atmospherics = AtmosphericsDustCompat.replacementZ(this.livingwind$particleType, (Particle)this);
      if (!Double.isNaN(atmospherics)) {
         return atmospherics;
      }

      double jne = JadensNetherExpansionParticleCompat.replacementZ(this.livingwind$particleType, (Particle)this);
      return !Double.isNaN(jne) ? jne : movementZ + ParticleWindFilter.offsetZ(this.livingwind$particleType, (Particle)this);
   }
}
