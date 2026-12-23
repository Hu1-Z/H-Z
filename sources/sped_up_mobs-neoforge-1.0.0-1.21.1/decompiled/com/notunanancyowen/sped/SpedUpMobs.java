package com.notunanancyowen.sped;

import net.minecraft.world.level.GameRules.IntegerValue;
import net.minecraft.world.level.GameRules.Key;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SpedUpMobs {
   public static final String MOD_ID = "sped_up_mobs";
   public static final Logger LOGGER = LoggerFactory.getLogger("sped_up_mobs");
   public static Key<IntegerValue> MOB_AI_SPEED;
   public static Key<IntegerValue> MOB_MOVE_SPEED;
   public static Key<IntegerValue> MOB_ACTION_SPEED;

   public static void init() {
      LOGGER.info("Bring forth the chaos you wish to unfold...");
   }
}
