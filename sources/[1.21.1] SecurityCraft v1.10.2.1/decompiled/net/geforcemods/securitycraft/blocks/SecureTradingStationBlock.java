package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.blockentities.SecureTradingStationBlockEntity;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.LevelUtils;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SecureTradingStationBlock extends DisguisableBlock {
   private static final VoxelShape BASE_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0);
   private static final VoxelShape[] OCCLUSION_SHAPES = new VoxelShape[]{
      Shapes.or(BASE_SHAPE, Block.box(0.0, 6.0, 0.0, 16.0, 9.0, 6.0)),
      Shapes.or(BASE_SHAPE, Block.box(10.0, 6.0, 0.0, 16.0, 9.0, 16.0)),
      Shapes.or(BASE_SHAPE, Block.box(0.0, 6.0, 10.0, 16.0, 9.0, 16.0)),
      Shapes.or(BASE_SHAPE, Block.box(0.0, 6.0, 0.0, 6.0, 9.0, 16.0))
   };
   public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final BooleanProperty HAS_REWARD = BooleanProperty.create("has_reward");

   public SecureTradingStationBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(POWERED, false)).setValue(HAS_REWARD, false))
               .setValue(FACING, Direction.NORTH))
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
      if (level.getBlockEntity(pos) instanceof SecureTradingStationBlockEntity be) {
         if (player instanceof ServerPlayer serverPlayer) {
            if (be.isDisabled()) {
               player.displayClientMessage(Utils.localize("gui.securitycraft:scManual.disabled"), true);
            } else if (be.isDenied(player)) {
               PlayerUtils.sendMessageToPlayer(
                  player, Utils.localize(this.getDescriptionId()), Utils.localize("messages.securitycraft:module.onDenylist"), ChatFormatting.RED
               );
            } else {
               serverPlayer.openMenu(be, pos);
            }
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)super.getStateForPlacement(context).setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      if (!level.isClientSide && state.getBlock() != newState.getBlock() && level.getBlockEntity(pos) instanceof SecureTradingStationBlockEntity be) {
         be.dropContents();
         if ((Boolean)state.getValue(POWERED)) {
            level.updateNeighborsAt(pos, this);
            BlockUtils.updateIndirectNeighbors(level, pos, this);
         }
      }

      super.onRemove(state, level, pos, newState, movedByPiston);
   }

   public boolean isSignalSource(BlockState state) {
      return true;
   }

   public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return state.getValue(POWERED) ? 15 : 0;
   }

   @Override
   public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
      return OCCLUSION_SHAPES[((Direction)state.getValue(FACING)).get2DDataValue()];
   }

   public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      return OCCLUSION_SHAPES[((Direction)state.getValue(FACING)).get2DDataValue()];
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{POWERED, HAS_REWARD, FACING, WATERLOGGED});
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new SecureTradingStationBlockEntity(pos, state);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return level.isClientSide
         ? createTickerHelper(type, (BlockEntityType)SCContent.SECURE_TRADING_STATION_BLOCK_ENTITY.get(), LevelUtils::blockEntityTicker)
         : null;
   }
}
