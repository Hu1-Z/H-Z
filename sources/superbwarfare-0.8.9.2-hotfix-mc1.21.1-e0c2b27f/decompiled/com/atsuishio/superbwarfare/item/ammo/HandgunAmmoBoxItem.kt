package com.atsuishio.superbwarfare.item.ammo

import com.atsuishio.superbwarfare.data.gun.Ammo
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext

public class HandgunAmmoBoxItem : AmmoSupplierItem(Ammo.HANDGUN, 30, Properties()) {
   public override fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.handgun_ammo_box").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
   }
}
