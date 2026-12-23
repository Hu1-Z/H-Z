package com.tacz.guns.crafting;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class GunSmithTableSerializer implements RecipeSerializer<GunSmithTableRecipe> {
   public MapCodec<GunSmithTableRecipe> codec() {
      return GunSmithTableRecipe.CODEC;
   }

   public StreamCodec<RegistryFriendlyByteBuf, GunSmithTableRecipe> streamCodec() {
      return GunSmithTableRecipe.STREAM_CODEC;
   }
}
