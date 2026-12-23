package frontline.combat.fcp.client.model.Util;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import frontline.combat.fcp.entity.vehicle.SteerableVehicle;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.DoubleUnaryOperator;
import java.util.function.Predicate;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.GeoBone;

public final class WheelRotationTransforms {
   public static final double PIXELS_PER_BLOCK = 16.0;
   public static final double DEFAULT_RADIUS = 0.5;
   public static final float DEFAULT_MAX_STEER = 30.0F;
   private static final double MAX_TICK_TRAVEL = 8.0;
   private static final double DEG_PER_RAD = 180.0 / Math.PI;
   private static final Map<Entity, WheelRotationTransforms.State> STATES = new WeakHashMap<>();
   private static final Map<Class<?>, WheelRotationTransforms.SteerAccessor> STEER_ACCESSORS = new ConcurrentHashMap<>();
   private static final Map<Entity, Map<String, WheelRotationTransforms.GateState>> GATED = new WeakHashMap<>();

   private WheelRotationTransforms() {
   }

   public static double fromPixels(double pixels) {
      return pixels / 16.0;
   }

   private static double sampleDistance(VehicleEntity vehicle, float partialTick) {
      WheelRotationTransforms.State s = STATES.computeIfAbsent(vehicle, k -> new WheelRotationTransforms.State());
      if (vehicle.tickCount != s.lastTick) {
         s.lastTick = vehicle.tickCount;
         s.prevDistance = s.distance;
         if (s.primed) {
            double dx = vehicle.getX() - s.lastX;
            double dz = vehicle.getZ() - s.lastZ;
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > 1.0E-5 && dist < 8.0) {
               double yaw = Math.toRadians(vehicle.getYRot());
               double forwardX = -Math.sin(yaw);
               double forwardZ = Math.cos(yaw);
               double sign = dx * forwardX + dz * forwardZ >= 0.0 ? 1.0 : -1.0;
               s.distance += sign * dist;
            }
         }

         s.lastX = vehicle.getX();
         s.lastZ = vehicle.getZ();
         s.primed = true;
      }

      return Mth.lerp(partialTick, s.prevDistance, s.distance);
   }

   private static float rollDegrees(VehicleEntity vehicle, float partialTick, double radius) {
      double r = Math.max(0.05, radius);
      double deg = sampleDistance(vehicle, partialTick) / r * (180.0 / Math.PI);
      deg -= 360.0 * Math.floor(deg / 360.0 + 0.5);
      return (float)deg;
   }

   private static void applyRoll(GeoBone bone, WheelRotationTransforms.SpinAxis axis, float deg, boolean invert) {
      float rad = (float)Math.toRadians(invert ? -deg : deg);
      switch (axis) {
         case X:
            bone.setRotX(rad);
            break;
         case Y:
            bone.setRotY(rad);
            break;
         case Z:
            bone.setRotZ(rad);
      }
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> match(String boneName, String wheelBone) {
      return match(boneName, wheelBone, 0.5, WheelRotationTransforms.SpinAxis.X, true);
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> match(String boneName, String wheelBone, double radius) {
      return match(boneName, wheelBone, radius, WheelRotationTransforms.SpinAxis.X, true);
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> match(
      String boneName, String wheelBone, double radius, WheelRotationTransforms.SpinAxis axis, boolean invert
   ) {
      return !wheelBone.equals(boneName) ? null : (bone, vehicle, state) -> applyRoll(bone, axis, rollDegrees(vehicle, state.getPartialTick(), radius), invert);
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> matchAny(String boneName, double radius, String... wheelBones) {
      for (String wb : wheelBones) {
         if (wb.equals(boneName)) {
            return match(boneName, wb, radius);
         }
      }

      return null;
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> matchAny(String boneName, String... wheelBones) {
      return matchAny(boneName, 0.5, wheelBones);
   }

   private static WheelRotationTransforms.SteerAccessor accessorFor(Class<?> cls) {
      return STEER_ACCESSORS.computeIfAbsent(cls, c -> {
         try {
            Method cur = c.getMethod("getSteeringAngle");
            Method prv = c.getMethod("getPrevSteeringAngle");
            if (cur.getReturnType() == float.class && prv.getReturnType() == float.class) {
               cur.setAccessible(true);
               prv.setAccessible(true);
               return new WheelRotationTransforms.SteerAccessor(cur, prv);
            }
         } catch (ReflectiveOperationException var3) {
         }

         return WheelRotationTransforms.SteerAccessor.NONE;
      });
   }

   private static float steerableAngle(VehicleEntity vehicle, float partialTick) {
      if (vehicle instanceof SteerableVehicle s) {
         return Mth.lerp(partialTick, s.getPrevSteeringAngle(), s.getSteeringAngle());
      } else {
         WheelRotationTransforms.SteerAccessor a = accessorFor(vehicle.getClass());
         if (a.usable()) {
            try {
               float cur = (Float)a.current().invoke(vehicle);
               float prev = (Float)a.prev().invoke(vehicle);
               return Mth.lerp(partialTick, prev, cur);
            } catch (ReflectiveOperationException var5) {
            }
         }

         return 0.0F;
      }
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> matchTurn(String boneName, String turnBone, double radius, float maxSteerDeg) {
      return matchTurn(boneName, turnBone, radius, maxSteerDeg, (x$0, x$1) -> steerableAngle(x$0, x$1));
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> matchTurn(
      String boneName, String turnBone, double radius, float maxSteerDeg, WheelRotationTransforms.SteeringSupplier<T> steering
   ) {
      return !turnBone.equals(boneName) ? null : (bone, vehicle, state) -> {
         float partialTick = state.getPartialTick();
         applyRoll(bone, WheelRotationTransforms.SpinAxis.X, rollDegrees(vehicle, partialTick, radius), true);
         float steer = Mth.clamp(steering.steeringDegrees((T)vehicle, partialTick), -maxSteerDeg, maxSteerDeg);
         bone.setRotY((float)Math.toRadians(steer));
      };
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> matchAnyTurn(
      String boneName, double radius, float maxSteerDeg, String... turnBones
   ) {
      for (String tb : turnBones) {
         if (tb.equals(boneName)) {
            return matchTurn(boneName, tb, radius, maxSteerDeg);
         }
      }

      return null;
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> matchAnyTurn(String boneName, String... turnBones) {
      return matchAnyTurn(boneName, 0.5, 30.0F, turnBones);
   }

   public static WheelRotationTransforms.WheelSet rolling(double radius, String... bones) {
      return new WheelRotationTransforms.WheelSet(radius, false, 30.0F, bones);
   }

   public static WheelRotationTransforms.WheelSet steered(double radius, float maxSteerDeg, String... bones) {
      return new WheelRotationTransforms.WheelSet(radius, true, maxSteerDeg, bones);
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> matchWheels(String boneName, WheelRotationTransforms.WheelSet... sets) {
      for (WheelRotationTransforms.WheelSet set : sets) {
         for (String bone : set.bones) {
            if (bone.equals(boneName)) {
               return set.steered ? matchTurn(boneName, bone, set.radius, set.maxSteerDeg) : match(boneName, bone, set.radius);
            }
         }
      }

      return null;
   }

   private static float gatedDegrees(VehicleEntity vehicle, String key, float partialTick, DoubleUnaryOperator step) {
      WheelRotationTransforms.GateState s = GATED.computeIfAbsent(vehicle, k -> new HashMap<>())
         .computeIfAbsent(key, k -> new WheelRotationTransforms.GateState());
      if (vehicle.tickCount != s.lastTick) {
         s.lastTick = vehicle.tickCount;
         s.prevAngle = s.angle;
         double dx = vehicle.getX() - s.lastX;
         double dz = vehicle.getZ() - s.lastZ;
         double dist = Math.sqrt(dx * dx + dz * dz);
         double yaw = Math.toRadians(vehicle.getYRot());
         double signed = s.primed && dist > 1.0E-5 && dist < 8.0 ? (dx * -Math.sin(yaw) + dz * Math.cos(yaw) >= 0.0 ? dist : -dist) : 0.0;
         s.angle = s.angle + step.applyAsDouble(signed);
         double wrap = 360.0 * Math.floor(s.angle / 360.0);
         s.angle -= wrap;
         s.prevAngle -= wrap;
         s.lastX = vehicle.getX();
         s.lastZ = vehicle.getZ();
         s.primed = true;
      }

      return (float)Mth.lerp(partialTick, s.prevAngle, s.angle);
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> rollingWhile(
      String boneName, double radius, Predicate<T> active, String... bones
   ) {
      for (String b : bones) {
         if (b.equals(boneName)) {
            double r = Math.max(0.05, radius);
            return (bone, vehicle, state) -> applyRoll(
               bone,
               WheelRotationTransforms.SpinAxis.X,
               gatedDegrees(vehicle, b, state.getPartialTick(), d -> active.test((T)vehicle) ? d / r * (180.0 / Math.PI) : 0.0),
               true
            );
         }
      }

      return null;
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> spinningWhile(
      String boneName, double degPerTick, Predicate<T> active, String... bones
   ) {
      for (String b : bones) {
         if (b.equals(boneName)) {
            return (bone, vehicle, state) -> applyRoll(
               bone,
               WheelRotationTransforms.SpinAxis.X,
               gatedDegrees(vehicle, b, state.getPartialTick(), d -> active.test((T)vehicle) ? degPerTick : 0.0),
               true
            );
         }
      }

      return null;
   }

   private static final class GateState {
      int lastTick = Integer.MIN_VALUE;
      double lastX;
      double lastZ;
      double angle;
      double prevAngle;
      boolean primed;
   }

   public enum SpinAxis {
      X,
      Y,
      Z;
   }

   private static final class State {
      int lastTick = Integer.MIN_VALUE;
      double lastX;
      double lastZ;
      double distance;
      double prevDistance;
      boolean primed;
   }

   private record SteerAccessor(@Nullable Method current, @Nullable Method prev) {
      static final WheelRotationTransforms.SteerAccessor NONE = new WheelRotationTransforms.SteerAccessor(null, null);

      boolean usable() {
         return this.current != null && this.prev != null;
      }
   }

   @FunctionalInterface
   public interface SteeringSupplier<T extends VehicleEntity> {
      float steeringDegrees(T var1, float var2);
   }

   public static final class WheelSet {
      private final double radius;
      private final boolean steered;
      private final float maxSteerDeg;
      private final String[] bones;

      private WheelSet(double radius, boolean steered, float maxSteerDeg, String[] bones) {
         this.radius = radius;
         this.steered = steered;
         this.maxSteerDeg = maxSteerDeg;
         this.bones = bones;
      }
   }
}
