package com.railwayteam.railways.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.content.shadow_realm.ShadowRealm;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TrainRelocator;
import java.util.UUID;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Position;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TrainRelocator.class)
public class MixinTrainRelocator {
   @Shadow
   static UUID relocatingTrain;

   @Inject(method = "getRelocating", at = @At("HEAD"), cancellable = true)
   private static void getShadowRelocating(LevelAccessor level, CallbackInfoReturnable<Train> cir) {
      if (ShadowRealm.clientShadowRestoringTrain != null && relocatingTrain != null && relocatingTrain.equals(ShadowRealm.clientShadowRestoringTrainId)) {
         cir.setReturnValue(ShadowRealm.clientShadowRestoringTrain);
      }
   }

   @Inject(method = "clientTick", at = @At("HEAD"), remap = false)
   private static void clearShadowRestoringTrain(CallbackInfo ci) {
      if (ShadowRealm.clientShadowRestoringTrainId != null && !ShadowRealm.clientShadowRestoringTrainId.equals(relocatingTrain)) {
         ShadowRealm.clientShadowRestoringTrain = null;
         ShadowRealm.clientShadowRestoringTrainId = null;
      }
   }

   @WrapOperation(
      method = {"clientTick", "onClicked"},
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;closerThan(Lnet/minecraft/core/Position;D)Z")
   )
   private static boolean unrestrictRange(Vec3 instance, Position pos, double distance, Operation<Boolean> original, @Local(name = "player") LocalPlayer player) {
      if (ShadowRealm.clientShadowRestoringTrainId != null && ShadowRealm.clientShadowRestoringTrainId.equals(relocatingTrain)) {
         return true;
      } else {
         return player.isCreative() && CRConfigs.server().unlimitedCreativeRelocation.get()
            ? true
            : (Boolean)original.call(new Object[]{instance, pos, distance});
      }
   }
}
