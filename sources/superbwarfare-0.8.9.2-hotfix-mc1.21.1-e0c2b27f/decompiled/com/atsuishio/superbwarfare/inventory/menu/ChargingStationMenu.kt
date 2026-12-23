package com.atsuishio.superbwarfare.inventory.menu

import com.atsuishio.superbwarfare.init.ModMenuTypes
import com.atsuishio.superbwarfare.network.dataslot.ContainerEnergyData
import com.atsuishio.superbwarfare.network.dataslot.SimpleEnergyData
import net.minecraft.world.Container
import net.minecraft.world.SimpleContainer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.level.Level
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage

public open class ChargingStationMenu @JvmOverloads  public constructor(id: Int,
   inventory: Inventory,
   container: Container = SimpleContainer(2) as Container,
   containerData: ContainerEnergyData = SimpleEnergyData(4) as ContainerEnergyData
) : EnergyMenu(ModMenuTypes.CHARGING_STATION_MENU.get() as MenuType<*>, id, containerData) {
   private final val container: Container
   private final val containerData: ContainerEnergyData
   protected final val level: Level

   init {
      AbstractContainerMenu.checkContainerSize(container, 2)
      this.container = container
      this.containerData = containerData
      val var10001: Level = inventory.player.level()
      this.level = var10001
      this.addSlot(Slot(container, 0, 44, 54))
      this.addSlot(ChargingStationMenu.ChargingSlot(container, 1, 116, 54))

      repeat(2) { k ->
         repeat(8) { j ->
            this.addSlot(Slot(inventory as Container, j + k * 9 + 9, 8 + j * 18 + 0, 84 + k * 18 + 0))
         }
      }

      repeat(8) { var7 ->
         this.addSlot(Slot(inventory as Container, var7, 8 + var7 * 18 + 0, 142))
      }
   }

   public open fun quickMoveStack(pPlayer: Player, pIndex: Int): ItemStack {
      var itemstack: ItemStack = ItemStack.EMPTY
      val var10000: Any = this.slots.get(pIndex)
      val slot: Slot = var10000 as Slot
      if ((var10000 as Slot).hasItem()) {
         val itemstack1: ItemStack = slot.getItem()
         itemstack = itemstack1.copy()
         if (pIndex == 1) {
            if (!this.moveItemStackTo(itemstack1, 2, 38, true)) {
               val var14: ItemStack = ItemStack.EMPTY
               return var14
            }
         } else if (pIndex != 0) {
            if (itemstack1.getCapability(EnergyStorage.ITEM) as IEnergyStorage != null) {
               if (!this.moveItemStackTo(itemstack1, 1, 2, true)) {
                  val var12: ItemStack = ItemStack.EMPTY
                  return var12
               }
            } else if (itemstack1.getBurnTime(RecipeType.SMELTING) <= 0 && itemstack1.getFoodProperties(null) == null) {
               if (2 <= pIndex && pIndex < 29) {
                  if (!this.moveItemStackTo(itemstack1, 29, 38, false)) {
                     val var10: ItemStack = ItemStack.EMPTY
                     return var10
                  }
               } else if (29 <= pIndex && pIndex < 38 && !this.moveItemStackTo(itemstack1, 2, 29, false)) {
                  val var11: ItemStack = ItemStack.EMPTY
                  return var11
               }
            } else if (!this.moveItemStackTo(itemstack1, 0, 1, false)) {
               val var9: ItemStack = ItemStack.EMPTY
               return var9
            }
         } else if (!this.moveItemStackTo(itemstack1, 2, 38, false)) {
            val var8: ItemStack = ItemStack.EMPTY
            return var8
         }

         if (itemstack1.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY)
         } else {
            slot.setChanged()
         }

         if (itemstack1.getCount() == itemstack.getCount()) {
            val var13: ItemStack = ItemStack.EMPTY
            return var13
         }

         slot.onTake(pPlayer, itemstack1)
      }

      return itemstack
   }

   public open fun stillValid(pPlayer: Player): Boolean {
      return this.container.stillValid(pPlayer)
   }

   public final val fuelTick: Long
      public final get() {
         return this.containerData.get(0)
      }


   public final val maxFuelTick: Long
      public final get() {
         return this.containerData.get(1)
      }


   public final val energy: Long
      public final get() {
         return this.containerData.get(2)
      }


   public fun showRange(): Boolean {
      return this.containerData.get(3) == 1L
   }

   public fun setShowRange(showRange: Boolean) {
      this.containerData.set(3, if (showRange) 1L else 0L)
   }

   @JvmOverloads
   open fun ChargingStationMenu(id: Int, inventory: Inventory, container: Container) {
      this(id, inventory, container, null, 8, null)
   }

   @JvmOverloads
   open fun ChargingStationMenu(id: Int, inventory: Inventory) {
      this(id, inventory, null, null, 12, null)
   }

   internal class ChargingSlot(pContainer: Container, pSlot: Int, pX: Int, pY: Int) : Slot(pContainer, pSlot, pX, pY)

   public companion object {
      public const val X_OFFSET: Int = 0
      public const val Y_OFFSET: Int = 0
   }
}
