package com.moulberry.axiom.mixin.no_physical_trigger;

import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.axiom.AxiomServer;
import net.minecraft.class_3222;
import net.minecraft.class_7719;
import net.minecraft.class_5712.class_7397;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_7719.class)
public class MixinGameEventDispatcher {
   @Inject(method = "method_45490", at = @At("HEAD"), cancellable = true)
   public void post(CallbackInfo ci, @Local(argsOnly = true) class_7397 context) {
      if (context.comp_713() instanceof class_3222 serverPlayer && AxiomServer.isNoPhysicalTrigger(serverPlayer)) {
         ci.cancel();
      }
   }
}
