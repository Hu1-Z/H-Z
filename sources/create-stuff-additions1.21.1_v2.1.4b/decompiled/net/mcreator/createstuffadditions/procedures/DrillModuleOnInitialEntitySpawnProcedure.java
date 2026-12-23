package net.mcreator.createstuffadditions.procedures;

import net.minecraft.world.entity.Entity;

public class DrillModuleOnInitialEntitySpawnProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         double slot = 0.0;
         entity.getPersistentData().putBoolean("tagActive", false);
      }
   }
}
