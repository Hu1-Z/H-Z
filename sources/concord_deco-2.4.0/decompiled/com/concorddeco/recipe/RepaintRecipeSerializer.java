package com.concorddeco.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class RepaintRecipeSerializer implements RecipeSerializer<RepaintRecipe> {
   private static final MapCodec<RepaintRecipe> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(RepaintRecipe::ingredient),
            Ingredient.CODEC_NONEMPTY.fieldOf("dye").forGetter(RepaintRecipe::dye),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(RepaintRecipe::result)
         )
         .apply(instance, RepaintRecipe::new)
   );
   private static final StreamCodec<RegistryFriendlyByteBuf, RepaintRecipe> STREAM_CODEC = StreamCodec.composite(
      Ingredient.CONTENTS_STREAM_CODEC,
      RepaintRecipe::ingredient,
      Ingredient.CONTENTS_STREAM_CODEC,
      RepaintRecipe::dye,
      ItemStack.STREAM_CODEC,
      RepaintRecipe::result,
      RepaintRecipe::new
   );

   public MapCodec<RepaintRecipe> codec() {
      return CODEC;
   }

   public StreamCodec<RegistryFriendlyByteBuf, RepaintRecipe> streamCodec() {
      return STREAM_CODEC;
   }
}
