package bincnpc.gun.mixin.compat;

import bincnpc.gun.compat.superb.SuperbFireRate;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = GunData.class, remap = false)
public abstract class SuperbFireRateMixin {
   @Inject(method = "get(Lcom/atsuishio/superbwarfare/data/gun/GunProp;)Ljava/lang/Object;", at = @At("RETURN"), cancellable = true)
   private void cnpcgun$effectiveRpm(GunProp<?, ?> property, CallbackInfoReturnable<Object> cir) {
      if (property == GunProp.RPM) {
         Integer rpm = SuperbFireRate.configuredRpm(((GunData)this).stack);
         if (rpm != null) {
            cir.setReturnValue(rpm);
         }
      }
   }
}
