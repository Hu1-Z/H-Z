package com.raiiiden.packengine.mixin;

import com.raiiiden.packengine.client.ViewBob;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererViewBobMixin {
   @Unique
   private boolean packengine$drawingHands;

   @Inject(method = "renderItemInHand", at = @At("HEAD"))
   private void packengine$handsStart(CallbackInfo ci) {
      this.packengine$drawingHands = true;
   }

   @Inject(method = "renderItemInHand", at = @At("RETURN"))
   private void packengine$handsEnd(CallbackInfo ci) {
      this.packengine$drawingHands = false;
   }

   @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
   private void packengine$stillHands(CallbackInfo ci) {
      if (this.packengine$drawingHands && ViewBob.suppressed()) {
         ci.cancel();
      }
   }
}
