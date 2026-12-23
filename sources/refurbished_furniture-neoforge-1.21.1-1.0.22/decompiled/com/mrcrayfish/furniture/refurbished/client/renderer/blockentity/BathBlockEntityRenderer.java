package com.mrcrayfish.furniture.refurbished.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrcrayfish.furniture.refurbished.block.BathBlock;
import com.mrcrayfish.furniture.refurbished.blockentity.BathBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.fluid.FluidContainer;
import com.mrcrayfish.furniture.refurbished.client.util.SimpleFluidRenderer;
import java.util.Objects;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class BathBlockEntityRenderer implements BlockEntityRenderer<BathBlockEntity> {
   public BathBlockEntityRenderer(Context context) {
   }

   public void render(BathBlockEntity bath, float partialTick, PoseStack poseStack, MultiBufferSource source, int light, int overlay) {
      FluidContainer container = bath.getFluidContainer();
      if (container != null && !container.isEmpty()) {
         BlockState state = bath.getBlockState();
         if (state.hasProperty(BathBlock.DIRECTION)) {
            Direction direction = (Direction)state.getValue(BathBlock.DIRECTION);
            Level level = Objects.requireNonNull(bath.getLevel());
            AABB box = this.getFluidBox(bath, direction);
            SimpleFluidRenderer.drawContainer(level, bath.getBlockPos(), container, box, poseStack, source, light);
         }
      }
   }

   private AABB getFluidBox(BathBlockEntity bath, Direction direction) {
      return bath.isHead()
         ? SimpleFluidRenderer.createRotatedBox(direction, 0.0, 4.0, 2.0, 12.0, 15.0, 14.0)
         : SimpleFluidRenderer.createRotatedBox(direction, 2.0, 4.0, 2.0, 16.0, 15.0, 14.0);
   }
}
