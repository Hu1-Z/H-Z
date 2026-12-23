package com.railwayteam.railways.mixin.conductor_possession;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.content.conductor.ConductorPossessionController;
import com.railwayteam.railways.content.conductor.ServerPlayerPossessionAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerPlayer.class, priority = 1200)
public abstract class ServerPlayerMixin implements ServerPlayerPossessionAccess {
   @Unique
   private ConductorEntity railways$possessedConductor = null;

   @Shadow
   public abstract Entity getCamera();

   @Unique
   @Override
   public ConductorEntity railways$getPossessedConductor() {
      return this.railways$possessedConductor;
   }

   @Unique
   @Override
   public void railways$setPossessedConductor(ConductorEntity conductor) {
      this.railways$possessedConductor = conductor;
   }

   @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isAlive()Z"), require = 0)
   private boolean railways$nullGuardIsAlive(Entity entity) {
      return entity == null ? false : entity.isAlive();
   }

   @WrapWithCondition(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;absMoveTo(DDDFF)V"), require = 0)
   private boolean railways$shouldAbsMoveTo(ServerPlayer player, double x, double y, double z, float yaw, float pitch) {
      return !ConductorPossessionController.isPossessingConductor(player);
   }

   @Inject(method = "setCamera", at = @At("HEAD"), cancellable = true)
   private void railways$railways$setCamera(Entity entityToSpectate, CallbackInfo ci) {
      ServerPlayer self = (ServerPlayer)this;
      Entity currentCamera = this.getCamera();
      if (entityToSpectate instanceof ConductorEntity) {
         ci.cancel();
      } else {
         if (currentCamera instanceof ConductorEntity conductor) {
            if (entityToSpectate == self) {
               ci.cancel();
            } else {
               conductor.stopViewing(self);
            }
         }
      }
   }
}
