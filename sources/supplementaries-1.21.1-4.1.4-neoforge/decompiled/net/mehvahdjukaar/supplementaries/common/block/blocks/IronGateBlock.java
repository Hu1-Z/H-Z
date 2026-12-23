package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.QuarkCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.Plane;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class IronGateBlock extends FenceGateBlock implements SimpleWaterloggedBlock {
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private final boolean gold;

   public IronGateBlock(Properties properties, boolean gold) {
      super(WoodType.OAK, properties);
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(WATERLOGGED, Boolean.FALSE));
      this.gold = gold;
   }

   private static void soundAndEvent(BlockState state, Level level, BlockPos pos, @Nullable Player player) {
      boolean open = (Boolean)state.getValue(OPEN);
      level.playSound(
         player,
         pos,
         open ? BlockSetType.IRON.trapdoorOpen() : BlockSetType.IRON.trapdoorClose(),
         SoundSource.BLOCKS,
         1.0F,
         level.getRandom().nextFloat() * 0.1F + 0.9F
      );
      level.gameEvent(player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
   }

   public static BlockState messWithIronBarsState(LevelAccessor level, BlockPos clickedPos, BlockState original) {
      for (Direction d : Plane.HORIZONTAL) {
         BooleanProperty prop = (BooleanProperty)CrossCollisionBlock.PROPERTY_BY_DIRECTION.get(d);
         if (!(Boolean)original.getValue(prop)) {
            BlockState blockState = level.getBlockState(clickedPos.relative(d));
            if (blockState.getBlock() instanceof FenceGateBlock && ((Direction)blockState.getValue(FenceGateBlock.FACING)).getAxis() != d.getAxis()) {
               original = (BlockState)original.setValue(prop, true);
            }
         }
      }

      return original;
   }

   public SoundType getSoundType(BlockState state) {
      return SoundType.METAL;
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
      if ((Boolean)stateIn.getValue(WATERLOGGED)) {
         worldIn.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(worldIn));
      }

      if (CommonConfigs.Building.DOUBLE_IRON_GATE.get()
         && facing.getAxis().isVertical()
         && facingState.getBlock() instanceof IronGateBlock
         && !(Boolean)stateIn.getValue(POWERED)) {
         boolean open = (Boolean)facingState.getValue(OPEN);
         if (open != (Boolean)stateIn.getValue(OPEN) && stateIn.getValue(FACING) == facingState.getValue(FACING)) {
            stateIn = (BlockState)stateIn.setValue(OPEN, open);
         }
      }

      return stateIn;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, OPEN, POWERED, IN_WALL, WATERLOGGED});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Level world = context.getLevel();
      BlockPos blockpos = context.getClickedPos();
      boolean flag = world.hasNeighborSignal(blockpos);
      Direction direction = context.getHorizontalDirection();
      FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
      BlockState state = (BlockState)this.defaultBlockState().setValue(WATERLOGGED, fluidstate.is(FluidTags.WATER) && fluidstate.getAmount() == 8);
      return (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(FACING, direction)).setValue(OPEN, flag)).setValue(POWERED, flag))
         .setValue(IN_WALL, this.canConnect(world, blockpos, direction));
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext collisionContext) {
      return ((Direction)state.getValue(FACING)).getAxis() == Axis.X ? X_SHAPE : Z_SHAPE;
   }

   public void neighborChanged(BlockState state, Level world, BlockPos pos, Block neighborBlock, BlockPos fromPos, boolean moving) {
      if (!world.isClientSide) {
         boolean flag = world.hasNeighborSignal(pos);
         if ((Boolean)state.getValue(POWERED) != flag) {
            state = (BlockState)state.setValue(POWERED, flag);
            if ((!this.gold || !CommonConfigs.Building.CONSISTENT_GATE.get()) && (Boolean)state.getValue(OPEN) != flag) {
               state = (BlockState)state.setValue(OPEN, flag);
               soundAndEvent(state, world, pos, null);
            }
         }

         boolean connect = this.canConnect(world, pos, (Direction)state.getValue(FACING));
         world.setBlock(pos, (BlockState)state.setValue(IN_WALL, connect), 2);
      }
   }

   private boolean canConnect(LevelAccessor world, BlockPos pos, Direction dir) {
      return this.canConnectUp(world.getBlockState(pos.above()), world, pos.above())
         || this.canConnectSide(world.getBlockState(pos.relative(dir.getClockWise())))
         || this.canConnectSide(world.getBlockState(pos.relative(dir.getCounterClockWise())));
   }

   private boolean canConnectSide(BlockState state) {
      return state.getBlock() instanceof IronBarsBlock;
   }

   private boolean canConnectUp(BlockState state, LevelAccessor world, BlockPos pos) {
      return state.isFaceSturdy(world, pos, Direction.DOWN) || state.getBlock() instanceof IronGateBlock || state.getBlock() instanceof IronBarsBlock;
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
      if (((Boolean)state.getValue(POWERED) || !this.gold) && CommonConfigs.Building.CONSISTENT_GATE.get()) {
         return InteractionResult.PASS;
      }

      Direction dir = player.getDirection();
      float yaw = player.getYRot();
      if (CompatHandler.QUARK) {
         QuarkCompat.disableFenceGateStuff();
      }

      if (CommonConfigs.Building.DOUBLE_IRON_GATE.get()) {
         BlockPos up = pos.above();
         BlockState stateUp = level.getBlockState(up);
         if (stateUp.getBlock() instanceof IronGateBlock && stateUp.setValue(IN_WALL, false) == state.setValue(IN_WALL, false)) {
            this.openGate(stateUp, level, up, yaw);
         }

         BlockPos down = pos.below();
         BlockState stateDown = level.getBlockState(down);
         if (stateDown.getBlock() instanceof IronGateBlock && stateDown.setValue(IN_WALL, false) == state.setValue(IN_WALL, false)) {
            this.openGate(stateDown, level, down, yaw);
         }
      }

      this.openGate(state, level, pos, yaw);
      soundAndEvent(state, level, pos, player);
      if (CompatHandler.QUARK) {
         QuarkCompat.enableFenceGateStuff();
      }

      return InteractionResult.sidedSuccess(level.isClientSide);
   }

   private void openGate(BlockState state, Level world, BlockPos pos, float yaw) {
      if ((Boolean)state.getValue(OPEN)) {
         state = (BlockState)state.setValue(OPEN, Boolean.FALSE);
      } else {
         Direction myDir = (Direction)state.getValue(FACING);
         Direction dir = this.getClosest(yaw, myDir, myDir.getOpposite());
         state = (BlockState)state.setValue(FACING, dir);
         state = (BlockState)state.setValue(OPEN, Boolean.TRUE);
      }

      world.setBlock(pos, state, 10);
   }

   private Direction getClosest(float yaw, Direction... valid) {
      Direction closest = null;
      yaw = Mth.wrapDegrees(yaw);
      float min = 360.0F;

      for (Direction d : valid) {
         float angle = Mth.degreesDifferenceAbs(yaw, d.toYRot());
         if (angle < min) {
            min = angle;
            closest = d;
         }
      }

      return closest;
   }
}
