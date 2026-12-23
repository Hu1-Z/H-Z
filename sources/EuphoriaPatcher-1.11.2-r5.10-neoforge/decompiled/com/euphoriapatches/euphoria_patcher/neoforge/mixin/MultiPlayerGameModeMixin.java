package com.euphoriapatches.euphoria_patcher.neoforge.mixin;

import com.euphoriapatches.euphoria_patcher.integration.mace.MaceTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.minecraft.client.multiplayer.MultiPlayerGameMode")
public class MultiPlayerGameModeMixin {
   @Inject(method = "attack", at = @At("HEAD"), remap = false, require = 0)
   private void euphoriaPatcher$onAttack(@Coerce Object player, @Coerce Object target, CallbackInfo ci) {
      MaceTracker.onAttack(player);
   }
}
