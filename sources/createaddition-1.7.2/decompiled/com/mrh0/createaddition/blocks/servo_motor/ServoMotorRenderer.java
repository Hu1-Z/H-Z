package com.mrh0.createaddition.blocks.servo_motor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.bearing.BearingRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class ServoMotorRenderer extends BearingRenderer<ServoMotorBlockEntity> {
   public ServoMotorRenderer(Context context) {
      super(context);
   }

   protected void renderSafe(ServoMotorBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      if (!VisualizationManager.supportsVisualization(be.getLevel())) {
         Direction facing = (Direction)be.getBlockState().getValue(BlockStateProperties.FACING);
         SuperByteBuffer superBuffer = CachedBuffers.partial(AllPartialModels.BEARING_TOP, be.getBlockState());
         float interpolatedAngle = be.getInterpolatedAngle(partialTicks - 1.0F);
         kineticRotationTransform(superBuffer, be, facing.getAxis(), (float)(interpolatedAngle / 180.0F * Math.PI), light);
         if (facing.getAxis().isHorizontal()) {
            superBuffer.rotateCentered(AngleHelper.rad(AngleHelper.horizontalAngle(facing.getOpposite())), Direction.UP);
         }

         superBuffer.rotateCentered(AngleHelper.rad(-90.0F - AngleHelper.verticalAngle(facing)), Direction.EAST);
         superBuffer.renderInto(ms, buffer.getBuffer(RenderType.solid()));
      }
   }
}
