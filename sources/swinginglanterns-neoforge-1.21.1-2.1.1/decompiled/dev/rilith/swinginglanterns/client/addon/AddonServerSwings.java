package dev.rilith.swinginglanterns.client.addon;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.api.SwingingType;
import dev.rilith.swinginglanterns.physics.LanternServerSwingQueue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class AddonServerSwings {
   private static final Set<String> FAILED = ConcurrentHashMap.newKeySet();

   private AddonServerSwings() {
   }

   public static void onBlockEvent(Level world, BlockPos pos, Block block, int type, int data) {
      if (AddonBodies.anyTypes()) {
         BlockState state = world.getBlockState(pos);
         if (state.getBlock() == block && AddonBodies.isDrivenIn(world, state)) {
            SwingingType<?> swingingType = AddonBodies.activeType(state);
            if (swingingType != null && type == serverSwingEventType(swingingType)) {
               LanternServerSwingQueue.onSwingDirection(pos.asLong(), data, Util.getMillis(), world.getGameTime());
            }
         }
      }
   }

   private static int serverSwingEventType(SwingingType<?> type) {
      try {
         return type.serverSwingEventType();
      } catch (RuntimeException | LinkageError failure) {
         if (FAILED.add(type.id())) {
            SwingingLanterns.LOGGER.error("Swinging type {} failed naming its server swing event; the server's swings are not shown", type.id(), failure);
         }

         return Integer.MIN_VALUE;
      }
   }
}
