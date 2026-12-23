package org.admany.taczt.platform.v21.mixin.client;

import net.minecraft.client.Minecraft;
import org.admany.taczt.platform.v21.client.gpu.IrisDepthSync;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.targets.RenderTargets", remap = false)
public abstract class IrisDepthTargetsMixin {
   @Inject(method = {"copyPreHandDepth", "copyPreTranslucentDepth"}, at = @At("HEAD"))
   private void taczt$syncDepth(CallbackInfo ci) {
      IrisDepthSync.beforeCopy(this, Minecraft.getInstance().getMainRenderTarget());
   }
}
