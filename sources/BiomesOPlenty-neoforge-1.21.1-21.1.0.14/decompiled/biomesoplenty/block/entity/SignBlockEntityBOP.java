package biomesoplenty.block.entity;

import biomesoplenty.api.block.BOPBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SignBlockEntityBOP extends SignBlockEntity {
   public SignBlockEntityBOP(BlockPos pos, BlockState state) {
      super(BOPBlockEntities.SIGN, pos, state);
   }
}
