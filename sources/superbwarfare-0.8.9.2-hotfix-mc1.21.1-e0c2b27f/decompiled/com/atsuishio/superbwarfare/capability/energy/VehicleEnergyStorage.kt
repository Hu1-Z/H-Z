package com.atsuishio.superbwarfare.capability.energy

import com.atsuishio.superbwarfare.data.vehicle.VehicleData
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.network.syncher.SynchedEntityData

public open class VehicleEnergyStorage(vehicle: VehicleEntity) : SyncedEntityEnergyStorage {
   protected final var vehicle: VehicleEntity
      internal set

   init {
      val var10002: SynchedEntityData = vehicle.getEntityData()
      super(Integer.MAX_VALUE, var10002, vehicle.getEnergyDataAccessor())
      this.vehicle = vehicle
   }

   public override fun extractEnergy(maxExtract: Int, simulate: Boolean): Int {
      if (VehicleData.getDefault(this.vehicle).isDefaultData) {
         return 0
      } else {
         this.capacity = this.getMaxEnergyStored()
         this.maxExtract = this.getMaxEnergyStored()
         return super.extractEnergy(maxExtract, simulate)
      }
   }

   public override fun receiveEnergy(maxReceive: Int, simulate: Boolean): Int {
      if (VehicleData.getDefault(this.vehicle).isDefaultData) {
         return 0
      } else {
         this.capacity = this.getMaxEnergyStored()
         this.maxReceive = this.getMaxEnergyStored()
         return super.receiveEnergy(maxReceive, simulate)
      }
   }

   public open fun canReceive(): Boolean {
      return !VehicleData.getDefault(this.vehicle).isDefaultData && super.canReceive() && this.vehicle.computed().maxEnergy > 0
   }

   public open fun canExtract(): Boolean {
      return !VehicleData.getDefault(this.vehicle).isDefaultData && super.canExtract()
   }

   public open fun getMaxEnergyStored(): Int {
      return VehicleData.compute(this.vehicle).maxEnergy
   }
}
