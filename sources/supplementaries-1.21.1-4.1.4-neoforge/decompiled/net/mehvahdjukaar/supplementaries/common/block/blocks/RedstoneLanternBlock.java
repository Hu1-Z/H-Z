package net.mehvahdjukaar.supplementaries.common.block.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

public class RedstoneLanternBlock extends LanternBlock {
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

   public RedstoneLanternBlock(Properties properties) {
      super(properties.lightLevel(state -> state.getValue(POWERED) ? 0 : 8));
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(HANGING, false)).setValue(WATERLOGGED, false))
            .setValue(POWERED, false)
      );
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{POWERED});
   }

   @Nullable
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      return state == null ? null : (BlockState)state.setValue(POWERED, this.hasNeighborSignal(context.getLevel(), context.getClickedPos(), state));
   }

   protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
      for (Direction direction : Direction.values()) {
         level.updateNeighborsAt(pos.relative(direction), this);
      }
   }

   protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!isMoving) {
         for (Direction direction : Direction.values()) {
            level.updateNeighborsAt(pos.relative(direction), this);
         }
      }
   }

   protected boolean hasNeighborSignal(Level level, BlockPos pos, BlockState state) {
      Direction toSupport = LanternBlock.getConnectedDirection(state).getOpposite();
      BlockPos supportPos = pos.relative(toSupport);
      BlockState support = level.getBlockState(supportPos);
      if (support.getSignal(level, supportPos, toSupport) > 0) {
         return true;
      }

      if (!support.isRedstoneConductor(level, supportPos)) {
         return false;
      }

      Direction toLantern = toSupport.getOpposite();

      for (Direction d : Direction.values()) {
         if (d != toLantern && level.getDirectSignal(supportPos.relative(d), d) > 0) {
            return true;
         }
      }

      return false;
   }

   protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
      if ((Boolean)state.getValue(POWERED) != this.hasNeighborSignal(level, pos, state) && !level.getBlockTicks().willTickThisTick(pos, this)) {
         level.scheduleTick(pos, this, 2);
      }
   }

   protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      boolean powered = this.hasNeighborSignal(level, pos, state);
      if (powered != (Boolean)state.getValue(POWERED)) {
         level.setBlock(pos, (BlockState)state.setValue(POWERED, powered), 3);
      }
   }

   protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return !state.getValue(POWERED) && side != Direction.DOWN ? 15 : 0;
   }

   protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
      return side == Direction.UP ? state.getSignal(level, pos, side) : 0;
   }

   protected boolean isSignalSource(BlockState state) {
      return true;
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if (!(Boolean)state.getValue(POWERED)) {
         Direction dir = Plane.HORIZONTAL.getRandomDirection(random);
         double side = (random.nextDouble() - 0.5) * 0.25;
         double x = pos.getX() + 0.5 + dir.getStepX() * 0.21 + dir.getStepZ() * side;
         double z = pos.getZ() + 0.5 + dir.getStepZ() * 0.21 + dir.getStepX() * side;
         double y = pos.getY() + (state.getValue(HANGING) ? 2 : 1) / 16.0 + random.nextDouble() * 5.0 / 16.0;
         level.addParticle(DustParticleOptions.REDSTONE, x, y, z, 0.0, 0.0, 0.0);
      }
   }
}
