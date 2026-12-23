package org.admany.quantified.core.forge.v21;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

public final class ForgeCommandDevAccess21 {
   private ForgeCommandDevAccess21() {
   }

   public static boolean hasDevAccess(CommandSourceStack source) {
      return !source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) && !source.permissions().hasPermission(Permissions.COMMANDS_ADMIN)
         ? hasIntegratedAccess(source)
         : true;
   }

   private static boolean hasIntegratedAccess(CommandSourceStack source) {
      MinecraftServer server = source.getServer();
      ServerPlayer player = source.getPlayer();
      if (server == null || player == null || server.isDedicatedServer()) {
         return false;
      } else {
         return !server.isPublished() ? true : server.isSingleplayerOwner(player.nameAndId());
      }
   }
}
