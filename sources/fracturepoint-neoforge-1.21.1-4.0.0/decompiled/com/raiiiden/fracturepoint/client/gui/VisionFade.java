package com.raiiiden.fracturepoint.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.LayeredDraw.Layer;
import net.minecraft.util.Mth;

public final class VisionFade {
   private static final int FADE_IN = 3;
   private static final int HOLD = 3;
   private static final int FADE_OUT = 3;
   private static int delay = -1;
   private static int elapsed = -1;
   public static final Layer OVERLAY = (graphics, delta) -> {
      int width = graphics.guiWidth();
      int height = graphics.guiHeight();
      if (elapsed >= 0) {
         float time = elapsed + delta.getGameTimeDeltaPartialTick(false);
         float alpha;
         if (time < 3.0F) {
            alpha = time / 3.0F;
         } else if (time < 6.0F) {
            alpha = 1.0F;
         } else {
            alpha = 1.0F - (time - 3.0F - 3.0F) / 3.0F;
         }

         int a = (int)(Mth.clamp(alpha, 0.0F, 1.0F) * 255.0F);
         if (a > 0) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            graphics.fill(0, 0, width, height, a << 24);
            RenderSystem.disableBlend();
         }
      }
   };

   private VisionFade() {
   }

   public static void schedule(int toggleTick) {
      delay = Math.max(0, toggleTick - 3);
      elapsed = -1;
   }

   public static void tick() {
      if (delay >= 0) {
         if (delay-- == 0) {
            elapsed = 0;
         }
      } else if (elapsed >= 0) {
         if (++elapsed >= 9) {
            elapsed = -1;
         }
      }
   }
}
