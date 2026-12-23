package net.mcreator.createstuffadditions.procedures;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;

public class FlamethrowerPr2ProjectileHitsBlockProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      if (world.getLevelData().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
         && world.isEmptyBlock(BlockPos.containing(x, y + 1.0, z))
         && !world.isClientSide()) {
         if (world.getBlockState(BlockPos.containing(x, y, z)).is(BlockTags.create(ResourceLocation.parse("minecraft:soul_fire_base_blocks")))) {
            world.setBlock(BlockPos.containing(x, y + 1.0, z), Blocks.SOUL_FIRE.defaultBlockState(), 3);
         } else {
            world.setBlock(BlockPos.containing(x, y + 1.0, z), Blocks.FIRE.defaultBlockState(), 3);
         }
      }
   }
}
