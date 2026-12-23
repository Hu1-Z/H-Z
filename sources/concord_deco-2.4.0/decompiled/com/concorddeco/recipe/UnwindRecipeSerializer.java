package com.concorddeco.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

public final class UnwindRecipeSerializer implements RecipeSerializer<UnwindRecipe> {
   private static final Codec<ItemStack> RESULT = RecordCodecBuilder.create(
      instance -> instance.group(
            BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("id").forGetter(ItemStack::getItemHolder),
            Codec.INT.optionalFieldOf("count", 1).forGetter(ItemStack::getCount)
         )
         .apply(instance, ItemStack::new)
   );
   private static final MapCodec<UnwindRecipe> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(ShapelessRecipe::getGroup),
            CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(ShapelessRecipe::category),
            RESULT.fieldOf("result").forGetter(recipe -> recipe.getResultItem(RegistryAccess.EMPTY)),
            Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").forGetter(recipe -> recipe.getIngredients())
         )
         .apply(instance, UnwindRecipe::new)
   );
   private static final StreamCodec<RegistryFriendlyByteBuf, UnwindRecipe> STREAM_CODEC = RecipeSerializer.SHAPELESS_RECIPE
      .streamCodec()
      .map(UnwindRecipe::new, recipe -> recipe);

   public MapCodec<UnwindRecipe> codec() {
      return CODEC;
   }

   public StreamCodec<RegistryFriendlyByteBuf, UnwindRecipe> streamCodec() {
      return STREAM_CODEC;
   }
}
