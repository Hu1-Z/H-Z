package com.zigythebird.playeranim;

import com.zigythebird.playeranim.neoforge.PlayerAnimLibPlatformImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;

public final class PlayerAnimLibPlatform {
   @ExpectPlatform
   @Transformed
   public static boolean isModLoaded(String id) {
      return PlayerAnimLibPlatformImpl.isModLoaded(id);
   }
}
