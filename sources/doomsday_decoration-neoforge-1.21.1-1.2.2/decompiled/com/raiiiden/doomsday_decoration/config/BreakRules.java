package com.raiiiden.doomsday_decoration.config;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;

public final class BreakRules {
   private BreakRules() {
   }

   public static boolean isUnbreakable(BlockState state) {
      return DoomsdayDecorationConfig.BLOCK_BREAK_MODE.get() == DoomsdayDecorationConfig.BlockBreakMode.UNBREAKABLE && isModBlock(state);
   }

   public static boolean dropsNothing(BlockState state) {
      return DoomsdayDecorationConfig.BLOCK_BREAK_MODE.get() == DoomsdayDecorationConfig.BlockBreakMode.DROP_NOTHING && isModBlock(state);
   }

   private static boolean isModBlock(BlockState state) {
      return "doomsday_decoration".equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace());
   }
}
