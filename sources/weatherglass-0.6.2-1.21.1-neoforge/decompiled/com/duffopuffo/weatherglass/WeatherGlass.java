package com.duffopuffo.weatherglass;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class WeatherGlass {
   public static final String MOD_ID = "weatherglass";
   public static final Logger LOG = LoggerFactory.getLogger("weatherglass");
   private static final String AUTO_TEST = "com.duffopuffo.weatherglass.dev.WeatherGlassAutoTest";

   private WeatherGlass() {
   }

   @Nullable
   public static Consumer<Minecraft> autoTest() {
      if (!Boolean.getBoolean("weatherglass.autotest")) {
         return null;
      }

      try {
         Class<?> test = Class.forName("com.duffopuffo.weatherglass.dev.WeatherGlassAutoTest");
         test.getMethod("start").invoke(null);
         MethodHandle tick = MethodHandles.publicLookup().findStatic(test, "tick", MethodType.methodType(void.class, Minecraft.class));
         return mc -> {
            try {
               tick.invokeExact((Minecraft)mc);
            } catch (Throwable e) {
               throw new IllegalStateException("Weather Glass self-test failed", ex);
            }
         };
      } catch (ReflectiveOperationException e) {
         LOG.warn("No Weather Glass self-test here: it is only in development runs", e);
         return null;
      }
   }
}
