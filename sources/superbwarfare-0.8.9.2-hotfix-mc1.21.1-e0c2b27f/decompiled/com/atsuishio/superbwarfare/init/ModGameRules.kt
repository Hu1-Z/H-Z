package com.atsuishio.superbwarfare.init

import net.minecraft.world.level.GameRules
import net.minecraft.world.level.GameRules.BooleanValue
import net.minecraft.world.level.GameRules.Category
import net.minecraft.world.level.GameRules.Key

public object ModGameRules {
   public final val MOD_RULE_DO_GENERATE_LOOTS: Key<BooleanValue>

   public fun bootstrap() {
   }

   @JvmStatic
   fun {
      val var10000: Key = GameRules.register("sbwDoGenerateLoots", Category.SPAWNING, BooleanValue.create(true))
      MOD_RULE_DO_GENERATE_LOOTS = var10000
   }
}
