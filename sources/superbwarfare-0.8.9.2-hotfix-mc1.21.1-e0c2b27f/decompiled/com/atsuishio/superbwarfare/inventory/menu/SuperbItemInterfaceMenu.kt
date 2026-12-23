package com.atsuishio.superbwarfare.inventory.menu

import com.atsuishio.superbwarfare.init.ModMenuTypes
import net.minecraft.world.Container
import net.minecraft.world.SimpleContainer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack

public class SuperbItemInterfaceMenu @JvmOverloads  public constructor(containerId: Int,
   playerInventory: Inventory,
   container: Container = SimpleContainer(5) as Container
) : AbstractContainerMenu(ModMenuTypes.SUPERB_ITEM_INTERFACE_MENU.get() as MenuType, containerId) {
   private final val container: Container

   init {
      this.container = container
      AbstractContainerMenu.checkContainerSize(this.container, 5)
      this.container.startOpen(playerInventory.player)

      repeat(4) { i1 ->
         this.addSlot(Slot(this.container, i1, 44 + i1 * 18, 20))
      }

      repeat(2) { var6 ->
         repeat(8) { k ->
            this.addSlot(Slot(playerInventory as Container, k + var6 * 9 + 9, 8 + k * 18, var6 * 18 + 51))
         }
      }

      repeat(8) { var7 ->
         this.addSlot(Slot(playerInventory as Container, var7, 8 + var7 * 18, 109))
      }
   }

   public open fun stillValid(player: Player): Boolean {
      return this.container.stillValid(player)
   }

   public open fun quickMoveStack(player: Player, index: Int): ItemStack {
      var stack: ItemStack = ItemStack.EMPTY
      val var10000: Any = this.slots.get(index)
      val slot: Slot = var10000 as Slot
      if ((var10000 as Slot).hasItem()) {
         val slotItem: ItemStack = slot.getItem()
         stack = slotItem.copy()
         if (index < this.container.getContainerSize()) {
            if (!this.moveItemStackTo(slotItem, this.container.getContainerSize(), this.slots.size(), true)) {
               val var7: ItemStack = ItemStack.EMPTY
               return var7
            }
         } else if (!this.moveItemStackTo(slotItem, 0, this.container.getContainerSize(), false)) {
            val var8: ItemStack = ItemStack.EMPTY
            return var8
         }

         if (slotItem.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY)
         } else {
            slot.setChanged()
         }
      }

      return stack
   }

   public open fun removed(player: Player) {
      super.removed(player)
      this.container.stopOpen(player)
   }

   @JvmOverloads
   fun SuperbItemInterfaceMenu(containerId: Int, playerInventory: Inventory) {
      this(containerId, playerInventory, null, 4, null)
   }

   public companion object {
      public const val CONTAINER_SIZE: Int = 5
   }
}
