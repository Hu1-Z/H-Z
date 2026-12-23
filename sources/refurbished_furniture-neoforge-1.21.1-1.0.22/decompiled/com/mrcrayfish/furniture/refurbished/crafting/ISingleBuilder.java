package com.mrcrayfish.furniture.refurbished.crafting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleItemRecipe;

public interface ISingleBuilder<T extends SingleItemRecipe> {
   T create(String var1, Ingredient var2, ItemStack var3);
}
