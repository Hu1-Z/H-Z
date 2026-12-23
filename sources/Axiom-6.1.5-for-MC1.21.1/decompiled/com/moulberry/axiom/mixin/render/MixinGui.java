package com.moulberry.axiom.mixin.render;

import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.hooks.ScreenRenderHook;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_329.class)
public class MixinGui {
   @Inject(method = "method_1753", at = @At("RETURN"))
   public void render(CallbackInfo ci, @Local(argsOnly = true) class_9779 deltaTracker, @Local class_332 guiGraphics) {
      float tickDelta = deltaTracker.method_60637(false);
      if (AxiomClient.isAxiomActive()) {
         int screenWidth = guiGraphics.method_51421();
         int screenHeight = guiGraphics.method_51443();
         ScreenRenderHook.render(guiGraphics, screenWidth, screenHeight, tickDelta);
      }
   }
}
