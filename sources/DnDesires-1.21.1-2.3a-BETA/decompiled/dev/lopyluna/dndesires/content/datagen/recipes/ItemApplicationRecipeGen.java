package dev.lopyluna.dndesires.content.datagen.recipes;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe.Builder;
import dev.lopyluna.dndesires.register.DesiresBlocks;
import dev.lopyluna.dndesires.register.DesiresTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public final class ItemApplicationRecipeGen extends com.simibubi.create.api.data.recipe.ItemApplicationRecipeGen {
   GeneratedRecipe OVERBURDEN = this.create(
      "overburden_casing",
      b -> (Builder)((Builder)((Builder)b.require(AllBlocks.ANDESITE_CASING)).require(DesiresTags.commonItemTag("plates/iron")))
         .output(DesiresBlocks.OVERBURDEN_CASING)
   );
   GeneratedRecipe INDUSTRIAL = this.create(
      "industrial_casing",
      b -> (Builder)((Builder)((Builder)b.require(AllBlocks.COPPER_CASING)).require(DesiresTags.commonItemTag("ingots/zinc")))
         .output(DesiresBlocks.INDUSTRIAL_CASING)
   );

   public ItemApplicationRecipeGen(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries, "dndesires");
   }

   public static Ingredient items(ItemLike... items) {
      return Ingredient.of(items);
   }
}
