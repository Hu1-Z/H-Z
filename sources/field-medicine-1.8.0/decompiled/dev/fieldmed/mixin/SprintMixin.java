package dev.fieldmed.mixin;

import dev.fieldmed.FieldMedicine;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
abstract class SprintMixin {
   @ModifyVariable(method = "setSprinting", at = @At("HEAD"), argsOnly = true)
   private boolean fieldmed$checkInjuredLegs(boolean var1) {
      if (var1) {
         SprintMixin var3 = this;
         if (this instanceof Player) {
            Player var2 = (Player)var3;
            return !FieldMedicine.sprintBlocked(var2);
         }
      }

      return var1;
   }
}
