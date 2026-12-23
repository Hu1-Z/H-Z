package dev.rilith.swinginglanterns.client.compat.aurora;

import dev.rilith.swinginglanterns.physics.LanternServerSwingQueue;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class AuroraSwingEvents {
   private AuroraSwingEvents() {
   }

   public static void onBlockEvent(Level world, BlockPos pos, Block block, int type, int data) {
      if (type == 1 || type == 2) {
         BlockState state = world.getBlockState(pos);
         if (state.getBlock() == block && AuroraWallLanterns.isDriven(state)) {
            long posKey = pos.asLong();
            if (type == 2) {
               LanternServerSwingQueue.onCollidingFlag(posKey, data != 0, world.getGameTime());
            } else {
               LanternServerSwingQueue.onSwingDirection(posKey, data, Util.getMillis(), world.getGameTime());
            }
         }
      }
   }
}
