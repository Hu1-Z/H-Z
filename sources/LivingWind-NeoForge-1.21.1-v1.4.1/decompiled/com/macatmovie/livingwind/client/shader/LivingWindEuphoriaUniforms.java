package com.macatmovie.livingwind.client.shader;

import com.macatmovie.livingwind.client.ClientWindState;
import com.macatmovie.livingwind.config.ClientWindConfig;
import java.lang.reflect.Method;
import java.util.function.DoubleSupplier;
import net.minecraft.client.Minecraft;

public final class LivingWindEuphoriaUniforms {
   private static long lastNanos;
   private static double waveClock;
   private static float smoothedSpeed = 1.0F;
   private static boolean loggedFailure;
   private static boolean loggedIrisFailure;
   private static long lastStormNanos;
   private static double stormX;
   private static double stormZ;
   private static double smoothStormX;
   private static double smoothStormZ;
   private static Object stormDimension;

   private LivingWindEuphoriaUniforms() {
   }

   private static boolean active() {
      return (Boolean)ClientWindConfig.SHADER_BRIDGE_ENABLED.get() && ClientWindState.hasServerState() && !ClientWindState.dimensionWindDisabled();
   }

   public static double activeValue() {
      return active() ? 1.0 : 0.0;
   }

   public static double windStrength() {
      return !active() ? 0.0 : Math.max(0.0, Math.min(2.5, ClientWindState.altitudeStrength()));
   }

   public static double windGust() {
      return active() ? Math.max(0.0, Math.min(1.5, ClientWindState.gustStrength())) : 0.0;
   }

   public static double directionX() {
      return active() ? ClientWindState.globalWindX() / Math.max(1.0E-4F, ClientWindState.strength()) : 0.0;
   }

   public static double directionZ() {
      return active() ? ClientWindState.globalWindZ() / Math.max(1.0E-4F, ClientWindState.strength()) : 0.0;
   }

   public static double amplitude() {
      return active() ? (Double)ClientWindConfig.SHADER_WAVING_MULTIPLIER.get() : 1.0;
   }

   public static synchronized double animationTime() {
      long now = System.nanoTime();
      if (lastNanos == 0L) {
         lastNanos = now;
         return waveClock;
      }

      double dt = Math.max(0.0, Math.min(0.06, (now - lastNanos) / 1.0E9));
      lastNanos = now;
      float wanted = active() ? (float)(0.6 + Math.min(2.5, windStrength()) * 0.65) : 1.0F;
      smoothedSpeed = smoothedSpeed + (wanted - smoothedSpeed) * (float)Math.min(1.0, dt * 3.5);
      waveClock = waveClock + dt * smoothedSpeed;
      if (waveClock > 100000.0) {
         waveClock -= 100000.0;
      }

      return waveClock;
   }

   private static synchronized void advanceStorm() {
      long now = System.nanoTime();
      Object dimension = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.dimension();
      if (dimension != stormDimension) {
         stormDimension = dimension;
         smoothStormZ = 0.0;
         smoothStormX = 0.0;
         stormZ = 0.0;
         stormX = 0.0;
         lastStormNanos = now;
      }

      if (lastStormNanos == 0L) {
         lastStormNanos = now;
      } else {
         double dt = Math.max(0.0, Math.min(0.06, (now - lastStormNanos) / 1.0E9));
         lastStormNanos = now;
         if (active() && !(dt <= 0.0)) {
            double strength = Math.min(2.5, Math.max(0.0, windStrength()));
            if (strength < 0.001) {
               smoothStormZ = 0.0;
               smoothStormX = 0.0;
            } else {
               double speed = (0.75 * strength + 1.85 * strength * strength) * (1.0 + 0.12 * Math.min(1.5, windGust()));
               double x = directionX();
               double z = directionZ();
               double magnitude = Math.hypot(x, z);
               double vx = magnitude > 1.0E-4 ? x / magnitude * speed : 0.0;
               double vz = magnitude > 1.0E-4 ? z / magnitude * speed : 0.0;
               double alpha = 1.0 - Math.exp(-dt * 3.0);
               smoothStormX = smoothStormX + (vx - smoothStormX) * alpha;
               smoothStormZ = smoothStormZ + (vz - smoothStormZ) * alpha;
               stormX = stormX + smoothStormX * dt;
               stormZ = stormZ + smoothStormZ * dt;
            }
         } else {
            smoothStormZ = 0.0;
            smoothStormX = 0.0;
         }
      }
   }

   public static double stormActive() {
      return active() ? 1.0 : 0.0;
   }

   public static synchronized double stormOffsetX() {
      advanceStorm();
      return stormX;
   }

   public static synchronized double stormOffsetZ() {
      advanceStorm();
      return stormZ;
   }

   public static void registerIris(Object uniforms) {
      if (uniforms != null && !euphoriaPresent()) {
         try {
            for (String pkg : new String[]{"net.irisshaders.iris", "net.coderbot.iris"}) {
               Class<?> holder;
               Class<?> freq;
               try {
                  holder = Class.forName(pkg + ".gl.uniform.UniformHolder", false, uniforms.getClass().getClassLoader());
                  freq = Class.forName(pkg + ".gl.uniform.UniformUpdateFrequency", false, uniforms.getClass().getClassLoader());
               } catch (ClassNotFoundException missing) {
                  continue;
               }

               if (holder.isInstance(uniforms)) {
                  Object perFrame = Enum.valueOf(freq.asSubclass(Enum.class), "PER_FRAME");
                  Method register = holder.getMethod("uniform1f", freq, String.class, DoubleSupplier.class);
                  addIris(register, uniforms, perFrame, "livingWindActive", LivingWindEuphoriaUniforms::activeValue);
                  addIris(register, uniforms, perFrame, "livingWindStrength", LivingWindEuphoriaUniforms::windStrength);
                  addIris(register, uniforms, perFrame, "livingWindGust", LivingWindEuphoriaUniforms::windGust);
                  addIris(register, uniforms, perFrame, "livingWindDirectionX", LivingWindEuphoriaUniforms::directionX);
                  addIris(register, uniforms, perFrame, "livingWindDirectionZ", LivingWindEuphoriaUniforms::directionZ);
                  addIris(register, uniforms, perFrame, "livingWindAmplitude", LivingWindEuphoriaUniforms::amplitude);
                  addIris(register, uniforms, perFrame, "livingWindTime", LivingWindEuphoriaUniforms::animationTime);
                  addIris(register, uniforms, perFrame, "livingWindStormActive", LivingWindEuphoriaUniforms::stormActive);
                  addIris(register, uniforms, perFrame, "livingWindStormOffsetX", LivingWindEuphoriaUniforms::stormOffsetX);
                  addIris(register, uniforms, perFrame, "livingWindStormOffsetZ", LivingWindEuphoriaUniforms::stormOffsetZ);
                  return;
               }
            }
         } catch (ReflectiveOperationException | LinkageError ex) {
            if (!loggedIrisFailure) {
               loggedIrisFailure = true;
               System.err.println("[Living Wind] Optional Iris/Oculus uniform bridge unavailable: " + ex);
            }
         }
      }
   }

   private static boolean euphoriaPresent() {
      try {
         Class.forName("com.euphoriapatches.euphoria_patcher.integration.uniforms.EuphoriaUniforms", false, LivingWindEuphoriaUniforms.class.getClassLoader());
         return true;
      } catch (ClassNotFoundException | LinkageError absent) {
         return false;
      }
   }

   private static void addIris(Method method, Object holder, Object freq, String name, DoubleSupplier value) throws ReflectiveOperationException {
      method.invoke(holder, freq, name, value);
   }

   public static void register(Object declarer) {
      if (declarer != null) {
         try {
            Method uniform1f = declarer.getClass().getMethod("uniform1f", String.class, DoubleSupplier.class);
            add(uniform1f, declarer, "livingWindActive", LivingWindEuphoriaUniforms::activeValue);
            add(uniform1f, declarer, "livingWindStrength", LivingWindEuphoriaUniforms::windStrength);
            add(uniform1f, declarer, "livingWindGust", LivingWindEuphoriaUniforms::windGust);
            add(uniform1f, declarer, "livingWindDirectionX", LivingWindEuphoriaUniforms::directionX);
            add(uniform1f, declarer, "livingWindDirectionZ", LivingWindEuphoriaUniforms::directionZ);
            add(uniform1f, declarer, "livingWindAmplitude", LivingWindEuphoriaUniforms::amplitude);
            add(uniform1f, declarer, "livingWindTime", LivingWindEuphoriaUniforms::animationTime);
            add(uniform1f, declarer, "livingWindStormActive", LivingWindEuphoriaUniforms::stormActive);
            add(uniform1f, declarer, "livingWindStormOffsetX", LivingWindEuphoriaUniforms::stormOffsetX);
            add(uniform1f, declarer, "livingWindStormOffsetZ", LivingWindEuphoriaUniforms::stormOffsetZ);
         } catch (ReflectiveOperationException | LinkageError ex) {
            if (!loggedFailure) {
               loggedFailure = true;
               System.err.println("[Living Wind] Optional Euphoria shader uniforms unavailable: " + ex);
            }
         }
      }
   }

   private static void add(Method m, Object holder, String name, DoubleSupplier value) throws ReflectiveOperationException {
      m.invoke(holder, name, value);
   }
}
