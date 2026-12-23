package com.atsuishio.superbwarfare.block.entity

import com.atsuishio.superbwarfare.block.BlueprintResearchTableBlock
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.init.ModRecipes
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.inventory.menu.BlueprintResearchTableMenu
import com.atsuishio.superbwarfare.recipe.ResearchingRecipe
import com.atsuishio.superbwarfare.resource.model.BlockModelReloadListener
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import java.util.Optional
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.NonNullList
import net.minecraft.core.Direction.Axis
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.Connection
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.Container
import net.minecraft.world.ContainerHelper
import net.minecraft.world.MenuProvider
import net.minecraft.world.WorldlyContainer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerData
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeHolder
import net.minecraft.world.item.crafting.RecipeInput
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BedPart
import net.minecraft.world.level.block.state.properties.Property
import net.neoforged.neoforge.items.IItemHandler
import net.neoforged.neoforge.items.ItemStackHandler
import net.neoforged.neoforge.items.wrapper.RecipeWrapper

@SourceDebugExtension(["SMAP\nBlueprintResearchTableBlockEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 BlueprintResearchTableBlockEntity.kt\ncom/atsuishio/superbwarfare/block/entity/BlueprintResearchTableBlockEntity\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,404:1\n1#2:405\n*E\n"])
public open class BlueprintResearchTableBlockEntity(pos: BlockPos, state: BlockState) : BlockEntity(
         ModBlockEntities.BLUEPRINT_RESEARCH_TABLE.get() as BlockEntityType, pos, state
      ),
   WorldlyContainer,
   MenuProvider {
   protected final val items: NonNullList<ItemStack>
   public open val modelInstance: BakedModelInstance?

   public final var tick: Int
      internal set

   public final var lastSelectedIndex: Int
      internal set

   public final var fuel: Int
      internal set

   public final var maxProcessTick: Int
      public final get() {
         return RangesKt.coerceAtLeast(this.maxProcessTick, 1)
      }

      internal set

   public final var activated: Boolean
      internal set

   public final var crafting: Boolean
      internal set

   protected final val dataAccess: ContainerData

   init {
      val var10001: NonNullList = NonNullList.withSize(6, ItemStack.EMPTY)
      this.items = var10001
      val var3: BakedBedrockModel = BlockModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var3 != null) var3.createInstance() else null
      this.maxProcessTick = 1200
      this.dataAccess = object : ContainerData {
         public open operator fun get(index: Int): Int {
            var var10000: Int
            when (index) {
               0 -> var10000 = BlueprintResearchTableBlockEntity.this.tick
               1 -> var10000 = BlueprintResearchTableBlockEntity.this.lastSelectedIndex
               2 -> var10000 = BlueprintResearchTableBlockEntity.this.fuel
               3 -> var10000 = BlueprintResearchTableBlockEntity.this.maxProcessTick
               4 -> var10000 = if (BlueprintResearchTableBlockEntity.this.activated) 1 else 0
               else -> var10000 = 0
            }

            return var10000
         }

         public open operator fun set(index: Int, value: Int) {
            when (index) {
               0 -> BlueprintResearchTableBlockEntity.this.tick = value
               1 -> BlueprintResearchTableBlockEntity.this.lastSelectedIndex = value
               2 -> BlueprintResearchTableBlockEntity.this.fuel = value
               3 -> BlueprintResearchTableBlockEntity.this.maxProcessTick = value
               4 -> BlueprintResearchTableBlockEntity.this.activated = value == 1
               else -> {}
            }
         }

         public open fun getCount(): Int {
            return 5
         }
      }
   }

   protected open fun loadAdditional(tag: CompoundTag, registries: Provider) {
      super.loadAdditional(tag, registries)
      this.tick = tag.getInt("Tick")
      this.lastSelectedIndex = tag.getInt("LastSelectedIndex")
      this.fuel = tag.getInt("Fuel")
      this.activated = tag.getBoolean("Activated")
      this.crafting = tag.getBoolean("Crafting")
      ContainerHelper.loadAllItems(tag, this.items, registries)
   }

   protected open fun saveAdditional(tag: CompoundTag, registries: Provider) {
      super.saveAdditional(tag, registries)
      tag.putInt("Tick", this.tick)
      tag.putInt("LastSelectedIndex", this.lastSelectedIndex)
      tag.putInt("Fuel", this.fuel)
      tag.putBoolean("Activated", this.activated)
      tag.putBoolean("Crafting", this.crafting)
      ContainerHelper.saveAllItems(tag, this.items, registries)
   }

   private fun getBlockRelativeDirection(absoluteSide: Direction): Direction {
      if (absoluteSide.getAxis() === Axis.Y) {
         return absoluteSide
      } else {
         val facing: Direction = this.getBlockState().getValue(BlueprintResearchTableBlock.FACING as Property) as Direction
var result: Direction = absoluteSide
         when (if (facing == null) -1 else BlueprintResearchTableBlockEntity.WhenMappings.$EnumSwitchMapping$0[facing.ordinal()]) {
            1 -> {
               val var5: Direction = absoluteSide.getCounterClockWise()
               result = var5
            }
            2 -> {
               val var4: Direction = absoluteSide.getOpposite()
               result = var4
            }
            3 -> {
               val var10000: Direction = absoluteSide.getClockWise()
               result = var10000
            }
            else -> {}
         }

         return result
      }
   }

   public open fun getSlotsForFace(side: Direction): IntArray {
      if (this.getBlockState().getValue(BlueprintResearchTableBlock.PART as Property) === BedPart.HEAD) {
         return IntArray(0)
      } else {
         var var10000: IntArray
         when (BlueprintResearchTableBlockEntity.WhenMappings.$EnumSwitchMapping$0[this.getBlockRelativeDirection(side).ordinal()]) {
            1 -> var10000 = intArrayOf(1)
            2 -> var10000 = intArrayOf(2)
            3 -> var10000 = intArrayOf(3)
            4 -> var10000 = intArrayOf(5)
            else -> var10000 = intArrayOf(0)
         }

         return var10000
      }
   }

   public open fun canPlaceItemThroughFace(index: Int, stack: ItemStack, side: Direction?): Boolean {
      if (this.getBlockState().getValue(BlueprintResearchTableBlock.PART as Property) === BedPart.HEAD) {
         return false
      } else if (side == null) {
         return false
      } else {
         var var10000: Boolean
         when (BlueprintResearchTableBlockEntity.WhenMappings.$EnumSwitchMapping$0[this.getBlockRelativeDirection(side).ordinal()]) {
            1 -> var10000 = index == 1
            2 -> var10000 = index == 2
            3 -> var10000 = index == 3
            4 -> var10000 = index == 5
            else -> var10000 = index == 0
         }

         return var10000
      }
   }

   public open fun canTakeItemThroughFace(pIndex: Int, pStack: ItemStack, pDirection: Direction): Boolean {
      return this.getBlockState().getValue(BlueprintResearchTableBlock.PART as Property) != BedPart.HEAD && pIndex == 5 && pDirection === Direction.DOWN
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

      if (pSlot != 0 && pSlot != 5 && !flag) {
         this.setChanged()
         this.resetProgress()
      }
   }

   public open fun stillValid(pPlayer: Player): Boolean {
      return Container.stillValidBlockEntity(this, pPlayer)
   }

   public open fun clearContent() {
      this.items.clear()
   }

   public open fun getDisplayName(): Component {
      val var10000: MutableComponent = Component.translatable("container.superbwarfare.blueprint_research_table")
      return var10000 as Component
   }

   public open fun createMenu(pContainerId: Int, pPlayerInventory: Inventory, pPlayer: Player): AbstractContainerMenu {
      return BlueprintResearchTableMenu(pContainerId, pPlayerInventory, this as Container, this.dataAccess)
   }

   private fun getCurrentRecipe(): Optional<RecipeHolder<ResearchingRecipe>> {
      if (this.level == null) {
         val var10000: Optional = Optional.empty()
         return var10000
      } else {
         val level: Level = this.level
         val inventory: ItemStackHandler = ItemStackHandler(4)
         inventory.setStackInSlot(0, this.items.get(1) as ItemStack)
         inventory.setStackInSlot(1, this.items.get(2) as ItemStack)
         inventory.setStackInSlot(2, this.items.get(3) as ItemStack)
         inventory.setStackInSlot(3, this.items.get(4) as ItemStack)
         val recipe: Optional = level.getRecipeManager()
            .getRecipeFor(ModRecipes.RESEARCHING_TYPE.get() as RecipeType, RecipeWrapper(inventory as IItemHandler) as RecipeInput, level)
            return recipe
      }
   }

   private fun hasRecipe(): Boolean {
      if (this.level == null) {
         return false
      } else {
         val recipe: Optional = this.getCurrentRecipe()
         if (recipe.isEmpty()) {
            return false
         } else {
            val var10000: Any = recipe.get()
            val var5: ResearchingRecipe = (var10000 as RecipeHolder).value() as ResearchingRecipe
            if (var5 == null) {
               return false
            } else if (var5.result.isRandom() && !(this.items.get(5) as ItemStack).isEmpty()) {
               return false
            } else {
               val result: ItemStack = var5.result.getResult()
               if (this.canInsertAmountIntoOutputSlot(result.getCount())) {
                  val var10001: Item = result.getItem()
                  if (this.canInsertItemIntoOutputSlot(var10001)) {
                     return true
                  }
               }

               return false
            }
         }
      }
   }

   private fun canInsertItemIntoOutputSlot(item: Item): Boolean {
      return (this.items.get(5) as ItemStack).isEmpty() || (this.items.get(5) as ItemStack).is(item)
   }

   private fun canInsertAmountIntoOutputSlot(count: Int): Boolean {
      val var10000: Any = this.items.get(5)
      return (var10000 as ItemStack).getCount() + count <= (if ((var10000 as ItemStack).isEmpty()) 64 else (var10000 as ItemStack).getMaxStackSize())
   }

   private fun craftItem() {
      val recipe: Optional = this.getCurrentRecipe()
      if (!recipe.isEmpty()) {
         val var10000: Any = recipe.get()
         val var10: ResearchingRecipe = (var10000 as RecipeHolder).value() as ResearchingRecipe
         if (var10 != null) {
            val result: ResearchingRecipe.Result = var10.result
            val item: ItemStack = if (var10.selectable)
               result.getItemByIndex(this.lastSelectedIndex)
               else
               (if (result.isRandom()) result.rollItem() else result.getResult())
               var var11: Any = this.items.get(1)
            (var11 as ItemStack).shrink(1)
            var11 = this.items.get(2)
            (var11 as ItemStack).shrink(1)
            var11 = this.items.get(3)
            (var11 as ItemStack).shrink(1)
            var11 = this.items.get(5)
            this.items.set(5, ItemStack(item.getItem() as ItemLike, (var11 as ItemStack).getCount() + result.count))
         }
      }
   }

   public fun resetProgress() {
      this.tick = 0
      this.maxProcessTick = 100
      this.activated = false
      this.crafting = false
      this.setChanged()
   }

   public fun sync() {
      if (this.level != null) {
         val level: Level = this.level
         if (!this.level.isClientSide) {
            this.setChanged()
            level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3)
         }
      }
   }

   public open fun getUpdateTag(registries: Provider): CompoundTag {
      val tag: CompoundTag = CompoundTag()
      this.saveAdditional(tag, registries)
      return tag
   }

   public open fun getUpdatePacket(): Packet<ClientGamePacketListener> {
      val var10000: ClientboundBlockEntityDataPacket = ClientboundBlockEntityDataPacket.create(this)
      return var10000 as Packet<ClientGamePacketListener>
   }

   public open fun handleUpdateTag(tag: CompoundTag, lookupProvider: Provider) {
      this.loadAdditional(tag, lookupProvider)
   }

   public open fun onDataPacket(net: Connection, pkt: ClientboundBlockEntityDataPacket, lookupProvider: Provider) {
      val var10001: CompoundTag = pkt.getTag()
      this.handleUpdateTag(var10001, lookupProvider)
   }

   @JvmStatic
   fun {
      val var10000: Any = MiscConfig.BLUEPRINT_RESEARCH_TABLE_MAX_FUEL.get()
      MAX_FUEL = (var10000 as java.lang.Number).intValue()
   }

   public companion object {
      public final val MODEL: ResourceLocation
      public const val SLOT_FUEL: Int = 0
      public const val SLOT_INPUT: Int = 1
      public const val SLOT_BASE: Int = 2
      public const val SLOT_ADDITION: Int = 3
      public const val SLOT_SPECIAL: Int = 4
      public const val SLOT_OUTPUT: Int = 5
      public const val MAX_DATA_COUNT: Int = 5
      public const val DEFAULT_TIME: Int = 1200

      @JvmField
      public final val MAX_FUEL: Int

      public fun serverTick(level: Level, pos: BlockPos, state: BlockState, entity: BlueprintResearchTableBlockEntity) {
         if (entity.fuel < BlueprintResearchTableBlockEntity.MAX_FUEL) {
            val recipe: ItemStack = entity.getItem(0)
            if (!recipe.isEmpty() && recipe.is(ModTags.Items.RESEARCH_FUEL)) {
               recipe.shrink(1)
               entity.fuel = entity.fuel + 1
               entity.setChanged()
            }
         }

         if (entity.fuel > 0 && entity.hasRecipe()) {
            if (state.getValue(BlueprintResearchTableBlock.ENABLED as Property) as java.lang.Boolean) {
               entity.activated = true
            }

            if (!entity.activated) {
               return
            }

            val var7: Optional = entity.getCurrentRecipe()
            if (var7.isEmpty()) {
               entity.activated = false
               return
            }

            if (!entity.crafting) {
               entity.crafting = true
            }

            entity.maxProcessTick = ((var7.get() as RecipeHolder).value() as ResearchingRecipe).time
            if (entity.tick < entity.maxProcessTick) {
               entity.tick = entity.tick + 1
            } else {
               entity.craftItem()
               entity.resetProgress()
               entity.fuel = entity.fuel + -1
               entity.setChanged()
            }

            entity.sync()
         } else {
            if (entity.activated) {
               entity.activated = false
               entity.lastSelectedIndex = 0
               entity.setChanged()
            }

            if (entity.maxProcessTick != 1200) {
               entity.lastSelectedIndex = 0
               entity.resetProgress()
            }
         }
      }
   }
}
