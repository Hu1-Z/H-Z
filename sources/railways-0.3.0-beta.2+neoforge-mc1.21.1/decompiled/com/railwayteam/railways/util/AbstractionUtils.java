package com.railwayteam.railways.util;

import com.railwayteam.railways.util.neoforge.AbstractionUtilsImpl;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class AbstractionUtils {
   public static BlockEntry<?> getFluidTankBlockEntry() {
      return AbstractionUtilsImpl.getFluidTankBlockEntry();
   }

   public static boolean isInstanceOfFuelTankBlockEntity(BlockEntity blockEntity) {
      return AbstractionUtilsImpl.isInstanceOfFuelTankBlockEntity(blockEntity);
   }

   public static boolean isInstanceOfFuelTankMountedStorageType(MountedFluidStorageType<?> type) {
      return AbstractionUtilsImpl.isInstanceOfFuelTankMountedStorageType(type);
   }

   public static BlockEntry<?> getPortableFuelInterfaceBlockEntry() {
      return AbstractionUtilsImpl.getPortableFuelInterfaceBlockEntry();
   }

   public static boolean portableFuelInterfaceBlockHasState(BlockState state) {
      return AbstractionUtilsImpl.portableFuelInterfaceBlockHasState(state);
   }
}
