package com.mrh0.createaddition.compat.simulated;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class DockEnergyStorage implements IEnergyStorage {
   private final BlockEntity blockEntity;
   private int energy;
   private final int capacity;
   private BlockPos connectedPos;
   private DockEnergyStorage connectedStorage;
   private boolean isPrimary;

   public DockEnergyStorage(BlockEntity be, int capacity) {
      this.blockEntity = be;
      this.capacity = capacity;
   }

   public void connect(BlockPos pos, DockEnergyStorage other) {
      this.connectedPos = pos;
      this.connectedStorage = other;
      this.isPrimary = this.blockEntity.getBlockPos().compareTo(pos) < 0;
      if (this.blockEntity.getLevel() != null && !this.blockEntity.getLevel().isClientSide()) {
         this.blockEntity.getLevel().invalidateCapabilities(this.blockEntity.getBlockPos());
      }
   }

   public void disconnect() {
      this.connectedPos = null;
      this.connectedStorage = null;
      this.isPrimary = false;
      if (this.blockEntity.getLevel() != null && !this.blockEntity.getLevel().isClientSide()) {
         this.blockEntity.getLevel().invalidateCapabilities(this.blockEntity.getBlockPos());
      }
   }

   public boolean isConnected() {
      if (this.connectedPos == null) {
         return false;
      } else if (this.blockEntity.getLevel() == null) {
         return false;
      } else if (this.blockEntity.getLevel().isClientSide()) {
         return false;
      } else {
         return this.blockEntity.getLevel().getBlockEntity(this.connectedPos) instanceof DockingConnectorBEAccess access
            ? access.getEnergyStorage().connectedStorage == this
            : false;
      }
   }

   private DockEnergyStorage getStorage() {
      return this.isPrimary ? this : this.connectedStorage;
   }

   public int receiveEnergy(int maxReceive, boolean simulate) {
      if (!this.isConnected()) {
         return 0;
      }

      DockEnergyStorage storage = this.getStorage();
      int canAccept = storage.capacity - storage.energy;
      int toStore = Math.min(canAccept, maxReceive);
      if (!simulate) {
         storage.energy += toStore;
      }

      return toStore;
   }

   public int extractEnergy(int maxExtract, boolean simulate) {
      if (!this.isConnected()) {
         return 0;
      }

      DockEnergyStorage storage = this.getStorage();
      int toExtract = Math.min(storage.energy, maxExtract);
      if (!simulate) {
         storage.energy -= toExtract;
      }

      return toExtract;
   }

   public int getEnergyStored() {
      return !this.isConnected() ? 0 : this.getStorage().energy;
   }

   public int getMaxEnergyStored() {
      return !this.isConnected() ? 0 : this.getStorage().capacity;
   }

   public boolean canExtract() {
      return this.isConnected();
   }

   public boolean canReceive() {
      return this.isConnected();
   }

   public DockEnergyStorage getConnectedStorage() {
      return this.connectedStorage;
   }
}
