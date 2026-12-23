package com.moulberry.axiom.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.axiom.ClientEvents;
import net.minecraft.class_412;
import net.minecraft.class_639;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_412.class)
public class MixinConnectScreen {
   @Inject(method = "method_36877", at = @At("HEAD"))
   private static void startConnecting(CallbackInfo ci, @Local(argsOnly = true) class_639 serverAddress) {
      ClientEvents.lastServerAddress = serverAddress;
   }
}
