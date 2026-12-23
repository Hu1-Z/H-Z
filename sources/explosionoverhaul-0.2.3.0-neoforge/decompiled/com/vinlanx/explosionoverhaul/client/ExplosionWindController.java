package com.vinlanx.explosionoverhaul.client;

import com.vinlanx.explosionoverhaul.Config;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.phys.Vec3;

public class ExplosionWindController {
   private static final double BASE_SPEED = 0.05;
   private static final double MAX_SPEED = 0.06;
   private static final double LERP_FACTOR = 0.03;
   private static final Random RANDOM = new Random();
   private static final double[] HEIGHT_STOPS = new double[]{0.0, 0.25, 0.5, 0.75, 1.0};
   private static final double[] DUST_SPEEDS = new double[]{0.02, 0.02, 0.02, 0.02, 0.02};
   private static final double[] GLOW_SPEEDS = new double[]{0.0, 0.02, 0.04, 0.06, 0.08};
   private static Vec3 currentWind = Vec3.ZERO;
   private static Vec3 targetDirection = Vec3.ZERO;
   private static int ticksUntilDirectionShift = 0;

   private ExplosionWindController() {
   }

   public static void tick() {
      if (ticksUntilDirectionShift-- <= 0) {
         targetDirection = randomHorizontalDirection();
         ticksUntilDirectionShift = 80 + RANDOM.nextInt(120);
      }

      Vec3 desiredWind = targetDirection.scale(0.05);
      currentWind = lerp(currentWind, desiredWind, 0.03);
      if (currentWind.length() > 0.06) {
         currentWind = currentWind.normalize().scale(0.06);
      }
   }

   public static void reset() {
      currentWind = Vec3.ZERO;
      targetDirection = Vec3.ZERO;
      ticksUntilDirectionShift = 0;
   }

   public static Vec3 getWind() {
      if (!(Boolean)Config.CLIENT.enableWindEffect.get()) {
         return Vec3.ZERO;
      }

      double multiplier = (Double)Config.CLIENT.windSpeedMultiplier.get();
      return currentWind.scale(multiplier);
   }

   public static Vec3 getScaledWind(double scale) {
      if (!(Boolean)Config.CLIENT.enableWindEffect.get()) {
         return Vec3.ZERO;
      }

      double multiplier = (Double)Config.CLIENT.windSpeedMultiplier.get();
      return currentWind.scale(scale * multiplier);
   }

   public static Vec3 getWindDirection() {
      if (!(Boolean)Config.CLIENT.enableWindEffect.get()) {
         return Vec3.ZERO;
      }

      double length = Math.sqrt(currentWind.x * currentWind.x + currentWind.z * currentWind.z);
      return length < 1.0E-4 ? Vec3.ZERO : new Vec3(currentWind.x / length, 0.0, currentWind.z / length);
   }

   private static double getWeatherMultiplier() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null && minecraft.player != null) {
         Precipitation precipitation = ((Biome)minecraft.level.getBiome(minecraft.player.blockPosition()).value())
            .getPrecipitationAt(minecraft.player.blockPosition());
         if (minecraft.level.isRaining() || minecraft.level.isThundering()) {
            return 1.5;
         }
      }

      return 1.0;
   }

   public static double computeDustSpeed(double heightPercent) {
      if (!(Boolean)Config.CLIENT.enableWindEffect.get()) {
         return 0.0;
      }

      double baseSpeed = sampleProfile(heightPercent, DUST_SPEEDS);
      double weatherMultiplier = getWeatherMultiplier();
      return baseSpeed * (Double)Config.CLIENT.windSpeedMultiplier.get() * weatherMultiplier;
   }

   public static double computeGlowSpeed(double heightPercent) {
      if (!(Boolean)Config.CLIENT.enableWindEffect.get()) {
         return 0.0;
      }

      double baseSpeed = sampleProfile(heightPercent, GLOW_SPEEDS);
      double weatherMultiplier = getWeatherMultiplier();
      return baseSpeed * (Double)Config.CLIENT.windSpeedMultiplier.get() * weatherMultiplier;
   }

   public static Vec3 getDustWindVector(double heightPercent) {
      Vec3 direction = getWindDirection();
      return direction == Vec3.ZERO ? direction : direction.scale(computeDustSpeed(heightPercent));
   }

   public static Vec3 getGlowWindVector(double heightPercent) {
      Vec3 direction = getWindDirection();
      return direction == Vec3.ZERO ? direction : direction.scale(computeGlowSpeed(heightPercent));
   }

   private static double sampleProfile(double heightPercent, double[] speeds) {
      double clamped = Math.max(0.0, Math.min(1.0, heightPercent));

      for (int i = 1; i < HEIGHT_STOPS.length; i++) {
         double prevStop = HEIGHT_STOPS[i - 1];
         double stop = HEIGHT_STOPS[i];
         if (clamped <= stop) {
            double t = stop <= prevStop ? 0.0 : (clamped - prevStop) / (stop - prevStop);
            double prevValue = speeds[i - 1];
            double value = speeds[i];
            return prevValue + (value - prevValue) * t;
         }
      }

      return speeds[speeds.length - 1];
   }

   private static Vec3 lerp(Vec3 from, Vec3 to, double factor) {
      double clamped = Math.max(0.0, Math.min(1.0, factor));
      double x = from.x + (to.x - from.x) * clamped;
      double y = from.y + (to.y - from.y) * clamped;
      double z = from.z + (to.z - from.z) * clamped;
      return new Vec3(x, y, z);
   }

   private static Vec3 randomHorizontalDirection() {
      double angle = RANDOM.nextDouble() * Math.PI * 2.0;
      double x = Math.cos(angle);
      double z = Math.sin(angle);
      return new Vec3(x, 0.0, z);
   }
}
