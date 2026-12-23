package org.admany.taczt.platform.fabric.v21.mixin.client;

import org.admany.taczt.platform.fabric.v21.client.RenderPassProfiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.pipeline.IrisRenderingPipeline", remap = false)
public abstract class IrisShadowProfileMixin {
   @Unique
   private int taczt$query = -1;

   @Inject(method = "renderShadows", at = @At("HEAD"))
   private void taczt$begin(CallbackInfo ci) {
      this.taczt$query = RenderPassProfiler.begin("iris/shadows");
   }

   @Inject(method = "renderShadows", at = @At("RETURN"))
   private void taczt$end(CallbackInfo ci) {
      RenderPassProfiler.end(this.taczt$query);
      this.taczt$query = -1;
   }
}
