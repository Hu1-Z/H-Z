package biomesoplenty.block;

import biomesoplenty.api.block.BOPBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class WillowLeavesBlock extends LeavesBlock {
   public static final BooleanProperty MOSSY = BooleanProperty.create("mossy");

   public WillowLeavesBlock(Properties p_273704_) {
      super(p_273704_);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(DISTANCE, 7)).setValue(PERSISTENT, false))
               .setValue(WATERLOGGED, false))
            .setValue(MOSSY, false)
      );
   }

   public BlockState updateShape(BlockState p_54440_, Direction p_54441_, BlockState p_54442_, LevelAccessor p_54443_, BlockPos p_54444_, BlockPos p_54445_) {
      if ((Boolean)p_54440_.getValue(WATERLOGGED)) {
         p_54443_.scheduleTick(p_54444_, Fluids.WATER, Fluids.WATER.getTickDelay(p_54443_));
      }

      int i = getDistanceAt(p_54442_) + 1;
      if (i != 1 || (Integer)p_54440_.getValue(DISTANCE) != i) {
         p_54443_.scheduleTick(p_54444_, this, 1);
      }

      BlockState below = p_54443_.getBlockState(p_54444_.below());
      return (BlockState)p_54440_.setValue(MOSSY, isMoss(below));
   }

   public BlockState getStateForPlacement(BlockPlaceContext p_54424_) {
      FluidState fluidstate = p_54424_.getLevel().getFluidState(p_54424_.getClickedPos());
      BlockState blockstate = (BlockState)((BlockState)this.defaultBlockState().setValue(PERSISTENT, true))
         .setValue(WATERLOGGED, fluidstate.getType() == Fluids.WATER);
      BlockState blockstateBelow = p_54424_.getLevel().getBlockState(p_54424_.getClickedPos().below());
      return updateDistance((BlockState)blockstate.setValue(MOSSY, isMoss(blockstateBelow)), p_54424_.getLevel(), p_54424_.getClickedPos());
   }

   private static BlockState updateDistance(BlockState p_54436_, LevelAccessor p_54437_, BlockPos p_54438_) {
      int i = 7;
      MutableBlockPos blockpos$mutableblockpos = new MutableBlockPos();

      for (Direction direction : Direction.values()) {
         blockpos$mutableblockpos.setWithOffset(p_54438_, direction);
         i = Math.min(i, getDistanceAt(p_54437_.getBlockState(blockpos$mutableblockpos)) + 1);
         if (i == 1) {
            break;
         }
      }

      return (BlockState)p_54436_.setValue(DISTANCE, i);
   }

   private static int getDistanceAt(BlockState p_54464_) {
      return getOptionalDistanceAt(p_54464_).orElse(7);
   }

   private static boolean isMoss(BlockState p_154649_) {
      return p_154649_.getBlock() == BOPBlocks.SPANISH_MOSS || p_154649_.getBlock() == BOPBlocks.SPANISH_MOSS_PLANT;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> p_56651_) {
      p_56651_.add(new Property[]{DISTANCE, PERSISTENT, WATERLOGGED, MOSSY});
   }
}
