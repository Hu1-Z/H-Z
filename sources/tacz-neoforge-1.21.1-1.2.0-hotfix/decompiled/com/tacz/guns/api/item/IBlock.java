package com.tacz.guns.api.item;

import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public interface IBlock {
   ResourceLocation getBlockId(ItemStack var1);

   void setBlockId(ItemStack var1, @Nullable ResourceLocation var2);
}
