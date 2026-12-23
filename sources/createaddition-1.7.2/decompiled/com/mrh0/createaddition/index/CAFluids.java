package com.mrh0.createaddition.index;

import com.mrh0.createaddition.CreateAddition;
import com.simibubi.create.AllFluids.TintedFluidType;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.FluidBuilder;
import com.tterrag.registrate.util.entry.FluidEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.BaseFlowingFluid.Flowing;
import net.neoforged.neoforge.fluids.BaseFlowingFluid.Source;
import net.neoforged.neoforge.fluids.FluidType.Properties;

public class CAFluids {
   public static FluidEntry<Flowing> SEED_OIL;
   public static FluidEntry<Flowing> BIOETHANOL;

   public static void register() {
      FluidBuilder<Flowing, CreateRegistrate> seedOil = CreateAddition.REGISTRATE
         .fluid(
            "seed_oil",
            CreateAddition.asResource("fluid/seed_oil_still"),
            CreateAddition.asResource("fluid/seed_oil_flow"),
            CAFluids.NoColorFluidAttributes::new
         )
         .properties(b -> b.viscosity(2000).density(1400))
         .fluidProperties(p -> p.levelDecreasePerBlock(2).tickRate(15).slopeFindDistance(6).explosionResistance(100.0F))
         .source(Source::new);
      seedOil.bucket().properties(p -> p.stacksTo(1)).register();
      SEED_OIL = seedOil.register();
      FluidBuilder<Flowing, CreateRegistrate> bioethanol = CreateAddition.REGISTRATE
         .fluid(
            "bioethanol",
            CreateAddition.asResource("fluid/bioethanol_still"),
            CreateAddition.asResource("fluid/bioethanol_flow"),
            CAFluids.NoColorFluidAttributes::new
         )
         .properties(b -> b.viscosity(2500).density(1600))
         .fluidProperties(p -> p.levelDecreasePerBlock(2).tickRate(15).slopeFindDistance(6).explosionResistance(100.0F))
         .source(Source::new);
      bioethanol.bucket().properties(p -> p.stacksTo(1)).register();
      BIOETHANOL = bioethanol.register();
   }

   static {
      CreateAddition.REGISTRATE.setCreativeTab(CreateAddition.MAIN_TAB);
   }

   private static class NoColorFluidAttributes extends TintedFluidType {
      public NoColorFluidAttributes(Properties properties, ResourceLocation stillTexture, ResourceLocation flowingTexture) {
         super(properties, stillTexture, flowingTexture);
      }

      protected int getTintColor(FluidStack stack) {
         return -1;
      }

      public int getTintColor(FluidState state, BlockAndTintGetter world, BlockPos pos) {
         return 16777215;
      }
   }
}
