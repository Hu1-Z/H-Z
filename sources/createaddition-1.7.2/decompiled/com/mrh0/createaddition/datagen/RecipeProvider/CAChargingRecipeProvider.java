package com.mrh0.createaddition.datagen.RecipeProvider;

import com.mrh0.createaddition.CreateAddition;
import com.mrh0.createaddition.datagen.RecipeGen.ChargingRecipeGen;
import com.mrh0.createaddition.index.CABlocks;
import com.mrh0.createaddition.index.CAItems;
import com.mrh0.createaddition.recipe.charging.ChargingRecipe;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;
import com.simibubi.create.foundation.block.CopperBlockSet.BlockVariant;
import com.simibubi.create.foundation.block.CopperBlockSet.SlabVariant;
import com.simibubi.create.foundation.block.CopperBlockSet.StairVariant;
import com.simibubi.create.foundation.block.CopperBlockSet.Variant;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;

public class CAChargingRecipeProvider extends ChargingRecipeGen {
   int BASE_COST = 2000;
   int BASE_RATE = 360;
   GeneratedRecipe CHANNELING = this.create(
      CreateAddition.asResource(Enchantments.CHANNELING.location().getPath()),
      b -> ((ChargingRecipe.Builder)b.require(Items.BOOK))
         .enchantedOutput(new ItemStack(Items.ENCHANTED_BOOK), Enchantments.CHANNELING, this.provider)
         .energy(1000000)
         .maxChargeRate(this.BASE_RATE)
   );
   GeneratedRecipe ELECTRUM_NUGGET = this.create(
      "electrify_gold_nugget",
      b -> ((ChargingRecipe.Builder)((ChargingRecipe.Builder)b.require(Items.GOLD_NUGGET)).output(CAItems.ELECTRUM_NUGGET))
         .energy(this.BASE_COST * 2)
         .maxChargeRate(this.BASE_RATE)
   );
   GeneratedRecipe ELECTRUM_INGOT = this.create(
      "electrify_gold_ingot",
      b -> ((ChargingRecipe.Builder)((ChargingRecipe.Builder)b.require(Items.GOLD_INGOT)).output(CAItems.ELECTRUM_INGOT))
         .energy(this.BASE_COST * 2 * 9)
         .maxChargeRate(this.BASE_RATE)
   );
   GeneratedRecipe ELECTRUM_SHEET = this.create(
      "electrify_gold_sheet",
      b -> ((ChargingRecipe.Builder)((ChargingRecipe.Builder)b.require(AllItems.GOLDEN_SHEET)).output(CAItems.ELECTRUM_SHEET))
         .energy(this.BASE_COST * 2 * 9)
         .maxChargeRate(this.BASE_RATE)
   );
   GeneratedRecipe ELECTRUM_ROD = this.create(
      "electrify_gold_rod",
      b -> ((ChargingRecipe.Builder)((ChargingRecipe.Builder)b.require(CAItems.GOLD_ROD)).output(CAItems.ELECTRUM_ROD))
         .energy(this.BASE_COST * 9)
         .maxChargeRate(this.BASE_RATE)
   );
   GeneratedRecipe ELECTRUM_WIRE = this.create(
      "electrify_gold_wire",
      b -> ((ChargingRecipe.Builder)((ChargingRecipe.Builder)b.require(CAItems.GOLD_WIRE)).output(CAItems.ELECTRUM_WIRE))
         .energy(this.BASE_COST * 9)
         .maxChargeRate(this.BASE_RATE)
   );
   GeneratedRecipe ELECTRUM_BLOCK = this.create(
      "electrify_gold_block",
      b -> ((ChargingRecipe.Builder)((ChargingRecipe.Builder)b.require(Items.GOLD_BLOCK)).output(CABlocks.ELECTRUM_BLOCK))
         .energy(this.BASE_COST * 2 * 9 * 9)
         .maxChargeRate(this.BASE_RATE)
   );
   GeneratedRecipe OXIDIZED_COPPER = this.deoxidize(Blocks.OXIDIZED_COPPER);
   GeneratedRecipe OXIDIZED_CHISELED_COPPER = this.deoxidize(Blocks.OXIDIZED_CHISELED_COPPER);
   GeneratedRecipe OXIDIZED_COPPER_BULB = this.deoxidize(Blocks.OXIDIZED_COPPER_BULB);
   GeneratedRecipe OXIDIZED_COPPER_DOOR = this.deoxidize(Blocks.OXIDIZED_COPPER_DOOR);
   GeneratedRecipe OXIDIZED_COPPER_GRATE = this.deoxidize(Blocks.OXIDIZED_COPPER_GRATE);
   GeneratedRecipe OXIDIZED_COPPER_TRAPDOOR = this.deoxidize(Blocks.OXIDIZED_COPPER_TRAPDOOR);
   GeneratedRecipe OXIDIZED_CUT_COPPER = this.deoxidize(Blocks.OXIDIZED_CUT_COPPER);
   GeneratedRecipe OXIDIZED_CUT_COPPER_SLAB = this.deoxidize(Blocks.OXIDIZED_CUT_COPPER_SLAB);
   GeneratedRecipe OXIDIZED_CUT_COPPER_STAIRS = this.deoxidize(Blocks.OXIDIZED_CUT_COPPER_STAIRS);
   GeneratedRecipe WEATHERED_COPPER = this.deoxidize(Blocks.WEATHERED_COPPER);
   GeneratedRecipe WEATHERED_CHISELED_COPPER = this.deoxidize(Blocks.WEATHERED_CHISELED_COPPER);
   GeneratedRecipe WEATHERED_COPPER_BULB = this.deoxidize(Blocks.WEATHERED_COPPER_BULB);
   GeneratedRecipe WEATHERED_COPPER_DOOR = this.deoxidize(Blocks.WEATHERED_COPPER_DOOR);
   GeneratedRecipe WEATHERED_COPPER_GRATE = this.deoxidize(Blocks.WEATHERED_COPPER_GRATE);
   GeneratedRecipe WEATHERED_COPPER_TRAPDOOR = this.deoxidize(Blocks.WEATHERED_COPPER_TRAPDOOR);
   GeneratedRecipe WEATHERED_CUT_COPPER = this.deoxidize(Blocks.WEATHERED_CUT_COPPER);
   GeneratedRecipe WEATHERED_CUT_COPPER_SLAB = this.deoxidize(Blocks.WEATHERED_CUT_COPPER_SLAB);
   GeneratedRecipe WEATHERED_CUT_COPPER_STAIRS = this.deoxidize(Blocks.WEATHERED_CUT_COPPER_STAIRS);
   GeneratedRecipe EXPOSED_COPPER = this.deoxidize(Blocks.EXPOSED_COPPER);
   GeneratedRecipe EXPOSED_CHISELED_COPPER = this.deoxidize(Blocks.EXPOSED_CHISELED_COPPER);
   GeneratedRecipe EXPOSED_COPPER_BULB = this.deoxidize(Blocks.EXPOSED_COPPER_BULB);
   GeneratedRecipe EXPOSED_COPPER_DOOR = this.deoxidize(Blocks.EXPOSED_COPPER_DOOR);
   GeneratedRecipe EXPOSED_COPPER_GRATE = this.deoxidize(Blocks.EXPOSED_COPPER_GRATE);
   GeneratedRecipe EXPOSED_COPPER_TRAPDOOR = this.deoxidize(Blocks.EXPOSED_COPPER_TRAPDOOR);
   GeneratedRecipe EXPOSED_CUT_COPPER = this.deoxidize(Blocks.EXPOSED_CUT_COPPER);
   GeneratedRecipe EXPOSED_CUT_COPPER_SLAB = this.deoxidize(Blocks.EXPOSED_CUT_COPPER_SLAB);
   GeneratedRecipe EXPOSED_CUT_COPPER_STAIRS = this.deoxidize(Blocks.EXPOSED_CUT_COPPER_STAIRS);
   GeneratedRecipe CREATE_BLOCK = this.buildCreateDeoxidizeVariants(BlockVariant.INSTANCE);
   GeneratedRecipe CREATE_STAIR = this.buildCreateDeoxidizeVariants(StairVariant.INSTANCE);
   GeneratedRecipe CREATE_SLAB = this.buildCreateDeoxidizeVariants(SlabVariant.INSTANCE);

   public CAChargingRecipeProvider(PackOutput output, CompletableFuture<Provider> registries, String defaultNamespace) {
      super(output, registries, defaultNamespace);
   }

   public GeneratedRecipe buildCreateDeoxidizeVariants(Variant<?> variant) {
      this.deoxidize(
         (Block)AllBlocks.COPPER_SHINGLES.get(variant, WeatherState.OXIDIZED, false).get(),
         (Block)AllBlocks.COPPER_SHINGLES.get(variant, WeatherState.WEATHERED, false).get()
      );
      this.deoxidize(
         (Block)AllBlocks.COPPER_SHINGLES.get(variant, WeatherState.WEATHERED, false).get(),
         (Block)AllBlocks.COPPER_SHINGLES.get(variant, WeatherState.EXPOSED, false).get()
      );
      this.deoxidize(
         (Block)AllBlocks.COPPER_SHINGLES.get(variant, WeatherState.EXPOSED, false).get(),
         (Block)AllBlocks.COPPER_SHINGLES.get(variant, WeatherState.UNAFFECTED, false).get()
      );
      this.deoxidize(
         (Block)AllBlocks.COPPER_TILES.get(variant, WeatherState.OXIDIZED, false).get(),
         (Block)AllBlocks.COPPER_TILES.get(variant, WeatherState.WEATHERED, false).get()
      );
      this.deoxidize(
         (Block)AllBlocks.COPPER_TILES.get(variant, WeatherState.WEATHERED, false).get(),
         (Block)AllBlocks.COPPER_TILES.get(variant, WeatherState.EXPOSED, false).get()
      );
      return this.deoxidize(
         (Block)AllBlocks.COPPER_TILES.get(variant, WeatherState.EXPOSED, false).get(),
         (Block)AllBlocks.COPPER_TILES.get(variant, WeatherState.UNAFFECTED, false).get()
      );
   }
}
