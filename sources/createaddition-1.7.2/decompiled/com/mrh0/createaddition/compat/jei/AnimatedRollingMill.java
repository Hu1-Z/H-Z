package com.mrh0.createaddition.compat.jei;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrh0.createaddition.index.CABlocks;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import net.minecraft.client.gui.GuiGraphics;

public class AnimatedRollingMill extends AnimatedKinetics {
   boolean shadow = true;

   public AnimatedRollingMill(boolean shadow) {
      this.shadow = shadow;
   }

   public AnimatedRollingMill() {
   }

   public void draw(GuiGraphics gg, int xOffset, int yOffset) {
      PoseStack matrixStack = gg.pose();
      matrixStack.pushPose();
      matrixStack.translate(xOffset, yOffset, 0.0F);
      if (this.shadow) {
         AllGuiTextures.JEI_SHADOW.render(gg, -16, 13);
      }

      matrixStack.translate(-2.0F, 18.0F, 0.0F);
      matrixStack.mulPose(Axis.XP.rotationDegrees(-22.5F));
      matrixStack.mulPose(Axis.YP.rotationDegrees(22.5F));
      int scale = 22;
      this.blockElement(this.shaft(net.minecraft.core.Direction.Axis.Z)).rotateBlock(0.0, 0.0, -getCurrentAngle()).scale(scale).render(gg);
      this.blockElement(this.shaft(net.minecraft.core.Direction.Axis.Z))
         .atLocal(0.0, -0.25, 0.0)
         .rotateBlock(0.0, 0.0, getCurrentAngle())
         .scale(scale)
         .render(gg);
      this.blockElement(CABlocks.ROLLING_MILL.getDefaultState()).rotateBlock(0.0, 0.0, 0.0).scale(scale).render(gg);
      matrixStack.popPose();
   }
}
