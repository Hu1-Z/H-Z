package net.mcreator.createstuffadditions.procedures;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;

public class FlamethrowerPrProjectileHitsBlockProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      ItemStack smelt = ItemStack.EMPTY;
      if (world.isEmptyBlock(BlockPos.containing(x, y + 1.0, z)) && world.getBlockState(BlockPos.containing(x, y, z)).getBlock() == Blocks.NETHERRACK) {
         world.setBlock(BlockPos.containing(x, y + 1.0, z), Blocks.FIRE.defaultBlockState(), 3);
      }
   }
}
