package com.yuushya.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.Nullable;

public class LeafParticle extends TextureSheetParticle {
   private final SpriteSet spriteSet;

   public LeafParticle(ClientLevel clientLevel, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteSet) {
      super(clientLevel, x, y, z, velocityX, velocityY, velocityZ);
      this.lifetime = 300;
      this.gravity = 0.03F + this.random.nextFloat() * 0.03F;
      this.xd = 0.0;
      this.yd = 0.0;
      this.zd = 0.0;
      this.scale(1.5F);
      this.hasPhysics = true;
      this.spriteSet = spriteSet;
      this.pickSprite(spriteSet);
   }

   public void tick() {
      super.tick();
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      this.oRoll = this.roll;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.setSpriteFromAge(this.spriteSet);
         this.yd = this.yd - 0.04 * this.gravity;
         this.move(this.xd, this.yd, this.zd);
         this.yd *= 0.96F;
         this.xd = 0.012 * Math.sin(this.y * 0.2);
         this.zd = 0.012 * Math.cos(this.y * 0.2);
         if (this.y == this.yo) {
            this.xd *= 1.1;
            this.zd *= 1.1;
         }

         this.roll = (float)Math.sin(this.age * 0.03) * 0.75F;
         if (this.onGround) {
            this.xd *= 0.7F;
            this.zd *= 0.7F;
         }
      }
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public static class Factory implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet spriteSet;

      public Factory(SpriteSet spriteSet) {
         this.spriteSet = spriteSet;
      }

      @Nullable
      public Particle createParticle(SimpleParticleType particleOptions, ClientLevel clientLevel, double d, double e, double f, double g, double h, double i) {
         return new LeafParticle(clientLevel, d, e, f, g, h, i, this.spriteSet);
      }
   }
}
