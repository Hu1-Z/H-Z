package com.railwayteam.railways.util;

import com.railwayteam.railways.util.neoforge.FluidUtilsImpl;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

public class FluidUtils {
   public static boolean canUseAsFuelStorage(BlockEntity be) {
      return FluidUtilsImpl.canUseAsFuelStorage(be);
   }

   public static Fluid getFluid(Object o) {
      return FluidUtilsImpl.getFluid(o);
   }

   public static void addFluidOutput(ProcessingRecipeBuilder b, Fluid fluid, long amount, @Nullable CompoundTag nbt) {
      FluidStack stack = new FluidStack(fluid, (int)amount);
      if (nbt != null) {
         stack.set(DataComponents.CUSTOM_DATA, CustomData.of(nbt));
      }

      b.output(stack);
   }
}
