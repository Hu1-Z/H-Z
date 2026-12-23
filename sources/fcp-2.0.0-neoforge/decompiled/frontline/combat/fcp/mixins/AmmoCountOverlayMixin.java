package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.client.overlay.AmmoCountOverlay;
import com.atsuishio.superbwarfare.client.overlay.CommonOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CommonOverlay.class, remap = false)
public abstract class AmmoCountOverlayMixin {
   @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
   private void fcp$hideAmmoPoolOverlay(CallbackInfoReturnable<Boolean> cir) {
      if (this instanceof AmmoCountOverlay) {
         cir.setReturnValue(false);
      }
   }
}
