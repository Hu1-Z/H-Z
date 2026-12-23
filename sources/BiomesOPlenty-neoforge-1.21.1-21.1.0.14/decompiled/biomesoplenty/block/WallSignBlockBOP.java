package biomesoplenty.block;

import biomesoplenty.block.entity.SignBlockEntityBOP;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.WoodType;

public class WallSignBlockBOP extends WallSignBlock {
   public WallSignBlockBOP(Properties properties, WoodType type) {
      super(type, properties);
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new SignBlockEntityBOP(pos, state);
   }
}
