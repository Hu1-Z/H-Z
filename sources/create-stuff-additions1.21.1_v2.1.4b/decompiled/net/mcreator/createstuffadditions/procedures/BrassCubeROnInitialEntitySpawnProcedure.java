package net.mcreator.createstuffadditions.procedures;

import net.minecraft.world.entity.Entity;

public class BrassCubeROnInitialEntitySpawnProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         entity.getPersistentData().putDouble("tagHealth", 3.0);
      }
   }
}
