package com.raiiiden.fracturepoint.mixin;

import com.raiiiden.fracturepoint.gear.BulletHoles;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ArmorStand.class)
public abstract class ArmorStandMixin {
   @Inject(method = "hurt", at = @At("HEAD"))
   private void fracturepoint$bulletHoles(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
      BulletHoles.onArmorStandHurt((ArmorStand)this, source);
   }
}
