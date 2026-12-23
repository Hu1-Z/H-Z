package net.luckystudio.cozyhome.block.custom.drawers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.luckystudio.cozyhome.block.util.enums.AdvancedHorizontalLinearConnectionBlock;
import net.luckystudio.cozyhome.block.util.interfaces.ConnectingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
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

public class DrawerBlock extends BaseEntityBlock implements SimpleWaterloggedBlock, ConnectingBlock {
   public static final MapCodec<DrawerBlock> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(BlockState.CODEC.fieldOf("base_state").forGetter(block -> block.baseBlockState), propertiesCodec())
         .apply(instance, DrawerBlock::new)
   );
   public static final EnumProperty<AdvancedHorizontalLinearConnectionBlock> HORIZONTAL_CONNECTION = ModProperties.ADVANCED_HORIZONTAL_CONNECTION;
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final VoxelShape TOP_PIECE = Block.box(0.0, 12.0, 0.0, 16.0, 16.0, 16.0);
   public static final VoxelShape NORTH_WEST_LEG_PIECE = Block.box(1.0, 0.0, 1.0, 4.0, 4.0, 4.0);
   public static final VoxelShape SOUTH_EAST_LEG_PIECE = Block.box(12.0, 0.0, 12.0, 15.0, 4.0, 15.0);
   public static final VoxelShape SOUTH_WEST_LEG_PIECE = Block.box(1.0, 0.0, 12.0, 4.0, 4.0, 15.0);
   public static final VoxelShape NORTH_EAST_LEG_PIECE = Block.box(12.0, 0.0, 1.0, 15.0, 4.0, 4.0);
   public static final VoxelShape NORTH_RIGHT_EXTENSION_PIECE = Block.box(15.0, 4.0, 1.0, 16.0, 12.0, 4.0);
   public static final VoxelShape EAST_RIGHT_EXTENSION_PIECE = Block.box(12.0, 4.0, 15.0, 15.0, 12.0, 16.0);
   public static final VoxelShape SOUTH_RIGHT_EXTENSION_PIECE = Block.box(0.0, 4.0, 12.0, 1.0, 12.0, 15.0);
   public static final VoxelShape WEST_RIGHT_EXTENSION_PIECE = Block.box(1.0, 4.0, 0.0, 4.0, 12.0, 1.0);
   public static final VoxelShape NORTH_LEFT_EXTENSION_PIECE = Block.box(0.0, 4.0, 1.0, 1.0, 12.0, 4.0);
   public static final VoxelShape EAST_LEFT_EXTENSION_PIECE = Block.box(12.0, 4.0, 0.0, 15.0, 12.0, 1.0);
   public static final VoxelShape SOUTH_LEFT_EXTENSION_PIECE = Block.box(15.0, 4.0, 12.0, 16.0, 12.0, 15.0);
   public static final VoxelShape WEST_LEFT_EXTENSION_PIECE = Block.box(1.0, 4.0, 15.0, 4.0, 12.0, 16.0);
   public static final VoxelShape SINGLE_SHAPE = Shapes.or(
      TOP_PIECE,
      new VoxelShape[]{NORTH_WEST_LEG_PIECE, NORTH_EAST_LEG_PIECE, SOUTH_WEST_LEG_PIECE, SOUTH_EAST_LEG_PIECE, Block.box(1.0, 4.0, 1.0, 15.0, 12.0, 15.0)}
   );
   public static final VoxelShape NORTH_LEFT_SHAPE = Shapes.or(
      TOP_PIECE, new VoxelShape[]{NORTH_WEST_LEG_PIECE, SOUTH_WEST_LEG_PIECE, Block.box(1.0, 4.0, 1.0, 16.0, 12.0, 15.0)}
   );
   public static final VoxelShape EAST_LEFT_SHAPE = Shapes.or(
      TOP_PIECE, new VoxelShape[]{NORTH_EAST_LEG_PIECE, NORTH_WEST_LEG_PIECE, Block.box(1.0, 4.0, 1.0, 15.0, 12.0, 16.0)}
   );
   public static final VoxelShape SOUTH_LEFT_SHAPE = Shapes.or(
      TOP_PIECE, new VoxelShape[]{SOUTH_EAST_LEG_PIECE, NORTH_EAST_LEG_PIECE, Block.box(0.0, 4.0, 1.0, 15.0, 12.0, 15.0)}
   );
   public static final VoxelShape WEST_LEFT_SHAPE = Shapes.or(
      TOP_PIECE, new VoxelShape[]{SOUTH_WEST_LEG_PIECE, SOUTH_EAST_LEG_PIECE, Block.box(1.0, 4.0, 0.0, 15.0, 12.0, 15.0)}
   );
   public static final VoxelShape NORTH_LEFT_DIFF_SHAPE = Shapes.or(SINGLE_SHAPE, NORTH_RIGHT_EXTENSION_PIECE);
   public static final VoxelShape EAST_LEFT_DIFF_SHAPE = Shapes.or(SINGLE_SHAPE, EAST_RIGHT_EXTENSION_PIECE);
   public static final VoxelShape SOUTH_LEFT_DIFF_SHAPE = Shapes.or(SINGLE_SHAPE, SOUTH_RIGHT_EXTENSION_PIECE);
   public static final VoxelShape WEST_LEFT_DIFF_SHAPE = Shapes.or(SINGLE_SHAPE, WEST_RIGHT_EXTENSION_PIECE);
   public static final VoxelShape NORTH_LEFT_DIFF_LEFT_SHAPE = Shapes.or(NORTH_LEFT_SHAPE, NORTH_LEFT_EXTENSION_PIECE);
   public static final VoxelShape EAST_LEFT_DIFF_LEFT_SHAPE = Shapes.or(EAST_LEFT_SHAPE, EAST_LEFT_EXTENSION_PIECE);
   public static final VoxelShape SOUTH_LEFT_DIFF_LEFT_SHAPE = Shapes.or(SOUTH_LEFT_SHAPE, SOUTH_LEFT_EXTENSION_PIECE);
   public static final VoxelShape WEST_LEFT_DIFF_LEFT_SHAPE = Shapes.or(WEST_LEFT_SHAPE, WEST_LEFT_EXTENSION_PIECE);
   public static final VoxelShape NORTH_MIDDLE_SHAPE = Shapes.or(TOP_PIECE, Block.box(0.0, 4.0, 1.0, 16.0, 12.0, 15.0));
   public static final VoxelShape EAST_MIDDLE_SHAPE = Shapes.or(TOP_PIECE, Block.box(1.0, 4.0, 0.0, 15.0, 12.0, 16.0));
   public static final VoxelShape SOUTH_MIDDLE_SHAPE = Shapes.or(TOP_PIECE, Block.box(0.0, 4.0, 1.0, 16.0, 12.0, 15.0));
   public static final VoxelShape WEST_MIDDLE_SHAPE = Shapes.or(TOP_PIECE, Block.box(1.0, 4.0, 0.0, 15.0, 12.0, 16.0));
   public static final VoxelShape NORTH_MIDDLE_DIFF_SHAPE = Shapes.or(SINGLE_SHAPE, new VoxelShape[]{NORTH_LEFT_EXTENSION_PIECE, NORTH_RIGHT_EXTENSION_PIECE});
   public static final VoxelShape EAST_MIDDLE_DIFF_SHAPE = Shapes.or(SINGLE_SHAPE, new VoxelShape[]{EAST_LEFT_EXTENSION_PIECE, EAST_RIGHT_EXTENSION_PIECE});
   public static final VoxelShape SOUTH_MIDDLE_DIFF_SHAPE = Shapes.or(SINGLE_SHAPE, new VoxelShape[]{SOUTH_LEFT_EXTENSION_PIECE, SOUTH_RIGHT_EXTENSION_PIECE});
   public static final VoxelShape WEST_MIDDLE_DIFF_SHAPE = Shapes.or(SINGLE_SHAPE, new VoxelShape[]{WEST_LEFT_EXTENSION_PIECE, WEST_RIGHT_EXTENSION_PIECE});
   public static final VoxelShape NORTH_RIGHT_SHAPE = Shapes.or(
      TOP_PIECE, new VoxelShape[]{SOUTH_EAST_LEG_PIECE, NORTH_EAST_LEG_PIECE, Block.box(0.0, 4.0, 1.0, 15.0, 12.0, 15.0)}
   );
   public static final VoxelShape EAST_RIGHT_SHAPE = Shapes.or(
      TOP_PIECE, new VoxelShape[]{SOUTH_WEST_LEG_PIECE, SOUTH_EAST_LEG_PIECE, Block.box(1.0, 4.0, 0.0, 15.0, 12.0, 15.0)}
   );
   public static final VoxelShape SOUTH_RIGHT_SHAPE = Shapes.or(
      TOP_PIECE, new VoxelShape[]{NORTH_WEST_LEG_PIECE, SOUTH_WEST_LEG_PIECE, Block.box(1.0, 4.0, 1.0, 16.0, 12.0, 15.0)}
   );
   public static final VoxelShape WEST_RIGHT_SHAPE = Shapes.or(
      TOP_PIECE, new VoxelShape[]{NORTH_EAST_LEG_PIECE, NORTH_WEST_LEG_PIECE, Block.box(1.0, 4.0, 1.0, 15.0, 12.0, 16.0)}
   );
   public static final VoxelShape NORTH_RIGHT_DIFF_SHAPE = Shapes.or(SINGLE_SHAPE, NORTH_LEFT_EXTENSION_PIECE);
   public static final VoxelShape EAST_RIGHT_DIFF_SHAPE = Shapes.or(SINGLE_SHAPE, EAST_LEFT_EXTENSION_PIECE);
   public static final VoxelShape SOUTH_RIGHT_DIFF_SHAPE = Shapes.or(SINGLE_SHAPE, SOUTH_LEFT_EXTENSION_PIECE);
   public static final VoxelShape WEST_RIGHT_DIFF_SHAPE = Shapes.or(SINGLE_SHAPE, WEST_LEFT_EXTENSION_PIECE);
   public static final VoxelShape NORTH_RIGHT_DIFF_RIGHT_SHAPE = Shapes.or(NORTH_LEFT_SHAPE, NORTH_RIGHT_EXTENSION_PIECE);
   public static final VoxelShape EAST_RIGHT_DIFF_RIGHT_SHAPE = Shapes.or(EAST_LEFT_SHAPE, EAST_RIGHT_EXTENSION_PIECE);
   public static final VoxelShape SOUTH_RIGHT_DIFF_RIGHT_SHAPE = Shapes.or(SOUTH_LEFT_SHAPE, SOUTH_RIGHT_EXTENSION_PIECE);
   public static final VoxelShape WEST_RIGHT_DIFF_RIGHT_SHAPE = Shapes.or(WEST_LEFT_SHAPE, WEST_RIGHT_EXTENSION_PIECE);
   protected final BlockState baseBlockState;

   public DrawerBlock(BlockState baseBlockState, Properties settings) {
      super(settings);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any())
                     .setValue(HORIZONTAL_CONNECTION, AdvancedHorizontalLinearConnectionBlock.SINGLE))
                  .setValue(WATERLOGGED, Boolean.FALSE))
               .setValue(FACING, Direction.NORTH))
            .setValue(OPEN, Boolean.FALSE)
      );
      this.baseBlockState = baseBlockState;
   }

   public MapCodec<? extends DrawerBlock> codec() {
      return CODEC;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new DrawerBlockEntity(pos, state);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{HORIZONTAL_CONNECTION, WATERLOGGED, FACING, OPEN});
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      AdvancedHorizontalLinearConnectionBlock connectionBlock = (AdvancedHorizontalLinearConnectionBlock)state.getValue(HORIZONTAL_CONNECTION);
      Direction direction = (Direction)state.getValue(FACING);

      return switch (direction) {
         case NORTH -> {
            switch (connectionBlock) {
               case LEFT:
                  yield NORTH_LEFT_SHAPE;
               case LEFT_DIFF:
                  yield NORTH_LEFT_DIFF_SHAPE;
               case LEFT_DIFF_LEFT:
                  yield NORTH_LEFT_DIFF_LEFT_SHAPE;
               case MIDDLE:
                  yield NORTH_MIDDLE_SHAPE;
               case MIDDLE_DIFF:
                  yield NORTH_MIDDLE_DIFF_SHAPE;
               case RIGHT:
                  yield NORTH_RIGHT_SHAPE;
               case RIGHT_DIFF:
                  yield NORTH_RIGHT_DIFF_SHAPE;
               case RIGHT_DIFF_RIGHT:
                  yield NORTH_RIGHT_DIFF_RIGHT_SHAPE;
               default:
                  yield SINGLE_SHAPE;
            }
         }
         case EAST -> {
            switch (connectionBlock) {
               case LEFT:
                  yield EAST_LEFT_SHAPE;
               case LEFT_DIFF:
                  yield EAST_LEFT_DIFF_SHAPE;
               case LEFT_DIFF_LEFT:
                  yield EAST_LEFT_DIFF_LEFT_SHAPE;
               case MIDDLE:
                  yield EAST_MIDDLE_SHAPE;
               case MIDDLE_DIFF:
                  yield EAST_MIDDLE_DIFF_SHAPE;
               case RIGHT:
                  yield EAST_RIGHT_SHAPE;
               case RIGHT_DIFF:
                  yield EAST_RIGHT_DIFF_SHAPE;
               case RIGHT_DIFF_RIGHT:
                  yield EAST_RIGHT_DIFF_RIGHT_SHAPE;
               default:
                  yield SINGLE_SHAPE;
            }
         }
         case SOUTH -> {
            switch (connectionBlock) {
               case LEFT:
                  yield SOUTH_LEFT_SHAPE;
               case LEFT_DIFF:
                  yield SOUTH_LEFT_DIFF_SHAPE;
               case LEFT_DIFF_LEFT:
                  yield SOUTH_LEFT_DIFF_LEFT_SHAPE;
               case MIDDLE:
                  yield SOUTH_MIDDLE_SHAPE;
               case MIDDLE_DIFF:
                  yield SOUTH_MIDDLE_DIFF_SHAPE;
               case RIGHT:
                  yield SOUTH_RIGHT_SHAPE;
               case RIGHT_DIFF:
                  yield SOUTH_RIGHT_DIFF_SHAPE;
               case RIGHT_DIFF_RIGHT:
                  yield SOUTH_RIGHT_DIFF_RIGHT_SHAPE;
               default:
                  yield SINGLE_SHAPE;
            }
         }
         case WEST -> {
            switch (connectionBlock) {
               case LEFT:
                  yield WEST_LEFT_SHAPE;
               case LEFT_DIFF:
                  yield WEST_LEFT_DIFF_SHAPE;
               case LEFT_DIFF_LEFT:
                  yield WEST_LEFT_DIFF_LEFT_SHAPE;
               case MIDDLE:
                  yield WEST_MIDDLE_SHAPE;
               case MIDDLE_DIFF:
                  yield WEST_MIDDLE_DIFF_SHAPE;
               case RIGHT:
                  yield WEST_RIGHT_SHAPE;
               case RIGHT_DIFF:
                  yield WEST_RIGHT_DIFF_SHAPE;
               case RIGHT_DIFF_RIGHT:
                  yield WEST_RIGHT_DIFF_RIGHT_SHAPE;
               default:
                  yield SINGLE_SHAPE;
            }
         }
         default -> SINGLE_SHAPE;
      };
   }

   protected RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
      boolean bl = fluidState.getType() == Fluids.WATER;
      return (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection())).setValue(WATERLOGGED, bl);
   }

   protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
      }

      return (BlockState)state.setValue(HORIZONTAL_CONNECTION, AdvancedHorizontalLinearConnectionBlock.setAdvancedHorizontalConnections(state, world, pos));
   }

   protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
      if (world.isClientSide) {
         return InteractionResult.SUCCESS;
      }

      BlockEntity blockEntity = world.getBlockEntity(pos);
      if (blockEntity instanceof DrawerBlockEntity) {
         player.openMenu((DrawerBlockEntity)blockEntity);
         player.awardStat(Stats.OPEN_BARREL);
         PiglinAi.angerNearbyPiglins(player, true);
      }

      return InteractionResult.CONSUME;
   }

   public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
      if (state.getBlock() != newState.getBlock()) {
         if (world.getBlockEntity(pos) instanceof DrawerBlockEntity boxBlockEntity) {
            Containers.dropContents(world, pos, boxBlockEntity);
            world.updateNeighbourForOutputSignal(pos, this);
         }

         super.onRemove(state, world, pos, newState, moved);
      }
   }

   protected void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
      BlockEntity blockEntity = world.getBlockEntity(pos);
      if (blockEntity instanceof DrawerBlockEntity) {
         ((DrawerBlockEntity)blockEntity).tick();
      }
   }

   protected FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   @Override
   public boolean isMatchingBlock(BlockState targetState) {
      return targetState.getBlock() instanceof DrawerBlock || targetState.getBlock() instanceof DeskBlock;
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   protected BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }
}
