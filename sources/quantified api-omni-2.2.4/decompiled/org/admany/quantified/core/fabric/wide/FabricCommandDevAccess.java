package org.admany.quantified.core.fabric.wide;

import net.minecraft.class_2168;

public final class FabricCommandDevAccess {
   private FabricCommandDevAccess() {
   }

   public static boolean hasDevAccess(class_2168 source) {
      return switch (FabricMcEra.current()) {
         case MODERN -> invokeEra("org.admany.quantified.core.fabric.v26.FabricCommandDevAccess26", source);
         case MID -> invokeEra("org.admany.quantified.core.fabric.v21.FabricCommandDevAccess21", source);
         case LEGACY -> invokeEra("org.admany.quantified.core.fabric.legacy.FabricCommandDevAccessLegacy", source);
      };
   }

   private static boolean invokeEra(String className, class_2168 source) {
      try {
         return (Boolean)Class.forName(className).getMethod("hasDevAccess", class_2168.class).invoke(null, source);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException("Failed to resolve Fabric dev-access gate: " + className, e);
      }
   }
}
