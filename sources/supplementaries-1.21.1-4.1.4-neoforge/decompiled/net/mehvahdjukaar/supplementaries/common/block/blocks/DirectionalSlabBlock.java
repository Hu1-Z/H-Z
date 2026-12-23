package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.jetbrains.annotations.Nullable;

public class DirectionalSlabBlock extends SlabBlock {
   public static final EnumProperty<Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

   public DirectionalSlabBlock(Properties properties) {
      super(properties);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{AXIS});
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockPos blockPos = context.getClickedPos();
      BlockState blockState = context.getLevel().getBlockState(blockPos);
      BlockState newState = super.getStateForPlacement(context);
      if (blockState.getBlock() == this) {
         return blockState.getValue(TYPE) == SlabType.BOTTOM
            ? (BlockState)newState.setValue(AXIS, blockState.getValue(AXIS) == Axis.X ? Axis.Z : Axis.X)
            : newState;
      } else {
         return (BlockState)newState.setValue(AXIS, context.getHorizontalDirection().getAxis());
      }
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(AXIS, state.getValue(AXIS) == Axis.X ? Axis.Z : Axis.X);
   }
}
