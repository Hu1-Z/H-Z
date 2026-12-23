package org.admany.taczt.platform.fabric.v21.mixin;

import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.class_243;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = EntityKineticBullet.class, remap = false)
public abstract class EntityKineticBulletMixin {
   @Redirect(
      method = "onBulletTick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;distanceTo(Lnet/minecraft/world/phys/Vec3;)D"),
      require = 2,
      remap = true
   )
   private double taczt$compareSquaredDistance(class_243 start, class_243 hit) {
      return start.method_1025(hit);
   }
}
