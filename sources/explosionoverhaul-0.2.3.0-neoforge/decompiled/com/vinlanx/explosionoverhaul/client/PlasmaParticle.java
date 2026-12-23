package com.vinlanx.explosionoverhaul.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vinlanx.explosionoverhaul.Config;
import com.vinlanx.explosionoverhaul.PlasmaParticleOptions;
import com.vinlanx.explosionoverhaul.SmokeParticleOptions;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class PlasmaParticle extends TextureSheetParticle {
   private final SpriteSet sprites;
   private final float initialQuadSize;

   protected PlasmaParticle(
      ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, PlasmaParticleOptions options, SpriteSet pSpriteSet
   ) {
      super(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed);
      this.sprites = pSpriteSet;
      this.friction = 0.96F;
      this.gravity = 0.2F;
      this.xd = pXSpeed;
      this.yd = pYSpeed;
      this.zd = pZSpeed;
      float power = options.getPower();
      float powerFraction = Mth.clamp(power / 100.0F, 0.0F, 1.0F);
      this.initialQuadSize = Mth.lerp(powerFraction, 0.4F, 2.5F);
      this.quadSize = this.initialQuadSize;
      this.lifetime = 200 + this.random.nextInt(40) - 20;
      this.rCol = 0.8F;
      this.gCol = 0.8F;
      this.bCol = 0.8F;
      this.pickSprite(pSpriteSet);
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public int getLightColor(float pPartialTick) {
      return 15728880;
   }

   public void render(VertexConsumer pBuffer, Camera pRenderInfo, float pPartialTicks) {
      RenderSystem.disableDepthTest();
      Vec3 vec3 = pRenderInfo.getPosition();
      float f = (float)(Mth.lerp(pPartialTicks, this.xo, this.x) - vec3.x());
      float f1 = (float)(Mth.lerp(pPartialTicks, this.yo, this.y) - vec3.y());
      float f2 = (float)(Mth.lerp(pPartialTicks, this.zo, this.z) - vec3.z());
      Quaternionf quaternion = new Quaternionf(pRenderInfo.rotation());
      if (this.roll != 0.0F) {
         float f3 = Mth.lerp(pPartialTicks, this.oRoll, this.roll);
         quaternion.rotateZ(f3);
      }

      Vector3f[] avector3f = new Vector3f[]{
         new Vector3f(-1.0F, -1.0F, 0.0F), new Vector3f(-1.0F, 1.0F, 0.0F), new Vector3f(1.0F, 1.0F, 0.0F), new Vector3f(1.0F, -1.0F, 0.0F)
      };
      float f4 = this.getQuadSize(pPartialTicks);

      for (int i = 0; i < 4; i++) {
         Vector3f vector3f = avector3f[i];
         vector3f.rotate(quaternion);
         vector3f.mul(f4);
         vector3f.add(f, f1, f2);
      }

      float f7 = this.getU0();
      float f8 = this.getU1();
      float f5 = this.getV0();
      float f6 = this.getV1();
      int j = this.getLightColor(pPartialTicks);
      pBuffer.addVertex(avector3f[0].x(), avector3f[0].y(), avector3f[0].z()).setUv(f8, f6).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setLight(j);
      pBuffer.addVertex(avector3f[1].x(), avector3f[1].y(), avector3f[1].z()).setUv(f8, f5).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setLight(j);
      pBuffer.addVertex(avector3f[2].x(), avector3f[2].y(), avector3f[2].z()).setUv(f7, f5).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setLight(j);
      pBuffer.addVertex(avector3f[3].x(), avector3f[3].y(), avector3f[3].z()).setUv(f7, f6).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setLight(j);
      RenderSystem.enableDepthTest();
   }

   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.sprites);
      if (!this.removed) {
         float lifeProgress = (float)this.age / this.lifetime;
         float flicker = 1.0F - this.random.nextFloat() * 0.3F;
         this.alpha = Mth.clamp(flicker * (1.0F - lifeProgress * lifeProgress), 0.0F, 1.0F);
         this.quadSize = this.initialQuadSize * (0.9F + this.random.nextFloat() * 0.2F);
         if ((Boolean)Config.CLIENT.enablePlasmaSmokeTrail.get() && this.age > 2 && this.random.nextFloat() < (Double)Config.CLIENT.plasmaSmokeFrequency.get()) {
            int smokeCount = (Integer)Config.CLIENT.plasmaSmokeCount.get();

            for (int i = 0; i < smokeCount; i++) {
               this.level
                  .addParticle(
                     new SmokeParticleOptions(0.5F, 200, 0.6F, 0.6F, 0.6F, 0.4F, false, 0.0F, 0.0F, null),
                     this.x,
                     this.y,
                     this.z,
                     (this.random.nextDouble() - 0.5) * 0.03,
                     (this.random.nextDouble() - 0.5) * 0.03,
                     (this.random.nextDouble() - 0.5) * 0.03
                  );
            }
         }
      }
   }

   public static class Provider implements ParticleProvider<PlasmaParticleOptions> {
      private final SpriteSet sprites;

      public Provider(SpriteSet pSprites) {
         this.sprites = pSprites;
      }

      public Particle createParticle(
         PlasmaParticleOptions pType, ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed
      ) {
         return new PlasmaParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, pType, this.sprites);
      }
   }
}
