package com.tacz.guns.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DefaultTableItem extends GunSmithTableItem {
   public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("tacz", "gun_smith_table");

   public DefaultTableItem(Block block) {
      super(block);
   }

   @NotNull
   @Override
   public ResourceLocation getBlockId(ItemStack block) {
      return ID;
   }

   @Override
   public void setBlockId(ItemStack block, @Nullable ResourceLocation blockId) {
   }
}
