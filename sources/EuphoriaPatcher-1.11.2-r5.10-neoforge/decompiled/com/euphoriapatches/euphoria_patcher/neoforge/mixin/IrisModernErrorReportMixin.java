package com.euphoriapatches.euphoria_patcher.neoforge.mixin;

import com.euphoriapatches.euphoria_patcher.integration.iris.ShaderErrorReporter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.Iris", remap = false)
public class IrisModernErrorReportMixin {
   @Inject(method = "handleException", at = @At("TAIL"), remap = false, require = 0)
   private static void euphoriaPatcher$reportShaderError(Exception e, CallbackInfo ci) {
      ShaderErrorReporter.onShaderError("net.irisshaders.iris.Iris");
   }

   @Inject(method = "createPipeline", at = @At("RETURN"), remap = false, require = 0)
   private static void euphoriaPatcher$reportFallbackPipeline(@Coerce Object dimension, CallbackInfoReturnable<Object> cir) {
      ShaderErrorReporter.onPipelineCreated("net.irisshaders.iris.Iris", cir.getReturnValue());
   }
}
