package dev.acoustics.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.tacz.guns.entity.EntityKineticBullet;
import com.tacz.guns.util.ExplodeUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = ExplodeUtil.class, remap = false)
abstract class RocketMixin {
   @WrapMethod(method = "createExplosion")
   private static void acoustics$rocket(Entity var0, Entity var1, float var2, float var3, boolean var4, boolean var5, Vec3 var6, Operation<Void> var7) {
      if (var1 instanceof EntityKineticBullet var8 && "tacz:rpg7".equals(String.valueOf(var8.getGunId()))) {
         var2 *= 1.5F;
         var3 *= 1.25F;
      }

      var7.call(new Object[]{var0, var1, var2, var3, var4, var5, var6});
   }
}
