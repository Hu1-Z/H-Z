package com.mrcrayfish.furniture.refurbished.platform.services;

import com.mrcrayfish.furniture.refurbished.blockentity.fluid.FluidContainer;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

public interface IFluidHelper {
   long getBucketCapacity();

   long getBottleCapacity();

   SoundEvent getBucketEmptySound(Fluid var1);

   FluidContainer createFluidContainer(long var1, @Nullable Consumer<FluidContainer> var3);

   ItemInteractionResult performInteractionWithBlock(Player var1, InteractionHand var2, Level var3, BlockPos var4, Direction var5);

   boolean isFluidContainerItem(ItemStack var1);

   Fluid getMilkFluid();
}
