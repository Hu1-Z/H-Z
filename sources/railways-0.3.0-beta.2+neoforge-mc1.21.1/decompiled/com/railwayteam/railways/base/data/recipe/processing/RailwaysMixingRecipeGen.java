package com.railwayteam.railways.base.data.recipe.processing;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.base.data.compat.emi.EmiRecipeDefaultsGen;
import com.railwayteam.railways.base.data.recipe.RailwaysRecipeProvider;
import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.content.palettes.painting.PaintFluid;
import com.railwayteam.railways.multiloader.fluid.FluidUnits;
import com.railwayteam.railways.registry.CRFluids;
import com.railwayteam.railways.registry.CRPalettes;
import com.railwayteam.railways.util.FluidUtils;
import com.simibubi.create.api.data.recipe.MixingRecipeGen;
import com.simibubi.create.content.decoration.palettes.AllPaletteStoneTypes;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe.Builder;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluids;

public class RailwaysMixingRecipeGen extends MixingRecipeGen {
   Object PAINT_RED = this.paintDye(PalettesColor.RED, DyeColor.RED);
   Object PAINT_ORANGE = this.paintDye(PalettesColor.ORANGE, DyeColor.ORANGE);
   Object PAINT_YELLOW = this.paintDye(PalettesColor.YELLOW, DyeColor.YELLOW);
   Object PAINT_LIME = this.paintDye(PalettesColor.LIME, DyeColor.LIME);
   Object PAINT_GREEN = this.paintDye(PalettesColor.GREEN, DyeColor.GREEN);
   Object PAINT_CYAN = this.paintDye(PalettesColor.CYAN, DyeColor.CYAN);
   Object PAINT_LIGHT_BLUE = this.paintDye(PalettesColor.LIGHT_BLUE, DyeColor.LIGHT_BLUE);
   Object PAINT_BLUE = this.paintDye(PalettesColor.BLUE, DyeColor.BLUE);
   Object PAINT_PURPLE = this.paintDye(PalettesColor.PURPLE, DyeColor.PURPLE);
   Object PAINT_MAGENTA = this.paintDye(PalettesColor.MAGENTA, DyeColor.MAGENTA);
   Object PAINT_PINK = this.paintDye(PalettesColor.PINK, DyeColor.PINK);
   Object PAINT_WHITE = this.paintDye(PalettesColor.WHITE, DyeColor.WHITE);
   Object PAINT_LIGHT_GRAY = this.paintDye(PalettesColor.LIGHT_GRAY, DyeColor.LIGHT_GRAY);
   Object PAINT_GRAY = this.paintDye(PalettesColor.GRAY, DyeColor.GRAY);
   Object PAINT_BLACK = this.paintDye(PalettesColor.BLACK, DyeColor.BLACK);
   Object PAINT_BROWN = this.paintDye(PalettesColor.BROWN, DyeColor.BROWN);
   Object PAINT_GRANITE = this.paintStone(PalettesColor.GRANITE, AllPaletteStoneTypes.GRANITE);
   Object PAINT_DRIPSTONE = this.paintStone(PalettesColor.DRIPSTONE, AllPaletteStoneTypes.DRIPSTONE);
   Object PAINT_OCHRUM = this.paintStone(PalettesColor.OCHRUM, AllPaletteStoneTypes.OCHRUM);
   Object PAINT_DIORITE = this.paintStone(PalettesColor.DIORITE, AllPaletteStoneTypes.DIORITE);
   Object PAINT_LIMESTONE = this.paintStone(PalettesColor.LIMESTONE, AllPaletteStoneTypes.LIMESTONE);
   Object PAINT_TUFF = this.paintStone(PalettesColor.TUFF, AllPaletteStoneTypes.TUFF);
   Object PAINT_SCORCHIA = this.paintStone(PalettesColor.SCORCHIA, AllPaletteStoneTypes.SCORCHIA);
   Object PAINT_MAROON = this.paintMix(PalettesColor.MAROON, PalettesColor.RED, PalettesColor.BLACK);
   Object PAINT_VERMILION = this.paintMix(PalettesColor.VERMILION, PalettesColor.RED, PalettesColor.ORANGE);
   Object PAINT_CHARTREUSE = this.paintMix(PalettesColor.CHARTREUSE, PalettesColor.YELLOW, PalettesColor.GREEN);
   Object PAINT_OLIVE_GREEN = this.paintMix(PalettesColor.OLIVE_GREEN, PalettesColor.LIME, PalettesColor.GREEN);
   Object PAINT_PINE_GREEN = this.paintMix(PalettesColor.PINE_GREEN, PalettesColor.GREEN, PalettesColor.BLACK);
   Object PAINT_SEA_GREEN = this.paintMix(PalettesColor.SEA_GREEN, PalettesColor.CYAN, PalettesColor.BLACK);
   Object PAINT_TURQUOISE = this.paintMix(PalettesColor.TURQUOISE, PalettesColor.CYAN, PalettesColor.WHITE);
   Object PAINT_ROYAL_BLUE = this.paintMix(PalettesColor.ROYAL_BLUE, PalettesColor.BLUE, PalettesColor.BLACK);
   Object PAINT_ORANGE_SECONDARY = this.paintMix$(PalettesColor.ORANGE, PalettesColor.RED, PalettesColor.YELLOW);
   Object PAINT_LIME_SECONDARY = this.paintMix$(PalettesColor.LIME, PalettesColor.GREEN, PalettesColor.WHITE);
   Object PAINT_CYAN_SECONDARY = this.paintMix$(PalettesColor.CYAN, PalettesColor.BLUE, PalettesColor.GREEN);
   Object PAINT_LIGHT_BLUE_SECONDARY = this.paintMix$(PalettesColor.LIGHT_BLUE, PalettesColor.BLUE, PalettesColor.WHITE);
   Object PAINT_PURPLE_SECONDARY = this.paintMix$(PalettesColor.PURPLE, PalettesColor.BLUE, PalettesColor.RED);
   Object PAINT_MAGENTA_SECONDARY = this.paintMix$(PalettesColor.MAGENTA, PalettesColor.PURPLE, PalettesColor.PINK);
   Object PAINT_PINK_SECONDARY = this.paintMix$(PalettesColor.PINK, PalettesColor.RED, PalettesColor.WHITE);
   Object PAINT_LIGHT_GRAY_SECONDARY = this.paintMix$(PalettesColor.LIGHT_GRAY, PalettesColor.GRAY, PalettesColor.WHITE);
   Object PAINT_GRAY_SECONDARY = this.paintMix$(PalettesColor.GRAY, PalettesColor.BLACK, PalettesColor.WHITE);

   public RailwaysMixingRecipeGen(PackOutput output, CompletableFuture<Provider> lookupProvider) {
      super(output, lookupProvider, "railways");

      for (CRPalettes.Styles style : CRPalettes.Styles.values()) {
         for (PalettesColor color : PalettesColor.values()) {
            if (!color.isNetherite()) {
               PalettesColor finalColor = color;
               CRPalettes.Styles finalStyle = style;
               this.createWithDeferredId(
                  () -> {
                     ResourceLocation loc = Railways.asResource(
                        "palettes/dyeing/" + BuiltInRegistries.BLOCK.getKey((Block)finalStyle.get(finalColor).get()).getPath()
                     );
                     if (finalStyle != CRPalettes.Styles.FLYWHEEL) {
                        EmiRecipeDefaultsGen.DEFAULT_RECIPES.add(Railways.asResource(this.getRecipeType().getId().getPath() + "/" + loc.getPath()));
                     }

                     return loc;
                  },
                  b -> (Builder)((Builder)((Builder)b.require(style.dyeGroupTag)).require(RailwaysRecipeProvider.Ingredients.palettesPaint(color, 125L)))
                     .output(style.get(color))
               );
            }
         }
      }
   }

   private Supplier<ResourceLocation> paintLoc(PalettesColor color) {
      return () -> {
         ResourceLocation loc = Railways.asResource("palettes/dye/" + color.getSerializedName());
         EmiRecipeDefaultsGen.DEFAULT_RECIPES.add(Railways.asResource(this.getRecipeType().getId().getPath() + "/" + loc.getPath()));
         return loc;
      };
   }

   private Object paintDye(PalettesColor color, DyeColor dyeColor) {
      return this.createWithDeferredId(this.paintLoc(color), b -> {
         b.require(RailwaysRecipeProvider.Ingredients.dye(dyeColor));
         b.require(RailwaysRecipeProvider.Ingredients.bindingAgent());
         b.require(Fluids.WATER, (int)FluidUnits.bucket());
         FluidUtils.addFluidOutput(b, CRFluids.paintSource(), FluidUnits.bucket(), PaintFluid.setColor(new CompoundTag(), color));
         return b;
      });
   }

   private Object paintStone(PalettesColor color, AllPaletteStoneTypes stoneType) {
      return this.createWithDeferredId(this.paintLoc(color), b -> {
         b.require((ItemLike)stoneType.getBaseBlock().get());
         b.require(RailwaysRecipeProvider.Ingredients.bindingAgent());
         b.require(Fluids.WATER, (int)FluidUnits.bucket());
         b.requiresHeat(HeatCondition.HEATED);
         FluidUtils.addFluidOutput(b, CRFluids.paintSource(), FluidUnits.bucket(), PaintFluid.setColor(new CompoundTag(), color));
         return b;
      });
   }

   private Object paintMix(PalettesColor result, PalettesColor colorA, PalettesColor colorB, boolean makeDefault) {
      return this.createWithDeferredId(
         () -> {
            ResourceLocation loc = Railways.asResource(
               "palettes/dye/" + result.getSerializedName() + "_from_" + colorA.getSerializedName() + "_" + colorB.getSerializedName()
            );
            if (makeDefault) {
               EmiRecipeDefaultsGen.DEFAULT_RECIPES.add(Railways.asResource(this.getRecipeType().getId().getPath() + "/" + loc.getPath()));
            }

            return loc;
         },
         b -> {
            b.require(RailwaysRecipeProvider.Ingredients.palettesPaint(colorA, 125L));
            b.require(RailwaysRecipeProvider.Ingredients.palettesPaint(colorB, 125L));
            FluidUtils.addFluidOutput(b, CRFluids.paintSource(), 250L, PaintFluid.setColor(new CompoundTag(), result));
            return b;
         }
      );
   }

   private Object paintMix(PalettesColor result, PalettesColor colorA, PalettesColor colorB) {
      return this.paintMix(result, colorA, colorB, true);
   }

   private Object paintMix$(PalettesColor result, PalettesColor colorA, PalettesColor colorB) {
      return this.paintMix(result, colorA, colorB, false);
   }
}
