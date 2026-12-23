package com.railwayteam.railways.content.fuel;

import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.content.fuel.neoforge.LiquidFuelTrainHandlerImpl;
import com.railwayteam.railways.multiloader.PlatformAbstractionHelper;
import com.railwayteam.railways.util.FluidUtils;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageWrapper;
import net.minecraft.world.level.material.Fluid;

public class LiquidFuelTrainHandler {
   public static int handleFuelDraining(MountedFluidStorageWrapper fluidFuels) {
      return LiquidFuelTrainHandlerImpl.handleFuelDraining(fluidFuels);
   }

   public static int handleFuelChecking(Object o) {
      Fluid fluid = FluidUtils.getFluid(o);
      LiquidFuelType fuelType = getType(fluid);
      int burnTime;
      if (fuelType != null) {
         burnTime = fuelType.getInvalid() ? 0 : fuelType.getFuelTicks();
      } else {
         int bucketBurnTime = PlatformAbstractionHelper.getBurnTime(fluid.getBucket());
         burnTime = bucketBurnTime / 10 / 4;
      }

      return burnTime;
   }

   public static boolean isFuel(Fluid fluid) {
      LiquidFuelType fuelType = getType(fluid);
      return fuelType != null ? true : PlatformAbstractionHelper.getBurnTime(fluid.getBucket()) > 0;
   }

   public static boolean isFuelForTanks(Fluid fluid) {
      return !(Boolean)CRConfigs.server().realism.realisticFuelTanks.get() || isFuel(fluid);
   }

   public static LiquidFuelType getType(Fluid fluid) {
      LiquidFuelType fuelType = LiquidFuelManager.isInTag(fluid);
      if (fuelType == null) {
         fuelType = LiquidFuelManager.getTypeForFluid(fluid);
      }

      return fuelType;
   }
}
