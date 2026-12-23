package dev.rilith.swinginglanterns.client.ui.anim;

public final class AutoQuality {
   public static final float THRESHOLD_MS = 40.0F;
   public static final float WINDOW_MS = 2000.0F;
   public static final float IGNORE_FRAMES_FROM_MS = 90.0F;
   private static volatile boolean sessionDegraded;
   private float windowSum;
   private int windowFrames;

   public boolean frame(float rawDtMs) {
      if (sessionDegraded) {
         return false;
      }

      if (!(rawDtMs <= 0.0F) && !(rawDtMs >= 90.0F)) {
         this.windowSum += rawDtMs;
         this.windowFrames++;
         if (this.windowSum >= 2000.0F) {
            float average = this.windowSum / this.windowFrames;
            this.windowSum = 0.0F;
            this.windowFrames = 0;
            if (average > 40.0F) {
               sessionDegraded = true;
               return false;
            }
         }

         return true;
      } else {
         return true;
      }
   }

   public boolean extrasEnabled() {
      return !sessionDegraded;
   }

   public static boolean degradedThisSession() {
      return sessionDegraded;
   }

   public static void degradeForSession() {
      sessionDegraded = true;
   }

   public static void resetSession() {
      sessionDegraded = false;
   }
}
