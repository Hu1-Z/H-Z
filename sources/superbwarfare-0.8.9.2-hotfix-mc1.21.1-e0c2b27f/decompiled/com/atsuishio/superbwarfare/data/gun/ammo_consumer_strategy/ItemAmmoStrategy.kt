package com.atsuishio.superbwarfare.data.gun.ammo_consumer_strategy

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer.AmmoConsumeType
import com.atsuishio.superbwarfare.tools.InventoryTool
import net.minecraft.core.RegistryAccess
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtUtils
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.ComponentContents
import net.minecraft.network.chat.contents.TranslatableContents
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.ItemLike
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler
import net.neoforged.neoforge.items.IItemHandler

public object ItemAmmoStrategy : AmmoConsumeStrategy {
   public open val defaultType: AmmoConsumeType = AmmoConsumer.AmmoConsumeType.ITEM

   public override fun match(ammo: String): Boolean {
      return !StringsKt.isBlank(ammo)
   }

   public override fun init(consumer: AmmoConsumer, count: Int, matchedString: String) {
      val braceIdx: Int = StringsKt.indexOf$default(matchedString, '{', 0, false, 6, null)
      val var11: java.lang.String
      val var12: java.lang.String
      if (braceIdx >= 0) {
         var var10000: java.lang.String = matchedString.substring(0, braceIdx)
         var11 = StringsKt.trim(var10000).toString()
         var10000 = matchedString.substring(braceIdx)
         var12 = var10000
      } else {
         var11 = matchedString
         var12 = ""
      }

      val location: ResourceLocation = ResourceLocation.tryParse(var11)
      if (location == null) {
         Mod.LOGGER.warn("invalid item id: {}", var11)
         consumer.type = AmmoConsumer.AmmoConsumeType.INVALID
      } else {
         val var14: Any = BuiltInRegistries.ITEM.get(location)
         val item: Item = var14 as Item
         if (var14 as Item === Items.AIR) {
            Mod.LOGGER.warn("invalid item: {}", var11)
            consumer.type = AmmoConsumer.AmmoConsumeType.INVALID
         } else {
            consumer.stack = ItemStack(item as ItemLike)
            if (var12.length() > 0) {
               try {
                  val exception: CompoundTag = NbtUtils.snbtToStructure(var12)
                  exception.putString("id", location.toString())
                  exception.putInt("count", 1)
                  ItemStack.parse(RegistryAccess.EMPTY as Provider, exception as Tag).ifPresent({ p0: Any ->
                     `$tmp0`(p0)
                  })
               } catch (var10: Exception) {
                  Mod.LOGGER.warn("invalid item data {}: {}", var12, var10.getMessage())
                  consumer.type = AmmoConsumer.AmmoConsumeType.INVALID
                  return
               }
            }
         }
      }
   }

   public override fun consume(data: GunData, consumer: AmmoConsumer, shooter: Entity, count: Int): Int {
      val handler: IItemHandler = shooter.getCapability(ItemHandler.ENTITY) as IItemHandler
      if (handler != null) {
         return this.consume(data, consumer, handler, count)
      } else {
         Mod.LOGGER.warn("consume ammo failed: invalid item handler for entity {}", shooter)
         return 0
      }
   }

   public override fun consume(data: GunData, consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
      return InventoryTool.consumeItem(handler, { stack: ItemStack ->
         `$consumer`.isAmmoItem(stack)
      }, count)
   }

   public override fun count(data: GunData, consumer: AmmoConsumer, entity: Entity?): Int {
      return if (entity == null) 0 else this.count(data, consumer, entity.getCapability(ItemHandler.ENTITY) as IItemHandler)
   }

   public override fun count(data: GunData, consumer: AmmoConsumer, handler: IItemHandler?): Int {
      return if (handler == null) 0 else InventoryTool.countItem(handler, { stack: ItemStack ->
         `$consumer`.isAmmoItem(stack)
      })
   }

   public override fun withdraw(consumer: AmmoConsumer, ammoSupplier: Entity, count: Int): Int {
      if (ammoSupplier is Player) {
         InventoryTool.insertItem(ammoSupplier as Player, consumer.stack(), count)
         return count
      } else {
         val itemHandler: IItemHandler = ammoSupplier.getCapability(ItemHandler.ENTITY) as IItemHandler
         if (itemHandler != null) {
            return this.withdraw(consumer, itemHandler, count)
         } else {
            Mod.LOGGER.warn("withdraw ammo failed: invalid item handler")
            return 0
         }
      }
   }

   public override fun withdraw(consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
      return InventoryTool.insertItem(handler, consumer.stack(), count)
   }

   @OnlyIn(Dist.CLIENT)
   public override fun getDisplayName(consumer: AmmoConsumer): String {
      if (consumer.stack.isEmpty()) {
         return super.getDisplayName(consumer)
      } else {
         val contents: ComponentContents = consumer.stack().getHoverName().getContents()
         if (contents is TranslatableContents) {
            val var5: java.lang.String = EN_US.getOrDefault((contents as TranslatableContents).getKey())
            return var5
         } else {
            val var10000: java.lang.String = EN_US.getOrDefault(consumer.stack().getDescriptionId())
            return var10000
         }
      }
   }
}
