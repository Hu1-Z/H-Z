package com.concorddeco.compat.mixin;

import com.concorddeco.client.binoculars.BinocularsClient;
import com.concorddeco.client.sight.SightView;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
   @Shadow
   private double accumulatedDX;
   @Shadow
   private double accumulatedDY;

   @Inject(method = "turnPlayer", at = @At("HEAD"))
   private void concordDeco$scaleTurnThroughBinoculars(CallbackInfo ci) {
      double factor = BinocularsClient.fovFactor(1.0F) * SightView.fovFactor(1.0F);
      if (factor != 1.0) {
         this.accumulatedDX *= factor;
         this.accumulatedDY *= factor;
      }
   }
}
