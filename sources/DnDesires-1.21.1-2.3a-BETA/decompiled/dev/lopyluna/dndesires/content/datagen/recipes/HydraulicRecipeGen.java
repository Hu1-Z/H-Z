package dev.lopyluna.dndesires.content.datagen.recipes;

import com.simibubi.create.AllItems;
import com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;
import com.simibubi.create.content.decoration.palettes.AllPaletteStoneTypes;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe.Builder;
import dev.lopyluna.dndesires.content.datagen.base_gens.HydraulicCompactingRecipeGen;
import dev.lopyluna.dndesires.register.DesiresFluids;
import dev.lopyluna.dndesires.register.DesiresStoneTypes;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.FlowingFluid;
import net.neoforged.neoforge.common.Tags.Fluids;

public final class HydraulicRecipeGen extends HydraulicCompactingRecipeGen {
   GeneratedRecipe TUFF = this.create(
      "tuff",
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)((Builder)b.requiresHeat(HeatCondition.SUPERHEATED)).require(Items.GRAVEL))
                  .require(Fluids.LAVA, 500))
               .require(Items.DEEPSLATE))
            .require(Items.ANDESITE))
         .output(Items.TUFF, 4)
   );
   GeneratedRecipe CALCITE = this.create(
      "calcite",
      b -> (Builder)((Builder)((Builder)((Builder)b.requiresHeat(HeatCondition.HEATED)).require(Items.BONE_BLOCK)).require(Items.DIORITE))
         .output(Items.CALCITE, 2)
   );
   GeneratedRecipe NETHERRACK = this.create(
      "netherrack",
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)((Builder)b.requiresHeat(HeatCondition.HEATED)).require(AllItems.CINDER_FLOUR))
                  .require(AllItems.CINDER_FLOUR))
               .require((ItemLike)DesiresStoneTypes.BRECCIA.baseBlock.get()))
            .require((ItemLike)DesiresStoneTypes.BRECCIA.baseBlock.get()))
         .output(Items.NETHERRACK, 4)
   );
   GeneratedRecipe COBBLE_GEN = this.create(
      "cobblestone_gen", b -> (Builder)((Builder)((Builder)b.require(Fluids.LAVA, 100)).require(Fluids.WATER, 500)).output(Items.COBBLESTONE, 10)
   );
   GeneratedRecipe STONE_GEN = this.create(
      "stone_gen",
      b -> (Builder)((Builder)((Builder)((Builder)b.requiresHeat(HeatCondition.HEATED)).require(Fluids.LAVA, 100)).require(Fluids.WATER, 500))
         .output(Items.STONE, 10)
   );
   GeneratedRecipe BASALT_GEN = this.create(
      "basalt_gen",
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)b.requiresHeat(HeatCondition.HEATED)).require(Fluids.LAVA, 100))
                     .require(Items.BLUE_ICE))
                  .require(Items.SOUL_SOIL))
               .output(Items.BASALT, 10))
            .output(Items.BLUE_ICE, 1))
         .output(Items.SOUL_SOIL, 1)
   );
   GeneratedRecipe VERIDIUM_GEN = this.create(
      "veridium_gen",
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)((Builder)b.requiresHeat(HeatCondition.SUPERHEATED)).require(Fluids.LAVA, 500))
                  .require((FlowingFluid)DesiresFluids.CHOCOLATE_MILKSHAKE.get(), 100))
               .require(Items.GRANITE))
            .require(Items.GRANITE))
         .output((ItemLike)AllPaletteStoneTypes.VERIDIUM.getBaseBlock().get(), 2)
   );
   GeneratedRecipe ASURINE_GEN = this.create(
      "asurine_gen",
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)((Builder)b.requiresHeat(HeatCondition.SUPERHEATED)).require(Fluids.LAVA, 500))
                  .require((FlowingFluid)DesiresFluids.VANILLA_MILKSHAKE.get(), 100))
               .require(Items.SANDSTONE))
            .require(Items.SANDSTONE))
         .output((ItemLike)AllPaletteStoneTypes.ASURINE.getBaseBlock().get(), 2)
   );
   GeneratedRecipe CRIMSITE_GEN = this.create(
      "crimsite_gen",
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)((Builder)b.requiresHeat(HeatCondition.SUPERHEATED)).require(Fluids.LAVA, 500))
                  .require((FlowingFluid)DesiresFluids.STRAWBERRY_MILKSHAKE.get(), 100))
               .require(Items.COBBLED_DEEPSLATE))
            .require(Items.COBBLED_DEEPSLATE))
         .output((ItemLike)AllPaletteStoneTypes.CRIMSITE.getBaseBlock().get(), 2)
   );
   GeneratedRecipe OCHRUM_GEN = this.create(
      "ochrum_gen",
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)((Builder)b.requiresHeat(HeatCondition.SUPERHEATED)).require(Fluids.LAVA, 500))
                  .require((FlowingFluid)DesiresFluids.GLOWBERRY_MILKSHAKE.get(), 100))
               .require(Items.TERRACOTTA))
            .require(Items.TERRACOTTA))
         .output((ItemLike)AllPaletteStoneTypes.OCHRUM.getBaseBlock().get(), 2)
   );
   GeneratedRecipe BRECCIA_GEN = this.create(
      "breccia_gen",
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)((Builder)b.requiresHeat(HeatCondition.SUPERHEATED)).require(Fluids.LAVA, 500))
                  .require((FlowingFluid)DesiresFluids.PUMPKIN_MILKSHAKE.get(), 100))
               .require((ItemLike)AllPaletteStoneTypes.SCORCHIA.getBaseBlock().get()))
            .require((ItemLike)AllPaletteStoneTypes.SCORCHIA.getBaseBlock().get()))
         .output((ItemLike)DesiresStoneTypes.BRECCIA.getBaseBlock().get(), 4)
   );

   public HydraulicRecipeGen(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries, "dndesires");
   }

   public static Ingredient items(ItemLike... items) {
      return Ingredient.of(items);
   }
}
