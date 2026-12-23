package org.admany.quantified.core.fabric.v21;

import net.minecraft.class_12099;
import net.minecraft.class_2168;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public final class FabricCommandDevAccess21 {
   private FabricCommandDevAccess21() {
   }

   public static boolean hasDevAccess(class_2168 source) {
      return !source.method_75037().hasPermission(class_12099.field_63210) && !source.method_75037().hasPermission(class_12099.field_63211)
         ? hasIntegratedAccess(source)
         : true;
   }

   private static boolean hasIntegratedAccess(class_2168 source) {
      MinecraftServer server = source.method_9211();
      class_3222 player = source.method_44023();
      if (server == null || player == null || server.method_3816()) {
         return false;
      } else {
         return !server.method_3860() ? true : server.method_19466(player.method_72498());
      }
   }
}
