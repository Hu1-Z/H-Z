package dev.rilith.swinginglanterns.registry;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.api.SwingEvent;
import dev.rilith.swinginglanterns.api.SwingListener;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class AddonSwingEvents {
   private static final Set<Class<?>> FAILED = ConcurrentHashMap.newKeySet();

   private AddonSwingEvents() {
   }

   public static void fire(
      SwingListener listener,
      long blockPos,
      SwingEvent.Cause cause,
      double impulseX,
      double impulseY,
      double impulseZ,
      boolean serverAuthored,
      boolean localPlayer
   ) {
      if (listener != null && listener != SwingListener.NONE) {
         double speed = Math.sqrt(impulseX * impulseX + impulseY * impulseY + impulseZ * impulseZ);
         if (Double.isFinite(speed)) {
            double inverse = speed > 1.0E-9 ? 1.0 / speed : 0.0;

            try {
               listener.onSwing(new SwingEvent(blockPos, cause, speed, impulseX * inverse, impulseY * inverse, impulseZ * inverse, serverAuthored, localPlayer));
            } catch (RuntimeException | LinkageError failure) {
               if (FAILED.add(listener.getClass())) {
                  SwingingLanterns.LOGGER.error("An add-on's swing listener {} failed; it is not reported again", listener.getClass().getName(), failure);
               }
            }
         }
      }
   }
}
