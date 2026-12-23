package net.mehvahdjukaar.supplementaries.integration;

import net.mehvahdjukaar.supplementaries.integration.platform.BreezyCompatImpl;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class BreezyCompat {
   public static float getWindAngle(BlockPos var0, Level var1) {
      return BreezyCompatImpl.getWindAngle(var0, var1);
   }
}
