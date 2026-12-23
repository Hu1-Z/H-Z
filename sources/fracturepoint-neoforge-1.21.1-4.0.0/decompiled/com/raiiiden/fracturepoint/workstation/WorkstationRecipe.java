package com.raiiiden.fracturepoint.workstation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class WorkstationRecipe implements Recipe<WorkstationInput> {
   protected final List<SizedIngredient> ingredients;
   protected final ItemStack result;
   protected final int processTime;
   private final RecipeType<?> type;
   private final RecipeSerializer<?> serializer;

   public WorkstationRecipe(List<SizedIngredient> ingredients, ItemStack result, int processTime, RecipeType<?> type, RecipeSerializer<?> serializer) {
      this.ingredients = List.copyOf(ingredients);
      this.result = result;
      this.processTime = Math.max(1, processTime);
      this.type = type;
      this.serializer = serializer;
   }

   public List<SizedIngredient> sizedIngredients() {
      return this.ingredients;
   }

   public int processTime() {
      return this.processTime;
   }

   public int totalIngredientCount() {
      return this.ingredients.stream().mapToInt(SizedIngredient::count).sum();
   }

   public boolean matches(WorkstationInput inputs, Level level) {
      return this.distribute(inputs, false);
   }

   public void consume(WorkstationInput inputs) {
      this.distribute(inputs, true);
   }

   private boolean distribute(WorkstationInput inputs, boolean apply) {
      int size = inputs.size();
      int[] available = new int[size];

      for (int slot = 0; slot < size; slot++) {
         available[slot] = inputs.getItem(slot).getCount();
      }

      int[][] taken = new int[this.ingredients.size()][];

      for (int i = 0; i < this.ingredients.size(); i++) {
         SizedIngredient ingredient = this.ingredients.get(i);
         int needed = ingredient.count();
         int[] perSlot = new int[size];

         for (int slot = 0; slot < size && needed > 0; slot++) {
            if (available[slot] > 0 && ingredient.test(inputs.getItem(slot))) {
               int take = Math.min(needed, available[slot]);
               available[slot] -= take;
               perSlot[slot] = take;
               needed -= take;
            }
         }

         if (needed > 0) {
            return false;
         }

         taken[i] = perSlot;
      }

      if (apply) {
         for (int[] perSlot : taken) {
            for (int slot = 0; slot < size; slot++) {
               if (perSlot[slot] > 0) {
                  inputs.getItem(slot).shrink(perSlot[slot]);
               }
            }
         }

         inputs.setChanged();
      }

      return true;
   }

   public ItemStack assemble(WorkstationInput inputs, Provider registries) {
      return this.result.copy();
   }

   public boolean canCraftInDimensions(int width, int height) {
      return true;
   }

   public boolean isSpecial() {
      return true;
   }

   public ItemStack getResultItem(Provider registries) {
      return this.result;
   }

   public NonNullList<Ingredient> getIngredients() {
      NonNullList<Ingredient> plain = NonNullList.create();
      this.ingredients.forEach(ingredient -> plain.add(ingredient.ingredient()));
      return plain;
   }

   public RecipeSerializer<?> getSerializer() {
      return this.serializer;
   }

   public RecipeType<?> getType() {
      return this.type;
   }

   public static class Serializer implements RecipeSerializer<WorkstationRecipe> {
      private final Supplier<RecipeType<WorkstationRecipe>> type;
      private final MapCodec<WorkstationRecipe> codec;
      private final StreamCodec<RegistryFriendlyByteBuf, WorkstationRecipe> streamCodec;

      public Serializer(Supplier<RecipeType<WorkstationRecipe>> type, int defaultProcessTime) {
         this.type = type;
         this.codec = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                  SizedIngredient.CODEC.listOf().fieldOf("ingredients").forGetter(recipe -> recipe.ingredients),
                  ItemStack.STRICT_CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
                  Codec.INT.optionalFieldOf("processTime", defaultProcessTime).forGetter(recipe -> recipe.processTime)
               )
               .apply(instance, (ingredients, result, processTime) -> new WorkstationRecipe(ingredients, result, processTime, type.get(), this))
         );
         this.streamCodec = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()),
            recipe -> recipe.ingredients,
            ItemStack.STREAM_CODEC,
            recipe -> recipe.result,
            ByteBufCodecs.VAR_INT,
            recipe -> recipe.processTime,
            (ingredients, result, processTime) -> new WorkstationRecipe(ingredients, result, processTime, type.get(), this)
         );
      }

      public MapCodec<WorkstationRecipe> codec() {
         return this.codec;
      }

      public StreamCodec<RegistryFriendlyByteBuf, WorkstationRecipe> streamCodec() {
         return this.streamCodec;
      }
   }
}
