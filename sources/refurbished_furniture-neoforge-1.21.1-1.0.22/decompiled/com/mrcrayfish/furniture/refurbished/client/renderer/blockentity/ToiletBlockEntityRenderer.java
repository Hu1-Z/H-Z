package com.mrcrayfish.furniture.refurbished.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mrcrayfish.furniture.refurbished.block.BasinBlock;
import com.mrcrayfish.furniture.refurbished.blockentity.ToiletBlockEntity;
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

public class ToiletBlockEntityRenderer implements BlockEntityRenderer<ToiletBlockEntity> {
   public ToiletBlockEntityRenderer(Context context) {
   }

   public void render(ToiletBlockEntity toilet, float partialTick, PoseStack poseStack, MultiBufferSource source, int light, int overlay) {
      FluidContainer container = toilet.getFluidContainer();
      if (container != null && !container.isEmpty()) {
         BlockState state = toilet.getBlockState();
         if (state.hasProperty(BasinBlock.DIRECTION)) {
            Direction direction = (Direction)state.getValue(BasinBlock.DIRECTION);
            Level level = Objects.requireNonNull(toilet.getLevel());
            AABB box = SimpleFluidRenderer.createRotatedBox(direction, 3.0, 5.0, 5.0, 11.0, 8.0, 11.0);
            SimpleFluidRenderer.drawContainer(level, toilet.getBlockPos(), container, box, poseStack, source, light);
         }
      }
   }
}
