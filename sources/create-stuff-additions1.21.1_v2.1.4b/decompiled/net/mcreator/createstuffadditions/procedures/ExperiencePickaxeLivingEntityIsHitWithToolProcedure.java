package net.mcreator.createstuffadditions.procedures;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.LevelAccessor;

public class ExperiencePickaxeLivingEntityIsHitWithToolProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         if (Math.random() < 0.1 && world instanceof ServerLevel _level) {
            _level.addFreshEntity(new ExperienceOrb(_level, entity.getX(), entity.getY(), entity.getZ(), 1));
         }
      }
   }
}
