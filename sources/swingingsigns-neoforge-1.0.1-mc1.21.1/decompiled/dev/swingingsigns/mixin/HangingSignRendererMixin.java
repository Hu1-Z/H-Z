package dev.swingingsigns.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.swingingsigns.client.SignPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.HangingSignRenderer;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(HangingSignRenderer.class)
public abstract class HangingSignRendererMixin {
   @WrapMethod(
      method = "render(Lnet/minecraft/world/level/block/entity/SignBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V"
   )
   private void swingingsigns$swing(
      SignBlockEntity sign, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay, Operation<Void> original
   ) {
      boolean pushed = SignPose.begin(poseStack, sign.getBlockPos(), sign.getBlockState(), partialTick);

      try {
         original.call(new Object[]{sign, partialTick, poseStack, buffers, light, overlay});
      } finally {
         if (pushed) {
            poseStack.popPose();
         }
      }
   }
}
