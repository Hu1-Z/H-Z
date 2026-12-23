package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.blockentities.RetinalScannerBlockEntity;
import net.geforcemods.securitycraft.misc.OwnershipEvent;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.LevelUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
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
import net.neoforged.neoforge.common.NeoForge;

public class RetinalScannerBlock extends DisguisableBlock {
   public static final DirectionProperty FACING = BlockStateProperties.FACING;
   public static final DirectionProperty ROTATION = DirectionProperty.create("rotation", Plane.HORIZONTAL);
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

   public RetinalScannerBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH))
                  .setValue(ROTATION, Direction.NORTH))
               .setValue(POWERED, false))
            .setValue(WATERLOGGED, false)
      );
   }

   @Override
   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity entity, ItemStack stack) {
      if (entity instanceof Player player) {
         if (level.getBlockEntity(pos) instanceof RetinalScannerBlockEntity be) {
            be.setOwnerProfile(new ResolvableProfile(player.getGameProfile()));
         }

         NeoForge.EVENT_BUS.post(new OwnershipEvent(level, pos, player));
      }
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if ((Boolean)state.getValue(POWERED)) {
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(POWERED, false));
         BlockUtils.updateIndirectNeighbors(level, pos, (Block)SCContent.RETINAL_SCANNER.get());
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock()) && (Boolean)state.getValue(POWERED)) {
         level.updateNeighborsAt(pos, this);
         BlockUtils.updateIndirectNeighbors(level, pos, this);
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   public boolean isSignalSource(BlockState state) {
      return true;
   }

   public boolean shouldCheckWeakPower(BlockState state, SignalGetter level, BlockPos pos, Direction side) {
      return false;
   }

   public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return state.getValue(POWERED) ? 15 : 0;
   }

   public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return state.getValue(POWERED) ? 15 : 0;
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Direction facing = ctx.getNearestLookingDirection().getOpposite();
      BlockState state = (BlockState)super.getStateForPlacement(ctx).setValue(FACING, facing);
      if (facing != Direction.UP && facing != Direction.DOWN) {
         return (BlockState)state.setValue(ROTATION, facing);
      }

      Direction horizontalDir = ctx.getHorizontalDirection();
      return horizontalDir != Direction.NORTH && horizontalDir != Direction.SOUTH
         ? (BlockState)state.setValue(ROTATION, horizontalDir)
         : (BlockState)state.setValue(ROTATION, horizontalDir.getOpposite());
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, ROTATION, POWERED, WATERLOGGED});
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new RetinalScannerBlockEntity(pos, state);
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return level.isClientSide ? null : createTickerHelper(type, (BlockEntityType)SCContent.RETINAL_SCANNER_BLOCK_ENTITY.get(), LevelUtils::blockEntityTicker);
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)((BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING))))
         .setValue(ROTATION, rot.rotate((Direction)state.getValue(ROTATION)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }
}
