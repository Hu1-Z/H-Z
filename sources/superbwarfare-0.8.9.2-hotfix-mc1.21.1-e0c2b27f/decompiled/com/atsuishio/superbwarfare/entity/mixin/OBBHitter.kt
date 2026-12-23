package com.atsuishio.superbwarfare.entity.mixin

import com.atsuishio.superbwarfare.tools.OBB.Part
import net.minecraft.world.entity.Entity

public interface OBBHitter {
   @JvmStatic
   OBBHitter.Companion Companion = OBBHitter.Companion.$$INSTANCE;

   public abstract fun `sbw$getCurrentHitPart`(): Part? {
   }

   public abstract fun `sbw$setCurrentHitPart`(part: Part) {
   }

   public companion object {
      public fun getInstance(entity: Entity): OBBHitter {
         return entity as OBBHitter
      }
   }
}
