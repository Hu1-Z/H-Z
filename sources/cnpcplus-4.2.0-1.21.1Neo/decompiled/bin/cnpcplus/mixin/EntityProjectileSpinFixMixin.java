package bin.cnpcplus.mixin;

import noppes.npcs.entity.EntityProjectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.cnpcplus.ranged.ProjectileSpinAccess;

@Mixin(value = EntityProjectile.class, remap = false)
public class EntityProjectileSpinFixMixin {
   @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnoppes/npcs/entity/EntityProjectile;setXRot(F)V", ordinal = 1), require = 1)
   private void cnpcplus$skipLerpWhileRotating(EntityProjectile self, float value) {
      if (!self.isRotating() || ((ProjectileSpinAccess)self).cnpcplus$hasCustomSpin()) {
         self.setXRot(value);
      }
   }
}
