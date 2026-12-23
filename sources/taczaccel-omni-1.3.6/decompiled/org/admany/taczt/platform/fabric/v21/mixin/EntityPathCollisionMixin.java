package org.admany.taczt.platform.fabric.v21.mixin;

import com.tacz.guns.util.EntityUtil;
import java.util.Optional;
import net.minecraft.class_238;
import net.minecraft.class_243;
import org.admany.taczt.platform.fabric.v21.raytrace.BulletCollisionMath;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = EntityUtil.class, remap = false)
public abstract class EntityPathCollisionMixin {
   @Redirect(
      method = "getHitResult",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/phys/AABB;clip(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Ljava/util/Optional;"
      ),
      require = 1,
      remap = true
   )
   private static Optional<class_243> taczt$clipWithoutScratchArray(class_238 box, class_243 start, class_243 end) {
      return BulletCollisionMath.clip(box, start, end);
   }
}
