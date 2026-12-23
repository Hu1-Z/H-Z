package net.luckystudio.cozyhome.item.custom;

import java.util.List;
import net.luckystudio.cozyhome.util.ModColorHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.DyedItemColor;

public class DyeableCushionItem extends CushionItem {
   public DyeableCushionItem(Properties settings) {
      super(settings);
   }

   public ItemStack getDefaultInstance() {
      return super.getDefaultInstance();
   }

   public DataComponentMap components() {
      return super.components();
   }

   public Component getName(ItemStack stack) {
      int color = DyedItemColor.getOrDefault(stack, -393218);
      Component colorName = ModColorHandler.getColorName(color);
      return colorName.copy().append(Component.literal(" ")).append(super.getName(stack));
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
      tooltip.add(Component.translatable("tooltip.cozyhome.dyeable").withStyle(ChatFormatting.GRAY));
      super.appendHoverText(stack, context, tooltip, type);
   }
}
