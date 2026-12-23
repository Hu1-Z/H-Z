package com.railwayteam.railways.util;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;

public class MethodVarHandleUtils {
   private static final Lookup lookup = MethodHandles.lookup();

   public static <T> T getStaticField(Class<?> clazz, String fieldName, Class<T> type) throws NoSuchFieldException, IllegalAccessException {
      return (T)(Object)lookup.findStaticVarHandle(clazz, fieldName, type).get();
   }

   public static <T> T getStaticField(Class<?> clazz, String fieldName, Class<T> type, T defaultValue) {
      T returnValue = defaultValue;

      try {
         returnValue = getStaticField(clazz, fieldName, type);
      } catch (NoSuchFieldException | IllegalAccessException var6) {
      }

      return returnValue;
   }
}
