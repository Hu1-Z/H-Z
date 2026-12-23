package com.atsuishio.superbwarfare.entity.mixin

import net.minecraft.world.entity.LivingEntity

public interface BeastEntityKiller {
   @JvmStatic
   BeastEntityKiller.Companion Companion = BeastEntityKiller.Companion.$$INSTANCE;

   public abstract fun `sbw$kill`() {
   }

   public companion object {
      public fun getInstance(entity: LivingEntity): BeastEntityKiller {
         return entity as BeastEntityKiller
      }
   }
}
