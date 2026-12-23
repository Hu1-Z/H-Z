package com.concorddeco.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class AgingRecipeSerializer implements RecipeSerializer<AgingRecipe> {
   private static final MapCodec<AgingRecipe> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(AgingRecipe::ingredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(AgingRecipe::result)
         )
         .apply(instance, AgingRecipe::new)
   );
   private static final StreamCodec<RegistryFriendlyByteBuf, AgingRecipe> STREAM_CODEC = StreamCodec.composite(
      Ingredient.CONTENTS_STREAM_CODEC, AgingRecipe::ingredient, ItemStack.STREAM_CODEC, AgingRecipe::result, AgingRecipe::new
   );

   public MapCodec<AgingRecipe> codec() {
      return CODEC;
   }

   public StreamCodec<RegistryFriendlyByteBuf, AgingRecipe> streamCodec() {
      return STREAM_CODEC;
   }
}
