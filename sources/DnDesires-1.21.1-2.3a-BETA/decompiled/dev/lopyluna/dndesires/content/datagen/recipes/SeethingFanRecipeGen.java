package dev.lopyluna.dndesires.content.datagen.recipes;

import com.simibubi.create.AllItems;
import com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;
import com.simibubi.create.foundation.data.recipe.CommonMetal;
import dev.lopyluna.dndesires.content.datagen.base_gens.SeethingRecipeGen;
import dev.lopyluna.dndesires.register.DesiresItems;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public final class SeethingFanRecipeGen extends SeethingRecipeGen {
   GeneratedRecipe ENDER_EYE = this.convert(Items.ENDER_PEARL, Items.ENDER_EYE);
   GeneratedRecipe MAGMA_BLOCK = this.convert(Items.NETHERRACK, Items.MAGMA_BLOCK);
   GeneratedRecipe MAGMA_CREAM = this.convert(Items.SLIME_BALL, Items.MAGMA_CREAM);
   GeneratedRecipe LAPIS_LAZULI_SHARD = this.convert(Items.CALCITE, DesiresItems.LAPIS_LAZULI_SHARD, 0.75F);
   GeneratedRecipe DIAMOND_SHARD_FROM_BLOCK = this.convert(Items.COAL_BLOCK, DesiresItems.DIAMOND_SHARD, 0.25F);
   GeneratedRecipe DIAMOND_SHARD_FROM_ORE = this.convert(Items.DEEPSLATE_COAL_ORE, DesiresItems.DIAMOND_SHARD, 0.75F);
   GeneratedRecipe NETHERITE_SCRAP = this.convert(Items.ANCIENT_DEBRIS, Items.NETHERITE_SCRAP, Items.NETHERITE_SCRAP, 0.15F);
   GeneratedRecipe CRUSHED_COPPER = this.crushedOre(AllItems.CRUSHED_COPPER, Items.COPPER_INGOT, Items.COPPER_INGOT, 0.5F);
   GeneratedRecipe CRUSHED_ZINC = this.crushedOre(AllItems.CRUSHED_ZINC, AllItems.ZINC_INGOT, AllItems.ZINC_INGOT, 0.25F);
   GeneratedRecipe CRUSHED_GOLD = this.crushedOre(AllItems.CRUSHED_GOLD, Items.GOLD_INGOT, Items.GOLD_INGOT, 0.5F);
   GeneratedRecipe CRUSHED_IRON = this.crushedOre(AllItems.CRUSHED_IRON, Items.IRON_INGOT, Items.IRON_INGOT, 0.75F);
   GeneratedRecipe CRUSHED_OSMIUM = this.moddedCrushedOre(CommonMetal.OSMIUM, AllItems.CRUSHED_OSMIUM::get, "ingot", 0.5F);
   GeneratedRecipe CRUSHED_PLATINUM = this.moddedCrushedOre(CommonMetal.PLATINUM, AllItems.CRUSHED_PLATINUM::get, "ingot", 0.25F);
   GeneratedRecipe CRUSHED_SILVER = this.moddedCrushedOre(CommonMetal.SILVER, AllItems.CRUSHED_SILVER::get, "ingot", 0.25F);
   GeneratedRecipe CRUSHED_TIN = this.moddedCrushedOre(CommonMetal.TIN, AllItems.CRUSHED_TIN::get, "ingot", 0.75F);
   GeneratedRecipe CRUSHED_LEAD = this.moddedCrushedOre(CommonMetal.LEAD, AllItems.CRUSHED_LEAD::get, "ingot", 0.5F);
   GeneratedRecipe CRUSHED_QUICKSILVER = this.moddedCrushedOre(CommonMetal.QUICKSILVER, AllItems.CRUSHED_QUICKSILVER::get, "ingot", 0.5F);
   GeneratedRecipe CRUSHED_BAUXITE = this.moddedCrushedOre(CommonMetal.ALUMINUM, AllItems.CRUSHED_BAUXITE::get, "ingot", 0.75F);
   GeneratedRecipe CRUSHED_URANIUM = this.moddedCrushedOre(CommonMetal.URANIUM, AllItems.CRUSHED_URANIUM::get, "ingot", 0.25F);
   GeneratedRecipe CRUSHED_NICKEL = this.moddedCrushedOre(CommonMetal.NICKEL, AllItems.CRUSHED_NICKEL::get, "ingot", 0.5F);

   public SeethingFanRecipeGen(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries, "dndesires");
   }

   public static Ingredient items(ItemLike... items) {
      return Ingredient.of(items);
   }
}
