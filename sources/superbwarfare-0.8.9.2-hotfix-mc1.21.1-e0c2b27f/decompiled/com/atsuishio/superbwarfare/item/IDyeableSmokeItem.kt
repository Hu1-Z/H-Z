package com.atsuishio.superbwarfare.item

import net.minecraft.world.item.ItemStack

public interface IDyeableSmokeItem {
   @JvmStatic
   IDyeableSmokeItem.Companion Companion = IDyeableSmokeItem.Companion.$$INSTANCE;

   public abstract fun setColor(stack: ItemStack, color: Int) {
   }

   public abstract fun getColor(stack: ItemStack): Int {
   }

   public companion object {
      public const val TAG_COLOR: String = "Color"
   }
}
