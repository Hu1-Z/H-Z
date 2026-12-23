package net.mehvahdjukaar.supplementaries.common.block.dispenser;

import com.mojang.datafixers.util.Pair;
import net.mehvahdjukaar.moonlight.api.util.DispenserHelper.AdditionalDispenserBehavior;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.blocks.PancakeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;

class PancakeBehavior extends AdditionalDispenserBehavior {
   protected PancakeBehavior(Item item) {
      super(item);
   }

   protected InteractionResultHolder<ItemStack> customBehavior(BlockSource source, ItemStack stack) {
      ServerLevel level = source.level();
      BlockPos blockpos = source.pos().relative((Direction)source.state().getValue(DispenserBlock.FACING));
      BlockState state = level.getBlockState(blockpos);
      if (state.getBlock() instanceof PancakeBlock) {
         Pair<ModBlockProperties.Topping, Item> t = ModBlockProperties.Topping.fromItem(stack, level.registryAccess());
         ModBlockProperties.Topping topping = (ModBlockProperties.Topping)t.getFirst();
         return topping != ModBlockProperties.Topping.NONE && PancakeBlock.setTopping(state, level, blockpos, topping)
            ? InteractionResultHolder.consume(((Item)t.getSecond()).getDefaultInstance())
            : InteractionResultHolder.fail(stack);
      } else {
         return InteractionResultHolder.pass(stack);
      }
   }
}
