package com.mrh0.createaddition.recipe.charging;

import com.mojang.serialization.MapCodec;
import com.mrh0.createaddition.compat.jei.ChargingAssemblySubCategory;
import com.mrh0.createaddition.index.CABlocks;
import com.mrh0.createaddition.index.CARecipes;
import com.mrh0.createaddition.util.Util;
import com.simibubi.create.compat.jei.category.sequencedAssembly.SequencedAssemblySubCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeBuilder;
import com.simibubi.create.content.processing.sequenced.IAssemblyRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import org.jetbrains.annotations.NotNull;

public class ChargingRecipe extends ProcessingRecipe<RecipeWrapper, ChargingRecipeParams> implements IAssemblyRecipe {
   public static final IRecipeTypeInfo TYPE_INFO = new IRecipeTypeInfo() {
      public ResourceLocation getId() {
         return CARecipes.CHARGING.getId();
      }

      public <T extends RecipeSerializer<?>> T getSerializer() {
         return (T)CARecipes.CHARGING.get();
      }

      public <V extends RecipeInput, R extends Recipe<V>> RecipeType<R> getType() {
         return (RecipeType<R>)CARecipes.CHARGING_TYPE.get();
      }
   };
   public int energy;
   public int maxChargeRate;

   public ChargingRecipe(ChargingRecipeParams params) {
      super(TYPE_INFO, params);
      this.energy = params.getEnergy();
      this.maxChargeRate = params.getMaxChargeRate();
   }

   public boolean matches(@NotNull RecipeWrapper wrapper, @NotNull Level world) {
      return this.ingredients.get(0) == null ? false : ((Ingredient)this.ingredients.get(0)).test(wrapper.getItem(0));
   }

   protected int getMaxInputCount() {
      return 1;
   }

   protected int getMaxOutputCount() {
      return 1;
   }

   public int getEnergy() {
      return this.energy;
   }

   public int getMaxChargeRate() {
      return this.maxChargeRate;
   }

   public ItemStack getResultStack() {
      return ((ProcessingOutput)this.getRollableResults().getFirst()).getStack();
   }

   @OnlyIn(Dist.CLIENT)
   public Component getDescriptionForAssembly() {
      return Component.translatable("createaddition.recipe.charging.sequence", new Object[]{Util.format(this.energy)});
   }

   public void addRequiredMachines(Set<ItemLike> list) {
      list.add((ItemLike)CABlocks.TESLA_COIL.get());
   }

   public void addAssemblyIngredients(List<Ingredient> list) {
   }

   public Supplier<Supplier<SequencedAssemblySubCategory>> getJEISubCategory() {
      return () -> ChargingAssemblySubCategory::new;
   }

   public static class Builder<R extends ChargingRecipe> extends ProcessingRecipeBuilder<ChargingRecipeParams, R, ChargingRecipe.Builder<R>> {
      public Builder(ChargingRecipe.Factory<R> factory, ResourceLocation recipeId) {
         super(factory, recipeId);
      }

      protected ChargingRecipeParams createParams() {
         return new ChargingRecipeParams();
      }

      public ChargingRecipe.Builder<R> self() {
         return this;
      }

      public ChargingRecipe.Builder<R> enchantedOutput(ItemStack item, ResourceKey<Enchantment> enchantmentKey, Provider provider) {
         item.enchant(provider.holderOrThrow(enchantmentKey), 1);
         return (ChargingRecipe.Builder<R>)this.output(item);
      }

      public ChargingRecipe.Builder<R> energy(int energy) {
         ((ChargingRecipeParams)this.params).energy = energy;
         return this;
      }

      public ChargingRecipe.Builder<R> maxChargeRate(int maxChargeRate) {
         ((ChargingRecipeParams)this.params).maxChargeRate = maxChargeRate;
         return this;
      }
   }

   @FunctionalInterface
   public interface Factory<R extends ChargingRecipe> extends com.simibubi.create.content.processing.recipe.ProcessingRecipe.Factory<ChargingRecipeParams, R> {
      R create(ChargingRecipeParams var1);
   }

   public static class Serializer<R extends ChargingRecipe> implements RecipeSerializer<R> {
      private final MapCodec<R> codec;
      private final StreamCodec<RegistryFriendlyByteBuf, R> streamCodec;

      public Serializer(com.simibubi.create.content.processing.recipe.ProcessingRecipe.Factory<ChargingRecipeParams, R> factory) {
         this.codec = ProcessingRecipe.codec(factory, ChargingRecipeParams.CODEC);
         this.streamCodec = ProcessingRecipe.streamCodec(factory, ChargingRecipeParams.STREAM_CODEC);
      }

      public MapCodec<R> codec() {
         return this.codec;
      }

      public StreamCodec<RegistryFriendlyByteBuf, R> streamCodec() {
         return this.streamCodec;
      }
   }
}
