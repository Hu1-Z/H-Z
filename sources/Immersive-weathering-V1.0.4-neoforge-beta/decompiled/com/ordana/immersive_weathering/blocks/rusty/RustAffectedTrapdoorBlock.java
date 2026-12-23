package com.ordana.immersive_weathering.blocks.rusty;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.gameevent.GameEvent;

public class RustAffectedTrapdoorBlock extends TrapDoorBlock {
   private final Rustable.RustLevel rustLevel;

   public RustAffectedTrapdoorBlock(Rustable.RustLevel rustLevel, Properties properties, BlockSetType type) {
      super(type, properties);
      this.rustLevel = rustLevel;
   }

   public void playOpenCloseSound(Level level, BlockPos pos, boolean open) {
      level.levelEvent(null, open ? 1011 : 1006, pos, 0);
   }

   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean notify) {
      boolean hasPower = level.hasNeighborSignal(pos);
      if (hasPower != (Boolean)state.getValue(POWERED)) {
         switch (this.getAge()) {
            case UNAFFECTED:
               if (!this.defaultBlockState().is(block) && hasPower != (Boolean)state.getValue(POWERED)) {
                  if (hasPower != (Boolean)state.getValue(OPEN)) {
                     this.playOpenCloseSound(level, pos, hasPower);
                     level.gameEvent(null, hasPower ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
                  }

                  level.setBlock(pos, (BlockState)((BlockState)state.setValue(POWERED, hasPower)).setValue(OPEN, hasPower), 2);
               }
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
                  this.playOpenCloseSound(level, pos, (Boolean)state.getValue(OPEN));
                  level.gameEvent(null, state.getValue(OPEN) ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
               }

               level.setBlock(pos, (BlockState)((BlockState)state.setValue(POWERED, hasPower)).setValue(OPEN, (Boolean)state.getValue(OPEN)), 2);
         }
      }
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (this.getAge() == Rustable.RustLevel.EXPOSED || this.getAge() == Rustable.RustLevel.WEATHERED) {
         state = (BlockState)state.cycle(OPEN);
         this.playOpenCloseSound(level, pos, (Boolean)state.getValue(OPEN));
         level.gameEvent(null, state.getValue(OPEN) ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
         level.setBlock(pos, (BlockState)state.setValue(OPEN, (Boolean)state.getValue(OPEN)), 2);
      }
   }

   public Rustable.RustLevel getAge() {
      return this.rustLevel;
   }
}
