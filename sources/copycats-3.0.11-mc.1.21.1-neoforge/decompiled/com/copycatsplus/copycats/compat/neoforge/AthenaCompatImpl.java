package com.copycatsplus.copycats.compat.neoforge;

import earth.terrarium.athena.api.client.neoforge.WrappedGetter;
import net.minecraft.world.level.BlockAndTintGetter;

public class AthenaCompatImpl {
   public static BlockAndTintGetter unwrapAthenaGetter(BlockAndTintGetter getter) {
      return getter instanceof WrappedGetter wrapped ? wrapped.getter() : getter;
   }
}
