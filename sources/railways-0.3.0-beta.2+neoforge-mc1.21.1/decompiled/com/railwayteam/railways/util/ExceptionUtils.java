package com.railwayteam.railways.util;

public class ExceptionUtils {
   private static <T extends Throwable> void throwExceptionInternal(Throwable exception) throws T {
      throw exception;
   }

   public static void throwExceptionUnchecked(Throwable exception) {
      throwExceptionInternal(exception);
   }
}
