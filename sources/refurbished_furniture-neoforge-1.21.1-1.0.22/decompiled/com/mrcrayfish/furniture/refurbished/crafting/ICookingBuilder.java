package com.mrcrayfish.furniture.refurbished.crafting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;

public interface ICookingBuilder<T extends AbstractCookingRecipe> {
   T create(String var1, CookingBookCategory var2, Ingredient var3, ItemStack var4, float var5, int var6);
}
