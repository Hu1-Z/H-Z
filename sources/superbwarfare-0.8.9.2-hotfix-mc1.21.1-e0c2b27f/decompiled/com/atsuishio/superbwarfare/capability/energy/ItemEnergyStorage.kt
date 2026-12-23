package com.atsuishio.superbwarfare.capability.energy

import com.atsuishio.superbwarfare.init.ModDataComponents
import java.util.function.Function
import java.util.function.Supplier
import net.minecraft.world.item.ItemStack

public class ItemEnergyStorage(stack: ItemStack,
   capacityGetter: Function<ItemStack, Int>,
   maxReceiveGetter: Function<ItemStack, Int>,
   maxExtractGetter: Function<ItemStack, Int>
) : DynamicEnergyStorage({ 
      `$capacityGetter`.apply(`$stack`) as Int
   }, { 
      `$maxReceiveGetter`.apply(`$stack`) as Int
   }, { 
      `$maxExtractGetter`.apply(`$stack`) as Int
   }) {
   private final val stack: ItemStack

   init {
      this.stack = stack
      val component: Int = this.stack.get(ModDataComponents.ENERGY as Supplier) as Int
      this.energy = component ?: 0
   }

   @JvmOverloads
   public constructor(stack: ItemStack, capacity: Int, maxReceive: Int = capacity, maxExtract: Int = capacity) : this(stack, { var1: ItemStack ->
         `$capacity`
      }, { var1: ItemStack ->
         `$maxReceive`
      }, { var1: ItemStack ->
         `$maxExtract`
      })
   public override fun receiveEnergy(maxReceive: Int, simulate: Boolean): Int {
      val received: Int = super.receiveEnergy(maxReceive, simulate)
      if (received > 0 && !simulate) {
         this.stack.set(ModDataComponents.ENERGY as Supplier, this.getEnergyStored())
      }

      return received
   }

   public override fun extractEnergy(maxExtract: Int, simulate: Boolean): Int {
      val extracted: Int = super.extractEnergy(maxExtract, simulate)
      if (extracted > 0 && !simulate) {
         this.stack.set(ModDataComponents.ENERGY as Supplier, this.getEnergyStored())
      }

      return extracted
   }

   @JvmOverloads
   fun ItemEnergyStorage(stack: ItemStack, capacity: Int, maxReceive: Int) {
      this(stack, capacity, maxReceive, 0, 8, null)
   }

   @JvmOverloads
   fun ItemEnergyStorage(stack: ItemStack, capacity: Int) {
      this(stack, capacity, 0, 0, 12, null)
   }
}
