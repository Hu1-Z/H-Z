package com.railwayteam.railways.content.smokestack.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.TextureSheetParticle;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class CustomAnimatedTextureSheetParticle extends TextureSheetParticle {
   protected CustomAnimatedTextureSheetParticle(ClientLevel clientLevel, double d, double e, double f) {
      super(clientLevel, d, e, f);
   }

   protected CustomAnimatedTextureSheetParticle(ClientLevel clientLevel, double d, double e, double f, double g, double h, double i) {
      super(clientLevel, d, e, f, g, h, i);
   }

   protected abstract double getAnimationProgress();

   protected int frameWidthFactor() {
      return 1;
   }

   protected int frameHeightFactor() {
      return 1;
   }

   protected float getU0() {
      return this.sprite.getU0();
   }

   protected float getU1() {
      return this.sprite.getU1();
   }

   protected float getV0() {
      int spriteHeight = this.sprite.contents().height();
      int spriteWidth = this.sprite.contents().width();
      int frames = spriteHeight * this.frameWidthFactor() / (spriteWidth * this.frameHeightFactor());
      int frameNumber = Math.min((int)(frames * this.getAnimationProgress()), frames - 1);
      float vMin = this.sprite.getV0();
      float vMax = this.sprite.getV1();
      float frameSize = (vMax - vMin) / frames;
      return vMin + frameNumber * frameSize;
   }

   protected float getV1() {
      int spriteHeight = this.sprite.contents().height();
      int spriteWidth = this.sprite.contents().width();
      int frames = spriteHeight * this.frameWidthFactor() / (spriteWidth * this.frameHeightFactor());
      int frameNumber = Math.min((int)(frames * this.getAnimationProgress()), frames - 1);
      float vMin = this.sprite.getV0();
      float vMax = this.sprite.getV1();
      float frameSize = (vMax - vMin) / frames;
      return vMin + (frameNumber + 1) * frameSize;
   }
}
