package com.railwayteam.railways.base.data.recipe;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.base.data.compat.emi.EmiRecipeDefaultsGen;
import com.railwayteam.railways.registry.CRPalettes;
import com.simibubi.create.api.data.recipe.MechanicalCraftingRecipeBuilder;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

public abstract class RailwaysMechanicalCraftingRecipeGen extends RailwaysRecipeProvider {
   EnumRecipeList.PalettesRecipeList BOILERS = new EnumRecipeList.PalettesRecipeList(
      color -> this.create(() -> (ItemLike)CRPalettes.Styles.BOILER.get(color).get())
         .returns(4)
         .setEmiDefault(color.isNetherite())
         .recipe(
            b -> b.key('#', (ItemLike)CRPalettes.Styles.SLASHED.get(color).get())
               .key('u', Items.BUCKET)
               .key('/', Items.BLAZE_ROD)
               .patternLine("  #  ")
               .patternLine(" #u# ")
               .patternLine("#///#")
               .patternLine(" #/# ")
               .patternLine("  #  ")
         )
   );
   EnumRecipeList.PalettesRecipeList BRASS_WRAPPED_BOILERS = new EnumRecipeList.PalettesRecipeList(
      color -> this.create(() -> (ItemLike)CRPalettes.Styles.BRASS_WRAPPED_BOILER.get(color).get())
         .returns(4)
         .setEmiDefault(color.isNetherite())
         .recipe(
            b -> b.key('#', (ItemLike)CRPalettes.Styles.BRASS_WRAPPED_SLASHED.get(color).get())
               .key('u', Items.BUCKET)
               .key('/', Items.BLAZE_ROD)
               .patternLine("  #  ")
               .patternLine(" #u# ")
               .patternLine("#///#")
               .patternLine(" #/# ")
               .patternLine("  #  ")
         )
   );
   EnumRecipeList.PalettesRecipeList COPPER_WRAPPED_BOILERS = new EnumRecipeList.PalettesRecipeList(
      color -> this.create(() -> (ItemLike)CRPalettes.Styles.COPPER_WRAPPED_BOILER.get(color).get())
         .returns(4)
         .setEmiDefault(color.isNetherite())
         .recipe(
            b -> b.key('#', (ItemLike)CRPalettes.Styles.COPPER_WRAPPED_SLASHED.get(color).get())
               .key('u', Items.BUCKET)
               .key('/', Items.BLAZE_ROD)
               .patternLine("  #  ")
               .patternLine(" #u# ")
               .patternLine("#///#")
               .patternLine(" #/# ")
               .patternLine("  #  ")
         )
   );
   EnumRecipeList.PalettesRecipeList IRON_WRAPPED_BOILERS = new EnumRecipeList.PalettesRecipeList(
      color -> this.create(() -> (ItemLike)CRPalettes.Styles.IRON_WRAPPED_BOILER.get(color).get())
         .returns(4)
         .setEmiDefault(color.isNetherite())
         .recipe(
            b -> b.key('#', (ItemLike)CRPalettes.Styles.IRON_WRAPPED_SLASHED.get(color).get())
               .key('u', Items.BUCKET)
               .key('/', Items.BLAZE_ROD)
               .patternLine("  #  ")
               .patternLine(" #u# ")
               .patternLine("#///#")
               .patternLine(" #/# ")
               .patternLine("  #  ")
         )
   );

   protected RailwaysMechanicalCraftingRecipeGen(PackOutput pPackoutput, CompletableFuture<Provider> lookupProvider) {
      super(pPackoutput, lookupProvider);
   }

   RailwaysMechanicalCraftingRecipeGen.GeneratedRecipeBuilder create(Supplier<ItemLike> result) {
      return new RailwaysMechanicalCraftingRecipeGen.GeneratedRecipeBuilder(result);
   }

   public static RecipeProvider create(PackOutput gen) {
      throw new AssertionError();
   }

   class GeneratedRecipeBuilder {
      private String suffix = "";
      private Supplier<ItemLike> result;
      private int amount;
      private boolean addToEmiDefaults;

      public GeneratedRecipeBuilder(Supplier<ItemLike> result) {
         this.result = result;
         this.amount = 1;
      }

      RailwaysMechanicalCraftingRecipeGen.GeneratedRecipeBuilder returns(int amount) {
         this.amount = amount;
         return this;
      }

      RailwaysMechanicalCraftingRecipeGen.GeneratedRecipeBuilder withSuffix(String suffix) {
         this.suffix = suffix;
         return this;
      }

      RailwaysMechanicalCraftingRecipeGen.GeneratedRecipeBuilder setEmiDefault() {
         return this.setEmiDefault(true);
      }

      RailwaysMechanicalCraftingRecipeGen.GeneratedRecipeBuilder setEmiDefault(boolean addToEmiDefaults) {
         this.addToEmiDefaults = addToEmiDefaults;
         return this;
      }

      private static ResourceLocation clean(ResourceLocation loc) {
         String path = loc.getPath();

         while (path.contains("//")) {
            path = path.replaceAll("//", "/");
         }

         return ResourceLocation.fromNamespaceAndPath(loc.getNamespace(), path);
      }

      RailwaysRecipeProvider.GeneratedRecipe recipe(UnaryOperator<MechanicalCraftingRecipeBuilder> builder) {
         return RailwaysMechanicalCraftingRecipeGen.this.register(
            consumer -> {
               MechanicalCraftingRecipeBuilder b = builder.apply(MechanicalCraftingRecipeBuilder.shapedRecipe(this.result.get(), this.amount));
               ResourceLocation location = clean(
                  Railways.asResource("mechanical_crafting/" + BuiltInRegistries.ITEM.getKey(this.result.get().asItem()).getPath() + this.suffix)
               );
               if (this.addToEmiDefaults) {
                  EmiRecipeDefaultsGen.DEFAULT_RECIPES.add(location);
               }

               b.build(consumer, location);
            }
         );
      }
   }
}
