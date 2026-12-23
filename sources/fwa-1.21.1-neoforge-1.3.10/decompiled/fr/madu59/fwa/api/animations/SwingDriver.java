package fr.madu59.fwa.api.animations;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

@FunctionalInterface
public interface SwingDriver {
   boolean getSwing(BlockPos var1, BlockState var2, double var3, HangingSwing var5);
}
