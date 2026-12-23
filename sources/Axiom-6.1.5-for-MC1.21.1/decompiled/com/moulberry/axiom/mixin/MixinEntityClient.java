package com.moulberry.axiom.mixin;

import com.moulberry.axiom.capabilities.ArcballCamera;
import net.minecraft.class_1297;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1297.class)
public class MixinEntityClient {
   @Inject(method = "method_5872", at = @At("RETURN"))
   public void onTurn(double d, double e, CallbackInfo ci) {
      if (this instanceof class_746 localPlayer && !localPlayer.method_5765()) {
         ArcballCamera.handlePlayerTurn(localPlayer);
      }
   }
}
