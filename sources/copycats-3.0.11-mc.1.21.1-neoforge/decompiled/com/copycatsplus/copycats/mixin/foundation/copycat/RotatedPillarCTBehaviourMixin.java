package com.copycatsplus.copycats.mixin.foundation.copycat;

import com.copycatsplus.copycats.CCBlocks;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.WrappedCopycatBlock;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.foundation.block.connected.RotatedPillarCTBehaviour;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RotatedPillarCTBehaviour.class)
public class RotatedPillarCTBehaviourMixin {
   @WrapOperation(
      method = "connectsTo(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/core/Direction;Lnet/minecraft/core/Direction;)Z",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getBlock()Lnet/minecraft/world/level/block/Block;")
   )
   private Block getCopycat(BlockState instance, Operation<Block> original) {
      if (instance.getBlock() instanceof ICopycatBlock copycatBlock) {
         ((WrappedCopycatBlock)CCBlocks.WRAPPED_COPYCAT.get()).setWrapped(copycatBlock);
         return (Block)CCBlocks.WRAPPED_COPYCAT.get();
      } else {
         return (Block)original.call(new Object[]{instance});
      }
   }
}
