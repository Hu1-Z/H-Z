package com.mrh0.createaddition.datagen.RecipeProvider;

import com.mrh0.createaddition.datagen.TagProvider.CATagRegister;
import com.mrh0.createaddition.index.CAFluids;
import com.mrh0.createaddition.index.CAItems;
import com.simibubi.create.AllItems;
import com.simibubi.create.api.data.recipe.MixingRecipeGen;
import com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe.Builder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.NotCondition;
import net.neoforged.neoforge.common.conditions.TagEmptyCondition;

public class CAMixingRecipeGen extends MixingRecipeGen {
   GeneratedRecipe BIO_ETHANOL = this.create(
      ResourceLocation.fromNamespaceAndPath("createaddition", "bioethanol"),
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)b.require(Items.SUGAR)).require(AllItems.CINDER_FLOUR)).require(CAItems.BIOMASS))
            .require(CAItems.BIOMASS))
         .output(CAFluids.BIOETHANOL.getSource().getSource(), 125)
   );
   GeneratedRecipe BIOMASS_FROM_CROPS = this.makeBiomassRecipe("biomass_from_crops", net.neoforged.neoforge.common.Tags.Items.CROPS, 2);
   GeneratedRecipe BIOMASS_FROM_FLOWERS = this.makeBiomassRecipe("biomass_from_flowers", ItemTags.FLOWERS, 2);
   GeneratedRecipe BIOMASS_FROM_HONEYCOMB = this.makeBiomassRecipe("biomass_from_honeycomb", Items.HONEYCOMB, 1);
   GeneratedRecipe BIOMASS_FROM_LEAVES = this.makeBiomassRecipe("biomass_from_leaves", ItemTags.LEAVES, 3);
   GeneratedRecipe BIOMASS_FROM_PLANT_FOODS = this.makeBiomassRecipe("biomass_from_plant_foods", CATagRegister.Items.PLANT_FOODS, 2);
   GeneratedRecipe BIOMASS_FROM_PLANTS = this.makeBiomassRecipe("biomass_from_plants", CATagRegister.Items.PLANTS, 3);
   GeneratedRecipe BIOMASS_FROM_SAPLINGS = this.makeBiomassRecipe("biomass_from_saplings", ItemTags.SAPLINGS, 3);
   GeneratedRecipe BIOMASS_FROM_STRICKS = this.makeBiomassRecipe("biomass_from_stricks", Items.STICK, 8);
   GeneratedRecipe ELECTRUM = this.create(
      ResourceLocation.fromNamespaceAndPath("createaddition", "electrum"),
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)b.requiresHeat(HeatCondition.HEATED)).require(CATagRegister.Items.commonTags("ingots", "gold")))
               .require(CATagRegister.Items.commonTags("ingots", "silver")))
            .output(CAItems.ELECTRUM_INGOT, 2))
         .withCondition(new NotCondition(new TagEmptyCondition(CATagRegister.Items.commonTags("ingots", "silver"))))
   );
   GeneratedRecipe NETHERRACK = this.create(
      ResourceLocation.fromNamespaceAndPath("createaddition", "netherrack"),
      b -> (Builder)((Builder)((Builder)((Builder)b.require(net.neoforged.neoforge.common.Tags.Items.COBBLESTONES)).require(AllItems.CINDER_FLOUR))
            .require(FluidTags.LAVA, 25))
         .output(Items.NETHERRACK)
   );

   public CAMixingRecipeGen(PackOutput generator, CompletableFuture<Provider> registries) {
      super(generator, registries, "createaddition");
   }

   private GeneratedRecipe makeBiomassRecipe(String recipeName, ItemLike itemLike, int amount) {
      return this.create(ResourceLocation.fromNamespaceAndPath("createaddition", recipeName), b -> {
         ((Builder)((Builder)b.require(CATagRegister.Fluids.PLANTOIL, 100)).output(CAItems.BIOMASS)).requiresHeat(HeatCondition.HEATED);

         for (int i = 0; i < amount; i++) {
            b.require(itemLike);
         }

         return b;
      });
   }

   private GeneratedRecipe makeBiomassRecipe(String recipeName, TagKey<Item> tag, int amount) {
      return this.create(ResourceLocation.fromNamespaceAndPath("createaddition", recipeName), b -> {
         ((Builder)((Builder)b.require(CATagRegister.Fluids.PLANTOIL, 100)).output(CAItems.BIOMASS)).requiresHeat(HeatCondition.HEATED);

         for (int i = 0; i < amount; i++) {
            b.require(tag);
         }

         return b;
      });
   }
}
