package com.railwayteam.railways.base.data.recipe.processing;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.base.data.compat.emi.EmiRecipeDefaultsGen;
import com.railwayteam.railways.base.data.recipe.RailwaysRecipeProvider;
import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.registry.CRPalettes;
import com.simibubi.create.api.data.recipe.ItemApplicationRecipeGen;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe.Builder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;

public class RailwaysItemApplicationRecipeGen extends ItemApplicationRecipeGen {
   public RailwaysItemApplicationRecipeGen(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries, "railways");

      for (PalettesColor color : PalettesColor.values()) {
         this.createWithDeferredId(
            () -> Railways.asResource("palettes/flywheels/" + color.getSerializedName()),
            b -> {
               ((Builder)((Builder)b.require(RailwaysRecipeProvider.Ingredients.flywheel())).require(CRPalettes.Styles.RIVETED.get(color)))
                  .output(CRPalettes.Styles.FLYWHEEL.get(color));
               EmiRecipeDefaultsGen.DEFAULT_RECIPES
                  .add(Railways.asResource(this.getRecipeType().getId().getPath() + "/palettes/flywheels/" + color.getSerializedName()));
               return b;
            }
         );
      }
   }
}
