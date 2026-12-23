package net.mehvahdjukaar.supplementaries.mixins;

import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.ICarryingMovingPiston;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.PistonHeadRenderer;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PistonHeadRenderer.class)
public class PistonHeadRendererMixin {
   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void supp$renderCarriedBlockEntity(
      PistonMovingBlockEntity piston,
      float partialTick,
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      int packedLight,
      int packedOverlay,
      CallbackInfo ci
   ) {
      if (piston instanceof ICarryingMovingPiston carrying) {
         if (!(piston.getProgress(partialTick) > 1.0F)) {
            if (carrying.supp$getCarriedBlockEntityNbt() != null) {
               BlockEntity carriedBE = carrying.supp$getOrCreateCachedCarriedBlockEntity();
               if (carriedBE != null) {
                  BlockEntityRenderer<BlockEntity> renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(carriedBE);
                  if (renderer != null) {
                     poseStack.pushPose();
                     poseStack.translate(piston.getXOff(partialTick), piston.getYOff(partialTick), piston.getZOff(partialTick));
                     renderer.render(carriedBE, partialTick, poseStack, bufferSource, packedLight, packedOverlay);
                     poseStack.popPose();
                     if (piston.getMovedState().getRenderShape() != RenderShape.MODEL) {
                        ci.cancel();
                     }
                  }
               }
            }
         }
      }
   }
}
