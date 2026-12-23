package com.mrh0.createaddition.compat.jei;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrh0.createaddition.blocks.tesla_coil.TeslaCoilBlock;
import com.mrh0.createaddition.index.CABlocks;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import com.simibubi.create.compat.jei.category.sequencedAssembly.SequencedAssemblySubCategory;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class ChargingAssemblySubCategory extends SequencedAssemblySubCategory {
   public ChargingAssemblySubCategory() {
      super(25);
   }

   public void draw(SequencedRecipe<?> sequencedRecipe, GuiGraphics gg, double mouseX, double mouseY, int index) {
      PoseStack ms = gg.pose();
      ms.pushPose();
      ms.translate(-5.0F, 50.0F, 0.0F);
      ms.scale(0.6F, 0.6F, 0.6F);
      ms.translate(this.getWidth() / 2, 0.0F, 200.0F);
      ms.mulPose(Axis.XP.rotationDegrees(-15.5F));
      ms.mulPose(Axis.YP.rotationDegrees(22.5F));
      AnimatedKinetics.defaultBlockElement(
            (BlockState)((BlockState)CABlocks.TESLA_COIL.getDefaultState().setValue(TeslaCoilBlock.FACING, Direction.UP))
               .setValue(TeslaCoilBlock.POWERED, true)
         )
         .scale(24.0)
         .render(gg);
      ms.popPose();
   }
}
