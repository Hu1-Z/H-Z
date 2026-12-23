package dev.arena;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class FlagEntity extends BlockEntity {
   public FlagEntity(BlockPos var1, BlockState var2) {
      super(FieldArena.FLAG_ENTITY.get(), var1, var2);
   }

   public int team() {
      return (Integer)this.getBlockState().getValue(FlagBlock.TEAM);
   }
}
