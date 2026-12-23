package com.atsuishio.superbwarfare.item.material

import com.atsuishio.superbwarfare.client.tooltip.component.CellImageComponent
import com.atsuishio.superbwarfare.item.EnergyStorageItem
import java.util.Optional
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.math.MathKt
import net.minecraft.ChatFormatting
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.SlotAccess
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ClickAction
import net.minecraft.world.inventory.Slot
import net.minecraft.world.inventory.tooltip.TooltipComponent
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage
import top.theillusivec4.curios.api.CuriosApi

@SourceDebugExtension(["SMAP\nBatteryItem.kt\nKotlin\n*S Kotlin\n*F\n+ 1 BatteryItem.kt\ncom/atsuishio/superbwarfare/item/material/BatteryItem\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,134:1\n1869#2,2:135\n*S KotlinDebug\n*F\n+ 1 BatteryItem.kt\ncom/atsuishio/superbwarfare/item/material/BatteryItem\n*L\n97#1:135,2\n*E\n"])
public open class BatteryItem(maxEnergy: Int, properties: Properties) : Item(properties.stacksTo(1)), EnergyStorageItem {
   public final var maxEnergy: Int
      internal set

   init {
      this.maxEnergy = maxEnergy
   }

   public open fun isBarVisible(pStack: ItemStack): Boolean {
      val var10000: IEnergyStorage = pStack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
      return var10000 != null && var10000.getEnergyStored() != var10000.getMaxEnergyStored()
   }

   public open fun getBarWidth(pStack: ItemStack): Int {
      var energy: Int = 0
      val cap: IEnergyStorage = pStack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
      if (cap != null) {
         energy = cap.getEnergyStored()
      }

      return MathKt.roundToInt((float)energy * 13.0F / (float)this.maxEnergy)
   }

   public open fun getBarColor(pStack: ItemStack): Int {
      return 16776960
   }

   public open fun getTooltipImage(pStack: ItemStack): Optional<TooltipComponent> {
      val var10000: Optional = Optional.of(CellImageComponent(pStack))
      return var10000
   }

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      var var6: Boolean
      run label29@{
         if (tag != null) {
            val var10000: CompoundTag = tag
            if (var10000.getBoolean("Enabled")) {
               var6 = false
               return@label29
            }
         }

         var6 = true
      }

      val var10001: MutableComponent = Component.translatable("des.superbwarfare.battery.${if (var6) "disable" else "enable"}")
         .withStyle(if (var6) ChatFormatting.GRAY else ChatFormatting.GREEN)
         tooltipComponents.add(var10001)
   }

   public fun makeFullEnergyStack(): ItemStack {
      val stack: ItemStack = ItemStack(this as ItemLike)
      val var10000: IEnergyStorage = stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
      if (var10000 == null) {
         return stack
      } else {
         var10000.receiveEnergy(this.maxEnergy, false)
         return stack
      }
   }

   public open fun inventoryTick(pStack: ItemStack, pLevel: Level, entity: Entity, pSlotId: Int, pIsSelected: Boolean) {
      super.inventoryTick(pStack, pLevel, entity, pSlotId, pIsSelected)
      if (tag != null) {
         val var10000: CompoundTag = tag
         if (var10000.getBoolean("Enabled")) {
            if (entity !is Player) {
               return
            }

            val var13: IEnergyStorage = pStack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
            if (var13 == null) {
               return
            }

            val energyStorage: IEnergyStorage = var13
            val var14: java.util.Iterator = (entity as Player).getInventory().items.iterator()
            val var7: java.util.Iterator = var14

            while (var7.hasNext()) {
               val stack: ItemStack = var7.next() as ItemStack
               if (stack.getItem() !is BatteryItem) {
                  val var15: IEnergyStorage = stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
                  if (var15 != null && var15.canReceive()) {
                     val cellEnergy: Int = energyStorage.getEnergyStored()
                     if (cellEnergy <= 0) {
                        break
                     }

                     energyStorage.extractEnergy(
                        var15.receiveEnergy((int)Math.min((double)cellEnergy, (double)(var15.getMaxEnergyStored() - var15.getEnergyStored())), false), false
                     )
                  }
               }
            }

            CuriosApi.getCuriosInventory(entity as LivingEntity).ifPresent({ p0: Any ->
               `$tmp0`(p0)
            })
            return
         }
      }
   }

   public open fun overrideOtherStackedOnMe(stack: ItemStack, other: ItemStack, slot: Slot, action: ClickAction, player: Player, access: SlotAccess): Boolean {
      if (other.isEmpty() && action === ClickAction.SECONDARY) {
         var var10000: CompoundTag = tag
         if (var10000 == null) {
            var10000 = CompoundTag()
         }

         var10000.putBoolean("Enabled", !var10000.getBoolean("Enabled"))
         stack.set(DataComponents.CUSTOM_DATA, CustomData.of(var10000))
         return true
      } else {
         return super.overrideOtherStackedOnMe(stack, other, slot, action, player, access)
      }
   }

   public override fun getMaxEnergy(stack: ItemStack): Int {
      return this.maxEnergy
   }

   override fun getMaxReceiveEnergy(stack: ItemStack): Int {
      EnergyStorageItem.DefaultImpls.getMaxReceiveEnergy(this, stack)
   }

   override fun getMaxExtractEnergy(stack: ItemStack): Int {
      EnergyStorageItem.DefaultImpls.getMaxExtractEnergy(this, stack)
   }

   public companion object {
      public const val TAG_ENABLED: String = "Enabled"
   }
}
