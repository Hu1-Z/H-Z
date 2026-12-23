package org.admany.taczt.platform.fabric.v21.client;

import com.tacz.guns.compat.ar.ARCompat;
import net.minecraft.class_4588;
import org.admany.taczt.platform.fabric.v21.PlatformMods;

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

   public static boolean isAccelerated(class_4588 consumer) {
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
