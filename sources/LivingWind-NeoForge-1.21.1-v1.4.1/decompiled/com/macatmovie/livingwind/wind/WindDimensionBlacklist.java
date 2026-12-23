package com.macatmovie.livingwind.wind;

import java.util.Locale;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

public final class WindDimensionBlacklist {
   private WindDimensionBlacklist() {
   }

   public static boolean contains(ServerLevel level) {
      return WindDimensionSettings.mode(level) == WindDimensionSettings.Mode.DISABLED;
   }

   public static WindSnapshot calm(long gameTime) {
      return new WindSnapshot(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, false, false, gameTime);
   }

   public static boolean validId(String id) {
      if (id != null && !id.isBlank()) {
         ResourceLocation parsed = ResourceLocation.tryParse(id.trim().toLowerCase(Locale.ROOT));
         return parsed != null && parsed.toString().equals(id.trim().toLowerCase(Locale.ROOT));
      } else {
         return false;
      }
   }
}
