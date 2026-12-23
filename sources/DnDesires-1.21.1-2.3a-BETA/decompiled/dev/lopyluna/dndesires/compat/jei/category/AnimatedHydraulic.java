package dev.lopyluna.dndesires.compat.jei.category;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import dev.lopyluna.dndesires.register.DesiresBlocks;
import dev.lopyluna.dndesires.register.client.DesiresPartialModels;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;

public class AnimatedHydraulic extends AnimatedKinetics {
   private final boolean basin;

   public AnimatedHydraulic(boolean basin) {
      this.basin = basin;
   }

   public void draw(@NotNull GuiGraphics graphics, int xOffset, int yOffset) {
      PoseStack matrixStack = graphics.pose();
      matrixStack.pushPose();
      matrixStack.translate(xOffset, yOffset, 200.0F);
      matrixStack.mulPose(Axis.XP.rotationDegrees(-15.5F));
      matrixStack.mulPose(Axis.YP.rotationDegrees(22.5F));
      int scale = this.basin ? 23 : 24;
      this.blockElement(this.shaft(net.minecraft.core.Direction.Axis.Z)).rotateBlock(0.0, 0.0, getCurrentAngle()).scale(scale).render(graphics);
      this.blockElement(DesiresBlocks.HYDRAULIC_PRESS.getDefaultState()).scale(scale).render(graphics);
      this.blockElement(DesiresPartialModels.HYDRAULIC_HEAD).atLocal(0.0, -this.getAnimatedHeadOffset(), 0.0).scale(scale).render(graphics);
      if (this.basin) {
         this.blockElement(AllBlocks.BASIN.getDefaultState()).atLocal(0.0, 1.65, 0.0).scale(scale).render(graphics);
      }

      matrixStack.popPose();
   }

   private float getAnimatedHeadOffset() {
      float cycle = (AnimationTickHolder.getRenderTime() - this.offset * 8) % 30.0F;
      if (cycle < 10.0F) {
         float progress = cycle / 10.0F;
         return -(progress * progress * progress);
      } else if (cycle < 15.0F) {
         return -1.0F;
      } else {
         return cycle < 20.0F ? -1.0F + (1.0F - (20.0F - cycle) / 5.0F) : 0.0F;
      }
   }
}
