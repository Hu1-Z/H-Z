package com.mrh0.createaddition.compat.jei;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrh0.createaddition.blocks.tesla_coil.TeslaCoilBlock;
import com.mrh0.createaddition.index.CABlocks;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class AnimatedTeslaCoil extends AnimatedKinetics {
   public void draw(GuiGraphics gg, int xOffset, int yOffset) {
      PoseStack matrixStack = gg.pose();
      matrixStack.pushPose();
      matrixStack.translate(xOffset, yOffset, 0.0F);
      AllGuiTextures.JEI_SHADOW.render(gg, -16, 13);
      matrixStack.translate(-2.0F, 18.0F, 0.0F);
      int scale = 22;
      GuiGameElement.of(
            (BlockState)((BlockState)CABlocks.TESLA_COIL.getDefaultState().setValue(TeslaCoilBlock.FACING, Direction.DOWN))
               .setValue(TeslaCoilBlock.POWERED, true)
         )
         .rotateBlock(22.5, 22.5, 0.0)
         .scale(scale)
         .render(gg);
      matrixStack.popPose();
   }
}
