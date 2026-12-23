package net.luckystudio.cozyhome.block.custom.wall_mirrors;

import com.mojang.serialization.MapCodec;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.VerticalLinearConnectionBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class WallMirrorBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
   public static final MapCodec<WallMirrorBlock> CODEC = simpleCodec(WallMirrorBlock::new);
   public static final EnumProperty<VerticalLinearConnectionBlock> STACKABLE_BLOCK = ModProperties.VERTICAL_CONNECTION;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final VoxelShape WEST_SHAPE = Shapes.or(Block.box(14.0, 0.0, 0.0, 16.0, 16.0, 16.0), new VoxelShape[0]);
   public static final VoxelShape NORTH_SHAPE = Shapes.or(Block.box(0.0, 0.0, 14.0, 16.0, 16.0, 16.0), new VoxelShape[0]);
   public static final VoxelShape EAST_SHAPE = Shapes.or(Block.box(0.0, 0.0, 0.0, 2.0, 16.0, 16.0), new VoxelShape[0]);
   public static final VoxelShape SOUTH_SHAPE = Shapes.or(Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 2.0), new VoxelShape[0]);

   protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
      return CODEC;
   }

   public WallMirrorBlock(Properties settings) {
      super(settings);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH))
               .setValue(STACKABLE_BLOCK, VerticalLinearConnectionBlock.SINGLE))
            .setValue(WATERLOGGED, Boolean.FALSE)
      );
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return switch ((Direction)state.getValue(FACING)) {
         case NORTH -> NORTH_SHAPE;
         case SOUTH -> SOUTH_SHAPE;
         case EAST -> EAST_SHAPE;
         case WEST -> WEST_SHAPE;
         default -> null;
      };
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, STACKABLE_BLOCK, WATERLOGGED});
   }

   protected boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
      return world.getBlockState(pos.relative(((Direction)state.getValue(FACING)).getOpposite())).isSolid();
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      BlockState blockState = this.defaultBlockState();
      FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
      LevelReader worldView = ctx.getLevel();
      BlockPos blockPos = ctx.getClickedPos();
      Direction[] directions = ctx.getNearestLookingDirections();

      for (Direction direction : directions) {
         if (direction.getAxis().isHorizontal()) {
            Direction direction2 = direction.getOpposite();
            blockState = (BlockState)blockState.setValue(FACING, direction2);
            if (blockState.canSurvive(worldView, blockPos)) {
               return (BlockState)blockState.setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
            }
         }
      }

      return null;
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      if (direction.getOpposite() == state.getValue(FACING) && !state.canSurvive(world, pos)) {
         return Blocks.AIR.defaultBlockState();
      }

      if ((Boolean)state.getValue(WATERLOGGED)) {
         world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
      }

      this.updateStackableState(world, pos, state);
      return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
   }

   private void updateStackableState(LevelAccessor world, BlockPos pos, BlockState state) {
      BlockPos blockPosAbove = pos.above();
      BlockPos blockPosBelow = pos.below();
      BlockState relativeHeadBlock = world.getBlockState(blockPosAbove);
      BlockState relativeTailBlock = world.getBlockState(blockPosBelow);
      VerticalLinearConnectionBlock linearConnectionBlockType = this.getLinearConnectionBlockType(state, relativeHeadBlock, relativeTailBlock);
      BlockState updatedState = (BlockState)state.setValue(STACKABLE_BLOCK, linearConnectionBlockType);
      world.setBlock(pos, updatedState, 3);
   }

   private VerticalLinearConnectionBlock getLinearConnectionBlockType(BlockState state, BlockState blockAbove, BlockState blockBelow) {
      boolean above = blockAbove.getBlock() == state.getBlock() && blockAbove.getValue(FACING) == state.getValue(FACING);
      boolean below = blockBelow.getBlock() == state.getBlock() && blockBelow.getValue(FACING) == state.getValue(FACING);
      if (above && below) {
         return VerticalLinearConnectionBlock.MIDDLE;
      } else if (above) {
         return VerticalLinearConnectionBlock.TAIL;
      } else {
         return below ? VerticalLinearConnectionBlock.HEAD : VerticalLinearConnectionBlock.SINGLE;
      }
   }

   protected FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   protected BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }
}
