package com.mrcrayfish.furniture.refurbished.platform.services;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import org.jetbrains.annotations.Nullable;

public interface IItemHelper {
   int getBurnTime(ItemStack var1, @Nullable RecipeType<?> var2);
}
