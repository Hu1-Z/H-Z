package com.tryken.trydeas_meleez.weapon;

import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Item.Properties;

public class CrowbarItem extends ModSwordItem {
   public static final int PRY_DURABILITY_COST = 20;

   public CrowbarItem(Tier tier, Properties properties) {
      super(tier, properties);
   }

   public CrowbarItem(Tier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties) {
      super(tier, attackDamageModifier, attackSpeedModifier, properties);
   }
}
