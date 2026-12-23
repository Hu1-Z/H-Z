package com.mrh0.createaddition.blocks.portable_energy_interface;

import com.mrh0.createaddition.config.CommonConfig;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

public class PortableEnergyManager {
   private static final Map<UUID, PortableEnergyManager.EnergyStorageHolder> CONTRAPTIONS = new ConcurrentHashMap<>();
   private static int tick = 0;

   public static void tick() {
      CONTRAPTIONS.keySet().iterator().forEachRemaining(contraption -> {
         if (System.currentTimeMillis() - CONTRAPTIONS.get(contraption).heartbeat > 5000L) {
            CONTRAPTIONS.remove(contraption);
         }
      });
   }

   public static void track(MovementContext context) {
      Contraption contraption = context.contraption;
      PortableEnergyManager.EnergyStorageHolder holder = CONTRAPTIONS.get(contraption.entity.getUUID());
      if (holder == null) {
         holder = new PortableEnergyManager.EnergyStorageHolder();
         CONTRAPTIONS.put(contraption.entity.getUUID(), holder);
      }

      holder.addEnergySource(context.blockEntityData, context.localPos);
   }

   public static void untrack(MovementContext context) {
      PortableEnergyManager.EnergyStorageHolder holder = CONTRAPTIONS.remove(context.contraption.entity.getUUID());
      if (holder != null) {
         holder.removed = true;
      }
   }

   @Nullable
   public static IEnergyStorage get(Contraption contraption) {
      return contraption.entity == null ? null : CONTRAPTIONS.get(contraption.entity.getUUID());
   }

   public static class EnergyData {
      private final CompoundTag nbt;
      private final int capacity;
      private int energy;

      public EnergyData(CompoundTag nbt) {
         CompoundTag energyContent = (CompoundTag)nbt.get("EnergyContent");
         if (energyContent == null) {
            throw new IllegalArgumentException("EnergyContent is null");
         }

         this.nbt = nbt;
         this.capacity = nbt.getInt("EnergyCapacity");
         this.energy = energyContent.getInt("energy");
      }

      public int receiveEnergy(int energy) {
         int energyReceived = Math.min(this.capacity - this.energy, energy);
         if (energyReceived == 0) {
            return 0;
         }

         this.energy += energyReceived;
         CompoundTag energyContent = (CompoundTag)this.nbt.get("EnergyContent");
         energyContent.putInt("energy", this.energy);
         return energyReceived;
      }

      public int extractEnergy(int energy) {
         int energyRemoved = Math.min(this.energy, energy);
         if (energyRemoved == 0) {
            return 0;
         }

         this.energy -= energyRemoved;
         CompoundTag energyContent = (CompoundTag)this.nbt.get("EnergyContent");
         energyContent.putInt("energy", this.energy);
         return energyRemoved;
      }
   }

   public static class EnergyStorageHolder implements IEnergyStorage {
      private int energy = 0;
      private int capacity = 0;
      private long heartbeat;
      private boolean removed = false;
      private final int maxReceive = (Integer)CommonConfig.ACCUMULATOR_MAX_INPUT.get();
      private final int maxExtract = (Integer)CommonConfig.ACCUMULATOR_MAX_OUTPUT.get();
      private final Map<BlockPos, PortableEnergyManager.EnergyData> energyHolders = new HashMap<>();

      public EnergyStorageHolder() {
         this.heartbeat = System.currentTimeMillis();
      }

      protected void addEnergySource(CompoundTag nbt, BlockPos pos) {
         this.heartbeat = System.currentTimeMillis();
         if (nbt.contains("EnergyContent")) {
            if (!this.energyHolders.containsKey(pos)) {
               PortableEnergyManager.EnergyData data = new PortableEnergyManager.EnergyData(nbt);
               this.energy = this.energy + data.energy;
               this.capacity = this.capacity + data.capacity;
               this.energyHolders.put(pos, data);
            }
         }
      }

      public int receiveEnergy(int maxReceive, boolean simulate) {
         if (!this.canReceive()) {
            return 0;
         }

         int energyReceived = Math.min(this.capacity - this.energy, Math.min(this.maxReceive, maxReceive));
         if (!simulate) {
            this.energy += energyReceived;
            int energyLeft = energyReceived;

            for (PortableEnergyManager.EnergyData data : this.energyHolders.values()) {
               energyLeft -= data.receiveEnergy(energyLeft);
               if (energyLeft <= 0) {
                  break;
               }
            }

            if (energyLeft > 0) {
               throw new IllegalStateException("Failed to store energy.");
            }
         }

         return energyReceived;
      }

      public int extractEnergy(int maxExtract, boolean simulate) {
         if (!this.canExtract()) {
            return 0;
         }

         int energyExtracted = Math.min(this.energy, Math.min(this.maxExtract, maxExtract));
         if (!simulate) {
            this.energy -= energyExtracted;
            int energyLeft = energyExtracted;

            for (PortableEnergyManager.EnergyData data : this.energyHolders.values()) {
               energyLeft -= data.extractEnergy(energyLeft);
               if (energyLeft <= 0) {
                  break;
               }
            }

            if (energyLeft > 0) {
               throw new IllegalStateException("Failed to store energy.");
            }
         }

         return energyExtracted;
      }

      public int getEnergyStored() {
         return this.energy;
      }

      public int getMaxEnergyStored() {
         return this.capacity;
      }

      public boolean canExtract() {
         return !this.removed;
      }

      public boolean canReceive() {
         return !this.removed;
      }
   }
}
