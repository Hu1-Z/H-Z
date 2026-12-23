package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity;
import net.geforcemods.securitycraft.entity.camera.SecurityCamera;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.network.client.SetCameraView;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.LevelUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.Plane;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;

public class SecurityCameraBlock extends DisguisableBlock implements SimpleWaterloggedBlock {
   public static final DirectionProperty FACING = DirectionProperty.create("facing", facing -> facing != Direction.UP);
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final BooleanProperty BEING_VIEWED = BooleanProperty.create("being_viewed");
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final VoxelShape SHAPE_SOUTH = Shapes.create(new AABB(0.275F, 0.25, 0.0, 0.7F, 0.8F, 0.85F));
   private static final VoxelShape SHAPE_NORTH = Shapes.create(new AABB(0.275F, 0.25, 0.15F, 0.7F, 0.8F, 1.0));
   private static final VoxelShape SHAPE_WEST = Shapes.create(new AABB(0.125, 0.25, 0.275F, 1.0, 0.8F, 0.725F));
   private static final VoxelShape SHAPE = Shapes.create(new AABB(0.0, 0.25, 0.275F, 0.85F, 0.8F, 0.725F));
   private static final VoxelShape SHAPE_DOWN = Shapes.or(
      Block.box(7.0, 15.0, 5.0, 9.0, 16.0, 11.0),
      Shapes.or(
         Block.box(6.0, 15.0, 6.0, 7.0, 16.0, 10.0),
         Shapes.or(
            Block.box(5.0, 15.0, 7.0, 6.0, 16.0, 9.0),
            Shapes.or(
               Block.box(9.0, 15.0, 6.0, 10.0, 16.0, 10.0), Shapes.or(Block.box(10.0, 15.0, 7.0, 11.0, 16.0, 9.0), Block.box(7.0, 14.0, 7.0, 9.0, 15.0, 9.0))
            )
         )
      )
   );

   public SecurityCameraBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH))
                  .setValue(POWERED, false))
               .setValue(BEING_VIEWED, false))
            .setValue(WATERLOGGED, false)
      );
   }

   protected ItemInteractionResult useItemOn(
      ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
   ) {
      return stack.is((Item)SCContent.CAMERA_MONITOR.get())
         ? ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION
         : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (level.getBlockEntity(pos) instanceof SecurityCameraBlockEntity be && be.isOwnedBy(player)) {
         if (!level.isClientSide) {
            player.openMenu(be);
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (player.isCreative() && level.getBlockEntity(pos) instanceof IModuleInventory inv) {
         inv.getInventory().clear();
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SecurityCameraBlockEntity be) {
         if (!(Boolean)ConfigHandler.SERVER.vanillaToolBlockBreaking.get()) {
            be.dropAllModules();
         }

         Containers.dropContents(level, pos, be.getLensContainer());
      }

      level.updateNeighborsAt(pos.north(), state.getBlock());
      level.updateNeighborsAt(pos.south(), state.getBlock());
      level.updateNeighborsAt(pos.east(), state.getBlock());
      level.updateNeighborsAt(pos.west(), state.getBlock());
      super.onRemove(state, level, pos, newState, isMoving);
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      if (disguisedState.getBlock() != this) {
         return disguisedState.getShape(level, pos, ctx);
      }

      return switch ((Direction)state.getValue(FACING)) {
         case SOUTH -> SHAPE_SOUTH;
         case NORTH -> SHAPE_NORTH;
         case WEST -> SHAPE_WEST;
         case DOWN -> SHAPE_DOWN;
         default -> SHAPE;
      };
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Direction direction = ctx.getClickedFace();
      if (direction == Direction.UP) {
         return null;
      }

      Level level = ctx.getLevel();
      BlockPos pos = ctx.getClickedPos();
      BlockState state = (BlockState)this.defaultBlockState().setValue(FACING, direction);
      if (!this.canSurvive(state, level, pos)) {
         for (Direction newFacing : Plane.HORIZONTAL) {
            state = (BlockState)state.setValue(FACING, newFacing);
            if (this.canSurvive(state, level, pos)) {
               break;
            }
         }
      }

      return (BlockState)state.setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
   }

   public void mountCamera(Level level, BlockPos pos, Player player) {
      if (!level.isClientSide) {
         ServerLevel serverLevel = (ServerLevel)level;
         ServerPlayer serverPlayer = (ServerPlayer)player;
         SectionPos chunkPos = SectionPos.of(pos);
         int viewDistance = Mth.clamp(serverPlayer.requestedViewDistance(), 2, serverPlayer.server.getPlayerList().getViewDistance());
         if (serverPlayer.getCamera() instanceof SecurityCamera cam) {
            cam.discard();
         }

         SecurityCamera dummyEntity = new SecurityCamera(level, pos);
         dummyEntity.setChunkLoadingDistance(viewDistance);
         serverPlayer.camera = dummyEntity;
         level.addFreshEntity(dummyEntity);

         for (int x = chunkPos.getX() - viewDistance; x <= chunkPos.getX() + viewDistance; x++) {
            for (int z = chunkPos.getZ() - viewDistance; z <= chunkPos.getZ() + viewDistance; z++) {
               SecurityCraft.CAMERA_TICKET_CONTROLLER.forceChunk(serverLevel, dummyEntity, x, z, true, false);
            }
         }

         PacketDistributor.sendToPlayer(serverPlayer, new SetCameraView(dummyEntity.getId()), new CustomPacketPayload[0]);
         if (level.getBlockEntity(pos) instanceof SecurityCameraBlockEntity cam) {
            cam.startViewing();
         }
      }
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      Direction facing = (Direction)state.getValue(FACING);
      return BlockUtils.isSideSolid(level, pos.relative(facing.getOpposite()), facing);
   }

   @Override
   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
   }

   @Override
   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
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

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean flag) {
      if (!this.canSurvive(state, level, pos)) {
         level.destroyBlock(pos, true);
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, POWERED, BEING_VIEWED, WATERLOGGED});
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new SecurityCameraBlockEntity(pos, state);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return createTickerHelper(type, (BlockEntityType)SCContent.SECURITY_CAMERA_BLOCK_ENTITY.get(), LevelUtils::blockEntityTicker);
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
