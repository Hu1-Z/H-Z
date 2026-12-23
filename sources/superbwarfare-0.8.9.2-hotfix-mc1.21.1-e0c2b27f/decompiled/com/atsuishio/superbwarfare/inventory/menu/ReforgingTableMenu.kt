package com.atsuishio.superbwarfare.inventory.menu

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.subdata.Perks
import com.atsuishio.superbwarfare.init.ModBlocks
import com.atsuishio.superbwarfare.init.ModMenuTypes
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.item.misc.PerkItem
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.perk.Perk.Type
import javax.annotation.ParametersAreNonnullByDefault
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.world.Container
import net.minecraft.world.SimpleContainer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.inventory.DataSlot
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nReforgingTableMenu.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ReforgingTableMenu.kt\ncom/atsuishio/superbwarfare/inventory/menu/ReforgingTableMenu\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,518:1\n1869#2,2:519\n*S KotlinDebug\n*F\n+ 1 ReforgingTableMenu.kt\ncom/atsuishio/superbwarfare/inventory/menu/ReforgingTableMenu\n*L\n256#1:519,2\n*E\n"])
public open class ReforgingTableMenu(pContainerId: Int, inventory: Inventory, container: Container, pContainerLevelAccess: ContainerLevelAccess) : AbstractContainerMenu(
      ModMenuTypes.REFORGING_TABLE_MENU.get() as MenuType, pContainerId
   ) {
   protected final val container: Container
   protected final val access: ContainerLevelAccess

   @JvmField
   @NotNull
   public final val ammoPerkLevel: DataSlot

   @JvmField
   @NotNull
   public final val funcPerkLevel: DataSlot

   @JvmField
   @NotNull
   public final val damagePerkLevel: DataSlot

   init {
      var var10001: DataSlot = DataSlot.standalone()
      this.ammoPerkLevel = var10001
      var10001 = DataSlot.standalone()
      this.funcPerkLevel = var10001
      var10001 = DataSlot.standalone()
      this.damagePerkLevel = var10001
      AbstractContainerMenu.checkContainerSize(container, 5)
      this.container = container
      this.access = pContainerLevelAccess
      this.ammoPerkLevel.set(0)
      this.funcPerkLevel.set(0)
      this.damagePerkLevel.set(0)
      this.addDataSlot(this.ammoPerkLevel)
      this.addDataSlot(this.funcPerkLevel)
      this.addDataSlot(this.damagePerkLevel)
      this.addSlot(ReforgingTableMenu.InputSlot(container, 0, 20, 22))
      this.addSlot(ReforgingTableMenu.PerkSlot(container, 1, Perk.Type.AMMO, 80, 25))
      this.addSlot(ReforgingTableMenu.PerkSlot(container, 2, Perk.Type.FUNCTIONAL, 80, 45))
      this.addSlot(ReforgingTableMenu.PerkSlot(container, 3, Perk.Type.DAMAGE, 80, 65))
      this.addSlot(ReforgingTableMenu.ResultSlot(container, 4, 142, 45))

      repeat(2) { k ->
         repeat(8) { j ->
            this.addSlot(Slot(inventory as Container, j + k * 9 + 9, 8 + j * 18 + 0, 84 + k * 18 + 11))
         }
      }

      repeat(8) { var7 ->
         this.addSlot(Slot(inventory as Container, var7, 8 + var7 * 18 + 0, 153))
      }
   }

   public constructor(pContainerId: Int, pPlayerInventory: Inventory)  {
      val var10003: Container = SimpleContainer(5) as Container
      val var10004: ContainerLevelAccess = ContainerLevelAccess.NULL
      this(pContainerId, pPlayerInventory, var10003, var10004)
   }

   public constructor(pContainerId: Int, pPlayerInventory: Inventory, access: ContainerLevelAccess) : this(
         pContainerId, pPlayerInventory, SimpleContainer(5) as Container, access
      )
   public open fun quickMoveStack(pPlayer: Player, pIndex: Int): ItemStack {
      var itemstack: ItemStack = ItemStack.EMPTY
      val var10000: Any = this.slots.get(pIndex)
      val slot: Slot = var10000 as Slot
      if ((var10000 as Slot).hasItem()) {
         val stack: ItemStack = slot.getItem()
         itemstack = stack.copy()
         if (pIndex == 0) {
            this.onTakeGun(stack)
            if (!this.moveItemStackTo(stack, 5, 41, false)) {
               val var9: ItemStack = ItemStack.EMPTY
               return var9
            }
         } else if (1 <= pIndex && pIndex < 4) {
            this.onTakePerk(stack)
            if (!this.moveItemStackTo(stack, 5, 41, false)) {
               val var10: ItemStack = ItemStack.EMPTY
               return var10
            }
         } else if (pIndex == 4) {
            if (!this.moveItemStackTo(stack, 4, 40, false)) {
               val var11: ItemStack = ItemStack.EMPTY
               return var11
            }
         } else {
            val item: Item = stack.getItem()
            if (item is GunItem) {
               if (!this.moveItemStackTo(stack, 0, 1, false)) {
                  val var12: ItemStack = ItemStack.EMPTY
                  return var12
               }
            } else if (item is PerkItem) {
               val type: Perk.Type = (item as PerkItem).perk.type
               if (type === Perk.Type.AMMO) {
                  if (!this.moveItemStackTo(stack, 1, 2, false)) {
                     val var13: ItemStack = ItemStack.EMPTY
                     return var13
                  }
               } else if (type === Perk.Type.FUNCTIONAL) {
                  if (!this.moveItemStackTo(stack, 2, 3, false)) {
                     val var14: ItemStack = ItemStack.EMPTY
                     return var14
                  }
               } else if (type === Perk.Type.DAMAGE && !this.moveItemStackTo(stack, 3, 4, false)) {
                  val var16: ItemStack = ItemStack.EMPTY
                  return var16
               }
            }
         }

         if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY)
         } else {
            slot.setChanged()
         }

         if (stack.getCount() == itemstack.getCount()) {
            val var15: ItemStack = ItemStack.EMPTY
            return var15
         }

         slot.onTake(pPlayer, stack)
      }

      return itemstack
   }

   public open fun stillValid(pPlayer: Player): Boolean {
      val var10000: Any = this.access
         .evaluate(
            { level: Level, pos: BlockPos ->
               level.getBlockState(pos).is(ModBlocks.REFORGING_TABLE.get() as Block)
                  && `$pPlayer`.distanceToSqr((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5) <= 64.0
               },
            true
         )
         return var10000 as java.lang.Boolean
   }

   public final val gunStack: ItemStack?
      public final get() {
         val gun: ItemStack = this.container.getItem(0)
         return if (gun.getItem() is GunItem) gun else null
      }


   public final val gunData: GunData?
      public final get() {
         val gun: ItemStack = this.gunStack
         return if (gun == null) null else GunData.Companion.from$default(GunData.Companion, gun, null, 2, null)
      }


   public open fun removed(pPlayer: Player) {
      super.removed(pPlayer)
      this.access.execute({ var2: Level, var3: BlockPos ->
         val copy: ItemStack = `this$0`.container.getItem(0).copy()
         var i: Int = 0

         for (var7 in `this$0`.container.getContainerSize()..i) {
            val itemstack: ItemStack = `this$0`.container.getItem(i)
            val item: Item = itemstack.getItem()
            if (copy.getItem() is GunItem && item is PerkItem && !copy.isEmpty()) {
               val var10000: GunData.Companion = GunData.Companion
               if (GunData.Companion.from$default(var10000, copy, null, 2, null).perk.getLevel(item as PerkItem) > 0) {
                  continue
               }
            }

            if (!itemstack.isEmpty()) {
               `$pPlayer`.getInventory().placeItemBackInInventory(itemstack)
            }

            `this$0`.container.removeItemNoUpdate(i)
         }
      })
   }

   public fun availableLevel(): Int {
      val var10000: GunData = this.gunData
      return if (var10000 == null)
         0
         else
         Math.max(
            0,
            var10000.level.get()
               - Math.max(0, this.ammoPerkLevel.get() - 1)
               - Math.max(0, this.funcPerkLevel.get() - 1)
               - Math.max(0, this.damagePerkLevel.get() - 1)
         )
      }

   public fun setPerkLevel(type: Type, upgrade: Boolean, isCreative: Boolean) {
      if (!upgrade || this.availableLevel() > 0 || isCreative) {
         if (upgrade || this.availableLevel() < 100 || isCreative) {
            when (ReforgingTableMenu.WhenMappings.$EnumSwitchMapping$0[type.ordinal()]) {
               1 -> this.ammoPerkLevel.set(if (upgrade) Math.min(20, this.ammoPerkLevel.get() + 1) else Math.max(1, this.ammoPerkLevel.get() - 1))
               2 -> this.funcPerkLevel.set(if (upgrade) Math.min(20, this.funcPerkLevel.get() + 1) else Math.max(1, this.funcPerkLevel.get() - 1))
               3 -> this.damagePerkLevel.set(if (upgrade) Math.min(20, this.damagePerkLevel.get() + 1) else Math.max(1, this.damagePerkLevel.get() - 1))
               else -> throw NoWhenBranchMatchedException()
            }
         }
      }
   }

   public fun generateResult() {
      val var10000: ItemStack = this.gunStack
      if (var10000 != null) {
         val ammo: ItemStack = this.container.getItem(1)
         val func: ItemStack = this.container.getItem(2)
         val damage: ItemStack = this.container.getItem(3)
         if (!ammo.isEmpty() || !func.isEmpty() || !damage.isEmpty()) {
            val result: ItemStack = var10000.copy()
            val var15: GunData.Companion = GunData.Companion
            val data: GunData = GunData.Companion.from$default(var15, result, null, 2, null)

            for (`element$iv` in CollectionsKt.listOf(arrayOf(ammo, func, damage))) {
               val item: ItemStack = `element$iv` as ItemStack
               val perkItem: Item = (`element$iv` as ItemStack).getItem()
               if (!item.isEmpty() && perkItem is PerkItem) {
                  val var16: GunData.Companion = GunData.Companion
                  val var10001: ItemStack = this.container.getItem(0)
                  if (GunData.Companion.from$default(var16, var10001, null, 2, null).canApplyPerk((perkItem as PerkItem).perk)) {
                     val var17: Perks = data.perk
val var19: PerkInstance = PerkInstance
val var10003: Perk = (perkItem as PerkItem).perk
var var10004: Int
                     when (ReforgingTableMenu.WhenMappings.$EnumSwitchMapping$0[(perkItem as PerkItem).perk.type.ordinal()]) {
                        1 -> var10004 = this.ammoPerkLevel.get()
                        2 -> var10004 = this.funcPerkLevel.get()
                        3 -> var10004 = this.damagePerkLevel.get()
                        else -> throw NoWhenBranchMatchedException()
                     }

                     var19./* $VF: Unable to resugar constructor */<init>(var10003, (short)var10004)
var17.set(var19)
val var18: Container = this.container
var var20: Byte
                     when (ReforgingTableMenu.WhenMappings.$EnumSwitchMapping$0[(perkItem as PerkItem).perk.type.ordinal()]) {
                        1 -> var20 = 1
                        2 -> var20 = 2
                        3 -> var20 = 3
                        else -> throw NoWhenBranchMatchedException()
                     }

                     var18.setItem(var20, ItemStack.EMPTY)
                  }
               }
            }

            data.save()
            this.ammoPerkLevel.set(0)
            this.funcPerkLevel.set(0)
            this.damagePerkLevel.set(0)
            this.container.setItem(0, ItemStack.EMPTY)
            this.container.setItem(4, result)
            this.container.setChanged()
         }
      }
   }

   private fun onTakePerk(perk: ItemStack) {
      val gun: ItemStack = this.container.getItem(0)
      if (gun.getItem() is GunItem) {
         val perkItem: Item = perk.getItem()
         if (perkItem is PerkItem) {
            when (ReforgingTableMenu.WhenMappings.$EnumSwitchMapping$0[(perkItem as PerkItem).perk.type.ordinal()]) {
               1 -> this.ammoPerkLevel.set(0)
               2 -> this.funcPerkLevel.set(0)
               3 -> this.damagePerkLevel.set(0)
               else -> throw NoWhenBranchMatchedException()
            }

            var var10000: GunData.Companion = GunData.Companion
            val inputData: GunData = GunData.Companion.from$default(var10000, gun, null, 2, null)
            if (inputData.perk.getLevel(perkItem as PerkItem) <= 0) {
               return
            }

            val output: ItemStack = gun.copy()
            var10000 = GunData.Companion
            val outputData: GunData = GunData.Companion.from$default(var10000, output, null, 2, null)
            outputData.perk.remove((perkItem as PerkItem).perk)
            outputData.save()
            inputData.save()
            this.container.setItem(0, output)
            this.container.setChanged()
         }
      }
   }

   private fun onPlacePerk(pStack: ItemStack) {
      val var3: Item = pStack.getItem()
      val var10000: PerkItem = var3 as? PerkItem
      if ((var3 as? PerkItem) != null) {
         when (ReforgingTableMenu.WhenMappings.$EnumSwitchMapping$0[var10000.perk.type.ordinal()]) {
            1 -> this.ammoPerkLevel.set(1)
            2 -> this.funcPerkLevel.set(1)
            3 -> this.damagePerkLevel.set(1)
            else -> throw NoWhenBranchMatchedException()
         }
      }
   }

   private fun onPlaceGun(stack: ItemStack) {
      if (stack.getItem() is GunItem) {
         val data: GunData = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)

         for (type in Perk.Type.getEntries()) {
            val list: java.util.List = data.perk.getInstances(type)
            if (!list.isEmpty()) {
               val perkInstance: PerkInstance = list.get(0) as PerkInstance
               when (ReforgingTableMenu.WhenMappings.$EnumSwitchMapping$0[type.ordinal()]) {
                  1 -> this.ammoPerkLevel.set(perkInstance.level)
                  2 -> this.funcPerkLevel.set(perkInstance.level)
                  3 -> this.damagePerkLevel.set(perkInstance.level)
                  else -> throw NoWhenBranchMatchedException()
               }

               val ammoPerkItem: Item = perkInstance.perk.getItem().get() as Item
val var10000: Container = this.container
var var10001: Byte
               when (ReforgingTableMenu.WhenMappings.$EnumSwitchMapping$0[type.ordinal()]) {
                  1 -> var10001 = 1
                  2 -> var10001 = 2
                  3 -> var10001 = 3
                  else -> throw NoWhenBranchMatchedException()
               }

               var10000.setItem(var10001, ammoPerkItem.getDefaultInstance())
            }
         }

         this.container.setChanged()
         this.broadcastChanges()
      }
   }

   private fun onTakeGun(stack: ItemStack) {
      if (stack.getItem() is GunItem) {
         val data: GunData = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)

         for (func in Perk.Type.getEntries()) {
            val damage: Perk = data.perk.get(func)
var var10000: Int
            when (ReforgingTableMenu.WhenMappings.$EnumSwitchMapping$0[func.ordinal()]) {
               1 -> var10000 = 1
               2 -> var10000 = 2
               3 -> var10000 = 3
               else -> throw NoWhenBranchMatchedException()
            }

            val perkItem: Item = this.container.getItem(var10000).getItem()
            if (damage != null && perkItem is PerkItem && (perkItem as PerkItem).perk == damage) {
               this.container.setItem(var10000, ItemStack.EMPTY)
            }
         }

         this.ammoPerkLevel.set(0)
         this.funcPerkLevel.set(0)
         this.damagePerkLevel.set(0)
         val var8: ItemStack = this.container.getItem(1)
         if (!(var8 == ItemStack.EMPTY)) {
            this.moveItemStackTo(var8, 5, 41, false)
         }

         val var9: ItemStack = this.container.getItem(2)
         if (!(var9 == ItemStack.EMPTY)) {
            this.moveItemStackTo(var9, 5, 41, false)
         }

         val var10: ItemStack = this.container.getItem(3)
         if (!(var10 == ItemStack.EMPTY)) {
            this.moveItemStackTo(var10, 5, 41, false)
         }

         this.container.setChanged()
      }
   }

   public fun getPerkItemBySlot(type: Type): ItemStack? {
      var var10000: ItemStack
      when (ReforgingTableMenu.WhenMappings.$EnumSwitchMapping$0[type.ordinal()]) {
         1 -> var10000 = this.container.getItem(1)
         2 -> var10000 = this.container.getItem(2)
         3 -> var10000 = this.container.getItem(3)
         else -> throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   public companion object {
      public const val INPUT_SLOT: Int = 0
      public const val AMMO_PERK_SLOT: Int = 1
      public const val FUNC_PERK_SLOT: Int = 2
      public const val DAMAGE_PERK_SLOT: Int = 3
      public const val RESULT_SLOT: Int = 4
      public const val MAX_PERK_LEVEL: Int = 20
      public const val MAX_UPGRADE_POINT: Int = 100
      public const val X_OFFSET: Int = 0
      public const val Y_OFFSET: Int = 11
   }

   internal inner class InputSlot(pContainer: Container, pSlot: Int, pX: Int, pY: Int) : Slot(pContainer, pSlot, pX, pY) {
      public open fun mayPlace(pStack: ItemStack): Boolean {
         return pStack.getItem() is GunItem
            && this.container.getItem(1).isEmpty()
            && this.container.getItem(2).isEmpty()
            && this.container.getItem(3).isEmpty()
            && this.container.getItem(4).isEmpty()
            && this.container.getItem(0).isEmpty()
         }

      public open fun getMaxStackSize(): Int {
         return 1
      }

      public open fun onTake(pPlayer: Player, pStack: ItemStack) {
         super.onTake(pPlayer, pStack)
         ReforgingTableMenu.this.onTakeGun(pStack)
      }

      public open fun setByPlayer(pStack: ItemStack) {
         ReforgingTableMenu.this.onPlaceGun(pStack)
         super.setByPlayer(pStack)
      }
   }

   internal inner class PerkSlot(pContainer: Container, pSlot: Int, type: Type, pX: Int, pY: Int) : Slot(pContainer, pSlot, pX, pY) {
      public final var type: Type
         internal set

      init {
         this.type = type
      }

      public open fun mayPlace(pStack: ItemStack): Boolean {
         var var10000: Int
         when (ReforgingTableMenu.PerkSlot.WhenMappings.$EnumSwitchMapping$0[this.type.ordinal()]) {
            1 -> var10000 = 1
            2 -> var10000 = 2
            3 -> var10000 = 3
            else -> throw NoWhenBranchMatchedException()
         }

         val var4: Item = pStack.getItem()
         val var5: PerkItem = var4 as? PerkItem
         if ((var4 as? PerkItem) == null) {
            return false
         } else {
            if (var5.perk.type === this.type && !this.container.getItem(0).isEmpty() && this.container.getItem(0).getItem() is GunItem) {
               val var6: GunData.Companion = GunData.Companion
               val var10001: ItemStack = this.container.getItem(0)
               if (GunData.Companion.from$default(var6, var10001, null, 2, null).canApplyPerk(var5.perk) && this.container.getItem(var10000).isEmpty()) {
                  return true
               }
            }

            return false
         }
      }

      public open fun getMaxStackSize(): Int {
         return 1
      }

      @ParametersAreNonnullByDefault
      public open fun onTake(pPlayer: Player, pStack: ItemStack) {
         ReforgingTableMenu.this.onTakePerk(pStack)
         super.onTake(pPlayer, pStack)
      }

      public open fun setByPlayer(pStack: ItemStack) {
         ReforgingTableMenu.this.onPlacePerk(pStack)
         super.setByPlayer(pStack)
      }
   }

   internal class ResultSlot(pContainer: Container, pSlot: Int, pX: Int, pY: Int) : Slot(pContainer, pSlot, pX, pY) {
      public open fun mayPlace(pStack: ItemStack): Boolean {
         return false
      }

      public open fun getMaxStackSize(): Int {
         return 1
      }
   }
}
