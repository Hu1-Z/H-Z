package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.init.ModKeyMappings
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

public object TooltipTool {
   @JvmStatic
   public fun addHideText(tooltip: MutableList<Component>, text: Component) {
      if (Screen.hasShiftDown()) {
         tooltip.add(text)
      }
   }

   @JvmStatic
   public fun addDevelopingText(tooltip: MutableList<Component>) {
      tooltip.add(Component.translatable("des.superbwarfare.developing").withStyle(ChatFormatting.LIGHT_PURPLE).withStyle(ChatFormatting.BOLD))
   }

   @JvmStatic
   public fun addScreenProviderText(tooltip: MutableList<Component>) {
      tooltip.add(
         Component.translatable("des.superbwarfare.item_screen_provider", arrayOf("[${ModKeyMappings.EDIT_MODE.getKey().getDisplayName().getString()}]"))
            .withStyle(ChatFormatting.AQUA)
      )
   }
}
