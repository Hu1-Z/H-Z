package bincnpc.gun.mixin.compat;

import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile", "com.atsuishio.superbwarfare.entity.projectile.M18SmokeGrenadeEntity"},
   remap = false
)
public abstract class SuperbThrowGravityMixin {
   @Inject(method = "getCustomGravity", at = @At("HEAD"), cancellable = true)
   private void cnpcgun$guidedGravity(CallbackInfoReturnable<Float> cir) {
      if (((Projectile)this).isNoGravity()) {
         cir.setReturnValue(0.0F);
      }
   }
}
