package org.admany.taczt.platform.fabric.v21.mixin.client;

import org.admany.taczt.platform.fabric.v21.client.RenderPassProfiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.pipeline.FinalPassRenderer", remap = false)
public abstract class IrisFinalProfileMixin {
   @Unique
   private int taczt$query = -1;

   @Inject(method = "renderFinalPass", at = @At("HEAD"))
   private void taczt$begin(CallbackInfo ci) {
      this.taczt$query = RenderPassProfiler.begin("iris/final");
   }

   @Inject(method = "renderFinalPass", at = @At("RETURN"))
   private void taczt$end(CallbackInfo ci) {
      RenderPassProfiler.end(this.taczt$query);
      this.taczt$query = -1;
   }
}
