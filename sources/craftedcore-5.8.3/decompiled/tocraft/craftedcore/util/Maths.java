package tocraft.craftedcore.util;

import org.joml.Quaternionf;
import org.joml.Vector3f;

public class Maths {
   public static Vector3f POSITIVE_X() {
      return new Vector3f(1.0F, 0.0F, 0.0F);
   }

   public static Vector3f POSITIVE_Y() {
      return new Vector3f(0.0F, 1.0F, 0.0F);
   }

   public static Vector3f POSITIVE_Z() {
      return new Vector3f(0.0F, 0.0F, 1.0F);
   }

   public static Quaternionf getDegreesQuaternion(Vector3f axis, float angle) {
      return new Quaternionf().fromAxisAngleDeg(axis, angle);
   }
}
