package com.atsuishio.superbwarfare.inventory.menu

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.Container
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.items.IItemHandler
import net.neoforged.neoforge.items.SlotItemHandler

public abstract class AbstractVehicleContainerMenu : AbstractContainerMenu {
   public final val vehicle: VehicleEntity?

   open fun AbstractVehicleContainerMenu(type: MenuType<*>?, id: Int, inventory: Inventory, entityId: Int) {
      super(type, id)
      val var5: Entity = inventory.player.level().getEntity(entityId)
      this.vehicle = var5 as? VehicleEntity
      if (this.vehicle != null) {
         this.addPlayerInventory(inventory)
         this.addVehicleInventory()
      }
   }

   public open fun addPlayerInventory(inventory: Inventory) {
      val i: Int = (this.getRows() - 4) * 18

      repeat(2) { c ->
         repeat(8) { cx ->
            this.addSlot(Slot(inventory as Container, cx + c * 9 + 9, 8 + cx * 18, 103 + c * 18 + i))
         }
      }

      repeat(8) { var5 ->
         this.addSlot(Slot(inventory as Container, var5, 8 + var5 * 18, 161 + i))
      }
   }

   public open fun quickMoveStack(player: Player, index: Int): ItemStack {
      var stack1: ItemStack = ItemStack.EMPTY
      val var10000: Any = this.slots.get(index)
      val slot: Slot = var10000 as Slot
      if ((var10000 as Slot).hasItem()) {
         val stack2: ItemStack = slot.getItem()
         stack1 = stack2.copy()
         if (index < 36) {
            if (!this.moveItemStackTo(stack2, 36, this.slots.size(), false)) {
               val var7: ItemStack = ItemStack.EMPTY
               return var7
            }
         } else if (!this.moveItemStackTo(stack2, 0, 36, true)) {
            val var9: ItemStack = ItemStack.EMPTY
            return var9
         }

         if (stack2.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY)
         } else {
            slot.setChanged()
         }

         if (stack2.getCount() == stack1.getCount()) {
            val var8: ItemStack = ItemStack.EMPTY
            return var8
         }

         slot.onTake(player, stack2)
      }

      return stack1
   }

   public abstract fun addVehicleInventory() {
   }

   public open fun getRows(): Int {
      return 0
   }

   public open fun stillValid(pPlayer: Player): Boolean {
      return this.vehicle != null && this.vehicle.isAlive() && pPlayer.canInteractWithEntity(this.vehicle, 3.0)
   }

   public class VehicleSlot(vehicle: VehicleEntity?, slotIndex: Int, x: Int, y: Int) : SlotItemHandler(
         (if (vehicle != null) vehicle.inventory else null) as IItemHandler, slotIndex, x, y
      ) {
      private final val vehicle: VehicleEntity?

      public final val slotIndex: Int
         public final get() {
            return this.slotIndex
         }


      init {
         this.vehicle = vehicle
         this.slotIndex = slotIndex
      }

      public open fun mayPickup(playerIn: Player): Boolean {
         return this.vehicle != null && this.vehicle.canTakeItem(this.slotIndex)
      }
   }
}
