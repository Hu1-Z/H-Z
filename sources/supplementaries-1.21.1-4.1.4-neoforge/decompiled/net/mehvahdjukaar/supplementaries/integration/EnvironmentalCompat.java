package net.mehvahdjukaar.supplementaries.integration;

import net.mehvahdjukaar.supplementaries.integration.platform.EnvironmentalCompatImpl;
import net.minecraft.world.entity.animal.Pig;

public class EnvironmentalCompat {
   public static boolean maybeCleanMuddyPig(Pig var0) {
      return EnvironmentalCompatImpl.maybeCleanMuddyPig(var0);
   }

   public static boolean getsMuddyFromMudBall(Pig var0) {
      return EnvironmentalCompatImpl.getsMuddyFromMudBall(var0);
   }
}
