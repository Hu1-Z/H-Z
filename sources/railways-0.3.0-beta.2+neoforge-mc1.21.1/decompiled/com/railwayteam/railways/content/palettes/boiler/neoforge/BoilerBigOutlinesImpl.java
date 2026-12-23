package com.railwayteam.railways.content.palettes.boiler.neoforge;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public class BoilerBigOutlinesImpl {
   public static double getRange(Player player) {
      AttributeInstance inst = player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
      return inst != null ? inst.getValue() : 4.5;
   }
}
