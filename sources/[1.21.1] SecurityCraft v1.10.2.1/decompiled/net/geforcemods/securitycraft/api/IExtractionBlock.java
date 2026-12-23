package net.geforcemods.securitycraft.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public interface IExtractionBlock {
   boolean canExtract(IOwnable var1, Level var2, BlockPos var3, BlockState var4);

   Block getBlock();
}
