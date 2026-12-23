package dev.rilith.swinginglanterns.util;

public final class AuroraLanternsBlocks {
   public static final String MOD_ID = "auroraslanterns";
   static final String WALL_LANTERN_CLASS = "dev.lambdaurora.auroraslanterns.block.WallLanternBlock";
   static final String CEILING_CHANDELIER_CLASS = "dev.lambdaurora.auroraslanterns.block.chandelier.CeilingChandelierBlock";
   static final String ABSTRACT_CHANDELIER_CLASS = "dev.lambdaurora.auroraslanterns.block.chandelier.AbstractChandelierBlock";
   private static final ClassValue<AuroraLanternsBlocks.Kind> KIND = new ClassValue<AuroraLanternsBlocks.Kind>() {
      protected AuroraLanternsBlocks.Kind computeValue(Class<?> type) {
         for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            String name = c.getName();
            if ("dev.lambdaurora.auroraslanterns.block.WallLanternBlock".equals(name)) {
               return AuroraLanternsBlocks.Kind.WALL_LANTERN;
            }

            if ("dev.lambdaurora.auroraslanterns.block.chandelier.CeilingChandelierBlock".equals(name)) {
               return AuroraLanternsBlocks.Kind.CEILING_CHANDELIER;
            }

            if ("dev.lambdaurora.auroraslanterns.block.chandelier.AbstractChandelierBlock".equals(name)) {
               return AuroraLanternsBlocks.Kind.OTHER_CHANDELIER;
            }
         }

         return AuroraLanternsBlocks.Kind.NONE;
      }
   };
   private static volatile boolean chandelierTakeover;

   private AuroraLanternsBlocks() {
   }

   public static AuroraLanternsBlocks.Kind kind(Object block) {
      return block == null ? AuroraLanternsBlocks.Kind.NONE : KIND.get(block.getClass());
   }

   public static int factBits(Object block) {
      return kind(block) == AuroraLanternsBlocks.Kind.NONE ? 0 : 1024;
   }

   public static boolean isWallLantern(Object block) {
      return kind(block) == AuroraLanternsBlocks.Kind.WALL_LANTERN;
   }

   public static boolean isChandelier(Object block) {
      AuroraLanternsBlocks.Kind kind = kind(block);
      return kind == AuroraLanternsBlocks.Kind.CEILING_CHANDELIER || kind == AuroraLanternsBlocks.Kind.OTHER_CHANDELIER;
   }

   public static boolean isCeilingChandelier(Object block) {
      return kind(block) == AuroraLanternsBlocks.Kind.CEILING_CHANDELIER;
   }

   public static void enableChandelierTakeover() {
      chandelierTakeover = true;
   }

   public static void disableChandelierTakeover() {
      chandelierTakeover = false;
   }

   public static boolean isChandelierTakeoverEnabled() {
      return chandelierTakeover;
   }

   public static boolean isSwungChandelier(Object block) {
      return chandelierTakeover && isCeilingChandelier(block);
   }

   public enum Kind {
      NONE,
      WALL_LANTERN,
      CEILING_CHANDELIER,
      OTHER_CHANDELIER;
   }
}
