package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.blockentities.AlarmBlockEntity;
import net.geforcemods.securitycraft.network.client.OpenScreen;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.LevelUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;

public class AlarmBlock extends OwnableBlock implements SimpleWaterloggedBlock {
   public static final BooleanProperty LIT = BlockStateProperties.LIT;
   public static final DirectionProperty FACING = BlockStateProperties.FACING;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final VoxelShape SHAPE_EAST = Block.box(0.0, 4.0, 4.0, 8.0, 12.0, 12.0);
   private static final VoxelShape SHAPE_WEST = Block.box(8.0, 4.0, 4.0, 16.0, 12.0, 12.0);
   private static final VoxelShape SHAPE_NORTH = Block.box(4.0, 4.0, 8.0, 12.0, 12.0, 16.0);
   private static final VoxelShape SHAPE_SOUTH = Block.box(4.0, 4.0, 0.0, 12.0, 12.0, 8.0);
   private static final VoxelShape SHAPE_UP = Block.box(4.0, 0.0, 4.0, 12.0, 8.0, 12.0);
   private static final VoxelShape SHAPE_DOWN = Block.box(4.0, 8.0, 4.0, 12.0, 16.0, 12.0);

   public AlarmBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.UP)).setValue(LIT, false))
            .setValue(WATERLOGGED, false)
      );
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (level.getBlockEntity(pos) instanceof AlarmBlockEntity be && be.isOwnedBy(player)) {
         if (!level.isClientSide) {
            if (be.isDisabled()) {
               player.displayClientMessage(Utils.localize("gui.securitycraft:scManual.disabled"), true);
            } else {
               PacketDistributor.sendToPlayer((ServerPlayer)player, new OpenScreen(OpenScreen.DataType.ALARM, pos), new CustomPacketPayload[0]);
            }
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      Direction facing = (Direction)state.getValue(FACING);
      return BlockUtils.isSideSolid(level, pos.relative(facing.getOpposite()), facing);
   }

   public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
      return direction != null && direction.getAxis() != Axis.Y;
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean flag) {
      if (!this.canSurvive(state, level, pos)) {
         level.destroyBlock(pos, true);
      }
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Level level = ctx.getLevel();
      BlockPos pos = ctx.getClickedPos();
      Direction facing = ctx.getClickedFace();
      return BlockUtils.isSideSolid(level, pos.relative(facing.getOpposite()), facing)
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

   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean flag) {
      if (!level.isClientSide) {
         level.scheduleTick(pos, state.getBlock(), 5);
      }
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (!level.isClientSide) {
         this.playSoundAndUpdate(level, pos);
         level.scheduleTick(pos, state.getBlock(), 5);
      }
   }

   public void onNeighborChange(BlockState state, LevelReader levelReader, BlockPos pos, BlockPos neighbor) {
      if (!levelReader.isClientSide() && levelReader instanceof Level level) {
         this.playSoundAndUpdate(level, pos);
         Direction facing = (Direction)state.getValue(FACING);
         if (!BlockUtils.isSideSolid(level, pos.relative(facing.getOpposite()), facing)) {
            level.destroyBlock(pos, true);
         }
      }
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

   private void playSoundAndUpdate(Level level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      if (state.getBlock() == SCContent.ALARM.get()) {
         if (level.getBlockEntity(pos) instanceof AlarmBlockEntity be) {
            if (level.getBestNeighborSignal(pos) > 0) {
               boolean isPowered = be.isPowered();
               if (!isPowered) {
                  level.setBlockAndUpdate(pos, (BlockState)state.setValue(LIT, true));
                  be.setPowered(true);
               }
            } else {
               boolean isPowered = be.isPowered();
               if (isPowered) {
                  level.setBlockAndUpdate(pos, (BlockState)state.setValue(LIT, false));
                  be.setPowered(false);
               }
            }
         }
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
      return new AlarmBlockEntity(pos, state);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return createTickerHelper(type, (BlockEntityType)SCContent.ALARM_BLOCK_ENTITY.get(), LevelUtils::blockEntityTicker);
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
