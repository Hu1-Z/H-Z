package com.atsuishio.superbwarfare.perk.js

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage

public class GunDataProxy(data: GunData) {
   private final val data: GunData

   init {
      this.data = data
   }

   public fun getBypassesArmor(): Double {
      return this.data.get(GunProp.BYPASSES_ARMOR).doubleValue()
   }

   public fun getProjectileAmount(): Int {
      return this.data.get(GunProp.PROJECTILE_AMOUNT).intValue()
   }

   public fun getMagazine(): Int {
      return this.data.get(GunProp.MAGAZINE).intValue()
   }

   public fun getAmmo(): Int {
      return this.data.ammo.get()
   }

   public fun setAmmo(value: Int) {
      this.data.ammo.set(value)
      this.data.save()
   }

   public fun getVirtualAmmo(): Int {
      return this.data.virtualAmmo.get()
   }

   public fun addVirtualAmmo(value: Int) {
      this.data.virtualAmmo.add(value)
      this.data.save()
   }

   public fun getGunType(): String {
      return this.data.get(GunProp.GUN_TYPE).name()
   }

   public fun countBackupAmmo(entityProxy: EntityProxy?): Int {
      return this.data.countBackupAmmo(if (entityProxy != null) entityProxy.entity else null)
   }

   public fun consumeBackupAmmo(entityProxy: EntityProxy?, amount: Int) {
      this.data.consumeBackupAmmo(if (entityProxy != null) entityProxy.entity else null, amount)
   }

   public fun hasInfiniteBackupAmmo(entityProxy: EntityProxy?): Boolean {
      return this.data.hasInfiniteBackupAmmo(if (entityProxy != null) entityProxy.entity else null)
   }

   public fun isZooming(): Boolean {
      return this.data.zooming.get()
   }

   public fun getMaxEnergyStored(): Int {
      val var10000: IEnergyStorage = this.data.stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
      return if (var10000 == null) 0 else var10000.getMaxEnergyStored()
   }

   public fun receiveEnergy(amount: Int): Int {
      val var10000: IEnergyStorage = this.data.stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
      return if (var10000 == null) 0 else var10000.receiveEnergy(amount, false)
   }
}
