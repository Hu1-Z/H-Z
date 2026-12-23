package com.vinlanx.explosionoverhaul.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vinlanx.explosionoverhaul.SmokeParticleOptions;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.world.phys.Vec3;

public class SmokeParticle extends TextureSheetParticle {
   private final float initialAlpha;
   private final boolean isHeavy;
   private final float windSpeed;
   private final float heightPercent;

   protected SmokeParticle(
      ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, SmokeParticleOptions options, SpriteSet spriteSet
   ) {
      super(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed);
      this.friction = 0.96F;
      this.gravity = 0.0F;
      this.lifetime = options.getLifetime();
      this.quadSize = options.getScale();
      this.rCol = options.getRed();
      this.gCol = options.getGreen();
      this.bCol = options.getBlue();
      this.alpha = options.getAlpha();
      this.initialAlpha = options.getAlpha();
      this.isHeavy = options.isHeavy();
      this.windSpeed = options.getWindSpeed();
      this.heightPercent = options.getHeightPercent();
      this.setSprite(spriteSet.get(this.random));
   }

   public void render(VertexConsumer pBuffer, Camera pRenderInfo, float pPartialTicks) {
      RenderSystem.depthMask(this.alpha > 0.3F);
      super.render(pBuffer, pRenderInfo, pPartialTicks);
      RenderSystem.depthMask(true);
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         if (this.isHeavy) {
            this.yd = -0.04;
         }

         this.move(this.xd, this.yd, this.zd);
         this.xd = this.xd * this.friction;
         this.yd = this.yd * this.friction;
         this.zd = this.zd * this.friction;
         if (this.windSpeed > 0.0F) {
            Vec3 direction = ExplosionWindController.getWindDirection();
            if (direction != Vec3.ZERO) {
               double targetX = direction.x * this.windSpeed;
               double targetZ = direction.z * this.windSpeed;
               this.xd = this.xd + (targetX - this.xd) * 0.12;
               this.zd = this.zd + (targetZ - this.zd) * 0.12;
            }
         }

         float lifeProgress = (float)this.age / this.lifetime;
         this.alpha = this.initialAlpha * (1.0F - lifeProgress);
      }
   }

   public boolean shouldCull() {
      return false;
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public static class Provider implements ParticleProvider<SmokeParticleOptions> {
      private final SpriteSet sprites;

      public Provider(SpriteSet pSprites) {
         this.sprites = pSprites;
      }

      public Particle createParticle(
         SmokeParticleOptions options, ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed
      ) {
         return new SmokeParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, options, this.sprites);
      }
   }
}
