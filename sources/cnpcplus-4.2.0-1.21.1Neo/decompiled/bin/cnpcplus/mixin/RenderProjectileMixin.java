package bin.cnpcplus.mixin;

import noppes.npcs.client.renderer.RenderProjectile;
import noppes.npcs.entity.EntityProjectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = RenderProjectile.class, remap = false)
public class RenderProjectileMixin {
   @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lnoppes/npcs/entity/EntityProjectile;getSize()I"))
   private int cnpcplus$doubleProjectileScale(EntityProjectile projectile) {
      return projectile.getSize() * 2;
   }
}
