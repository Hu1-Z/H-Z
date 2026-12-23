package com.copycatsplus.copycats.content.copycat.fluid_pipe;

import com.copycatsplus.copycats.content.copycat.fluid_pipe.neoforge.CopycatFluidPipeRendererImpl;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;

public class CopycatFluidPipeRenderer extends SafeBlockEntityRenderer<CopycatFluidPipeBlockEntity> {
   public CopycatFluidPipeRenderer(Context context) {
   }

   protected void renderSafe(CopycatFluidPipeBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      renderSafe(this, be, partialTicks, ms, buffer, light, overlay);
   }

   @ExpectPlatform
   @Transformed
   public static void renderSafe(
      CopycatFluidPipeRenderer renderer, CopycatFluidPipeBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay
   ) {
      CopycatFluidPipeRendererImpl.renderSafe(renderer, be, partialTicks, ms, buffer, light, overlay);
   }
}
