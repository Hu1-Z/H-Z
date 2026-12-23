package org.admany.taczt.platform.fabric.v21.mixin.client;

import net.minecraft.class_310;
import org.admany.taczt.platform.fabric.v21.client.FixedModelCulling;
import org.admany.taczt.platform.fabric.v21.client.PortSmokeProbe;
import org.admany.taczt.platform.fabric.v21.client.RenderPassProfiler;
import org.admany.taczt.platform.fabric.v21.client.ShaderRenderSmoke;
import org.admany.taczt.platform.fabric.v21.client.TacztClientBenchmark;
import org.admany.taczt.platform.fabric.v21.client.WholeFrameGpuTimers;
import org.admany.taczt.platform.fabric.v21.client.WholeFrameMetrics;
import org.admany.taczt.platform.fabric.v21.client.gpu.GpuGunRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_310.class)
public abstract class GpuMinecraftLifecycleMixin {
   private static final boolean TACZT$PERF_SMOKE = Boolean.getBoolean("taczt.smoke.perf");

   @Inject(method = "runTick", at = @At("HEAD"))
   private void taczt$start(boolean renderLevel, CallbackInfo ci) {
      GpuGunRenderer.frameBoundary();
      ShaderRenderSmoke.frame();
      RenderPassProfiler.poll();
      WholeFrameMetrics.boundary();
      GpuGunRenderer.beginFrame();
      WholeFrameGpuTimers.begin();
      PortSmokeProbe.frame();
      if (TACZT$PERF_SMOKE) {
         TacztClientBenchmark.beginFrame();
      }
   }

   @Inject(method = "runTick", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Window;updateDisplay()V"))
   private void taczt$finish(boolean renderLevel, CallbackInfo ci) {
      GpuGunRenderer.endFrame();
      FixedModelCulling.reset();
      WholeFrameGpuTimers.end();
      if (TACZT$PERF_SMOKE) {
         TacztClientBenchmark.endFrame();
      }
   }

   @Inject(method = "close", at = @At("HEAD"))
   private void taczt$close(CallbackInfo ci) {
      GpuGunRenderer.close();
      WholeFrameGpuTimers.close();
      RenderPassProfiler.close();
   }
}
