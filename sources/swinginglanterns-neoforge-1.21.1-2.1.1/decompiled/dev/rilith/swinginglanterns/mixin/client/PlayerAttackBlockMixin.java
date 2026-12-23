package dev.rilith.swinginglanterns.mixin.client;

import dev.rilith.swinginglanterns.client.render.LanternAttackHooks;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class PlayerAttackBlockMixin {
   @Inject(method = "attackBlock(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z", at = @At("RETURN"))
   private void swinginglanterns$recordHandHit(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
      if (cir.getReturnValueZ()) {
         LanternAttackHooks.onLocalAttack(pos);
      }
   }
}
