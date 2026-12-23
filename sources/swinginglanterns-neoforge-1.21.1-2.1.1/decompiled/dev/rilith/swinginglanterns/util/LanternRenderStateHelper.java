package dev.rilith.swinginglanterns.util;

import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class LanternRenderStateHelper {
   private LanternRenderStateHelper() {
   }

   public static boolean isSupportedHangingLanternState(BlockState state) {
      if (state == null) {
         return false;
      }

      if (!(state.getBlock() instanceof LanternBlock)) {
         return false;
      }

      boolean hasHangingProperty = state.hasProperty(LanternBlock.HANGING);
      boolean hanging = hasHangingProperty && (Boolean)state.getValue(LanternBlock.HANGING);
      return isSupportedHangingLanternState(true, hasHangingProperty, hanging);
   }

   static boolean isSupportedHangingLanternState(boolean isLanternBlock, boolean hasHangingProperty, boolean hanging) {
      return isLanternBlock && hasHangingProperty && hanging;
   }
}
