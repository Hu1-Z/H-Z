package com.ordana.immersive_weathering.blocks.rusty;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;

public class RustAffectedDoorBlock extends DoorBlock {
   protected final Rustable.RustLevel rustLevel;

   public RustAffectedDoorBlock(Rustable.RustLevel rustLevel, Properties properties) {
      super(BlockSetType.IRON, properties);
      this.rustLevel = rustLevel;
   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
      DoubleBlockHalf doubleBlockHalf = (DoubleBlockHalf)state.getValue(HALF);
      if ((direction == Direction.UP && doubleBlockHalf == DoubleBlockHalf.LOWER || direction == Direction.DOWN && doubleBlockHalf == DoubleBlockHalf.UPPER)
         && neighborState.getBlock() instanceof RustAffectedDoorBlock) {
         state = neighborState.getBlock().withPropertiesOf(state);
      }

      if (direction.getAxis() == Axis.Y && doubleBlockHalf == DoubleBlockHalf.LOWER == (direction == Direction.UP)) {
         return neighborState.is(state.getBlock()) && neighborState.getValue(HALF) != doubleBlockHalf
            ? (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(FACING, (Direction)neighborState.getValue(FACING)))
                     .setValue(OPEN, (Boolean)neighborState.getValue(OPEN)))
                  .setValue(HINGE, (DoorHingeSide)neighborState.getValue(HINGE)))
               .setValue(POWERED, (Boolean)neighborState.getValue(POWERED))
            : Blocks.AIR.defaultBlockState();
      } else {
         return doubleBlockHalf == DoubleBlockHalf.LOWER && direction == Direction.DOWN && !state.canSurvive(level, pos)
            ? Blocks.AIR.defaultBlockState()
            : state;
      }
   }

   public void playSound(Level level, BlockPos pos, boolean open) {
      level.levelEvent(null, open ? 1011 : 1005, pos, 0);
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean notify) {
      boolean hasPower = level.hasNeighborSignal(pos)
         || level.hasNeighborSignal(pos.relative(state.getValue(HALF) == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN));
      if (hasPower != (Boolean)state.getValue(POWERED) && this != block) {
         switch (this.getAge()) {
            case UNAFFECTED:
               if (hasPower != (Boolean)state.getValue(OPEN)) {
                  this.playSound(level, pos, hasPower);
                  level.gameEvent(null, hasPower ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
               }

               level.setBlock(pos, (BlockState)((BlockState)state.setValue(POWERED, hasPower)).setValue(OPEN, hasPower), 2);
               break;
            case EXPOSED:
               if (hasPower) {
                  level.scheduleTick(pos, this, 1);
               } else {
                  level.scheduleTick(pos, this, 10);
               }

               level.setBlock(pos, (BlockState)state.setValue(POWERED, hasPower), 2);
               break;
            case WEATHERED:
               if (hasPower) {
                  level.scheduleTick(pos, this, 1);
               } else {
                  level.scheduleTick(pos, this, 20);
               }

               level.setBlock(pos, (BlockState)state.setValue(POWERED, hasPower), 2);
               break;
            case RUSTED:
               if (hasPower && !(Boolean)state.getValue(POWERED)) {
                  state = (BlockState)state.cycle(OPEN);
                  this.playSound(level, pos, (Boolean)state.getValue(OPEN));
                  level.gameEvent(null, state.getValue(OPEN) ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
               }

               level.setBlock(pos, (BlockState)((BlockState)state.setValue(POWERED, hasPower)).setValue(OPEN, (Boolean)state.getValue(OPEN)), 2);
         }
      }
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (this.getAge() == Rustable.RustLevel.EXPOSED || this.getAge() == Rustable.RustLevel.WEATHERED) {
         state = (BlockState)state.cycle(OPEN);
         this.playSound(level, pos, (Boolean)state.getValue(OPEN));
         level.gameEvent(null, state.getValue(OPEN) ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
         level.setBlock(pos, (BlockState)state.setValue(OPEN, (Boolean)state.getValue(OPEN)), 2);
      }
   }

   public Rustable.RustLevel getAge() {
      return this.rustLevel;
   }
}
