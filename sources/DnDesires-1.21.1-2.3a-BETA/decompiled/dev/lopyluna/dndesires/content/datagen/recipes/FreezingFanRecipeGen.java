package dev.lopyluna.dndesires.content.datagen.recipes;

import com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;
import dev.lopyluna.dndesires.content.datagen.base_gens.FreezingRecipeGen;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public final class FreezingFanRecipeGen extends FreezingRecipeGen {
   GeneratedRecipe PACKED_ICE = this.convert(Items.ICE, Items.PACKED_ICE);
   GeneratedRecipe BLUE_ICE = this.convert(Items.PACKED_ICE, Items.BLUE_ICE);
   GeneratedRecipe POWDER_SNOW_BUCKET = this.convert(Items.WATER_BUCKET, Items.POWDER_SNOW_BUCKET);
   GeneratedRecipe SLIME_BALL = this.convert(Items.MAGMA_CREAM, Items.SLIME_BALL);
   GeneratedRecipe SNOW_BLOCK = this.convert(Items.SNOWBALL, Items.SNOW_BLOCK);
   GeneratedRecipe OBSIDIAN = this.convert(Items.CRYING_OBSIDIAN, Items.OBSIDIAN);

   public FreezingFanRecipeGen(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries, "dndesires");
   }

   public static Ingredient items(ItemLike... items) {
      return Ingredient.of(items);
   }
}
