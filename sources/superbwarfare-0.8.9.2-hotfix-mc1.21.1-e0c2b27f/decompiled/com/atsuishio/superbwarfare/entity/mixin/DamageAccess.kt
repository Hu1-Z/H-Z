package com.atsuishio.superbwarfare.entity.mixin

import java.util.Stack
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.LivingEntity
import net.neoforged.neoforge.common.damagesource.DamageContainer

public interface DamageAccess {
   @JvmStatic
   DamageAccess.Companion Companion = DamageAccess.Companion.$$INSTANCE;

   public abstract fun `superbWarfare$getDeathSound`(): SoundEvent? {
   }

   public abstract fun `superbWarfare$getSoundVolume`(): Float {
   }

   public abstract fun `superbWarfare$playHurtSound`(pSource: DamageSource?) {
   }

   public abstract fun `superbWarfare$actuallyHurt`(pDamageSource: DamageSource?, pDamageAmount: Float) {
   }

   public abstract fun `superbWarfare$hurtHelmet`(pDamageSource: DamageSource?, pDamageAmount: Float) {
   }

   public abstract fun `superbWarfare$checkTotemDeathProtection`(pDamageSource: DamageSource?): Boolean {
   }

   public abstract fun `superbwarfare$getDamageContainers`(): Stack<DamageContainer>? {
   }

   public companion object {
      public fun of(living: LivingEntity): DamageAccess {
         return living as DamageAccess
      }
   }
}
