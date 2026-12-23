package net.mehvahdjukaar.supplementaries.integration;

import net.mehvahdjukaar.supplementaries.integration.platform.TFCompatImpl;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class TFCompat {
   public static BlockState tryRotateHollowLog(BlockState var0, Direction var1) {
      return TFCompatImpl.tryRotateHollowLog(var0, var1);
   }
}
