package org.admany.taczt.platform.forge.mixin;

import com.tacz.guns.api.entity.ITargetEntity;
import com.tacz.guns.util.HitboxHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.admany.taczt.platform.forge.raytrace.BulletCollisionMath;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = HitboxHelper.class, remap = false)
public abstract class HitboxHelperMixin {
   @Inject(method = "getFixedBoundingBox", at = @At("HEAD"), cancellable = true, require = 1)
   private static void taczt$reuseNonPlayerMotion(Entity target, Entity shooter, CallbackInfoReturnable<AABB> callback) {
      if (!(target instanceof Player)) {
         double x = target.m_20185_() - target.f_19790_;
         double y = target.m_20186_() - target.f_19791_;
         double z = target.m_20189_() - target.f_19792_;
         callback.setReturnValue(BulletCollisionMath.nonPlayerBounds(target.m_20191_(), x, y, z, target.m_20202_() != null || target instanceof ITargetEntity));
      }
   }
}
