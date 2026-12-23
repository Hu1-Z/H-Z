package org.admany.taczt.platform.forge.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import org.admany.taczt.platform.forge.client.CachedBoneTransform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BedrockPart.class, remap = false)
public abstract class CachedBoneTransformMixin {
   @Unique
   private static final boolean TACZT$CACHED_BONES = Boolean.parseBoolean(System.getProperty("taczt.render.cachedBones", "true"));
   @Unique
   private CachedBoneTransform taczt$localTransform;

   @Inject(method = "translateAndRotateAndScale", at = @At("HEAD"), cancellable = true)
   private void taczt$reuseLocalRotations(PoseStack stack, CallbackInfo ci) {
      if (TACZT$CACHED_BONES && RenderSystem.isOnRenderThread()) {
         if (this.taczt$localTransform == null) {
            this.taczt$localTransform = new CachedBoneTransform();
         }

         this.taczt$localTransform.apply((BedrockPart)this, stack);
         ci.cancel();
      }
   }
}
