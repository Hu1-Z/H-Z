package com.atsuishio.superbwarfare.entity.mixin

import net.minecraft.world.entity.npc.Villager

public interface CupidLove {
   @JvmStatic
   CupidLove.Companion Companion = CupidLove.Companion.$$INSTANCE;

   public abstract fun `superbwarfare$setCupidLove`(love: Boolean) {
   }

   public abstract fun `superbwarfare$getCupidLove`(): Boolean {
   }

   public companion object {
      public fun getInstance(villager: Villager): CupidLove {
         return villager as CupidLove
      }
   }
}
