package dev.acoustics.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "com.vinlanx.explosionoverhaul.ServerExplosionHandler", remap = false)
abstract class ExplosionMixin {
   @ModifyArg(
      method = "onExplosion",
      at = @At(
         value = "INVOKE",
         target = "Lcom/vinlanx/explosionoverhaul/ExplosionOverhaul;getSourceMode(Ljava/lang/String;)Lcom/vinlanx/explosionoverhaul/ExplosionOverhaul$ExplosionSourceMode;"
      ),
      index = 0
   )
   private String acoustics$source(String var1, @Local(argsOnly = true) Explosion var2) {
      Entity var4;
      if ((var4 = var2.getDirectSourceEntity()) instanceof EntityKineticBullet) {
         EntityKineticBullet var3 = (EntityKineticBullet)var4;
         if ("tacz:rpg7".equals(String.valueOf(var3.getGunId()))) {
            return "minecraft:tnt";
         }
      }

      return var1;
   }
}
