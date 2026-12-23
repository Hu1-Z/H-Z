package com.raiiiden.packengine.client.hands;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class ArmSolver {
   public static final float ARM_LENGTH = 0.75F;
   public static final float EYE_CLEAR = 0.32F;
   public static final float MIN_LENGTH = 0.4F;
   private static final float CLEAR_STEP = 0.10471976F;
   private static final int CLEAR_STEPS = 16;
   private static final int CLEAR_HALVINGS = 5;
   private static final int PUSH_STEPS = 12;

   private ArmSolver() {
   }

   @Nullable
   public static WorldArm reach(HandView view, Vec3 at, Vec3 shoulder, Vector3f front, float steady, boolean left) {
      Vector3f along = direction3(at, shoulder);
      if (along.lengthSquared() < 1.0E-6F) {
         return null;
      }

      float reach = Math.min(along.length(), 0.75F);
      along.normalize();
      float length = Math.max(0.4F, reach / 0.75F);
      clearEyeSwing(view, at, along, reach, 0.32F);
      Vector3f z = perpendicular(steady(front, view, steady), along);
      return new WorldArm(at, basis(along, z), length, left);
   }

   @Nullable
   public static WorldArm reachIn(HandView view, Vec3 from, Vec3 to, float blend, Vec3 shoulder, Vector3f front, float steady, boolean left) {
      WorldArm landed = reach(view, to, shoulder, front, steady, left);
      if (blend >= 1.0F) {
         return landed;
      } else {
         WorldArm moving = reach(view, from.lerp(to, blend), shoulder, front, steady, left);
         if (landed != null && moving != null) {
            Vector3f landedAlong = landed.basis().getColumn(1, new Vector3f());
            Vector3f along = moving.basis().getColumn(1, new Vector3f());
            Vector3f z = landed.basis().getColumn(2, new Vector3f()).rotate(new Quaternionf().rotationTo(landedAlong, along));
            z = perpendicular(z, along);
            return new WorldArm(moving.at(), basis(along, z), moving.length(), moving.left());
         } else {
            return moving;
         }
      }
   }

   public static void clearEyeSwing(HandView view, Vec3 hand, Vector3f along, float length, float clear) {
      Vector3f toEye = toEye(view.eye(), hand);
      if (!(toEye.length() <= clear) && !(eyeGap(toEye, along, length) >= clear)) {
         Vector3f down = new Vector3f(view.up()).negate();
         Vector3f push = new Vector3f(down).sub(new Vector3f(along).mul(down.dot(along)));
         if (!(push.lengthSquared() < 1.0E-6F)) {
            push.normalize();
            Vector3f start = new Vector3f(along);
            float lo = 0.0F;
            float hi = -1.0F;

            for (int i = 1; i < 16; i++) {
               float angle = i * 0.10471976F;
               if (eyeGap(toEye, swung(start, push, angle), length) >= clear) {
                  hi = angle;
                  break;
               }

               lo = angle;
            }

            if (hi < 0.0F) {
               along.set(swung(start, push, lo));
            } else {
               for (int i = 0; i < 5; i++) {
                  float mid = (lo + hi) * 0.5F;
                  if (eyeGap(toEye, swung(start, push, mid), length) >= clear) {
                     hi = mid;
                  } else {
                     lo = mid;
                  }
               }

               along.set(swung(start, push, hi));
            }
         }
      }
   }

   public static void clearEyePush(Vec3 eye, Vector3f viewUp, Vec3 hand, Vector3f along, float length, float clear) {
      Vector3f toEye = toEye(eye, hand);
      Vector3f down = new Vector3f(viewUp).negate();

      for (int i = 0; i < 12; i++) {
         float s = Mth.clamp(toEye.dot(along), 0.0F, length);
         float d = new Vector3f(along).mul(s).sub(toEye).length();
         if (d >= clear) {
            return;
         }

         Vector3f push = new Vector3f(down).sub(new Vector3f(along).mul(down.dot(along)));
         if (push.lengthSquared() < 1.0E-6F) {
            return;
         }

         along.add(push.normalize().mul((clear - d) / Math.max(s, 0.1F) + 0.05F)).normalize();
      }
   }

   public static float eyeGap(Vector3f toEye, Vector3f along, float length) {
      float s = Mth.clamp(toEye.dot(along), 0.0F, length);
      return new Vector3f(along).mul(s).sub(toEye).length();
   }

   public static Vector3f swung(Vector3f dir, Vector3f push, float angle) {
      return new Vector3f(dir).mul(Mth.cos(angle)).add(new Vector3f(push).mul(Mth.sin(angle))).normalize();
   }

   public static Vector3f steady(Vector3f want, HandView view, float steady) {
      return view.ahead().mul(steady).add(want);
   }

   public static Vector3f perpendicular(Vector3f want, Vector3f axis) {
      Vector3f p = new Vector3f(want).sub(new Vector3f(axis).mul(want.dot(axis)));
      if (p.lengthSquared() < 1.0E-6F) {
         p.set(0.0F, -1.0F, 0.0F).sub(new Vector3f(axis).mul(-axis.y));
         if (p.lengthSquared() < 1.0E-6F) {
            p.set(1.0F, 0.0F, 0.0F);
         }
      }

      return p.normalize();
   }

   public static Vector3f direction(Vec3 from, Vec3 to) {
      Vector3f d = direction3(from, to);
      return d.lengthSquared() < 1.0E-8F ? new Vector3f(0.0F, 1.0F, 0.0F) : d.normalize();
   }

   public static Matrix3f basis(Vector3f along, Vector3f front) {
      Vector3f x = new Vector3f(along).cross(front).normalize();
      return new Matrix3f().setColumn(0, x).setColumn(1, along).setColumn(2, front);
   }

   private static Vector3f direction3(Vec3 from, Vec3 to) {
      return new Vector3f((float)(to.x - from.x), (float)(to.y - from.y), (float)(to.z - from.z));
   }

   private static Vector3f toEye(Vec3 eye, Vec3 hand) {
      return new Vector3f((float)(eye.x - hand.x), (float)(eye.y - hand.y), (float)(eye.z - hand.z));
   }
}
