package com.railwayteam.railways.content.smokestack.block.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.content.smokestack.block.DieselSmokeStackBlock;
import com.railwayteam.railways.content.smokestack.block.be.DieselSmokeStackBlockEntity;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;

public class DieselSmokeStackRenderer extends SmartBlockEntityRenderer<DieselSmokeStackBlockEntity> {
   public DieselSmokeStackRenderer(Context context) {
      super(context);
   }

   protected void renderSafe(DieselSmokeStackBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
      Direction dir = (Direction)be.getBlockState().getValue(DieselSmokeStackBlock.FACING);
      SuperByteBuffer byteBuffer = CachedBuffers.partial(CRBlockPartials.DIESEL_STACK_FAN, be.getBlockState());
      byteBuffer.light(light);
      float fanAngle = (float)be.getFanRotation(be.getRpm(partialTicks));
      byteBuffer.translate(0.5, 0.5, 0.5);
      switch (dir) {
         case UP:
         default:
            break;
         case DOWN:
            byteBuffer.rotateXDegrees(180.0F);
            break;
         case NORTH:
            byteBuffer.rotateXDegrees(90.0F);
            break;
         case SOUTH:
            byteBuffer.rotateXDegrees(-90.0F);
            break;
         case EAST:
            byteBuffer.rotateZDegrees(-90.0F);
            break;
         case WEST:
            byteBuffer.rotateZDegrees(90.0F);
      }

      byteBuffer.rotateYDegrees(fanAngle);

      float yOffset = switch (dir) {
         case NORTH -> 0.8F;
         case SOUTH -> 0.8F;
         default -> 0.0F;
      };
      byteBuffer.translate(-0.5, -0.5 + yOffset, -0.5);
      byteBuffer.renderInto(ms, buffer.getBuffer(RenderType.cutout()));
   }
}
