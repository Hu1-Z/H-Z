package com.zigythebird.playeranim.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.zigythebird.playeranim.animation.PlayerAnimManager;
import com.zigythebird.playeranim.util.RenderUtil;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import com.zigythebird.playeranimcore.bones.PlayerAnimBone;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerRenderer.class, priority = 2000)
public abstract class PlayerRendererMixin {
   @Inject(
      method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At("HEAD")
   )
   private void modifyRenderState(
      AbstractClientPlayer entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci
   ) {
      PlayerAnimManager animation = entity.playerAnimLib$getAnimManager();
      animation.setTickDelta(partialTicks);
   }

   @Inject(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V", at = @At("RETURN"))
   private void applyBodyTransforms(AbstractClientPlayer player, PoseStack poseStack, float f, float bodyYaw, float tickDelta, float scale, CallbackInfo ci) {
      PlayerAnimManager animationPlayer = player.playerAnimLib$getAnimManager();
      if (animationPlayer != null && animationPlayer.isActive()) {
         player.playerAnimLib$getAnimProcessor().handleAnimations(animationPlayer.getTickDelta(), false);
         if (FirstPersonMode.isFirstPersonPass() && player == Minecraft.getInstance().cameraEntity) {
            float pitch = player.getViewXRot(tickDelta);
            float headYaw = player.getViewYRot(tickDelta);
            if (animationPlayer.isFirstPersonFollowsCamera()) {
               poseStack.translate(0.0F, player.getEyeHeight(), 0.0F);
               poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
               poseStack.mulPose(Axis.YP.rotationDegrees(bodyYaw - headYaw));
               poseStack.translate(0.0F, -player.getEyeHeight(), 0.0F);
            }
         }

         PlayerAnimBone body = animationPlayer.get3DTransform(new PlayerAnimBone("body"));
         poseStack.scale(body.getScaleX(), body.getScaleY(), body.getScaleZ());
         poseStack.translate(-body.getPosX() / 16.0F, body.getPosY() / 16.0F + 0.75, body.getPosZ() / 16.0F);
         body.rotX *= -1.0F;
         body.rotY *= -1.0F;
         RenderUtil.rotateMatrixAroundBone(poseStack, body);
         poseStack.translate(0.0, -0.75, 0.0);
      }
   }
}
