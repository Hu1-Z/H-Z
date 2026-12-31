package dev.fieldmed.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.fieldmed.Hunger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({ServerPlayer.class})
abstract class SprintExhaustionMixin {
   @WrapOperation(
      method = {"checkMovementStatistics"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/level/ServerPlayer;causeFoodExhaustion(F)V"
      )}
   )
   private void fieldmed$movement(ServerPlayer var1, float var2, Operation<Void> var3, @Local(ordinal = 0) int var4) {
      boolean var5 = var1.isSwimming() || var1.isEyeInFluid(FluidTags.WATER) || var1.isInWater();
      if (!var5 && !var1.isSprinting()) {
         var3.call(new Object[]{var1, var2});
      } else {
         Hunger.move(var1, var4, var5);
      }
   }
}
