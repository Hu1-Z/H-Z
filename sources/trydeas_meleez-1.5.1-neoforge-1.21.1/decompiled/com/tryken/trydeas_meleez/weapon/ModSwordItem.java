package com.tryken.trydeas_meleez.weapon;

import com.tryken.trydeas_meleez.util.WeaponRarityHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Item.Properties;

public class ModSwordItem extends SwordItem {
   public ModSwordItem(Tier tier, Properties properties) {
      super(tier, properties);
   }

   public ModSwordItem(Tier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties) {
      super(tier, properties.attributes(SwordItem.createAttributes(tier, attackDamageModifier, attackSpeedModifier)));
   }

   public Component getName(ItemStack stack) {
      return WeaponRarityHelper.formatName(stack, super.getName(stack));
   }
}
