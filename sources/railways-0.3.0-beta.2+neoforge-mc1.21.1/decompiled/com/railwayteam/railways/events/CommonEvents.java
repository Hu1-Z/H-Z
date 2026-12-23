package com.railwayteam.railways.events;

import com.railwayteam.railways.content.cycle_menu.TagCycleHandlerServer;
import com.railwayteam.railways.content.schedule.RedstoneLinkInstruction;
import com.railwayteam.railways.util.packet.PacketSender;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public class CommonEvents {
   public static void onWorldTickStart(Level level) {
      if (!level.isClientSide) {
         RedstoneLinkInstruction.tick(level);
      }
   }

   public static void onPlayerJoin(ServerPlayer player) {
      PacketSender.notifyServerVersion(player);
   }

   public static void onTagsUpdated() {
      TagCycleHandlerServer.onTagsUpdated();
   }
}
