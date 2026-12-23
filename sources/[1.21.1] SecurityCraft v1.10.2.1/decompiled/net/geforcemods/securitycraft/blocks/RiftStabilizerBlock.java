package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.blockentities.RiftStabilizerBlockEntity;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.misc.OwnershipEvent;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

public class RiftStabilizerBlock extends DisguisableBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   private static final VoxelShape SHAPE_LOWER = Shapes.or(Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0), Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0));
   private static final VoxelShape SHAPE_UPPER = Shapes.or(Block.box(2.0, 0.0, 2.0, 14.0, 5.0, 14.0), Block.box(4.0, 0.0, 4.0, 12.0, 8.0, 12.0));

   public RiftStabilizerBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH))
                  .setValue(HALF, DoubleBlockHalf.LOWER))
               .setValue(POWERED, false))
            .setValue(WATERLOGGED, false)
      );
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if ((Boolean)state.getValue(POWERED)) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(POWERED, false));
         BlockUtils.updateIndirectNeighbors(level, pos, this);
      }
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (level.getBlockEntity(pos) instanceof RiftStabilizerBlockEntity be && be.isOwnedBy(player)) {
         if (!level.isClientSide) {
            if (be.isDisabled()) {
               player.displayClientMessage(Utils.localize("gui.securitycraft:scManual.disabled"), true);
            } else {
               PacketDistributor.sendToPlayer((ServerPlayer)player, new OpenScreen(OpenScreen.DataType.RIFT_STABILIZER, pos), new CustomPacketPayload[0]);
            }
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      BlockPos pos = ctx.getClickedPos();
      Level level = ctx.getLevel();
      return pos.getY() < level.getMaxBuildHeight() - 1 && level.getBlockState(pos.above()).canBeReplaced(ctx)
         ? (BlockState)super.getStateForPlacement(ctx).setValue(FACING, ctx.getHorizontalDirection().getOpposite())
         : null;
   }

   @Override
   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      BlockPos posAbove = pos.above();
      level.setBlockAndUpdate(
         posAbove, DoublePlantBlock.copyWaterloggedFrom(level, posAbove, (BlockState)this.defaultBlockState().setValue(HALF, DoubleBlockHalf.UPPER))
      );
      if (placer instanceof Player player) {
         NeoForge.EVENT_BUS.post(new OwnershipEvent(level, posAbove, player));
      }

      super.setPlacedBy(level, pos, state, placer, stack);
      if (level.getBlockEntity(pos) instanceof RiftStabilizerBlockEntity bottom
         && bottom.hasCustomName()
         && level.getBlockEntity(posAbove) instanceof RiftStabilizerBlockEntity above) {
         above.setCustomName(bottom.getCustomName());
      }
   }

   @Override
   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      DoubleBlockHalf half = (DoubleBlockHalf)state.getValue(HALF);
      if (facing.getAxis() == Axis.Y && half == DoubleBlockHalf.LOWER == (facing == Direction.UP)) {
         return facingState.is(this) && facingState.getValue(HALF) != half
            ? (BlockState)state.setValue(POWERED, (Boolean)facingState.getValue(POWERED))
            : Blocks.AIR.defaultBlockState();
      } else {
         return half == DoubleBlockHalf.LOWER && facing == Direction.DOWN && !state.canSurvive(level, currentPos)
            ? Blocks.AIR.defaultBlockState()
            : super.updateShape(state, facing, facingState, level, currentPos, facingPos);
      }
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      BlockState disguisedState = IDisguisable.getDisguisedBlockState(level.getBlockEntity(pos)).orElse(state);
      if (disguisedState.getBlock() != this) {
         return disguisedState.getShape(level, pos, ctx);
      } else {
         return state.getValue(HALF) == DoubleBlockHalf.LOWER ? SHAPE_LOWER : SHAPE_UPPER;
      }
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (!level.isClientSide && player.isCreative()) {
         DoublePlantBlock.preventDropFromBottomPart(level, pos, state, player);
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   public boolean isSignalSource(BlockState state) {
      return true;
   }

   public boolean shouldCheckWeakPower(BlockState state, SignalGetter level, BlockPos pos, Direction side) {
      return false;
   }

   public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return state.getValue(POWERED) && state.getValue(HALF) == DoubleBlockHalf.LOWER && level.getBlockEntity(pos) instanceof RiftStabilizerBlockEntity be
         ? 15 - (int)be.getLastTeleportDistance()
         : 0;
   }

   public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return this.getSignal(state, level, pos, side);
   }

   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      return state.getValue(HALF) == DoubleBlockHalf.LOWER
            && level.getBlockEntity(pos) instanceof RiftStabilizerBlockEntity be
            && be.isModuleEnabled(ModuleType.REDSTONE)
            && be.getLastTeleportationType() != null
         ? be.getComparatorOutputFunction().applyAsInt(be.getLastTeleportationType())
         : 0;
   }

   public static RiftStabilizerBlockEntity getConnectedBlockEntity(Level level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      BlockPos connectedPos = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
      return level.getBlockEntity(connectedPos) instanceof RiftStabilizerBlockEntity be ? be : null;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, HALF, POWERED, WATERLOGGED});
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      BlockPos lowerPos = pos.below();
      BlockState lowerState = level.getBlockState(lowerPos);
      return state.getValue(HALF) == DoubleBlockHalf.LOWER || lowerState.is(this);
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new RiftStabilizerBlockEntity(pos, state);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return state.getValue(HALF) == DoubleBlockHalf.LOWER
         ? createTickerHelper(type, (BlockEntityType)SCContent.RIFT_STABILIZER_BLOCK_ENTITY.get(), LevelUtils::blockEntityTicker)
         : null;
   }
}
