package com.tryken.trydeas_meleez.weapon;

import com.tryken.trydeas_meleez.util.WeaponRarityHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Item.Properties;

public class ModShovelItem extends ShovelItem {
   public ModShovelItem(Tier tier, Properties properties) {
      super(tier, properties);
   }

   public ModShovelItem(Tier tier, float attackDamageModifier, float attackSpeedModifier, Properties properties) {
      super(tier, properties.attributes(ShovelItem.createAttributes(tier, attackDamageModifier, attackSpeedModifier)));
   }

   public Component getName(ItemStack stack) {
      return WeaponRarityHelper.formatName(stack, super.getName(stack));
   }
}
