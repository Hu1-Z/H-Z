package org.admany.taczt.platform.forge.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.Deque;
import org.admany.taczt.platform.forge.client.BedrockPoseStackPool;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PoseStack.class)
public abstract class PoseStackMixin {
   @Redirect(method = "pushPose", at = @At(value = "NEW", target = "Lorg/joml/Matrix4f;"), require = 1)
   private Matrix4f taczt$borrowPoseMatrix(Matrix4fc source) {
      return BedrockPoseStackPool.borrowPoseMatrix(source);
   }

   @Redirect(method = "pushPose", at = @At(value = "NEW", target = "Lorg/joml/Matrix3f;"), require = 1)
   private Matrix3f taczt$borrowNormalMatrix(Matrix3fc source) {
      return BedrockPoseStackPool.borrowNormalMatrix(source);
   }

   @Redirect(method = "popPose", at = @At(value = "INVOKE", target = "Ljava/util/Deque;removeLast()Ljava/lang/Object;"), require = 1)
   private Object taczt$releasePose(Deque<?> stack) {
      Object removed = stack.removeLast();
      if (BedrockPoseStackPool.isActive() && removed instanceof Pose pose) {
         BedrockPoseStackPool.release(pose);
      }

      return removed;
   }
}
