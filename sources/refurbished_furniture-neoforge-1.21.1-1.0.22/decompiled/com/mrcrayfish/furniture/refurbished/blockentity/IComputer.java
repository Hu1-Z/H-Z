package com.mrcrayfish.furniture.refurbished.blockentity;

import com.mrcrayfish.furniture.refurbished.computer.Program;
import com.mrcrayfish.furniture.refurbished.inventory.ComputerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public interface IComputer {
   BlockPos getComputerPos();

   void setUser(@Nullable Player var1);

   @Nullable
   Player getUser();

   @Nullable
   Program getProgram();

   void launchProgram(@Nullable ResourceLocation var1);

   @Nullable
   ComputerMenu getMenu();

   boolean isServer();

   boolean isValid(Player var1);
}
