package dev.rilith.swinginglanterns.util;

public final class StateFacts {
   public static final int HAS_AXIS = 1;
   public static final int AXIS_Y = 2;
   public static final int CHAIN_BLOCK = 4;
   public static final int IN_CHAINS_TAG = 8;
   public static final int CHAIN_FORCE_ENABLE = 16;
   public static final int CHAIN_FORCE_DISABLE = 32;
   public static final int LANTERN_FORCE_ENABLE = 64;
   public static final int LANTERN_FORCE_DISABLE = 128;
   public static final int HANGING = 256;
   public static final int TERRAIN_BODY = 512;
   public static final int AURORA = 1024;
   public static final int MACAWS_WALL_LANTERN = 2048;
   public static final int NO_RULE = 0;
   public static final int REFUSE = 1;
   public static final int ASK_HANGING_RULE = 2;
   static final int FACT_BITS = 12;
   private static final long FACT_MASK = 4095L;
   private static volatile long epoch = 1L;

   private StateFacts() {
   }

   public static long epoch() {
      return epoch;
   }

   public static synchronized void invalidate() {
      epoch++;
   }

   public static long pack(long epoch, int facts) {
      return epoch << 12 | facts & 4095L;
   }

   public static boolean isCurrent(long packed, long epoch) {
      return packed >>> 12 == epoch;
   }

   public static int facts(long packed) {
      return (int)(packed & 4095L);
   }

   public static boolean mayBeUpright(int facts) {
      return (facts & 1) == 0 || (facts & 2) != 0;
   }

   public static boolean isChain(int facts) {
      if ((facts & 32) != 0) {
         return false;
      } else {
         return (facts & 16) != 0 ? true : (facts & 1) != 0 && (facts & 12) != 0;
      }
   }

   public static boolean isVerticalChain(int facts) {
      return mayBeUpright(facts) && isChain(facts);
   }

   public static int lanternTypeRule(int facts, boolean overridesPresent) {
      if (!overridesPresent) {
         return 0;
      } else if ((facts & 128) != 0) {
         return 1;
      } else {
         return (facts & 64) != 0 ? 2 : 0;
      }
   }

   public static boolean lanternTypeAccepts(int facts, boolean lanternClass, boolean chainTypes) {
      return (facts & 256) != 0 && lanternClass || chainTypes && isVerticalChain(facts);
   }

   public static int ruleVerdict(int byId, boolean inDisableTag, boolean inEnableTag, int enableBit, int disableBit) {
      if (byId == disableBit) {
         return disableBit;
      } else if (inDisableTag) {
         return disableBit;
      } else if (byId == enableBit) {
         return enableBit;
      } else {
         return inEnableTag ? enableBit : 0;
      }
   }
}
