package bin.cnpcplus.perf.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ShadowRadiusLimit {
   public static final float DEFAULT_MAX = 999.0F;
   private static volatile float max = 999.0F;

   private ShadowRadiusLimit() {
   }

   public static float clamp(float raw) {
      return !Float.isNaN(raw) && !(raw <= 0.0F) ? Math.min(raw, max) : 0.0F;
   }

   public static float getMax() {
      return max;
   }

   public static void setMax(float value) {
      max = Float.isNaN(value) ? 999.0F : Math.max(0.0F, value);
   }
}
