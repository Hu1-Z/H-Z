package org.admany.taczt.platform.v21.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.ArrayDeque;
import java.util.Deque;
import org.admany.taczt.platform.v21.client.BedrockPoseStackPool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PoseStack.class)
public abstract class PoseStackMixin {
   @Unique
   private static final ThreadLocal<ArrayDeque<Pose>> taczt$poses = ThreadLocal.withInitial(ArrayDeque::new);

   @Redirect(method = "pushPose", at = @At(value = "NEW", target = "Lcom/mojang/blaze3d/vertex/PoseStack$Pose;"))
   private Pose taczt$copyPose(Pose source) {
      if (!BedrockPoseStackPool.isActive()) {
         return source.copy();
      }

      Pose reused = taczt$poses.get().pollFirst();
      if (reused == null) {
         return source.copy();
      }

      reused.pose().set(source.pose());
      reused.normal().set(source.normal());
      ((PoseNormalAccess)reused).taczt$trustedNormals(((PoseNormalAccess)source).taczt$trustedNormals());
      return reused;
   }

   @Redirect(method = "popPose", at = @At(value = "INVOKE", target = "Ljava/util/Deque;removeLast()Ljava/lang/Object;"))
   private Object taczt$returnPose(Deque<?> stack) {
      Object removed = stack.removeLast();
      if (BedrockPoseStackPool.isActive() && removed instanceof Pose pose && taczt$poses.get().size() < 96) {
         taczt$poses.get().offerFirst(pose);
      }

      return removed;
   }
}
