package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.blockentities.FrameBlockEntity;
import net.geforcemods.securitycraft.components.NamedPositions;
import net.geforcemods.securitycraft.network.client.InteractWithFrame;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.LevelUtils;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;

public class FrameBlock extends OwnableBlock implements SimpleWaterloggedBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final VoxelShape SHAPE_NORTH = Shapes.joinUnoptimized(Shapes.block(), Block.box(1.0, 1.0, 0.0, 15.0, 15.0, 1.0), BooleanOp.ONLY_FIRST);
   private static final VoxelShape SHAPE_EAST = Shapes.joinUnoptimized(Shapes.block(), Block.box(15.0, 1.0, 1.0, 16.0, 15.0, 15.0), BooleanOp.ONLY_FIRST);
   private static final VoxelShape SHAPE_SOUTH = Shapes.joinUnoptimized(Shapes.block(), Block.box(1.0, 1.0, 15.0, 15.0, 15.0, 16.0), BooleanOp.ONLY_FIRST);
   private static final VoxelShape SHAPE_WEST = Shapes.joinUnoptimized(Shapes.block(), Block.box(0.0, 1.0, 1.0, 1.0, 15.0, 15.0), BooleanOp.ONLY_FIRST);

   public FrameBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(POWERED, false))
            .setValue(WATERLOGGED, false)
      );
   }

   @Override
   public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
      return BlockUtils.getDestroyProgress(this::defaultDestroyProgress, this.destroyTimeForOwner, state, player, level, pos, true);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      return switch ((Direction)state.getValue(FACING)) {
         case NORTH -> SHAPE_NORTH;
         case EAST -> SHAPE_EAST;
         case SOUTH -> SHAPE_SOUTH;
         case WEST -> SHAPE_WEST;
         default -> Shapes.empty();
      };
   }

   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (stack.getItem() == SCContent.CAMERA_MONITOR.get() && level.getBlockEntity(pos) instanceof FrameBlockEntity be) {
         if (!(Boolean)ConfigHandler.SERVER.frameFeedViewingEnabled.get()) {
            PlayerUtils.sendMessageToPlayer(
               player,
               Utils.localize(((FrameBlock)SCContent.FRAME.get()).getDescriptionId()),
               Utils.localize("messages.securitycraft:frame.disabled"),
               ChatFormatting.RED
            );
         } else if (!be.isOwnedBy(player)) {
            PlayerUtils.sendMessageToPlayer(
               player,
               Utils.localize(((FrameBlock)SCContent.FRAME.get()).getDescriptionId()),
               Utils.localize("messages.securitycraft:notOwned", be.getOwner().getName()),
               ChatFormatting.RED
            );
         } else if (stack.has((DataComponentType)SCContent.BOUND_CAMERAS.get())) {
            NamedPositions cameras = (NamedPositions)stack.get(SCContent.BOUND_CAMERAS);
            if (!cameras.isEmpty()) {
               if (be.applyCameraPositions(stack) && !level.isClientSide) {
                  be.unsetCurrentCameraOnServer();
                  PlayerUtils.sendMessageToPlayer(
                     player,
                     Utils.localize(((FrameBlock)SCContent.FRAME.get()).getDescriptionId()),
                     Utils.localize("messages.securitycraft:frame.camerasSet"),
                     ChatFormatting.GREEN
                  );
               }
            } else {
               PlayerUtils.sendMessageToPlayer(
                  player,
                  Utils.localize(((FrameBlock)SCContent.FRAME.get()).getDescriptionId()),
                  Utils.localize("messages.securitycraft:frame.emptyMonitor"),
                  ChatFormatting.RED
               );
            }
         }

         return ItemInteractionResult.SUCCESS;
      } else {
         return stack.getItem() == SCContent.KEY_PANEL.get()
            ? ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION
            : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (!(level.getBlockEntity(pos) instanceof FrameBlockEntity be)) {
         return InteractionResult.PASS;
      } else {
         boolean ownedByUser = be.isOwnedBy(player);
         if (be.isDisabled()) {
            player.displayClientMessage(Utils.localize("gui.securitycraft:scManual.disabled"), true);
         } else if (!(Boolean)ConfigHandler.SERVER.frameFeedViewingEnabled.get()) {
            PlayerUtils.sendMessageToPlayer(
               player,
               Utils.localize(((FrameBlock)SCContent.FRAME.get()).getDescriptionId()),
               Utils.localize("messages.securitycraft:frame.disabled"),
               ChatFormatting.RED
            );
         } else if (!level.isClientSide && (ownedByUser || be.isAllowed(player)) && !be.getCameraPositions().isEmpty()) {
            PacketDistributor.sendToPlayer((ServerPlayer)player, new InteractWithFrame(pos, ownedByUser), new CustomPacketPayload[0]);
         }

         return InteractionResult.SUCCESS;
      }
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

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      return (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite()))
         .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, POWERED, WATERLOGGED});
   }

   protected boolean isPathfindable(BlockState state, PathComputationType pathType) {
      return false;
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new FrameBlockEntity(pos, state);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return createTickerHelper(type, (BlockEntityType)SCContent.FRAME_BLOCK_ENTITY.get(), LevelUtils::blockEntityTicker);
   }
}
