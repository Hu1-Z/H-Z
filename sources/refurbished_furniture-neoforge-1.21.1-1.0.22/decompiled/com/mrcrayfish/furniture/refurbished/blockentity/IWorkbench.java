package com.mrcrayfish.furniture.refurbished.blockentity;

import com.mrcrayfish.furniture.refurbished.crafting.WorkbenchContructingRecipe;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.crafting.RecipeHolder;

public interface IWorkbench {
   void performCraft(RecipeHolder<WorkbenchContructingRecipe> var1);

   boolean canCraft(RecipeHolder<WorkbenchContructingRecipe> var1);

   DataSlot selectedRecipeDataSlot();

   DataSlot searchNeighboursDataSlot();

   Container getWorkbenchContainer();

   ContainerLevelAccess createLevelAccess();
}
