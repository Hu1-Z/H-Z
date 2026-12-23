package frontline.combat.fcp.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.SimpleParticleType;

public class DownwashDustParticle extends TextureSheetParticle {
   private static final int MAX_LIGHT_SEARCH = 12;
   private float peakAlpha = 0.14F;
   private int light;

   protected DownwashDustParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, SpriteSet sprites) {
      super(level, x, y, z);
      this.xd = xd;
      this.yd = yd;
      this.zd = zd;
      this.quadSize = 1.0F;
      this.lifetime = 30 + this.random.nextInt(20);
      this.hasPhysics = false;
      this.gravity = -0.015F;
      this.friction = 0.92F;
      this.alpha = 0.0F;
      this.roll = this.oRoll = this.random.nextFloat() * (float) Math.PI * 2.0F;
      this.pickSprite(sprites);
      this.light = this.openAirLight();
   }

   public void setPeakAlpha(float peakAlpha) {
      this.peakAlpha = peakAlpha;
   }

   public void tick() {
      super.tick();
      float life = (float)this.age / this.lifetime;
      this.alpha = this.peakAlpha * Math.min(life / 0.15F, 1.0F) * Math.min((1.0F - life) / 0.65F, 1.0F);
      this.quadSize *= 1.012F;
      if (this.age % 10 == 0) {
         this.light = this.openAirLight();
      }
   }

   private int openAirLight() {
      MutableBlockPos pos = BlockPos.containing(this.x, this.y, this.z).mutable();

      for (int up = 0; up < 12 && this.level.getBlockState(pos).isSolidRender(this.level, pos); up++) {
         pos.move(Direction.UP);
      }

      return LevelRenderer.getLightColor(this.level, pos);
   }

   protected int getLightColor(float partialTick) {
      return this.light;
   }

   public ParticleRenderType getRenderType() {
      return FCPParticleRenderTypes.SOFT;
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
         return new DownwashDustParticle(level, x, y, z, xd, yd, zd, this.sprites);
      }
   }
}
