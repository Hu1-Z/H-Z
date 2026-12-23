package org.admany.taczt.platform.fabric.v21.mixin.client;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.class_4587;
import net.minecraft.class_4587.class_4665;
import org.admany.taczt.platform.fabric.v21.client.BedrockPoseStackPool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(class_4587.class)
public abstract class PoseStackMixin {
   @Unique
   private static final ThreadLocal<ArrayDeque<class_4665>> taczt$poses = ThreadLocal.withInitial(ArrayDeque::new);

   @Redirect(method = "pushPose", at = @At(value = "NEW", target = "Lcom/mojang/blaze3d/vertex/PoseStack$Pose;"))
   private class_4665 taczt$copyPose(class_4665 source) {
      if (!BedrockPoseStackPool.isActive()) {
         return source.method_56822();
      }

      class_4665 reused = taczt$poses.get().pollFirst();
      if (reused == null) {
         return source.method_56822();
      }

      reused.method_23761().set(source.method_23761());
      reused.method_23762().set(source.method_23762());
      ((PoseNormalAccess)reused).taczt$trustedNormals(((PoseNormalAccess)source).taczt$trustedNormals());
      return reused;
   }

   @Redirect(method = "popPose", at = @At(value = "INVOKE", target = "Ljava/util/Deque;removeLast()Ljava/lang/Object;"))
   private Object taczt$returnPose(Deque<?> stack) {
      Object removed = stack.removeLast();
      if (BedrockPoseStackPool.isActive() && removed instanceof class_4665 pose && taczt$poses.get().size() < 96) {
         taczt$poses.get().offerFirst(pose);
      }

      return removed;
   }
}
