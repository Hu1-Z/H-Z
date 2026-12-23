package dev.lopyluna.dndesires.content.datagen.recipes;

import com.simibubi.create.AllFluids;
import com.simibubi.create.AllItems;
import com.simibubi.create.api.data.recipe.BaseRecipeProvider.GeneratedRecipe;
import com.simibubi.create.content.decoration.palettes.AllPaletteStoneTypes;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe.Builder;
import dev.lopyluna.dndesires.register.DesiresBlocks;
import dev.lopyluna.dndesires.register.DesiresFluids;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.Tags.Fluids;

public final class MixingRecipeGen extends com.simibubi.create.api.data.recipe.MixingRecipeGen {
   GeneratedRecipe CHOCOLATE = this.create(
      "chocolate",
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)b.output(
                                    (Fluid)DesiresFluids.CHOCOLATE_MILKSHAKE.get(), 500
                                 ))
                                 .require(Items.SUGAR))
                              .require(Items.SUGAR))
                           .require(Items.SNOWBALL))
                        .require(Items.SNOWBALL))
                     .require(Items.SNOWBALL))
                  .require(Items.SNOWBALL))
               .require(AllItems.BAR_OF_CHOCOLATE))
            .require(AllItems.BAR_OF_CHOCOLATE))
         .require((FlowingFluid)AllFluids.CHOCOLATE.get(), 250)
   );
   GeneratedRecipe VANILLA = this.create(
      "vanilla",
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)b.output(
                                    (Fluid)DesiresFluids.VANILLA_MILKSHAKE.get(), 500
                                 ))
                                 .require(Items.SUGAR))
                              .require(Items.SUGAR))
                           .require(Items.SNOWBALL))
                        .require(Items.SNOWBALL))
                     .require(Items.SNOWBALL))
                  .require(Items.SNOWBALL))
               .require(items(Items.DANDELION, Items.BLUE_ORCHID)))
            .require(items(Items.DANDELION, Items.BLUE_ORCHID)))
         .require(Fluids.MILK, 250)
   );
   GeneratedRecipe STRAWBERRY = this.create(
      "strawberry",
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)b.output(
                                    (Fluid)DesiresFluids.STRAWBERRY_MILKSHAKE.get(), 500
                                 ))
                                 .require(Items.SUGAR))
                              .require(Items.SUGAR))
                           .require(Items.SNOWBALL))
                        .require(Items.SNOWBALL))
                     .require(Items.SNOWBALL))
                  .require(Items.SNOWBALL))
               .require(Items.SWEET_BERRIES))
            .require(Items.SWEET_BERRIES))
         .require(Fluids.MILK, 250)
   );
   GeneratedRecipe GLOWBERRY = this.create(
      "glowberry",
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)b.output(
                                    (Fluid)DesiresFluids.GLOWBERRY_MILKSHAKE.get(), 500
                                 ))
                                 .require(Items.SUGAR))
                              .require(Items.SUGAR))
                           .require(Items.SNOWBALL))
                        .require(Items.SNOWBALL))
                     .require(Items.SNOWBALL))
                  .require(Items.SNOWBALL))
               .require(Items.GLOW_BERRIES))
            .require(Items.GLOW_BERRIES))
         .require(Fluids.MILK, 250)
   );
   GeneratedRecipe PUMPKIN = this.create(
      "pumpkin",
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)b.output(
                                    (Fluid)DesiresFluids.PUMPKIN_MILKSHAKE.get(), 500
                                 ))
                                 .require(Items.SUGAR))
                              .require(Items.SUGAR))
                           .require(Items.SNOWBALL))
                        .require(Items.SNOWBALL))
                     .require(Items.SNOWBALL))
                  .require(Items.SNOWBALL))
               .require(Items.PUMPKIN))
            .require(Items.PUMPKIN))
         .require(Fluids.MILK, 250)
   );
   GeneratedRecipe ASPHALT = this.create(
      "asphalt",
      b -> (Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)((Builder)b.output(DesiresBlocks.ASPHALT_BLOCK, 4))
                           .require((ItemLike)AllPaletteStoneTypes.SCORCHIA.baseBlock.get()))
                        .require((ItemLike)AllPaletteStoneTypes.SCORCHIA.baseBlock.get()))
                     .require(Items.BLACKSTONE))
                  .require(Items.BLACKSTONE))
               .require(Items.SLIME_BALL))
            .require((FlowingFluid)AllFluids.TEA.get(), 50))
         .requiresHeat(HeatCondition.HEATED)
   );

   public MixingRecipeGen(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries, "dndesires");
   }

   public static Ingredient items(ItemLike... items) {
      return Ingredient.of(items);
   }
}
