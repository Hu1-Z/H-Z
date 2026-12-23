package bin.cnpcplus.mixin.puppet;

import noppes.npcs.ModelPartConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ModelPartConfig.class, remap = false)
public class MixinModelPartConfigCheckValue {
   @Inject(method = "checkValue", at = @At("HEAD"), cancellable = true)
   private void cnpcplus$extendScaleRange(float given, float min, float max, CallbackInfoReturnable<Float> cir) {
      if (min == 0.0F && max == 2.0F) {
         if (given < 0.0F) {
            cir.setReturnValue(0.0F);
            return;
         }

         if (given > 10.0F) {
            cir.setReturnValue(10.0F);
            return;
         }

         cir.setReturnValue(given);
      }
   }
}
