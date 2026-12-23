package com.mrcrayfish.furniture.refurbished.platform;

import com.mrcrayfish.furniture.refurbished.crafting.ICookingBuilder;
import com.mrcrayfish.furniture.refurbished.crafting.ISingleBuilder;
import com.mrcrayfish.furniture.refurbished.platform.services.IRecipeHelper;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.SimpleCookingSerializer;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SingleItemRecipe.Factory;
import net.minecraft.world.item.crafting.SingleItemRecipe.Serializer;

public class NeoForgeRecipeHelper implements IRecipeHelper {
   @Override
   public <T extends AbstractCookingRecipe> SimpleCookingSerializer<T> createSimpleCookingSerializer(ICookingBuilder<T> builder, int defaultCookingTime) {
      return new SimpleCookingSerializer(builder::create, defaultCookingTime);
   }

   @Override
   public <T extends SingleItemRecipe> Serializer<T> createSingleItemSerializer(ISingleBuilder<T> builder) {
      return new Serializer<T>(builder::create) {};
   }
}
