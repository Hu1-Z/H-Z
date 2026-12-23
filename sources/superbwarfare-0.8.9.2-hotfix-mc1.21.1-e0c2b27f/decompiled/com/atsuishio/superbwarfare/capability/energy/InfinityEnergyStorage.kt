package com.atsuishio.superbwarfare.capability.energy

import net.neoforged.neoforge.energy.IEnergyStorage

public class InfinityEnergyStorage : IEnergyStorage {
   public open fun receiveEnergy(maxReceive: Int, simulate: Boolean): Int {
      return 0
   }

   public open fun extractEnergy(maxExtract: Int, simulate: Boolean): Int {
      return maxExtract
   }

   public open fun getEnergyStored(): Int {
      return Integer.MAX_VALUE
   }

   public open fun getMaxEnergyStored(): Int {
      return Integer.MAX_VALUE
   }

   public open fun canExtract(): Boolean {
      return true
   }

   public open fun canReceive(): Boolean {
      return false
   }
}
