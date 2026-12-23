package com.mrh0.createaddition.energy;

import net.neoforged.neoforge.energy.IEnergyStorage;

public class CreativeEnergyStorage implements IEnergyStorage {
   public int receiveEnergy(int maxReceive, boolean simulate) {
      return 0;
   }

   public int extractEnergy(int maxExtract, boolean simulate) {
      return maxExtract;
   }

   public int getEnergyStored() {
      return Integer.MAX_VALUE;
   }

   public int getMaxEnergyStored() {
      return Integer.MAX_VALUE;
   }

   public boolean canExtract() {
      return true;
   }

   public boolean canReceive() {
      return false;
   }
}
