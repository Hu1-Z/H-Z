package biomesoplenty.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

public class PusParticle extends TextureSheetParticle {
   PusParticle(ClientLevel p_107074_, double p_107075_, double p_107076_, double p_107077_) {
      super(p_107074_, p_107075_, p_107076_, p_107077_, 0.0, 0.0, 0.0);
      this.gravity = 0.75F;
      this.friction = 0.999F;
      this.xd *= 0.8F;
      this.yd *= 0.8F;
      this.zd *= 0.8F;
      this.yd = this.random.nextFloat() * 0.4F + 0.05F;
      this.quadSize = this.quadSize * (this.random.nextFloat() * 2.0F + 0.2F);
      this.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   public int getLightColor(float p_106065_) {
      return super.getLightColor(p_106065_);
   }

   public float getQuadSize(float p_107089_) {
      float f = (this.age + p_107089_) / this.lifetime;
      return this.quadSize * (1.0F - f * f);
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprite;

      public Provider(SpriteSet p_107092_) {
         this.sprite = p_107092_;
      }

      public Particle createParticle(
         SimpleParticleType p_107103_,
         ClientLevel p_107104_,
         double p_107105_,
         double p_107106_,
         double p_107107_,
         double p_107108_,
         double p_107109_,
         double p_107110_
      ) {
         PusParticle pusparticle = new PusParticle(p_107104_, p_107105_, p_107106_, p_107107_);
         pusparticle.pickSprite(this.sprite);
         return pusparticle;
      }
   }
}
