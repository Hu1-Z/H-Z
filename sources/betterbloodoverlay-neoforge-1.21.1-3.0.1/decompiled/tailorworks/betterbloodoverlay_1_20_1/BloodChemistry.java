package tailorworks.betterbloodoverlay_1_20_1;

import java.util.function.Supplier;

public final class BloodChemistry {
   public static final float[] ARTERIAL = new float[]{0.7F, 0.06F, 0.07F};
   public static final float[] VENOUS = new float[]{0.48F, 0.035F, 0.035F};
   public static final float[] CLOTTED = new float[]{0.33F, 0.04F, 0.03F};
   public static final float[] DRIED = new float[]{0.25F, 0.075F, 0.05F};
   public static final float[] OLD = new float[]{0.13F, 0.055F, 0.04F};
   public static final float[] BRUISE_FRESH = new float[]{0.45F, 0.12F, 0.28F};
   public static final float[] BRUISE_BLUE = new float[]{0.25F, 0.14F, 0.4F};
   public static final float[] BRUISE_GREEN = new float[]{0.38F, 0.42F, 0.2F};
   public static final float[] BRUISE_YELLOW = new float[]{0.62F, 0.55F, 0.26F};
   public static final float[] CHAR = new float[]{0.12F, 0.08F, 0.06F};

   private BloodChemistry() {
   }

   public static float[] redBlood(float dryness, float arterialMix) {
      float d = clamp01(dryness);
      float[] fresh = lerp(VENOUS, ARTERIAL, clamp01(arterialMix));
      if (d < 0.15F) {
         return fresh;
      } else if (d < 0.35F) {
         return lerp(fresh, CLOTTED, (d - 0.15F) / 0.2F);
      } else {
         return d < 0.8F ? lerp(CLOTTED, DRIED, (d - 0.35F) / 0.45F) : lerp(DRIED, OLD, (d - 0.8F) / 0.2F);
      }
   }

   public static float[] blood(float[] species, float dryness, float arterialMix) {
      if (species != null && !isRed(species)) {
         float d = clamp01(dryness);
         float dark = 0.75F - 0.45F * d;
         float lum = 0.3F * species[0] + 0.59F * species[1] + 0.11F * species[2];
         float desat = 0.3F * d;
         return new float[]{
            (species[0] + (lum - species[0]) * desat) * dark,
            (species[1] + (lum - species[1]) * desat) * dark,
            (species[2] + (lum - species[2]) * desat) * dark
         };
      } else {
         return redBlood(dryness, arterialMix);
      }
   }

   public static float dryness(float ageTicks, float thickness) {
      float clot = cfg(() -> (Double)BloodConfig.CLIENT.clotSeconds.get(), 45.0) * 20.0F;
      float ox = cfg(() -> (Double)BloodConfig.CLIENT.oxidizeSeconds.get(), 240.0) * 20.0F;
      float k = 0.55F + 0.45F * Math.min(3.0F, Math.max(0.0F, thickness));
      clot *= k;
      ox *= k;
      return ageTicks <= clot ? 0.35F * Math.max(0.0F, ageTicks) / clot : Math.min(1.0F, 0.35F + 0.65F * (ageTicks - clot) / Math.max(1.0F, ox - clot));
   }

   private static float cfg(Supplier<Double> s, double def) {
      try {
         return s.get().floatValue();
      } catch (Exception e) {
         return (float)def;
      }
   }

   public static float oxygenation(float dryness) {
      return 0.65F * (1.0F - clamp01(dryness / 0.35F));
   }

   public static float[] bruise(float age) {
      float a = clamp01(age);
      if (a < 0.25F) {
         return lerp(BRUISE_FRESH, BRUISE_BLUE, a / 0.25F);
      } else {
         return a < 0.65F ? lerp(BRUISE_BLUE, BRUISE_GREEN, (a - 0.25F) / 0.4F) : lerp(BRUISE_GREEN, BRUISE_YELLOW, (a - 0.65F) / 0.35F);
      }
   }

   public static boolean isRed(float[] c) {
      return c[0] == 1.0F && c[1] == 0.0F && c[2] == 0.0F;
   }

   public static float[] lerp(float[] a, float[] b, float t) {
      return new float[]{a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
   }

   public static float clamp01(float v) {
      return v < 0.0F ? 0.0F : (v > 1.0F ? 1.0F : v);
   }
}
