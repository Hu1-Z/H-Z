package snownee.kiwi.recipe.crafting;

import java.util.Objects;
import net.minecraft.advancements.Advancement.Builder;
import net.minecraft.advancements.AdvancementRequirements.Strategy;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class KiwiShapelessRecipeBuilder extends ShapelessRecipeBuilder {
   private boolean noContainers;

   public KiwiShapelessRecipeBuilder(RecipeCategory category, ItemLike result, int count) {
      super(category, result, count);
   }

   public static KiwiShapelessRecipeBuilder shapeless(RecipeCategory category, ItemLike result) {
      return new KiwiShapelessRecipeBuilder(category, result, 1);
   }

   public static KiwiShapelessRecipeBuilder shapeless(RecipeCategory category, ItemLike result, int count) {
      return new KiwiShapelessRecipeBuilder(category, result, count);
   }

   public KiwiShapelessRecipeBuilder noContainers() {
      this.noContainers = true;
      return this;
   }

   public void save(RecipeOutput recipeOutput, ResourceLocation resourceLocation) {
      this.ensureValid(resourceLocation);
      Builder builder = recipeOutput.advancement()
         .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(resourceLocation))
         .rewards(net.minecraft.advancements.AdvancementRewards.Builder.recipe(resourceLocation))
         .requirements(Strategy.OR);
      this.criteria.forEach(builder::addCriterion);
      KiwiShapelessRecipe shapelessRecipe = new KiwiShapelessRecipe(
         Objects.requireNonNullElse(this.group, ""),
         RecipeBuilder.determineBookCategory(this.category),
         new ItemStack(this.result, this.count),
         this.ingredients,
         this.noContainers
      );
      recipeOutput.accept(resourceLocation, shapelessRecipe, builder.build(resourceLocation.withPrefix("recipes/" + this.category.getFolderName() + "/")));
   }
}
