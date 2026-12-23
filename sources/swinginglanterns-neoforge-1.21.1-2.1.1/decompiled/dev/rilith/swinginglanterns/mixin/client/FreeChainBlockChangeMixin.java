package dev.rilith.swinginglanterns.mixin.client;

import dev.rilith.swinginglanterns.client.util.ClientFreeChains;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class FreeChainBlockChangeMixin {
   @Inject(
      method = "scheduleBlockRerenderIfNeeded(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Lnet/minecraft/block/BlockState;)V",
      at = @At("TAIL")
   )
   private void swinginglanterns$followFreeChains(BlockPos pos, BlockState oldState, BlockState newState, CallbackInfo ci) {
      ClientFreeChains.onBlockChanged((ClientLevel)this, pos, oldState, newState);
   }
}
