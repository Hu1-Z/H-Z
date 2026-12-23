package com.concorddeco.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe.Serializer;

public final class WorkbenchShapedRecipeSerializer implements RecipeSerializer<WorkbenchShapedRecipe> {
   private static final MapCodec<WorkbenchShapedRecipe> CODEC = Serializer.CODEC.xmap(WorkbenchShapedRecipe::new, recipe -> recipe);
   private static final StreamCodec<RegistryFriendlyByteBuf, WorkbenchShapedRecipe> STREAM_CODEC = Serializer.STREAM_CODEC
      .map(WorkbenchShapedRecipe::new, recipe -> recipe);

   public MapCodec<WorkbenchShapedRecipe> codec() {
      return CODEC;
   }

   public StreamCodec<RegistryFriendlyByteBuf, WorkbenchShapedRecipe> streamCodec() {
      return STREAM_CODEC;
   }
}
