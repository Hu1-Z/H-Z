package com.mrh0.createaddition.blocks.portable_energy_interface;

import com.mrh0.createaddition.config.CommonConfig;
import com.mrh0.createaddition.index.CABlockEntities;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.actors.psi.PortableStorageInterfaceBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class PortableEnergyInterfaceBlockEntity extends PortableStorageInterfaceBlockEntity {
   protected IEnergyStorage capability = this.createEmptyHandler();

   public PortableEnergyInterfaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      event.registerBlockEntity(EnergyStorage.BLOCK, (BlockEntityType)CABlockEntities.PORTABLE_ENERGY_INTERFACE.get(), (be, context) -> be.capability);
   }

   public void startTransferringTo(Contraption contraption, float distance) {
      IEnergyStorage oldcap = this.capability;
      this.invalidate();
      this.capability = new PortableEnergyInterfaceBlockEntity.InterfaceEnergyHandler(PortableEnergyManager.get(contraption));
      super.startTransferringTo(contraption, distance);
   }

   protected void invalidateCapability() {
      if (this.level != null) {
         this.level.invalidateCapabilities(this.getBlockPos());
      }
   }

   protected void stopTransferring() {
      IEnergyStorage oldcap = this.capability;
      this.invalidate();
      this.capability = this.createEmptyHandler();
      super.stopTransferring();
   }

   private IEnergyStorage createEmptyHandler() {
      return new PortableEnergyInterfaceBlockEntity.InterfaceEnergyHandler(new net.neoforged.neoforge.energy.EnergyStorage(0));
   }

   public boolean isConnected() {
      int timeUnit = this.getTransferTimeout();
      return this.transferTimer >= 4 && this.transferTimer <= timeUnit + 4;
   }

   protected float getExtensionDistance(float partialTicks) {
      return (float)(Math.pow(this.connectionAnimation.getValue(partialTicks), 2.0) * this.distance / 2.0);
   }

   protected float getConnectionDistance() {
      return this.distance;
   }

   protected Entity getConnectedEntity() {
      return this.connectedEntity;
   }

   protected int getTransferTimer() {
      return this.transferTimer;
   }

   public int getEnergy() {
      return this.capability.getEnergyStored();
   }

   public int getCapacity() {
      return this.capability.getMaxEnergyStored();
   }

   public class InterfaceEnergyHandler implements IEnergyStorage {
      private final IEnergyStorage wrapped;

      public InterfaceEnergyHandler(IEnergyStorage wrapped) {
         this.wrapped = wrapped;
      }

      public int receiveEnergy(int maxReceive, boolean simulate) {
         if (!PortableEnergyInterfaceBlockEntity.this.canTransfer()) {
            return 0;
         }

         maxReceive = Math.min(maxReceive, (Integer)CommonConfig.PEI_MAX_INPUT.get());
         if (this.wrapped == null) {
            return 0;
         }

         int received = this.wrapped.receiveEnergy(maxReceive, simulate);
         if (received != 0 && !simulate) {
            this.keepAlive();
         }

         return received;
      }

      public int extractEnergy(int maxExtract, boolean simulate) {
         if (!PortableEnergyInterfaceBlockEntity.this.canTransfer()) {
            return 0;
         }

         maxExtract = Math.min(maxExtract, (Integer)CommonConfig.PEI_MAX_OUTPUT.get());
         if (this.wrapped == null) {
            return 0;
         }

         int extracted = this.wrapped.extractEnergy(maxExtract, simulate);
         if (extracted != 0 && !simulate) {
            this.keepAlive();
         }

         return extracted;
      }

      public int getEnergyStored() {
         return this.wrapped == null ? 0 : this.wrapped.getEnergyStored();
      }

      public int getMaxEnergyStored() {
         return this.wrapped == null ? 0 : this.wrapped.getMaxEnergyStored();
      }

      public boolean canExtract() {
         return true;
      }

      public boolean canReceive() {
         return true;
      }

      public void keepAlive() {
         PortableEnergyInterfaceBlockEntity.this.onContentTransferred();
      }
   }
}
