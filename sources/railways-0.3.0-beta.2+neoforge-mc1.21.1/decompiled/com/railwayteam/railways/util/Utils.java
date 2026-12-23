package com.railwayteam.railways.util;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.util.neoforge.UtilsImpl;
import com.simibubi.create.content.trains.entity.Train;
import java.nio.file.Path;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

public class Utils {
   public static Path configDir() {
      return UtilsImpl.configDir();
   }

   public static Path modsDir() {
      return UtilsImpl.modsDir();
   }

   public static boolean isDevEnv() {
      return UtilsImpl.isDevEnv();
   }

   public static boolean isEnvVarTrue(String name) {
      try {
         String result = System.getenv(name);
         return result != null && result.toLowerCase(Locale.ROOT).equals("true");
      } catch (SecurityException e) {
         Railways.LOGGER.warn("Caught a security exception while trying to access environment variable `{}`.", name);
         return false;
      }
   }

   @Nullable
   public static String getEnvVar(String name) {
      try {
         String result = System.getenv(name);
         return result != null && !result.isEmpty() ? result : null;
      } catch (SecurityException e) {
         Railways.LOGGER.warn("Caught a security exception while trying to access environment variable `{}`.", name);
         return null;
      }
   }

   public static void sendCreatePacketToServer(Object packet) {
      UtilsImpl.sendCreatePacketToServer(packet);
   }

   public static void sendHonkPacket(Train train, boolean isHonk) {
      UtilsImpl.sendHonkPacket(train, isHonk);
   }
}
