package net.mehvahdjukaar.supplementaries.common.block.dispenser;

import net.mehvahdjukaar.moonlight.api.block.ILightable;
import net.mehvahdjukaar.moonlight.api.block.ILightable.FireSoundType;
import net.mehvahdjukaar.moonlight.api.util.DispenserHelper.AdditionalDispenserBehavior;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;

class FlintAndSteelBehavior extends AdditionalDispenserBehavior {
   protected FlintAndSteelBehavior(Item item) {
      super(item);
   }

   protected InteractionResultHolder<ItemStack> customBehavior(BlockSource source, ItemStack stack) {
      ServerLevel world = source.level();
      BlockPos blockpos = source.pos().relative((Direction)source.state().getValue(DispenserBlock.FACING));
      BlockState state = world.getBlockState(blockpos);
      if (state.getBlock() instanceof ILightable block) {
         if (block.tryLightUp(null, state, blockpos, world, FireSoundType.FLINT_AND_STEEL)) {
            stack.hurtAndBreak(1, source.level(), null, itemx -> {});
            return InteractionResultHolder.success(stack);
         } else {
            return InteractionResultHolder.fail(stack);
         }
      } else {
         return InteractionResultHolder.pass(stack);
      }
   }
}
