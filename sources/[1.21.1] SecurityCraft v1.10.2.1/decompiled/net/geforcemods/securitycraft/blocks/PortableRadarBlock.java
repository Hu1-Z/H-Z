package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.blockentities.PortableRadarBlockEntity;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.LevelUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PortableRadarBlock extends OwnableBlock implements SimpleWaterloggedBlock {
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final DirectionProperty FACING = BlockStateProperties.FACING;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final VoxelShape SHAPE_UP = Block.box(5.0, 0.0, 5.0, 11.0, 7.0, 11.0);
   private static final VoxelShape SHAPE_DOWN = Block.box(5.0, 9.0, 5.0, 11.0, 16.0, 11.0);
   private static final VoxelShape SHAPE_EAST = Block.box(0.0, 5.0, 5.0, 7.0, 11.0, 11.0);
   private static final VoxelShape SHAPE_WEST = Block.box(9.0, 5.0, 5.0, 16.0, 11.0, 11.0);
   private static final VoxelShape SHAPE_NORTH = Block.box(5.0, 5.0, 9.0, 11.0, 11.0, 16.0);
   private static final VoxelShape SHAPE_SOUTH = Block.box(5.0, 5.0, 0.0, 11.0, 11.0, 7.0);

   public PortableRadarBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(POWERED, false)).setValue(FACING, Direction.UP))
            .setValue(WATERLOGGED, false)
      );
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      return switch ((Direction)state.getValue(FACING)) {
         case EAST -> SHAPE_EAST;
         case WEST -> SHAPE_WEST;
         case NORTH -> SHAPE_NORTH;
         case SOUTH -> SHAPE_SOUTH;
         case UP -> SHAPE_UP;
         case DOWN -> SHAPE_DOWN;
         default -> Shapes.block();
      };
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Direction facing = ctx.getClickedFace();
      return BlockUtils.isSideSolid(ctx.getLevel(), ctx.getClickedPos().relative(facing.getOpposite()), facing)
         ? (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, facing))
            .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER)
         : null;
   }

   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      Direction facing = (Direction)state.getValue(FACING);
      return BlockUtils.isSideSolid(level, pos.relative(facing.getOpposite()), facing);
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block blockIn, BlockPos fromPos, boolean flag) {
      if (!this.canSurvive(state, level, pos)) {
         level.destroyBlock(pos, true);
      }
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (player.isCreative() && level.getBlockEntity(pos) instanceof IModuleInventory inv) {
         inv.getInventory().clear();
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())
         && !(Boolean)ConfigHandler.SERVER.vanillaToolBlockBreaking.get()
         && level.getBlockEntity(pos) instanceof IModuleInventory inv) {
         inv.dropAllModules();
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   public static void togglePowerOutput(Level level, BlockPos pos, boolean shouldPower) {
      BlockState state = level.getBlockState(pos);
      if (shouldPower != (Boolean)state.getValue(POWERED)) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(POWERED, shouldPower));
         BlockUtils.updateIndirectNeighbors(level, pos, (Block)SCContent.PORTABLE_RADAR.get(), ((Direction)state.getValue(FACING)).getOpposite());
      }
   }

   public boolean isSignalSource(BlockState state) {
      return true;
   }

   public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return state.getValue(POWERED) && ((IModuleInventory)level.getBlockEntity(pos)).isModuleEnabled(ModuleType.REDSTONE) ? 15 : 0;
   }

   public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return state.getValue(POWERED) && ((IModuleInventory)level.getBlockEntity(pos)).isModuleEnabled(ModuleType.REDSTONE) && state.getValue(FACING) == side
         ? 15
         : 0;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{POWERED, FACING, WATERLOGGED});
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new PortableRadarBlockEntity(pos, state);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return !level.isClientSide
         ? BaseEntityBlock.createTickerHelper(type, (BlockEntityType)SCContent.PORTABLE_RADAR_BLOCK_ENTITY.get(), LevelUtils::blockEntityTicker)
         : null;
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      Direction facing = (Direction)state.getValue(FACING);
      switch (mirror) {
         case LEFT_RIGHT:
            if (facing.getAxis() == Axis.Z) {
               return (BlockState)state.setValue(FACING, facing.getOpposite());
            }
            break;
         case FRONT_BACK:
            if (facing.getAxis() == Axis.X) {
               return (BlockState)state.setValue(FACING, facing.getOpposite());
            }
         case NONE:
      }

      return state;
   }
}
