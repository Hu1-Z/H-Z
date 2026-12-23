package net.luckystudio.cozyhome.item.custom;

import java.util.List;
import net.luckystudio.cozyhome.util.ModScreenTexts;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;

public class CushionItem extends Item {
   public CushionItem(Properties settings) {
      super(settings);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      super.appendHoverText(stack, context, tooltip, type);
      tooltip.add(CommonComponents.EMPTY);
      tooltip.add(Component.translatable("tooltip.cozyhome.applied_when_interacted_with").withStyle(ChatFormatting.GRAY));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("blocks.cozyhome.chairs")));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("blocks.cozyhome.sofas")));
      tooltip.add(ModScreenTexts.entry().append(Component.translatable("blocks.cozyhome.couches")));
   }
}
