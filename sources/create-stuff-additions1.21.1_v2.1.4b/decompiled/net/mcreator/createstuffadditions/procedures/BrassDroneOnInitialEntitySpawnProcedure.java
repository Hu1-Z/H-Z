package net.mcreator.createstuffadditions.procedures;

import net.minecraft.world.entity.Entity;

public class BrassDroneOnInitialEntitySpawnProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         double slot = 0.0;
         entity.setShiftKeyDown(true);
         entity.getPersistentData().putDouble("tagRotate", 1.0);
      }
   }
}
