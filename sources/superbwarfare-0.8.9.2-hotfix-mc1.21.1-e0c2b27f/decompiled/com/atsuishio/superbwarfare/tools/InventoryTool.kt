package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.data.gun.Ammo
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.item.ammo.AmmoBoxItem
import com.atsuishio.superbwarfare.item.ammo.AmmoSupplierItem
import java.util.function.Predicate
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.NonNullList
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler
import net.neoforged.neoforge.items.IItemHandler
import net.neoforged.neoforge.items.ItemHandlerHelper
import org.joml.Math

@SourceDebugExtension(["SMAP\nInventoryTool.kt\nKotlin\n*S Kotlin\n*F\n+ 1 InventoryTool.kt\ncom/atsuishio/superbwarfare/tools/InventoryTool\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,426:1\n1#2:427\n*E\n"])
public object InventoryTool {
   @JvmStatic
   public fun countItem(handler: IItemHandler?, item: Item): Int {
      return countItem(handler, { it: ItemStack ->
         it.is(`$item`)
      })
   }

   @JvmStatic
   public fun countItem(handler: IItemHandler?, item: TagKey<Item>): Int {
      return countItem(handler, { it: ItemStack ->
         it.is(`$item`)
      })
   }

   @JvmStatic
   public fun countItem(handler: IItemHandler?, predicate: Predicate<ItemStack>): Int {
      if (handler == null) {
         return 0
      } else {
         var count: Int = 0
         var i: Int = 0

         for (var4 in handler.getSlots()..i) {
            val stack: ItemStack = handler.getStackInSlot(i)
            if (predicate.test(stack)) {
               count += stack.getCount()
            }
         }

         return count
      }
   }

   @JvmStatic
   public fun countItem(itemList: NonNullList<ItemStack>?, item: Item): Int {
      return if (itemList == null) 0 else itemList.stream().filter({ p0: Any ->
         `$tmp0`(p0)
      }).mapToInt({ p0: Any ->
         (`$tmp0`(p0) as java.lang.Number).intValue()
      }).sum()
   }

   @JvmStatic
   public fun countItem(entity: Entity?, item: Item): Int {
      if (entity == null) {
         return 0
      } else {
         val var2: IItemHandler = entity.getCapability(ItemHandler.ENTITY) as IItemHandler
         return if (var2 != null) countItem(var2, item) else 0
      }
   }

   @JvmStatic
   public fun countAmmoItem(handler: IItemHandler?, type: Ammo?): Int {
      if (handler != null && type != null) {
         var count: Int = 0
         var i: Int = 0

         for (var4 in handler.getSlots()..i) {
            val stack: ItemStack = handler.getStackInSlot(i)
            val item: Item = stack.getItem()
            if (item is AmmoSupplierItem && (item as AmmoSupplierItem).type === type) {
               count += (item as AmmoSupplierItem).ammoToAdd * stack.getCount()
            }

            if (item is AmmoBoxItem) {
               val stackAmmo: Int = type.get(stack)
               if (stackAmmo > 0) {
                  count += stackAmmo
               }
            }
         }

         return count
      } else {
         return 0
      }
   }

   @JvmStatic
   public fun countAmmoItem(entity: Entity?, type: Ammo?): Int {
      if (entity != null && type != null) {
         val var2: IItemHandler = entity.getCapability(ItemHandler.ENTITY) as IItemHandler
         return if (var2 != null) countAmmoItem(var2, type) else 0
      } else {
         return 0
      }
   }

   @JvmStatic
   public fun consumeAmmoItem(entity: Entity?, type: Ammo?, count: Int): Int {
      if (entity != null && type != null && count > 0) {
         val var3: IItemHandler = entity.getCapability(ItemHandler.ENTITY) as IItemHandler
         return if (var3 != null) consumeAmmoItem(var3, type, count) else 0
      } else {
         return 0
      }
   }

   @JvmStatic
   public fun consumeAmmoItem(handler: IItemHandler?, type: Ammo?, count: Int): Int {
      var countx: Int = count
      if (handler != null && type != null) {
         var i: Int = 0

         for (var6 in handler.getSlots()..i) {
            val stack: ItemStack = handler.getStackInSlot(i)
            val item: Item = stack.getItem()
            if (item is AmmoBoxItem) {
               val supplyCount: Int = type.get(stack)
               if (supplyCount > 0) {
                  val var13: Int = Math.min(supplyCount, countx)
                  type.set(stack, supplyCount - var13)
                  countx -= var13
                  continue
               }
            }

            if (item is AmmoSupplierItem && (item as AmmoSupplierItem).type === type) {
               val var12: Int = (item as AmmoSupplierItem).ammoToAdd
               val countToShrink: Int = Math.min(stack.getCount(), if (countx % var12 == 0) countx / var12 else countx / var12 + 1)
               handler.extractItem(i, countToShrink, false)
               countx -= countToShrink * var12
               if (countx <= 0) {
                  break
               }
            }
         }

         return count - countx
      } else {
         return 0
      }
   }

   @JvmStatic
   public fun hasItem(entity: Entity?, item: Item): Boolean {
      return !findFirst(entity, item).isEmpty()
   }

   @JvmStatic
   public fun hasItem(itemList: NonNullList<ItemStack>?, item: Item): Boolean {
      return !findFirst(itemList, item).isEmpty()
   }

   @JvmStatic
   public fun findFirst(entity: Entity?, item: Item): ItemStack {
      if (entity == null) {
         val var10000: ItemStack = ItemStack.EMPTY
         return var10000
      } else {
         return findFirst(entity.getCapability(ItemHandler.ENTITY) as IItemHandler, { it: ItemStack ->
            it.is(`$item`)
         })
      }
   }

   @JvmStatic
   public fun findFirst(handler: IItemHandler?, item: Item): ItemStack {
      return findFirst(handler, { it: ItemStack ->
         it.is(`$item`)
      })
   }

   @JvmStatic
   public fun findFirst(list: NonNullList<ItemStack>?, item: Item): ItemStack {
      return findFirst(list, { it: ItemStack ->
         it.is(`$item`)
      })
   }

   @JvmStatic
   public fun findFirst(list: NonNullList<ItemStack>?, predicate: Predicate<ItemStack>): ItemStack {
      if (list == null) {
         val var2: ItemStack = ItemStack.EMPTY
         return var2
      } else {
         val var10000: Any = list.stream().filter(predicate).findFirst().orElseGet({ 
            ItemStack.EMPTY
         })
         return var10000 as ItemStack
      }
   }

   @JvmStatic
   public fun findFirst(handler: IItemHandler?, predicate: Predicate<ItemStack>): ItemStack {
      if (handler == null) {
         val var5: ItemStack = ItemStack.EMPTY
         return var5
      } else {
         var i: Int = 0

         for (var3 in handler.getSlots()..i) {
            val stack: ItemStack = handler.getStackInSlot(i)
            if (predicate.test(stack)) {
               return stack
            }
         }

         val var10000: ItemStack = ItemStack.EMPTY
         return var10000
      }
   }

   @JvmStatic
   public fun hasCreativeAmmoBox(handler: IItemHandler?): Boolean {
      val var10001: Any = ModItems.CREATIVE_AMMO_BOX.get()
      return !findFirst(handler, var10001 as Item).isEmpty()
   }

   @JvmStatic
   public fun hasCreativeAmmoBox(itemList: NonNullList<ItemStack>?): Boolean {
      val var10001: Any = ModItems.CREATIVE_AMMO_BOX.get()
      return !findFirst(itemList, var10001 as Item).isEmpty()
   }

   @JvmStatic
   public fun hasCreativeAmmoBox(entity: Entity?): Boolean {
      val var10000: Boolean
      if (entity is VehicleEntity) {
         var10000 = hasCreativeAmmoBoxForVehicle(entity as VehicleEntity)
      } else {
         val var10001: Any = ModItems.CREATIVE_AMMO_BOX.get()
         var10000 = hasItem(entity, var10001 as Item)
      }

      return var10000
   }

   @JvmStatic
   public fun hasCreativeAmmoBoxForVehicle(vehicle: VehicleEntity): Boolean {
      if (!vehicle.getPassengers().stream().anyMatch({ p0: Any ->
         `$tmp0`(p0)
      }) || !vehicle.data().compute().usePassengerCreativeAmmoBox) {
         val var10000: Entity = vehicle
         val var10001: Any = ModItems.CREATIVE_AMMO_BOX.get()
         if (!hasItem(var10000, var10001 as Item)) {
            return false
         }
      }

      return true
   }

   @JvmStatic
   public fun consumeItem(itemList: NonNullList<ItemStack>?, item: Item, count: Int): Int {
      return consumeItem(itemList, { it: ItemStack ->
         it.is(`$item`)
      }, count)
   }

   @JvmStatic
   public fun consumeItem(entity: Entity, item: Item, count: Int) {
      val var3: IItemHandler = entity.getCapability(ItemHandler.ENTITY) as IItemHandler
      if (var3 != null) {
         consumeItem(var3, item, count)
      }
   }

   @JvmStatic
   public fun consumeItem(itemList: NonNullList<ItemStack>?, predicate: Predicate<ItemStack>, count: Int): Int {
      var countx: Int = count
      if (itemList != null && count > 0) {
         for (stack in itemList.stream().filter(predicate).toList()) {
            val countToShrink: Int = Math.min(stack.getCount(), countx)
            stack.shrink(countToShrink)
            countx -= countToShrink
            if (countx <= 0) {
               break
            }
         }

         return count - countx
      } else {
         return 0
      }
   }

   @JvmStatic
   public fun consumeItem(handler: IItemHandler?, item: Item, count: Int): Int {
      return consumeItem(handler, { it: ItemStack ->
         it.is(`$item`)
      }, count)
   }

   @JvmStatic
   public fun consumeItem(handler: IItemHandler?, predicate: Predicate<ItemStack>, count: Int): Int {
      var countx: Int = count
      if (handler != null && count > 0) {
         var i: Int = 0

         for (var6 in handler.getSlots()..i) {
            val stack: ItemStack = handler.getStackInSlot(i)
            if (predicate.test(stack)) {
               val countToShrink: Int = Math.min(stack.getCount(), countx)
               handler.extractItem(i, countToShrink, false)
               countx -= countToShrink
               if (countx <= 0) {
                  break
               }
            }
         }

         return count - countx
      } else {
         return 0
      }
   }

   @JvmStatic
   public fun insertItem(itemList: NonNullList<ItemStack>?, item: Item, count: Int, maxStackSize: Int): Int {
      var countx: Int = count
      if (itemList != null && count > 0) {
         val var11: Int = Math.min(maxStackSize, item.getMaxStackSize(ItemStack(item as ItemLike)))
         var i: Int = 0

         for (var8 in (itemList as java.util.Collection).size()..i) {
            val var10000: Any = itemList.get(i)
            val stack: ItemStack = var10000 as ItemStack
            if ((var10000 as ItemStack).is(item) && (var10000 as ItemStack).getCount() < var11) {
               val var12: Int = Math.min(var11 - stack.getCount(), countx)
               stack.grow(var12)
               countx -= var12
            } else if (stack.isEmpty()) {
               val countToAdd: Int = Math.min(var11, countx)
               itemList.set(i, ItemStack(item as ItemLike, countToAdd))
               countx -= countToAdd
            }

            if (countx <= 0) {
               break
            }
         }

         return countx
      } else {
         return count
      }
   }

   @JvmStatic
   public fun insertItem(itemList: NonNullList<ItemStack>?, stack: ItemStack): Int {
      if (itemList == null) {
         return stack.getCount()
      } else {
         val maxStackSize: Int = stack.getItem().getMaxStackSize(stack)
         val originalCount: Int = stack.getCount()
         var i: Int = 0

         for (var5 in (itemList as java.util.Collection).size()..i) {
            val var10000: Any = itemList.get(i)
            val currentStack: ItemStack = var10000 as ItemStack
            if (MinecraftUtil.isSameItemStack(stack, var10000 as ItemStack) && (var10000 as ItemStack).getCount() < maxStackSize) {
               val countToAdd: Int = Math.min(maxStackSize - currentStack.getCount(), stack.getCount())
               currentStack.grow(countToAdd)
               stack.setCount(stack.getCount() - countToAdd)
            } else if (currentStack.isEmpty()) {
               itemList.set(i, stack)
               return stack.getCount()
            }

            if (stack.getCount() <= 0) {
               break
            }
         }

         return originalCount - stack.getCount()
      }
   }

   @JvmStatic
   public fun insertItem(handler: IItemHandler?, stack: ItemStack, count: Int): Int {
      if (handler == null) {
         return 0
      } else {
         var countx: Int = count
         var inserted: Int = 0

         while (countx > 0) {
            val toInsert: Int = java.lang.Math.min(stack.getMaxStackSize(), countx)
            val result: ItemStack = ItemHandlerHelper.insertItemStacked(handler, stack.copyWithCount(toInsert), false)
            countx -= toInsert - result.getCount()
            inserted += toInsert - result.getCount()
            if (!result.isEmpty()) {
               Mod.LOGGER.warn("trying to withdraw ammo {} with count {}, but only {} is inserted", stack, countx, inserted)
               break
            }
         }

         return inserted
      }
   }

   @JvmStatic
   public fun insertItem(player: Player?, stack: ItemStack, count: Int): Int {
      if (player == null) {
         return 0
      } else {
         var countx: Int = count
         var inserted: Int = 0

         while (countx > 0) {
            val toInsert: Int = java.lang.Math.min(stack.getMaxStackSize(), countx)
            ItemHandlerHelper.giveItemToPlayer(player, stack.copyWithCount(toInsert))
            countx -= toInsert
            inserted += toInsert
         }

         return inserted
      }
   }
}
