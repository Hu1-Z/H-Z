package dev.kostromdan.mods.crash_assistant.common_config.utils;

import java.io.PrintWriter;
import java.io.StringWriter;

public final class ErrorUtils {
   private ErrorUtils() {
   }

   public static String getErrorMessageAndStackTrace(Throwable error) {
      StringWriter sw = new StringWriter();
      PrintWriter pw = new PrintWriter(sw);
      error.printStackTrace(pw);
      return sw.toString();
   }
}
