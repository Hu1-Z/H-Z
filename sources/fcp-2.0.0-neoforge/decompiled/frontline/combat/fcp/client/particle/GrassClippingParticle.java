package frontline.combat.fcp.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

public class GrassClippingParticle extends TextureSheetParticle {
   private final float spin;
   private final float swayPhase;

   protected GrassClippingParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, SpriteSet sprites) {
      super(level, x, y, z);
      this.xd = xd;
      this.yd = yd;
      this.zd = zd;
      this.quadSize = 0.2F + this.random.nextFloat() * 0.12F;
      this.lifetime = 40 + this.random.nextInt(20);
      this.gravity = 0.025F;
      this.friction = 0.96F;
      this.spin = (this.random.nextFloat() - 0.5F) * 0.5F;
      this.swayPhase = this.random.nextFloat() * (float) Math.PI * 2.0F;
      this.roll = this.oRoll = this.random.nextFloat() * (float) Math.PI * 2.0F;
      this.pickSprite(sprites);
   }

   public void tick() {
      this.oRoll = this.roll;
      this.roll = this.roll + this.spin;
      this.xd = this.xd + Mth.sin(this.age * 0.3F + this.swayPhase) * 0.006F;
      this.zd = this.zd + Mth.cos(this.age * 0.25F + this.swayPhase) * 0.006F;
      super.tick();
      this.alpha = Math.min((this.lifetime - this.age) / 10.0F, 1.0F);
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
         return new GrassClippingParticle(level, x, y, z, xd, yd, zd, this.sprites);
      }
   }
}
