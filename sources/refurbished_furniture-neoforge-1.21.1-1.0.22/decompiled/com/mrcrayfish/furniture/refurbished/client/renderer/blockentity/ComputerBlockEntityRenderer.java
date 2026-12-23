package com.mrcrayfish.furniture.refurbished.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.furniture.refurbished.block.CuttingBoardBlock;
import com.mrcrayfish.furniture.refurbished.blockentity.ComputerBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;

public class ComputerBlockEntityRenderer implements BlockEntityRenderer<ComputerBlockEntity> {
   public ComputerBlockEntityRenderer(Context context) {
   }

   public void render(ComputerBlockEntity computer, float partialTick, PoseStack poseStack, MultiBufferSource source, int light, int overlay) {
      if (computer.isNodePowered()) {
         poseStack.pushPose();
         Direction direction = (Direction)computer.getBlockState().getValue(CuttingBoardBlock.DIRECTION);
         poseStack.translate(0.5, 0.0, 0.5);
         poseStack.mulPose(Axis.YN.rotation((float) (Math.PI / 2) * direction.get2DDataValue()));
         poseStack.translate(-0.5, 0.0, -0.345);
         poseStack.popPose();
      }

      ElectricBlockEntityRenderer.drawNodeAndConnections(computer);
   }
}
