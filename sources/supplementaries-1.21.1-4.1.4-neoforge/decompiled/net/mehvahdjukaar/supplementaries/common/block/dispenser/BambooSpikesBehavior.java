package net.mehvahdjukaar.supplementaries.common.block.dispenser;

import net.mehvahdjukaar.moonlight.api.util.DispenserHelper.AdditionalDispenserBehavior;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BambooSpikesBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;

class BambooSpikesBehavior extends AdditionalDispenserBehavior {
   protected BambooSpikesBehavior(Item item) {
      super(item);
   }

   protected InteractionResultHolder<ItemStack> customBehavior(BlockSource source, ItemStack stack) {
      ServerLevel world = source.level();
      BlockPos blockpos = source.pos().relative((Direction)source.state().getValue(DispenserBlock.FACING));
      BlockState state = world.getBlockState(blockpos);
      if (state.getBlock() instanceof BambooSpikesBlock) {
         return BambooSpikesBlock.tryAddingPotion(
               state, world, blockpos, (PotionContents)stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY), null
            )
            ? InteractionResultHolder.success(new ItemStack(Items.GLASS_BOTTLE))
            : InteractionResultHolder.fail(stack);
      } else {
         return InteractionResultHolder.pass(stack);
      }
   }
}
