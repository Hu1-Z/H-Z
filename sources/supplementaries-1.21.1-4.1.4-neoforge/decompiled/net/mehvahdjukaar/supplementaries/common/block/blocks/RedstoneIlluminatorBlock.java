package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public class RedstoneIlluminatorBlock extends Block {
   public static final IntegerProperty POWER = BlockStateProperties.POWER;

   public RedstoneIlluminatorBlock(Properties properties) {
      super(properties.lightLevel(state -> 15 - (Integer)state.getValue(POWER)));
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(POWER, 0));
   }

   protected boolean hasAnalogOutputSignal(BlockState state) {
      return (Integer)state.getValue(POWER) != 15;
   }

   protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      return 15 - (Integer)state.getValue(POWER);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{POWER});
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos fromPos, boolean moving) {
      super.neighborChanged(state, level, pos, neighborBlock, fromPos, moving);
      if (!level.isClientSide) {
         int pow = level.getBestNeighborSignal(pos);
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(POWER, Mth.clamp(pow, 0, 15)));
      }
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)super.getStateForPlacement(context).setValue(POWER, context.getLevel().getBestNeighborSignal(context.getClickedPos()));
   }
}
