package com.atsuishio.superbwarfare.entity.mixin

import net.minecraft.world.entity.LivingEntity

public interface ICustomKnockback {
   @JvmStatic
   ICustomKnockback.Companion Companion = ICustomKnockback.Companion.$$INSTANCE;

   public abstract fun `superbWarfare$setKnockbackStrength`(strength: Double) {
   }

   public abstract fun `superbWarfare$resetKnockbackStrength`() {
   }

   public abstract fun `superbWarfare$getKnockbackStrength`(): Double {
   }

   public companion object {
      public fun getInstance(entity: LivingEntity): ICustomKnockback {
         return entity as ICustomKnockback
      }
   }
}
