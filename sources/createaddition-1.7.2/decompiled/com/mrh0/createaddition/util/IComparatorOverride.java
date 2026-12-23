package com.mrh0.createaddition.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface IComparatorOverride {
   int getComparetorOverride();

   static int getComparetorOverride(Level worldIn, BlockPos pos) {
      BlockEntity te = worldIn.getBlockEntity(pos);
      return te != null && te instanceof IComparatorOverride ? ((IComparatorOverride)te).getComparetorOverride() : 5;
   }
}
