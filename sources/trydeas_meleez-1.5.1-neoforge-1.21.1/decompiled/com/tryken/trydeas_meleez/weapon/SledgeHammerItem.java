package com.tryken.trydeas_meleez.weapon;

import com.tryken.trydeas_meleez.util.WeaponRarityHelper;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

public class SledgeHammerItem extends HammerItem {
   public SledgeHammerItem(Tier tier, Properties properties) {
      super(tier, properties);
   }

   public SledgeHammerItem(Tier tier, float attackDamageModifier, float attackSpeedModifier, Properties properties) {
      super(tier, attackDamageModifier, attackSpeedModifier, properties);
   }

   public float getDestroySpeed(ItemStack stack, BlockState state) {
      return 8.0F;
   }

   public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
      return true;
   }

   @Override
   public boolean canPerformAction(ItemStack stack, ItemAbility itemAbility) {
      if (itemAbility == ItemAbilities.AXE_STRIP || itemAbility == ItemAbilities.AXE_SCRAPE || itemAbility == ItemAbilities.AXE_WAX_OFF) {
         return false;
      } else {
         return itemAbility != ItemAbilities.PICKAXE_DIG
               && itemAbility != ItemAbilities.SHOVEL_DIG
               && itemAbility != ItemAbilities.AXE_DIG
               && itemAbility != ItemAbilities.HOE_DIG
            ? super.canPerformAction(stack, itemAbility)
            : true;
      }
   }

   public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
      return !enchantment.is(EnchantmentTags.MINING_EXCLUSIVE)
            && !enchantment.is(Enchantments.EFFICIENCY)
            && !enchantment.is(Enchantments.FORTUNE)
            && !enchantment.is(Enchantments.SILK_TOUCH)
            && !enchantment.is(Enchantments.SHARPNESS)
            && !enchantment.is(Enchantments.SMITE)
            && !enchantment.is(Enchantments.BANE_OF_ARTHROPODS)
            && !enchantment.is(Enchantments.KNOCKBACK)
            && !enchantment.is(Enchantments.FIRE_ASPECT)
            && !enchantment.is(Enchantments.LOOTING)
            && !enchantment.is(Enchantments.SWEEPING_EDGE)
            && !enchantment.is(Enchantments.UNBREAKING)
            && !enchantment.is(Enchantments.MENDING)
         ? super.supportsEnchantment(stack, enchantment)
         : true;
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
      tooltipComponents.add(Component.translatable("tooltip.trydeas_meleez.sledgehammer").withStyle(ChatFormatting.GRAY));
      super.appendHoverText(stack, context, tooltipComponents, isAdvanced);
   }

   @Override
   public Component getName(ItemStack stack) {
      return WeaponRarityHelper.formatName(stack, super.getName(stack));
   }
}
