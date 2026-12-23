package pigcart.particlerain.mixin;

import net.minecraft.client.multiplayer.ClientLevel.ClientLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pigcart.particlerain.ParticleSpawner;

@Mixin(ClientLevelData.class)
public abstract class WeatherDataMixin {
   @Shadow
   public abstract boolean isRaining();

   @Inject(method = "setRaining", at = @At("HEAD"))
   public void hookSetRaining(boolean raining, CallbackInfo ci) {
      if (this.isRaining() != raining) {
         ParticleSpawner.onWeatherChange(raining);
      }
   }
}
