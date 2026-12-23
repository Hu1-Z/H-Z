package com.tryken.trydeas_meleez.weapon;

import com.tryken.trydeas_meleez.util.WeaponRarityHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

public class HammerItem extends AxeItem {
   public HammerItem(Tier tier, Properties properties) {
      super(tier, properties);
   }

   public HammerItem(Tier tier, float attackDamageModifier, float attackSpeedModifier, Properties properties) {
      super(tier, properties.attributes(AxeItem.createAttributes(tier, attackDamageModifier, attackSpeedModifier)));
   }

   public boolean canPerformAction(ItemStack stack, ItemAbility itemAbility) {
      return itemAbility != ItemAbilities.AXE_STRIP && itemAbility != ItemAbilities.AXE_SCRAPE && itemAbility != ItemAbilities.AXE_WAX_OFF
         ? super.canPerformAction(stack, itemAbility)
         : false;
   }

   public boolean mineBlock(ItemStack itemStack, Level level, BlockState blockState, BlockPos blockPos, LivingEntity livingEntity) {
      itemStack.hurtAndBreak(1, livingEntity, EquipmentSlot.MAINHAND);
      return true;
   }

   public ItemStack getCraftingRemainingItem(ItemStack itemStack) {
      ItemStack container = itemStack.copy();
      if (container.isDamageableItem()) {
         int newDamage = container.getDamageValue() + 1;
         if (newDamage < container.getMaxDamage()) {
            container.setDamageValue(newDamage);
            return container;
         }
      }

      return ItemStack.EMPTY;
   }

   public Component getName(ItemStack stack) {
      return WeaponRarityHelper.formatName(stack, super.getName(stack));
   }
}
