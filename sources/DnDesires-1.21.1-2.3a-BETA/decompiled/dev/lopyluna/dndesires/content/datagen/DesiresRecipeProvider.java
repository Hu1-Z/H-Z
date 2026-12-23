package dev.lopyluna.dndesires.content.datagen;

import com.simibubi.create.api.data.recipe.ProcessingRecipeGen;
import dev.lopyluna.dndesires.content.datagen.recipes.DragonBreathingFanRecipeGen;
import dev.lopyluna.dndesires.content.datagen.recipes.EmptyingRecipeGen;
import dev.lopyluna.dndesires.content.datagen.recipes.FillingRecipeGen;
import dev.lopyluna.dndesires.content.datagen.recipes.FreezingFanRecipeGen;
import dev.lopyluna.dndesires.content.datagen.recipes.HydraulicRecipeGen;
import dev.lopyluna.dndesires.content.datagen.recipes.ItemApplicationRecipeGen;
import dev.lopyluna.dndesires.content.datagen.recipes.MixingRecipeGen;
import dev.lopyluna.dndesires.content.datagen.recipes.SandingFanRecipeGen;
import dev.lopyluna.dndesires.content.datagen.recipes.SeethingFanRecipeGen;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import org.jetbrains.annotations.NotNull;

public class DesiresRecipeProvider extends RecipeProvider {
   static final List<ProcessingRecipeGen<?, ?, ?>> GENERATORS = new ArrayList<>();
   protected final List<DesiresRecipeProvider.GeneratedRecipe> all = new ArrayList<>();

   public DesiresRecipeProvider(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries);
   }

   public static void registerAllProcessing(DataGenerator gen, PackOutput output, CompletableFuture<Provider> registries) {
      GENERATORS.add(new EmptyingRecipeGen(output, registries));
      GENERATORS.add(new FillingRecipeGen(output, registries));
      GENERATORS.add(new MixingRecipeGen(output, registries));
      GENERATORS.add(new HydraulicRecipeGen(output, registries));
      GENERATORS.add(new ItemApplicationRecipeGen(output, registries));
      GENERATORS.add(new DragonBreathingFanRecipeGen(output, registries));
      GENERATORS.add(new FreezingFanRecipeGen(output, registries));
      GENERATORS.add(new SandingFanRecipeGen(output, registries));
      GENERATORS.add(new SeethingFanRecipeGen(output, registries));
      gen.addProvider(true, new DataProvider() {
         @NotNull
         public String getName() {
            return "DnDesires's Processing Recipes";
         }

         @NotNull
         public CompletableFuture<?> run(@NotNull CachedOutput dc) {
            return CompletableFuture.allOf(DesiresRecipeProvider.GENERATORS.stream().map(genx -> genx.run(dc)).toArray(CompletableFuture[]::new));
         }
      });
   }

   protected void buildRecipes(@NotNull RecipeOutput pRecipeOutput) {
      this.all.forEach(c -> c.register(pRecipeOutput));
   }

   protected DesiresRecipeProvider.GeneratedRecipe register(DesiresRecipeProvider.GeneratedRecipe recipe) {
      this.all.add(recipe);
      return recipe;
   }

   @FunctionalInterface
   public interface GeneratedRecipe {
      void register(RecipeOutput var1);
   }
}
