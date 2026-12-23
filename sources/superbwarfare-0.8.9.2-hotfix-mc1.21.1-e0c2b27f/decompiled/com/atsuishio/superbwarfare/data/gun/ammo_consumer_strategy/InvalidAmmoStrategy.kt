package com.atsuishio.superbwarfare.data.gun.ammo_consumer_strategy

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer.AmmoConsumeType
import net.minecraft.world.entity.Entity
import net.neoforged.neoforge.items.IItemHandler

public object InvalidAmmoStrategy : AmmoConsumeStrategy {
   public open val defaultType: AmmoConsumeType = AmmoConsumer.AmmoConsumeType.INVALID

   public override fun match(ammo: String): Boolean {
      return true
   }

   public override fun init(consumer: AmmoConsumer, count: Int, matchedString: String) {
      Mod.LOGGER.warn("invalid ammo value: {}", consumer.ammo)
   }

   public override fun consume(data: GunData, consumer: AmmoConsumer, shooter: Entity, count: Int): Int {
      return 0
   }

   public override fun consume(data: GunData, consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
      return 0
   }

   public override fun count(data: GunData, consumer: AmmoConsumer, entity: Entity?): Int {
      return 0
   }

   public override fun count(data: GunData, consumer: AmmoConsumer, handler: IItemHandler?): Int {
      return 0
   }

   public override fun withdraw(consumer: AmmoConsumer, ammoSupplier: Entity, count: Int): Int {
      return 0
   }

   public override fun withdraw(consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
      return 0
   }
}
