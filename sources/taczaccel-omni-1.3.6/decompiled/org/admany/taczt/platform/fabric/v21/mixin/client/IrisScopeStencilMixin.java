package org.admany.taczt.platform.fabric.v21.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.Iris", remap = false)
public abstract class IrisScopeStencilMixin {
   @Inject(method = "createPipeline", at = @At("HEAD"), require = 0)
   private static void taczt$prepareScopeStencil(CallbackInfoReturnable<Object> ci) {
      if (RenderSystem.isOnRenderThread()) {
         class_310.method_1551().method_1522().tacz$enableStencil();
      }
   }
}
