package dev.lopyluna.dndesires.content.blocks.logistics.fluid_gauge;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import dev.lopyluna.dndesires.register.client.DesiresPartialModels;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class FluidGaugeRenderer extends SmartBlockEntityRenderer<FluidGaugeBE> {
   public FluidGaugeRenderer(Context context) {
      super(context);
   }

   protected void renderSafe(FluidGaugeBE be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
      Level level = be.getLevel();
      BlockState state = be.getBlockState();
      Direction facing = (Direction)state.getValue(FluidGaugeBlock.FACING);
      VertexConsumer vb = buffer.getBuffer(RenderType.cutout());
      ms.pushPose();
      float progress = be.target.getValue(partialTicks);
      float off = -180.0F;
      if (level != null && be.getBoiler(level.getBlockEntity(be.getBlockPos().relative(facing))) instanceof FluidTankBlockEntity tank) {
         progress = tank.boiler.gauge.getValue(partialTicks);
         off = -145.0F;
      }

      float dialPivotY = 0.375F;
      float dialPivotZ = 0.5F;
      float yRot = -facing.toYRot() - 180.0F;

      float x = switch (facing) {
         case NORTH, EAST -> 0.5F;
         case SOUTH, WEST -> -0.5F;
         default -> 0.0F;
      };

      float z = switch (facing) {
         case NORTH, WEST -> 0.5F;
         case EAST, SOUTH -> -0.5F;
         default -> 0.0F;
      };
      ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(
                                 DesiresPartialModels.GAUGE_NEEDLE, state
                              )
                              .rotateYDegrees(yRot))
                           .uncenter())
                        .translate(x, 0.5F, 0.0F))
                     .translate(0.0F, 0.0F, 0.0F))
                  .translate(dialPivotZ, dialPivotY, z))
               .rotateZDegrees(off * progress + 90.0F))
            .translate(-dialPivotZ, -dialPivotY, 0.0F))
         .light(light)
         .renderInto(ms, vb);
      ms.popPose();
   }
}
