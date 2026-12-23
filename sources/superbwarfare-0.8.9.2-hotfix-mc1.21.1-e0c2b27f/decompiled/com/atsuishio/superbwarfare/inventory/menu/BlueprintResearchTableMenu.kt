package com.atsuishio.superbwarfare.inventory.menu

import com.atsuishio.superbwarfare.init.ModMenuTypes
import com.atsuishio.superbwarfare.init.ModTags
import net.minecraft.world.Container
import net.minecraft.world.SimpleContainer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerData
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.inventory.SimpleContainerData
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack

public class BlueprintResearchTableMenu(containerId: Int,
   playerInventory: Inventory,
   container: Container,
   containerData: ContainerData = SimpleContainerData(5) as ContainerData
) : AbstractContainerMenu(ModMenuTypes.BLUEPRINT_RESEARCH_TABLE.get() as MenuType, containerId) {
   private final val container: Container
   private final val containerData: ContainerData

   init {
      this.container = container
      this.containerData = containerData
      AbstractContainerMenu.checkContainerSize(this.container, 6)
      AbstractContainerMenu.checkContainerDataCount(this.containerData, 5)
      this.addSlot(BlueprintResearchTableMenu.FuelSlot(this.container, 0, 31, 21))
      this.addSlot(Slot(this.container, 1, 31, 50))
      this.addSlot(Slot(this.container, 2, 119, 21))
      this.addSlot(Slot(this.container, 3, 139, 21))
      this.addSlot(Slot(this.container, 4, 80, 50))
      this.addSlot(BlueprintResearchTableMenu.ResultSlot(this.container, 5, 129, 50))
      this.addDataSlots(this.containerData)

      repeat(2) { k ->
         repeat(8) { j ->
            this.addSlot(Slot(playerInventory as Container, j + k * 9 + 9, 8 + j * 18, 95 + k * 18))
         }
      }

      repeat(8) { var7 ->
         this.addSlot(Slot(playerInventory as Container, var7, 8 + var7 * 18, 153))
      }
   }

   public constructor(containerId: Int, playerInventory: Inventory) : this(containerId, playerInventory, SimpleContainer(6) as Container, null, 8, null)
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
         } else if (!this.moveItemStackTo(slotItem, 0, this.container.getContainerSize() - 1, false)) {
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

   public open fun stillValid(pPlayer: Player): Boolean {
      return this.container.stillValid(pPlayer)
   }

   public fun getTick(): Int {
      return this.containerData.get(0)
   }

   public fun getLastSelectedIndex(): Int {
      return this.containerData.get(1)
   }

   public fun setLastSelectedIndex(index: Int) {
      this.containerData.set(1, index)
   }

   public fun getFuel(): Int {
      return this.containerData.get(2)
   }

   public fun getMaxProcessTick(): Int {
      return this.containerData.get(3)
   }

   public fun isActivated(): Boolean {
      return this.containerData.get(4) == 1
   }

   public fun setActivated(flag: Boolean) {
      this.containerData.set(4, if (flag) 1 else 0)
   }

   public companion object {
      public const val CONTAINER_SIZE: Int = 6
      public const val SLOT_FUEL: Int = 0
      public const val SLOT_INPUT: Int = 1
      public const val SLOT_INPUT_BASE: Int = 2
      public const val SLOT_INPUT_DYE: Int = 3
      public const val SLOT_SPECIAL: Int = 4
      public const val SLOT_OUTPUT: Int = 5
   }

   private class FuelSlot(container: Container, slot: Int, x: Int, y: Int) : Slot(container, slot, x, y) {
      public open fun mayPlace(pStack: ItemStack): Boolean {
         return pStack.is(ModTags.Items.RESEARCH_FUEL)
      }
   }

   private class ResultSlot(container: Container, slot: Int, x: Int, y: Int) : Slot(container, slot, x, y) {
      public open fun mayPlace(pStack: ItemStack): Boolean {
         return false
      }
   }
}
