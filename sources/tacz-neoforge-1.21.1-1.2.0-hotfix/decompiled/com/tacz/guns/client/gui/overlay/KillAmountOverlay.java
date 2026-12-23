package com.tacz.guns.client.gui.overlay;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.config.client.RenderConfig;
import com.tacz.guns.util.time.GunTime;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw.Layer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class KillAmountOverlay implements Layer {
   private static long killTimestamp = -1L;
   private static int killAmount = 0;

   public void render(GuiGraphics graphics, DeltaTracker delta) {
      int width = graphics.guiWidth();
      int height = graphics.guiHeight();
      if ((Boolean)RenderConfig.KILL_AMOUNT_ENABLE.get()) {
         int timeout = (int)((Double)RenderConfig.KILL_AMOUNT_DURATION_SECOND.get() * 1000.0);
         float colorCount = 30.0F;
         long remainTime = GunTime.nowMillis() - killTimestamp;
         if (GunTime.isWithin(killTimestamp, timeout)) {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            if (player instanceof IClientPlayerGunOperator && !player.isSpectator()) {
               ItemStack stack = player.getMainHandItem();
               if (stack.getItem() instanceof IGun) {
                  String text;
                  if (killAmount < 10) {
                     text = "☠ x 0" + killAmount;
                  } else {
                     text = "☠ x " + killAmount;
                  }

                  int fontWith = mc.font.width(text);
                  double fadeOutTime = timeout / 3.0 * 2.0;
                  float hue = (1.0F - Math.min(killAmount / colorCount, 1.0F)) * 0.15F;
                  int alpha = 255;
                  if (remainTime > fadeOutTime) {
                     alpha = 255 - (int)((remainTime - fadeOutTime) / (timeout - fadeOutTime) * 240.0);
                  }

                  int color = Mth.hsvToRgb(hue, 0.75F, 1.0F) + (alpha << 24);
                  RenderSystem.enableBlend();
                  RenderSystem.defaultBlendFunc();
                  PoseStack poseStack = graphics.pose();
                  poseStack.pushPose();
                  poseStack.scale(0.5F, 0.5F, 1.0F);
                  graphics.drawString(mc.font, text, (int)(width - fontWith / 2.0F), (height - 45) * 2 - 1, color);
                  poseStack.popPose();
                  RenderSystem.disableBlend();
               }
            }
         }
      }
   }

   public static void markTimestamp() {
      int timeout = (int)((Double)RenderConfig.KILL_AMOUNT_DURATION_SECOND.get() * 1000.0);
      if (!GunTime.isWithin(killTimestamp, timeout)) {
         killAmount = 0;
      }

      killTimestamp = GunTime.nowMillis();
      killAmount++;
   }

   public static void resetTimestamp() {
      killTimestamp = -1L;
      killAmount = 0;
   }
}
