package org.admany.taczt.platform.forge.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.functional.AttachmentRender;
import org.admany.taczt.platform.forge.client.AttachmentPoseStackPool;
import org.admany.taczt.platform.forge.client.GunRenderProfiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AttachmentRender.class, remap = false)
public abstract class AttachmentRenderModernMixin {
   @Unique
   private static long taczt$attachmentDeferredStarted;

   @Inject(method = "lambda$render$3", at = @At("HEAD"), require = 1)
   private void taczt$beginAttachmentPoseScope(CallbackInfo callback) {
      taczt$attachmentDeferredStarted = GunRenderProfiler.begin();
      AttachmentPoseStackPool.enter();
   }

   @Inject(method = "lambda$render$3", at = @At("RETURN"), require = 1)
   private void taczt$endAttachmentPoseScope(CallbackInfo callback) {
      AttachmentPoseStackPool.leave();
      GunRenderProfiler.endAttachmentDeferred(taczt$attachmentDeferredStarted);
   }

   @Redirect(method = "lambda$render$3", at = @At(value = "NEW", target = "Lcom/mojang/blaze3d/vertex/PoseStack;"), require = 1)
   private PoseStack taczt$borrowAttachmentPoseStack() {
      return AttachmentPoseStackPool.borrow();
   }
}
