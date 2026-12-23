package com.atsuishio.superbwarfare.inventory.menu

import com.atsuishio.superbwarfare.init.ModBlocks
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModMenuTypes
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem
import com.atsuishio.superbwarfare.network.dataslot.ContainerEnergyData
import com.atsuishio.superbwarfare.network.dataslot.SimpleEnergyData
import java.util.Optional
import net.minecraft.core.BlockPos
import net.minecraft.world.Container
import net.minecraft.world.SimpleContainer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block

public open class FuMO25Menu(pContainerId: Int, inventory: Inventory, container: Container, access: ContainerLevelAccess, containerData: ContainerEnergyData) : EnergyMenu(
      ModMenuTypes.FUMO_25_MENU.get() as MenuType<*>, pContainerId, containerData
   ) {
   protected final val container: Container
   protected final val access: ContainerLevelAccess
   protected final val containerData: ContainerEnergyData
   private final var posX: Int = Integer.MIN_VALUE
   private final var posY: Int = Integer.MIN_VALUE
   private final var posZ: Int = Integer.MIN_VALUE

   init {
      AbstractContainerMenu.checkContainerSize(container, 1)
      this.container = container
      this.access = access
      this.containerData = containerData
      this.addSlot(FuMO25Menu.ParaSlot(container, 0, 278, 60))

      repeat(2) { k ->
         repeat(8) { j ->
            this.addSlot(Slot(inventory as Container, j + k * 9 + 9, 8 + j * 18 + 164, 84 + k * 18 + 0))
         }
      }

      repeat(8) { var8 ->
         this.addSlot(Slot(inventory as Container, var8, 8 + var8 * 18 + 164, 142))
      }
   }

   public constructor(pContainerId: Int, pPlayerInventory: Inventory)  {
      val var10003: Container = SimpleContainer(1) as Container
      val var10004: ContainerLevelAccess = ContainerLevelAccess.NULL
      this(pContainerId, pPlayerInventory, var10003, var10004, SimpleEnergyData(5))
   }

   public constructor(pContainerId: Int, pPlayerInventory: Inventory, access: ContainerLevelAccess, containerData: ContainerEnergyData) : this(
         pContainerId, pPlayerInventory, SimpleContainer(1) as Container, access, containerData
      )
   public fun setPos(x: Int, y: Int, z: Int) {
      this.posX = x
      this.posY = y
      this.posZ = z
   }

   public fun resetPos() {
      this.posX = Integer.MIN_VALUE
      this.posY = Integer.MIN_VALUE
      this.posZ = Integer.MIN_VALUE
   }

   public fun setPosToParameters() {
      if (this.posX != Integer.MIN_VALUE && this.posY != Integer.MIN_VALUE) {
         val stack: ItemStack = this.container.getItem(0)
         if (stack.isEmpty()) {
            return
         }

         val parameters: FiringParametersItem.Parameters = firingParameters
         firingParameters = stack
         this.resetPos()
         this.container.setChanged()
      }
   }

   public fun setTargetToLaserTower() {
   }

   public final val currentPos: BlockPos?
      public final get() {
         return if (this.posX != Integer.MIN_VALUE && this.posY != Integer.MIN_VALUE && this.posZ != Integer.MIN_VALUE)
            BlockPos(this.posX, this.posY, this.posZ)
            else
            null
         }


   public final val selfPos: Optional<BlockPos>
      public final get() {
         val var10000: Optional = this.access.evaluate({ var0: Level, pos: BlockPos ->
            pos
         })
         return var10000
      }


   public open fun quickMoveStack(pPlayer: Player, pIndex: Int): ItemStack {
      var itemstack: ItemStack = ItemStack.EMPTY
      val var10000: Any = this.slots.get(pIndex)
      val slot: Slot = var10000 as Slot
      if ((var10000 as Slot).hasItem()) {
         val stack: ItemStack = slot.getItem()
         itemstack = stack.copy()
         if (pIndex != 0) {
            if (!this.moveItemStackTo(stack, 0, 1, false)) {
               val var9: ItemStack = ItemStack.EMPTY
               return var9
            }

            if (1 <= pIndex && pIndex < 28) {
               if (!this.moveItemStackTo(stack, 28, 37, false)) {
                  val var7: ItemStack = ItemStack.EMPTY
                  return var7
               }
            } else if (28 <= pIndex && pIndex < 37 && !this.moveItemStackTo(stack, 1, 28, false)) {
               val var8: ItemStack = ItemStack.EMPTY
               return var8
            }
         } else if (!this.moveItemStackTo(stack, 1, 37, false)) {
            val var11: ItemStack = ItemStack.EMPTY
            return var11
         }

         if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY)
         } else {
            slot.setChanged()
         }

         if (stack.getCount() == itemstack.getCount()) {
            val var10: ItemStack = ItemStack.EMPTY
            return var10
         }

         slot.onTake(pPlayer, stack)
      }

      return itemstack
   }

   public open fun stillValid(pPlayer: Player): Boolean {
      val var10000: Any = this.access.evaluate(lambda_1@{ level: Level, pos: BlockPos ->
         if (level.getBlockState(pos).is(ModBlocks.FUMO_25.get() as Block)) {
            if (`$pPlayer`.distanceToSqr((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5) <= 64.0) {
               return@lambda_1 true
            }
         }

         return@lambda_1 false
      }, true)
      return var10000 as java.lang.Boolean
   }

   public open fun removed(pPlayer: Player) {
      super.removed(pPlayer)
      this.access.execute({ var2: Level, var3: BlockPos ->
         val para: ItemStack = `this$0`.container.getItem(0)
         if (!para.isEmpty()) {
            `$pPlayer`.getInventory().placeItemBackInInventory(para)
         }

         `this$0`.container.removeItemNoUpdate(0)
         `this$0`.resetPos()
      })
   }

   public final val energy: Long
      public final get() {
         return this.containerData.get(0)
      }


   public final var funcType: Long
      public final get() {
         return this.containerData.get(1)
      }

      public final set(type) {
         this.containerData.set(1, type)
      }


   public final val isPowered: Boolean
      public final get() {
         return this.containerData.get(2) == 1L
      }


   public companion object {
      public const val X_OFFSET: Int = 164
      public const val Y_OFFSET: Int = 0
   }

   internal class ParaSlot(pContainer: Container, pSlot: Int, pX: Int, pY: Int) : Slot(pContainer, pSlot, pX, pY) {
      public open fun mayPlace(pStack: ItemStack): Boolean {
         return pStack.is(ModItems.FIRING_PARAMETERS.get() as Item)
      }
   }
}
