package net.luckystudio.cozyhome.block.custom.counters;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class StorageCounterBlock extends BaseEntityBlock implements EntityBlock {
   public static final MapCodec<StorageCounterBlock> CODEC = simpleCodec(StorageCounterBlock::new);
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final VoxelShape COUNTER_TOP = Block.box(0.0, 12.0, 0.0, 16.0, 16.0, 16.0);
   public static final VoxelShape NORTH_STRAIGHT = Shapes.or(COUNTER_TOP, Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 14.0));
   public static final VoxelShape EAST_STRAIGHT = Shapes.or(COUNTER_TOP, Block.box(2.0, 0.0, 0.0, 16.0, 12.0, 16.0));
   public static final VoxelShape SOUTH_STRAIGHT = Shapes.or(COUNTER_TOP, Block.box(0.0, 0.0, 2.0, 16.0, 12.0, 16.0));
   public static final VoxelShape WEST_STRAIGHT = Shapes.or(COUNTER_TOP, Block.box(0.0, 0.0, 0.0, 14.0, 12.0, 16.0));

   public MapCodec<? extends StorageCounterBlock> codec() {
      return CODEC;
   }

   public StorageCounterBlock(Properties settings) {
      super(settings);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(FACING, Direction.NORTH)).setValue(OPEN, Boolean.FALSE)
      );
   }

   protected boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   protected int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos) {
      return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(world.getBlockEntity(pos));
   }

   protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
      if (world.isClientSide) {
         return InteractionResult.SUCCESS;
      }

      BlockEntity blockEntity = world.getBlockEntity(pos);
      if (blockEntity instanceof StorageCounterBlockEntity) {
         player.openMenu((StorageCounterBlockEntity)blockEntity);
         player.awardStat(Stats.OPEN_BARREL);
         PiglinAi.angerNearbyPiglins(player, true);
      }

      return InteractionResult.CONSUME;
   }

   public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
      if (state.getBlock() != newState.getBlock()) {
         if (world.getBlockEntity(pos) instanceof StorageCounterBlockEntity boxBlockEntity) {
            Containers.dropContents(world, pos, boxBlockEntity);
            world.updateNeighbourForOutputSignal(pos, this);
         }

         super.onRemove(state, world, pos, newState, moved);
      }
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      return (BlockState)this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
   }

   private VoxelShape getShape(BlockState state) {
      Direction direction = (Direction)state.getValue(FACING);
      if (direction == Direction.NORTH) {
         return NORTH_STRAIGHT;
      } else if (direction == Direction.SOUTH) {
         return SOUTH_STRAIGHT;
      } else if (direction == Direction.WEST) {
         return WEST_STRAIGHT;
      } else if (direction == Direction.EAST) {
         return EAST_STRAIGHT;
      } else {
         throw new IllegalStateException("Unexpected value: " + FACING);
      }
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new StorageCounterBlockEntity(pos, state);
   }

   protected RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return this.getShape(state);
   }

   protected int getLightBlock(BlockState state, BlockGetter world, BlockPos pos) {
      return super.getLightBlock(state, world, pos);
   }

   protected boolean useShapeForLightOcclusion(BlockState state) {
      return true;
   }

   protected float getShadeBrightness(BlockState state, BlockGetter world, BlockPos pos) {
      return super.getShadeBrightness(state, world, pos);
   }

   protected void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
      BlockEntity blockEntity = world.getBlockEntity(pos);
      if (blockEntity instanceof StorageCounterBlockEntity) {
         ((StorageCounterBlockEntity)blockEntity).tick();
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, OPEN});
   }

   protected BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   protected BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }
}
