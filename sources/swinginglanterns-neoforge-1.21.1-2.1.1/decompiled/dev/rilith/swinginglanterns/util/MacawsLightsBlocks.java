package dev.rilith.swinginglanterns.util;

public final class MacawsLightsBlocks {
   public static final String MOD_ID = "mcwlights";
   static final String WALL_LANTERN_CLASS = "net.kikoz.mcwlights.objects.WallLantern";
   public static final double HOOK_HEIGHT = 0.8125;
   public static final double HOOK_TOWARD_WALL = 0.125;
   public static final double LANTERN_MIN_Y = 0.0;
   public static final double LANTERN_MAX_Y = 0.5625;
   private static final ClassValue<Boolean> WALL_LANTERN = new ClassValue<Boolean>() {
      protected Boolean computeValue(Class<?> type) {
         for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            if ("net.kikoz.mcwlights.objects.WallLantern".equals(c.getName())) {
               return true;
            }
         }

         return false;
      }
   };

   private MacawsLightsBlocks() {
   }

   public static boolean isWallLantern(Object block) {
      return block != null && WALL_LANTERN.get(block.getClass());
   }

   public static int factBits(Object block) {
      return isWallLantern(block) ? 2048 : 0;
   }

   public static double hookX(int facingStepX) {
      return 0.5 - facingStepX * 0.125;
   }

   public static double hookZ(int facingStepZ) {
      return 0.5 - facingStepZ * 0.125;
   }

   public static boolean isLanternFace(String textureId, String particleTextureId) {
      if (textureId == null) {
         return false;
      }

      if (textureId.equals(particleTextureId)) {
         return true;
      }

      int slash = textureId.lastIndexOf(47);
      String name = slash >= 0 ? textureId.substring(slash + 1) : textureId;
      return name.equals("chain") || name.equals("iron_chain");
   }
}
