package com.atsuishio.superbwarfare.item

import net.minecraft.world.item.ItemStack

public interface EnergyStorageItem {
   public abstract fun getMaxEnergy(stack: ItemStack): Int {
   }

   public open fun getMaxReceiveEnergy(stack: ItemStack): Int {
   }

   public open fun getMaxExtractEnergy(stack: ItemStack): Int {
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @JvmStatic
      fun getMaxReceiveEnergy(`$this`: EnergyStorageItem, stack: ItemStack): Int {
         `$this`.getMaxEnergy(stack)
      }

      @JvmStatic
      fun getMaxExtractEnergy(`$this`: EnergyStorageItem, stack: ItemStack): Int {
         `$this`.getMaxEnergy(stack)
      }
   }
}
