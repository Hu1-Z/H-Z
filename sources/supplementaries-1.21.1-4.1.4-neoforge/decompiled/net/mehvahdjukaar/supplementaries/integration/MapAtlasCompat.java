package net.mehvahdjukaar.supplementaries.integration;

import net.mehvahdjukaar.supplementaries.integration.platform.MapAtlasCompatImpl;
import net.minecraft.world.entity.player.Player;

public class MapAtlasCompat {
   public static boolean canPlayerSeeDeathMarker(Player var0) {
      return MapAtlasCompatImpl.canPlayerSeeDeathMarker(var0);
   }
}
