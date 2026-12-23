package com.mrcrayfish.furniture.refurbished.client.registration;

import net.minecraft.client.color.item.ItemColor;
import net.minecraft.world.level.ItemLike;

@FunctionalInterface
public interface ItemColorsRegister {
   void apply(ItemColor var1, ItemLike... var2);
}
