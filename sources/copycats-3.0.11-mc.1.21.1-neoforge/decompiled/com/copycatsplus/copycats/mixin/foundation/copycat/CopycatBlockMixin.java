package com.copycatsplus.copycats.mixin.foundation.copycat;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.simibubi.create.content.decoration.copycat.CopycatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CopycatBlock.class, remap = false)
public class CopycatBlockMixin implements ICopycatBlock {
   @Inject(
      method = "getAcceptedBlockState(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/Direction;)Lnet/minecraft/world/level/block/state/BlockState;",
      at = @At("HEAD"),
      cancellable = true
   )
   private void getAcceptedBlockState(Level pLevel, BlockPos pPos, ItemStack item, Direction face, CallbackInfoReturnable<BlockState> cir) {
      if (item.getItem() instanceof BlockItem bi) {
         Block block = bi.getBlock();
         if (block instanceof ICopycatBlock) {
            cir.setReturnValue(null);
         }
      }
   }

   @Inject(
      method = "getMaterial(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;",
      at = @At("HEAD"),
      cancellable = true
   )
   private static void getMaterial(BlockGetter reader, BlockPos targetPos, CallbackInfoReturnable<BlockState> cir) {
      cir.setReturnValue(ICopycatBlock.getMaterial(reader, targetPos));
   }
}
