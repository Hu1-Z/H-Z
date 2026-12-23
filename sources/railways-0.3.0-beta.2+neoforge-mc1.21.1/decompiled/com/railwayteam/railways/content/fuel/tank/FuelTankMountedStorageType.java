package com.railwayteam.railways.content.fuel.tank;

import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class FuelTankMountedStorageType extends MountedFluidStorageType<FuelTankMountedStorage> {
   public FuelTankMountedStorageType() {
      super(FuelTankMountedStorage.CODEC);
   }

   @Nullable
   public FuelTankMountedStorage mount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
      return be instanceof FuelTankBlockEntity tank && tank.isController() ? FuelTankMountedStorage.fromTank(tank) : null;
   }
}
