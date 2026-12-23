package com.sk89q.worldedit.neoforge.internal;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public interface ExtendedChunk {
   @Nullable
   BlockState setBlockState(BlockPos pos, BlockState state, boolean moved, boolean update);
}
