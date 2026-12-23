package net.mehvahdjukaar.supplementaries.client.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;

public class SparkleParticle extends TextureSheetParticle {
   private final SpriteSet sprites;

   protected SparkleParticle(ClientLevel world, double x, double y, double z, double xd, double yd, double zd, SpriteSet sprites) {
      super(world, x, y, z);
      this.sprites = sprites;
      this.xd = xd;
      this.yd = yd;
      this.zd = zd;
      this.x = x;
      this.y = y;
      this.z = z;
      this.quadSize = 0.2F;
      this.lifetime = this.random.nextInt(9) + 4;
      this.setSpriteFromAge(sprites);
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_LIT;
   }

   protected int getLightColor(float partialTick) {
      int total = super.getLightColor(partialTick);
      int block = LightTexture.block(total);
      int sky = LightTexture.sky(total);
      return LightTexture.pack(Math.max(block, 11), sky);
   }

   public float getQuadSize(float scaleFactor) {
      return this.quadSize;
   }

   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
   }

   public static class Factory implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Factory(SpriteSet spriteSet) {
         this.sprites = spriteSet;
      }

      public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new SparkleParticle(worldIn, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
