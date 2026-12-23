package com.sk89q.worldedit.function.mask;

import com.sk89q.worldedit.math.BlockVector3;
import javax.annotation.Nullable;

@FunctionalInterface
public interface Mask {
   boolean test(BlockVector3 vector);

   @Nullable
   default Mask2D toMask2D() {
      return null;
   }
}
