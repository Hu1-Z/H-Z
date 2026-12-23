package com.atsuishio.superbwarfare.capability.energy

import net.minecraft.core.HolderLookup.Provider
import net.minecraft.nbt.Tag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.SynchedEntityData
import net.neoforged.neoforge.energy.EnergyStorage

public open class SyncedEntityEnergyStorage(capacity: Int,
   maxReceive: Int,
   maxExtract: Int,
   entityData: SynchedEntityData,
   energyDataAccessor: EntityDataAccessor<Int>
) : EnergyStorage(capacity, maxReceive, maxExtract, 0) {
   protected final var entityData: SynchedEntityData
      internal set

   protected final var energyDataAccessor: EntityDataAccessor<Int>
      internal set

   init {
      this.entityData = entityData
      this.energyDataAccessor = energyDataAccessor
      val var10001: Any = this.entityData.get(this.energyDataAccessor)
      this.energy = (var10001 as java.lang.Number).intValue()
   }

   public constructor(capacity: Int, data: SynchedEntityData, energyDataAccessor: EntityDataAccessor<Int>) : this(
         capacity, capacity, capacity, data, energyDataAccessor
      )
   public fun setEnergy(energy: Int) {
      this.energy = energy
      this.entityData.set(this.energyDataAccessor, energy)
   }

   public fun setCapacity(capacity: Int) {
      this.capacity = capacity
   }

   public fun setMaxExtract(maxExtract: Int) {
      this.maxExtract = maxExtract
   }

   public fun setMaxReceive(maxReceive: Int) {
      this.maxReceive = maxReceive
   }

   public open fun receiveEnergy(maxReceive: Int, simulate: Boolean): Int {
      val received: Int = super.receiveEnergy(maxReceive, simulate)
      if (!simulate) {
         this.entityData.set(this.energyDataAccessor, this.energy)
      }

      return received
   }

   public open fun extractEnergy(maxExtract: Int, simulate: Boolean): Int {
      val extracted: Int = super.extractEnergy(maxExtract, simulate)
      if (!simulate) {
         this.entityData.set(this.energyDataAccessor, this.energy)
      }

      return extracted
   }

   public open fun getEnergyStored(): Int {
      val var10000: Any = this.entityData.get(this.energyDataAccessor)
      return (var10000 as java.lang.Number).intValue()
   }

   public open fun deserializeNBT(provider: Provider, nbt: Tag) {
      super.deserializeNBT(provider, nbt)
      this.entityData.set(this.energyDataAccessor, this.energy)
   }
}
