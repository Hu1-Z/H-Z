package dev.rilith.swinginglanterns.util;

public final class LanternBlockEntityCreationGuard {
   private static final ThreadLocal<Boolean> CREATING = new ThreadLocal<>();

   private LanternBlockEntityCreationGuard() {
   }

   public static boolean isCreating() {
      return Boolean.TRUE.equals(CREATING.get());
   }

   public static boolean enter() {
      boolean previous = isCreating();
      CREATING.set(Boolean.TRUE);
      return previous;
   }

   public static void exit(boolean previous) {
      if (previous) {
         CREATING.set(Boolean.TRUE);
      } else {
         CREATING.remove();
      }
   }
}
