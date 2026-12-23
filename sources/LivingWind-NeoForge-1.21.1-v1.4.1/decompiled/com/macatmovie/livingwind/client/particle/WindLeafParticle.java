package com.macatmovie.livingwind.client.particle;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.ParticleShelterContinuity;
import com.macatmovie.livingwind.client.ParticleWaterProtection;
import com.macatmovie.livingwind.client.WindShelter;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.wind.WindMath;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class WindLeafParticle extends TextureSheetParticle {
   private static final double NEEDLE_WIND_DRIFT = 0.4;
   private static final double NEEDLE_LIFT = 0.14;
   private static final double NEEDLE_FALL_ACCELERATION = -0.02;
   private static final double NEEDLE_EDDY = 0.12;
   private static final double NEEDLE_GROUND_HOP = 0.3;
   private final boolean grassFragment;
   private final boolean coniferNeedles;
   private final boolean petalFragment;
   private final float phase;
   private final float phase2;
   private final float wobble;
   private final float windAffinity;
   private final float spinX;
   private final float spinY;
   private final float spinZ;
   private float pitchAngle;
   private float prevPitchAngle;
   private float yawAngle;
   private float prevYawAngle;
   private float rollAngle;
   private float prevRollAngle;
   private int groundTicks;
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

   private WindLeafParticle(
      ClientLevel level,
      double x,
      double y,
      double z,
      double red,
      double green,
      double blue,
      SpriteSet spriteSet,
      boolean grassFragment,
      boolean coniferNeedles,
      boolean petalFragment
   ) {
      super(level, x, y, z);
      this.grassFragment = grassFragment;
      this.coniferNeedles = coniferNeedles;
      this.petalFragment = petalFragment;
      this.pickSprite(spriteSet);
      this.quadSize = grassFragment
         ? 0.065F + this.random.nextFloat() * 0.045F
         : (petalFragment ? 0.088F + this.random.nextFloat() * 0.045F : 0.105F + this.random.nextFloat() * 0.055F);
      this.lifetime = grassFragment ? 65 + this.random.nextInt(85) : (petalFragment ? 78 + this.random.nextInt(78) : 95 + this.random.nextInt(100));
      this.hasPhysics = true;
      this.gravity = 0.0F;
      this.friction = 0.98F;
      this.setColor(Mth.clamp((float)red, 0.0F, 1.0F), Mth.clamp((float)green, 0.0F, 1.0F), Mth.clamp((float)blue, 0.0F, 1.0F));
      this.alpha = 0.0F;
      this.phase = this.random.nextFloat() * (float) (Math.PI * 2);
      this.phase2 = this.random.nextFloat() * (float) (Math.PI * 2);
      this.wobble = 0.7F + this.random.nextFloat() * 0.65F;
      this.windAffinity = 0.72F + this.random.nextFloat() * 0.6F;
      this.spinX = (this.random.nextBoolean() ? 1 : -1) * (0.046F + this.random.nextFloat() * 0.065F);
      this.spinY = (this.random.nextBoolean() ? 1 : -1) * (0.032F + this.random.nextFloat() * 0.06F);
      this.spinZ = (this.random.nextBoolean() ? 1 : -1) * (0.05F + this.random.nextFloat() * 0.09F);
      this.pitchAngle = this.random.nextFloat() * (float) (Math.PI * 2);
      this.yawAngle = this.random.nextFloat() * (float) (Math.PI * 2);
      this.rollAngle = this.random.nextFloat() * (float) (Math.PI * 2);
      float exposure = this.nativeExposure();
      float w = ParticleWaterProtection.isSubmerged(this.x, this.y, this.z) ? 0.0F : ClientWindState.altitudeStrength() * exposure;
      double foliageWindBoost = (grassFragment ? 1.0 : (petalFragment ? 1.16 : 1.3)) * (coniferNeedles ? 0.4 : 1.0);
      double initialDriftBoost = WindMath.visualDriftBoost(w) * foliageWindBoost;
      this.xd = w > 0.0F ? ClientWindState.altitudeWindX() * exposure * (0.085 + w * 0.025) * initialDriftBoost : 0.0;
      this.zd = w > 0.0F ? ClientWindState.altitudeWindZ() * exposure * (0.085 + w * 0.025) * initialDriftBoost : 0.0;
      this.yd = (this.random.nextDouble() - 0.5) * 0.025;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.prevPitchAngle = this.pitchAngle;
         this.prevYawAngle = this.yawAngle;
         this.prevRollAngle = this.rollAngle;
         boolean underwater = ParticleWaterProtection.isSubmerged(this.x, this.y, this.z);
         float observedWind = underwater ? 0.0F : Mth.clamp(ClientWindState.altitudeStrength() * this.nativeExposure(), 0.0F, 2.5F);
         float wind = Math.min(observedWind, 1.8F);
         float turbulence = !underwater && !(wind <= 0.001F) ? ClientWindState.turbulence() : 0.0F;
         double power = (Double)ClientWindConfig.LEAF_PARTICLE_WIND_RESPONSE.get()
            * this.windAffinity
            * (this.grassFragment ? 1.0 : (this.petalFragment ? 1.16 : 1.3))
            * (this.coniferNeedles ? 0.4 : 1.0);
         double highWindBoost = WindMath.visualDriftBoost(observedWind);
         double targetSpeed = wind <= 0.001F ? 0.0 : (0.052 + 0.11 * wind) * power * highWindBoost;
         double angle = Math.toRadians(ClientWindState.directionDegrees());
         double dx = -Math.sin(angle);
         double dz = Math.cos(angle);
         double perpendicularX = -dz;
         double perpendicularZ = dx;
         double meander = Math.sin(this.age * (this.coniferNeedles ? 0.12 : 0.075) + this.phase) * 0.13
            + Math.sin(this.age * (this.coniferNeedles ? 0.055 : 0.031) + this.phase2) * 0.065;
         meander *= this.wobble * (0.45 + turbulence * 0.6) * (this.coniferNeedles ? 0.45 : 1.0);
         double speedPulse = 0.93 + 0.12 * Math.sin(this.age * 0.05 + this.phase2);
         double tx = (dx + perpendicularX * meander) * targetSpeed * speedPulse;
         double tz = (dz + perpendicularZ * meander) * targetSpeed * speedPulse;
         this.xd = this.xd + (tx - this.xd) * (0.045 + wind * 0.026);
         this.zd = this.zd + (tz - this.zd) * (0.045 + wind * 0.026);
         if (underwater) {
            this.xd *= 0.65;
            this.zd *= 0.65;
         } else if (wind <= 0.001F) {
            this.xd *= 0.88;
            this.zd *= 0.88;
         }

         double eddy = Math.sin(this.age * 0.088 + this.phase) * 0.008 + Math.sin(this.age * 0.037 + this.phase2) * 0.006;
         if (this.coniferNeedles) {
            eddy *= 0.12;
         }

         double lift = underwater ? 0.0 : Math.max(0.0, wind - 0.37) * 0.012 * (0.5 + turbulence);
         if (this.coniferNeedles) {
            lift *= 0.14;
         }

         double falling = this.grassFragment ? -0.01 : (this.coniferNeedles ? -0.02 : -0.0071);
         this.yd = this.yd + (falling + lift + eddy - this.yd * 0.018) * 0.1;
         this.yd = Mth.clamp(this.yd, -0.125, 0.1);
         this.move(this.xd, this.yd, this.zd);
         if (this.onGround) {
            this.groundTicks++;
            this.xd *= 0.71;
            this.zd *= 0.71;
            if (wind > 0.24F && this.random.nextFloat() < (0.025F + wind * 0.045F) * (this.coniferNeedles ? 0.3 : 1.0)) {
               this.yd = (0.027 + this.random.nextDouble() * 0.045 + wind * 0.014) * (this.coniferNeedles ? 0.3 : 1.0);
               this.xd = this.xd + dx * 0.025 * wind * (this.coniferNeedles ? 0.4 : 1.0);
               this.zd = this.zd + dz * 0.025 * wind * (this.coniferNeedles ? 0.4 : 1.0);
               this.groundTicks = 0;
            }

            if (this.groundTicks > 28 + this.random.nextInt(15)) {
               this.remove();
            }
         } else {
            this.groundTicks = 0;
         }

         float motionSpin = ((this.coniferNeedles ? 0.94F : 0.68F) + wind * 0.58F * (this.coniferNeedles ? 0.4F : 1.0F)) * (float)(0.7 + 0.3 * turbulence);
         this.pitchAngle = this.pitchAngle
            + (this.spinX * motionSpin + (float)Math.sin(this.age * (this.coniferNeedles ? 0.12 : 0.06) + this.phase) * (this.coniferNeedles ? 0.009F : 0.017F));
         this.yawAngle = this.yawAngle + this.spinY * motionSpin;
         this.rollAngle = this.rollAngle + this.spinZ * motionSpin;
         float fadeIn = Mth.clamp(this.age / 7.0F, 0.0F, 1.0F);
         float fadeOut = Mth.clamp((this.lifetime - this.age) / 18.0F, 0.0F, 1.0F);
         this.alpha = 0.93F * Math.min(fadeIn, fadeOut);
      }
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public void render(VertexConsumer buffer, Camera camera, float partialTick) {
      Vec3 cam = camera.getPosition();
      float px = (float)(Mth.lerp(partialTick, this.xo, this.x) - cam.x);
      float py = (float)(Mth.lerp(partialTick, this.yo, this.y) - cam.y);
      float pz = (float)(Mth.lerp(partialTick, this.zo, this.z) - cam.z);
      Quaternionf rotation = new Quaternionf(camera.rotation());
      rotation.rotateY(Mth.lerp(partialTick, this.prevYawAngle, this.yawAngle));
      rotation.rotateX(Mth.lerp(partialTick, this.prevPitchAngle, this.pitchAngle));
      rotation.rotateZ(Mth.lerp(partialTick, this.prevRollAngle, this.rollAngle));
      float size = this.getQuadSize(partialTick);
      float u0 = this.getU0();
      float u1 = this.getU1();
      float v0 = this.getV0();
      float v1 = this.getV1();
      int light = this.getLightColor(partialTick);
      Vector3f[] corners = new Vector3f[]{
         new Vector3f(-1.0F, -1.0F, 0.0F), new Vector3f(-1.0F, 1.0F, 0.0F), new Vector3f(1.0F, 1.0F, 0.0F), new Vector3f(1.0F, -1.0F, 0.0F)
      };

      for (Vector3f c : corners) {
         rotation.transform(c);
         c.mul(size).add(px, py, pz);
      }

      this.vertex(buffer, corners[0], u1, v1, light);
      this.vertex(buffer, corners[1], u1, v0, light);
      this.vertex(buffer, corners[2], u0, v0, light);
      this.vertex(buffer, corners[3], u0, v1, light);
      this.vertex(buffer, corners[3], u0, v1, light);
      this.vertex(buffer, corners[2], u0, v0, light);
      this.vertex(buffer, corners[1], u1, v0, light);
      this.vertex(buffer, corners[0], u1, v1, light);
   }

   private void vertex(VertexConsumer buffer, Vector3f p, float u, float v, int light) {
      buffer.addVertex(p.x(), p.y(), p.z()).setUv(u, v).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setLight(light);
   }

   public static final class GrassProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public GrassProvider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xs, double ys, double zs) {
         return new WindLeafParticle(level, x, y, z, xs, ys, zs, this.sprites, true, false, false);
      }
   }

   public static final class NeedlesProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public NeedlesProvider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xs, double ys, double zs) {
         return new WindLeafParticle(level, x, y, z, xs, ys, zs, this.sprites, false, true, false);
      }
   }

   public static final class PetalProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public PetalProvider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xs, double ys, double zs) {
         return new WindLeafParticle(level, x, y, z, xs, ys, zs, this.sprites, false, false, true);
      }
   }

   public static final class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xs, double ys, double zs) {
         return new WindLeafParticle(level, x, y, z, xs, ys, zs, this.sprites, false, false, false);
      }
   }
}
