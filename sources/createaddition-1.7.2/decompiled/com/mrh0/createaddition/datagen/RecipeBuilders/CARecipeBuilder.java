package com.mrh0.createaddition.datagen.RecipeBuilders;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.advancements.Criterion;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public abstract class CARecipeBuilder implements RecipeBuilder {
   protected final ItemStack result;
   protected final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();
   @Nullable
   protected String group = null;

   public CARecipeBuilder(ItemStack result) {
      this.result = result;
   }

   public RecipeBuilder unlockedBy(String s, Criterion<?> criterion) {
      return this;
   }

   public RecipeBuilder group(@Nullable String group) {
      this.group = group;
      return this;
   }

   public Item getResult() {
      return this.result.getItem();
   }
}
