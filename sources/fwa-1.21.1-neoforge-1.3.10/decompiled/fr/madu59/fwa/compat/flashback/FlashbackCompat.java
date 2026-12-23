package fr.madu59.fwa.compat.flashback;

import fr.madu59.fwa.compat.ModCompat;
import java.lang.reflect.Method;

public final class FlashbackCompat {
   private static Method getVisualMillis;
   private static Method isExporting;

   public static double getPartialTick(double defaultValue) {
      if (isExporting != null && getVisualMillis != null) {
         try {
            if (Boolean.TRUE.equals(isExporting.invoke(null))) {
               return getVisualMillis.invoke(null) instanceof Number number ? number.doubleValue() / 50.0 : defaultValue;
            } else {
               return defaultValue;
            }
         } catch (Exception e) {
            return defaultValue;
         }
      } else {
         return defaultValue;
      }
   }

   static {
      if (ModCompat.isFlashbackLoaded()) {
         try {
            Class<?> flashbackClass = Class.forName("com.moulberry.flashback.Flashback");
            getVisualMillis = flashbackClass.getMethod("getVisualMillis");
            isExporting = flashbackClass.getMethod("isExporting");
         } catch (Exception e) {
            isExporting = null;
            getVisualMillis = null;
         }
      } else {
         isExporting = null;
         getVisualMillis = null;
      }
   }
}
