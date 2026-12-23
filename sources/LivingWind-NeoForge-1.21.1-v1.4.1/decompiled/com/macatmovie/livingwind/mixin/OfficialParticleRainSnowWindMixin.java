package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.client.ParticleWindFilter;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "pigcart.particlerain.WindManager", remap = false)
public abstract class OfficialParticleRainSnowWindMixin {
   @Inject(method = "windMultiplier", at = @At("RETURN"), cancellable = true, require = 0, remap = false)
   private static void livingwind$boostSnowWind(ClientLevel level, @Coerce Object settings, CallbackInfoReturnable<Float> cir) {
      if (ParticleWindFilter.drivesOfficialParticleRain()
         && settings instanceof OfficialParticleRainDataAccess data
         && "snow".equals(data.livingwind$getWeatherParticleId())) {
         float original = (Float)cir.getReturnValue();
         if (!(original <= 0.0F)) {
            float minimum = level != null && level.isThundering() ? 0.45F : 0.25F;
            cir.setReturnValue(Math.max(original, minimum));
         }
      }
   }
}
