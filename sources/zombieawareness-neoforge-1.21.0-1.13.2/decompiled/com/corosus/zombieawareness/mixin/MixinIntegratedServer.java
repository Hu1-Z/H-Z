package com.corosus.zombieawareness.mixin;

import com.corosus.zombieawareness.ZombieAwareness;
import net.minecraft.client.server.IntegratedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IntegratedServer.class)
public abstract class MixinIntegratedServer {
   @Inject(method = "initServer", at = @At("HEAD"), cancellable = true)
   public void hook(CallbackInfoReturnable<Boolean> cir) {
      ZombieAwareness.unitTest("5");
      ZombieAwareness.serverStarting();
   }
}
