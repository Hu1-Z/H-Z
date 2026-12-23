package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IPasscodeProtected;
import net.geforcemods.securitycraft.misc.SaltData;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public abstract class AbstractPanelBlock extends OwnableBlock implements SimpleWaterloggedBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final EnumProperty<AttachFace> FACE = BlockStateProperties.ATTACH_FACE;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

   protected AbstractPanelBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH))
                  .setValue(POWERED, false))
               .setValue(FACE, AttachFace.WALL))
            .setValue(WATERLOGGED, false)
      );
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if ((Boolean)state.getValue(POWERED)) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(POWERED, false));
         BlockUtils.updateIndirectNeighbors(level, pos, this, getConnectedDirection(state).getOpposite());
      }
   }

   public boolean isSignalSource(BlockState state) {
      return true;
   }

   public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return state.getValue(POWERED) ? 15 : 0;
   }

   public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return state.getValue(POWERED) && getConnectedDirection(state) == side ? 15 : 0;
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return canAttach(level, pos, getConnectedDirection(state).getOpposite());
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Level level = ctx.getLevel();
      BlockPos pos = ctx.getClickedPos();

      for (Direction direction : ctx.getNearestLookingDirections()) {
         BlockState state;
         if (direction.getAxis() == Axis.Y) {
            state = (BlockState)((BlockState)this.defaultBlockState().setValue(FACE, direction == Direction.UP ? AttachFace.CEILING : AttachFace.FLOOR))
               .setValue(FACING, ctx.getHorizontalDirection());
         } else {
            state = (BlockState)((BlockState)this.defaultBlockState().setValue(FACE, AttachFace.WALL)).setValue(FACING, direction.getOpposite());
         }

         if (state.canSurvive(level, pos)) {
            return (BlockState)((BlockState)state.setValue(POWERED, false)).setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
         }
      }

      return null;
   }

   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos pos, BlockPos facingPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return getConnectedDirection(state).getOpposite() == facing && !state.canSurvive(level, pos)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(state, facing, facingState, level, pos, facingPos);
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (player.isCreative() && level.getBlockEntity(pos) instanceof IModuleInventory inv) {
         inv.getInventory().clear();
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())) {
         BlockEntity be = level.getBlockEntity(pos);
         if (!(Boolean)ConfigHandler.SERVER.vanillaToolBlockBreaking.get() && be instanceof IModuleInventory inv) {
            inv.dropAllModules();
         }

         if ((Boolean)state.getValue(POWERED)) {
            level.updateNeighborsAt(pos, this);
            level.updateNeighborsAt(pos.relative(getConnectedDirection(state).getOpposite()), this);
         }

         if (be instanceof IPasscodeProtected passcodeProtected) {
            SaltData.removeSalt(passcodeProtected.getSaltKey());
         }
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, POWERED, FACE, WATERLOGGED});
   }

   public void activate(BlockState state, Level level, BlockPos pos, int signalLength) {
      level.setBlockAndUpdate(pos, (BlockState)state.cycle(POWERED));
      BlockUtils.updateIndirectNeighbors(level, pos, this, getConnectedDirection(state).getOpposite());
      if (signalLength > 0) {
         level.scheduleTick(pos, this, signalLength);
      }
   }

   public static Direction getConnectedDirection(BlockState state) {
      return switch ((AttachFace)state.getValue(FACE)) {
         case CEILING -> Direction.DOWN;
         case FLOOR -> Direction.UP;
         default -> (Direction)state.getValue(FACING);
      };
   }

   public static boolean canAttach(LevelReader level, BlockPos pos, Direction direction) {
      BlockPos relativePos = pos.relative(direction);
      return level.getBlockState(relativePos).isFaceSturdy(level, relativePos, direction.getOpposite());
   }
}
