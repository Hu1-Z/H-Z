package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.entity.mixin.DamageAccess;
import com.atsuishio.superbwarfare.entity.mixin.ICustomKnockback;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModTags;
import java.util.Stack;
import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements ICustomKnockback, DamageAccess {
   @Shadow
   @Nullable
   protected Stack<DamageContainer> damageContainers;
   @Unique
   private double superbwarfare$knockbackStrength = -1.0;
   @Shadow
   @Nullable
   public DamageSource lastDamageSource;
   @Shadow
   public long lastDamageStamp;

   @Shadow
   @Nullable
   protected abstract SoundEvent getDeathSound();

   @Shadow
   protected abstract float getSoundVolume();

   @Shadow
   protected abstract void playHurtSound(DamageSource var1);

   @Shadow
   protected abstract void actuallyHurt(DamageSource var1, float var2);

   @Shadow
   protected abstract void hurtHelmet(DamageSource var1, float var2);

   @Shadow
   protected abstract boolean checkTotemDeathProtection(DamageSource var1);

   @Override
   public void superbWarfare$setKnockbackStrength(double strength) {
      this.superbwarfare$knockbackStrength = strength;
   }

   @Override
   public void superbWarfare$resetKnockbackStrength() {
      this.superbwarfare$knockbackStrength = -1.0;
   }

   @Override
   public double superbWarfare$getKnockbackStrength() {
      return this.superbwarfare$knockbackStrength;
   }

   @Inject(method = "setSprinting(Z)V", at = @At("HEAD"), cancellable = true)
   public void setSprinting(boolean pSprinting, CallbackInfo ci) {
      LivingEntity var4 = (LivingEntity)this;
      if (var4 instanceof Player player && player.level().isClientSide && pSprinting && ClientEventHandler.zoom) {
         ci.cancel();
      }
   }

   @Override
   public SoundEvent superbWarfare$getDeathSound() {
      return this.getDeathSound();
   }

   @Override
   public float superbWarfare$getSoundVolume() {
      return this.getSoundVolume();
   }

   @Override
   public void superbWarfare$playHurtSound(DamageSource pSource) {
      this.playHurtSound(pSource);
   }

   @Override
   public void superbWarfare$actuallyHurt(DamageSource pDamageSource, float pDamageAmount) {
      this.actuallyHurt(pDamageSource, pDamageAmount);
   }

   @Override
   public void superbWarfare$hurtHelmet(DamageSource pDamageSource, float pDamageAmount) {
      this.hurtHelmet(pDamageSource, pDamageAmount);
   }

   @Override
   public boolean superbWarfare$checkTotemDeathProtection(DamageSource pDamageSource) {
      return this.checkTotemDeathProtection(pDamageSource);
   }

   @Nullable
   @Override
   public Stack<DamageContainer> superbwarfare$getDamageContainers() {
      return this.damageContainers;
   }

   @Inject(method = "dismountVehicle", at = @At("RETURN"))
   private void dismountVehicle(Entity pVehicle, CallbackInfo ci) {
      if (pVehicle instanceof VehicleEntity vehicle) {
         vehicle.removeSeatIndexTag((LivingEntity)this);
      }
   }

   @Inject(method = "playHurtSound", at = @At("HEAD"), cancellable = true)
   protected void playHurtSound(DamageSource pSource, CallbackInfo ci) {
      if (pSource.is(ModTags.DamageTypes.NO_HURT_EFFECT)) {
         ci.cancel();
      }
   }

   @Inject(method = "handleDamageEvent", at = @At("HEAD"), cancellable = true)
   public void handleDamageEvent(DamageSource pSource, CallbackInfo ci) {
      if (pSource.is(ModTags.DamageTypes.NO_HURT_EFFECT)) {
         ci.cancel();
         LivingEntity living = (LivingEntity)this;
         living.invulnerableTime = 0;
         living.hurtTime = 0;
         living.hurtDuration = 0;
         this.lastDamageSource = pSource;
         this.lastDamageStamp = living.level().getGameTime();
      }
   }
}
