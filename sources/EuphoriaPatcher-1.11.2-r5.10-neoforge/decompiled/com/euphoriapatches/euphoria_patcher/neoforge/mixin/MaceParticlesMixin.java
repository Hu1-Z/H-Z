package com.euphoriapatches.euphoria_patcher.neoforge.mixin;

import com.euphoriapatches.euphoria_patcher.integration.mace.MaceTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.minecraft.util.ParticleUtils")
public class MaceParticlesMixin {
   @Inject(method = "spawnSmashAttackParticles", at = @At("HEAD"), remap = false, require = 0)
   private static void euphoriaPatcher$onSmash(@Coerce Object level, @Coerce Object pos, int data, CallbackInfo ci) {
      MaceTracker.onSmashEvent(pos);
   }
}
