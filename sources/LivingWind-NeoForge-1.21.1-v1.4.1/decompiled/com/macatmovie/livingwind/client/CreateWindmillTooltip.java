package com.macatmovie.livingwind.client;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

public final class CreateWindmillTooltip {
   private CreateWindmillTooltip() {
   }

   public static void onTooltip(ItemTooltipEvent event) {
      if (ClientWindState.createWindmillsEnabled()) {
         ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
         if ("create".equals(itemId.getNamespace()) && "windmill_bearing".equals(itemId.getPath())) {
            event.getToolTip().add(Component.translatable("tooltip.livingwind.create_windmill_bearing_header").withStyle(ChatFormatting.AQUA));
            event.getToolTip().add(Component.translatable("tooltip.livingwind.create_windmill_bearing").withStyle(ChatFormatting.AQUA));
         }
      }
   }
}
