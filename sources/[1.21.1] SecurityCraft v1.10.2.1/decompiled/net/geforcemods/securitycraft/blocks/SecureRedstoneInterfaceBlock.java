package net.geforcemods.securitycraft.blocks;

import java.util.Arrays;
import java.util.List;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.IDoorActivator;
import net.geforcemods.securitycraft.blockentities.SecureRedstoneInterfaceBlockEntity;
import net.geforcemods.securitycraft.network.client.OpenScreen;
import net.geforcemods.securitycraft.util.LevelUtils;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;

public class SecureRedstoneInterfaceBlock extends DisguisableBlock {
   public static final BooleanProperty SENDER = BooleanProperty.create("sender");
   public static final DirectionProperty FACING = BlockStateProperties.FACING;
   private static final VoxelShape[] SENDER_SHAPES = new VoxelShape[]{
      Shapes.or(Block.box(0.0, 9.0, 0.0, 16.0, 16.0, 16.0), Block.box(7.0, 1.0, 7.0, 9.0, 9.0, 9.0)),
      Shapes.or(Block.box(0.0, 0.0, 0.0, 16.0, 7.0, 16.0), Block.box(7.0, 7.0, 7.0, 9.0, 15.0, 9.0)),
      Shapes.or(Block.box(0.0, 0.0, 9.0, 16.0, 16.0, 16.0), Block.box(7.0, 7.0, 1.0, 9.0, 9.0, 9.0)),
      Shapes.or(Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 7.0), Block.box(7.0, 7.0, 7.0, 9.0, 9.0, 15.0)),
      Shapes.or(Block.box(9.0, 0.0, 0.0, 16.0, 16.0, 16.0), Block.box(1.0, 7.0, 7.0, 9.0, 9.0, 9.0)),
      Shapes.or(Block.box(0.0, 0.0, 0.0, 7.0, 16.0, 16.0), Block.box(7.0, 7.0, 7.0, 15.0, 9.0, 9.0))
   };
   private static final VoxelShape[] RECEIVER_SHAPES = new VoxelShape[]{
      Shapes.or(Block.box(0.0, 9.0, 0.0, 16.0, 16.0, 16.0), Block.box(7.0, 3.0, 7.0, 9.0, 9.0, 9.0)),
      Shapes.or(Block.box(0.0, 0.0, 0.0, 16.0, 7.0, 16.0), Block.box(7.0, 7.0, 7.0, 9.0, 13.0, 9.0)),
      Shapes.or(Block.box(0.0, 0.0, 9.0, 16.0, 16.0, 16.0), Block.box(7.0, 7.0, 3.0, 9.0, 9.0, 9.0)),
      Shapes.or(Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 7.0), Block.box(7.0, 7.0, 7.0, 9.0, 9.0, 13.0)),
      Shapes.or(Block.box(9.0, 0.0, 0.0, 16.0, 16.0, 16.0), Block.box(3.0, 7.0, 7.0, 9.0, 9.0, 9.0)),
      Shapes.or(Block.box(0.0, 0.0, 0.0, 7.0, 16.0, 16.0), Block.box(7.0, 7.0, 7.0, 13.0, 9.0, 9.0))
   };

   public SecureRedstoneInterfaceBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(SENDER, true)).setValue(FACING, Direction.UP)).setValue(WATERLOGGED, false)
      );
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      return disguisedState.getBlock() != this
         ? disguisedState.getShape(level, pos, ctx)
         : (state.getValue(SENDER) ? SENDER_SHAPES : RECEIVER_SHAPES)[((Direction)state.getValue(FACING)).get3DDataValue()];
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (level.getBlockEntity(pos) instanceof SecureRedstoneInterfaceBlockEntity be && be.isOwnedBy(player)) {
         if (!level.isClientSide) {
            if (be.isDisabled()) {
               player.displayClientMessage(Utils.localize("gui.securitycraft:scManual.disabled"), true);
            } else if (be.getOwner().isValidated()) {
               PacketDistributor.sendToPlayer(
                  (ServerPlayer)player, new OpenScreen(OpenScreen.DataType.SECURE_REDSTONE_INTERFACE, pos), new CustomPacketPayload[0]
               );
            } else {
               PlayerUtils.sendMessageToPlayer(
                  player,
                  Utils.localize(this.getDescriptionId()),
                  Utils.localize("messages.securitycraft:universalOwnerChanger.ownerInvalidated"),
                  ChatFormatting.RED
               );
            }
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   protected boolean isSignalSource(BlockState state) {
      return !(Boolean)state.getValue(SENDER);
   }

   protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
      if (level.getBlockEntity(pos) instanceof SecureRedstoneInterfaceBlockEntity be && be.isSender() && !be.isDisabled()) {
         be.refreshPower();
      }
   }

   protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
      return state.getValue(FACING) == direction ? this.getSignal(state, level, pos, direction) : 0;
   }

   protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
      return level.getBlockEntity(pos) instanceof SecureRedstoneInterfaceBlockEntity be ? be.getRedstonePowerOutput() : 0;
   }

   protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof SecureRedstoneInterfaceBlockEntity be) {
         be.disabled.setValue(true);
         if (be.isSender()) {
            be.tellSimilarReceiversToRefresh();
         } else {
            be.updateNeighbors();
         }
      }

      super.onRemove(state, level, pos, newState, movedByPiston);
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      return (BlockState)super.getStateForPlacement(ctx).setValue(FACING, ctx.getClickedFace());
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new SecureRedstoneInterfaceBlockEntity(pos, state);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return createTickerHelper(type, (BlockEntityType)SCContent.SECURE_REDSTONE_INTERFACE_BLOCK_ENTITY.get(), LevelUtils::blockEntityTicker);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{SENDER, FACING, WATERLOGGED});
   }

   public static class DoorActivator implements IDoorActivator {
      private final List<Block> blocks = Arrays.asList((Block)SCContent.SECURE_REDSTONE_INTERFACE.get());

      @Override
      public boolean isPowering(Level level, BlockPos pos, BlockState state, BlockEntity blockEntity, Direction direction, int distance) {
         return !(Boolean)state.getValue(SecureRedstoneInterfaceBlock.SENDER)
            && blockEntity instanceof SecureRedstoneInterfaceBlockEntity be
            && be.isProtectedSignal()
            && be.getPower() > 0;
      }

      @Override
      public List<Block> getBlocks() {
         return this.blocks;
      }
   }
}
