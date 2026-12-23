package net.geforcemods.securitycraft.blocks.mines;

import java.util.stream.Stream;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.blockentities.ClaymoreBlockEntity;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.LevelUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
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
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ClaymoreBlock extends ExplosiveBlock implements SimpleWaterloggedBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty DEACTIVATED = BooleanProperty.create("deactivated");
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final VoxelShape NORTH = Stream.of(
         Block.box(4.0, 0.0, 8.0, 12.0, 6.0, 9.0), Block.box(5.0, 0.0, 7.0, 11.0, 6.0, 8.0), Block.box(6.0, 6.0, 8.0, 10.0, 7.0, 9.0)
      )
      .reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR))
      .get();
   private static final VoxelShape EAST = Stream.of(
         Block.box(7.0, 0.0, 4.0, 8.0, 6.0, 12.0), Block.box(8.0, 0.0, 5.0, 9.0, 6.0, 11.0), Block.box(7.0, 6.0, 6.0, 8.0, 7.0, 10.0)
      )
      .reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR))
      .get();
   private static final VoxelShape SOUTH = Stream.of(
         Block.box(4.0, 0.0, 7.0, 12.0, 6.0, 8.0), Block.box(5.0, 0.0, 8.0, 11.0, 6.0, 9.0), Block.box(6.0, 6.0, 7.0, 10.0, 7.0, 8.0)
      )
      .reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR))
      .get();
   private static final VoxelShape WEST = Stream.of(
         Block.box(8.0, 0.0, 4.0, 9.0, 6.0, 12.0), Block.box(7.0, 0.0, 5.0, 8.0, 6.0, 11.0), Block.box(8.0, 6.0, 6.0, 9.0, 7.0, 10.0)
      )
      .reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR))
      .get();

   public ClaymoreBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(DEACTIVATED, false))
            .setValue(WATERLOGGED, false)
      );
   }

   @Override
   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (level.getBlockEntity(pos) instanceof ClaymoreBlockEntity be && be.isOwnedBy(player)) {
         if (!level.isClientSide) {
            player.openMenu(be);
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block blockIn, BlockPos fromPos, boolean flag) {
      if (level.getBlockState(pos.below()).isAir()) {
         level.destroyBlock(pos, true);
      }
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return BlockUtils.isSideSolid(level, pos.below(), Direction.UP);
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

   public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
      if (!player.isCreative()
         && !level.isClientSide
         && !(Boolean)level.getBlockState(pos).getValue(DEACTIVATED)
         && level.getBlockEntity(pos) instanceof ClaymoreBlockEntity claymore
         && claymore.getTargetingMode().allowsPlayers()
         && (!claymore.isOwnedBy(player) || !claymore.ignoresOwner())) {
         this.explode(level, pos);
      }

      return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
   }

   public void wasExploded(Level level, BlockPos pos, Explosion explosion) {
      if (!level.isClientSide && level.getBlockState(pos).hasProperty(DEACTIVATED) && !(Boolean)level.getBlockState(pos).getValue(DEACTIVATED)) {
         if (pos.equals(BlockPos.containing(explosion.center()))) {
            return;
         }

         this.explode(level, pos);
      }
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      return (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection())).setValue(DEACTIVATED, false))
         .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER);
   }

   @Override
   public boolean activateMine(Level level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      if ((Boolean)state.getValue(DEACTIVATED)) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(DEACTIVATED, false));
         level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean defuseMine(Level level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      if (!(Boolean)state.getValue(DEACTIVATED)) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(DEACTIVATED, true));
         level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void explode(Level level, BlockPos pos) {
      if (!level.isClientSide) {
         level.destroyBlock(pos, false);
         level.explode(
            null,
            pos.getX(),
            pos.getY(),
            pos.getZ(),
            ConfigHandler.SERVER.smallerMineExplosion.get() ? 1.5F : 3.5F,
            (Boolean)ConfigHandler.SERVER.shouldSpawnFire.get(),
            BlockUtils.getExplosionInteraction()
         );
      }
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (player.isCreative() && level.getBlockEntity(pos) instanceof IModuleInventory inv) {
         inv.getInventory().clear();
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ClaymoreBlockEntity be) {
         if (!(Boolean)ConfigHandler.SERVER.vanillaToolBlockBreaking.get()) {
            be.dropAllModules();
         }

         Containers.dropContents(level, pos, be.getLensContainer());
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      return switch ((Direction)state.getValue(FACING)) {
         case NORTH -> NORTH;
         case EAST -> EAST;
         case SOUTH -> SOUTH;
         case WEST -> WEST;
         default -> Shapes.block();
      };
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, DEACTIVATED, WATERLOGGED});
   }

   @Override
   public boolean isActive(Level level, BlockPos pos) {
      return !(Boolean)level.getBlockState(pos).getValue(DEACTIVATED);
   }

   @Override
   public boolean explodesWhenInteractedWith() {
      return false;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new ClaymoreBlockEntity(pos, state);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return level.isClientSide ? null : createTickerHelper(type, (BlockEntityType)SCContent.CLAYMORE_BLOCK_ENTITY.get(), LevelUtils::blockEntityTicker);
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }
}
