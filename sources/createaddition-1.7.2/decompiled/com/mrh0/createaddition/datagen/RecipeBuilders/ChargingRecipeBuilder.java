package com.mrh0.createaddition.datagen.RecipeBuilders;

import com.mrh0.createaddition.CreateAddition;
import com.mrh0.createaddition.recipe.charging.ChargingRecipe;
import com.mrh0.createaddition.recipe.charging.ChargingRecipeParams;
import java.util.Optional;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.DataMapHooks;

public class ChargingRecipeBuilder extends CARecipeBuilder {
   protected Ingredient ingredient = Ingredient.EMPTY;
   protected int energy = 0;
   protected int maxChargeRate = 0;

   public ChargingRecipeBuilder(ItemStack result) {
      super(result);
   }

   public static ChargingRecipeBuilder charging(ItemStack itemStack) {
      return new ChargingRecipeBuilder(itemStack);
   }

   public static ChargingRecipeBuilder charging(ItemLike result, int count) {
      return charging(new ItemStack(result, count));
   }

   public static ChargingRecipeBuilder charging(ItemLike result) {
      return charging(new ItemStack(result));
   }

   public static ChargingRecipeBuilder charging(Item result, int count) {
      return charging(new ItemStack(result, count));
   }

   public static ChargingRecipeBuilder charging(Item result) {
      return charging(new ItemStack(result));
   }

   public static ChargingRecipeBuilder charging(ItemStack item, ResourceKey<Enchantment> enchantmentKey, Provider provider) {
      item.enchant(provider.holderOrThrow(enchantmentKey), 1);
      return charging(item);
   }

   public static ChargingRecipeBuilder deoxidize(Block block) {
      Optional<Block> deoxidizedBlock = Optional.ofNullable(DataMapHooks.getPreviousOxidizedStage(block));
      if (deoxidizedBlock.isEmpty()) {
         CreateAddition.LOGGER.error("Cannot de-oxidize {}", block);
      }

      return charging((ItemLike)deoxidizedBlock.get()).require(Ingredient.of(new ItemLike[]{block})).energy(4000).maxChargeRate(200);
   }

   public static ChargingRecipeBuilder deoxidize(Block block, Block deoxidizedBlock) {
      return charging(deoxidizedBlock).require(Ingredient.of(new ItemLike[]{block})).energy(4000).maxChargeRate(200);
   }

   public ChargingRecipeBuilder require(Ingredient ingredient) {
      this.ingredient = ingredient;
      return this;
   }

   public ChargingRecipeBuilder require(ItemLike item) {
      this.require(Ingredient.of(new ItemLike[]{item}));
      return this;
   }

   public ChargingRecipeBuilder require(ItemStack item) {
      this.require(Ingredient.of(new ItemStack[]{item}));
      return this;
   }

   public ChargingRecipeBuilder require(ItemLike item, int count) {
      for (int i = 0; i < count; i++) {
         this.require(Ingredient.of(new ItemLike[]{item}));
      }

      return this;
   }

   public ChargingRecipeBuilder energy(int energy) {
      this.energy = energy;
      return this;
   }

   public ChargingRecipeBuilder maxChargeRate(int maxChargeRate) {
      this.maxChargeRate = maxChargeRate;
      return this;
   }

   public void save(RecipeOutput recipeOutput, ResourceLocation resourceLocation) {
      ChargingRecipe chargingRecipe = new ChargingRecipe(new ChargingRecipeParams());
      recipeOutput.accept(resourceLocation.withPrefix("charging/"), chargingRecipe, null);
   }

   public void save(RecipeOutput recipeOutput) {
      this.save(recipeOutput, BuiltInRegistries.ITEM.getKey(this.result.getItem()).getPath());
   }

   public void save(RecipeOutput recipeOutput, String id) {
      this.save(recipeOutput, ResourceLocation.fromNamespaceAndPath("createaddition", id));
   }
}
