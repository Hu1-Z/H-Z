package dev.lopyluna.dndesires.content.datagen.base_gens;

import com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe.Builder;
import dev.lopyluna.dndesires.content.datagen.recipes.helper.FanProcessingRecipeGen;
import dev.lopyluna.dndesires.content.recipes.DragonBreathingRecipe;
import dev.lopyluna.dndesires.register.DesiresRecipeTypes;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.createmod.catnip.registry.RegisteredObjectsHelper;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public class DragonBreathingRecipeGen extends FanProcessingRecipeGen<DragonBreathingRecipe> {
   @Override
   public GeneratedRecipe convert(ItemLike input, ItemLike result) {
      return this.convert(() -> Ingredient.of(new ItemLike[]{input}), () -> result);
   }

   @Override
   public GeneratedRecipe convert(Supplier<Ingredient> input, Supplier<ItemLike> result) {
      return this.create(
         this.asResource(RegisteredObjectsHelper.getKeyOrThrow(result.get().asItem()).getPath()),
         p -> (Builder)((Builder)p.withItemIngredients(new Ingredient[]{input.get()})).output(result.get())
      );
   }

   public DragonBreathingRecipeGen(PackOutput output, CompletableFuture<Provider> registries, String defaultNamespace) {
      super(output, registries, defaultNamespace);
   }

   protected DesiresRecipeTypes getRecipeType() {
      return DesiresRecipeTypes.DRAGON_BREATHING;
   }
}
