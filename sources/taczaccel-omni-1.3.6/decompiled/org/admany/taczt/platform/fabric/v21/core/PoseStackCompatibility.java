package org.admany.taczt.platform.fabric.v21.core;

public final class PoseStackCompatibility {
   private static final String SODIUM_POSE_POOL = "net/caffeinemc/mods/sodium/mixin/features/render/immediate/matrix_stack/PoseStackMixin.class";

   private PoseStackCompatibility() {
   }

   public static boolean useLocalPool(ClassLoader loader) {
      return loader.getResource("net/caffeinemc/mods/sodium/mixin/features/render/immediate/matrix_stack/PoseStackMixin.class") == null;
   }
}
