package com.tryken.trydeas_meleez.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

public class BloodParticle extends TextureSheetParticle {
   protected BloodParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet spriteSet) {
      super(level, x, y, z, xSpeed, ySpeed, zSpeed);
      this.pickSprite(spriteSet);
      this.setColor(0.8F, 0.0F, 0.0F);
      this.setAlpha(1.0F);
      this.scale(0.3F);
      this.xd = xSpeed + (Math.random() - 0.5) * 0.1;
      this.yd = ySpeed;
      this.zd = zSpeed + (Math.random() - 0.5) * 0.1;
      this.gravity = 0.55F;
      this.lifetime = 40 + (int)(Math.random() * 20.0);
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   public static class Provider implements ParticleProvider<BloodParticleType.BloodParticleData> {
      private final SpriteSet spriteSet;

      public Provider(SpriteSet spriteSet) {
         this.spriteSet = spriteSet;
      }

      public Particle createParticle(
         BloodParticleType.BloodParticleData data, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
      ) {
         return new BloodParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet);
      }
   }
}
