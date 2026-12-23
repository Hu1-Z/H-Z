package com.vinlanx.explosionoverhaul.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.vinlanx.explosionoverhaul.Config;
import com.vinlanx.explosionoverhaul.CustomGlowParticleOptions;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class CustomGlowParticle extends TextureSheetParticle {
   private final float power;
   private final float initialQuadSize;
   private final int animationDuration;
   private final int animationType;
   private final float centerY;
   private final float maxRadius;
   private float currentHeightPercent;
   private final int peakFireEndTick;
   private final int fireTransitionEndTick;
   private final int smokeStartTick;
   private static final int GLOW_FRAME_COUNT = 239;
   private static final int SGLOW_FRAME_COUNT = 224;
   private static final int FRAMES_PER_SHEET = 64;
   private static final int FRAMES_PER_ROW = 8;
   private int baseSheetIndex;
   private int baseFrameOnSheet;
   private int emissiveSheetIndex;
   private int emissiveFrameOnSheet;

   public CustomGlowParticle(
      ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, CustomGlowParticleOptions options
   ) {
      super(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed);
      this.friction = 0.98F;
      this.gravity = 0.0F;
      this.xd = pXSpeed;
      this.yd = pYSpeed;
      this.zd = pZSpeed;
      this.power = options.getPower();
      this.initialQuadSize = options.getScale();
      this.animationType = options.getAnimationType();
      this.quadSize = this.initialQuadSize;
      this.centerY = options.getCenterY();
      this.maxRadius = options.getMaxRadius();
      this.currentHeightPercent = options.getHeightPercent();
      int fadeOutDurationTicks;
      if (this.power <= 1.0F) {
         this.animationDuration = 40;
         fadeOutDurationTicks = 40;
      } else if (this.power <= 10.0F) {
         this.animationDuration = this.interpolate(this.power, 1.0F, 40.0F, 10.0F, 100.0F);
         fadeOutDurationTicks = this.interpolate(this.power, 1.0F, 40.0F, 10.0F, 60.0F);
      } else if (this.power <= 60.0F) {
         this.animationDuration = this.interpolate(this.power, 10.0F, 100.0F, 60.0F, 140.0F);
         fadeOutDurationTicks = this.interpolate(this.power, 10.0F, 60.0F, 60.0F, 80.0F);
      } else if (this.power <= 100.0F) {
         this.animationDuration = this.interpolate(this.power, 60.0F, 140.0F, 100.0F, 200.0F);
         fadeOutDurationTicks = this.interpolate(this.power, 60.0F, 80.0F, 100.0F, 120.0F);
      } else {
         this.animationDuration = 200;
         fadeOutDurationTicks = 120;
      }

      this.lifetime = this.animationDuration + fadeOutDurationTicks;
      float powerFraction = Mth.clamp(this.power / 100.0F, 0.0F, 1.0F);
      float totalFirePercent = Mth.lerp(powerFraction, 0.02F, 0.2F);
      float cooldownToSmokePercent = Mth.lerp(powerFraction, 0.04F, 0.08F);
      int totalFireDuration = (int)(this.lifetime * totalFirePercent);
      this.peakFireEndTick = (int)(totalFireDuration * 0.9F);
      this.fireTransitionEndTick = totalFireDuration;
      int cooldownDuration = (int)(this.lifetime * cooldownToSmokePercent);
      this.smokeStartTick = this.fireTransitionEndTick + cooldownDuration;
      if (Config.CLIENT.particleRenderMode.get() == Config.Client.ParticleRenderMode.VANILA) {
         this.alpha = 1.0F;
         this.rCol = 1.0F;
         this.gCol = 0.85F;
         this.bCol = 0.5F;
      }
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         if (Config.CLIENT.particleRenderMode.get() == Config.Client.ParticleRenderMode.VANILA) {
            this.tickVanila();
         } else if (Config.CLIENT.particleRenderMode.get() == Config.Client.ParticleRenderMode.REALISTIC_2) {
            this.tickRealistic2();
         } else {
            this.tickRealistic();
         }

         this.move(this.xd, this.yd, this.zd);
         this.xd = this.xd * this.friction;
         this.yd = this.yd * this.friction;
         this.zd = this.zd * this.friction;
         float heightPercent = this.updateHeightPercent();
         Vec3 direction = ExplosionWindController.getWindDirection();
         if (direction != Vec3.ZERO) {
            double targetSpeed = ExplosionWindController.computeGlowSpeed(heightPercent);
            if (targetSpeed > 0.0) {
               double targetX = direction.x * targetSpeed;
               double targetZ = direction.z * targetSpeed;
               this.xd = this.xd + (targetX - this.xd) * 0.1;
               this.zd = this.zd + (targetZ - this.zd) * 0.1;
            }
         }
      }
   }

   private void tickVanila() {
      this.baseSheetIndex = 0;
      this.quadSize = this.initialQuadSize;
      if (this.age < this.peakFireEndTick) {
         this.alpha = 1.0F;
         this.rCol = 1.0F;
         this.gCol = 0.85F;
         this.bCol = 0.5F;
      } else if (this.age < this.fireTransitionEndTick) {
         float progress = (float)(this.age - this.peakFireEndTick) / (this.fireTransitionEndTick - this.peakFireEndTick);
         this.alpha = 1.0F;
         this.rCol = 1.0F;
         this.gCol = Mth.lerp(progress, 0.85F, 0.5F);
         this.bCol = Mth.lerp(progress, 0.5F, 0.1F);
      } else if (this.age < this.smokeStartTick) {
         float progress = (float)(this.age - this.fireTransitionEndTick) / (this.smokeStartTick - this.fireTransitionEndTick);
         float smokeCol = 0.15F;
         this.rCol = Mth.lerp(progress, 1.0F, smokeCol + 0.1F);
         this.gCol = Mth.lerp(progress, 0.5F, smokeCol);
         this.bCol = Mth.lerp(progress, 0.1F, smokeCol);
         this.alpha = Mth.lerp(progress, 1.0F, 0.9F);
      } else {
         float progress = (float)(this.age - this.smokeStartTick) / (this.lifetime - this.smokeStartTick);
         float finalSmokeCol = 0.05F;
         this.rCol = this.gCol = this.bCol = Mth.lerp(progress, 0.15F, finalSmokeCol);
         this.alpha = 0.9F * (1.0F - progress * progress * progress);
      }
   }

   private void tickRealistic2() {
      this.quadSize = this.initialQuadSize * 2.0F;
      int frameCountForAnim;
      int baseSheetStart;
      int emissiveSheetStart;
      if (this.animationType == 2) {
         frameCountForAnim = 224;
         baseSheetStart = 18;
         emissiveSheetStart = 22;
      } else if (this.animationType == 1) {
         frameCountForAnim = 239;
         baseSheetStart = 10;
         emissiveSheetStart = 14;
      } else {
         frameCountForAnim = 239;
         baseSheetStart = 2;
         emissiveSheetStart = 6;
      }

      int frameIndex;
      if (this.age < this.animationDuration) {
         float animProgress = (float)this.age / this.animationDuration;
         float easedProgress = 1.0F - (float)Math.pow(1.0F - animProgress, 3.0);
         frameIndex = (int)(easedProgress * (frameCountForAnim - 1));
         this.alpha = 1.0F;
      } else {
         frameIndex = frameCountForAnim - 1;
         int fadeDuration = this.lifetime - this.animationDuration;
         int ageInFade = this.age - this.animationDuration;
         this.alpha = 1.0F - (float)ageInFade / fadeDuration;
      }

      frameIndex = Mth.clamp(frameIndex, 0, frameCountForAnim - 1);
      this.baseSheetIndex = baseSheetStart + frameIndex / 64;
      this.baseFrameOnSheet = frameIndex % 64;
      this.emissiveSheetIndex = emissiveSheetStart + frameIndex / 64;
      this.emissiveFrameOnSheet = frameIndex % 64;
   }

   private void tickRealistic() {
      int frameCountForAnim;
      int baseSheetStart;
      int emissiveSheetStart;
      if (this.animationType == 2) {
         frameCountForAnim = 224;
         baseSheetStart = 18;
         emissiveSheetStart = 22;
      } else if (this.animationType == 1) {
         frameCountForAnim = 239;
         baseSheetStart = 10;
         emissiveSheetStart = 14;
      } else {
         frameCountForAnim = 239;
         baseSheetStart = 2;
         emissiveSheetStart = 6;
      }

      int frameIndex;
      if (this.age < this.animationDuration) {
         float animProgress = (float)this.age / this.animationDuration;
         float easedProgress = 1.0F - (float)Math.pow(1.0F - animProgress, 3.0);
         frameIndex = (int)(easedProgress * (frameCountForAnim - 1));
         this.alpha = 1.0F;
      } else {
         frameIndex = frameCountForAnim - 1;
         int fadeDuration = this.lifetime - this.animationDuration;
         int ageInFade = this.age - this.animationDuration;
         this.alpha = 1.0F - (float)ageInFade / fadeDuration;
      }

      frameIndex = Mth.clamp(frameIndex, 0, frameCountForAnim - 1);
      this.baseSheetIndex = baseSheetStart + frameIndex / 64;
      this.baseFrameOnSheet = frameIndex % 64;
      this.emissiveSheetIndex = emissiveSheetStart + frameIndex / 64;
      this.emissiveFrameOnSheet = frameIndex % 64;
   }

   public void render(VertexConsumer pBuffer, Camera pRenderInfo, float pPartialTicks) {
      Vec3 vec3 = pRenderInfo.getPosition();
      float f = (float)(Mth.lerp(pPartialTicks, this.xo, this.x) - vec3.x());
      float f1 = (float)(Mth.lerp(pPartialTicks, this.yo, this.y) - vec3.y());
      float f2 = (float)(Mth.lerp(pPartialTicks, this.zo, this.z) - vec3.z());
      Quaternionf quaternion = new Quaternionf(pRenderInfo.rotation());
      if (this.roll != 0.0F) {
         float f3 = Mth.lerp(pPartialTicks, this.oRoll, this.roll);
         quaternion.rotateZ(f3);
      }

      Vector3f[] avector3f;
      if (this.animationType == 2) {
         float aspectRatio = 0.5629139F;
         avector3f = new Vector3f[]{
            new Vector3f(-0.5629139F, -1.0F, 0.0F),
            new Vector3f(-0.5629139F, 1.0F, 0.0F),
            new Vector3f(0.5629139F, 1.0F, 0.0F),
            new Vector3f(0.5629139F, -1.0F, 0.0F)
         };
      } else {
         avector3f = new Vector3f[]{
            new Vector3f(-1.0F, -1.0F, 0.0F), new Vector3f(-1.0F, 1.0F, 0.0F), new Vector3f(1.0F, 1.0F, 0.0F), new Vector3f(1.0F, -1.0F, 0.0F)
         };
      }

      float f4 = this.getQuadSize(pPartialTicks);

      for (int i = 0; i < 4; i++) {
         Vector3f vector3f = avector3f[i];
         vector3f.rotate(quaternion);
         vector3f.mul(f4);
         vector3f.add(f, f1, f2);
      }

      int worldLight = this.getLightColor(pPartialTicks);
      int frameToRender = Config.CLIENT.particleRenderMode.get() == Config.Client.ParticleRenderMode.VANILA ? 0 : this.baseFrameOnSheet;
      ResourceLocation baseTexture = ExplosionTextureManager.getInstance().getTexture(this.baseSheetIndex);
      this.renderFrame(avector3f, baseTexture, frameToRender, this.rCol, this.gCol, this.bCol, this.alpha, worldLight);
      if (Config.CLIENT.particleRenderMode.get() == Config.Client.ParticleRenderMode.REALISTIC
         || Config.CLIENT.particleRenderMode.get() == Config.Client.ParticleRenderMode.REALISTIC_2) {
         ResourceLocation emissiveTexture = ExplosionTextureManager.getInstance().getTexture(this.emissiveSheetIndex);
         int fullBright = 15728880;
         this.renderFrame(avector3f, emissiveTexture, this.emissiveFrameOnSheet, this.rCol, this.gCol, this.bCol, this.alpha, fullBright);
      } else if (this.age < this.smokeStartTick) {
         ResourceLocation emissiveTexture = ExplosionTextureManager.getInstance().getTexture(1);
         int fullBright = 15728880;
         this.renderFrame(avector3f, emissiveTexture, 0, this.rCol, this.gCol, this.bCol, this.alpha * 0.8F, fullBright);
      }
   }

   private void renderFrame(Vector3f[] vertices, ResourceLocation texture, int frame, float r, float g, float b, float a, int light) {
      if (texture != null && !(a <= 0.0F)) {
         float u0;
         float v0;
         float u1;
         float v1;
         if (frame == 0 && Config.CLIENT.particleRenderMode.get() == Config.Client.ParticleRenderMode.VANILA) {
            u0 = 0.0F;
            v0 = 0.0F;
            u1 = 1.0F;
            v1 = 1.0F;
         } else {
            float frameUWidth = 0.125F;
            float frameVHeight = 0.125F;
            int col = frame % 8;
            int row = frame / 8;
            u0 = col * frameUWidth;
            v0 = row * frameVHeight;
            u1 = u0 + frameUWidth;
            v1 = v0 + frameVHeight;
         }

         RenderType renderType = RenderType.entityTranslucent(texture);
         BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
         VertexConsumer buffer = bufferSource.getBuffer(renderType);
         addVertex(buffer, vertices[0], u0, v1, r, g, b, a, light);
         addVertex(buffer, vertices[1], u0, v0, r, g, b, a, light);
         addVertex(buffer, vertices[2], u1, v0, r, g, b, a, light);
         addVertex(buffer, vertices[3], u1, v1, r, g, b, a, light);
         bufferSource.endBatch(renderType);
      }
   }

   private static void addVertex(VertexConsumer buffer, Vector3f vertex, float u, float v, float r, float g, float b, float a, int light) {
      buffer.addVertex(vertex.x(), vertex.y(), vertex.z())
         .setColor(r, g, b, a)
         .setUv(u, v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(light)
         .setNormal(0.0F, 1.0F, 0.0F);
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.CUSTOM;
   }

   private int interpolate(float power, float p1, float v1, float p2, float v2) {
      if (p2 == p1) {
         return (int)v1;
      }

      float fraction = (power - p1) / (p2 - p1);
      return (int)(v1 + fraction * (v2 - v1));
   }

   private float updateHeightPercent() {
      return this.maxRadius <= 0.0F ? 0.5F : Math.max(0.25F, this.currentHeightPercent);
   }

   public int getLightColor(float pPartialTick) {
      if (Config.CLIENT.particleRenderMode.get() == Config.Client.ParticleRenderMode.VANILA) {
         float currentAge = this.age + pPartialTick;
         if (currentAge < this.fireTransitionEndTick) {
            return 15728880;
         }

         if (currentAge > this.smokeStartTick) {
            return super.getLightColor(pPartialTick);
         }

         float progress = (currentAge - this.fireTransitionEndTick) / (this.smokeStartTick - this.fireTransitionEndTick);
         int packedAmbient = super.getLightColor(pPartialTick);
         int skyLightAmbient = packedAmbient >> 20 & 15;
         int blockLightAmbient = packedAmbient >> 4 & 15;
         int skyLightCurrent = (int)Mth.lerp(progress, 15.0F, skyLightAmbient);
         int blockLightCurrent = (int)Mth.lerp(progress, 15.0F, blockLightAmbient);
         return skyLightCurrent << 20 | blockLightCurrent << 4;
      } else {
         return super.getLightColor(pPartialTick);
      }
   }
}
