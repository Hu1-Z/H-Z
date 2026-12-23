package com.macatmovie.livingwind.client.compat;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.client.WindShelter;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.mixin.SwingingLanternsExposureAccess;
import com.macatmovie.livingwind.wind.WindMath;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class SwingingLanternsWindCompat {
   private SwingingLanternsWindCompat() {
   }

   public static void apply(Level level, BlockPos pos, Object exposureState) {
      if ((Boolean)ClientWindConfig.SWINGING_LANTERNS_COMPAT.get() && ClientWindState.hasServerState() && exposureState != null) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.level != null && level == minecraft.level) {
            SwingingLanternsExposureAccess state = (SwingingLanternsExposureAccess)exposureState;
            float strength = Math.max(0.0F, ClientWindState.altitudeStrength());
            float multiplier = ((Double)ClientWindConfig.SWINGING_LANTERNS_WIND_MULTIPLIER.get()).floatValue();
            float ownExposure = clamp(state.livingwind$getWindExposure(), 0.0F, 1.0F);
            float livingWindExposure = WindShelter.exposureForStaticAnimation(pos);
            float exposure = livingWindExposure * (0.88F + 0.12F * ownExposure);
            float gain = 0.72F + 0.4F * Math.min(strength, 2.0F);
            float windFactor = clamp(strength / 1.25F * gain * multiplier * exposure, 0.0F, 3.0F);
            state.livingwind$setWindExposure(windFactor);
            float leanProgress = clamp((windFactor - 0.12F) / 1.5F, 0.0F, 1.0F);
            float directionalLean = 9.0F * leanProgress;
            state.livingwind$setLeanFactor(directionalLean);
            state.livingwind$setWeatherBoost(1.0F);
            float degrees = ClientWindState.directionDegrees();
            state.livingwind$setWindDirX(-WindMath.windX(1.0F, degrees));
            state.livingwind$setWindDirZ(-WindMath.windZ(1.0F, degrees));
         }
      }
   }

   public static boolean extendsPhysicsWindRange() {
      return (Boolean)ClientWindConfig.SWINGING_LANTERNS_COMPAT.get() && ClientWindState.hasServerState();
   }

   private static float clamp(float value, float min, float max) {
      return Math.max(min, Math.min(max, value));
   }
}
