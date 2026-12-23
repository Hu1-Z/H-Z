package com.moulberry.axiom.mixin;

import com.moulberry.axiom.AxiomServer;
import net.minecraft.class_1297;
import net.minecraft.class_3222;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1297.class)
public class MixinEntityServer {
   @Inject(method = "method_5696", at = @At("HEAD"), cancellable = true)
   public void isIgnoringBlockTriggers(CallbackInfoReturnable<Boolean> cir) {
      if (this instanceof class_3222 serverPlayer && AxiomServer.isNoPhysicalTrigger(serverPlayer)) {
         cir.setReturnValue(true);
      }
   }
}
