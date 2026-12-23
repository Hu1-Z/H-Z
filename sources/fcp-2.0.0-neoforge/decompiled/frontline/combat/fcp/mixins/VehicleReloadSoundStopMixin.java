package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import frontline.combat.fcp.entity.vehicle.ReloadSoundStopper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VehicleEntity.class)
public abstract class VehicleReloadSoundStopMixin {
   @Inject(method = "baseTick", at = @At("TAIL"))
   private void fcp$stopReloadSoundOnAmmoSwitch(CallbackInfo ci) {
      ReloadSoundStopper.tick((VehicleEntity)this);
   }
}
