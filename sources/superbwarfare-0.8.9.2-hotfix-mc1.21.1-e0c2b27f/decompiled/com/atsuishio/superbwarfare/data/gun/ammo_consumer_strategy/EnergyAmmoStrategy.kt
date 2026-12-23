package com.atsuishio.superbwarfare.data.gun.ammo_consumer_strategy

import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer.AmmoConsumeType
import java.util.Locale
import net.minecraft.world.entity.Entity
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage
import net.neoforged.neoforge.items.IItemHandler

public object EnergyAmmoStrategy : AmmoConsumeStrategy {
   public open val defaultType: AmmoConsumeType = AmmoConsumer.AmmoConsumeType.ENERGY

   public override fun match(ammo: String): Boolean {
      val var10000: java.util.Set = SetsKt.setOf(arrayOf("fe", "rf", "energy"))
      val var10001: java.lang.String = ammo.toLowerCase(Locale.ROOT)
      return var10000.contains(var10001)
   }

   public override fun consume(data: GunData, consumer: AmmoConsumer, shooter: Entity, count: Int): Int {
      val var10000: IEnergyStorage = data.getEnergyProvider(shooter)
      return if (var10000 == null) 0 else var10000.extractEnergy(count, false)
   }

   public override fun consume(data: GunData, consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
      val var10000: IEnergyStorage = data.stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
      return if (var10000 == null) 0 else var10000.extractEnergy(count, false)
   }

   public override fun count(data: GunData, consumer: AmmoConsumer, entity: Entity?): Int {
      label16@
      if (entity == null) {
         return 0
      } else {
         val var10000: IEnergyStorage = data.getEnergyProvider(entity)
         return if (var10000 == null) 0 else var10000.getEnergyStored()
      }
   }

   public override fun count(data: GunData, consumer: AmmoConsumer, handler: IItemHandler?): Int {
      label16@
      if (handler == null) {
         return 0
      } else {
         val var10000: IEnergyStorage = data.stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
         return if (var10000 == null) 0 else var10000.getEnergyStored()
      }
   }

   public override fun withdraw(consumer: AmmoConsumer, ammoSupplier: Entity, count: Int): Int {
      return 0
   }

   public override fun withdraw(consumer: AmmoConsumer, handler: IItemHandler, count: Int): Int {
      return 0
   }

   @OnlyIn(Dist.CLIENT)
   public override fun getDisplayName(consumer: AmmoConsumer): String {
      return "Energy"
   }
}
