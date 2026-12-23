package com.railwayteam.railways.content.fuel.tank;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.railwayteam.railways.compat.create.MountedFuelTankSyncDeferral;
import com.railwayteam.railways.mixin.AccessorContraption;
import com.railwayteam.railways.registry.neoforge.CRMountedStorageTypesImpl;
import com.simibubi.create.api.contraption.storage.SyncedMountedStorage;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.simibubi.create.api.contraption.storage.fluid.WrapperMountedFluidStorage;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import java.util.Objects;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

public class FuelTankMountedStorage extends WrapperMountedFluidStorage<FuelTankMountedStorage.Handler> implements SyncedMountedStorage {
   public static final MapCodec<FuelTankMountedStorage> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("capacity").forGetter(FuelTankMountedStorage::getCapacity),
            FluidStack.lenientOtionalFieldOf("fluid").forGetter(FuelTankMountedStorage::getFluid)
         )
         .apply(i, FuelTankMountedStorage::new)
   );
   private boolean dirty;

   protected FuelTankMountedStorage(int capacity, FluidStack stack) {
      super((MountedFluidStorageType)CRMountedStorageTypesImpl.FUEL_TANK.get(), new FuelTankMountedStorage.Handler(capacity, stack));
      ((FuelTankMountedStorage.Handler)this.wrapped).onChange = () -> this.dirty = true;
   }

   public void unmount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
      if (be instanceof FuelTankBlockEntity tank && tank.isController()) {
         FluidTank inventory = tank.getTankInventory();
         inventory.setFluid(((FuelTankMountedStorage.Handler)this.wrapped).getFluid().copy());
      }
   }

   public FluidStack getFluid() {
      return Objects.requireNonNull(((FuelTankMountedStorage.Handler)this.wrapped).getFluid());
   }

   public int getCapacity() {
      return ((FuelTankMountedStorage.Handler)this.wrapped).getCapacity();
   }

   public boolean isDirty() {
      return this.dirty;
   }

   public void markClean() {
      this.dirty = false;
   }

   public void afterSync(Contraption contraption, BlockPos localPos) {
      AbstractContraptionEntity entity = ((AccessorContraption)contraption).railways$getEntity();
      if (entity != null && entity.level() != null && entity.level().isClientSide) {
         if (contraption.getOrCreateClientContraptionLazy().getBlockEntity(localPos) instanceof FuelTankBlockEntity tank) {
            FluidTank inv = tank.getTankInventory();
            inv.setFluid(this.getFluid().copy());
            float fillLevel = (float)inv.getFluidAmount() / inv.getCapacity();
            if (tank.getFluidLevel() == null) {
               tank.setFluidLevel(LerpedFloat.linear().startWithValue(fillLevel));
            }

            tank.getFluidLevel().chase(fillLevel, 0.5, Chaser.EXP);
         } else {
            MountedFuelTankSyncDeferral.defer(entity.getId(), localPos, this.getFluid());
         }
      }
   }

   public static FuelTankMountedStorage fromTank(FuelTankBlockEntity tank) {
      FluidTank inventory = tank.getTankInventory();
      return new FuelTankMountedStorage(inventory.getCapacity(), inventory.getFluid().copy());
   }

   public static FuelTankMountedStorage fromLegacy(CompoundTag nbt) {
      int capacity = nbt.getInt("Capacity");
      FluidStack fluid = FluidStack.CODEC.parse(NbtOps.INSTANCE, nbt).result().orElse(FluidStack.EMPTY);
      return new FuelTankMountedStorage(capacity, fluid);
   }

   public static final class Handler extends FluidTank {
      private Runnable onChange = () -> {};

      public Handler(int capacity, FluidStack stack) {
         super(capacity);
         Objects.requireNonNull(stack);
         this.setFluid(stack.copy());
      }

      protected void onContentsChanged() {
         this.onChange.run();
      }
   }
}
