package com.tryken.trydeas_meleez.weapon;

import com.tryken.trydeas_meleez.util.WeaponRarityHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Item.Properties;

public class ModAxeItem extends AxeItem {
   public ModAxeItem(Tier tier, Properties properties) {
      super(tier, properties);
   }

   public ModAxeItem(Tier tier, float attackDamageModifier, float attackSpeedModifier, Properties properties) {
      super(tier, properties.attributes(AxeItem.createAttributes(tier, attackDamageModifier, attackSpeedModifier)));
   }

   public Component getName(ItemStack stack) {
      return WeaponRarityHelper.formatName(stack, super.getName(stack));
   }
}
