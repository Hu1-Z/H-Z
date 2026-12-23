package dev.kostromdan.mods.crash_assistant.common_config.utils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Map.Entry;
import org.apache.logging.log4j.LogManager;

public final class LatestLogLocator {
   private LatestLogLocator() {
   }

   public static Path findLatestLogPath() {
      Object ctx = LogManager.getContext(false);
      if (ctx == null) {
         return null;
      }

      try {
         Method getConfigurationMethod = ctx.getClass().getMethod("getConfiguration");
         Object config = getConfigurationMethod.invoke(ctx);
         if (config == null) {
            return null;
         }

         Method getAppendersMethod = config.getClass().getMethod("getAppenders");
         Object appendersObj = getAppendersMethod.invoke(config);
         if (!(appendersObj instanceof Map)) {
            return null;
         }

         Map appenders = (Map)appendersObj;
         Path suffix = Paths.get("logs", "latest.log");

         for (Object entryObj : appenders.entrySet()) {
            if (entryObj instanceof Entry) {
               Entry entry = (Entry)entryObj;
               Object appender = entry.getValue();
               if (appender != null) {
                  String fileName = tryGetFileName(appender);
                  if (fileName != null && !fileName.isEmpty()) {
                     Path abs = Paths.get(fileName).toAbsolutePath().normalize();
                     if (abs.endsWith(suffix) && Files.isRegularFile(abs)) {
                        return abs;
                     }
                  }
               }
            }
         }

         return null;
      } catch (NoSuchMethodException e) {
         return null;
      } catch (IllegalAccessException e) {
         return null;
      } catch (InvocationTargetException e) {
         return null;
      } catch (Throwable t) {
         return null;
      }
   }

   private static String tryGetFileName(Object appender) {
      try {
         Method getFileNameMethod = appender.getClass().getMethod("getFileName");
         Object value = getFileNameMethod.invoke(appender);
         return value instanceof String ? (String)value : null;
      } catch (NoSuchMethodException e) {
         return null;
      } catch (IllegalAccessException e) {
         return null;
      } catch (InvocationTargetException e) {
         return null;
      } catch (Throwable t) {
         return null;
      }
   }
}
