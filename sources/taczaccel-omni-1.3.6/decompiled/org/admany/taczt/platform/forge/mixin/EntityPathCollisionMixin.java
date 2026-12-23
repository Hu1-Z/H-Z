package org.admany.taczt.platform.forge.mixin;

import com.tacz.guns.util.EntityUtil;
import java.util.Optional;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.admany.taczt.platform.forge.raytrace.BulletCollisionMath;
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
   private static Optional<Vec3> taczt$clipWithoutScratchArray(AABB box, Vec3 start, Vec3 end) {
      return BulletCollisionMath.clip(box, start, end);
   }
}
