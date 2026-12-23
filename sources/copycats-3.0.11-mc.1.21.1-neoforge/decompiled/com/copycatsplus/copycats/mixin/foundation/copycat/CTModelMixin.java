package com.copycatsplus.copycats.mixin.foundation.copycat;

import com.copycatsplus.copycats.CCBlocks;
import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.copycatsplus.copycats.foundation.copycat.WrappedCopycatBlock;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.decoration.copycat.CopycatBlock;
import com.simibubi.create.foundation.block.connected.CTModel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CTModel.class)
public class CTModelMixin {
   @WrapOperation(
      method = "createCTData(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lcom/simibubi/create/foundation/block/connected/CTModel$CTData;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getBlock()Lnet/minecraft/world/level/block/Block;")
   )
   private Block createCTData(BlockState instance, Operation<Block> original) {
      if (instance.getBlock() instanceof ICopycatBlock fcb && !(instance.getBlock() instanceof CopycatBlock)) {
         ((WrappedCopycatBlock)CCBlocks.WRAPPED_COPYCAT.get()).setWrapped(fcb);
         return (Block)CCBlocks.WRAPPED_COPYCAT.get();
      } else {
         return (Block)original.call(new Object[]{instance});
      }
   }
}
