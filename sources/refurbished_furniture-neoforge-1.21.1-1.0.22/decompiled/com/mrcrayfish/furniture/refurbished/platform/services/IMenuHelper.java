package com.mrcrayfish.furniture.refurbished.platform.services;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;

public interface IMenuHelper {
   AbstractContainerMenu createFreezerMenu(int var1, Inventory var2);

   AbstractContainerMenu createFreezerMenu(int var1, Inventory var2, Container var3, ContainerData var4);

   AbstractContainerMenu createStoveMenu(int var1, Inventory var2);

   AbstractContainerMenu createStoveMenu(int var1, Inventory var2, Container var3, ContainerData var4);

   AbstractContainerMenu createMicrowaveMenu(int var1, Inventory var2);

   AbstractContainerMenu createMicrowaveMenu(int var1, Inventory var2, Container var3, ContainerData var4);
}
