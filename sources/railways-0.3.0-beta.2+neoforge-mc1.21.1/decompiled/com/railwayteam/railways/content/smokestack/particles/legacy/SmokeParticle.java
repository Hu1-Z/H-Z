package com.railwayteam.railways.content.smokestack.particles.legacy;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.railwayteam.railways.config.CRConfigs;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class SmokeParticle extends SimpleAnimatedParticle {
   private LerpedFloat ascendScale = LerpedFloat.linear().startWithValue(1.0);
   private double baseYd;
   private final boolean stationarySource;

   protected SmokeParticle(ClientLevel world, SmokeParticleData data, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprite) {
      super(world, x, y, z, sprite, world.random.nextFloat() * 0.5F);
      double scale = 0.1;
      this.xd = dx * scale;
      this.yd = dy * scale + this.random.nextFloat() / 500.0F;
      this.baseYd = this.yd;
      this.zd = dz * scale;
      this.gravity = 3.0E-6F;
      this.quadSize = 1.5F;
      this.setLifetime(data.stationary ? 400 : (Integer)CRConfigs.client().smokeLifetime.get());
      this.setPos(x, y, z);
      this.roll = this.oRoll = world.random.nextFloat() * (float) Math.PI;
      this.setSprite(sprite.get(((SmokeParticle.SmokeQuality)CRConfigs.client().smokeQuality.get()).ordinal(), SmokeParticle.SmokeQuality.values().length - 1));
      this.alpha = data.stationary ? 0.25F : 0.1F;
      this.ascendScale.chase(data.stationary ? 0.3 : 0.1, data.stationary ? 0.001 : 0.03, Chaser.EXP);
      this.rCol = data.red;
      this.gCol = data.green;
      this.bCol = data.blue;
      this.stationarySource = data.stationary;
   }

   @NotNull
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ < this.lifetime && !(this.alpha <= 0.0F)) {
         float diffusionScale = this.stationarySource ? 800.0F : 500.0F;
         if (this.age > 350) {
            diffusionScale = 5000.0F;
         } else if (this.age > 300) {
            diffusionScale = Mth.lerp((this.age - 300) / 50.0F, this.stationarySource ? 800.0F : 500.0F, 5000.0F);
         }

         this.xd = this.xd + this.random.nextFloat() / diffusionScale * (this.random.nextBoolean() ? 1 : -1);
         this.zd = this.zd + this.random.nextFloat() / diffusionScale * (this.random.nextBoolean() ? 1 : -1);
         this.yd = this.baseYd * this.ascendScale.getValue();
         this.ascendScale.tickChaser();
         this.move(this.xd, this.yd, this.zd);
         if (this.age >= this.lifetime - 100 && this.alpha > 0.01F) {
            this.alpha -= 0.015F;
         }
      } else {
         this.remove();
      }
   }

   public void render(@NotNull VertexConsumer buffer, @NotNull Camera renderInfo, float partialTicks) {
      super.render(buffer, renderInfo, partialTicks);
      if ((Boolean)CRConfigs.client().thickerSmoke.get()) {
         float originalQuadSize = this.quadSize;
         float originalAlpha = this.alpha;
         this.quadSize = originalQuadSize * 0.5F;
         this.alpha = originalAlpha * 0.75F;
         super.render(buffer, renderInfo, partialTicks);
         super.render(buffer, renderInfo, partialTicks);
         this.quadSize = originalQuadSize;
         this.alpha = originalAlpha;
      }
   }

   public int getLightColor(float partialTick) {
      BlockPos blockpos = BlockPos.containing(this.x, this.y, this.z);
      return this.level.isLoaded(blockpos) ? LevelRenderer.getLightColor(this.level, blockpos) : 0;
   }

   public static class Factory implements ParticleProvider<SmokeParticleData> {
      private final SpriteSet spriteSet;

      public Factory(SpriteSet animatedSprite) {
         this.spriteSet = animatedSprite;
      }

      public Particle createParticle(SmokeParticleData data, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new SmokeParticle(worldIn, data, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet);
      }
   }

   public enum SmokeQuality {
      LOW("smoke_16"),
      MEDIUM("smoke_32"),
      HIGH("smoke_64"),
      ULTRA("smoke");

      public final String name;

      SmokeQuality(String name) {
         this.name = name;
      }
   }
}
