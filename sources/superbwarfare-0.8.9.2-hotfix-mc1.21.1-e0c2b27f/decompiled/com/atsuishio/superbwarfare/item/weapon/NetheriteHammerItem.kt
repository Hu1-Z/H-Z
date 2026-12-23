package com.atsuishio.superbwarfare.item.weapon

import net.minecraft.world.item.ItemStack

public class NetheriteHammerItem : HammerItem {
   public open fun isDamageable(stack: ItemStack): Boolean {
      return false
   }
}
