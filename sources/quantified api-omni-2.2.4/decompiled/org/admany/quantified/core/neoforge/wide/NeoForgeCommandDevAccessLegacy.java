package org.admany.quantified.core.neoforge.wide;

import java.lang.reflect.Method;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;

public final class NeoForgeCommandDevAccessLegacy {
   private NeoForgeCommandDevAccessLegacy() {
   }

   public static boolean hasDevAccess(CommandSourceStack source) {
      if (hasPermissionLevel(source, 2)) {
         return true;
      }

      MinecraftServer server = source.getServer();
      return server != null && !server.isDedicatedServer() ? source.getPlayer() != null : false;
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
