package com.macatmovie.livingwind.client.particle;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.ParticleShelterContinuity;
import com.macatmovie.livingwind.client.ParticleWaterProtection;
import com.macatmovie.livingwind.client.ParticleWindFilter;
import com.macatmovie.livingwind.client.WindShelter;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.wind.WindMath;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

public final class AmbientPixelParticle extends TextureSheetParticle {
   private final float phaseA;
   private final float phaseB;
   private final float baseAlpha;
   private final float swayBias;
   private final float liftBias;
   private int lastShelteredTick = -1;
   private int lastShelteredX;
   private int lastShelteredY;
   private int lastShelteredZ;
   private float visualExposure = Float.NaN;
   private int visualExposureTick = -1;

   private float nativeExposure() {
      int now = WindShelter.shelterTick();
      int bx = Mth.floor(this.x);
      int by = Mth.floor(this.y);
      int bz = Mth.floor(this.z);
      float measured = WindShelter.trackedParticleExposureAt(this.x, this.y, this.z);
      if (measured >= 0.0F && measured < 0.2F) {
         this.lastShelteredTick = now;
         this.lastShelteredX = bx;
         this.lastShelteredY = by;
         this.lastShelteredZ = bz;
      }

      float target = ParticleShelterContinuity.resolve(
         measured, now, this.lastShelteredTick, bx, by, bz, this.lastShelteredX, this.lastShelteredY, this.lastShelteredZ
      );
      if (this.visualExposureTick != now) {
         this.visualExposure = ParticleShelterContinuity.easeVisualExposure(this.visualExposure, target);
         this.visualExposureTick = now;
      }

      return this.visualExposure;
   }

   private AmbientPixelParticle(ClientLevel level, double x, double y, double z, double red, double green, double blue, SpriteSet sprites) {
      super(level, x, y, z);
      this.pickSprite(sprites);
      this.hasPhysics = false;
      this.gravity = 0.0F;
      this.friction = 0.99F;
      int minLifetime = (Integer)ClientWindConfig.AMBIENT_LIFETIME_MIN_TICKS.get();
      int maxLifetime = Math.max(minLifetime, (Integer)ClientWindConfig.AMBIENT_LIFETIME_MAX_TICKS.get());
      this.lifetime = minLifetime + this.random.nextInt(maxLifetime - minLifetime + 1);
      this.quadSize = 0.026F + this.random.nextFloat() * 0.01F;
      this.phaseA = this.random.nextFloat() * (float) (Math.PI * 2);
      this.phaseB = this.random.nextFloat() * (float) (Math.PI * 2);
      this.baseAlpha = 0.58F + this.random.nextFloat() * 0.2F;
      this.swayBias = 0.78F + this.random.nextFloat() * 0.44F;
      this.liftBias = 0.78F + this.random.nextFloat() * 0.44F;
      this.setAlpha(0.0F);
      this.setColor(Mth.clamp((float)red, 0.0F, 1.0F), Mth.clamp((float)green, 0.0F, 1.0F), Mth.clamp((float)blue, 0.0F, 1.0F));
      float exposure = this.nativeExposure();
      float wind = ParticleWaterProtection.isSubmerged(this.x, this.y, this.z) ? 0.0F : ClientWindState.altitudeStrength() * exposure;
      double responseMultiplier = ParticleWindFilter.ambientWindResponseMultiplier();
      double initialScale = (0.025 + Math.min(wind, 1.6F) * 0.02) * responseMultiplier;
      this.xd = wind > 0.0F ? ClientWindState.altitudeWindX() * exposure * initialScale * WindMath.visualDriftBoost(wind) : 0.0;
      this.zd = wind > 0.0F ? ClientWindState.altitudeWindZ() * exposure * initialScale * WindMath.visualDriftBoost(wind) : 0.0;
      this.yd = 0.0045 + (this.random.nextDouble() - 0.5) * 0.006;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         boolean underwater = ParticleWaterProtection.isSubmerged(this.x, this.y, this.z);
         float wind = underwater ? 0.0F : ClientWindState.altitudeStrength() * this.nativeExposure();
         float turbulence = !underwater && !(wind <= 0.001F) ? ClientWindState.turbulence() : 0.0F;
         float cappedWind = Math.min(wind, 1.6F);
         double responseMultiplier = ParticleWindFilter.ambientWindResponseMultiplier();
         double targetSpeed = (0.026 + cappedWind * 0.042) * responseMultiplier;
         double radians = Math.toRadians(ClientWindState.directionDegrees());
         double unitX = -Math.sin(radians);
         double unitZ = Math.cos(radians);
         double perpX = -unitZ;
         double perpZ = unitX;
         double swayMultiplier = ParticleWindFilter.ambientSwayMultiplier();
         double swayWave = Math.sin(this.age * 0.055 + this.phaseA) * 0.72 + Math.sin(this.age * 0.021 + this.phaseB) * 0.28;
         double swayFraction = swayWave * this.swayBias * swayMultiplier * (0.035 + turbulence * 0.105 + ClientWindState.directionInstability() * 0.055);
         double alongPulse = 1.0 + Math.sin(this.age * 0.033 + this.phaseB) * turbulence * 0.055;
         double mainMagnitude = underwater ? 0.0 : cappedWind * targetSpeed * alongPulse * WindMath.visualDriftBoost(wind);
         double targetX = unitX * mainMagnitude + perpX * mainMagnitude * swayFraction;
         double targetZ = unitZ * mainMagnitude + perpZ * mainMagnitude * swayFraction;
         double steering = 0.055 + cappedWind * 0.025 + turbulence * 0.018;
         this.xd = this.xd + (targetX - this.xd) * steering;
         this.zd = this.zd + (targetZ - this.zd) * steering;
         if (underwater) {
            this.xd *= 0.65;
            this.zd *= 0.65;
         } else if (wind <= 0.001F) {
            this.xd *= 0.88;
            this.zd *= 0.88;
         }

         double liftMultiplier = ParticleWindFilter.ambientLiftMultiplier();
         double bob = Math.sin(this.age * 0.17 + this.phaseA) * 0.0028 + Math.sin(this.age * 0.061 + this.phaseB) * 0.0016;
         double windLift = (0.0038 + cappedWind * 0.0036 + turbulence * 0.0015) * this.liftBias * liftMultiplier;
         double stillAir = underwater ? 0.0 : 1.0 - Mth.clamp(wind / 0.35F, 0.0F, 1.0F);
         double targetY = underwater ? 0.0 : (windLift + bob) * (1.0 - stillAir) - 0.023 * stillAir;
         this.yd = this.yd + (targetY - this.yd) * 0.105;
         this.move(this.xd, this.yd, this.zd);
         this.xd *= 0.993;
         this.zd *= 0.993;
         this.yd *= 0.965;
         float fadeIn = Math.min(1.0F, this.age / 8.0F);
         float fadeOut = Math.min(1.0F, (this.lifetime - this.age) / 14.0F);
         this.setAlpha(this.baseAlpha * Math.max(0.0F, Math.min(fadeIn, fadeOut)));
      }
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public static final class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new AmbientPixelParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
