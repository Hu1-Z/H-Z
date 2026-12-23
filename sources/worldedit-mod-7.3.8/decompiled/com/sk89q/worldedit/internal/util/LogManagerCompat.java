package com.sk89q.worldedit.internal.util;

import java.lang.StackWalker.StackFrame;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LogManagerCompat {
   public static Logger getLogger() {
      return LogManager.getLogger(getCallerCallerClassName());
   }

   private static String getCallerCallerClassName() {
      StackFrame caller = StackWalker.getInstance().walk(s -> s.skip(2L).findFirst()).orElseThrow(() -> new AssertionError("No caller found"));
      return caller.getClassName();
   }

   private LogManagerCompat() {
   }
}
