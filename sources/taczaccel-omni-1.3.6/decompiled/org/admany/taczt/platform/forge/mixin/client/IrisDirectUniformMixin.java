package org.admany.taczt.platform.forge.mixin.client;

import net.minecraft.client.renderer.ShaderInstance;
import org.admany.taczt.platform.forge.client.gpu.IrisDirectSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.pipeline.programs.ExtendedShader", remap = false)
public abstract class IrisDirectUniformMixin {
   @Inject(method = "<init>", at = @At("RETURN"))
   private void taczt$initializeSamplers(CallbackInfo ci) {
      IrisDirectSource.initialize((ShaderInstance)this);
   }
}
