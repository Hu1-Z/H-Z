package net.geforcemods.securitycraft.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface IOverlayDisplay {
   ItemStack getDisplayStack(Level var1, BlockState var2, BlockPos var3);

   boolean shouldShowSCInfo(Level var1, BlockState var2, BlockPos var3);
}
