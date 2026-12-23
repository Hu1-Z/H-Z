package com.atsuishio.superbwarfare.inventory.handler

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.core.NonNullList
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.items.ItemStackHandler

public open class VehicleContainerHandler(size: Int, vehicle: VehicleEntity) : ItemStackHandler(size) {
   public final val vehicle: VehicleEntity

   init {
      this.vehicle = vehicle
   }

   protected open fun onContentsChanged(slot: Int) {
      this.vehicle.setChanged()
   }

   public open fun isItemValid(slot: Int, stack: ItemStack): Boolean {
      return this.vehicle.canPlaceItem(slot, stack)
   }

   public open fun clear() {
      this.stacks.clear()
   }

   public fun getItems(): NonNullList<ItemStack> {
      val var10000: NonNullList = this.stacks
      return var10000
   }

   public fun setItems(list: NonNullList<ItemStack>) {
      this.stacks = list
   }
}
