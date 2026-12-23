package net.mehvahdjukaar.supplementaries.integration;

import net.mehvahdjukaar.supplementaries.integration.platform.WaystonesCompatImpl;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;

public class WaystonesCompat {
   public static boolean isWaystone(BlockEntity var0) {
      return WaystonesCompatImpl.isWaystone(var0);
   }

   public static Component getName(BlockEntity var0) {
      return WaystonesCompatImpl.getName(var0);
   }
}
