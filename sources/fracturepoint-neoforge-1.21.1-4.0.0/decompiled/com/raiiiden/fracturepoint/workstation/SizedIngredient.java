package com.raiiiden.fracturepoint.workstation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public record SizedIngredient(Ingredient ingredient, int count) {
   public static final Codec<SizedIngredient> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            Ingredient.MAP_CODEC_NONEMPTY.forGetter(SizedIngredient::ingredient), Codec.INT.optionalFieldOf("count", 1).forGetter(SizedIngredient::count)
         )
         .apply(instance, (ingredient, count) -> new SizedIngredient(ingredient, Math.max(1, count)))
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, SizedIngredient> STREAM_CODEC = StreamCodec.composite(
      Ingredient.CONTENTS_STREAM_CODEC, SizedIngredient::ingredient, ByteBufCodecs.VAR_INT, SizedIngredient::count, SizedIngredient::new
   );

   public boolean test(ItemStack stack) {
      return this.ingredient.test(stack);
   }

   public ItemStack[] displayStacks() {
      ItemStack[] items = this.ingredient.getItems();
      ItemStack[] sized = new ItemStack[items.length];

      for (int i = 0; i < items.length; i++) {
         sized[i] = items[i].copy();
         sized[i].setCount(this.count);
      }

      return sized;
   }
}
