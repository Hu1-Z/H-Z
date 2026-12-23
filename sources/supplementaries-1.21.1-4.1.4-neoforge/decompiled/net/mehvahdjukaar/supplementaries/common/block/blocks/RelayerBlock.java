package net.mehvahdjukaar.supplementaries.common.block.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public class RelayerBlock extends DirectionalBlock {
   public static final IntegerProperty POWER = BlockStateProperties.POWER;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   private static final MapCodec<RelayerBlock> CODEC = simpleCodec(RelayerBlock::new);

   public RelayerBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(POWER, 0))
            .setValue(POWERED, false)
      );
   }

   protected MapCodec<? extends DirectionalBlock> codec() {
      return CODEC;
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{POWER, POWERED, FACING});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      Direction dir = context.getNearestLookingDirection();
      BlockState state = (BlockState)this.defaultBlockState().setValue(FACING, dir);
      int p = this.getSignalInFront(context.getLevel(), context.getClickedPos(), dir);
      return (BlockState)((BlockState)state.setValue(POWER, p)).setValue(POWERED, p != 0);
   }

   public void setPlacedBy(Level worldIn, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      if (!worldIn.isClientSide) {
         this.updatePowerNextTick(state, worldIn, pos);
      }
   }

   protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
      super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
      this.updatePowerNextTick(state, level, pos);
   }

   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
      if (!level.isClientSide() && isMoving) {
         this.updatePowerNextTick(state, level, pos);
      }
   }

   private void updatePowerNextTick(BlockState state, Level level, BlockPos pos) {
      if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
         level.scheduleTick(pos, this, 1);
      }
   }

   private int getSignalInFront(Level level, BlockPos pos, Direction dir) {
      BlockPos behind = pos.relative(dir);
      int pow = level.getSignal(behind, dir);
      BlockState b = level.getBlockState(behind);
      if (b.getBlock() instanceof RedStoneWireBlock) {
         pow = Math.max((Integer)b.getValue(RedStoneWireBlock.POWER), pow);
      } else if (b.getBlock() instanceof DiodeBlock) {
         pow = Math.max(b.getSignal(level, behind, (Direction)b.getValue(DiodeBlock.FACING)), pow);
      } else if (b.is(this)) {
         pow = Math.max((Integer)b.getValue(POWER), pow);
      }

      return pow;
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource randomSource) {
      Direction front = (Direction)state.getValue(FACING);
      Direction back = front.getOpposite();
      int pow = this.getSignalInFront(level, pos, front);
      boolean powerChanged = pow != (Integer)state.getValue(POWER);
      level.setBlock(pos, (BlockState)((BlockState)state.setValue(POWERED, pow != 0)).setValue(POWER, Mth.clamp(pow, 0, 15)), 7);
      BlockPos blockPos = pos.relative(back);
      level.neighborChanged(blockPos, this, pos);
      level.updateNeighborsAtExceptFromFacing(blockPos, this, front);
      if (powerChanged) {
         updateRelayersLookingAt(level, pos, this, back);
      }
   }

   public static void updateRelayersLookingAt(Level level, BlockPos pos, Block source, Direction outputSide) {
      for (Direction dir : Direction.values()) {
         if (dir != outputSide) {
            BlockPos relayerPos = pos.relative(dir);
            BlockState relayer = level.getBlockState(relayerPos);
            if (relayer.getBlock() instanceof RelayerBlock && relayer.getValue(FACING) == dir.getOpposite()) {
               level.neighborChanged(relayerPos, source, pos);
            }
         }
      }
   }

   public boolean isSignalSource(BlockState state) {
      return true;
   }

   public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
      return state.getSignal(level, pos, direction);
   }

   public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
      return state.getValue(POWERED) && state.getValue(FACING) == direction ? (Integer)state.getValue(POWER) : 0;
   }

   public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction direction) {
      return direction == null ? false : direction == state.getValue(ObserverBlock.FACING);
   }
}
