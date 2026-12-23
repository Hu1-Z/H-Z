package org.admany.taczt.platform.fabric.v21.mixin.client;

import net.minecraft.class_1533;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_915;
import org.admany.taczt.platform.fabric.v21.client.gpu.GpuGunRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_915.class)
public abstract class GpuItemFrameMixin {
   @Inject(
      method = "render(Lnet/minecraft/world/entity/decoration/ItemFrame;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At("HEAD")
   )
   private void taczt$begin(class_1533 frame, float yaw, float delta, class_4587 pose, class_4597 source, int light, CallbackInfo ci) {
      GpuGunRenderer.enterFrame();
   }

   @Inject(
      method = "render(Lnet/minecraft/world/entity/decoration/ItemFrame;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At("RETURN")
   )
   private void taczt$end(class_1533 frame, float yaw, float delta, class_4587 pose, class_4597 source, int light, CallbackInfo ci) {
      GpuGunRenderer.leaveFrame();
   }
}
