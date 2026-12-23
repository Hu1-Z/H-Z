package org.admany.taczt.platform.fabric.v21.mixin;

import com.tacz.guns.api.entity.ITargetEntity;
import com.tacz.guns.util.HitboxHelper;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import org.admany.taczt.platform.fabric.v21.raytrace.BulletCollisionMath;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = HitboxHelper.class, remap = false)
public abstract class HitboxHelperMixin {
   @Inject(method = "getFixedBoundingBox", at = @At("HEAD"), cancellable = true, require = 1)
   private static void taczt$reuseNonPlayerMotion(class_1297 target, class_1297 shooter, CallbackInfoReturnable<class_238> callback) {
      if (!(target instanceof class_1657)) {
         double x = target.method_23317() - target.field_6038;
         double y = target.method_23318() - target.field_5971;
         double z = target.method_23321() - target.field_5989;
         callback.setReturnValue(
            BulletCollisionMath.nonPlayerBounds(target.method_5829(), x, y, z, target.method_5854() != null || target instanceof ITargetEntity)
         );
      }
   }
}
