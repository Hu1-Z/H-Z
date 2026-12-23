package dev.lopyluna.dndesires.content.datagen.recipes;

import com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;
import dev.lopyluna.dndesires.content.datagen.base_gens.DragonBreathingRecipeGen;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public final class DragonBreathingFanRecipeGen extends DragonBreathingRecipeGen {
   GeneratedRecipe CHORUS_FRUIT = this.convert(Items.APPLE, Items.CHORUS_FRUIT, 0.5F);
   GeneratedRecipe END_STONE = this.convert(Items.DEEPSLATE, Items.END_STONE);
   GeneratedRecipe DRAGON_BREATH = this.convert(Items.GLASS_BOTTLE, Items.DRAGON_BREATH);
   GeneratedRecipe ENDER_PEARL = this.convert(Items.MAGMA_CREAM, Items.ENDER_PEARL, 0.15F);
   GeneratedRecipe CRYING_OBSIDIAN = this.convert(Items.OBSIDIAN, Items.CRYING_OBSIDIAN);

   public DragonBreathingFanRecipeGen(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries, "dndesires");
   }

   public static Ingredient items(ItemLike... items) {
      return Ingredient.of(items);
   }
}
