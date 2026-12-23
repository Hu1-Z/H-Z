package net.mehvahdjukaar.supplementaries.client.particles;

import net.mehvahdjukaar.supplementaries.reg.ModParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

public class BombExplosionEmitterParticle extends NoRenderParticle {
   private static final int MAXIMUM_TIME = 4;
   private static final double SPREAD = 1.6;
   private static final double DENSITY = 1.5;
   private static final int MIN_PARTICLES = 5;
   private static final int MAX_PARTICLES = 150;
   private final double radius;

   private BombExplosionEmitterParticle(ClientLevel world, double x, double y, double z, double radius) {
      super(world, x, y, z, 0.0, 0.0, 0.0);
      this.radius = radius;
   }

   public void tick() {
      int count = Mth.clamp(Mth.ceil(this.radius * this.radius * this.radius * 1.5), 5, 150);

      for (int i = 0; i < count; i++) {
         double phi = Math.acos(2.0 * this.random.nextDouble() - 1.0);
         double theta = this.random.nextDouble() * 2.0 * Math.PI;
         double r = this.radius * 1.6 * Math.cbrt(this.random.nextDouble());
         double d0 = this.x + r * Math.sin(phi) * Math.cos(theta);
         double d1 = this.y + r * Math.sin(phi) * Math.sin(theta);
         double d2 = this.z + r * Math.cos(phi);
         this.level.addParticle((ParticleOptions)ModParticles.BOMB_EXPLOSION_PARTICLE.get(), d0, d1, d2, this.age / 4.0F, 0.0, 0.0);
      }

      this.age++;
      if (this.age >= 4) {
         this.remove();
      }
   }

   public static class Factory implements ParticleProvider<SimpleParticleType> {
      public Factory(SpriteSet sprite) {
      }

      public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double radius, double ySpeed, double zSpeed) {
         return radius <= 0.0 ? null : new BombExplosionEmitterParticle(worldIn, x, y, z, radius);
      }
   }
}
