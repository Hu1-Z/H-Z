package com.atsuishio.superbwarfare.data.gun.ammo_consumer_strategy

import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer.AmmoConsumeType
import net.minecraft.world.entity.Entity
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.items.IItemHandler

public object InfiniteAmmoStrategy : AmmoConsumeStrategy {
   public open val defaultType: AmmoConsumeType = AmmoConsumer.AmmoConsumeType.INFINITE

   public override fun match(ammo: String): Boolean {
      return StringsKt.equals(ammo, "infinite", true) || StringsKt.equals(ammo, "infinity", true)
   }

   public override fun consume(data: GunData, consumer: AmmoConsumer, shooter: Entity, count: Int): Int {
      return 0
   }

   public override fun consume(data: GunData, consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
      return 0
   }

   public override fun count(data: GunData, consumer: AmmoConsumer, entity: Entity?): Int {
      return Integer.MAX_VALUE
   }

   public override fun count(data: GunData, consumer: AmmoConsumer, handler: IItemHandler?): Int {
      return Integer.MAX_VALUE
   }

   public override fun withdraw(consumer: AmmoConsumer, ammoSupplier: Entity, count: Int): Int {
      return 0
   }

   public override fun withdraw(consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
      return 0
   }

   @OnlyIn(Dist.CLIENT)
   public override fun getDisplayName(consumer: AmmoConsumer): String {
      return "Infinite"
   }
}
