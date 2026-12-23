package com.mrcrayfish.furniture.refurbished.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrcrayfish.furniture.refurbished.block.BasinBlock;
import com.mrcrayfish.furniture.refurbished.blockentity.BasinBlockEntity;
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

public class BasinBlockEntityRenderer implements BlockEntityRenderer<BasinBlockEntity> {
   public BasinBlockEntityRenderer(Context context) {
   }

   public void render(BasinBlockEntity basin, float partialTick, PoseStack poseStack, MultiBufferSource source, int light, int overlay) {
      FluidContainer container = basin.getFluidContainer();
      if (container != null && !container.isEmpty()) {
         BlockState state = basin.getBlockState();
         if (state.hasProperty(BasinBlock.DIRECTION)) {
            Direction direction = (Direction)state.getValue(BasinBlock.DIRECTION);
            Level level = Objects.requireNonNull(basin.getLevel());
            AABB box = SimpleFluidRenderer.createRotatedBox(direction, 4.0, 13.0, 2.0, 12.0, 15.0, 14.0);
            SimpleFluidRenderer.drawContainer(level, basin.getBlockPos(), container, box, poseStack, source, light);
         }
      }
   }
}
