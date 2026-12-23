package com.railwayteam.railways.content.conductor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.AllPartialModels;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class ConductorRemoteLayer<T extends ConductorEntity, M extends ConductorEntityModel<T>> extends RenderLayer<T, M> {
   public ConductorRemoteLayer(RenderLayerParent<T, M> pRenderer) {
      super(pRenderer);
   }

   public void render(
      @NotNull PoseStack poseStack,
      @NotNull MultiBufferSource buffer,
      int packedLight,
      @NotNull T conductorEntity,
      float limbSwing,
      float limbSwingAmount,
      float partialTick,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      if (conductorEntity.getJob() == ConductorEntity.Job.REMOTE_CONTROL) {
         poseStack.pushPose();
         ((ConductorEntityModel)this.getParentModel()).getHead().translateAndRotate(poseStack);
         ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(CRBlockPartials.CONDUCTOR_ANTENNA, Blocks.AIR.defaultBlockState())
                     .rotateXDegrees(180.0F))
                  .translate(0.1875, 0.21875, 0.0))
               .rotateZDegrees(-30.0F))
            .light(packedLight)
            .renderInto(poseStack, buffer.getBuffer(RenderType.cutoutMipped()));
         poseStack.popPose();
      } else if (conductorEntity.getJob() == ConductorEntity.Job.SPY) {
         poseStack.pushPose();
         ((ConductorEntityModel)this.getParentModel()).getHead().translateAndRotate(poseStack);
         ((SuperByteBuffer)((SuperByteBuffer)CachedBuffers.partial(AllPartialModels.BLAZE_GOGGLES, Blocks.AIR.defaultBlockState()).rotateZDegrees(180.0F))
               .translate(-0.5, 0.125, -0.5))
            .light(packedLight)
            .renderInto(poseStack, buffer.getBuffer(RenderType.cutoutMipped()));
         poseStack.popPose();
      }
   }
}
