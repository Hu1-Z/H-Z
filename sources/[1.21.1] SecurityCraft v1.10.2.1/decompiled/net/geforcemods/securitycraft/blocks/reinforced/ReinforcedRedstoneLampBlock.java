package net.geforcemods.securitycraft.blocks.reinforced;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;

public class ReinforcedRedstoneLampBlock extends BaseReinforcedBlock {
   public static final BooleanProperty LIT = RedstoneTorchBlock.LIT;

   public ReinforcedRedstoneLampBlock(Properties properties, Block vB) {
      super(properties, vB);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(LIT, false));
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      return (BlockState)this.defaultBlockState().setValue(LIT, ctx.getLevel().hasNeighborSignal(ctx.getClickedPos()));
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
      if (!level.isClientSide) {
         boolean isLit = (Boolean)state.getValue(LIT);
         if (isLit != level.hasNeighborSignal(pos)) {
            if (isLit) {
               level.scheduleTick(pos, this, 4);
            } else {
               level.setBlock(pos, (BlockState)state.cycle(LIT), 2);
            }
         }
      }
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rand) {
      if ((Boolean)state.getValue(LIT) && !level.hasNeighborSignal(pos)) {
         level.setBlock(pos, (BlockState)state.cycle(LIT), 2);
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{LIT});
   }
}
