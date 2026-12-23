package com.moulberry.axiom.mixin.no_physical_trigger;

import com.moulberry.axiom.AxiomServer;
import net.minecraft.class_1297;
import net.minecraft.class_2338;
import net.minecraft.class_3222;
import net.minecraft.class_5801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_5801.class)
public class MixinBigDripleafBlock {
   @Inject(method = "method_33606", at = @At("HEAD"), cancellable = true)
   private static void canEntityTilt(class_2338 blockPos, class_1297 entity, CallbackInfoReturnable<Boolean> cir) {
      if (entity instanceof class_3222 serverPlayer && AxiomServer.isNoPhysicalTrigger(serverPlayer)) {
         cir.setReturnValue(false);
      }
   }
}
