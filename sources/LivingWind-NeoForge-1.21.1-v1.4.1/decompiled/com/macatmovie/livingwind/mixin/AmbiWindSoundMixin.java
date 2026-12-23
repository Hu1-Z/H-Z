package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.config.ClientWindConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "com.ambimod.AmbiCoreIntegration", remap = false)
public abstract class AmbiWindSoundMixin {
   @ModifyVariable(method = "publish(Ljava/lang/String;F)V", at = @At("HEAD"), argsOnly = true, index = 1, require = 0, remap = false)
   private static float livingwind$selectAmbiWindSource(float original, String path, float volume) {
      if (!"wind".equals(path)) {
         return original;
      }

      ClientWindConfig.AmbiWindMode mode;
      try {
         mode = (ClientWindConfig.AmbiWindMode)ClientWindConfig.AMBI_WIND_MODE.get();
      } catch (IllegalStateException configNotLoadedYet) {
         mode = ClientWindConfig.AmbiWindMode.LIVING_WIND;
      }

      return mode == ClientWindConfig.AmbiWindMode.LIVING_WIND ? 0.0F : original;
   }
}
