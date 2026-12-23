package dev.rilith.swinginglanterns.util;

public final class LanternPassThroughExemptions {
   private static volatile boolean clientServerPassesCeilingChandeliers;

   private LanternPassThroughExemptions() {
   }

   public static void setClientServerPassesCeilingChandeliers(boolean passes) {
      clientServerPassesCeilingChandeliers = passes;
   }

   public static boolean isExempt(Object block) {
      AuroraLanternsBlocks.Kind kind = AuroraLanternsBlocks.kind(block);
      return kind == AuroraLanternsBlocks.Kind.WALL_LANTERN || kind == AuroraLanternsBlocks.Kind.OTHER_CHANDELIER;
   }

   public static boolean mayPassCeilingChandelier(boolean clientSide) {
      return !clientSide || AuroraLanternsBlocks.isChandelierTakeoverEnabled() && clientServerPassesCeilingChandeliers;
   }
}
