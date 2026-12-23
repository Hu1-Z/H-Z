package net.mehvahdjukaar.supplementaries.integration;

import net.mehvahdjukaar.supplementaries.integration.platform.DecoBlocksCompatImpl;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class DecoBlocksCompat {
   public static boolean isPalisade(BlockState var0) {
      return DecoBlocksCompatImpl.isPalisade(var0);
   }

   public static void tryConvertingRopeChandelier(BlockState var0, LevelAccessor var1, BlockPos var2) {
      DecoBlocksCompatImpl.tryConvertingRopeChandelier(var0, var1, var2);
   }

   public static void init() {
      DecoBlocksCompatImpl.init();
   }

   public static void setupClient() {
      DecoBlocksCompatImpl.setupClient();
   }
}
