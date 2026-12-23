package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.blockentities.MotionActivatedLightBlockEntity;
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

public class MotionActivatedLightBlock extends OwnableBlock implements SimpleWaterloggedBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty LIT = BlockStateProperties.LIT;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final VoxelShape SHAPE_NORTH = Shapes.or(Block.box(5.0, 3.0, 15.0, 11.0, 10.0, 16.0), Block.box(6.0, 5.0, 13.0, 10.0, 9.0, 15.0));
   private static final VoxelShape SHAPE_EAST = Shapes.or(Block.box(0.0, 3.0, 5.0, 1.0, 10.0, 11.0), Block.box(1.0, 5.0, 6.0, 3.0, 9.0, 10.0));
   private static final VoxelShape SHAPE_SOUTH = Shapes.or(Block.box(5.0, 3.0, 0.0, 11.0, 10.0, 1.0), Block.box(6.0, 5.0, 1.0, 10.0, 9.0, 3.0));
   private static final VoxelShape SHAPE_WEST = Shapes.or(Block.box(15.0, 3.0, 5.0, 16.0, 10.0, 11.0), Block.box(13.0, 5.0, 6.0, 15.0, 9.0, 10.0));

   public MotionActivatedLightBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(LIT, false))
            .setValue(WATERLOGGED, false)
      );
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      return switch ((Direction)state.getValue(FACING)) {
         case NORTH -> SHAPE_NORTH;
         case EAST -> SHAPE_EAST;
         case SOUTH -> SHAPE_SOUTH;
         case WEST -> SHAPE_WEST;
         default -> Shapes.block();
      };
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      Direction side = (Direction)state.getValue(FACING);
      return side != Direction.UP && side != Direction.DOWN && BlockUtils.isSideSolid(level, pos.relative(side.getOpposite()), side);
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Level level = ctx.getLevel();
      BlockPos pos = ctx.getClickedPos();
      Direction facing = ctx.getClickedFace();
      return facing != Direction.UP && facing != Direction.DOWN && BlockUtils.isSideSolid(level, pos.relative(facing.getOpposite()), facing)
         ? (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, facing))
            .setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER)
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

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean flag) {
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

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, LIT, WATERLOGGED});
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new MotionActivatedLightBlockEntity(pos, state);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return level.isClientSide
         ? null
         : BaseEntityBlock.createTickerHelper(type, (BlockEntityType)SCContent.MOTION_LIGHT_BLOCK_ENTITY.get(), LevelUtils::blockEntityTicker);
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
