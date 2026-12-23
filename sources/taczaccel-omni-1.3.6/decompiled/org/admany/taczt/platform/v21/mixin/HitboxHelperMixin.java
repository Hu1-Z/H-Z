package org.admany.taczt.platform.v21.mixin;

import com.tacz.guns.api.entity.ITargetEntity;
import com.tacz.guns.util.HitboxHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.admany.taczt.platform.v21.raytrace.BulletCollisionMath;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = HitboxHelper.class, remap = false)
public abstract class HitboxHelperMixin {
   @Inject(method = "getFixedBoundingBox", at = @At("HEAD"), cancellable = true, require = 1)
   private static void taczt$reuseNonPlayerMotion(Entity target, Entity shooter, CallbackInfoReturnable<AABB> callback) {
      if (!(target instanceof Player)) {
         double x = target.getX() - target.xOld;
         double y = target.getY() - target.yOld;
         double z = target.getZ() - target.zOld;
         callback.setReturnValue(
            BulletCollisionMath.nonPlayerBounds(target.getBoundingBox(), x, y, z, target.getVehicle() != null || target instanceof ITargetEntity)
         );
      }
   }
}
