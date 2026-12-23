package com.atsuishio.superbwarfare.inventory.menu

import com.atsuishio.superbwarfare.entity.vehicle.VehicleAssemblingTableVehicleEntity
import com.atsuishio.superbwarfare.init.ModBlocks
import com.atsuishio.superbwarfare.init.ModMenuTypes
import com.atsuishio.superbwarfare.network.message.receive.FinishAssemblingVehicleMessage
import com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipe
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import it.unimi.dsi.fastutil.ints.Int2IntArrayMap
import it.unimi.dsi.fastutil.ints.IntIterator
import it.unimi.dsi.fastutil.ints.IntSet
import net.minecraft.core.BlockPos
import net.minecraft.core.RegistryAccess
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerLevelAccess
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeHolder
import net.minecraft.world.item.crafting.RecipeManager
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler
import net.neoforged.neoforge.items.IItemHandler

public open class VehicleAssemblingMenu @JvmOverloads  public constructor(pContainerId: Int,
   inventory: Inventory,
   access: ContainerLevelAccess = ContainerLevelAccess.NULL,
   isVehicleMenu: Boolean = false
) : AbstractContainerMenu(ModMenuTypes.VEHICLE_ASSEMBLING_MENU.get() as MenuType, pContainerId) {
   protected final val access: ContainerLevelAccess
   private final val isVehicleMenu: Boolean

   init {
      this.access = access
      this.isVehicleMenu = isVehicleMenu
   }

   public open fun quickMoveStack(pPlayer: Player, pIndex: Int): ItemStack {
      val var10000: ItemStack = ItemStack.EMPTY
      return var10000
   }

   public open fun stillValid(pPlayer: Player): Boolean {
      return pPlayer.isAlive()
            && !this.isVehicleMenu
            && this.access
               .evaluate(
                  { level: Level, pos: BlockPos ->
                     level.getBlockState(pos).is(ModBlocks.VEHICLE_ASSEMBLING_TABLE.get() as Block)
                        && `$pPlayer`.distanceToSqr((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5) <= 64.0
                     },
                  true
               ) as java.lang.Boolean
         || this.isVehicleMenu && pPlayer.getVehicle() is VehicleAssemblingTableVehicleEntity
      }

   public fun assembleVehicle(id: ResourceLocation, player: ServerPlayer) {
      val var10002: RecipeManager = player.level().getRecipeManager()
      val var10000: VehicleAssemblingRecipe = this.getRecipeById(id, var10002)
      if (var10000 != null) {
         val handler: IItemHandler = player.getCapability(ItemHandler.ENTITY) as IItemHandler
         if (handler != null) {
            if (!player.isCreative()) {
               val level: Int2IntArrayMap = Int2IntArrayMap()

               for (slotIndex in var10000.inputs) {
                  var count: Int = 0
                  var i: Int = 0

                  for (var11 in handler.getSlots()..i) {
                     val stack: ItemStack = handler.getStackInSlot(i)
                     val stackCount: Int = stack.getCount()
                     if (!stack.isEmpty() && slotIndex.ingredient.test(stack)) {
                        count += stackCount
                        if (count > slotIndex.count) {
                           level.put(i, stackCount - (count - slotIndex.count))
                           break
                        }

                        level.put(i, stackCount)
                     }
                  }

                  if (count < slotIndex.count) {
                     return
                  }
               }

               val var19: IntIterator = (level.keySet() as IntSet).iterator()
               val var17: IntIterator = var19

               while (var17.hasNext()) {
                  val var18: Int = var17.next()
                  handler.extractItem(var18, level.get(var18), false)
               }
            }

            val var15: Level = player.level()
            if (!var15.isClientSide) {
               val var10003: Double = player.getX()
               val var10004: Double = player.getY() + 0.5
               val var10005: Double = player.getZ()
               val var10007: RegistryAccess = player.level().registryAccess()
               val var16: ItemEntity = ItemEntity(var15, var10003, var10004, var10005, var10000.getResultItem(var10007 as Provider).copy())
               var16.setPickUpDelay(0)
               var15.addFreshEntity(var16 as Entity)
            }

            player.inventoryMenu.broadcastFullState()
            MinecraftUtil.sendPacket(player as Player, FinishAssemblingVehicleMessage(this.containerId))
         }
      }
   }

   public fun getRecipeById(id: ResourceLocation, recipeManager: RecipeManager): VehicleAssemblingRecipe? {
      val var10000: RecipeHolder = recipeManager.byKey(id).orElse(null) as RecipeHolder
      if (var10000 == null) {
         return null
      } else {
         val recipeValue: Recipe = var10000.value()
         return recipeValue as? VehicleAssemblingRecipe
      }
   }

   @JvmOverloads
   open fun VehicleAssemblingMenu(pContainerId: Int, inventory: Inventory, access: ContainerLevelAccess) {
      this(pContainerId, inventory, access, false, 8, null)
   }

   @JvmOverloads
   open fun VehicleAssemblingMenu(pContainerId: Int, inventory: Inventory) {
      this(pContainerId, inventory, null, false, 12, null)
   }
}
