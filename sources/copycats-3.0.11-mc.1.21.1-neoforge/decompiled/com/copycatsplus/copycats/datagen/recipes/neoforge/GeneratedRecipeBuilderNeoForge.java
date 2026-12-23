package com.copycatsplus.copycats.datagen.recipes.neoforge;

import com.copycatsplus.copycats.Copycats;
import com.copycatsplus.copycats.datagen.recipes.gen.CopycatsRecipeProvider;
import com.copycatsplus.copycats.datagen.recipes.gen.GeneratedRecipeBuilder;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import com.tterrag.registrate.util.entry.BlockEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.createmod.catnip.registry.RegisteredObjectsHelper;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ItemPredicate.Builder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.item.crafting.AbstractCookingRecipe.Factory;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ICondition;

public class GeneratedRecipeBuilderNeoForge implements GeneratedRecipeBuilder {
   private final List<ICondition> recipeConditions = new ArrayList<>();
   private String path = "";
   private String suffix;
   private Supplier<? extends ItemLike> result;
   private ResourceLocation compatDatagenOutput;
   private Supplier<ItemPredicate> unlockedBy;
   private int amount;

   private GeneratedRecipeBuilderNeoForge(String path) {
      this.path = path;
      this.suffix = "";
      this.amount = 1;
   }

   public GeneratedRecipeBuilderNeoForge(String path, Supplier<? extends ItemLike> result) {
      this(path);
      this.result = result;
   }

   public GeneratedRecipeBuilderNeoForge(String path, ResourceLocation result) {
      this(path);
      this.compatDatagenOutput = result;
   }

   @Override
   public GeneratedRecipeBuilder returns(int amount) {
      this.amount = amount;
      return this;
   }

   @Override
   public GeneratedRecipeBuilder unlockedBy(Supplier<? extends ItemLike> item) {
      this.unlockedBy = () -> Builder.item().of(new ItemLike[]{item.get()}).build();
      return this;
   }

   @Override
   public GeneratedRecipeBuilder unlockedByTag(Supplier<TagKey<Item>> tag) {
      this.unlockedBy = () -> Builder.item().of(tag.get()).build();
      return this;
   }

   @Override
   public GeneratedRecipeBuilder withSuffix(String suffix) {
      this.suffix = suffix;
      return this;
   }

   @Override
   public GeneratedRecipeBuilder.GeneratedRecipe viaShaped(UnaryOperator<ShapedRecipeBuilder> builder) {
      return this.handleConditions(consumer -> {
         ShapedRecipeBuilder b = builder.apply(ShapedRecipeBuilder.shaped(RecipeCategory.MISC, this.result.get(), this.amount));
         if (this.unlockedBy != null) {
            b.unlockedBy("has_item", RegistrateRecipeProvider.inventoryTrigger(new ItemPredicate[]{this.unlockedBy.get()}));
         }

         b.save(consumer, this.createLocation("crafting"));
      });
   }

   @Override
   public GeneratedRecipeBuilder.GeneratedRecipe viaShapeless(UnaryOperator<ShapelessRecipeBuilder> builder) {
      return this.handleConditions(consumer -> {
         ShapelessRecipeBuilder b = builder.apply(ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, this.result.get(), this.amount));
         if (this.unlockedBy != null) {
            b.unlockedBy("has_item", RegistrateRecipeProvider.inventoryTrigger(new ItemPredicate[]{this.unlockedBy.get()}));
         }

         b.save(consumer, this.createLocation("crafting"));
      });
   }

   private ResourceLocation clean(ResourceLocation loc) {
      String path = loc.getPath();

      while (path.contains("//")) {
         path = path.replaceAll("//", "/");
      }

      return ResourceLocation.fromNamespaceAndPath(loc.getNamespace(), path);
   }

   private ResourceLocation createSimpleLocation(String recipeType) {
      return this.clean(Copycats.asResource(recipeType + "/" + this.getRegistryName().getPath() + this.suffix));
   }

   protected ResourceLocation createLocation(String recipeType) {
      return this.clean(Copycats.asResource(recipeType + "/" + this.path + "/" + this.getRegistryName().getPath() + this.suffix));
   }

   private ResourceLocation getRegistryName() {
      return this.compatDatagenOutput == null ? RegisteredObjectsHelper.getKeyOrThrow(this.result.get().asItem()) : this.compatDatagenOutput;
   }

   @Override
   public GeneratedRecipeBuilder requiresResultFeature() {
      return this.requiresFeature(RegisteredObjectsHelper.getKeyOrThrow(this.result.get().asItem()));
   }

   @Override
   public GeneratedRecipeBuilder requiresFeature(ResourceLocation location) {
      return this.requiresFeature(location, false);
   }

   @Override
   public GeneratedRecipeBuilder requiresFeature(BlockEntry<?> block) {
      return this.requiresFeature(block, false);
   }

   @Override
   public GeneratedRecipeBuilder requiresFeature(BlockEntry<?> block, boolean invert) {
      return this.requiresFeature(block.getId(), invert);
   }

   @Override
   public GeneratedRecipeBuilder requiresFeature(ResourceLocation location, boolean invert) {
      this.recipeConditions.add(new FeatureEnabledCondition(location, invert));
      return this;
   }

   @Override
   public GeneratedRecipeBuilder.GeneratedRecipe handleConditions(Consumer<RecipeOutput> recipe) {
      return CopycatsRecipeProvider.register(output -> {
         if (!this.recipeConditions.isEmpty()) {
            recipe.accept(output.withConditions(this.recipeConditions.toArray(new ICondition[0])));
         } else {
            recipe.accept(output);
         }
      });
   }

   @Override
   public GeneratedRecipeBuilder.GeneratedCookingRecipeBuilder viaCooking(Supplier<? extends ItemLike> item) {
      return this.unlockedBy(item).viaCookingIngredient(() -> Ingredient.of(new ItemLike[]{item.get()}));
   }

   @Override
   public GeneratedRecipeBuilder.GeneratedCookingRecipeBuilder viaCookingTag(Supplier<TagKey<Item>> tag) {
      return this.unlockedByTag(tag).viaCookingIngredient(() -> Ingredient.of(tag.get()));
   }

   @Override
   public GeneratedRecipeBuilder.GeneratedCookingRecipeBuilder viaCookingIngredient(Supplier<Ingredient> ingredient) {
      return new GeneratedRecipeBuilderNeoForge.GeneratedCookingRecipeBuilderNeoForge(ingredient);
   }

   @Override
   public GeneratedRecipeBuilder.GeneratedStoneCuttingRecipeBuilder viaStonecutting(Supplier<? extends ItemLike> item) {
      return this.unlockedBy(item).viaStonecuttingIngredient(() -> Ingredient.of(new ItemLike[]{item.get()}));
   }

   @Override
   public GeneratedRecipeBuilder.GeneratedStoneCuttingRecipeBuilder viaStonecuttingTag(Supplier<TagKey<Item>> tag) {
      return this.unlockedByTag(tag).viaStonecuttingIngredient(() -> Ingredient.of(tag.get()));
   }

   @Override
   public GeneratedRecipeBuilder.GeneratedStoneCuttingRecipeBuilder viaStonecuttingIngredient(Supplier<Ingredient> ingredient) {
      return new GeneratedRecipeBuilderNeoForge.GeneratedStoneCuttingRecipeBuilderNeoForge(ingredient);
   }

   public class GeneratedCookingRecipeBuilderNeoForge implements GeneratedRecipeBuilder.GeneratedCookingRecipeBuilder {
      private final Supplier<Ingredient> ingredient;
      private float exp;
      private int cookingTime;

      GeneratedCookingRecipeBuilderNeoForge(Supplier<Ingredient> ingredient) {
         this.ingredient = ingredient;
         this.cookingTime = 200;
         this.exp = 0.0F;
      }

      @Override
      public GeneratedRecipeBuilder.GeneratedCookingRecipeBuilder forDuration(int duration) {
         this.cookingTime = duration;
         return this;
      }

      @Override
      public GeneratedRecipeBuilder.GeneratedCookingRecipeBuilder rewardXP(float xp) {
         this.exp = xp;
         return this;
      }

      @Override
      public GeneratedRecipeBuilder.GeneratedRecipe inFurnace() {
         return this.inFurnace(b -> b);
      }

      @Override
      public GeneratedRecipeBuilder.GeneratedRecipe inFurnace(UnaryOperator<SimpleCookingRecipeBuilder> builder) {
         return this.create(RecipeSerializer.SMELTING_RECIPE, builder, SmeltingRecipe::new, 1.0F);
      }

      @Override
      public GeneratedRecipeBuilder.GeneratedRecipe inSmoker() {
         return this.inSmoker(b -> b);
      }

      @Override
      public GeneratedRecipeBuilder.GeneratedRecipe inSmoker(UnaryOperator<SimpleCookingRecipeBuilder> builder) {
         this.create(RecipeSerializer.SMELTING_RECIPE, builder, SmeltingRecipe::new, 1.0F);
         this.create(RecipeSerializer.CAMPFIRE_COOKING_RECIPE, builder, CampfireCookingRecipe::new, 3.0F);
         return this.create(RecipeSerializer.SMOKING_RECIPE, builder, SmokingRecipe::new, 0.5F);
      }

      @Override
      public GeneratedRecipeBuilder.GeneratedRecipe inBlastFurnace() {
         return this.inBlastFurnace(b -> b);
      }

      @Override
      public GeneratedRecipeBuilder.GeneratedRecipe inBlastFurnace(UnaryOperator<SimpleCookingRecipeBuilder> builder) {
         this.create(RecipeSerializer.SMELTING_RECIPE, builder, SmeltingRecipe::new, 1.0F);
         return this.create(RecipeSerializer.BLASTING_RECIPE, builder, BlastingRecipe::new, 0.5F);
      }

      private <T extends AbstractCookingRecipe> GeneratedRecipeBuilder.GeneratedRecipe create(
         RecipeSerializer<T> serializer, UnaryOperator<SimpleCookingRecipeBuilder> builder, Factory<T> factory, float cookingTimeModifier
      ) {
         return CopycatsRecipeProvider.register(
            consumer -> {
               boolean isOtherMod = GeneratedRecipeBuilderNeoForge.this.compatDatagenOutput != null;
               SimpleCookingRecipeBuilder b = builder.apply(
                  SimpleCookingRecipeBuilder.generic(
                     this.ingredient.get(),
                     RecipeCategory.MISC,
                     (ItemLike)(isOtherMod ? Items.DIRT : GeneratedRecipeBuilderNeoForge.this.result.get()),
                     this.exp,
                     (int)(this.cookingTime * cookingTimeModifier),
                     serializer,
                     factory
                  )
               );
               if (GeneratedRecipeBuilderNeoForge.this.unlockedBy != null) {
                  b.unlockedBy("has_item", RegistrateRecipeProvider.inventoryTrigger(new ItemPredicate[]{GeneratedRecipeBuilderNeoForge.this.unlockedBy.get()}));
               }

               b.save(consumer, GeneratedRecipeBuilderNeoForge.this.createSimpleLocation(RegisteredObjectsHelper.getKeyOrThrow(serializer).getPath()));
            }
         );
      }
   }

   public class GeneratedStoneCuttingRecipeBuilderNeoForge implements GeneratedRecipeBuilder.GeneratedStoneCuttingRecipeBuilder {
      private final Supplier<Ingredient> ingredient;

      GeneratedStoneCuttingRecipeBuilderNeoForge(Supplier<Ingredient> ingredient) {
         this.ingredient = ingredient;
      }

      @Override
      public GeneratedRecipeBuilder.GeneratedRecipe create() {
         return this.create(b -> b);
      }

      private GeneratedRecipeBuilder.GeneratedRecipe create(UnaryOperator<SingleItemRecipeBuilder> builder) {
         return GeneratedRecipeBuilderNeoForge.this.handleConditions(
            consumer -> {
               SingleItemRecipeBuilder b = builder.apply(
                  SingleItemRecipeBuilder.stonecutting(
                     this.ingredient.get(), RecipeCategory.MISC, GeneratedRecipeBuilderNeoForge.this.result.get(), GeneratedRecipeBuilderNeoForge.this.amount
                  )
               );
               if (GeneratedRecipeBuilderNeoForge.this.unlockedBy != null) {
                  b.unlockedBy("has_item", RegistrateRecipeProvider.inventoryTrigger(new ItemPredicate[]{GeneratedRecipeBuilderNeoForge.this.unlockedBy.get()}));
               }

               b.save(consumer, GeneratedRecipeBuilderNeoForge.this.createLocation("stonecutting"));
            }
         );
      }
   }
}
