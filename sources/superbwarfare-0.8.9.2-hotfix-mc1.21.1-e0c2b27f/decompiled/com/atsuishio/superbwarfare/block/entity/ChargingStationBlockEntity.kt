package com.atsuishio.superbwarfare.block.entity

import com.atsuishio.superbwarfare.block.ChargingStationBlock
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.init.ModDataComponents
import com.atsuishio.superbwarfare.inventory.menu.ChargingStationMenu
import com.atsuishio.superbwarfare.network.dataslot.ContainerEnergyData
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import java.util.function.Supplier
import javax.annotation.ParametersAreNonnullByDefault
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.NonNullList
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.component.DataComponents
import net.minecraft.core.component.DataComponentMap.Builder
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.IntTag
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.world.Container
import net.minecraft.world.ContainerHelper
import net.minecraft.world.MenuProvider
import net.minecraft.world.WorldlyContainer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.food.FoodProperties
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.AABB
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage

@SourceDebugExtension(["SMAP\nChargingStationBlockEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ChargingStationBlockEntity.kt\ncom/atsuishio/superbwarfare/block/entity/ChargingStationBlockEntity\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,415:1\n1869#2,2:416\n*S KotlinDebug\n*F\n+ 1 ChargingStationBlockEntity.kt\ncom/atsuishio/superbwarfare/block/entity/ChargingStationBlockEntity\n*L\n111#1:416,2\n*E\n"])
public open class ChargingStationBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(
         ModBlockEntities.CHARGING_STATION.get() as BlockEntityType, pos, state
      ),
   WorldlyContainer,
   MenuProvider {
   protected final var items: NonNullList<ItemStack>
      internal set

   public final var fuelTick: Int
      internal set

   public final var maxFuelTick: Int
      internal set

   public final var showRange: Boolean
      internal set

   protected final val dataAccess: ContainerEnergyData
   private final val energyStorage: IEnergyStorage

   init {
      val var10001: NonNullList = NonNullList.withSize(2, ItemStack.EMPTY)
      this.items = var10001
      this.maxFuelTick = DEFAULT_FUEL_TIME
      this.dataAccess = object : ContainerEnergyData {
         public override operator fun get(index: Int): Long {
            var var10000: Int
            when (index) {
               0 -> var10000 = ChargingStationBlockEntity.this.fuelTick
               1 -> var10000 = ChargingStationBlockEntity.this.maxFuelTick
               2 -> {
                  val var4: Level = ChargingStationBlockEntity.this.level
                  if (var4 == null) {
                     return 0L
                  }

                  val cap: IEnergyStorage = var4.getCapability(EnergyStorage.BLOCK, ChargingStationBlockEntity.this.getBlockPos(), null) as IEnergyStorage
                  if (cap == null) {
                     return 0L
                  }

                  var10000 = cap.getEnergyStored()
                  break
               }
               3 -> var10000 = if (ChargingStationBlockEntity.this.showRange) 1 else 0
               else -> var10000 = 0
            }

            return var10000
         }

         public override operator fun set(index: Int, value: Long) {
            when (index) {
               0 -> ChargingStationBlockEntity.this.fuelTick = (int)value
               1 -> ChargingStationBlockEntity.this.maxFuelTick = (int)value
               2 -> {
                  val var10000: Level = ChargingStationBlockEntity.this.level
                  if (var10000 == null) {
                     return
                  }

                  val cap: IEnergyStorage = var10000.getCapability(EnergyStorage.BLOCK, ChargingStationBlockEntity.this.getBlockPos(), null) as IEnergyStorage
                  if (cap == null) {
                     return
                  }

                  cap.receiveEnergy((int)value, false)
                  break
               }
               3 -> ChargingStationBlockEntity.this.showRange = value == 1L
               else -> {}
            }
         }

         public override fun getCount(): Int {
            return 4
         }
      }
      this.energyStorage = net.neoforged.neoforge.energy.EnergyStorage(MAX_ENERGY) as IEnergyStorage
   }

   private fun chargeEntity(handler: IEnergyStorage) {
      if (this.level != null) {
         val level: Level = this.level
         if (this.level.getGameTime() % 20 == 0L) {
            val var10000: java.util.List = level.getEntitiesOfClass(Entity.class, AABB(this.getBlockPos()).inflate((double)CHARGE_RADIUS))

            for (`element$iv` in var10000) {
               val cap: IEnergyStorage = if (`element$iv` as Entity != null)
                  (`element$iv` as Entity).getCapability(EnergyStorage.ENTITY, null) as IEnergyStorage
                  else
                  null
                  if (cap != null && cap.canReceive()) {
                  handler.extractEnergy(cap.receiveEnergy(Math.min(handler.getEnergyStored(), CHARGE_OTHER_SPEED * 20), false), false)
               }
            }

            this.setChanged()
         }
      }
   }

   private fun chargeItemStack(handler: IEnergyStorage) {
      val stack: ItemStack = this.getItem(1)
      if (!stack.isEmpty()) {
         val consumer: IEnergyStorage = stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
         if (consumer != null && consumer.getEnergyStored() < consumer.getMaxEnergyStored()) {
            handler.extractEnergy(
               Math.min(consumer.receiveEnergy(Math.min(CHARGE_OTHER_SPEED, handler.getEnergyStored()), false), handler.getEnergyStored()), false
            )
         }

         this.setChanged()
      }
   }

   private fun chargeBlock(handler: IEnergyStorage) {
      if (this.level != null) {
         val level: Level = this.level

         for (direction in ChargingStationBlockEntity.EntriesMappings.entries$0) {
            val var10000: BlockEntity = level.getBlockEntity(this.getBlockPos().relative(direction))
            if (var10000 != null) {
               val energy: IEnergyStorage = level.getCapability(EnergyStorage.BLOCK, var10000.getBlockPos(), direction) as IEnergyStorage
               if (energy != null && var10000 !is ChargingStationBlockEntity && energy.canReceive() && energy.getEnergyStored() < energy.getMaxEnergyStored()) {
                  handler.extractEnergy(energy.receiveEnergy(Math.min(handler.getEnergyStored(), CHARGE_OTHER_SPEED), false), false)
                  var10000.setChanged()
                  this.setChanged()
               }
            }
         }
      }
   }

   protected open fun applyImplicitComponents(componentInput: DataComponentInput) {
      super.applyImplicitComponents(componentInput)
      val level: Level = this.level
      if (this.level != null) {
         val var10000: IEnergyStorage = this.energyStorage
         val var3: net.neoforged.neoforge.energy.EnergyStorage = var10000 as net.neoforged.neoforge.energy.EnergyStorage
         val var10001: Provider = level.registryAccess() as Provider
         val var10002: Any = componentInput.getOrDefault(ModDataComponents.ENERGY as Supplier, 0)
         var3.deserializeNBT(var10001, IntTag.valueOf((var10002 as java.lang.Number).intValue()) as Tag)
      }
   }

   protected open fun collectImplicitComponents(components: Builder) {
      super.collectImplicitComponents(components)
      components.set(ModDataComponents.ENERGY as Supplier, this.energyStorage.getEnergyStored())
   }

   protected open fun loadAdditional(tag: CompoundTag, registries: Provider) {
      super.loadAdditional(tag, registries)
      if (tag.contains("Energy")) {
         val energy: Tag = tag.get("Energy")
         if (energy is IntTag) {
            val var10000: IEnergyStorage = this.energyStorage
            (var10000 as net.neoforged.neoforge.energy.EnergyStorage).deserializeNBT(registries, energy)
         }
      }

      this.fuelTick = tag.getInt("FuelTick")
      this.maxFuelTick = tag.getInt("MaxFuelTick")
      this.showRange = tag.getBoolean("ShowRange")
      val var10001: NonNullList = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY)
      this.items = var10001
      ContainerHelper.loadAllItems(tag, this.items, registries)
   }

   protected open fun saveAdditional(tag: CompoundTag, registries: Provider) {
      super.saveAdditional(tag, registries)
      tag.putInt("Energy", this.energyStorage.getEnergyStored())
      tag.putInt("FuelTick", this.fuelTick)
      tag.putInt("MaxFuelTick", this.maxFuelTick)
      tag.putBoolean("ShowRange", this.showRange)
      ContainerHelper.saveAllItems(tag, this.items, registries)
   }

   public open fun getSlotsForFace(pSide: Direction): IntArray {
      return intArrayOf(0)
   }

   public open fun canPlaceItemThroughFace(pIndex: Int, pItemStack: ItemStack, pDirection: Direction?): Boolean {
      return pIndex == 0
   }

   public open fun canTakeItemThroughFace(pIndex: Int, pStack: ItemStack, pDirection: Direction): Boolean {
      return false
   }

   public open fun getContainerSize(): Int {
      return this.items.size()
   }

   public open fun isEmpty(): Boolean {
      val var10000: java.util.Iterator = this.items.iterator()
      val var1: java.util.Iterator = var10000

      while (var1.hasNext()) {
         if (!(var1.next() as ItemStack).isEmpty()) {
            return false
         }
      }

      return true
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
      val var10000: Any = this.items.get(pSlot)
      val flag: Boolean = !pStack.isEmpty() && MinecraftUtil.isSameItemStack(var10000 as ItemStack, pStack)
      this.items.set(pSlot, pStack)
      if (pStack.getCount() > this.getMaxStackSize()) {
         pStack.setCount(this.getMaxStackSize())
      }

      if (pSlot == 0 && !flag) {
         this.setChanged()
      }
   }

   public open fun stillValid(pPlayer: Player): Boolean {
      return Container.stillValidBlockEntity(this, pPlayer)
   }

   public open fun clearContent() {
      this.items.clear()
   }

   public open fun getDisplayName(): Component {
      val var10000: MutableComponent = Component.translatable("container.superbwarfare.charging_station")
      return var10000 as Component
   }

   public open fun createMenu(pContainerId: Int, pPlayerInventory: Inventory, pPlayer: Player): AbstractContainerMenu? {
      return ChargingStationMenu(pContainerId, pPlayerInventory, this as Container, this.dataAccess)
   }

   public open fun getUpdatePacket(): ClientboundBlockEntityDataPacket? {
      return ClientboundBlockEntityDataPacket.create(this)
   }

   public open fun getUpdateTag(registries: Provider): CompoundTag {
      val compoundtag: CompoundTag = CompoundTag()
      ContainerHelper.saveAllItems(compoundtag, this.items, registries)
      compoundtag.putBoolean("ShowRange", this.showRange)
      return compoundtag
   }

   @ParametersAreNonnullByDefault
   public open fun saveToItem(stack: ItemStack, registries: Provider) {
      val tag: CompoundTag = CompoundTag()
      if (this.level != null) {
         val var10002: IEnergyStorage = this.energyStorage
         tag.put("Energy", (var10002 as net.neoforged.neoforge.energy.EnergyStorage).serializeNBT(registries))
      }

      BlockItem.setBlockEntityData(stack, this.getType(), tag)
   }

   public fun getEnergyStorage(side: Direction?): IEnergyStorage {
      return this.energyStorage
   }

   @JvmStatic
   fun {
      var var10000: Any = MiscConfig.CHARGING_STATION_MAX_ENERGY.get()
      MAX_ENERGY = (var10000 as java.lang.Number).intValue()
      var10000 = MiscConfig.CHARGING_STATION_DEFAULT_FUEL_TIME.get()
      DEFAULT_FUEL_TIME = (var10000 as java.lang.Number).intValue()
      var10000 = MiscConfig.CHARGING_STATION_GENERATE_SPEED.get()
      CHARGE_SPEED = (var10000 as java.lang.Number).intValue()
      var10000 = MiscConfig.CHARGING_STATION_TRANSFER_SPEED.get()
      CHARGE_OTHER_SPEED = (var10000 as java.lang.Number).intValue()
      var10000 = MiscConfig.CHARGING_STATION_CHARGE_RADIUS.get()
      CHARGE_RADIUS = (var10000 as java.lang.Number).intValue()
   }

   public companion object {
      protected const val SLOT_FUEL: Int = 0
      protected const val SLOT_CHARGE: Int = 1
      public const val MAX_DATA_COUNT: Int = 4

      @JvmField
      public final val MAX_ENERGY: Int

      @JvmField
      public final val DEFAULT_FUEL_TIME: Int

      @JvmField
      public final val CHARGE_SPEED: Int

      @JvmField
      public final val CHARGE_OTHER_SPEED: Int

      @JvmField
      public final val CHARGE_RADIUS: Int

      public fun serverTick(pLevel: Level, pPos: BlockPos, pState: BlockState, blockEntity: ChargingStationBlockEntity) {
         if (!(blockEntity.showRange == pState.getValue(ChargingStationBlock.Companion.SHOW_RANGE as Property))) {
            pLevel.setBlockAndUpdate(pPos, pState.setValue(ChargingStationBlock.Companion.SHOW_RANGE as Property, blockEntity.showRange) as BlockState)
            BlockEntity.setChanged(pLevel, pPos, pState)
         }

         val handler: IEnergyStorage = blockEntity.getEnergyStorage(null)
         val energy: Int = handler.getEnergyStored()
         if (energy > 0) {
            blockEntity.chargeEntity(handler)
         }

         if (handler.getEnergyStored() > 0) {
            blockEntity.chargeItemStack(handler)
         }

         if (handler.getEnergyStored() > 0) {
            blockEntity.chargeBlock(handler)
         }

         if (blockEntity.fuelTick > 0) {
            blockEntity.fuelTick = blockEntity.fuelTick + -1
            if (energy < handler.getMaxEnergyStored()) {
               handler.receiveEnergy(ChargingStationBlockEntity.CHARGE_SPEED, false)
            }
         } else if (!blockEntity.getItem(0).isEmpty()) {
            if (handler.getEnergyStored() >= handler.getMaxEnergyStored()) {
               return
            }

            val var14: ItemStack = blockEntity.getItem(0)
            val burnTime: Int = var14.getBurnTime(RecipeType.SMELTING)
            val fuelEnergy: IEnergyStorage = var14.getCapability(EnergyStorage.ITEM) as IEnergyStorage
            if (fuelEnergy != null) {
               val foodComponent: Int = Math.min(ChargingStationBlockEntity.CHARGE_OTHER_SPEED, handler.getMaxEnergyStored() - handler.getEnergyStored())
               if (fuelEnergy.canExtract() && handler.canReceive()) {
                  handler.receiveEnergy(fuelEnergy.extractEnergy(foodComponent, false), false)
               }

               blockEntity.setChanged()
            } else if (burnTime > 0) {
               blockEntity.fuelTick = burnTime
               blockEntity.maxFuelTick = burnTime
               if (var14.hasCraftingRemainingItem()) {
                  if (var14.getCount() <= 1) {
                     val var10002: ItemStack = var14.getCraftingRemainingItem()
                     blockEntity.setItem(0, var10002)
                  } else {
                     val var15: ItemStack = var14.getCraftingRemainingItem().copy()
                     var15.setCount(1)
                     pLevel.addFreshEntity(ItemEntity(pLevel, (double)pPos.getX() + 0.5, (double)pPos.getY() + 0.2, (double)pPos.getZ() + 0.5, var15) as Entity)
                     var14.shrink(1)
                  }
               } else {
                  var14.shrink(1)
               }

               blockEntity.setChanged()
            } else if (var14.get(DataComponents.FOOD) != null) {
               val var10000: FoodProperties = var14.get(DataComponents.FOOD) as FoodProperties
               if (var10000 == null) {
                  return
               }

               val var17: Int = var10000.nutrition()
               var tick: Int = var17 * 80 + (int)(var10000.saturation() * 2.0F * var17 * 200)
               if (var14.hasCraftingRemainingItem()) {
                  tick += 400
               }

               var14.shrink(1)
               blockEntity.fuelTick = tick
               blockEntity.maxFuelTick = tick
               blockEntity.setChanged()
            }
         }
      }
   }
}
