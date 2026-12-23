package net.luckystudio.cozyhome.block.custom.restored;

import com.mojang.serialization.MapCodec;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.HorizontalLinearConnectionBlock;
import net.luckystudio.cozyhome.block.util.interfaces.SeatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BenchBlock extends Block implements SeatBlock, SimpleWaterloggedBlock {
   public static final MapCodec<BenchBlock> CODEC = simpleCodec(BenchBlock::new);
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final EnumProperty<HorizontalLinearConnectionBlock> HORIZONTAL_CONNECTION = ModProperties.HORIZONTAL_CONNECTION;
   public static final BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final VoxelShape NORTH_SHAPE = Shapes.or(
      Block.box(0.0, 6.0, 1.0, 16.0, 9.0, 15.0),
      new VoxelShape[]{
         Block.box(0.0, 9.0, 13.0, 16.0, 19.0, 15.0),
         Block.box(1.0, 0.0, 2.0, 4.0, 6.0, 5.0),
         Block.box(12.0, 0.0, 2.0, 15.0, 6.0, 5.0),
         Block.box(1.0, 0.0, 11.0, 4.0, 6.0, 14.0),
         Block.box(12.0, 0.0, 11.0, 15.0, 6.0, 14.0)
      }
   );
   private static final VoxelShape SOUTH_SHAPE = Shapes.or(
      Block.box(0.0, 6.0, 1.0, 16.0, 9.0, 15.0),
      new VoxelShape[]{
         Block.box(0.0, 9.0, 1.0, 16.0, 19.0, 3.0),
         Block.box(1.0, 0.0, 2.0, 4.0, 6.0, 5.0),
         Block.box(12.0, 0.0, 2.0, 15.0, 6.0, 5.0),
         Block.box(1.0, 0.0, 11.0, 4.0, 6.0, 14.0),
         Block.box(12.0, 0.0, 11.0, 15.0, 6.0, 14.0)
      }
   );
   private static final VoxelShape EAST_SHAPE = Shapes.or(
      Block.box(1.0, 6.0, 0.0, 15.0, 9.0, 16.0),
      new VoxelShape[]{
         Block.box(1.0, 9.0, 0.0, 3.0, 19.0, 16.0),
         Block.box(2.0, 0.0, 1.0, 5.0, 6.0, 4.0),
         Block.box(11.0, 0.0, 1.0, 14.0, 6.0, 4.0),
         Block.box(2.0, 0.0, 12.0, 5.0, 6.0, 15.0),
         Block.box(11.0, 0.0, 12.0, 14.0, 6.0, 15.0)
      }
   );
   private static final VoxelShape WEST_SHAPE = Shapes.or(
      Block.box(1.0, 6.0, 0.0, 15.0, 9.0, 16.0),
      new VoxelShape[]{
         Block.box(13.0, 9.0, 0.0, 15.0, 19.0, 16.0),
         Block.box(2.0, 0.0, 1.0, 5.0, 6.0, 4.0),
         Block.box(11.0, 0.0, 1.0, 14.0, 6.0, 4.0),
         Block.box(2.0, 0.0, 12.0, 5.0, 6.0, 15.0),
         Block.box(11.0, 0.0, 12.0, 14.0, 6.0, 15.0)
      }
   );

   public BenchBlock(Properties settings) {
      super(settings);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(FACING, Direction.NORTH))
                  .setValue(HORIZONTAL_CONNECTION, HorizontalLinearConnectionBlock.SINGLE))
               .setValue(TRIGGERED, false))
            .setValue(WATERLOGGED, false)
      );
   }

   protected MapCodec<? extends Block> codec() {
      return CODEC;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, HORIZONTAL_CONNECTION, TRIGGERED, WATERLOGGED});
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
      BlockState state = (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite()))
            .setValue(TRIGGERED, false))
         .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
      return (BlockState)state.setValue(HORIZONTAL_CONNECTION, getConnection(state, ctx.getLevel(), ctx.getClickedPos()));
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
      }

      return (BlockState)state.setValue(HORIZONTAL_CONNECTION, getConnection(state, world, pos));
   }

   private static HorizontalLinearConnectionBlock getConnection(BlockState state, LevelAccessor world, BlockPos pos) {
      Direction facing = (Direction)state.getValue(FACING);
      Direction leftDirection = facing.getClockWise();
      Direction rightDirection = facing.getCounterClockWise();
      boolean left = isMatchingBench(world.getBlockState(pos.relative(leftDirection)), facing);
      boolean right = isMatchingBench(world.getBlockState(pos.relative(rightDirection)), facing);
      if (left && right) {
         return HorizontalLinearConnectionBlock.MIDDLE;
      } else if (left) {
         return HorizontalLinearConnectionBlock.LEFT;
      } else {
         return right ? HorizontalLinearConnectionBlock.RIGHT : HorizontalLinearConnectionBlock.SINGLE;
      }
   }

   private static boolean isMatchingBench(BlockState state, Direction facing) {
      return state.getBlock() instanceof BenchBlock && state.hasProperty(FACING) && state.getValue(FACING) == facing;
   }

   private static VoxelShape getShape(BlockState state) {
      return switch ((Direction)state.getValue(FACING)) {
         case SOUTH -> SOUTH_SHAPE;
         case EAST -> EAST_SHAPE;
         case WEST -> WEST_SHAPE;
         default -> NORTH_SHAPE;
      };
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return getShape(state);
   }

   protected VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return getShape(state);
   }

   protected VoxelShape getOcclusionShape(BlockState state, BlockGetter world, BlockPos pos) {
      return Shapes.empty();
   }

   protected boolean useShapeForLightOcclusion(BlockState state) {
      return true;
   }

   protected FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      return SeatBlock.sitDown(state, world, pos, player);
   }

   @Override
   public float getSeatRotation(BlockState state, Level world, BlockPos pos) {
      return ((Direction)state.getValue(FACING)).toYRot();
   }

   @Override
   public float getSeatHeight(BlockState state) {
      return 0.55F;
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   protected BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }
}
