package net.mcreator.createstuffadditions.procedures;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.LevelAccessor;

public class ExperiencePickaxeBlockDestroyedWithToolProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      if (Math.random() < 0.1 && world instanceof ServerLevel _level) {
         _level.addFreshEntity(new ExperienceOrb(_level, x + 0.5, y + 0.5, z + 0.5, 1));
      }
   }
}
