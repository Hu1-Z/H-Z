package com.duffopuffo.weatherglass.client;

import com.duffopuffo.weatherglass.WeatherGlassConfig;
import org.jetbrains.annotations.Nullable;

public final class WipeSway {
   private static final float SIDE = 0.07F;
   private static final float RISE = 0.035F;
   private static final float SPEED = 1.5F;
   private static final float EASE = 7.0F;
   static volatile boolean wiping;
   static volatile boolean finger;
   private static float amount;
   private static float phase;
   private static long last;
   public static volatile int devModelId = -1;
   public static volatile float devPhase = -1.0F;

   private WipeSway() {
   }

   private static void advance() {
      if (devPhase >= 0.0F) {
         amount = 1.0F;
         phase = devPhase;
      } else {
         long now = System.nanoTime();
         if (now - last >= 1000000L || last == 0L) {
            float dt = last == 0L ? 0.0F : Math.min(0.1F, (float)(now - last) / 1.0E9F);
            last = now;
            float target = wiping ? (finger ? 0.5F : 1.0F) : 0.0F;
            amount = amount + (target - amount) * Math.min(1.0F, dt * 7.0F);
            if (amount < 0.002F) {
               amount = 0.0F;
               phase = 0.0F;
            } else {
               phase += dt * 1.5F * (float) (Math.PI * 2);
            }
         }
      }
   }

   public static float @Nullable [] offset() {
      advance();
      if (!(amount <= 0.0F) && WeatherGlassConfig.get().wipeFirstPerson) {
         float x = 0.07F * amount * (float)Math.sin(phase);
         float y = 0.035F * amount * (float)Math.sin(2.0F * phase);
         return new float[]{x, y, -0.02F * amount};
      } else {
         return null;
      }
   }

   public static float @Nullable [] armAngles() {
      advance();
      if (!(amount <= 0.0F) && WeatherGlassConfig.get().wipeThirdPerson) {
         float side = 0.22F * (float)Math.sin(phase);
         float up = 0.18F * (float)Math.cos(phase);
         float scale = finger ? 0.5F : 1.0F;
         return new float[]{side * scale, up * scale, Math.min(1.0F, amount / (finger ? 0.5F : 1.0F))};
      } else {
         return null;
      }
   }
}
