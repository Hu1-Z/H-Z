package net.mehvahdjukaar.supplementaries.client.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.FastColor.ARGB32;

public class EmberSparkParticle extends TextureSheetParticle {
   private static final int HOT_COLOR = 16775880;
   private static final int COLD_COLOR = 9313284;
   private static final float BASE_SIZE = 0.04F;
   private static final float FADE_TICKS = 4.0F;

   protected EmberSparkParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, SpriteSet sprites) {
      super(level, x, y, z);
      this.xd = xd;
      this.yd = yd;
      this.zd = zd;
      this.gravity = 0.3125F;
      this.friction = 0.956F;
      this.quadSize = 0.04F;
      this.lifetime = 11 + this.random.nextInt(11);
      this.setSpriteFromAge(sprites);
      this.updateColor();
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_LIT;
   }

   protected int getLightColor(float partialTick) {
      int total = super.getLightColor(partialTick);
      return LightTexture.pack(Math.max(LightTexture.block(total), 14), LightTexture.sky(total));
   }

   public float getQuadSize(float scaleFactor) {
      return 0.04F * this.getFade(scaleFactor);
   }

   public void tick() {
      super.tick();
      this.updateColor();
      this.alpha = this.getFade(0.0F);
   }

   private float getFade(float partialTick) {
      float remaining = this.lifetime - (this.age + partialTick);
      return Mth.clamp(remaining / 4.0F, 0.0F, 1.0F);
   }

   private void updateColor() {
      float t = Mth.sqrt((float)this.age / this.lifetime);
      int c = ARGB32.lerp(t, 16775880, 9313284);
      this.setColor(ARGB32.red(c) / 255.0F, ARGB32.green(c) / 255.0F, ARGB32.blue(c) / 255.0F);
   }

   public static class Factory implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Factory(SpriteSet spriteSet) {
         this.sprites = spriteSet;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new EmberSparkParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
