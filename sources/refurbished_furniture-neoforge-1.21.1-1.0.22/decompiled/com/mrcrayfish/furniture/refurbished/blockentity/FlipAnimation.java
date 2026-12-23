package com.mrcrayfish.furniture.refurbished.blockentity;

import net.minecraft.util.Mth;

public class FlipAnimation {
   public static final int FLIP_ANIMATION_LENGTH = 15;
   private boolean flipping;
   private int animation;

   public void play() {
      this.flipping = true;
      this.animation = 0;
   }

   public boolean isPlaying() {
      return this.flipping && this.animation < 15;
   }

   public float getTime(float partialTick) {
      return Mth.clamp(Mth.lerp(partialTick, this.animation, this.animation + 1), 0.0F, 15.0F) / 15.0F;
   }

   public void tick() {
      if (this.flipping && this.animation < 15) {
         this.animation++;
         if (this.animation == 15) {
            this.flipping = false;
         }
      }
   }
}
