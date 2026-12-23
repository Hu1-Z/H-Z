package com.mrh0.createaddition.datagen.RecipeProvider;

import com.mrh0.createaddition.datagen.RecipeGen.RollingRecipeGen;
import com.mrh0.createaddition.index.CAItems;
import com.simibubi.create.AllTags;
import com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe.Builder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class CARollingRecipeGen extends RollingRecipeGen {
   GeneratedRecipe COPPER_ROD = this.rodRolling((Item)CAItems.COPPER_ROD.get(), "copper");
   GeneratedRecipe COPPER_WIRE = this.wireRolling((Item)CAItems.COPPER_WIRE.get(), "copper");
   GeneratedRecipe ELECTRUM_ROD = this.rodRolling((Item)CAItems.ELECTRUM_ROD.get(), "electrum");
   GeneratedRecipe ELECTRUM_WIRE = this.wireRolling((Item)CAItems.ELECTRUM_WIRE.get(), "electrum");
   GeneratedRecipe GOLD_ROD = this.rodRolling((Item)CAItems.GOLD_ROD.get(), "gold");
   GeneratedRecipe GOLD_WIRE = this.wireRolling((Item)CAItems.GOLD_WIRE.get(), "gold");
   GeneratedRecipe IRON_ROD = this.rodRolling((Item)CAItems.IRON_ROD.get(), "iron");
   GeneratedRecipe IRON_WIRE = this.wireRolling((Item)CAItems.IRON_WIRE.get(), "iron");
   GeneratedRecipe BRASS_ROD = this.create("brass_rod", b -> (Builder)((Builder)b.require(AllTags.commonItemTag("ingots/brass"))).output(CAItems.BRASS_ROD, 2));
   GeneratedRecipe STRAW = this.create(() -> Items.BAMBOO, b -> (Builder)b.output(CAItems.STRAW));
   GeneratedRecipe STRAW2 = this.create(() -> Items.PAPER, b -> (Builder)b.output(CAItems.STRAW));

   public CARollingRecipeGen(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries, "createaddition");
   }

   private GeneratedRecipe wireRolling(Item wire, String metal) {
      return this.create(metal + "_plate", b -> (Builder)((Builder)b.require(AllTags.commonItemTag("plates/" + metal))).output(wire, 2));
   }

   private GeneratedRecipe rodRolling(Item rod, String metal) {
      return this.create(metal + "_ingot", b -> (Builder)((Builder)b.require(AllTags.commonItemTag("ingots/" + metal))).output(rod, 2));
   }
}
