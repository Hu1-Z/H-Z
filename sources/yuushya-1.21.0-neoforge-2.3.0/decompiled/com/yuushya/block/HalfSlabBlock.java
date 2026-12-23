package com.yuushya.block;

import com.mojang.serialization.MapCodec;
import com.yuushya.block.blockstate.HalfSlabState;
import com.yuushya.block.blockstate.YuushyaBlockStates;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class HalfSlabBlock extends Block implements SimpleWaterloggedBlock {
   public static final MapCodec<HalfSlabBlock> CODEC = simpleCodec(HalfSlabBlock::new);
   public static final EnumProperty<HalfSlabState> TYPE = YuushyaBlockStates.HS_TYPE;
   public static final EnumProperty<HalfSlabState> OTHER = YuushyaBlockStates.HS_OTHER;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

   @NotNull
   public MapCodec<? extends HalfSlabBlock> codec() {
      return CODEC;
   }

   public HalfSlabBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(TYPE, HalfSlabState.BOTTOM)).setValue(OTHER, HalfSlabState.NONE))
            .setValue(WATERLOGGED, false)
      );
   }

   protected boolean useShapeForLightOcclusion(BlockState state) {
      return state.getValue(TYPE) != HalfSlabState.BOTH && state.getValue(OTHER) != HalfSlabState.BOTH;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{TYPE, OTHER, WATERLOGGED});
   }

   @NotNull
   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      HalfSlabState type = (HalfSlabState)state.getValue(TYPE);
      HalfSlabState other = (HalfSlabState)state.getValue(OTHER);

      VoxelShape shape0 = switch (type) {
         case BOTH -> Shapes.join(Block.box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0), Block.box(0.0, 12.0, 0.0, 16.0, 16.0, 16.0), BooleanOp.OR);
         case TOP -> Block.box(0.0, 12.0, 0.0, 16.0, 16.0, 16.0);
         case BOTTOM -> Block.box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0);
         case NONE -> Shapes.empty();
      };

      VoxelShape shape1 = switch (other) {
         case BOTH -> Block.box(0.0, 4.0, 0.0, 16.0, 12.0, 16.0);
         case TOP -> Block.box(0.0, 8.0, 0.0, 16.0, 12.0, 16.0);
         case BOTTOM -> Block.box(0.0, 4.0, 0.0, 16.0, 8.0, 16.0);
         case NONE -> Shapes.empty();
      };
      return Shapes.join(shape0, shape1, BooleanOp.OR);
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockPos blockPos = context.getClickedPos();
      BlockState blockState = context.getLevel().getBlockState(blockPos);
      Direction direction = context.getClickedFace();
      double clickPos = context.getClickLocation().y - blockPos.getY();
      if (!blockState.is(this)) {
         FluidState fluidState = context.getLevel().getFluidState(blockPos);
         BlockState blockState2 = (BlockState)this.defaultBlockState().setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
         if (direction == Direction.UP || clickPos <= 0.25) {
            return (BlockState)blockState2.setValue(TYPE, HalfSlabState.BOTTOM);
         } else if (clickPos > 0.25 && clickPos <= 0.5) {
            return (BlockState)((BlockState)blockState2.setValue(OTHER, HalfSlabState.BOTTOM)).setValue(TYPE, HalfSlabState.NONE);
         } else if (clickPos > 0.5 && clickPos <= 0.75) {
            return (BlockState)((BlockState)blockState2.setValue(OTHER, HalfSlabState.TOP)).setValue(TYPE, HalfSlabState.NONE);
         } else {
            return direction != Direction.DOWN && !(clickPos > 0.75) ? null : (BlockState)blockState2.setValue(TYPE, HalfSlabState.TOP);
         }
      } else if ((!(clickPos <= 0.25) || blockState.getValue(TYPE) != HalfSlabState.TOP)
         && (!(clickPos >= 0.75) || blockState.getValue(TYPE) != HalfSlabState.BOTTOM)) {
         if ((!(clickPos >= 0.5) || !(clickPos <= 0.75) || blockState.getValue(OTHER) != HalfSlabState.BOTTOM)
            && (!(clickPos >= 0.25) || !(clickPos <= 0.5) || blockState.getValue(OTHER) != HalfSlabState.TOP)) {
            if (clickPos <= 0.25 && blockState.getValue(TYPE) == HalfSlabState.NONE) {
               return (BlockState)blockState.setValue(TYPE, HalfSlabState.BOTTOM);
            } else if (clickPos >= 0.25 && clickPos <= 0.5 && blockState.getValue(OTHER) == HalfSlabState.NONE) {
               return (BlockState)blockState.setValue(OTHER, HalfSlabState.BOTTOM);
            } else if (clickPos >= 0.5 && clickPos <= 0.75 && blockState.getValue(OTHER) == HalfSlabState.NONE) {
               return (BlockState)blockState.setValue(OTHER, HalfSlabState.TOP);
            } else {
               return clickPos >= 0.75 && blockState.getValue(TYPE) == HalfSlabState.NONE ? (BlockState)blockState.setValue(TYPE, HalfSlabState.TOP) : null;
            }
         } else {
            return (BlockState)blockState.setValue(OTHER, HalfSlabState.BOTH);
         }
      } else {
         return (BlockState)blockState.setValue(TYPE, HalfSlabState.BOTH);
      }
   }

   protected boolean canBeReplaced(BlockState state, BlockPlaceContext useContext) {
      ItemStack itemStack = useContext.getItemInHand();
      if (state.getValue(TYPE) == HalfSlabState.NONE && state.getValue(OTHER) == HalfSlabState.NONE) {
         return true;
      }

      if (!itemStack.is(this.asItem())) {
         return false;
      }

      double clickPos = useContext.getClickLocation().y - useContext.getClickedPos().getY();
      return state.getValue(TYPE) == HalfSlabState.BOTTOM && clickPos >= 0.75
         || state.getValue(OTHER) == HalfSlabState.BOTTOM && clickPos >= 0.5 && clickPos <= 0.75
         || state.getValue(TYPE) == HalfSlabState.TOP && clickPos <= 0.25
         || state.getValue(OTHER) == HalfSlabState.TOP && clickPos >= 0.25 && clickPos <= 0.5
         || state.getValue(TYPE) == HalfSlabState.NONE && (clickPos <= 0.25 || clickPos >= 0.75)
         || state.getValue(OTHER) == HalfSlabState.NONE && clickPos >= 0.25 && clickPos <= 0.75;
   }

   @NotNull
   protected FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
      return (state.getValue(TYPE) != HalfSlabState.BOTH || state.getValue(OTHER) != HalfSlabState.BOTH) && super.placeLiquid(level, pos, state, fluidState);
   }

   public boolean canPlaceLiquid(@Nullable Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
      return (state.getValue(TYPE) != HalfSlabState.BOTH || state.getValue(OTHER) != HalfSlabState.BOTH)
         && super.canPlaceLiquid(player, level, pos, state, fluid);
   }

   @NotNull
   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
      return false;
   }
}
