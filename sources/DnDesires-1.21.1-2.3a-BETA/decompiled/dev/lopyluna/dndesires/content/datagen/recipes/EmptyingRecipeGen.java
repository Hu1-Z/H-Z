package dev.lopyluna.dndesires.content.datagen.recipes;

import com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe.Builder;
import dev.lopyluna.dndesires.register.DesiresFluids;
import dev.lopyluna.dndesires.register.DesiresItems;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;

public final class EmptyingRecipeGen extends com.simibubi.create.api.data.recipe.EmptyingRecipeGen {
   GeneratedRecipe CHOCOLATE = this.create(
      "chocolate",
      b -> (Builder)((Builder)((Builder)b.output((Fluid)DesiresFluids.CHOCOLATE_MILKSHAKE.get(), 250)).output(Items.GLASS_BOTTLE))
         .require(DesiresItems.CHOCOLATE_MILKSHAKE)
   );
   GeneratedRecipe VANILLA = this.create(
      "vanilla",
      b -> (Builder)((Builder)((Builder)b.output((Fluid)DesiresFluids.VANILLA_MILKSHAKE.get(), 250)).output(Items.GLASS_BOTTLE))
         .require(DesiresItems.VANILLA_MILKSHAKE)
   );
   GeneratedRecipe STRAWBERRY = this.create(
      "strawberry",
      b -> (Builder)((Builder)((Builder)b.output((Fluid)DesiresFluids.STRAWBERRY_MILKSHAKE.get(), 250)).output(Items.GLASS_BOTTLE))
         .require(DesiresItems.STRAWBERRY_MILKSHAKE)
   );
   GeneratedRecipe GLOWBERRY = this.create(
      "glowberry",
      b -> (Builder)((Builder)((Builder)b.output((Fluid)DesiresFluids.GLOWBERRY_MILKSHAKE.get(), 250)).output(Items.GLASS_BOTTLE))
         .require(DesiresItems.GLOWBERRY_MILKSHAKE)
   );
   GeneratedRecipe PUMPKIN = this.create(
      "pumpkin",
      b -> (Builder)((Builder)((Builder)b.output((Fluid)DesiresFluids.PUMPKIN_MILKSHAKE.get(), 250)).output(Items.GLASS_BOTTLE))
         .require(DesiresItems.PUMPKIN_MILKSHAKE)
   );

   public EmptyingRecipeGen(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries, "dndesires");
   }

   public static Ingredient items(ItemLike... items) {
      return Ingredient.of(items);
   }
}
