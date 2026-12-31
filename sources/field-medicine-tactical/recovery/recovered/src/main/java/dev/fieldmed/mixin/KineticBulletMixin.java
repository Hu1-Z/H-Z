package dev.fieldmed.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.tacz.guns.entity.EntityKineticBullet;
import com.tacz.guns.util.TacHitResult;
import dev.fieldmed.GunImpact;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(
   value = {EntityKineticBullet.class},
   remap = false
)
abstract class KineticBulletMixin {
   @WrapMethod(
      method = {"onHitEntity"}
   )
   private void fieldmed$captureImpact(TacHitResult var1, Vec3 var2, Vec3 var3, Operation<Void> var4) {
      GunImpact.around((EntityKineticBullet)(Object)this, var1, var3, () -> var4.call(new Object[]{var1, var2, var3}));
   }
}
