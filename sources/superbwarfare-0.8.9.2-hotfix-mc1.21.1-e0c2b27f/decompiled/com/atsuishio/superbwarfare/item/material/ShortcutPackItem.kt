package com.atsuishio.superbwarfare.item.material

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext

public class ShortcutPackItem : Item(Properties().rarity(Rarity.EPIC)) {
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      var var10001: MutableComponent = Component.translatable("des.superbwarfare.shortcut_pack_2").withStyle(ChatFormatting.AQUA)
      tooltipComponents.add(var10001)
      var10001 = Component.translatable("des.superbwarfare.shortcut_pack_1").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
   }
}
