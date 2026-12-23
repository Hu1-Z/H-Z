package com.mrh0.createaddition.datagen.RecipeProvider;

import com.mrh0.createaddition.datagen.RecipeGen.LiquidBurningRecipeGen;
import com.mrh0.createaddition.datagen.TagProvider.CATagRegister;
import com.mrh0.createaddition.recipe.conditions.HasFluidTagCondition;
import com.mrh0.createaddition.recipe.liquid_burning.LiquidBurningRecipe;
import com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

public class CALiquidBurningRecipeProvider extends LiquidBurningRecipeGen {
   GeneratedRecipe BIOFUEL = this.create("biofuel", b -> b.fluid(CATagRegister.Fluids.BIOFUEL).burnTime(24000).superheated());
   GeneratedRecipe PLANTOIL = this.create("plantoil", b -> b.fluid(CATagRegister.Fluids.PLANTOIL).burnTime(4800));
   GeneratedRecipe LAVA = this.create("lava", b -> b.fluid(FluidTags.LAVA).burnTime(20000));
   GeneratedRecipe BIODIESEL = this.conditional("biodiesel", CATagRegister.Fluids.BIODIESEL, 24000);
   GeneratedRecipe CREOSOTE = this.conditional("creosote", CATagRegister.Fluids.CREOSOTE, 4800);
   GeneratedRecipe CRUDE_OIL = this.conditional("crude_oil", CATagRegister.Fluids.CRUDE_OIL, 9600);
   GeneratedRecipe DIESEL = this.conditional("diesel", CATagRegister.Fluids.DIESEL, 24000);
   GeneratedRecipe ETHANOL = this.conditional("ethanol", CATagRegister.Fluids.ETHANOL, 8000);
   GeneratedRecipe GASOLINE = this.conditional("gasoline", CATagRegister.Fluids.GASOLINE, 24000);

   public CALiquidBurningRecipeProvider(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries, "createaddition");
   }

   GeneratedRecipe conditional(String name, TagKey<Fluid> fluid, int burnTime) {
      return this.create(name, b -> (LiquidBurningRecipe.Builder)b.fluid(fluid).burnTime(burnTime).withCondition(new HasFluidTagCondition(fluid)));
   }
}
