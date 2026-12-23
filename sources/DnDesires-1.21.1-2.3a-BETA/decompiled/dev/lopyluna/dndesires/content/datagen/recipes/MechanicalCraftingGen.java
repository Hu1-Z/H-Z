package dev.lopyluna.dndesires.content.datagen.recipes;

import com.google.common.base.Supplier;
import com.simibubi.create.AllItems;
import com.simibubi.create.api.data.recipe.MechanicalCraftingRecipeBuilder;
import dev.lopyluna.dndesires.DnDesires;
import dev.lopyluna.dndesires.content.datagen.DesiresRecipeProvider;
import dev.lopyluna.dndesires.register.DesiresItems;
import dev.lopyluna.dndesires.register.DesiresTags;
import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;
import net.createmod.catnip.registry.RegisteredObjectsHelper;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags.Items;

public class MechanicalCraftingGen extends DesiresRecipeProvider {
   DesiresRecipeProvider.GeneratedRecipe GATLING_BREAKER = this.create(DesiresItems.GATLING_BREAKER::get)
      .recipe(
         b -> b.key('D', Ingredient.of(Items.GEMS_DIAMOND))
            .key('N', Ingredient.of(Items.INGOTS_NETHERITE))
            .key('O', Ingredient.of(Items.OBSIDIANS))
            .key('P', Ingredient.of(Items.GEMS_PRISMARINE))
            .key('I', Ingredient.of(DesiresTags.commonItemTag("plates/iron")))
            .key('M', AllItems.PRECISION_MECHANISM)
            .key('A', AllItems.ANDESITE_ALLOY)
            .patternLine("  AIII")
            .patternLine("ONMDPP")
            .patternLine("OOOA  ")
      );

   public MechanicalCraftingGen(PackOutput output, CompletableFuture<Provider> registries) {
      super(output, registries);
   }

   MechanicalCraftingGen.GeneratedRecipeBuilder create(Supplier<ItemLike> result) {
      return new MechanicalCraftingGen.GeneratedRecipeBuilder(result);
   }

   class GeneratedRecipeBuilder {
      private String suffix = "";
      private final Supplier<ItemLike> result;
      private int amount;

      public GeneratedRecipeBuilder(Supplier<ItemLike> result) {
         this.result = result;
         this.amount = 1;
      }

      MechanicalCraftingGen.GeneratedRecipeBuilder returns(int amount) {
         this.amount = amount;
         return this;
      }

      MechanicalCraftingGen.GeneratedRecipeBuilder withSuffix(String suffix) {
         this.suffix = suffix;
         return this;
      }

      DesiresRecipeProvider.GeneratedRecipe recipe(UnaryOperator<MechanicalCraftingRecipeBuilder> builder) {
         return MechanicalCraftingGen.this.register(
            output -> {
               MechanicalCraftingRecipeBuilder b = builder.apply(MechanicalCraftingRecipeBuilder.shapedRecipe((ItemLike)this.result.get(), this.amount));
               ResourceLocation location = DnDesires.loc(
                  "mechanical_crafting/" + RegisteredObjectsHelper.getKeyOrThrow(((ItemLike)this.result.get()).asItem()).getPath() + this.suffix
               );
               b.build(output, location);
            }
         );
      }
   }
}
