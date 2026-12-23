package org.admany.quantified.core.common.opencl.gpu.thermal;

public final class ThermalManager {
   private static final double MAX_TEMPERATURE_C = 90.0;
   private static final double THERMAL_RECOVERY_DELTA_C = 5.0;
   private volatile boolean thermallyLimited = false;

   public boolean isThermallyLimited() {
      return this.thermallyLimited;
   }

   public void updateThermalLimiter(double temperature) {
      if (!Double.isNaN(temperature) && !(temperature <= 0.0)) {
         double engageThreshold = 90.0;
         double releaseThreshold = Math.max(engageThreshold - 5.0, engageThreshold * 0.9);
         if (!this.thermallyLimited && temperature >= engageThreshold) {
            this.thermallyLimited = true;
         } else if (this.thermallyLimited && temperature <= releaseThreshold) {
            this.thermallyLimited = false;
         }
      }
   }
}
