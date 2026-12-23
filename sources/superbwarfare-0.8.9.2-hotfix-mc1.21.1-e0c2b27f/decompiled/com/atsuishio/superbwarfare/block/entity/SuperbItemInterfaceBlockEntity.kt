package com.atsuishio.superbwarfare.block.entity

import com.atsuishio.superbwarfare.block.SuperbItemInterfaceBlock
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.inventory.menu.SuperbItemInterfaceMenu
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import javax.annotation.ParametersAreNonnullByDefault
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.NonNullList
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.Container
import net.minecraft.world.ContainerHelper
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.AABB
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler
import net.neoforged.neoforge.items.IItemHandler

public open class SuperbItemInterfaceBlockEntity(type: BlockEntityType<*>, pPos: BlockPos, pBlockState: BlockState) : BaseContainerBlockEntity(
      type, pPos, pBlockState
   ) {
   private final var items: NonNullList<ItemStack>
   private final var cooldownTime: Int

   init {
      val var10001: NonNullList = NonNullList.withSize(5, ItemStack.EMPTY)
      this.items = var10001
      this.cooldownTime = -1
   }

   public constructor(pPos: BlockPos, pBlockState: BlockState)  {
      val var10001: Any = ModBlockEntities.SUPERB_ITEM_INTERFACE.get()
      this(var10001 as BlockEntityType<*>, pPos, pBlockState)
   }

   protected open val isCreative: Boolean
      protected open get() {
         return false
      }


   @ParametersAreNonnullByDefault
   protected open fun loadAdditional(tag: CompoundTag, registries: Provider) {
      super.loadAdditional(tag, registries)
      val var10001: NonNullList = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY)
      this.items = var10001
      ContainerHelper.loadAllItems(tag, this.items, registries)
      this.cooldownTime = tag.getInt("TransferCooldown")
   }

   @ParametersAreNonnullByDefault
   protected open fun saveAdditional(tag: CompoundTag, registries: Provider) {
      super.saveAdditional(tag, registries)
      ContainerHelper.saveAllItems(tag, this.items, registries)
      tag.putInt("TransferCooldown", this.cooldownTime)
   }

   protected open fun getDefaultName(): Component {
      val var10000: MutableComponent = Component.translatable("container.superbwarfare.superb_item_interface")
      return var10000 as Component
   }

   protected open fun getItems(): NonNullList<ItemStack> {
      return this.items
   }

   protected open fun setItems(items: NonNullList<ItemStack>) {
      this.items = items
   }

   protected open fun createMenu(pContainerId: Int, pInventory: Inventory): AbstractContainerMenu {
      return SuperbItemInterfaceMenu(pContainerId, pInventory, this as Container)
   }

   public open fun getContainerSize(): Int {
      return this.items.size()
   }

   public open fun isEmpty(): Boolean {
      return this.items.stream().allMatch({ p0: Any ->
         `$tmp0`(p0)
      })
   }

   public open fun getItem(pSlot: Int): ItemStack {
      val var10000: Any = this.items.get(pSlot)
      return var10000 as ItemStack
   }

   public open fun removeItem(pSlot: Int, pAmount: Int): ItemStack {
      val var10000: ItemStack = ContainerHelper.removeItem(this.items as java.util.List, pSlot, pAmount)
      return var10000
   }

   public open fun removeItemNoUpdate(pSlot: Int): ItemStack {
      val var10000: ItemStack = ContainerHelper.takeItem(this.items as java.util.List, pSlot)
      return var10000
   }

   public open fun setItem(pSlot: Int, pStack: ItemStack) {
      this.items.set(pSlot, pStack)
      if (pStack.getCount() > this.getMaxStackSize()) {
         pStack.setCount(this.getMaxStackSize())
      }
   }

   public open fun stillValid(pPlayer: Player): Boolean {
      return Container.stillValidBlockEntity(this as BlockEntity, pPlayer)
   }

   public open fun clearContent() {
      this.items.clear()
   }

   public fun setCooldown(pCooldownTime: Int) {
      this.cooldownTime = pCooldownTime
   }

   private final val isOnCooldown: Boolean
      private final get() {
         return this.cooldownTime > 0
      }


   public companion object {
      public const val TRANSFER_COOLDOWN: Int = 20
      public const val CONTAINER_SIZE: Int = 5

      public fun serverTick(level: Level, pos: BlockPos, state: BlockState, blockEntity: SuperbItemInterfaceBlockEntity) {
         blockEntity.cooldownTime = blockEntity.cooldownTime + -1
         blockEntity.cooldownTime
         if (!blockEntity.isOnCooldown) {
            blockEntity.setCooldown(20)
            if (!blockEntity.isEmpty()) {
               if (state.getValue(SuperbItemInterfaceBlock.ENABLED as Property) as java.lang.Boolean) {
                  val facing: Direction = state.getValue(SuperbItemInterfaceBlock.FACING as Property) as Direction
                  val x: Int = pos.getX() + facing.getStepX()
                  val y: Int = pos.getY() + facing.getStepY()
                  val z: Int = pos.getZ() + facing.getStepZ()
                  val list: java.util.List = level.getEntities(
                     null, AABB((double)x - 0.5, (double)y - 0.5, (double)z - 0.5, (double)x + 0.5, (double)y + 0.5, (double)z + 0.5), { p0: Any ->
                        `$tmp0`(p0)
                     }
                  )
                  if (!list.isEmpty()) {
                     val target: Entity = list.get(level.random.nextInt(list.size())) as Entity
                     var i: Int = 0

                     for (var12 in (blockEntity.items as java.util.Collection).size()..i) {
                        var var10000: Any = blockEntity.items.get(i)
                        val stack: ItemStack = var10000 as ItemStack
                        if (!(var10000 as ItemStack).isEmpty()) {
                           val originalStack: ItemStack = stack.copy()
                           var10000 = target.getCapability(ItemHandler.ENTITY)
                           if (var10000 == null) {
                              throw IllegalStateException("Required value was null.".toString())
                           }

                           val itemHandler: IItemHandler = var10000 as IItemHandler
                           var totalInserted: Int = 0
                           var ii: Int = 0

                           for (var18 in itemHandler.getSlots()..ii) {
                              // $VF: Unable to resugar Kotlin loop from Java for loop
                              inserted = stack.getCount()
                              while (true) {
                                 if (inserted > 0) break
                                 val insertedStack: ItemStack = itemHandler.insertItem(ii, stack.copyWithCount(inserted), true)
                                 if (insertedStack.getCount() != inserted) {
                                    break
                                 }

                                 if (!MinecraftUtil.isSameItemStack(insertedStack, stack)) {
                                    break
                                 }

                                 inserted--
                              }

                              if (inserted > 0) {
                                 itemHandler.insertItem(ii, stack.copyWithCount(inserted), false)
                                 stack.shrink(inserted)
                                 totalInserted += inserted
                              }
                           }

                           if (!blockEntity.isCreative) {
                              blockEntity.items.set(i, stack)
                              blockEntity.setChanged()
                           } else {
                              blockEntity.items.set(i, originalStack)
                           }

                           if (totalInserted > 0) {
                              break
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
