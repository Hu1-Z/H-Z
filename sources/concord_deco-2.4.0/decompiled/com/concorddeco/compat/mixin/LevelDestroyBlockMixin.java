package com.concorddeco.compat.mixin;

import com.concorddeco.block.Blastproof;
import com.concorddeco.compat.SuperbWarfare;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelDestroyBlockMixin {
   @Inject(method = "destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z", at = @At("HEAD"), cancellable = true)
   private void concordDeco$keepConcrete(BlockPos pos, boolean drop, Entity entity, int recursionLeft, CallbackInfoReturnable<Boolean> callback) {
      if (SuperbWarfare.LOADED && Blastproof.is(((Level)this).getBlockState(pos)) && SuperbWarfare.isCalling()) {
         callback.setReturnValue(false);
      }
   }
}
