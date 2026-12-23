package com.tryken.trydeas_meleez.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

public class DurabilityShapedRecipe extends ShapedRecipe {
   public DurabilityShapedRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result, boolean showNotification) {
      super(group, category, pattern, result, showNotification);
   }

   public DurabilityShapedRecipe(ShapedRecipe base) {
      super(base.getGroup(), base.category(), base.pattern, base.getResultItem(null), base.showNotification());
   }

   public ItemStack assemble(CraftingInput input, Provider registries) {
      ItemStack result = super.assemble(input, registries);
      DurabilityTransferHelper.applyDurabilityTransfer(result, input);
      return result;
   }

   public RecipeSerializer<?> getSerializer() {
      return (RecipeSerializer<?>)ModRecipes.DURABILITY_SHAPED_SERIALIZER.get();
   }

   public static class Serializer implements RecipeSerializer<DurabilityShapedRecipe> {
      public static final MapCodec<DurabilityShapedRecipe> CODEC = net.minecraft.world.item.crafting.ShapedRecipe.Serializer.CODEC
         .xmap(DurabilityShapedRecipe::new, recipe -> recipe);
      public static final StreamCodec<RegistryFriendlyByteBuf, DurabilityShapedRecipe> STREAM_CODEC = StreamCodec.of(
         (buf, recipe) -> RecipeSerializer.SHAPED_RECIPE.streamCodec().encode(buf, recipe),
         buf -> new DurabilityShapedRecipe((ShapedRecipe)RecipeSerializer.SHAPED_RECIPE.streamCodec().decode(buf))
      );

      public MapCodec<DurabilityShapedRecipe> codec() {
         return CODEC;
      }

      public StreamCodec<RegistryFriendlyByteBuf, DurabilityShapedRecipe> streamCodec() {
         return STREAM_CODEC;
      }
   }
}
