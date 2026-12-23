package dev.rilith.swinginglanterns.client.ui.schema;

import java.math.BigDecimal;
import java.util.Objects;

public final class WeatherFadeStops {
   public static final double K = Math.log(20.0) / 20.0;
   public static final double STOP_TOLERANCE = 1.0E-6;
   private static final float[] STORED = new float[]{
      0.0F, 0.4507F, 0.2589F, 0.181F, 0.12F, 0.095F, 0.0722F, 0.0487F, 0.0368F, 0.0247F, 0.0185F, 0.0149F, 0.01F
   };
   private static final double[] LABEL_SECONDS = new double[]{0.0, 0.25, 0.5, 0.75, 1.2, 1.5, 2.0, 3.0, 4.0, 6.0, 8.0, 10.0, 15.0};
   public static final int COUNT = STORED.length;
   public static final int DEFAULT_INDEX = 4;

   private WeatherFadeStops() {
   }

   public static float storedValue(int index) {
      return STORED[Objects.checkIndex(index, COUNT)];
   }

   public static double labelSeconds(int index) {
      return LABEL_SECONDS[Objects.checkIndex(index, COUNT)];
   }

   public static double settleSeconds(double s) {
      return s > 0.0 && !(s >= 1.0) ? K / -Math.log1p(-s) : 0.0;
   }

   public static double storedForSeconds(double seconds) {
      return !(seconds > 0.0) ? 0.0 : -Math.expm1(-K / seconds);
   }

   public static int stopIndexFor(double stored) {
      for (int i = 0; i < COUNT; i++) {
         if (Math.abs(stored - STORED[i]) <= 1.0E-6) {
            return i;
         }
      }

      return -1;
   }

   public static int nearestStop(double stored) {
      int exact = stopIndexFor(stored);
      return exact >= 0 ? exact : nearestStopForSeconds(settleSeconds(stored));
   }

   public static int nearestStopForSeconds(double seconds) {
      if (!(seconds > 0.0)) {
         return 0;
      }

      if (seconds >= LABEL_SECONDS[COUNT - 1]) {
         return COUNT - 1;
      }

      int nearest = 0;
      double nearestDistance = Double.POSITIVE_INFINITY;

      for (int i = 0; i < COUNT; i++) {
         double distance = Math.abs(seconds - LABEL_SECONDS[i]);
         if (distance < nearestDistance) {
            nearest = i;
            nearestDistance = distance;
         }
      }

      return nearest;
   }

   public static String label(int index, String separator, Translator tr) {
      double seconds = labelSeconds(index);
      if (seconds == 0.0) {
         return tr.tr("unit.swinginglanterns.instant");
      }

      String number = ValueFormat.text(BigDecimal.valueOf(seconds).stripTrailingZeros(), separator);
      return tr.tr("unit.swinginglanterns.seconds", number);
   }

   public static String format(double stored, String separator, Translator tr) {
      int stop = stopIndexFor(stored);
      if (stop >= 0) {
         return label(stop, separator, tr);
      }

      double seconds = settleSeconds(stored);
      if (seconds < 0.005) {
         return tr.tr("unit.swinginglanterns.instant");
      }

      int decimals = seconds >= 0.995 ? 1 : 2;
      return tr.tr("unit.swinginglanterns.seconds", ValueFormat.number(seconds, decimals, separator));
   }
}
