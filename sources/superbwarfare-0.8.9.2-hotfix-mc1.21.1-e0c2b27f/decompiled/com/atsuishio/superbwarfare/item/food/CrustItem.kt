package com.atsuishio.superbwarfare.item.food

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.food.FoodProperties.Builder
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext

public class CrustItem : Item(Properties().food(Builder().nutrition(10).saturationModifier(0.5F).build())) {
   public open fun appendHoverText(pStack: ItemStack, pLevel: TooltipContext, pTooltipComponents: MutableList<Component>, pIsAdvanced: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.crust").withStyle(ChatFormatting.GRAY)
      pTooltipComponents.add(var10001)
   }
}
