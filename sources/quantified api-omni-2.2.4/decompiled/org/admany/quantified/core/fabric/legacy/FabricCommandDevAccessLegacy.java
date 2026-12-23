package org.admany.quantified.core.fabric.legacy;

import java.lang.reflect.Method;
import net.minecraft.class_2168;
import net.minecraft.server.MinecraftServer;

public final class FabricCommandDevAccessLegacy {
   private FabricCommandDevAccessLegacy() {
   }

   public static boolean hasDevAccess(class_2168 source) {
      if (hasPermissionLevel(source, 2)) {
         return true;
      }

      MinecraftServer server = source.method_9211();
      return server != null && !server.method_3816() ? source.method_44023() != null : false;
   }

   public static boolean hasPermissionLevel(class_2168 source, int level) {
      return invokeBooleanMethod(source, "hasPermission", level) ? true : invokeBooleanMethod(source, "method_9259", level);
   }

   private static boolean invokeBooleanMethod(Object target, String name, int level) {
      try {
         Method method = target.getClass().getMethod(name, int.class);
         Object result = method.invoke(target, level);
         return result instanceof Boolean && (Boolean)result;
      } catch (ReflectiveOperationException ignored) {
         return false;
      }
   }
}
