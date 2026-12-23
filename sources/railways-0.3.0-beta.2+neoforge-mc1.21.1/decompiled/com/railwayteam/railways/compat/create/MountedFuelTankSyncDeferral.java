package com.railwayteam.railways.compat.create;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;

public final class MountedFuelTankSyncDeferral {
   private static final int TTL_TICKS = 200;
   private static final Map<MountedFuelTankSyncDeferral.Key, MountedFuelTankSyncDeferral.Pending> PENDING = new LinkedHashMap<>();

   private MountedFuelTankSyncDeferral() {
   }

   public static void defer(int entityId, BlockPos localPos, FluidStack fluid) {
      if (fluid != null) {
         PENDING.put(new MountedFuelTankSyncDeferral.Key(entityId, localPos), new MountedFuelTankSyncDeferral.Pending(fluid.copy(), 200));
      }
   }

   public static void clientTick(Minecraft mc, MountedFuelTankSyncDeferral.FuelTankApplier applier) {
      if (!PENDING.isEmpty()) {
         if (mc.level != null) {
            Iterator<Entry<MountedFuelTankSyncDeferral.Key, MountedFuelTankSyncDeferral.Pending>> iterator = PENDING.entrySet().iterator();

            while (iterator.hasNext()) {
               Entry<MountedFuelTankSyncDeferral.Key, MountedFuelTankSyncDeferral.Pending> entry = iterator.next();
               MountedFuelTankSyncDeferral.Key key = entry.getKey();
               MountedFuelTankSyncDeferral.Pending pending = entry.getValue();
               if (mc.level.getEntity(key.entityId) instanceof AbstractContraptionEntity ace) {
                  Contraption contraption = ace.getContraption();
                  if (contraption != null) {
                     BlockEntity be = contraption.getOrCreateClientContraptionLazy().getBlockEntity(key.localPos);
                     if (be != null && applier.tryApply(be, pending.fluid)) {
                        iterator.remove();
                        continue;
                     }
                  }
               }

               pending.ticksRemaining--;
               if (pending.ticksRemaining <= 0) {
                  iterator.remove();
               }
            }
         }
      }
   }

   @FunctionalInterface
   public interface FuelTankApplier {
      boolean tryApply(BlockEntity var1, FluidStack var2);
   }

   private record Key(int entityId, BlockPos localPos) {
      private Key {
         if (localPos == null) {
            throw new IllegalArgumentException("localPos cannot be null");
         }
      }
   }

   private static final class Pending {
      private final FluidStack fluid;
      private int ticksRemaining;

      private Pending(FluidStack fluid, int ticksRemaining) {
         this.fluid = fluid;
         this.ticksRemaining = ticksRemaining;
      }
   }
}
