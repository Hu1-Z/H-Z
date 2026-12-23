package org.admany.taczt.platform.forge.mixin.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import org.admany.taczt.platform.forge.client.gpu.GpuGunRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BedrockPart.class, remap = false)
public abstract class GpuBedrockPartMixin {
   @Inject(method = "compile", at = @At("HEAD"), cancellable = true)
   private void taczt$capture(Pose pose, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a, CallbackInfo ci) {
      if (GpuGunRenderer.capture((BedrockPart)this, pose, consumer, light, overlay, r, g, b, a)) {
         ci.cancel();
      }
   }
}
