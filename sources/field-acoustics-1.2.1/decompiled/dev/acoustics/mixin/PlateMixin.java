package dev.acoustics.mixin;

import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.raiiiden.fracturepoint.plate.PlateEvents", remap = false)
abstract class PlateMixin {
   @Inject(method = "onHurt", at = @At("HEAD"), cancellable = true)
   private static void acoustics$penetration(LivingIncomingDamageEvent var0, CallbackInfo var1) {
      DamageSource var2 = var0.getSource();
      if (var2.getDirectEntity() instanceof EntityKineticBullet && var2.is(DamageTypeTags.BYPASSES_ARMOR)) {
         var1.cancel();
      }
   }
}
