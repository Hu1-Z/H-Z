package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.event.ClientEventHandler;
import frontline.combat.fcp.client.HimarsTvClient;
import frontline.combat.fcp.client.StugnaRemoteClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ClientEventHandler.class, remap = false)
public abstract class ThermalImagingRemoteMixin {
   @Inject(method = "hasThermalImagingGoggles", at = @At("HEAD"), cancellable = true)
   private static void fcp$stugnaThermalSight(CallbackInfoReturnable<Boolean> cir) {
      if (StugnaRemoteClient.grantsThermalSight() || HimarsTvClient.isActive()) {
         cir.setReturnValue(true);
      }
   }
}
