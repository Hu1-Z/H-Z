package org.admany.taczt.platform.forge.mixin.client;

import net.minecraft.client.Minecraft;
import org.admany.taczt.platform.forge.client.MeshLoaderSmokeProbe;
import org.admany.taczt.platform.forge.client.RenderPassProfiler;
import org.admany.taczt.platform.forge.client.ShaderRenderSmoke;
import org.admany.taczt.platform.forge.client.WholeFrameGpuTimers;
import org.admany.taczt.platform.forge.client.WholeFrameMetrics;
import org.admany.taczt.platform.forge.client.gpu.GpuGunRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class GpuMinecraftLifecycleMixin {
   @Inject(method = "runTick", at = @At("HEAD"))
   private void taczt$frameBoundary(boolean renderLevel, CallbackInfo ci) {
      GpuGunRenderer.frameBoundary();
      ShaderRenderSmoke.frame();
      MeshLoaderSmokeProbe.check();
      RenderPassProfiler.poll();
      WholeFrameMetrics.boundary();
   }

   @Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;render(FJZ)V"))
   private void taczt$gpuFrameBegin(boolean renderLevel, CallbackInfo ci) {
      WholeFrameGpuTimers.begin();
   }

   @Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Window;updateDisplay()V"))
   private void taczt$gpuFrameEnd(boolean renderLevel, CallbackInfo ci) {
      WholeFrameGpuTimers.end();
   }

   @Inject(method = "close", at = @At("HEAD"))
   private void taczt$close(CallbackInfo ci) {
      GpuGunRenderer.close();
      WholeFrameGpuTimers.close();
      RenderPassProfiler.close();
   }
}
