package com.cookiecraftmods.mdm.mixin;

import com.cookiecraftmods.mdm.client.placement.PlacementPreview;
import com.cookiecraftmods.mdm.placement.PrecisePlacement;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class PlacementPreviewMixin {
   @Inject(method = "renderHitOutline", at = @At("RETURN"))
   private void mdm$preview(
      PoseStack pose,
      VertexConsumer lines,
      Entity entity,
      double cameraX,
      double cameraY,
      double cameraZ,
      BlockPos target,
      BlockState targetState,
      CallbackInfo callback
   ) {
      PrecisePlacement.Plan plan = PlacementPreview.current();
      if (plan != null) {
         Minecraft mc = Minecraft.getInstance();
         BufferSource buffers = mc.renderBuffers().bufferSource();
         pose.pushPose();
         pose.translate(plan.pos().getX() - cameraX, plan.pos().getY() - cameraY, plan.pos().getZ() - cameraZ);
         VertexConsumer vertices = buffers.getBuffer(RenderType.lines());
         plan.shape()
            .forAllBoxes(
               (x0, y0, z0, x1, y1, z1) -> LevelRenderer.renderLineBox(
                  pose, vertices, x0, y0, z0, x1, y1, z1, plan.valid() ? 0.2F : 1.0F, plan.valid() ? 1.0F : 0.2F, 0.2F, 0.8F
               )
            );
         pose.translate(plan.offset().x, plan.offset().y, plan.offset().z);
         mc.getBlockRenderer().renderSingleBlock(plan.state(), pose, buffers, 15728880, OverlayTexture.NO_OVERLAY);
         pose.popPose();
      }
   }
}
