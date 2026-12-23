package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.compat.SuperbWarfareAircraftWindBridge;
import com.macatmovie.livingwind.config.WindConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity", remap = false)
public abstract class SuperbWarfareAircraftWindMixin {
   @Unique
   private boolean livingwind$checkedAirplane;
   @Unique
   private boolean livingwind$isAirplane;

   @Inject(method = "travel", at = @At("TAIL"), remap = false, require = 0)
   private void livingwind$applyAircraftWind(CallbackInfo ci) {
      Entity self = (Entity)this;
      if (self.level() instanceof ServerLevel) {
         if (!this.livingwind$checkedAirplane) {
            this.livingwind$checkedAirplane = true;
            this.livingwind$isAirplane = SuperbWarfareAircraftWindBridge.isAirplane(self);
         }

         if (this.livingwind$isAirplane) {
            SuperbWarfareAircraftWindBridge.afterTravel(
               self, (Boolean)WindConfig.SUPERB_WARFARE_AIRCRAFT_WIND_ENABLED.get(), (Double)WindConfig.SUPERB_WARFARE_AIRCRAFT_WIND_MULTIPLIER.get()
            );
         }
      }
   }
}
