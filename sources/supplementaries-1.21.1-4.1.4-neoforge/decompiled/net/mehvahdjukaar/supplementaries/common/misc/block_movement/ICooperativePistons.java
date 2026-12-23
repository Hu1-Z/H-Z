package net.mehvahdjukaar.supplementaries.common.misc.block_movement;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public interface ICooperativePistons {
   void supp$setCooperators(Set<BlockPos> var1, Direction var2, boolean var3);

   PistonCooperationState supp$getCooperationState();
}
