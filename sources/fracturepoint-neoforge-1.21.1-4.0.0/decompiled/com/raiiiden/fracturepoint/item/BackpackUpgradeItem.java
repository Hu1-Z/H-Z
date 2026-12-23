package com.raiiiden.fracturepoint.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;

public class BackpackUpgradeItem extends Item {
   private final int tier;

   public BackpackUpgradeItem(int tier) {
      super(new Properties().stacksTo(1));
      this.tier = tier;
   }

   public int tier() {
      return this.tier;
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("tooltip.fracturepoint.upgrade.tier", new Object[]{this.tier}).withStyle(ChatFormatting.GRAY));
   }
}
