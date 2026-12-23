package dev.rilith.swinginglanterns.network;

import dev.rilith.swinginglanterns.registry.AddonActions;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public final class AddonActionServer {
   public static final double MAX_DISTANCE = 7.0;

   private AddonActionServer() {
   }

   public static List<String> offer() {
      return AddonActions.anyHandlers() ? AddonActions.handlerIds() : null;
   }

   public static void handle(ServerPlayer player, String actionId, long blockPos, int data) {
      if (player != null && actionId != null && !player.isSpectator() && player.getCommandSenderWorld() instanceof ServerLevel world) {
         BlockPos var14 = BlockPos.of(blockPos);
         if (world.hasChunkAt(var14)) {
            Vec3 eye = player.getEyePosition();
            double dx = var14.getX() + 0.5 - eye.x;
            double dy = var14.getY() + 0.5 - eye.y;
            double dz = var14.getZ() + 0.5 - eye.z;
            if (!(dx * dx + dy * dy + dz * dz > 49.0)) {
               AddonActions.dispatch(player, world, actionId, blockPos, data, Util.getMillis());
            }
         }
      }
   }
}
