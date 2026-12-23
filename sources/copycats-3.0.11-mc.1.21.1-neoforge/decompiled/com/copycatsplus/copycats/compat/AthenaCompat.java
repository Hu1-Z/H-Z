package com.copycatsplus.copycats.compat;

import com.copycatsplus.copycats.compat.neoforge.AthenaCompatImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import net.minecraft.world.level.BlockAndTintGetter;

public class AthenaCompat {
   @ExpectPlatform
   @Transformed
   public static BlockAndTintGetter unwrapAthenaGetter(BlockAndTintGetter getter) {
      return AthenaCompatImpl.unwrapAthenaGetter(getter);
   }
}
