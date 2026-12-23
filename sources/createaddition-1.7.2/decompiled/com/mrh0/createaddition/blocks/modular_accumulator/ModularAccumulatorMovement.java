package com.mrh0.createaddition.blocks.modular_accumulator;

import com.mrh0.createaddition.blocks.portable_energy_interface.PortableEnergyManager;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import net.minecraft.nbt.CompoundTag;

public class ModularAccumulatorMovement implements MovementBehaviour {
   public static final int TICK_DELAY = 20;

   public void tick(MovementContext context) {
      if (context.contraption.entity != null) {
         if (!context.world.isClientSide) {
            ModularAccumulatorMovement.TemporaryData data = (ModularAccumulatorMovement.TemporaryData)context.temporaryData;
            if (data == null) {
               data = new ModularAccumulatorMovement.TemporaryData();
               context.temporaryData = data;
               CompoundTag nbt = context.blockEntityData;
               data.controller = nbt.contains("EnergyContent");
               data.tick = 20;
            }

            if (data.controller) {
               if (data.tick >= 20) {
                  data.tick = 0;
                  PortableEnergyManager.track(context);
               } else {
                  data.tick++;
               }
            }
         }
      }
   }

   public void startMoving(MovementContext context) {
      if (context.contraption.entity != null) {
         if (!context.world.isClientSide) {
            if (context.blockEntityData.contains("EnergyContent")) {
               context.temporaryData = new ModularAccumulatorMovement.TemporaryData(true);
               PortableEnergyManager.track(context);
            }
         }
      }
   }

   public void stopMoving(MovementContext context) {
      if (context.contraption.entity != null) {
         if (!context.world.isClientSide) {
            PortableEnergyManager.untrack(context);
         }
      }
   }

   private static class TemporaryData {
      public boolean controller = false;
      private int tick = 0;

      public TemporaryData(boolean controller) {
         this.controller = controller;
      }

      public TemporaryData() {
      }
   }
}
