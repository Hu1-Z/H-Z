package net.geforcemods.securitycraft.mixin.camera;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.geforcemods.securitycraft.entity.camera.SecurityCamera;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ServerPlayer.class, priority = 1100)
public abstract class ServerPlayerMixin {
   @Shadow
   public abstract Entity getCamera();

   @WrapWithCondition(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;absMoveTo(DDDFF)V"))
   private boolean securitycraft$shouldMoveTo(ServerPlayer player, double x, double y, double z, float yaw, float pitch) {
      return !PlayerUtils.isPlayerMountedOnCamera(player);
   }

   @Inject(method = "broadcastToPlayer", at = @At("HEAD"), cancellable = true)
   private void securitycraft$broadcastPlayerViewingCamera(ServerPlayer player, CallbackInfoReturnable<Boolean> cir) {
      if (this.getCamera() instanceof SecurityCamera && player.isSpectator()) {
         cir.setReturnValue(true);
      }
   }
}
