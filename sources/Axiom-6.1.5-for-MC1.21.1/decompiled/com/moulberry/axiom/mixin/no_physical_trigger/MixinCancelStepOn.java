package com.moulberry.axiom.mixin.no_physical_trigger;

import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.axiom.AxiomServer;
import com.moulberry.axiom.capabilities.Capability;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_2449;
import net.minecraft.class_2542;
import net.minecraft.class_3222;
import net.minecraft.class_5703;
import net.minecraft.class_7268;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_2449.class, class_5703.class, class_7268.class, class_2542.class})
public class MixinCancelStepOn {
   @Inject(method = "method_9591", at = @At("HEAD"), cancellable = true)
   public void stepOn(CallbackInfo ci, @Local(argsOnly = true) class_1937 level, @Local(argsOnly = true) class_1297 entity) {
      if (level.field_9236) {
         if (Capability.PHANTOM.isEnabled()) {
            ci.cancel();
         }
      } else if (entity instanceof class_3222 serverPlayer && AxiomServer.isNoPhysicalTrigger(serverPlayer)) {
         ci.cancel();
      }
   }
}
