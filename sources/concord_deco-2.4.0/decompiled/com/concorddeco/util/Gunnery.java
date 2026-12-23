package com.concorddeco.util;

import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class Gunnery {
   public static final double MILS = 6000.0;

   private Gunnery() {
   }

   public static Vec3 centreOf(BlockPos pos) {
      return Vec3.atCenterOf(pos);
   }

   public static double azimuth(Vec3 from, Vec3 to) {
      return azimuth(to.x - from.x, to.z - from.z);
   }

   public static double azimuth(double dx, double dz) {
      return Mth.positiveModulo(Math.toDegrees(Math.atan2(dx, -dz)), 360.0);
   }

   public static double azimuthOfYaw(double yaw) {
      return Mth.positiveModulo(yaw + 180.0, 360.0);
   }

   public static float yawOfAzimuth(double azimuth) {
      return (float)Mth.wrapDegrees(azimuth + 180.0);
   }

   public static double groundRange(Vec3 from, Vec3 to) {
      return Math.sqrt(Mth.square(to.x - from.x) + Mth.square(to.z - from.z));
   }

   public static double elevation(Vec3 from, Vec3 to) {
      return Math.toDegrees(Math.atan2(to.y - from.y, groundRange(from, to)));
   }

   public static int toMils(double degrees) {
      return (int)Math.round(degrees / 360.0 * 6000.0);
   }

   public static String bearing(double degrees) {
      int mils = Math.floorMod(toMils(degrees), 6000);
      return String.format(Locale.ROOT, "%02d-%02d", mils / 100, mils % 100);
   }

   public static String offset(double degrees) {
      int mils = toMils(degrees);
      int size = Math.abs(mils);
      return String.format(Locale.ROOT, "%s%d-%02d", mils < 0 ? "-" : "+", size / 100, size % 100);
   }
}
