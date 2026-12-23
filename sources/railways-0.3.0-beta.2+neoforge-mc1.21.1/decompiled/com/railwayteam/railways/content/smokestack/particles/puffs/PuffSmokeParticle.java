package com.railwayteam.railways.content.smokestack.particles.puffs;

import com.railwayteam.railways.content.smokestack.particles.CustomAnimatedTextureSheetParticle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public class PuffSmokeParticle extends CustomAnimatedTextureSheetParticle {
   public static final int DOUBLE_SPEED_SENTINEL = 42;
   protected final boolean stationarySource;
   protected final RandomSource random;

   protected PuffSmokeParticle(ClientLevel level, double x, double y, double z, RandomSource random, boolean stationarySource, double ySpeed) {
      super(level, x, y, z, 0.0, ySpeed, 0.0);
      if (Mth.equal(42.0, ySpeed)) {
         this.yd *= 1.5;
      }

      this.quadSize = 1.0F;
      this.friction = 0.99F;
      this.random = random;
      this.stationarySource = stationarySource;
      this.setLifetime(random.nextIntBetweenInclusive(65, 105) + (stationarySource ? 60 : 0));
   }

   @Override
   protected double getAnimationProgress() {
      int age = Math.min(this.age, this.lifetime - 1);
      double lifeFactor = (double)age / this.lifetime;
      double f = 0.1;
      return this.stationarySource ? lifeFactor * lifeFactor : Math.max(0.0, (lifeFactor - f) * (lifeFactor - f) - f * f);
   }

   public void tick() {
      super.tick();
      float diffusionScale = this.stationarySource ? 800.0F : 500.0F;
      if (this.age > 350) {
         diffusionScale = 5000.0F;
      } else if (this.age > 300) {
         diffusionScale = Mth.lerp((this.age - 300) / 50.0F, this.stationarySource ? 800.0F : 500.0F, 5000.0F);
      }

      this.xd = this.xd + this.random.nextFloat() / diffusionScale * (this.random.nextBoolean() ? 1 : -1);
      this.zd = this.zd + this.random.nextFloat() / diffusionScale * (this.random.nextBoolean() ? 1 : -1);
   }

   @NotNull
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   @OnlyIn(Dist.CLIENT)
   public static class Factory<T extends PuffSmokeParticleData<T>> implements ParticleProvider<T> {
      private final SpriteSet spriteSet;

      public Factory(SpriteSet spriteSet) {
         this.spriteSet = spriteSet;
      }

      @Nullable
      public Particle createParticle(@NotNull T type, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         PuffSmokeParticle particle = new PuffSmokeParticle(level, x, y, z, level.getRandom(), type.stationary, ySpeed);
         int textureCount = 19;
         int idx = 0;
         if (Mth.equal(type.red, -1.0F) && Mth.equal(type.green, -1.0F) && Mth.equal(type.blue, -1.0F)) {
            idx = 1;
         } else if (Mth.equal(type.red, -2.0F) && Mth.equal(type.green, -2.0F) && Mth.equal(type.blue, -2.0F)) {
            idx = 2;
         } else if (Mth.equal(type.red, type.green) && Mth.equal(type.green, type.blue) && type.red < -2.0F && type.red >= -18.0F) {
            idx = (int)Math.abs(type.red);
         }

         particle.setSprite(this.spriteSet.get(idx, textureCount - 1));
         particle.age = level.getRandom().nextInt(5);
         if (idx == 0) {
            particle.rCol = type.red;
            particle.gCol = type.green;
            particle.bCol = type.blue;
         }

         particle.quadSize = type.getQuadSize();
         return particle;
      }
   }
}
