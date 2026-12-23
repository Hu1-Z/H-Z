package dev.rilith.swinginglanterns.client.util;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.physics.LanternFrameSpin;
import dev.rilith.swinginglanterns.physics.LanternFrameTransform;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public final class SableCompatClientHelper {
   private static final String COMPANION_CLASS = "dev.ryanhcode.sable.companion.SableCompanion";
   private static final String DEFAULT_IMPL_SUFFIX = "DefaultSableCompanion";
   private static final String ACTIVE_IMPL_CLASS = "dev.ryanhcode.sable.ActiveSableCompanion";
   private static final long RESOLVE_RETRY_MS = 3000L;
   private static long lastResolveAttemptMs = Long.MIN_VALUE;
   private static final double TICKS_PER_SECOND = 20.0;
   private static final Map<SableCompatClientHelper.MethodKey, Method> METHOD_CACHE = new ConcurrentHashMap<>();
   private static Object companion;
   private static boolean companionResolved;
   private static final Set<String> REPORTED = new HashSet<>();

   private SableCompatClientHelper() {
   }

   public static boolean isAvailable() {
      return companion() != null;
   }

   public static SableCompatClientHelper.FrameSample sampleFrame(Object blockEntity, double localX, double localY, double localZ, float partialTick) {
      Object api = companion();
      if (api != null && blockEntity != null) {
         try {
            Object subLevel = invoke(api, "getContainingClient", blockEntity);
            if (subLevel == null) {
               report("nessun sub-level per questa lanterna (getContainingClient ha risposto vuoto)");
               return SableCompatClientHelper.FrameSample.INVALID;
            } else {
               report("sub-level trovato: " + subLevel.getClass().getName());
               Object pose = invokeFloat(subLevel, "renderPose", partialTick);
               if (pose == null) {
                  report("renderPose non ha risposto");
                  return SableCompatClientHelper.FrameSample.INVALID;
               } else if (invoke(pose, "transformPosition", new Vec3(localX, localY, localZ)) instanceof Vec3 worldPosition) {
                  report(
                     String.format(
                        "ancora: blocco (%.1f, %.1f, %.1f) -> mondo (%.1f, %.1f, %.1f)",
                        localX,
                        localY,
                        localZ,
                        worldPosition.x,
                        worldPosition.y,
                        worldPosition.z
                     )
                  );
                  return new SableCompatClientHelper.FrameSample(
                     worldPosition,
                     readLocalVelocity(api, subLevel, pose, localX, localY, localZ),
                     readLocalSpin(api, subLevel, pose, localX, localY, localZ),
                     readLocalGravity(pose),
                     new SableCompatClientHelper.PoseTransform(pose),
                     true
                  );
               } else {
                  report("transformPosition non ha restituito un vettore");
                  return SableCompatClientHelper.FrameSample.INVALID;
               }
            }
         } catch (ReflectiveOperationException | RuntimeException failure) {
            report("l'ancora non si e' potuta calcolare: " + describe(failure));
            return SableCompatClientHelper.FrameSample.INVALID;
         }
      } else {
         return SableCompatClientHelper.FrameSample.INVALID;
      }
   }

   private static Vec3 readLocalVelocity(Object api, Object subLevel, Object pose, double localX, double localY, double localZ) {
      try {
         Minecraft client = Minecraft.getInstance();
         Object level = client == null ? null : client.level;
         if (level == null) {
            return Vec3.ZERO;
         } else if (invoke(api, "getVelocity", level, subLevel, new Vec3(localX, localY, localZ)) instanceof Vec3 worldVelocity) {
            Vec3 perTick = worldVelocity.scale(0.05);
            return invoke(pose, "transformNormalInverse", perTick) instanceof Vec3 local ? local : Vec3.ZERO;
         } else {
            report("getVelocity non ha risposto: la lanterna non sentira il moto della nave");
            return Vec3.ZERO;
         }
      } catch (ReflectiveOperationException | RuntimeException failure) {
         report("il moto della nave non si e' potuto leggere: " + describe(failure));
         return Vec3.ZERO;
      }
   }

   private static Vec3 readLocalSpin(Object api, Object subLevel, Object pose, double localX, double localY, double localZ) {
      try {
         Minecraft client = Minecraft.getInstance();
         Object level = client == null ? null : client.level;
         if (level == null) {
            return Vec3.ZERO;
         }

         Vec3 base = sampleWorldVelocity(api, level, subLevel, localX, localY, localZ);
         if (base == null) {
            return Vec3.ZERO;
         }

         double[] columnX = spinColumn(api, level, subLevel, pose, localX, localY, localZ, base, 1.0, 0.0, 0.0);
         double[] columnY = spinColumn(api, level, subLevel, pose, localX, localY, localZ, base, 0.0, 1.0, 0.0);
         double[] columnZ = spinColumn(api, level, subLevel, pose, localX, localY, localZ, base, 0.0, 0.0, 1.0);
         if (columnX != null && columnY != null && columnZ != null) {
            double[] worldSpin = new double[3];
            if (!LanternFrameSpin.deltaRotationToSpin(columnX, columnY, columnZ, worldSpin)) {
               report("la rotazione misurata della nave non e' plausibile");
               return Vec3.ZERO;
            } else if (worldSpin[0] == 0.0 && worldSpin[1] == 0.0 && worldSpin[2] == 0.0) {
               return Vec3.ZERO;
            } else {
               return invoke(pose, "transformNormalInverse", new Vec3(worldSpin[0], worldSpin[1], worldSpin[2])) instanceof Vec3 local ? local : Vec3.ZERO;
            }
         } else {
            return Vec3.ZERO;
         }
      } catch (ReflectiveOperationException | RuntimeException failure) {
         report("la rotazione della nave non si e' potuta leggere: " + describe(failure));
         return Vec3.ZERO;
      }
   }

   private static double[] spinColumn(
      Object api,
      Object level,
      Object subLevel,
      Object pose,
      double localX,
      double localY,
      double localZ,
      Vec3 base,
      double worldOffsetX,
      double worldOffsetY,
      double worldOffsetZ
   ) throws ReflectiveOperationException {
      if (invoke(pose, "transformNormalInverse", new Vec3(worldOffsetX, worldOffsetY, worldOffsetZ)) instanceof Vec3 localOffset) {
         Vec3 probed = sampleWorldVelocity(api, level, subLevel, localX + localOffset.x, localY + localOffset.y, localZ + localOffset.z);
         return probed == null ? null : new double[]{probed.x - base.x, probed.y - base.y, probed.z - base.z};
      } else {
         return null;
      }
   }

   private static Vec3 sampleWorldVelocity(Object api, Object level, Object subLevel, double localX, double localY, double localZ) throws ReflectiveOperationException {
      return invoke(api, "getVelocity", level, subLevel, new Vec3(localX, localY, localZ)) instanceof Vec3 worldVelocity ? worldVelocity.scale(0.05) : null;
   }

   private static Vec3 readLocalGravity(Object pose) {
      Vec3 down = new Vec3(0.0, -1.0, 0.0);

      try {
         if (invoke(pose, "transformNormalInverse", down) instanceof Vec3 gravity) {
            double length = gravity.length();
            if (length > 1.0E-6) {
               return gravity.scale(1.0 / length);
            }
         }
      } catch (ReflectiveOperationException | RuntimeException failure) {
         report("la direzione del basso non si e' potuta leggere: " + describe(failure));
      }

      return down;
   }

   private static String describe(Throwable failure) {
      Throwable cause = failure instanceof InvocationTargetException wrapped && wrapped.getCause() != null ? wrapped.getCause() : failure;
      StackTraceElement[] stack = cause.getStackTrace();
      return cause + (stack.length == 0 ? "" : " presso " + stack[0]);
   }

   private static synchronized Object companion() {
      if (companion != null) {
         return companion;
      }

      long now = System.currentTimeMillis();
      if (companionResolved && now - lastResolveAttemptMs < 3000L) {
         return null;
      }

      companionResolved = true;
      lastResolveAttemptMs = now;
      ClassLoader ours = SableCompatClientHelper.class.getClassLoader();
      Object resolved = null;

      try {
         Class<?> type = Class.forName("dev.ryanhcode.sable.companion.SableCompanion", false, ours);
         ClassLoader sableLoader = type.getClassLoader();
         Thread current = Thread.currentThread();
         ClassLoader previous = current.getContextClassLoader();

         try {
            if (sableLoader != null) {
               current.setContextClassLoader(sableLoader);
            }

            resolved = type.getField("INSTANCE").get(null);
         } finally {
            current.setContextClassLoader(previous);
         }

         if (resolved != null && resolved.getClass().getName().endsWith("DefaultSableCompanion")) {
            report("companion inattivo (" + resolved.getClass().getName() + "), provo quella attiva");
            Object active = Class.forName("dev.ryanhcode.sable.ActiveSableCompanion", true, ours).getConstructor().newInstance();
            resolved = active;
         }
      } catch (Throwable absent) {
         report("nessuna companion: " + absent);
         return null;
      }

      if (resolved != null) {
         report("companion attiva: " + resolved.getClass().getName());
      }

      companion = resolved;
      return companion;
   }

   private static Object invoke(Object target, String name, Object... arguments) throws ReflectiveOperationException {
      Method method = findMethod(target.getClass(), name, arguments.length, arguments);
      return method == null ? null : method.invoke(target, arguments);
   }

   private static Object invokeFloat(Object target, String name, float argument) throws ReflectiveOperationException {
      Method method = METHOD_CACHE.computeIfAbsent(new SableCompatClientHelper.MethodKey(target.getClass(), name, 1), key -> {
         for (Method candidate : key.owner().getMethods()) {
            if (candidate.getName().equals(key.name()) && candidate.getParameterCount() == 1 && candidate.getParameterTypes()[0] == float.class) {
               return candidate;
            }
         }

         return null;
      });
      return method == null ? null : method.invoke(target, argument);
   }

   private static Method findMethod(Class<?> owner, String name, int arity, Object[] arguments) {
      return METHOD_CACHE.computeIfAbsent(new SableCompatClientHelper.MethodKey(owner, name, arity), key -> {
         Method loose = null;

         for (Method candidate : key.owner().getMethods()) {
            if (candidate.getName().equals(key.name()) && candidate.getParameterCount() == key.arity() && accepts(candidate, arguments)) {
               if (matchesExactly(candidate, arguments)) {
                  return candidate;
               }

               if (loose == null) {
                  loose = candidate;
               }
            }
         }

         return loose;
      });
   }

   private static boolean accepts(Method candidate, Object[] arguments) {
      Class<?>[] parameters = candidate.getParameterTypes();

      for (int i = 0; i < parameters.length; i++) {
         if (arguments[i] == null || parameters[i].isPrimitive() || !parameters[i].isAssignableFrom(arguments[i].getClass())) {
            return false;
         }
      }

      return true;
   }

   private static boolean matchesExactly(Method candidate, Object[] arguments) {
      Class<?>[] parameters = candidate.getParameterTypes();

      for (int i = 0; i < parameters.length; i++) {
         if (parameters[i] != arguments[i].getClass()) {
            return false;
         }
      }

      return true;
   }

   private static synchronized void report(String message) {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      if (cfg != null && cfg.debugOverlayKeybindEnabled && REPORTED.add(message)) {
         SwingingLanterns.LOGGER.info("[SL-SABLE] {}", message);
      }
   }

   public record FrameSample(Vec3 worldPosition, Vec3 localVelocity, Vec3 localSpin, Vec3 localGravityDown, LanternFrameTransform transform, boolean valid) {
      public static final SableCompatClientHelper.FrameSample INVALID = new SableCompatClientHelper.FrameSample(
         Vec3.ZERO, Vec3.ZERO, Vec3.ZERO, new Vec3(0.0, -1.0, 0.0), null, false
      );
   }

   private record MethodKey(Class<?> owner, String name, int arity) {
   }

   private record PoseTransform(Object pose) implements LanternFrameTransform {
      @Override
      public double[] localPointToWorld(double x, double y, double z) {
         try {
            return SableCompatClientHelper.invoke(this.pose, "transformPosition", new Vec3(x, y, z)) instanceof Vec3 world
               ? new double[]{world.x, world.y, world.z}
               : null;
         } catch (ReflectiveOperationException | RuntimeException failure) {
            return null;
         }
      }

      @Override
      public double[] worldDirectionToLocal(double x, double y, double z) {
         try {
            return SableCompatClientHelper.invoke(this.pose, "transformNormalInverse", new Vec3(x, y, z)) instanceof Vec3 local
               ? new double[]{local.x, local.y, local.z}
               : null;
         } catch (ReflectiveOperationException | RuntimeException failure) {
            return null;
         }
      }

      @Override
      public double[] localDirectionToWorld(double x, double y, double z) {
         try {
            return SableCompatClientHelper.invoke(this.pose, "transformNormal", new Vec3(x, y, z)) instanceof Vec3 world
               ? new double[]{world.x, world.y, world.z}
               : null;
         } catch (ReflectiveOperationException | RuntimeException failure) {
            return null;
         }
      }
   }
}
