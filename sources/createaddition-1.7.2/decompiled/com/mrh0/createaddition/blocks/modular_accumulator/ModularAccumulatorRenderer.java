package com.mrh0.createaddition.blocks.modular_accumulator;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mrh0.createaddition.index.CAPartials;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import dev.engine_room.flywheel.lib.transform.PoseTransformStack;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class ModularAccumulatorRenderer extends SafeBlockEntityRenderer<ModularAccumulatorBlockEntity> {
   public ModularAccumulatorRenderer(Context context) {
   }

   protected void renderSafe(ModularAccumulatorBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      if (be.isController()) {
         this.renderDial(be, partialTicks, ms, buffer, light, overlay);
         be.observe();
      }
   }

   protected void renderDial(ModularAccumulatorBlockEntity te, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      BlockState blockState = te.getBlockState();
      VertexConsumer vb = buffer.getBuffer(RenderType.solid());
      ms.pushPose();
      TransformStack<PoseTransformStack> msr = TransformStack.of(ms);
      msr.translate(te.width / 2.0F, te.height - 0.5F, te.width / 2.0F);
      float dialPivotY = 0.375F;
      float dialPivotZ = 0.5F;
      float progress = te.gauge.getValue(partialTicks);

      for (Direction d : Iterate.horizontalDirections) {
         ms.pushPose();
         ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(CAPartials.ACCUMULATOR_GUAGE, blockState).rotateYDegrees(d.toYRot()))
                  .uncenter())
               .translate(te.width / 2.0F - 0.375F, 0.0F, 0.0F))
            .light(light)
            .renderInto(ms, vb);
         ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(
                                 CAPartials.ACCUMULATOR_DIAL, blockState
                              )
                              .rotateYDegrees(d.toYRot()))
                           .uncenter())
                        .translate(te.width / 2.0F - 0.375F, 0.0F, 0.0F))
                     .translate(0.0F, dialPivotY, dialPivotZ))
                  .rotateXDegrees(-180.0F * progress))
               .translate(0.0F, -dialPivotY, -dialPivotZ))
            .light(light)
            .renderInto(ms, vb);
         ms.popPose();
      }

      ms.popPose();
   }

   public boolean shouldRenderOffScreen(ModularAccumulatorBlockEntity te) {
      return te.isController();
   }
}
