package net.geforcemods.securitycraft.api;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public interface IDoorActivator {
   boolean isPowering(Level var1, BlockPos var2, BlockState var3, BlockEntity var4, Direction var5, int var6);

   List<Block> getBlocks();
}
