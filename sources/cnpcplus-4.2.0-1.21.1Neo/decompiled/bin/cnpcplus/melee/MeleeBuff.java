package bin.cnpcplus.melee;

public final class MeleeBuff {
   public static final String FIRE = "cnpcplus:fire";
   public static final int MAX_ENTRIES = 32;
   public static final int MAX_AMP = 255;
   public static final int MAX_SECONDS = 99999;
   public final String effectId;
   public final int amp;
   public final int seconds;

   public MeleeBuff(String effectId, int amp, int seconds) {
      this.effectId = effectId;
      this.amp = clampAmp(amp);
      this.seconds = clampSeconds(seconds);
   }

   public static int clampAmp(int value) {
      return value < 0 ? 0 : Math.min(value, 255);
   }

   public static int clampSeconds(int value) {
      return value < 1 ? 1 : Math.min(value, 99999);
   }
}
