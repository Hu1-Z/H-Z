package bin.cnpcplus.transform;

public final class TransformEditModeStore {
   private static boolean night = false;

   private TransformEditModeStore() {
   }

   public static boolean isNight() {
      return night;
   }

   public static void setNight(boolean value) {
      night = value;
   }
}
