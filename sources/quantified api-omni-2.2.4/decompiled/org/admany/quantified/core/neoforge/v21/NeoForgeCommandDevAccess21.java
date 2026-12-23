package org.admany.quantified.core.neoforge.v21;

import java.lang.reflect.Method;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class NeoForgeCommandDevAccess21 {
   private NeoForgeCommandDevAccess21() {
   }

   public static boolean hasDevAccess(CommandSourceStack source) {
      return hasPermissionLevel(source, 2) ? true : hasIntegratedAccess(source);
   }

   private static boolean hasIntegratedAccess(CommandSourceStack source) {
      MinecraftServer server = source.getServer();
      ServerPlayer player = source.getPlayer();
      if (server == null || player == null || server.isDedicatedServer()) {
         return false;
      } else {
         return !server.isPublished() ? true : server.isSingleplayerOwner(player.getGameProfile());
      }
   }

   private static boolean hasPermissionLevel(CommandSourceStack source, int level) {
      return invokeBooleanMethod(source, "hasPermission", level) ? true : invokeBooleanMethod(source, "method_9259", level);
   }

   private static boolean invokeBooleanMethod(Object target, String name, int level) {
      try {
         Method method = target.getClass().getMethod(name, int.class);
         return method.invoke(target, level) instanceof Boolean allowed && allowed;
      } catch (ReflectiveOperationException ignored) {
         return false;
      }
   }
}
