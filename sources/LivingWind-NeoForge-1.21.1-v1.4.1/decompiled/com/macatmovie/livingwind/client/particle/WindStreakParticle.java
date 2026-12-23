package com.macatmovie.livingwind.client.particle;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.concurrent.atomic.AtomicInteger;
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

public final class WindStreakParticle extends TextureSheetParticle {
   private static final AtomicInteger ACTIVE = new AtomicInteger();
   private static final int RIBBON_SEGMENTS = 4;
   private static final float QUARTER_SINE = 0.70710677F;
   private final float length;
   private final float width;
   private final float baseAlpha;
   private final float phase;
   private float dirX;
   private float dirZ;
   private boolean released;

   private WindStreakParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
      super(level, x, y, z);
      this.pickSprite(sprites);
      this.hasPhysics = false;
      this.gravity = 0.0F;
      this.lifetime = 36 + this.random.nextInt(24);
      this.length = 2.75F + this.random.nextFloat() * 3.0F;
      this.width = 0.22F + this.random.nextFloat() * 0.11F;
      this.baseAlpha = 0.42F + this.random.nextFloat() * 0.16F;
      this.phase = this.random.nextFloat() * (float) (Math.PI * 2);
      this.quadSize = 0.1F;
      this.setColor(0.88F, 0.94F, 1.0F);
      this.setAlpha(0.0F);
      float radians = (float)Math.toRadians(ClientWindState.directionDegrees());
      this.dirX = -Mth.sin(radians);
      this.dirZ = Mth.cos(radians);
      ACTIVE.incrementAndGet();
   }

   public static int activeCount() {
      return ACTIVE.get();
   }

   public static void resetActiveCount() {
      ACTIVE.set(0);
   }

   public void remove() {
      if (!this.released) {
         this.released = true;
         ACTIVE.updateAndGet(value -> Math.max(0, value - 1));
      }

      super.remove();
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if ((Boolean)ClientWindConfig.WIND_STREAKS_ENABLED.get() && this.age++ < this.lifetime) {
         float radians = (float)Math.toRadians(ClientWindState.directionDegrees());
         float targetX = -Mth.sin(radians);
         float targetZ = Mth.cos(radians);
         this.dirX = this.dirX + (targetX - this.dirX) * 0.13F;
         this.dirZ = this.dirZ + (targetZ - this.dirZ) * 0.13F;
         float norm = Mth.sqrt(this.dirX * this.dirX + this.dirZ * this.dirZ);
         if (norm > 0.01F) {
            this.dirX /= norm;
            this.dirZ /= norm;
         }

         float strength = Math.min(2.5F, ClientWindState.altitudeStrength());
         double speed = 0.12 + 0.065 * strength;
         float turbulence = ClientWindState.turbulence();
         double cross = Math.sin(this.age * 0.12F + this.phase) * (0.0015 + 0.003 * turbulence);
         this.move(this.dirX * speed - this.dirZ * cross, 0.0012 * Math.sin(this.age * 0.09F + this.phase), this.dirZ * speed + this.dirX * cross);
         float fadeIn = Mth.clamp(this.age / 9.0F, 0.0F, 1.0F);
         float fadeOut = Mth.clamp((this.lifetime - this.age) / 12.0F, 0.0F, 1.0F);
         this.setAlpha(this.baseAlpha * Math.min(fadeIn, fadeOut));
      } else {
         this.remove();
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
      float cx = -px;
      float cy = -py;
      float cz = -pz;
      float acrossX = -this.dirZ * cy;
      float acrossY = this.dirZ * cx - this.dirX * cz;
      float acrossZ = this.dirX * cy;
      float acrossLen = Mth.sqrt(acrossX * acrossX + acrossY * acrossY + acrossZ * acrossZ);
      if (acrossLen < 0.01F) {
         acrossX = 0.0F;
         acrossY = 1.0F;
         acrossZ = 0.0F;
      } else {
         acrossX /= acrossLen;
         acrossY /= acrossLen;
         acrossZ /= acrossLen;
      }

      float wx = acrossX * this.width * 0.5F;
      float wy = acrossY * this.width * 0.5F;
      float wz = acrossZ * this.width * 0.5F;
      float u0 = this.getU0();
      float u1 = this.getU1();
      float v0 = this.getV0();
      float v1 = this.getV1();
      int light = this.getLightColor(partialTick);
      float waveTime = (this.age + partialTick) * 0.105F + this.phase;
      float bend = 0.19F + this.width * 0.4F;
      float startX = px - this.dirX * this.length * 0.5F;
      float startY = py;
      float startZ = pz - this.dirZ * this.length * 0.5F;
      float startU = u0;

      for (int joint = 1; joint <= 4; joint++) {
         float t = joint * 0.25F;
         float envelope = joint == 4 ? 0.0F : (joint == 2 ? 1.0F : 0.70710677F);
         float sideways = envelope * bend * (float)Math.sin(waveTime + t * 3.6F);
         float along = (t - 0.5F) * this.length;
         float endX = px + this.dirX * along + acrossX * sideways;
         float endY = py + acrossY * sideways;
         float endZ = pz + this.dirZ * along + acrossZ * sideways;
         float endU = u0 + (u1 - u0) * t;
         this.vertex(buffer, startX - wx, startY - wy, startZ - wz, startU, v1, light);
         this.vertex(buffer, startX + wx, startY + wy, startZ + wz, startU, v0, light);
         this.vertex(buffer, endX + wx, endY + wy, endZ + wz, endU, v0, light);
         this.vertex(buffer, endX - wx, endY - wy, endZ - wz, endU, v1, light);
         this.vertex(buffer, endX - wx, endY - wy, endZ - wz, endU, v1, light);
         this.vertex(buffer, endX + wx, endY + wy, endZ + wz, endU, v0, light);
         this.vertex(buffer, startX + wx, startY + wy, startZ + wz, startU, v0, light);
         this.vertex(buffer, startX - wx, startY - wy, startZ - wz, startU, v1, light);
         startX = endX;
         startY = endY;
         startZ = endZ;
         startU = endU;
      }
   }

   private void vertex(VertexConsumer buffer, float x, float y, float z, float u, float v, int light) {
      buffer.addVertex(x, y, z).setUv(u, v).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setLight(light);
   }

   public static final class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xs, double ys, double zs) {
         return new WindStreakParticle(level, x, y, z, this.sprites);
      }
   }
}
