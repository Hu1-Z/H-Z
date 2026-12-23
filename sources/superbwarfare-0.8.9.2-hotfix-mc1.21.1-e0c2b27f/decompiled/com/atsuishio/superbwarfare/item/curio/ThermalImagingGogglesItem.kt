package com.atsuishio.superbwarfare.item.curio

import java.util.Optional
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Item.Properties
import top.theillusivec4.curios.api.CuriosApi
import top.theillusivec4.curios.api.SlotContext
import top.theillusivec4.curios.api.type.capability.ICurioItem

public class ThermalImagingGogglesItem : Item(Properties().stacksTo(1)), ICurioItem {
   public open fun canEquip(slotContext: SlotContext, stack: ItemStack?): Boolean {
      return CuriosApi.getCuriosInventory(slotContext.entity()).flatMap({ p0: Any ->
         `$tmp0`(p0) as Optional
      }).isEmpty()
   }
}
