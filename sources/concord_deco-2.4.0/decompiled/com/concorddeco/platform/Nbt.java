package com.concorddeco.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;

public final class Nbt {
   private Nbt() {
   }

   public static BlockPos readPos(CompoundTag tag, String key) {
      if (tag.contains(key, 10)) {
         CompoundTag pos = tag.getCompound(key);
         return new BlockPos(pos.getInt("X"), pos.getInt("Y"), pos.getInt("Z"));
      } else {
         return NbtUtils.readBlockPos(tag, key).orElse(BlockPos.ZERO);
      }
   }
}
