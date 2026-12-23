package net.mehvahdjukaar.supplementaries.client.particles;

import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.level.material.FluidState;

public class FallingLiquidParticle extends TextureSheetParticle {
   private FallingLiquidParticle(ClientLevel world, double x, double y, double z) {
      super(world, x, y, z);
      this.setSize(0.01F, 0.01F);
      this.gravity = 0.06F;
      this.lifetime = (int)(64.0 / (Math.random() * 0.8 + 0.2));
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      this.ageParticle();
      if (!this.removed) {
         this.yd = this.yd - this.gravity;
         this.move(this.xd, this.yd, this.zd);
         this.updateMotion();
         if (!this.removed) {
            this.xd *= 0.98F;
            this.yd *= 0.98F;
            this.zd *= 0.98F;
            BlockPos blockpos = BlockPos.containing(this.x, this.y, this.z);
            FluidState fluidstate = this.level.getFluidState(blockpos);
            if (!fluidstate.isEmpty() && this.y < blockpos.getY() + fluidstate.getHeight(this.level, blockpos)) {
               this.remove();
            }
         }
      }
   }

   protected void ageParticle() {
      if (this.lifetime-- <= 0) {
         this.remove();
      }
   }

   protected void updateMotion() {
      if (this.onGround) {
         this.remove();
         this.level.addParticle((ParticleOptions)ModParticles.SPLASHING_LIQUID.get(), this.x, this.y, this.z, this.rCol, this.gCol, this.bCol);
      }
   }

   public static class Factory implements ParticleProvider<SimpleParticleType> {
      protected final SpriteSet spriteSet;

      public Factory(SpriteSet spriteSet) {
         this.spriteSet = spriteSet;
      }

      public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double r, double g, double b) {
         FallingLiquidParticle fallingparticle = new FallingLiquidParticle(worldIn, x, y, z);
         fallingparticle.setColor((float)r, (float)g, (float)b);
         fallingparticle.pickSprite(this.spriteSet);
         return fallingparticle;
      }
   }
}
