package dev.rilith.swinginglanterns.physics;

public final class LanternAssemblyMapping {
   public static final int NO_ASSEMBLY_TARGET = Integer.MIN_VALUE;

   private LanternAssemblyMapping() {
   }

   public static int solverSegmentForLink(int chainCount, int linkIndex) {
      return chainCount > 0 && linkIndex >= 0 && linkIndex < chainCount ? chainCount - 1 - linkIndex : -1;
   }

   public static double solverTForLinkOffset(double linkOffset) {
      return 1.0 - clamp01(linkOffset);
   }

   public static int linkForTargetBlockY(int lanternBlockY, int chainCount, int targetBlockY) {
      int deltaY = targetBlockY - lanternBlockY;
      if (deltaY == 0) {
         return -1;
      } else {
         return deltaY > 0 && deltaY <= chainCount ? deltaY - 1 : Integer.MIN_VALUE;
      }
   }

   public static double linkOffsetFromHitY(int targetBlockY, double hitY) {
      return clamp01(hitY - targetBlockY);
   }

   private static double clamp01(double value) {
      if (!Double.isFinite(value)) {
         return 0.5;
      } else {
         return value < 0.0 ? 0.0 : Math.min(value, 1.0);
      }
   }
}
