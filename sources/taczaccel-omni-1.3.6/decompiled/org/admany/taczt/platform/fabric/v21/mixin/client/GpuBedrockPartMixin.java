package org.admany.taczt.platform.fabric.v21.mixin.client;

import com.tacz.guns.client.model.bedrock.BedrockPart;
import net.minecraft.class_4588;
import net.minecraft.class_4587.class_4665;
import org.admany.taczt.platform.fabric.v21.client.gpu.GpuGunRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BedrockPart.class, remap = false)
public abstract class GpuBedrockPartMixin {
   @Inject(method = "compile", at = @At("HEAD"), cancellable = true)
   private void taczt$capture(class_4665 pose, class_4588 consumer, int light, int overlay, float r, float g, float b, float a, CallbackInfo ci) {
      if (GpuGunRenderer.capture((BedrockPart)this, pose, consumer, light, overlay, r, g, b, a)) {
         ci.cancel();
      }
   }
}
