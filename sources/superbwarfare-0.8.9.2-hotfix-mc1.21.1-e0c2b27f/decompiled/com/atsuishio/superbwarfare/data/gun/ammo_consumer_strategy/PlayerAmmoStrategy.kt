package com.atsuishio.superbwarfare.data.gun.ammo_consumer_strategy

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.data.gun.Ammo
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer.AmmoConsumeType
import com.atsuishio.superbwarfare.tools.InventoryTool
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler
import net.neoforged.neoforge.items.IItemHandler

public object PlayerAmmoStrategy : AmmoConsumeStrategy {
   public open val defaultType: AmmoConsumeType = AmmoConsumer.AmmoConsumeType.PLAYER_AMMO

   public override fun match(ammo: String): Boolean {
      return StringsKt.startsWith$default(ammo, "@", false, 2, null) && Ammo.getType(StringsKt.substringAfter$default(ammo, "@", null, 2, null)) != null
   }

   public override fun init(consumer: AmmoConsumer, count: Int, matchedString: String) {
      val id: java.lang.String = StringsKt.trim(StringsKt.substringAfter$default(matchedString, "@", null, 2, null)).toString()
      val ammoType: Ammo = Ammo.getType(id)
      if (ammoType == null) {
         Mod.LOGGER.warn("invalid player ammo type: {}", id)
         consumer.type = AmmoConsumer.AmmoConsumeType.INVALID
      } else {
         consumer.playerAmmoType = ammoType
         val var10001: ItemStack = ammoType.getItemStack()
         consumer.stack = var10001
      }
   }

   public override fun consume(data: GunData, consumer: AmmoConsumer, shooter: Entity, count: Int): Int {
      var remaining: Int = count
      var consumed: Int = 0
      if (shooter is Player) {
         val handler: Ammo = consumer.playerAmmoType
         if (handler != null) {
            consumed = Math.min(handler.get(shooter), count)
            remaining -= consumed
            handler.add(shooter, -consumed)
         } else {
            Mod.LOGGER.warn("consume player ammo failed: invalid player ammo type")
         }
      }

      val var9: IItemHandler = shooter.getCapability(ItemHandler.ENTITY) as IItemHandler
      if (var9 != null) {
         return consumed + this.consume(data, consumer, var9, remaining)
      } else {
         Mod.LOGGER.warn("consume ammo failed: invalid item handler for entity {}", shooter)
         return consumed
      }
   }

   public override fun consume(data: GunData, consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
      data.virtualAmmo.add(InventoryTool.consumeAmmoItem(handler, consumer.playerAmmoType, count) - count)
      return count
   }

   public override fun count(data: GunData, consumer: AmmoConsumer, entity: Entity?): Int {
      if (entity == null) {
         return 0
      } else {
         var playerAmmoCount: Int = 0
         if (entity is Player) {
            val var10000: Ammo = consumer.playerAmmoType
            playerAmmoCount = if (var10000 != null) var10000.get(entity) else 0
         }

         return playerAmmoCount + this.count(data, consumer, entity.getCapability(ItemHandler.ENTITY) as IItemHandler)
      }
   }

   public override fun count(data: GunData, consumer: AmmoConsumer, handler: IItemHandler?): Int {
      return if (handler == null) 0 else InventoryTool.countAmmoItem(handler, consumer.playerAmmoType)
   }

   public override fun withdraw(consumer: AmmoConsumer, ammoSupplier: Entity, count: Int): Int {
      if (ammoSupplier is Player) {
         val itemHandler: Ammo = consumer.playerAmmoType
         if (itemHandler != null) {
            val countToWithdraw: Int = Math.min(count, itemHandler.getLimit() - itemHandler.get(ammoSupplier))
            itemHandler.add(ammoSupplier, countToWithdraw)
            val restItemCount: Int = count - countToWithdraw
            if (count - countToWithdraw > 0) {
               val var10000: Player = ammoSupplier as Player
               val var10001: ItemStack = itemHandler.getItemStack()
               InventoryTool.insertItem(var10000, var10001, restItemCount)
            }

            return count
         }

         Mod.LOGGER.warn("withdraw player ammo failed: invalid player ammo type")
      } else {
         val var7: IItemHandler = ammoSupplier.getCapability(ItemHandler.ENTITY) as IItemHandler
         if (var7 != null) {
            return this.withdraw(consumer, var7, count)
         }

         Mod.LOGGER.warn("withdraw ammo failed: invalid item handler")
      }

      return 0
   }

   public override fun withdraw(consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
      val var10000: Ammo = consumer.playerAmmoType
      if (var10000 == null) {
         return 0
      } else {
         val var10001: ItemStack = var10000.getItemStack()
         return InventoryTool.insertItem(handler, var10001, count)
      }
   }

   @OnlyIn(Dist.CLIENT)
   public override fun getDisplayName(consumer: AmmoConsumer): String {
      val var10000: Ammo = consumer.playerAmmoType
      return if (var10000 != null && var10000.displayName != null) var10000.displayName else super.getDisplayName(consumer)
   }
}
