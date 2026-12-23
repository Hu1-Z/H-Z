package org.admany.taczt.platform.v21.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.compat.ar.ARCompat;
import org.admany.taczt.platform.v21.PlatformMods;

public final class AcceleratedRenderingCompat {
   private static final String MOD_ID = "acceleratedrendering";
   private static final boolean LOADED = detectLoaded();

   private AcceleratedRenderingCompat() {
   }

   public static boolean isLoaded() {
      return LOADED;
   }

   public static boolean shouldAccelerate() {
      if (!LOADED) {
         return false;
      }

      try {
         return ARCompat.shouldAccelerate();
      } catch (Throwable ignored) {
         return false;
      }
   }

   public static boolean isAccelerated(VertexConsumer consumer) {
      if (LOADED && consumer != null) {
         try {
            return ARCompat.isAccelerated(consumer);
         } catch (Throwable ignored) {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean detectLoaded() {
      try {
         return PlatformMods.get().isLoaded("acceleratedrendering");
      } catch (Throwable ignored) {
         return false;
      }
   }
}
