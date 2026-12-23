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
import net.minecraft.world.level.material.FlowingFluid;

public final class FillingRecipeGen extends com.simibubi.create.api.data.recipe.FillingRecipeGen {
   GeneratedRecipe CHOCOLATE = this.create(
      "chocolate",
      b -> (Builder)((Builder)((Builder)b.require((FlowingFluid)DesiresFluids.CHOCOLATE_MILKSHAKE.get(), 250)).require(Items.GLASS_BOTTLE))
         .output(DesiresItems.CHOCOLATE_MILKSHAKE)
   );
   GeneratedRecipe VANILLA = this.create(
      "vanilla",
      b -> (Builder)((Builder)((Builder)b.require((FlowingFluid)DesiresFluids.VANILLA_MILKSHAKE.get(), 250)).require(Items.GLASS_BOTTLE))
         .output(DesiresItems.VANILLA_MILKSHAKE)
   );
   GeneratedRecipe STRAWBERRY = this.create(
      "strawberry",
      b -> (Builder)((Builder)((Builder)b.require((FlowingFluid)DesiresFluids.STRAWBERRY_MILKSHAKE.get(), 250)).require(Items.GLASS_BOTTLE))
         .output(DesiresItems.STRAWBERRY_MILKSHAKE)
   );
   GeneratedRecipe GLOWBERRY = this.create(
      "glowberry",
      b -> (Builder)((Builder)((Builder)b.require((FlowingFluid)DesiresFluids.GLOWBERRY_MILKSHAKE.get(), 250)).require(Items.GLASS_BOTTLE))
         .output(DesiresItems.GLOWBERRY_MILKSHAKE)
   );
   GeneratedRecipe PUMPKIN = this.create(
      "pumpkin",
      b -> (Builder)((Builder)((Builder)b.require((FlowingFluid)DesiresFluids.PUMPKIN_MILKSHAKE.get(), 250)).require(Items.GLASS_BOTTLE))
         .output(DesiresItems.PUMPKIN_MILKSHAKE)
   );

   public FillingRecipeGen(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries, "dndesires");
   }

   public static Ingredient items(ItemLike... items) {
      return Ingredient.of(items);
   }
}
