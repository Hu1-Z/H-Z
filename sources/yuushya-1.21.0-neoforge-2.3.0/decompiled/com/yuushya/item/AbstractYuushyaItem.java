package com.yuushya.item;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;

public class AbstractYuushyaItem extends Item {
   private Integer tipLines;

   public AbstractYuushyaItem(Properties properties, Integer tipLines) {
      super(properties);
      this.tipLines = tipLines;
   }

   public void appendHoverText(ItemStack itemStack, TooltipContext context, List<Component> tooltips, TooltipFlag tooltipFlag) {
      for (int i = 1; i <= this.tipLines; i++) {
         tooltips.add(Component.translatable(this.getDescriptionId() + ".line" + i));
      }
   }
}
