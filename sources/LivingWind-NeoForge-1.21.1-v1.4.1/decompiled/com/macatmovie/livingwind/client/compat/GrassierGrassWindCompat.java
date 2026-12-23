package com.macatmovie.livingwind.client.compat;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.wind.WindMath;
import net.minecraft.util.Mth;

public final class GrassierGrassWindCompat {
   private GrassierGrassWindCompat() {
   }

   public static boolean active() {
      return (Boolean)ClientWindConfig.GRASSIER_GRASS_WIND_COMPAT.get() && ClientWindState.hasServerState();
   }

   public static float bladeWindStrength() {
      if (ClientWindState.dimensionWindDisabled()) {
         return 0.0F;
      }

      float strength = ClientWindState.altitudeStrength() * ((Double)ClientWindConfig.GRASSIER_GRASS_WIND_MULTIPLIER.get()).floatValue();
      return Float.isFinite(strength) ? Mth.clamp(strength, 0.0F, 5.0F) : 0.0F;
   }

   public static float directionX() {
      return WindMath.windX(1.0F, ClientWindState.directionDegrees());
   }

   public static float directionZ() {
      return WindMath.windZ(1.0F, ClientWindState.directionDegrees());
   }

   public static float noiseScrollCoefficient(float nativeCoefficient) {
      return !active() ? nativeCoefficient : nativeCoefficient * ((Double)ClientWindConfig.GRASSIER_GRASS_WAVE_SPEED_MULTIPLIER.get()).floatValue();
   }

   public static float detachedBladeWindSpeed(float nativeSpeed) {
      return !active() ? nativeSpeed : 100.0F * bladeWindStrength();
   }
}
