package org.admany.taczt.platform.fabric.v21.mixin.client;

import com.tacz.guns.client.model.FunctionalBedrockPart;
import net.minecraft.class_4587;
import org.admany.taczt.platform.fabric.v21.client.BedrockPoseStackPool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = FunctionalBedrockPart.class, remap = false)
public abstract class FunctionalBedrockPartMixin {
   private static final String TACZT$FULL_RENDER = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V";

   @Redirect(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V"),
      require = 1,
      remap = true
   )
   private void taczt$enterPooledPoseScope(class_4587 poseStack) {
      BedrockPoseStackPool.enter();
      poseStack.method_22903();
   }

   @Redirect(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"),
      require = 1,
      remap = true
   )
   private void taczt$leavePooledPoseScope(class_4587 poseStack) {
      poseStack.method_22909();
      BedrockPoseStackPool.leave();
   }
}
