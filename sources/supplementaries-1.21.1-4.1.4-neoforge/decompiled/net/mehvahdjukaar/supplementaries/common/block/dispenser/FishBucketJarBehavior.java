package net.mehvahdjukaar.supplementaries.common.block.dispenser;

import net.mehvahdjukaar.moonlight.api.util.DispenserHelper.AdditionalDispenserBehavior;
import net.mehvahdjukaar.supplementaries.common.block.tiles.JarBlockTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;

class FishBucketJarBehavior extends AdditionalDispenserBehavior {
   protected FishBucketJarBehavior(Item item) {
      super(item);
   }

   protected InteractionResultHolder<ItemStack> customBehavior(BlockSource source, ItemStack stack) {
      ServerLevel world = source.level();
      BlockPos blockpos = source.pos().relative((Direction)source.state().getValue(DispenserBlock.FACING));
      if (world.getBlockEntity(blockpos) instanceof JarBlockTile tile) {
         if (tile.getSoftFluidTank().isEmpty() && tile.isEmpty() && tile.getMobContainer().interactWithBucket(stack, world, blockpos, null, null)) {
            tile.setChanged();
            return InteractionResultHolder.success(new ItemStack(Items.BUCKET));
         } else {
            return InteractionResultHolder.fail(stack);
         }
      } else {
         return InteractionResultHolder.pass(stack);
      }
   }
}
