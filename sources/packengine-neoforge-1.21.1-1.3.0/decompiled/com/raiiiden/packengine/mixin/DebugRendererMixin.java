package com.raiiiden.packengine.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.raiiiden.packengine.client.MeleeFeedback;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.debug.DebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugRenderer.class)
public abstract class DebugRendererMixin {
   @Inject(method = "render", at = @At("TAIL"))
   private void packengine$hitboxes(PoseStack poseStack, BufferSource buffers, double camX, double camY, double camZ, CallbackInfo ci) {
      MeleeFeedback.renderDebug(poseStack, buffers, camX, camY, camZ);
   }
}
