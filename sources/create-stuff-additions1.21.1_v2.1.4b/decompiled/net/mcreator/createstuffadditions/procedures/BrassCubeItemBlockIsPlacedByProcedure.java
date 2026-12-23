package net.mcreator.createstuffadditions.procedures;

import net.mcreator.createstuffadditions.init.CreateSaModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;

public class BrassCubeItemBlockIsPlacedByProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      world.setBlock(BlockPos.containing(x, y, z), Blocks.AIR.defaultBlockState(), 3);
      if (world instanceof ServerLevel _level) {
         Entity entityToSpawn = ((EntityType)CreateSaModEntities.BRASS_CUBE_R.get())
            .spawn(_level, BlockPos.containing(x + 0.5, y, z + 0.5), MobSpawnType.MOB_SUMMONED);
         if (entityToSpawn != null) {
         }
      }
   }
}
