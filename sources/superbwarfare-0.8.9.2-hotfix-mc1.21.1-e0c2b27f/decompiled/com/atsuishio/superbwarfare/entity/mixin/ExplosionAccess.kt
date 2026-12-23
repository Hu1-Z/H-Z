package com.atsuishio.superbwarfare.entity.mixin

import net.minecraft.world.level.Explosion

public interface ExplosionAccess {
   @JvmStatic
   ExplosionAccess.Companion Companion = ExplosionAccess.Companion.$$INSTANCE;

   public abstract fun `superbwarfare$getRadius`(): Float {
   }

   public companion object {
      public fun of(explosion: Explosion): ExplosionAccess {
         return explosion as ExplosionAccess
      }
   }
}
