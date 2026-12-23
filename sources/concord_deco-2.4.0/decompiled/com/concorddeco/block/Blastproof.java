package com.concorddeco.block;

import com.concorddeco.init.DecoBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class Blastproof {
   private Blastproof() {
   }

   public static boolean is(BlockState state) {
      DecoBlock block = DecoBlock.of(state.getBlock());
      return block != null && block.isBlastproof();
   }

   public static boolean isConcrete(BlockState state) {
      DecoBlock block = DecoBlock.of(state.getBlock());
      return block != null && block.isBlastproof() && block.buildingTextures() != null;
   }
}
