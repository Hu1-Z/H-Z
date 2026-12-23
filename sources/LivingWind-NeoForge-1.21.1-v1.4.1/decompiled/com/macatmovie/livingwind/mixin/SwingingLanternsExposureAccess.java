package com.macatmovie.livingwind.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "dev.rilith.swinginglanterns.client.render.SwingingLanternRenderer$ExposureState", remap = false)
public interface SwingingLanternsExposureAccess {
   @Accessor(value = "windExposure", remap = false)
   float livingwind$getWindExposure();

   @Accessor(value = "windExposure", remap = false)
   void livingwind$setWindExposure(float var1);

   @Accessor(value = "leanFactor", remap = false)
   float livingwind$getLeanFactor();

   @Accessor(value = "leanFactor", remap = false)
   void livingwind$setLeanFactor(float var1);

   @Accessor(value = "weatherBoost", remap = false)
   void livingwind$setWeatherBoost(float var1);

   @Accessor(value = "windDirX", remap = false)
   void livingwind$setWindDirX(float var1);

   @Accessor(value = "windDirZ", remap = false)
   void livingwind$setWindDirZ(float var1);
}
