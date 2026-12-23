package com.mrh0.createaddition.blocks.rolling_mill;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;

public class RollingMillRenderer extends KineticBlockEntityRenderer {
   public RollingMillRenderer(Context dispatcher) {
      super(dispatcher);
   }

   protected BlockState getRenderedBlockState(KineticBlockEntity te) {
      return shaft(getRotationAxisOf(te));
   }

   protected void renderSafe(KineticBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
      if (!VisualizationManager.supportsVisualization(be.getLevel())) {
         BlockState blockState = be.getBlockState();
         BlockPos pos = be.getBlockPos();
         VertexConsumer vb = buffer.getBuffer(RenderType.solid());
         int packedLightmapCoords = LevelRenderer.getLightColor(be.getLevel(), pos);
         SuperByteBuffer shaft = CachedBuffers.partial(AllPartialModels.SHAFT_HALF, blockState);
         Axis axis = getRotationAxisOf(be);
         ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)shaft.rotateCentered(axis == Axis.Z ? 0.0F : (float) (Math.PI / 2), Direction.UP))
                  .translate(0.0F, 0.25F, 0.0F))
               .rotateCentered(getAngleForBe(be, pos, axis), Direction.NORTH))
            .light(packedLightmapCoords)
            .renderInto(ms, vb);
         ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)shaft.rotateCentered(
                     axis == Axis.Z ? (float) Math.PI : (float) (Math.PI * 3.0 / 2.0), Direction.UP
                  ))
                  .translate(0.0F, 0.25F, 0.0F))
               .rotateCentered(-getAngleForBe(be, pos, axis), Direction.NORTH))
            .light(packedLightmapCoords)
            .renderInto(ms, vb);
      }
   }
}
