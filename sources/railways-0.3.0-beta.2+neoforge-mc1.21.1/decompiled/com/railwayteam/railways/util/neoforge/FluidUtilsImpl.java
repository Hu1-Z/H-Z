package com.railwayteam.railways.util.neoforge;

import com.railwayteam.railways.content.fuel.tank.FuelTankBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

public class FluidUtilsImpl {
   public static boolean canUseAsFuelStorage(BlockEntity be) {
      return be instanceof FuelTankBlockEntity fuelTankBlockEntity ? fuelTankBlockEntity.isController() : false;
   }

   public static Fluid getFluid(Object o) {
      if (o instanceof FluidStack fluidStack) {
         return fluidStack.getFluid();
      } else {
         throw new IllegalArgumentException("FluidUtils#getFluid expected to get a FluidStack but got " + o.getClass().getName());
      }
   }
}
