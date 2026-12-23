package com.mrh0.createaddition.recipe;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;

public class FluidRecipeWrapper implements Container, RecipeInput {
   public FluidStack fluid;

   public FluidRecipeWrapper(FluidStack fluid) {
      this.fluid = fluid;
   }

   public void clearContent() {
   }

   public int getContainerSize() {
      return 0;
   }

   public boolean isEmpty() {
      return false;
   }

   @NotNull
   public ItemStack getItem(int i) {
      return new ItemStack(Items.AIR);
   }

   public int size() {
      return 0;
   }

   @NotNull
   public ItemStack removeItem(int p_70298_1_, int p_70298_2_) {
      return new ItemStack(Items.AIR);
   }

   @NotNull
   public ItemStack removeItemNoUpdate(int p_70304_1_) {
      return new ItemStack(Items.AIR);
   }

   public void setItem(int p_70299_1_, @NotNull ItemStack stack) {
   }

   public void setChanged() {
   }

   public boolean stillValid(@NotNull Player player) {
      return true;
   }
}
