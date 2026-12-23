package top.cnpcplus.config;

import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public final class ServerConfigAccess {
   private ServerConfigAccess() {
   }

   public static boolean bool(BooleanValue value, boolean fallback) {
      if (value == null) {
         return fallback;
      }

      try {
         return (Boolean)value.get();
      } catch (Throwable t) {
         try {
            Boolean d = (Boolean)value.getDefault();
            return d == null ? fallback : d;
         } catch (Throwable t2) {
            return fallback;
         }
      }
   }

   public static int integer(IntValue value, int fallback) {
      if (value == null) {
         return fallback;
      }

      try {
         return (Integer)value.get();
      } catch (Throwable t) {
         try {
            Integer d = (Integer)value.getDefault();
            return d == null ? fallback : d;
         } catch (Throwable t2) {
            return fallback;
         }
      }
   }

   public static double decimal(DoubleValue value, double fallback) {
      if (value == null) {
         return fallback;
      }

      try {
         return (Double)value.get();
      } catch (Throwable t) {
         try {
            Double d = (Double)value.getDefault();
            return d == null ? fallback : d;
         } catch (Throwable t2) {
            return fallback;
         }
      }
   }

   public static String string(ConfigValue<String> value, String fallback) {
      if (value == null) {
         return fallback;
      }

      try {
         return (String)value.get();
      } catch (Throwable t) {
         try {
            String d = (String)value.getDefault();
            return d == null ? fallback : d;
         } catch (Throwable t2) {
            return fallback;
         }
      }
   }
}
