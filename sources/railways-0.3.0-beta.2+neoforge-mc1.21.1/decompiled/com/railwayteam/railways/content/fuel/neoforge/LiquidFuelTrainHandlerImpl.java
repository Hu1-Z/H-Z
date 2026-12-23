package com.railwayteam.railways.content.fuel.neoforge;

import com.railwayteam.railways.content.fuel.LiquidFuelTrainHandler;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageWrapper;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

public class LiquidFuelTrainHandlerImpl {
   public static int handleFuelDraining(MountedFluidStorageWrapper fuelFluids) {
      for (int tanks = 0; tanks < fuelFluids.getTanks(); tanks++) {
         FluidStack fluidStack = fuelFluids.drain(100, FluidAction.SIMULATE);
         if (fluidStack.getAmount() == 100) {
            int burnTime = LiquidFuelTrainHandler.handleFuelChecking(fluidStack);
            if (burnTime > 0) {
               fuelFluids.drain(100, FluidAction.EXECUTE);
               return burnTime;
            }
         }
      }

      return 0;
   }
}
