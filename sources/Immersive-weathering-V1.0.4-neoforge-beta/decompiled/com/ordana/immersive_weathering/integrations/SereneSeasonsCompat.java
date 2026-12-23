package com.ordana.immersive_weathering.integrations;

import com.ordana.immersive_weathering.integrations.neoforge.SereneSeasonsCompatImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import net.minecraft.world.level.Level;

public class SereneSeasonsCompat {
   @ExpectPlatform
   @Transformed
   public static float getNewTemp(float old, Level level) {
      return SereneSeasonsCompatImpl.getNewTemp(old, level);
   }
}
